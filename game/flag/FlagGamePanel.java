package game.flag;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Random;

import game.GameDifficultyPanel;
import game.GameIntroPanel;
import view.MainFrame;
import view.ThemeManager;

public class FlagGamePanel extends JPanel {

    private final MainFrame mainFrame;
    private JLabel lblTitle;
    private JLabel lblRound;
    private JLabel lblFeedback; // 정답/오답 피드백 표시용 라벨
    private JPanel pnlWordCards;

    private ThemeManager.CircleButton btnBlueUp;
    private ThemeManager.CircleButton btnBlueDown;
    private ThemeManager.CircleButton btnWhiteUp;
    private ThemeManager.CircleButton btnWhiteDown;

    private JPanel[] wordCardPanels = new JPanel[4];
    private JPanel[] inputSlots = new JPanel[4];

    private String[] flags = {"청기", "백기"};
    private String[] actions = new String[]{};
    private String[] lastAction = {"올려", "내려", "올리지 마", "내리지 마"}; // 4번째 칸 전용 배열
    private Random random = new Random();

    // ================= 게임 제어 및 타이머 관련 변수 =================
    private Timer gameLoopTimer;

    private enum GamePhase {
        IDLE,
        SHOWING,
        WAITING
    }

    private GamePhase currentPhase = GamePhase.IDLE;

    private int stepIndex = 0;
    private int score = 100;
    private int missCount = 0;
    private int roundCount = 0;
    private int currentDifficulty = 0; // 선택된 난이도 저장용 변수
    private long gameStartTime = 0;    // 플레이 시간 측정을 위한 변수

    private final int MAX_ROUNDS = 10;
    private int gameSpeed = 0;

    private String[] currentRoundFlags = new String[4];
    private String[] currentRoundActions = new String[4];
    private String[] correctAnswers = new String[4];
    private String[] userInputs = new String[4];

    // 깃발 이미지 표시를 위한 JLabel 참조 관리 (왼쪽: 청기, 오른쪽: 백기)
    private JLabel lblBlueFlag;
    private JLabel lblWhiteFlag;

    public FlagGamePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setBackground(ThemeManager.CREAM_BG);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GameIntroPanel introPanel = GameIntroPanel.createFor("flag", onStartCallback -> {
            removeAll();

            GameDifficultyPanel difficultyPanel = GameDifficultyPanel.createFor("flag", selectedIdx -> {
                startGame(selectedIdx);
            });

            add(difficultyPanel, BorderLayout.CENTER);
            revalidate();
            repaint();
        });

        add(introPanel, BorderLayout.CENTER);
        revalidate();
        repaint();

        initGameTimer();
    }

    private void initGameTimer() {
        gameLoopTimer = new Timer(gameSpeed, e -> {
            switch (currentPhase) {
                case SHOWING:
                    processShowingPhase();
                    break;
                case WAITING:
                    processWaitingPhase();
                    break;
                default:
                    break;
            }
        });
    }

    public void startGame(int difficulty) {
        this.currentDifficulty = difficulty; // 난이도 저장
        score = 100;
        missCount = 0;
        roundCount = 0;
        gameStartTime = System.currentTimeMillis(); // 게임 시작 시간 기록

        switch (difficulty) {
            case 0:
                actions = new String[]{"올려", "내려"};
                gameSpeed = 2000;
                gameLoopTimer.setDelay(gameSpeed);
                break;
            case 1:
                actions = new String[]{"올려", "내려", "올리지 마", "내리지 마"};
                gameSpeed = 1000;
                gameLoopTimer.setDelay(gameSpeed);
                break;
            case 2:
            default:
                actions = new String[]{"올려", "내려", "올리지 말고", "내리지 말고", "올리지 마", "내리지 마"};
                gameSpeed = 500;
                gameLoopTimer.setDelay(gameSpeed);
                break;
        }

        removeAll();
        initGamePlayUI();
        revalidate();
        repaint();

        startNewRound();
    }

    private void initGamePlayUI() {
        setLayout(new BorderLayout(10, 10));

        // 상단 패널 (타이틀 + 라운드 표시 + 피드백 라벨)
        JPanel pnlNorth = new JPanel(new GridLayout(3, 1));
        pnlNorth.setOpaque(false);

        lblTitle = new JLabel("청 기 백 기", SwingConstants.CENTER);
        lblTitle.setFont(ThemeManager.titleFont(ThemeManager.SIZE_TITLE + 4));
        lblTitle.setForeground(ThemeManager.TEXT_DARK);
        pnlNorth.add(lblTitle);

        lblRound = new JLabel("Round: 1 / 10", SwingConstants.CENTER);
        lblRound.setFont(ThemeManager.titleFont(16));
        lblRound.setForeground(ThemeManager.TEXT_DARK);
        pnlNorth.add(lblRound);

        lblFeedback = new JLabel("", SwingConstants.CENTER);
        lblFeedback.setFont(ThemeManager.titleFont(16));
        lblFeedback.setForeground(Color.RED);
        pnlNorth.add(lblFeedback);

        add(pnlNorth, BorderLayout.NORTH);

        // 중앙 컨텐츠 영역
        JPanel pnlCenter = new JPanel();
        pnlCenter.setOpaque(false);
        pnlCenter.setLayout(new BoxLayout(pnlCenter, BoxLayout.Y_AXIS));

        pnlWordCards = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlWordCards.setOpaque(false);

        for (int i = 0; i < 4; i++) {
            ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                    Color.WHITE, ThemeManager.LINE_GRAY, 1, ThemeManager.ARC_SMALL
            );
            card.setPreferredSize(new Dimension(85, 85));
            wordCardPanels[i] = card;
            pnlWordCards.add(card);
        }

        pnlCenter.add(Box.createVerticalStrut(15));
        pnlCenter.add(pnlWordCards);
        pnlCenter.add(Box.createVerticalStrut(20));

        // 하단 조작부
        JPanel pnlGameBody = new JPanel(new GridLayout(1, 3, 20, 0));
        pnlGameBody.setOpaque(false);

        JPanel pnlLeft = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlLeft.setOpaque(false);
        lblBlueFlag = createFlagLabel("/images/flaggame/blueflag.png", "청기");
        JPanel pnlBlueBtns = new JPanel(new GridLayout(2, 1, 0, 15));
        pnlBlueBtns.setOpaque(false);
        btnBlueUp = new ThemeManager.CircleButton("↑", Color.BLUE, ThemeManager.LINE_GRAY, Color.BLACK);
        btnBlueDown = new ThemeManager.CircleButton("↓", Color.BLUE, ThemeManager.LINE_GRAY, Color.BLACK);

        btnBlueUp.addActionListener(e -> handleUserAction("청기올려", btnBlueUp));
        btnBlueDown.addActionListener(e -> handleUserAction("청기내려", btnBlueDown));

        pnlBlueBtns.add(btnBlueUp);
        pnlBlueBtns.add(btnBlueDown);
        pnlLeft.add(lblBlueFlag);
        pnlLeft.add(pnlBlueBtns);

        JPanel pnlInputSlots = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 30));
        pnlInputSlots.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            JPanel slot = new ThemeManager.RoundedPanel(Color.WHITE, ThemeManager.LINE_GRAY, 1, ThemeManager.ARC_SMALL);
            slot.setPreferredSize(new Dimension(50, 50));
            inputSlots[i] = slot;
            pnlInputSlots.add(slot);
        }

        JPanel pnlRight = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlRight.setOpaque(false);
        JPanel pnlWhiteBtns = new JPanel(new GridLayout(2, 1, 0, 15));
        pnlWhiteBtns.setOpaque(false);
        btnWhiteUp = new ThemeManager.CircleButton("↑", Color.WHITE, ThemeManager.LINE_GRAY, ThemeManager.TEXT_DARK);
        btnWhiteDown = new ThemeManager.CircleButton("↓", Color.WHITE, ThemeManager.LINE_GRAY, ThemeManager.TEXT_DARK);

        btnWhiteUp.addActionListener(e -> handleUserAction("백기올려", btnWhiteUp));
        btnWhiteDown.addActionListener(e -> handleUserAction("백기내려", btnWhiteDown));

        pnlWhiteBtns.add(btnWhiteUp);
        pnlWhiteBtns.add(btnWhiteDown);
        lblWhiteFlag = createFlagLabel("/images/flaggame/whiteflag.png", "백기");
        pnlRight.add(pnlWhiteBtns);
        pnlRight.add(lblWhiteFlag);

        pnlGameBody.add(pnlLeft);
        pnlGameBody.add(pnlInputSlots);
        pnlGameBody.add(pnlRight);

        pnlCenter.add(pnlGameBody);
        add(pnlCenter, BorderLayout.CENTER);
    }

    private void updateRoundDisplay() {
        if (lblRound != null) {
            lblRound.setText("Round: " + roundCount + " / " + MAX_ROUNDS);
        }
    }

    private void startNewRound() {
        if (roundCount >= MAX_ROUNDS) {
            endGame();
            return;
        }
        roundCount++;
        updateRoundDisplay();
        lblFeedback.setText("");
        stepIndex = 0;

        for (int i = 0; i < 4; i++) {
            userInputs[i] = "무입력";
            if (inputSlots[i] != null) {
                inputSlots[i].removeAll();
                inputSlots[i].revalidate();
                inputSlots[i].repaint();
            }
        }

        // 1번째, 3번째 칸 랜덤 생성
        currentRoundFlags[0] = flags[random.nextInt(flags.length)];
        currentRoundFlags[2] = flags[random.nextInt(flags.length)];

        // 2번째 칸은 actions, 4번째 칸은 lastAction 배열 사용
        currentRoundActions[1] = actions[random.nextInt(actions.length)];
        currentRoundActions[3] = lastAction[random.nextInt(lastAction.length)];

        for (int i = 0; i < 4; i++) {
            String cardText = "";
            if (i == 0 || i == 2) {
                cardText = currentRoundFlags[i];
            } else {
                cardText = currentRoundActions[i];
                int flagIndex = (i == 1) ? 0 : 2;
                currentRoundFlags[i] = currentRoundFlags[flagIndex];
                correctAnswers[i] = currentRoundFlags[flagIndex] + currentRoundActions[i];
            }

            if (wordCardPanels[i] != null) {
                wordCardPanels[i].removeAll();
                JLabel lblWord = new JLabel(cardText, SwingConstants.CENTER);
                lblWord.setFont(ThemeManager.titleFont(16));
                lblWord.setForeground(ThemeManager.TEXT_DARK);

                wordCardPanels[i].setLayout(new GridBagLayout());
                wordCardPanels[i].add(lblWord);
                wordCardPanels[i].revalidate();
                wordCardPanels[i].repaint();
            }
        }

        currentPhase = GamePhase.SHOWING;
        gameLoopTimer.start();
    }

    private void processShowingPhase() {
        if (stepIndex < 4) {
            if (stepIndex > 0) {
                highlightWordCard(stepIndex - 1, false);
            }
            highlightWordCard(stepIndex, true);
            stepIndex++;
        } else {
            highlightWordCard(3, false);
            stepIndex = 0;
            currentPhase = GamePhase.WAITING;
        }
    }

    private void processWaitingPhase() {
        if (stepIndex < 4) {
            if (stepIndex > 0) {
                highlightInputSlot(stepIndex - 1, false);
            }
            highlightInputSlot(stepIndex, true);

            if (stepIndex == 1 || stepIndex == 3) {
                String input = userInputs[stepIndex];
                String action = currentRoundActions[stepIndex];

                boolean isCorrect = false;

                // "올리지 말고, 내리지 말고, 올리지 마, 내리지 마" 명령일 때는 무입력이 정답
                if (action.contains("마") || action.contains("말고")) {
                    if (input.equals("무입력")) {
                        isCorrect = true;
                    }
                } else {
                    if (input.equals(correctAnswers[stepIndex])) {
                        isCorrect = true;
                    }
                }

                if (isCorrect) {
                    lblFeedback.setForeground(new Color(46, 204, 113));
                    lblFeedback.setText("정답!");
                } else {
                    lblFeedback.setForeground(Color.RED);
                    lblFeedback.setText("오답!");
                    missCount++;
                }
            }
            stepIndex++;
        } else {
            highlightInputSlot(3, false);
            stepIndex = 0;
            startNewRound();
        }
    }

    private void handleUserAction(String actionCommand, ThemeManager.CircleButton sourceBtn) {
        if (currentPhase == GamePhase.WAITING) {
            if (stepIndex == 1 || stepIndex == 3) {
                userInputs[stepIndex] = actionCommand;

                if (inputSlots[stepIndex] != null) {
                    JPanel slot = inputSlots[stepIndex];
                    slot.removeAll();
                    slot.setLayout(new GridBagLayout());

                    ThemeManager.CircleButton clonedBtn = new ThemeManager.CircleButton(
                            sourceBtn.getText(),
                            sourceBtn.getBackground(),
                            ThemeManager.LINE_GRAY,
                            sourceBtn.getForeground()
                    );
                    clonedBtn.setPreferredSize(new Dimension(25, 25));
                    slot.add(clonedBtn);
                    slot.revalidate();
                    slot.repaint();
                }

                if (actionCommand.equals("청기올려")) {
                    updateFlagImage(lblBlueFlag, "/images/flaggame/blueflagup.png", "청기 (올림)");
                } else if (actionCommand.equals("청기내려")) {
                    updateFlagImage(lblBlueFlag, "/images/flaggame/blueflag.png", "청기 (내림)");
                } else if (actionCommand.equals("백기올려")) {
                    updateFlagImage(lblWhiteFlag, "/images/flaggame/whiteflagup.png", "백기 (올림)");
                } else if (actionCommand.equals("백기내려")) {
                    updateFlagImage(lblWhiteFlag, "/images/flaggame/whiteflag.png", "백기 (내림)");
                }
            }
        }
    }

    private void updateFlagImage(JLabel label, String fileName, String fallbackText) {
        try {
            java.net.URL imgUrl = getClass().getResource(fileName);
            if (imgUrl != null) {
                ImageIcon originalIcon = new ImageIcon(imgUrl);
                Image scaledImg = originalIcon.getImage().getScaledInstance(100, 130, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledImg));
            } else {
                label.setText(fallbackText);
            }
        } catch (Exception e) {
            label.setText(fallbackText);
        }
    }

    private void endGame() {
        gameLoopTimer.stop();
        currentPhase = GamePhase.IDLE;

        // 최종 점수 산출 (100점에서 미스당 10점 차감, 최소 0점)
        int finalScore = Math.max(0, 100 - (missCount * 10));

        // 플레이 소요 시간 계산 (초 단위)
        int playTimeSec = (int) ((System.currentTimeMillis() - gameStartTime) / 1000);

        // 데이터베이스에 점수 저장 호출
        saveScoreToDB(finalScore, playTimeSec);

        removeAll();
        setLayout(new GridBagLayout());

        JLabel lblResult = new JLabel("게임 종료! 최종 점수: " + finalScore + "점 (오답 횟수: " + missCount + "회)", SwingConstants.CENTER);
        lblResult.setFont(ThemeManager.titleFont(20));
        lblResult.setForeground(ThemeManager.TEXT_DARK);

        add(lblResult);
        revalidate();
        repaint();
    }

    /**
     * 청기백기 게임 결과를 데이터베이스에 저장하는 메서드 (game_id = 5)
     */
    private void saveScoreToDB(int finalScore, int playTimeSec) {
        model.Elder currentElder = view.SessionContext.getInstance().getCurrentMember();
        Integer seniorId = (currentElder != null) ? currentElder.getSeniorId() : 1;

        String sql = "INSERT INTO play_record (senior_id, game_id, difficulty, play_time_sec, correct_count, error_count, base_score, final_score, converted_score, is_valid, played_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1, NOW())";

        try (java.sql.Connection conn = dao.DBUtil.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // 난이도 코드 매핑 (0 -> 1, 1 -> 2, 2 -> 3)
            int diffCode = currentDifficulty + 1;

            int correctCount = MAX_ROUNDS - missCount;
            if (correctCount < 0) correctCount = 0;

            pstmt.setInt(1, seniorId);
            pstmt.setInt(2, 5);              // game_id (청기백기 게임 번호: 5)
            pstmt.setInt(3, diffCode);
            pstmt.setInt(4, playTimeSec);
            pstmt.setInt(5, correctCount);
            pstmt.setInt(6, missCount);
            pstmt.setInt(7, 100);
            pstmt.setInt(8, finalScore);
            pstmt.setInt(9, finalScore);

            pstmt.executeUpdate();
            System.out.println("청기백기 점수 저장 성공!");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("청기백기 점수 저장 실패: " + e.getMessage());
        }
    }

    private void highlightWordCard(int index, boolean highlight) {
        Color color = highlight ? new Color(74, 144, 226) : ThemeManager.LINE_GRAY;
        int thickness = highlight ? 2 : 1;
        if (wordCardPanels[index] != null) {
            ThemeManager.RoundedPanel card = (ThemeManager.RoundedPanel) wordCardPanels[index];
            card.setBorderColor(color);
            card.setBorderWidth(thickness);
            card.repaint();
        }
    }

    private void highlightInputSlot(int index, boolean highlight) {
        Color color = highlight ? new Color(74, 144, 226) : ThemeManager.LINE_GRAY;
        int thickness = highlight ? 2 : 1;
        if (inputSlots[index] != null) {
            ThemeManager.RoundedPanel slot = (ThemeManager.RoundedPanel) inputSlots[index];
            slot.setBorderColor(color);
            slot.setBorderWidth(thickness);
            slot.repaint();
        }
    }

    private JLabel createFlagLabel(String fileName, String fallbackText) {
        JLabel label = new JLabel();
        label.setHorizontalAlignment(SwingConstants.CENTER);
        try {
            java.net.URL imgUrl = getClass().getResource(fileName);
            if (imgUrl != null) {
                ImageIcon originalIcon = new ImageIcon(imgUrl);
                Image scaledImg = originalIcon.getImage().getScaledInstance(100, 130, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledImg));
            } else {
                label.setText(fallbackText);
                label.setFont(ThemeManager.titleFont(16));
                label.setForeground(ThemeManager.TEXT_DARK);
                label.setPreferredSize(new Dimension(100, 130));
            }
        } catch (Exception e) {
            label.setText(fallbackText);
            label.setPreferredSize(new Dimension(100, 130));
        }
        return label;
    }
}