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
    private JLabel lblFeedback; // 2-1. 정답/오답 피드백 표시용 라벨
    private JPanel pnlWordCards;

    private ThemeManager.CircleButton btnBlueUp;
    private ThemeManager.CircleButton btnBlueDown;
    private ThemeManager.CircleButton btnWhiteUp;
    private ThemeManager.CircleButton btnWhiteDown;

    private JPanel[] wordCardPanels = new JPanel[4];
    private JPanel[] inputSlots = new JPanel[4];

    private String[] flags = {"청기", "백기"};
    private String[] actions = new String[]{};
    private String[] lastAction = {"올려", "내려", "올리지 마", "내리지 마"}; // 3. 4번째 칸 전용 배열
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

    private final int MAX_ROUNDS = 10;
    private int gameSpeed = 0;

    private String[] currentRoundFlags = new String[4];
    private String[] currentRoundActions = new String[4];
    private String[] correctAnswers = new String[4];
    private String[] userInputs = new String[4];

    // 4. 깃발 이미지 표시를 위한 JLabel 참조 관리 (왼쪽: 청기, 오른쪽: 백기)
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
        score = 100;
        missCount = 0;
        roundCount = 0;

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

        // 2-1. 정답/오답 피드백 표시용 라벨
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
        lblBlueFlag = createFlagLabel("/images/flaggame/blueflag.png", "청기"); // 기본 내린 상태 이미지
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
        lblWhiteFlag = createFlagLabel("/images/flaggame/whiteflag.png", "백기"); // 기본 내린 상태 이미지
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
        lblFeedback.setText(""); // 피드백 초기화
        stepIndex = 0;

        for (int i = 0; i < 4; i++) {
            userInputs[i] = "무입력";
            // 입력 슬롯 내용 초기화
            if (inputSlots[i] != null) {
                inputSlots[i].removeAll();
                inputSlots[i].revalidate();
                inputSlots[i].repaint();
            }
        }

        // 2. 1번째, 3번째 칸 랜덤 생성
        currentRoundFlags[0] = flags[random.nextInt(flags.length)];
        currentRoundFlags[2] = flags[random.nextInt(flags.length)];

        // 3. 2번째 칸은 actions, 4번째 칸은 lastAction 배열 사용
        currentRoundActions[1] = actions[random.nextInt(actions.length)];
        currentRoundActions[3] = lastAction[random.nextInt(lastAction.length)];

        for (int i = 0; i < 4; i++) {
            String cardText = "";
            if (i == 0 || i == 2) {
                cardText = currentRoundFlags[i];
            } else {
                cardText = currentRoundActions[i];
                int flagIndex = (i == 1) ? 0 : 2;
                currentRoundFlags[i] = currentRoundFlags[flagIndex]; // 내부 편의상 깃발 매칭 저장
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
                String flagName = currentRoundFlags[stepIndex];

                boolean isCorrect = false;

                // 2. "올리지 말고, 내리지 말고, 올리지 마, 내리지 마" 명령일 때는 버튼을 안 누르는 것("무입력")이 정답
                if (action.contains("마") || action.contains("말고")) {
                    if (input.equals("무입력")) {
                        isCorrect = true;
                    }
                } else {
                    // 일반 명령인 경우 입력값이 정답과 일치해야 함
                    if (input.equals(correctAnswers[stepIndex])) {
                        isCorrect = true;
                    }
                }

                // 2-1. 정답/오답 판정 결과를 라벨에 바로 표시
                if (isCorrect) {
                    lblFeedback.setForeground(new Color(46, 204, 113)); // 초록색 (정답)
                    lblFeedback.setText("정답!");
                } else {
                    lblFeedback.setForeground(Color.RED); // 빨간색 (오답)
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

    /**
     * 1. 유저가 버튼을 누를 때 해당 inputslot에 복제된 버튼의 텍스트/모양을 띄워줌 + 4. 이미지 변경 적용
     */
    private void handleUserAction(String actionCommand, ThemeManager.CircleButton sourceBtn) {
        if (currentPhase == GamePhase.WAITING) {
            if (stepIndex == 1 || stepIndex == 3) {
                userInputs[stepIndex] = actionCommand;

                // 1. inputSlot에 누른 버튼 형태 표시
                if (inputSlots[stepIndex] != null) {
                    JPanel slot = inputSlots[stepIndex];
                    slot.removeAll();
                    slot.setLayout(new GridBagLayout());

                    // 기존 버튼 컴포넌트를 그대로 복제해서 슬롯에 축소 표현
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

                // 4. 올릴 때/내릴 때 깃발 이미지 변경 처리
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

    /**
     * 4. 깃발 이미지 경로를 동적으로 변경하는 헬퍼 메서드
     */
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

        int finalScore = Math.max(0, 100 - (missCount * 10));

        removeAll();
        setLayout(new GridBagLayout());

        JLabel lblResult = new JLabel("게임 종료! 최종 점수: " + finalScore + "점 (오답 횟수: " + missCount + "회)", SwingConstants.CENTER);
        lblResult.setFont(ThemeManager.titleFont(20));
        lblResult.setForeground(ThemeManager.TEXT_DARK);

        add(lblResult);
        revalidate();
        repaint();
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