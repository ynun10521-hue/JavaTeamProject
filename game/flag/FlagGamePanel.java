package game.flag;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

import game.GameDifficultyPanel;
import game.GameResultPanel;
import game.SoundManager;
import view.HelpIcon;
import view.MainFrame;
import view.ThemeManager;

public class FlagGamePanel extends JPanel {

    private static final int BASE_W = 900;
    private static final int BASE_H = 600;

    private JLabel introTitle;
    private JPanel introTitlePanel;
    private JLabel introDescription;
    private ThemeManager.RoundedButton introStartBtn;
    private JPanel introButtonPanel;
    private boolean showingIntro = false;
    private boolean showingGamePlay = false;

    private final MainFrame mainFrame;
    private int selectedIdx = 0;
    private JLabel lblRound;
    private JLabel lblFeedback;
    private JLabel lblRoundTime;
    private JPanel pnlWordCards;

    private ArrowButton btnBlueUp;
    private ArrowButton btnBlueDown;
    private ArrowButton btnWhiteUp;
    private ArrowButton btnWhiteDown;

    private JPanel[] wordCardPanels = new JPanel[2];
    private JPanel[] inputSlots = new JPanel[2];

    private String[] flags = {"청기", "백기"};
    private String[] actions = new String[]{};
    private String[] lastAction = {"올려", "내려", "올리지 마", "내리지 마"};
    private Random random = new Random();

    private ThemeManager.RoundedPanel mainCard;

    private Timer roundTimer;
    private int playTimeSeconds;

    private static final int[] ANSWER_TIME_SEC = {6, 4, 3};

    private enum GamePhase {
        IDLE,
        ANSWERING
    }

    private GamePhase currentPhase = GamePhase.IDLE;

    private int goodCount = 0;
    private int missCount = 0;
    private int roundCount = 0;
    private long startTime;

    private final int MAX_ROUNDS = 10;
    private int remainingRoundTime;
    private int currentHighlightIndex = -1;

    private String[] roundFlag = new String[2];
    private String[] roundAction = new String[2];
    private String[] correctAnswers = new String[2];
    private String[] userInputs = new String[2];

    private JLabel lblBlueFlag;
    private JLabel lblWhiteFlag;

    // 원본 디자인 비율 감안한 기준 크기
    private static final int FLAG_IMG_W = 150;
    private static final int FLAG_IMG_H = 190;
    private static final int WORD_CARD_W = 250;
    private static final int WORD_CARD_H = 130;
    private static final int CIRCLE_BTN_SIZE = 90;
    private static final int INPUT_SLOT_SIZE = 90;

    public FlagGamePanel(MainFrame mainFrame, boolean skipIntro) {
        this.mainFrame = mainFrame;

        setBackground(ThemeManager.DARK_BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        mainCard = new ThemeManager.RoundedPanel(ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        mainCard.setLayout(new BorderLayout(10, 10));
        mainCard.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        add(mainCard, BorderLayout.CENTER);

        if (skipIntro) {
            showDifficultyScreen();
        } else {
            showIntroScreen();
        }

        initGameTimer();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (showingIntro) resizeIntroComponents();
                else if (showingGamePlay) resizeGameplayComponents();
            }
        });
    }

    private void showIntroScreen() {
        showingIntro = true;
        showingGamePlay = false;
        mainCard.removeAll();
        mainCard.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        mainCard.setLayout(new BorderLayout());

        introTitle = new JLabel("집행기능 | 청기 백기", SwingConstants.CENTER);
        introTitle.setFont(ThemeManager.titleFont(56));
        introTitle.setForeground(ThemeManager.TEXT_DARK);

        // 제목 옆 이미지
        ImageIcon originalIcon = new ImageIcon(getClass().getResource("/images/images.flaggame/flaggame.png"));
        Image resizedImage = originalIcon.getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH);
        JLabel introTitleIcon = new JLabel(new ImageIcon(resizedImage));

        // 제목 + 이미지
        introTitlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        introTitlePanel.setOpaque(false);
        introTitlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));
        introTitlePanel.add(introTitle);
        introTitlePanel.add(introTitleIcon);
        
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

        introStartBtn = new ThemeManager.RoundedButton("게임시작", ThemeManager.MAIN_GREEN, Color.WHITE);
        introStartBtn.setFont(ThemeManager.titleFont(36));
        introStartBtn.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));
        introStartBtn.addActionListener(e -> showDifficultyScreen());

        introButtonPanel = new JPanel();
        introButtonPanel.setOpaque(false);
        introButtonPanel.add(introStartBtn);

        mainCard.add(introTitlePanel, BorderLayout.NORTH);
        mainCard.add(descriptionWrap, BorderLayout.CENTER);
        mainCard.add(introButtonPanel, BorderLayout.SOUTH);

        mainCard.revalidate();
        mainCard.repaint();

        resizeIntroComponents();
    }

    private void resizeIntroComponents() {
        if (introTitle == null || getWidth() == 0 || getHeight() == 0) return;

        double scale = Math.min(getWidth() / (double) BASE_W, getHeight() / (double) BASE_H);
        if (scale < 0.7) scale = 0.7;

        introTitle.setFont(ThemeManager.titleFont((int) (56 * scale)));
        introTitlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, (int) (40 * scale), 0));
        introDescription.setFont(ThemeManager.bodyFont((int) (28 * scale)));
        introStartBtn.setFont(ThemeManager.titleFont((int) (36 * scale)));

        mainCard.revalidate();
        mainCard.repaint();
    }

    private void showDifficultyScreen() {
        showingIntro = false;
        showingGamePlay = false;
        mainCard.removeAll();
        mainCard.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        mainCard.setLayout(new BorderLayout(10, 10));

        GameDifficultyPanel difficultyPanel = GameDifficultyPanel.createFor("flag", selectedIdx -> {
            startGame(selectedIdx);
        });

        mainCard.add(difficultyPanel, BorderLayout.CENTER);
        mainCard.revalidate();
        mainCard.repaint();
    }

    private void initGameTimer() {
        roundTimer = new Timer(1000, e -> {
            if (currentPhase != GamePhase.ANSWERING) return;

            remainingRoundTime--;
            updateRoundTimeLabel();

            int half = ANSWER_TIME_SEC[selectedIdx] / 2;
            if (remainingRoundTime == half && currentHighlightIndex == 0) {
                highlightPair(1);
            }

            if (remainingRoundTime <= 0) {
                finishRound();
            }
        });
    }

    public void startGame(int difficulty) {
        this.selectedIdx = difficulty;
        missCount = 0;
        goodCount = 0;
        roundCount = 0;
        startTime = System.currentTimeMillis();

        switch (difficulty) {
            case 0:
                actions = new String[]{"올려", "내려"};
                break;
            case 1:
                actions = new String[]{"올려", "내려", "올리지 마", "내리지 마"};
                break;
            case 2:
            default:
                actions = new String[]{"올려", "내려", "올리지 말고", "내리지 말고", "올리지 마", "내리지 마"};
                break;
        }

        mainCard.removeAll();
        mainCard.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        initGamePlayUI();
        mainCard.revalidate();
        mainCard.repaint();

        showingIntro = false;
        showingGamePlay = true;
        resizeGameplayComponents();

        startNewRound();
    }

    private void initGamePlayUI() {
        mainCard.setLayout(new BorderLayout(0, 5));

        JPanel pnlNorth = new JPanel(new GridLayout(2, 1, 0, 2));
        pnlNorth.setOpaque(false);

        JLabel lblTitle = new JLabel("청 기 백 기", SwingConstants.CENTER);
        lblTitle.setFont(ThemeManager.titleFont(32));
        lblTitle.setForeground(ThemeManager.TEXT_DARK);

        // 도움말 아이콘: 청기/백기 게임 규칙 안내
        HelpIcon helpIcon = new HelpIcon(
                "- 청기·백기 지시에 따라 맞는 깃발만 올리고 내리세요.<br>"
                        + "- '올리지 마', '내리지 마' 지시엔 아무것도 누르지 않아야 정답입니다."
        );

        JPanel pnlTitleRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        pnlTitleRow.setOpaque(false);
        pnlTitleRow.add(lblTitle);
        pnlTitleRow.add(helpIcon);
        pnlNorth.add(pnlTitleRow);

        JPanel pnlSubInfo = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        pnlSubInfo.setOpaque(false);

        lblRound = new JLabel("Round: 1 / 10");
        lblRound.setFont(ThemeManager.titleFont(22));
        lblRound.setForeground(ThemeManager.TEXT_DARK);

        lblRoundTime = new JLabel("남은시간: 0초");
        lblRoundTime.setFont(ThemeManager.titleFont(22));
        lblRoundTime.setForeground(ThemeManager.TEXT_DARK);

        lblFeedback = new JLabel("");
        lblFeedback.setFont(ThemeManager.titleFont(22));
        lblFeedback.setForeground(Color.RED);

        pnlSubInfo.add(lblRound);
        pnlSubInfo.add(lblRoundTime);
        pnlSubInfo.add(lblFeedback);

        pnlNorth.add(pnlSubInfo);
        mainCard.add(pnlNorth, BorderLayout.NORTH);

        JPanel pnlCenter = new JPanel(new GridBagLayout());
        pnlCenter.setOpaque(false);
        GridBagConstraints gbcCenter = new GridBagConstraints();
        gbcCenter.fill = GridBagConstraints.BOTH;
        gbcCenter.weightx = 1.0;

        pnlWordCards = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        pnlWordCards.setOpaque(false);

        for (int i = 0; i < 2; i++) {
            ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                    Color.WHITE, ThemeManager.LINE_GRAY, 1, ThemeManager.ARC_SMALL
            );
            card.setPreferredSize(new Dimension(WORD_CARD_W, WORD_CARD_H));
            wordCardPanels[i] = card;
            pnlWordCards.add(card);
        }

        gbcCenter.gridy = 0;
        gbcCenter.weighty = 0.35;
        pnlCenter.add(pnlWordCards, gbcCenter);

        JPanel pnlGameBody = new JPanel(new GridBagLayout());
        pnlGameBody.setOpaque(false);
        GridBagConstraints gbcBody = new GridBagConstraints();
        gbcBody.fill = GridBagConstraints.BOTH;
        gbcBody.weighty = 1.0;

        JPanel pnlLeft = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        pnlLeft.setOpaque(false);

        lblBlueFlag = createFlagLabel("/images/images.flaggame/blueflag.png", "청기");
        JPanel pnlBlueBtns = new JPanel(new GridLayout(2, 1, 0, 15));

        pnlBlueBtns.setOpaque(false);
        btnBlueUp = new ArrowButton(true, new Color(30, 80, 220));
        btnBlueDown = new ArrowButton(false, new Color(30, 80, 220));
        btnBlueUp.setPreferredSize(new Dimension(CIRCLE_BTN_SIZE, CIRCLE_BTN_SIZE));
        btnBlueDown.setPreferredSize(new Dimension(CIRCLE_BTN_SIZE, CIRCLE_BTN_SIZE));

        btnBlueUp.addActionListener(e -> handleUserAction("청기올려", btnBlueUp));
        btnBlueDown.addActionListener(e -> handleUserAction("청기내려", btnBlueDown));

        pnlBlueBtns.add(btnBlueUp);
        pnlBlueBtns.add(btnBlueDown);
        pnlLeft.add(lblBlueFlag);
        pnlLeft.add(pnlBlueBtns);

        JPanel pnlInputSlots = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 25));
        pnlInputSlots.setOpaque(false);
        for (int i = 0; i < 2; i++) {
            JPanel slot = new ThemeManager.RoundedPanel(Color.WHITE, ThemeManager.LINE_GRAY, 1, ThemeManager.ARC_SMALL);
            slot.setPreferredSize(new Dimension(INPUT_SLOT_SIZE, INPUT_SLOT_SIZE));
            inputSlots[i] = slot;
            pnlInputSlots.add(slot);
        }

        JPanel pnlRight = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        pnlRight.setOpaque(false);
        JPanel pnlWhiteBtns = new JPanel(new GridLayout(2, 1, 0, 15));
        pnlWhiteBtns.setOpaque(false);
        btnWhiteUp = new ArrowButton(true, new Color(90, 90, 90));
        btnWhiteDown = new ArrowButton(false, new Color(90, 90, 90));
        btnWhiteUp.setPreferredSize(new Dimension(CIRCLE_BTN_SIZE, CIRCLE_BTN_SIZE));
        btnWhiteDown.setPreferredSize(new Dimension(CIRCLE_BTN_SIZE, CIRCLE_BTN_SIZE));

        btnWhiteUp.addActionListener(e -> handleUserAction("백기올려", btnWhiteUp));
        btnWhiteDown.addActionListener(e -> handleUserAction("백기내려", btnWhiteDown));

        pnlWhiteBtns.add(btnWhiteUp);
        pnlWhiteBtns.add(btnWhiteDown);
        lblWhiteFlag = createFlagLabel("/images/images.flaggame/whiteflag.png", "백기");
        pnlRight.add(pnlWhiteBtns);
        pnlRight.add(lblWhiteFlag);

        gbcBody.weightx = 0.38; gbcBody.gridx = 0; pnlGameBody.add(pnlLeft, gbcBody);
        gbcBody.weightx = 0.24; gbcBody.gridx = 1; pnlGameBody.add(pnlInputSlots, gbcBody);
        gbcBody.weightx = 0.38; gbcBody.gridx = 2; pnlGameBody.add(pnlRight, gbcBody);

        gbcCenter.gridy = 1;
        gbcCenter.weighty = 0.65;
        pnlCenter.add(pnlGameBody, gbcCenter);

        mainCard.add(pnlCenter, BorderLayout.CENTER);
    }

    private void updateRoundDisplay() {
        if (lblRound != null) {
            lblRound.setText("Round: " + roundCount + " / " + MAX_ROUNDS);
        }
    }

    private void resizeGameplayComponents() {
        if (wordCardPanels[0] == null || getWidth() == 0 || getHeight() == 0) return;

        double scale = Math.min(getWidth() / (double) BASE_W, getHeight() / (double) BASE_H);
        if (scale < 0.65) scale = 0.65;

        lblRound.setFont(ThemeManager.titleFont((int) (22 * scale)));
        lblRoundTime.setFont(ThemeManager.titleFont((int) (22 * scale)));
        lblFeedback.setFont(ThemeManager.titleFont((int) (22 * scale)));

        Dimension cardSize = new Dimension((int) (WORD_CARD_W * scale), (int) (WORD_CARD_H * scale));
        for (JPanel card : wordCardPanels) {
            if (card == null) continue;
            card.setPreferredSize(cardSize);
            if (card.getComponentCount() > 0 && card.getComponent(0) instanceof JLabel) {
                ((JLabel) card.getComponent(0)).setFont(ThemeManager.titleFont((int) (25 * scale)));
            }
        }

        Dimension slotSize = new Dimension((int) (INPUT_SLOT_SIZE * scale), (int) (INPUT_SLOT_SIZE * scale));
        for (JPanel slot : inputSlots) {
            if (slot != null) slot.setPreferredSize(slotSize);
        }

        Dimension btnSize = new Dimension((int) (CIRCLE_BTN_SIZE * scale), (int) (CIRCLE_BTN_SIZE * scale));
        btnBlueUp.setPreferredSize(btnSize);
        btnBlueDown.setPreferredSize(btnSize);
        btnWhiteUp.setPreferredSize(btnSize);
        btnWhiteDown.setPreferredSize(btnSize);

        updateFlagImage(lblBlueFlag, "/images/images.flaggame/blueflag.png", "청기");
        updateFlagImage(lblWhiteFlag, "/images/images.flaggame/whiteflag.png", "백기");

        mainCard.revalidate();
        mainCard.repaint();
    }

    private void updateRoundTimeLabel() {
        if (lblRoundTime != null) {
            lblRoundTime.setText("남은시간: " + remainingRoundTime + "초");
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

        for (int i = 0; i < 2; i++) {
            userInputs[i] = "무입력";
            if (inputSlots[i] != null) {
                inputSlots[i].removeAll();
                inputSlots[i].revalidate();
                inputSlots[i].repaint();
            }
        }

        roundFlag[0] = flags[random.nextInt(flags.length)];
        roundFlag[1] = flags[random.nextInt(flags.length)];

        roundAction[0] = actions[random.nextInt(actions.length)];
        roundAction[1] = lastAction[random.nextInt(lastAction.length)];

        for (int i = 0; i < 2; i++) {
            correctAnswers[i] = roundFlag[i] + roundAction[i];

            if (wordCardPanels[i] != null) {
                wordCardPanels[i].removeAll();
                JLabel lblWord = new JLabel(roundFlag[i] + " " + roundAction[i], SwingConstants.CENTER);
                lblWord.setFont(ThemeManager.titleFont(25));
                lblWord.setForeground(ThemeManager.TEXT_DARK);

                wordCardPanels[i].setLayout(new GridBagLayout());
                wordCardPanels[i].add(lblWord);
                wordCardPanels[i].revalidate();
                wordCardPanels[i].repaint();
            }
        }

        remainingRoundTime = ANSWER_TIME_SEC[selectedIdx];
        updateRoundTimeLabel();

        resizeGameplayComponents();

        currentPhase = GamePhase.ANSWERING;
        highlightPair(0);
        roundTimer.start();
    }

    private void finishRound() {
        roundTimer.stop();
        currentPhase = GamePhase.IDLE;

        boolean correct0 = judgeInput(0);
        boolean correct1 = judgeInput(1);
        showRoundFeedback(correct0, correct1);
        clearHighlight();

        Timer feedbackDelay = new Timer(1200, e -> startNewRound());
        feedbackDelay.setRepeats(false);
        feedbackDelay.start();
    }

    private void showRoundFeedback(boolean correct0, boolean correct1) {
        if (correct0 && correct1) {
            lblFeedback.setForeground(new Color(46, 204, 113));
            lblFeedback.setText("정답!");
            SoundManager.playSound("correct.wav");
        } else if (!correct0 && !correct1) {
            lblFeedback.setForeground(Color.RED);
            lblFeedback.setText("오답!");
            SoundManager.playSound("wrong.wav");
        } else {
            lblFeedback.setForeground(new Color(230, 126, 34));
            String wrongSide = !correct0 ? roundFlag[0] : roundFlag[1];
            lblFeedback.setText(wrongSide + " 오답!");
            SoundManager.playSound("wrong.wav");
        }
    }

    private void highlightPair(int index) {
        if (currentHighlightIndex != -1 && currentHighlightIndex != index) {
            highlightWordCard(currentHighlightIndex, false);
            highlightInputSlot(currentHighlightIndex, false);
        }
        highlightWordCard(index, true);
        highlightInputSlot(index, true);
        currentHighlightIndex = index;
    }

    private void clearHighlight() {
        highlightWordCard(0, false);
        highlightWordCard(1, false);
        highlightInputSlot(0, false);
        highlightInputSlot(1, false);
        currentHighlightIndex = -1;
    }

    private void highlightWordCard(int index, boolean highlight) {
        setHighlight(wordCardPanels[index], highlight);
    }

    private void highlightInputSlot(int index, boolean highlight) {
        setHighlight(inputSlots[index], highlight);
    }

    private void setHighlight(JPanel panel, boolean highlight) {
        if (panel == null) return;
        Color color = highlight ? new Color(74, 144, 226) : ThemeManager.LINE_GRAY;
        int thickness = highlight ? 2 : 1;
        ThemeManager.RoundedPanel roundedPanel = (ThemeManager.RoundedPanel) panel;
        roundedPanel.setBorderColor(color);
        roundedPanel.setBorderWidth(thickness);
        roundedPanel.repaint();
    }

    private boolean judgeInput(int idx) {
        String input = userInputs[idx];
        String action = roundAction[idx];

        boolean isCorrect;
        if (action.contains("마") || action.contains("말고")) {
            isCorrect = input.equals("무입력");
        } else {
            isCorrect = input.equals(correctAnswers[idx]);
        }

        if (isCorrect) {
            goodCount++;
        } else {
            missCount++;
        }
        return isCorrect;
    }

    private void handleUserAction(String actionCommand, ArrowButton sourceBtn) {

        if (currentPhase != GamePhase.ANSWERING) return;

        String pressedFlag = actionCommand.startsWith("청기") ? "청기" : "백기";

        int targetIndex = -1;

        // 현재 입력과 정확히 일치하는 지시를 먼저 찾음
        for (int i = 0; i < 2; i++) {
            if (userInputs[i].equals("무입력") && roundFlag[i].equals(pressedFlag) && actionCommand.equals(correctAnswers[i])) {
                targetIndex = i;
                break;
            }
        }

        // 정확히 일치하는 지시를 찾지 못했을 때
        // 해당 깃발이 한 곳에만 있다면 그 위치 사용
        if (targetIndex == -1) {

            int matchCount = 0;
            int lastMatch = -1;

            for (int i = 0; i < 2; i++) {
                if (userInputs[i].equals("무입력") && roundFlag[i].equals(pressedFlag)) {
                    matchCount++;
                    lastMatch = i;
                }
            }

            if (matchCount == 1) {
                targetIndex = lastMatch;
            }
        }

        // 그래도 찾지 못했다면 같은 깃발의 첫 번째 빈 입력칸 사용
        if (targetIndex == -1) {
            for (int i = 0; i < 2; i++) {
                if (userInputs[i].equals("무입력") && roundFlag[i].equals(pressedFlag)) {
                    targetIndex = i;
                    break;
                }
            }
        }

        if (targetIndex == -1) return;

        userInputs[targetIndex] = actionCommand;

        // 선택한 화살표를 입력 슬롯에 표시
        if (inputSlots[targetIndex] != null) {

            JPanel slot = inputSlots[targetIndex];

            slot.removeAll();
            slot.setLayout(new GridBagLayout());

            double scale = Math.min(getWidth() / (double) BASE_W, getHeight() / (double) BASE_H);

            if (scale < 0.65) scale = 0.65;
            int size = (int) (CIRCLE_BTN_SIZE * scale);

            ArrowButton clonedBtn = new ArrowButton(sourceBtn.isPointingUp(), sourceBtn.getArrowColor());
            clonedBtn.setPreferredSize(new Dimension(size, size));
            clonedBtn.setEnabled(false);
            slot.add(clonedBtn);
            slot.revalidate();
            slot.repaint();
        }

        // 깃발 이미지 상태 변경
        if (actionCommand.equals("청기올려")) {
            updateFlagImage(lblBlueFlag, "/images/images.flaggame/blueflagup.png", "청기 (올림)");
        } else if (actionCommand.equals("청기내려")) {
            updateFlagImage(lblBlueFlag, "/images/images.flaggame/blueflagdown.png", "청기 (내림)");
        } else if (actionCommand.equals("백기올려")) {
            updateFlagImage(lblWhiteFlag, "/images/images.flaggame/whiteflagup.png", "백기 (올림)");
        } else if (actionCommand.equals("백기내려")) {
            updateFlagImage(lblWhiteFlag, "/images/images.flaggame/whiteflagdown.png", "백기 (내림)");
        }
    }

    private ImageIcon loadScaledFlagIcon(String fileName) {
        try {
            java.net.URL imgUrl = getClass().getResource(fileName);
            if (imgUrl == null) return null;
            ImageIcon originalIcon = new ImageIcon(imgUrl);

            double scale = Math.min(getWidth() / (double) BASE_W, getHeight() / (double) BASE_H);
            if (scale < 0.65) scale = 0.65;

            int targetW = (int) (FLAG_IMG_W * scale);
            int targetH = (int) (FLAG_IMG_H * scale);

            Image scaledImg = originalIcon.getImage().getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
            return new ImageIcon(scaledImg);
        } catch (Exception e) {
            return null;
        }
    }

    private void updateFlagImage(JLabel label, String fileName, String fallbackText) {
        ImageIcon icon = loadScaledFlagIcon(fileName);
        if (icon != null) {
            label.setIcon(icon);
            label.setText("");
        } else {
            label.setIcon(null);
            label.setText(fallbackText);
            label.setFont(ThemeManager.titleFont(20));
            label.setForeground(ThemeManager.TEXT_DARK);
        }
    }

    private void saveScoreToDB(int rawScore, int convertedScore) {
        model.Elder currentElder = view.SessionContext.getInstance().getCurrentMember();
        if (currentElder == null || currentElder.getSeniorId() == null) {
            System.out.println("선택된 어르신이 없어서 기록을 저장하지 않음");
            return;
        }

        String sql = "INSERT INTO play_record (senior_id, game_id, difficulty, play_time_sec, correct_count, "
                + "error_count, base_score, final_score, converted_score, is_valid, played_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1, NOW())";

        try (java.sql.Connection conn = dao.DBUtil.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentElder.getSeniorId());
            pstmt.setInt(2, 5);
            pstmt.setInt(3, selectedIdx + 1);
            pstmt.setInt(4, playTimeSeconds);
            pstmt.setInt(5, goodCount);
            pstmt.setInt(6, missCount);
            pstmt.setInt(7, rawScore);
            pstmt.setInt(8, rawScore);
            pstmt.setInt(9, convertedScore);

            pstmt.executeUpdate();
            System.out.println("점수 저장 성공!");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("점수 저장 실패: " + e.getMessage());
        }
    }

    private void endGame() {
        roundTimer.stop();
        currentPhase = GamePhase.IDLE;
        showingGamePlay = false;
        long endTime = System.currentTimeMillis();
        playTimeSeconds = (int) (endTime - startTime) / 1000;

        int finalScore = Math.max(0, 100 - (missCount * 10));
        saveScoreToDB(finalScore, finalScore);

        mainCard.removeAll();
        mainCard.setLayout(new BorderLayout());
        mainCard.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        int bestScore = GameResultPanel.getBestScore("flag", selectedIdx);

        GameResultPanel gameResultPanel = GameResultPanel.createFor("flag", selectedIdx, finalScore, bestScore, new GameResultPanel.ResultActionListener() {
            @Override
            public void onRestart() {
                showIntroScreen();
            }

            @Override
            public void onOtherGame() {
                mainFrame.showScreen("GAME_SELECT");
            }
        });

        mainCard.add(gameResultPanel, BorderLayout.CENTER);
        mainCard.revalidate();
        mainCard.repaint();
    }

    private JLabel createFlagLabel(String fileName, String fallbackText) {
        JLabel label = new JLabel();
        label.setHorizontalAlignment(SwingConstants.CENTER);
        updateFlagImage(label, fileName, fallbackText);
        return label;
    }

    private static class ArrowButton extends JButton {
        private final boolean pointingUp;
        private final Color arrowColor;

        ArrowButton(boolean pointingUp, Color arrowColor) {
            this.pointingUp = pointingUp;
            this.arrowColor = arrowColor;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        boolean isPointingUp() {
            return pointingUp;
        }

        Color getArrowColor() {
            return arrowColor;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color color = getModel().isRollover() ? arrowColor.darker() : arrowColor;
            g2.setColor(isEnabled() ? color : new Color(200, 200, 200));

            int w = getWidth();
            int h = getHeight();
            int cx = w / 2;

            int headH = (int) (h * 0.5);
            int headW = (int) (w * 0.7);
            int shaftW = (int) (w * 0.22);
            int shaftH = (int) (h * 0.32);

            if (pointingUp) {
                int topY = (h - headH - shaftH) / 2;
                int[] xPoints = {cx - headW / 2, cx + headW / 2, cx};
                int[] yPoints = {topY + headH, topY + headH, topY};
                g2.fillPolygon(xPoints, yPoints, 3);
                g2.fillRect(cx - shaftW / 2, topY + headH, shaftW, shaftH);
            } else {
                int bottomY = (h + headH + shaftH) / 2;
                int[] xPoints = {cx - headW / 2, cx + headW / 2, cx};
                int[] yPoints = {bottomY - headH, bottomY - headH, bottomY};
                g2.fillPolygon(xPoints, yPoints, 3);
                g2.fillRect(cx - shaftW / 2, bottomY - headH - shaftH, shaftW, shaftH);
            }

            g2.dispose();
        }
    }
}