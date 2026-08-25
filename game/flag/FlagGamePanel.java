package game.flag;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

import game.GameDifficultyPanel;
import view.MainFrame;
import view.ThemeManager;

public class FlagGamePanel extends JPanel {

    private static final int BASE_W = 900;
    private static final int BASE_H = 600;

    // 인트로 화면 반응형 처리를 위해 필드로 저장
    private JLabel introTitle;
    private JLabel introDescription;
    private ThemeManager.RoundedButton introStartBtn;
    private JPanel introButtonPanel;
    private boolean showingIntro = false;

    private final MainFrame mainFrame;
    private JLabel lblTitle;
    private JLabel lblRound;
    private JLabel lblFeedback;
    private JPanel pnlWordCards;

    private ThemeManager.CircleButton btnBlueUp;
    private ThemeManager.CircleButton btnBlueDown;
    private ThemeManager.CircleButton btnWhiteUp;
    private ThemeManager.CircleButton btnWhiteDown;

    private JPanel[] wordCardPanels = new JPanel[4];
    private JPanel[] inputSlots = new JPanel[4];

    private String[] flags = {"청기", "백기"};
    private String[] actions = new String[]{};
    private String[] lastAction = {"올려", "내려", "올리지 마", "내리지 마"};
    private Random random = new Random();

    // 메인 카드 패널 (다른 화면들과 동일한 둥근 크림색 배경)
    private ThemeManager.RoundedPanel mainCard;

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

    private JLabel lblBlueFlag;
    private JLabel lblWhiteFlag;

    public FlagGamePanel(MainFrame mainFrame, boolean skipIntro) {
        this.mainFrame = mainFrame;

        // 바깥 배경
        setBackground(ThemeManager.DARK_BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 메인 둥근 크림색 카드 생성
        mainCard = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        mainCard.setLayout(new BorderLayout(10, 10));
        mainCard.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        add(mainCard, BorderLayout.CENTER);

        if (skipIntro) {
            showDifficultyScreen();
        } else {
            showIntroScreen();
        }

        initGameTimer();

        // 🌟 화면 크기 변경 감지 (인트로 화면일 때만 폰트/여백 스케일링)
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (showingIntro) resizeIntroComponents();
            }
        });
    }

    // 🌟 FocusIntroPanel/IntroPanel과 동일한 레이아웃(제목-설명-버튼)으로 직접 구성.
    // mainCard 자체가 이미 둥근 크림색 카드라서, 여기서 카드를 또 만들지 않고 내용만 채움.
    private void showIntroScreen() {
        showingIntro = true;
        mainCard.removeAll();
        mainCard.setBorder(BorderFactory.createEmptyBorder(50, 70, 50, 70));
        mainCard.setLayout(new BorderLayout());

        introTitle = new JLabel("집행기능 | 청기 백기", SwingConstants.CENTER);
        introTitle.setFont(ThemeManager.titleFont(56));
        introTitle.setForeground(ThemeManager.TEXT_DARK);
        introTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));

        introDescription = new JLabel(
                "<html><center>"
                        + "청기·백기 지시에 따라<br>"
                        + "<b>맞는 깃발만</b> 올리고 내리는 게임!<br><br>"
                        + "'올리지 마', '내리지 마' 지시엔<br>"
                        + "아무것도 <b>누르지 않아야</b> 성공!"
                        + "</center></html>",
                SwingConstants.CENTER
        );
        introDescription.setFont(ThemeManager.bodyFont(28));
        introDescription.setForeground(ThemeManager.TEXT_DARK);

        JPanel descriptionWrap = new JPanel(new GridBagLayout());
        descriptionWrap.setOpaque(false);
        descriptionWrap.add(introDescription);

        introStartBtn = new ThemeManager.RoundedButton(
                "게임시작", ThemeManager.MAIN_GREEN, Color.WHITE);
        introStartBtn.setFont(ThemeManager.titleFont(38));
        introStartBtn.setBorder(BorderFactory.createEmptyBorder(26, 70, 26, 70));
        introStartBtn.addActionListener(e -> showDifficultyScreen());

        introButtonPanel = new JPanel();
        introButtonPanel.setOpaque(false);
        introButtonPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
        introButtonPanel.add(introStartBtn);

        mainCard.add(introTitle, BorderLayout.NORTH);
        mainCard.add(descriptionWrap, BorderLayout.CENTER);
        mainCard.add(introButtonPanel, BorderLayout.SOUTH);

        mainCard.revalidate();
        mainCard.repaint();

        resizeIntroComponents(); // 현재 창 크기에 맞춰 즉시 한 번 반영
    }

    // 🌟 WordIntroPanel/PictureIntroPanel과 동일한 반응형 스케일링
    private void resizeIntroComponents() {
        if (introTitle == null || getWidth() == 0 || getHeight() == 0) return;

        double scale = Math.min(getWidth() / (double) BASE_W, getHeight() / (double) BASE_H);
        if (scale < 0.7) scale = 0.7;

        introTitle.setFont(ThemeManager.titleFont((int) (56 * scale)));
        introTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, (int) (40 * scale), 0));

        introDescription.setFont(ThemeManager.bodyFont((int) (28 * scale)));

        introStartBtn.setFont(ThemeManager.titleFont((int) (38 * scale)));
        introStartBtn.setBorder(BorderFactory.createEmptyBorder(
                (int) (26 * scale), (int) (70 * scale), (int) (26 * scale), (int) (70 * scale)));

        mainCard.setBorder(BorderFactory.createEmptyBorder(
                (int) (50 * scale), (int) (70 * scale), (int) (50 * scale), (int) (70 * scale)));

        introButtonPanel.setBorder(BorderFactory.createEmptyBorder((int) (50 * scale), 0, 0, 0));

        mainCard.revalidate();
        mainCard.repaint();
    }

    private void showDifficultyScreen() {
        showingIntro = false;
        mainCard.removeAll();
        mainCard.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        mainCard.setLayout(new BorderLayout(10, 10));

        GameDifficultyPanel difficultyPanel = GameDifficultyPanel.createFor("flag", selectedIdx -> {
            startGame(selectedIdx);
        });

        mainCard.add(difficultyPanel, BorderLayout.CENTER);
        mainCard.revalidate();
        mainCard.repaint();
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
                gameSpeed = 2500;
                gameLoopTimer.setDelay(gameSpeed);
                break;
            case 1:
                actions = new String[]{"올려", "내려", "올리지 마", "내리지 마"};
                gameSpeed = 1500;
                gameLoopTimer.setDelay(gameSpeed);
                break;
            case 2:
            default:
                actions = new String[]{"올려", "내려", "올리지 말고", "내리지 말고", "올리지 마", "내리지 마"};
                gameSpeed = 800;
                gameLoopTimer.setDelay(gameSpeed);
                break;
        }

        mainCard.removeAll();
        mainCard.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        initGamePlayUI();
        mainCard.revalidate();
        mainCard.repaint();

        startNewRound();
    }

    private void initGamePlayUI() {
        mainCard.setLayout(new BorderLayout(10, 10));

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

        mainCard.add(pnlNorth, BorderLayout.NORTH);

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
        btnBlueUp.setPreferredSize(new Dimension(45,45));
        btnBlueDown.setPreferredSize(new Dimension(45,45));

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
        btnWhiteUp.setPreferredSize(new Dimension(45,45));
        btnWhiteDown.setPreferredSize(new Dimension(45,45));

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
        mainCard.add(pnlCenter, BorderLayout.CENTER);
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

        currentRoundFlags[0] = flags[random.nextInt(flags.length)];
        currentRoundFlags[2] = flags[random.nextInt(flags.length)];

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
                String flagName = currentRoundFlags[stepIndex];

                boolean isCorrect = false;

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
                    clonedBtn.setPreferredSize(new Dimension(45, 45));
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

        int finalScore = Math.max(0, 100 - (missCount * 10));

        mainCard.removeAll();
        mainCard.setLayout(new GridBagLayout());

        JLabel lblResult = new JLabel("게임 종료! 최종 점수: " + finalScore + "점 (오답 횟수: " + missCount + "회)", SwingConstants.CENTER);
        lblResult.setFont(ThemeManager.titleFont(20));
        lblResult.setForeground(ThemeManager.TEXT_DARK);

        mainCard.add(lblResult);
        mainCard.revalidate();
        mainCard.repaint();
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