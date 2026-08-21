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
    private JPanel pnlWordCards; // 명령
    private ThemeManager.CircleButton btnBlueUp;
    private ThemeManager.CircleButton btnBlueDown;
    private ThemeManager.CircleButton btnWhiteUp;
    private ThemeManager.CircleButton btnWhiteDown;


    // UI 컴포넌트들을 배열로 관리하여 타이머에서 순차적으로 접근하기 용이하게 설정
    private JPanel[] wordCardPanels = new JPanel[4];
    private JPanel[] inputSlots = new JPanel[4]; // 중앙 하단 4개 빈 박스

    private String[] flags = {"청기", "백기"};
    private String[] actions = new String[]{}; // 기본 빈 배열로 선언
    // 마지막 명령은 통일성 유지
    private String[] lastAction = {"올려", "내려", "올리지 마", "내리지 마"};
    private Random random = new Random();

    // ================= 게임 제어 및 타이머 관련 변수 =================
    private Timer gameLoopTimer; // 1개의 타이머로 턴과 입력을 모두 제어하는 메인 타이머

    private enum GamePhase {
        IDLE,       // 대기 상태
        SHOWING,    // 1단계: 턴 타이머 (문제 4개를 순서대로 보여줌)
        WAITING     // 2단계: 내 타이머 (유저 입력을 기다리며 슬롯을 순서대로 강조)
    }

    private GamePhase currentPhase = GamePhase.IDLE;

    private int stepIndex = 0;      // 0 ~ 3 박자 체크용 인덱스
    private int score = 0;
    private int missCount = 0;
    private int roundCount = 0;

    private final int MAX_ROUNDS = 10;
    private int gameSpeed = 0;

    public FlagGamePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        // 전체 배경색 설정 (ThemeManager의 CREAM_BG 활용)
        setBackground(ThemeManager.CREAM_BG);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // 생성자 내부에서 GameDifficultyPanel.createFor를 호출하여 패널에 붙입니다.
        GameIntroPanel introPanel = GameIntroPanel.createFor("flag", onStartCallback -> {
            // 인트로에서 '게임시작'을 누르면 실행될 로직
            removeAll(); // 인트로 패널 제거

            GameDifficultyPanel difficultyPanel = GameDifficultyPanel.createFor("flag", selectedIdx -> {
                startGame(selectedIdx); // 난이도 선택 시 게임 시작
            });

            add(difficultyPanel, BorderLayout.CENTER); // 난이도 패널 부착
            revalidate();
            repaint();
        });

        add(introPanel, BorderLayout.CENTER);
        revalidate();
        repaint();

        // 게임 타이머 초기화
        initGameTimer();
    }

    /*
     * 단일 타이머 기반의 게임 루프 초기화 (상태 머신 패턴 적용)
     */
    private void initGameTimer() {
        gameLoopTimer = new Timer(gameSpeed, e -> {
            switch (currentPhase) {
                case SHOWING:
                    processShowingPhase(); // 2. 턴 타이머 단계 (문제 카드 순차 강조)
                    break;
                case WAITING:
                    processWaitingPhase(); // 3. 내 타이머 단계 (입력 슬롯 순차 강조 및 대기)
                    break;
                default:
                    break;
            }
        });
    }

    /**
     * 게임 시작 메서드 (난이도 선택 후 호출)
     */
    public void startGame(int difficulty) {
        score = 0;
        missCount = 0;
        roundCount = 0;

        switch (difficulty) {
            case 0:
                actions = new String[]{"올려", "내려", "올리고", "내리고"};
                gameSpeed = 2000;
                gameLoopTimer.setDelay(gameSpeed);
                break;
            case 1:
                actions = new String[]{"올려", "내려", "올리고", "내리고", "올리지 마", "내리지 마"};
                gameSpeed = 1000;
                gameLoopTimer.setDelay(gameSpeed);
                break;
            case 2:
            default:
                actions = new String[]{"올려", "내려", "올리고", "내리고", "올리지 말고", "내리지 말고", "올리지 마", "내리지 마"};
                gameSpeed = 500;
                gameLoopTimer.setDelay(gameSpeed);
                break;
        }

        removeAll();
        initGamePlayUI();
        revalidate();
        repaint();

        startNewRound(difficulty);
    }

    /**
     * 실제 게임 플레이 화면 UI 구성 (기존 레이아웃 복원)
     */
    private void initGamePlayUI() {
        setLayout(new BorderLayout(10, 10));

        // 1. 상단 타이틀 및 시작 버튼
        lblTitle = new JLabel("청 기 백 기", SwingConstants.CENTER);
        lblTitle.setFont(ThemeManager.titleFont(ThemeManager.SIZE_TITLE + 4));
        lblTitle.setForeground(ThemeManager.TEXT_DARK);
        add(lblTitle, BorderLayout.NORTH);

        // 2. 중앙 컨텐츠 영역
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
        JLabel lblBlueFlag = createFlagLabel("/images/flaggame/blueflag.png", "청기");
        JPanel pnlBlueBtns = new JPanel(new GridLayout(2, 1, 0, 15));
        pnlBlueBtns.setOpaque(false);
        btnBlueUp = new ThemeManager.CircleButton("↑", Color.BLUE, ThemeManager.LINE_GRAY, Color.BLACK);
        btnBlueDown = new ThemeManager.CircleButton("↓", Color.BLUE, ThemeManager.LINE_GRAY, Color.BLACK);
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
        pnlWhiteBtns.add(btnWhiteUp);
        pnlWhiteBtns.add(btnWhiteDown);
        JLabel lblWhiteFlag = createFlagLabel("/images/flaggame/whiteflag.png", "백기");
        pnlRight.add(pnlWhiteBtns);
        pnlRight.add(lblWhiteFlag);

        pnlGameBody.add(pnlLeft);
        pnlGameBody.add(pnlInputSlots);
        pnlGameBody.add(pnlRight);

        pnlCenter.add(pnlGameBody);
        add(pnlCenter, BorderLayout.CENTER);
    }

    /**
     * 새로운 턴(라운드) 시작
     */
    private void startNewRound(int difficulty) {
        if (roundCount >= MAX_ROUNDS) {
            endGame();
            return;
        }
        roundCount++;
        stepIndex = 0;

        String[] currentRoundActions = new String[4];
        for (int i = 0; i < 4; i++) {
            int randomFlag = random.nextInt(flags.length);
            int randomIndex = random.nextInt(actions.length);
            currentRoundActions[i] = actions[randomIndex];

            if (wordCardPanels[i] != null) {
                wordCardPanels[i].removeAll();

                JLabel lblWord = new JLabel(currentRoundActions[i], SwingConstants.CENTER);
                lblWord.setFont(ThemeManager.titleFont(18));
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
            stepIndex++;
        } else {
            highlightInputSlot(3, false);
            stepIndex = 0;
            currentPhase = GamePhase.SHOWING;
        }
    }

    private void endGame() {
        gameLoopTimer.stop();
        currentPhase = GamePhase.IDLE;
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