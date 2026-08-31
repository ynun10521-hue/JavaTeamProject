package game.change;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.OverlayLayout;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import game.SoundManager;
import view.ThemeManager;
import view.HelpIcon;

public class ChangeCashPanel extends JPanel {

    private ThemeManager.RoundedPanel innerPanel;

    //손님 이미지
    private JLabel customerLabel;
    //손님이 제출한 금액
    private JLabel paymentLabel;
    //물건 금액
    private JLabel priceLabel;
    //거스름돈 제목
    private JLabel selectedMoneyTitleLabel;
    //거스름돈
    private JLabel selectedMoneyLabel;
    // 정오답 시 정답입니다 / 오답입니다 텍스트를 화면에 출력
    private JLabel feedbackTitleLabel;
    // O X 출력 이후 추가 설명
    private JLabel feedbackMessageLabel;
    //남은 손님 수 표시
    private JLabel remainingCustomerLabel;
    //정오답 시 O X 화면에 출력
    private JLabel feedbackLabel;

    private JPanel controlPanel;
    //다른 라벨들보다 위에 표시
    private JPanel feedbackOverlay;
    //정답입니다/오답입니다 를 담을 텍스트 박스
    private ThemeManager.RoundedPanel feedbackTitleBox;
    //추가 설명을 담을 텍스트 박스
    private ThemeManager.RoundedPanel feedbackMessageBox;

    // 물건 가격
    private int price;
    // 손님이 제출한 금액
    private int payment;
    //손님이 제출한 금액 - 물건 가격
    private int correctChange;
    //점수
    private int score = 0;
    //총 소요시간 측정
    private int totalPlayTimeSec;
    //맞힌 정답 개수
    private int correctCount = 0;
    // 문제 진행
    private final int TOTAL_QUESTIONS = 5;
    //게임 시작하면 시간 측정 시작
    private long gameStartTime;

    // 현재 문제가 재도전 상태인지
    private boolean retry = false;
    //현재 게임이 진행중인 상태인지
    private boolean gameRunning = false;

    //O X 이미지
    private Image correctImage;
    private Image errorImage;

    //O X 이미지, 텍스트, 피드백 메세지가 출력되는 시간
    private Timer feedbackTimer;

    // 문제별 제한시간
    private static final int QUESTION_TIME = 60;
    private int remainingTime = QUESTION_TIME;
    private Timer questionTimer;
    private JProgressBar timeBar;

    private ChangeGamePanel game;

    // 화폐 버튼
    private JButton[] billBtns = new JButton[4];
    private JButton[] coinBtns = new JButton[4];

    // 화폐 금액
    private int[] billValues = {50000, 10000, 5000, 1000};
    private int[] coinValues = {500, 100, 50, 10};

    // 각 화폐를 몇 개 선택했는지 기록
    private int[] billCounts = new int[4];
    private int[] coinCounts = new int[4];

    // 화폐별 선택 개수 표시
    private JLabel[] billCountLabels = new JLabel[4];
    private JLabel[] coinCountLabels = new JLabel[4];

    // 화폐 이미지 + 개수 숫자를 묶는 패널
    private JPanel[] billItemPanels = new JPanel[4];
    private JPanel[] coinItemPanels = new JPanel[4];

    //원본 이미지 저장 배열
    private Image[] billOriginalImages = new Image[4];
    private Image[] coinOriginalImages = new Image[4];
    private Image[] customerOriginalImages = new Image[6];

    // 한 판에서 사용할 손님 순서
    private int[] customerOrder = new int[6];
    // 현재 문제 번호
    private int currentQuestion = 0;

    //지폐 이미지 경로
    private String[] billImages = {
            "/images/images.changegame/50000.png",
            "/images/images.changegame/10000.png",
            "/images/images.changegame/5000.png",
            "/images/images.changegame/1000.png"
    };
    //동전 이미지 경로
    private String[] coinImages = {
            "/images/images.changegame/500.png",
            "/images/images.changegame/100.png",
            "/images/images.changegame/50.png",
            "/images/images.changegame/10.png"
    };
    //손님 이미지 경로
    private String[] customerImages = {
            "/images/images.changegame/customer1.png",
            "/images/images.changegame/customer2.png",
            "/images/images.changegame/customer3.png",
            "/images/images.changegame/customer4.png",
            "/images/images.changegame/customer5.png",
            "/images/images.changegame/customer6.png"
    };

    // 조작 버튼
    private ThemeManager.RoundedButton resetBtn;
    private ThemeManager.RoundedButton submitBtn;

    //난이도별로 코인 지폐 제외를 위한 선언
    private JPanel billPanel;
    private JPanel coinPanel;

    //화폐 클릭 시 거스름돈 수치 변화
    private int selectedMoney = 0;

    public ChangeCashPanel(ChangeGamePanel game) {

        this.game = game;

        // 바깥 배경
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // 내부 패널
        innerPanel = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG,
                ThemeManager.DARK_BG,
                3,
                ThemeManager.ARC_LARGE
        );

        // 하단 전체
        ThemeManager.RoundedPanel bottomPanel = new ThemeManager.RoundedPanel(
                Color.WHITE,
                ThemeManager.DARK_BG,
                2,
                ThemeManager.ARC_MID
        );

        bottomPanel.setLayout(new BorderLayout(20, 0));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        //O X 이미지
        correctImage = new ImageIcon(getClass().getResource("/images/images.changegame/correct.png")).getImage();
        errorImage = new ImageIcon(getClass().getResource("/images/images.changegame/error.png")).getImage();

        // 왼쪽 : 지폐 + 동전
        JPanel moneyArea = new JPanel(new GridLayout(2, 1, 0, 10));
        moneyArea.setOpaque(false);
        moneyArea.setPreferredSize(new Dimension(700, 200));

        //지폐 영역
        billPanel = new JPanel();
        billPanel.setLayout(new BoxLayout(billPanel, BoxLayout.X_AXIS));
        billPanel.setOpaque(false);

        //동전 영역
        coinPanel = new JPanel();
        coinPanel.setLayout(new BoxLayout(coinPanel, BoxLayout.X_AXIS));
        coinPanel.setOpaque(false);

        //지폐 양옆 빈 공간
        JPanel billWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        billWrapper.setOpaque(false);
        billWrapper.add(billPanel);
        //동전 양옆 빈 공간
        JPanel coinWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        coinWrapper.setOpaque(false);
        coinWrapper.add(coinPanel);

        // 오른쪽 : 초기화 + 제출 영역
        controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setOpaque(false);
        controlPanel.setPreferredSize(new Dimension(160, 130));

        //상단 영역
        JPanel gameInfoPanel = new JPanel();
        gameInfoPanel.setOpaque(false);
        gameInfoPanel.setLayout(new BoxLayout(gameInfoPanel, BoxLayout.Y_AXIS));

        // 우측 상단 타이머 영역
        JPanel timerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        timerPanel.setOpaque(false);

        //타이머바 생성
        timeBar = new JProgressBar(0, QUESTION_TIME);
        timeBar.setValue(QUESTION_TIME);
        timeBar.setStringPainted(true);
        timeBar.setString("60초");
        timeBar.setPreferredSize(new Dimension(250, 30));
        timeBar.setFont(ThemeManager.titleFont(16));

        //남은 손님 수 표시 영역
        remainingCustomerLabel = new JLabel("남은 손님 수: 5",SwingConstants.CENTER);
        remainingCustomerLabel.setFont(ThemeManager.titleFont(18));
        remainingCustomerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        //도움말
        HelpIcon helpIcon = new HelpIcon(
                "- 받은 돈과 물건 가격을 확인해 주세요.<br>"
                + "- 제한시간 안에 돌려줄 거스름돈만큼 화폐를 선택해 주세요.<br>"
                + "- 잘못 선택했다면 우클릭으로 선택을 취소할 수 있습니다.<br>"
                + "- '초기화'를 누르면 거스름돈이 0원이 됩니다.<br>"
                + "- 계산이 끝나면 '제출하기'를 눌러 주세요."
        );
        
        // 타이머 하단에 남은 손님 수 영역
        ThemeManager.RoundedPanel timerInfoPanel =
                new ThemeManager.RoundedPanel(
                        Color.WHITE,
                        ThemeManager.DARK_BG,
                        2,
                        ThemeManager.ARC_MID
                );
        timerInfoPanel.setLayout(new BoxLayout(timerInfoPanel, BoxLayout.Y_AXIS));
        timerInfoPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        timeBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        remainingCustomerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        timerInfoPanel.add(timeBar);
        timerInfoPanel.add(Box.createVerticalStrut(8));
        timerInfoPanel.add(remainingCustomerLabel);

        timerPanel.add(helpIcon);
        timerPanel.add(timerInfoPanel);
        
        //지폐 버튼
        for (int i = 0; i < billBtns.length; i++) {
            ImageIcon originIcon = new ImageIcon(getClass().getResource(billImages[i]));
            billOriginalImages[i] = originIcon.getImage();
            Image resizedImage = originIcon.getImage().getScaledInstance(105, 45, Image.SCALE_SMOOTH);
            billBtns[i] = new JButton(new ImageIcon(resizedImage));
            billBtns[i].setFocusPainted(false);
            billBtns[i].setContentAreaFilled(false);
            billBtns[i].setBorderPainted(false);

            billBtns[i].setMargin(new Insets(0, 0, 0, 0));
            billBtns[i].setPreferredSize(new Dimension(105, 45));
            billBtns[i].setMinimumSize(new Dimension(105, 45));
            billBtns[i].setMaximumSize(new Dimension(105, 45));

            //지폐 클릭 시 지폐 개수 증가/감소
            final int index = i;
            final int money = billValues[i];
            billBtns[i].addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    // 좌클릭 → 1개 추가
                    if (javax.swing.SwingUtilities.isLeftMouseButton(e)) {
                        billCounts[index]++;
                        selectedMoney += money;
                    }
                    // 우클릭 → 선택했던 경우에만 1개 제거
                    else if (javax.swing.SwingUtilities.isRightMouseButton(e)) {
                        if (billCounts[index] > 0) {
                            billCounts[index]--;
                            selectedMoney -= money;
                        }
                    }
                    billCountLabels[index].setText(String.valueOf(billCounts[index]));
                    updateSelectedMoneyLabel();
                }
            });
            //지폐별로 아래에 선택한 개수 표시
            billCountLabels[i] = new JLabel("0", SwingConstants.CENTER);
            billCountLabels[i].setFont(ThemeManager.titleFont(18));

            billItemPanels[i] = new JPanel();
            billItemPanels[i].setOpaque(false);
            billItemPanels[i].setLayout(new BoxLayout(billItemPanels[i], BoxLayout.Y_AXIS));

            billBtns[i].setAlignmentX(Component.CENTER_ALIGNMENT);
            billCountLabels[i].setAlignmentX(Component.CENTER_ALIGNMENT);

            billItemPanels[i].add(billBtns[i]);
            billItemPanels[i].add(Box.createVerticalStrut(0));
            billItemPanels[i].add(billCountLabels[i]);
        }

        //동전 버튼
        for (int i = 0; i < coinBtns.length; i++) {
            ImageIcon originIcon = new ImageIcon(getClass().getResource(coinImages[i]));
            coinOriginalImages[i] = originIcon.getImage();
            Image resizedImage = originIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
            coinBtns[i] = new JButton(new ImageIcon(resizedImage));
            coinBtns[i].setFocusPainted(false);
            coinBtns[i].setContentAreaFilled(false);
            coinBtns[i].setBorderPainted(false);

            coinBtns[i].setMargin(new Insets(0, 0, 0, 0));
            coinBtns[i].setPreferredSize(new Dimension(50, 50));
            coinBtns[i].setMinimumSize(new Dimension(50, 50));
            coinBtns[i].setMaximumSize(new Dimension(50, 50));
            //동전 클릭 시 동전 개수 증가/감소
            final int index = i;
            final int money = coinValues[i];
            coinBtns[i].addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    if (javax.swing.SwingUtilities.isLeftMouseButton(e)) {

                        coinCounts[index]++;
                        selectedMoney += money;
                    }
                    else if (javax.swing.SwingUtilities.isRightMouseButton(e)) {
                        if (coinCounts[index] > 0) {
                            coinCounts[index]--;
                            selectedMoney -= money;
                        }
                    }
                    coinCountLabels[index].setText(String.valueOf(coinCounts[index]));
                    updateSelectedMoneyLabel();
                }
            });
            //동전별로 아래에 선택한 개수 표시
            coinCountLabels[i] = new JLabel("0", SwingConstants.CENTER);
            coinCountLabels[i].setFont(ThemeManager.titleFont(18));

            coinItemPanels[i] = new JPanel();
            coinItemPanels[i].setOpaque(false);
            coinItemPanels[i].setLayout(new BoxLayout(coinItemPanels[i], BoxLayout.Y_AXIS));

            coinBtns[i].setAlignmentX(Component.CENTER_ALIGNMENT);
            coinCountLabels[i].setAlignmentX(Component.CENTER_ALIGNMENT);

            coinItemPanels[i].add(coinBtns[i]);
            coinItemPanels[i].add(Box.createVerticalStrut(0));
            coinItemPanels[i].add(coinCountLabels[i]);
        }

        // 초기화 / 제출
        resetBtn = new ThemeManager.RoundedButton("초기화", ThemeManager.MAIN_GREEN, Color.WHITE);
        resetBtn.setFont(ThemeManager.titleFont(18));
        resetBtn.setPreferredSize(new Dimension(145, 55));
        resetBtn.setMaximumSize(new Dimension(145, 55));
        resetBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        //버튼 클릭 시 거스름돈 0원으로 변경
        resetBtn.addActionListener(e -> resetSelectedMoney());

        submitBtn = new ThemeManager.RoundedButton("제출하기", ThemeManager.MAIN_GREEN, Color.WHITE);
        submitBtn.setFont(ThemeManager.titleFont(18));
        submitBtn.setPreferredSize(new Dimension(145, 55));
        submitBtn.setMaximumSize(new Dimension(145, 55));
        submitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        //버튼 클릭 시 거스름돈 제출 기능이 포함된 메소드 실행
        submitBtn.addActionListener(e -> submitAnswer());

        controlPanel.add(Box.createVerticalGlue());
        controlPanel.add(resetBtn);
        controlPanel.add(Box.createVerticalStrut(10));
        controlPanel.add(submitBtn);
        controlPanel.add(Box.createVerticalGlue());

        //원본 이미지 6장을 미리 읽어두기
        for (int i = 0; i < customerImages.length; i++) {
            ImageIcon icon = new ImageIcon(getClass().getResource(customerImages[i]));
            customerOriginalImages[i] = icon.getImage();
        }

        //손님 이미지
        customerLabel = new JLabel();
        customerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        //손님이 지불한 금액
        paymentLabel = new JLabel("", SwingConstants.CENTER);
        paymentLabel.setFont(ThemeManager.titleFont(28));
        paymentLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        //물건 가격
        priceLabel = new JLabel("", SwingConstants.CENTER);
        priceLabel.setFont(ThemeManager.titleFont(36));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 거스름돈 제목
        selectedMoneyTitleLabel = new JLabel("거스름돈", SwingConstants.CENTER);
        selectedMoneyTitleLabel.setFont(ThemeManager.titleFont(40));
        //제목과 금액 사이에 선 추가
        selectedMoneyTitleLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ThemeManager.MAIN_GREEN));
        // 현재 선택한 거스름돈 금액
        selectedMoneyLabel = new JLabel("0원", SwingConstants.CENTER);
        selectedMoneyLabel.setFont(ThemeManager.titleFont(50));

        // 손님이 내는 금액을 감싸는 박스
        ThemeManager.RoundedPanel paymentBox = new ThemeManager.RoundedPanel(
                Color.WHITE,
                ThemeManager.DARK_BG,
                2,
                ThemeManager.ARC_MID
        );
        paymentBox.setLayout(new BorderLayout());
        paymentBox.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        paymentBox.add(paymentLabel, BorderLayout.CENTER);
        paymentBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        paymentBox.setMaximumSize(new Dimension(330, 100));

        // 현재 거스름돈을 감싸는 박스
        ThemeManager.RoundedPanel selectedMoneyBox = new ThemeManager.RoundedPanel(
                Color.WHITE,
                ThemeManager.MAIN_GREEN,
                2,
                ThemeManager.ARC_MID
        );
        selectedMoneyBox.setLayout(new BorderLayout());
        selectedMoneyBox.add(selectedMoneyTitleLabel, BorderLayout.NORTH);
        selectedMoneyBox.add(selectedMoneyLabel, BorderLayout.CENTER);
        selectedMoneyBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        selectedMoneyBox.setMaximumSize(new Dimension(450, 250));

        // O X 이미지가 다른 라벨들보다 위에 표시 + 나머지 라벨을 어둡게 표시
        feedbackOverlay = new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setColor(new Color(0, 0, 0, 85));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        feedbackOverlay.setOpaque(false);
        feedbackOverlay.setLayout(new BoxLayout(feedbackOverlay, BoxLayout.Y_AXIS));

        // O X 이미지 영역
        feedbackLabel = new JLabel();
        feedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // O X 이미지 아래에 정답입니다/오답입니다 텍스트
        feedbackTitleLabel = new JLabel("", SwingConstants.CENTER);
        feedbackTitleLabel.setFont(ThemeManager.titleFont(40));
        feedbackTitleLabel.setForeground(ThemeManager.TEXT_DARK);
        // 정답입니다/오답입니다 텍스트를 담을 박스
        feedbackTitleBox = new ThemeManager.RoundedPanel(
                Color.WHITE,
                ThemeManager.MAIN_GREEN,
                4,
                ThemeManager.ARC_MID
        );
        feedbackTitleBox.setLayout(new BorderLayout());
        feedbackTitleBox.setBorder(BorderFactory.createEmptyBorder(12, 35, 12, 35));
        feedbackTitleBox.add(feedbackTitleLabel, BorderLayout.CENTER);
        feedbackTitleBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        feedbackTitleBox.setMaximumSize(new Dimension(400, 80));

        // O X 이미지 출력 이후 피드백 메세지
        feedbackMessageLabel = new JLabel("", SwingConstants.CENTER);
        feedbackMessageLabel.setFont(ThemeManager.bodyFont(28));
        feedbackMessageLabel.setForeground(ThemeManager.TEXT_DARK);
        //피드백 메세지를 담을 박스
        feedbackMessageBox = new ThemeManager.RoundedPanel(
                Color.WHITE,
                ThemeManager.MAIN_GREEN,
                4,
                ThemeManager.ARC_MID
        );
        feedbackMessageBox.setLayout(new BorderLayout());
        feedbackMessageBox.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        feedbackMessageBox.add(feedbackMessageLabel, BorderLayout.CENTER);
        feedbackMessageBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        feedbackMessageBox.setMaximumSize(new Dimension(550, 110));

        // O X 이미지, 텍스트, 피드백 메세지 간격
        feedbackOverlay.add(Box.createVerticalGlue());
        feedbackOverlay.add(feedbackLabel);
        feedbackOverlay.add(Box.createVerticalStrut(15));
        feedbackOverlay.add(feedbackTitleBox);
        feedbackOverlay.add(Box.createVerticalStrut(15));
        feedbackOverlay.add(feedbackMessageBox);
        feedbackOverlay.add(Box.createVerticalGlue());

        // 평소에는 안 보이게
        feedbackOverlay.setVisible(false);
        feedbackTitleBox.setVisible(false);
        feedbackMessageBox.setVisible(false);

        //타이머 생성
        questionTimer = new Timer(1000, e -> {
            remainingTime--;
            timeBar.setValue(remainingTime);
            timeBar.setString(remainingTime + "초");
            if (remainingTime > 0 && remainingTime <= 5) {
                SoundManager.playSound("tick.wav"); // 5초 이하 카운트다운 효과음
            }
            if (remainingTime <= 0) {
                handleTimeOver();
            }
        });

        // 모든 버튼 배치
        moneyArea.add(billWrapper);
        moneyArea.add(coinWrapper);

        bottomPanel.add(moneyArea, BorderLayout.CENTER);
        bottomPanel.add(controlPanel, BorderLayout.EAST);
        //모든 영역 거리 조절 및 배치
        gameInfoPanel.add(customerLabel);
        gameInfoPanel.add(Box.createVerticalStrut(0));
        gameInfoPanel.add(paymentBox);
        gameInfoPanel.add(Box.createVerticalStrut(20));
        gameInfoPanel.add(priceLabel);
        gameInfoPanel.add(Box.createVerticalStrut(40));
        gameInfoPanel.add(selectedMoneyBox);

        // 중앙 게임 영역 + 오른쪽 타이머를 감싸는 패널
        JPanel gameArea = new JPanel(new BorderLayout());
        gameArea.setOpaque(false);
        // 왼쪽 균형용 빈 공간
        JPanel leftSpace = new JPanel();
        leftSpace.setOpaque(false);
        leftSpace.setPreferredSize(new Dimension(360, 0));
        // 오른쪽 타이머 영역
        timerPanel.setPreferredSize(new Dimension(360, 0));
        // 중앙 정보
        gameArea.add(leftSpace, BorderLayout.WEST);
        gameArea.add(gameInfoPanel, BorderLayout.CENTER);
        gameArea.add(timerPanel, BorderLayout.EAST);

        innerPanel.setLayout(new BorderLayout(0, 40));
        innerPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 20, 20));
        innerPanel.add(gameArea, BorderLayout.CENTER);
        innerPanel.add(bottomPanel, BorderLayout.SOUTH);

        JPanel overlayContainer = new JPanel();
        overlayContainer.setLayout(new OverlayLayout(overlayContainer));

        innerPanel.setAlignmentX(0.5f);
        innerPanel.setAlignmentY(0.5f);

        feedbackOverlay.setAlignmentX(0.5f);
        feedbackOverlay.setAlignmentY(0.5f);

        // feedbackOverlay가 게임 화면 위에 겹쳐짐
        overlayContainer.add(feedbackOverlay);
        overlayContainer.add(innerPanel);

        add(overlayContainer, BorderLayout.CENTER);

        // 화면 크기 변경 감지
        addComponentListener(new java.awt.event.ComponentAdapter() {
                                 @Override
                                 public void componentResized(java.awt.event.ComponentEvent e) {
                                     resizeComponents();
                                 }
                             }
        );
    }

    //화면 비율에 따라 자동으로 크기 조절
    private void resizeComponents() {

        double scale = game.getScale(getWidth(), getHeight());

        if (scale < 0.7) scale = 0.7;

        Dimension buttonSize = new Dimension((int)(145 * scale), (int)(55 * scale));
        //초기화 버튼
        resetBtn.setPreferredSize(buttonSize);
        resetBtn.setMaximumSize(buttonSize);
        resetBtn.setFont(ThemeManager.titleFont((int)(18 * scale)));
        //제출 버튼
        submitBtn.setPreferredSize(buttonSize);
        submitBtn.setMaximumSize(buttonSize);
        submitBtn.setFont(ThemeManager.titleFont((int)(18 * scale)));
        //초기화 + 제출 영역
        controlPanel.setPreferredSize(new Dimension((int)(150 * scale), (int)(130 * scale)));

        // 지폐 이미지
        int billWidth = (int)(105 * scale);
        int billHeight = (int)(45 * scale);
        for (int i = 0; i < billBtns.length; i++) {
            Image resized = billOriginalImages[i].getScaledInstance(billWidth, billHeight, Image.SCALE_SMOOTH);
            billBtns[i].setIcon(new ImageIcon(resized));
            Dimension billSize = new Dimension(billWidth, billHeight);
            billBtns[i].setPreferredSize(billSize);
            billBtns[i].setMinimumSize(billSize);
            billBtns[i].setMaximumSize(billSize);
        }

        // 동전 이미지
        int coinSize = (int)(50 * scale);
        for (int i = 0; i < coinBtns.length; i++) {
            Image resized = coinOriginalImages[i].getScaledInstance(coinSize, coinSize, Image.SCALE_SMOOTH);
            coinBtns[i].setIcon(new ImageIcon(resized));
            Dimension size = new Dimension(coinSize, coinSize);
            coinBtns[i].setPreferredSize(size);
            coinBtns[i].setMinimumSize(size);
            coinBtns[i].setMaximumSize(size);
        }

        //손님 이미지
        if (customerLabel.getIcon() != null) {
            int customerIndex = customerOrder[currentQuestion];
            int width = (int)(150 * scale);
            int height = (int)(150 * scale);
            Image resized = customerOriginalImages[customerIndex].getScaledInstance(width, height, Image.SCALE_SMOOTH);
            customerLabel.setIcon(new ImageIcon(resized));
        }
        revalidate();
        repaint();
    }

    //난이도에 따라 필요한 화폐만 생성
    private void updateMoneyButtons() {

        billPanel.removeAll();
        coinPanel.removeAll();

        String difficulty = game.getDifficulty();

        if ("EASY".equals(difficulty)) {
            billPanel.add(billItemPanels[2]);
            billPanel.add(Box.createHorizontalStrut(80));
            billPanel.add(billItemPanels[3]);
        }

        else if ("NORMAL".equals(difficulty)) {
            billPanel.add(billItemPanels[1]);
            billPanel.add(Box.createHorizontalStrut(80));
            billPanel.add(billItemPanels[2]);
            billPanel.add(Box.createHorizontalStrut(80));
            billPanel.add(billItemPanels[3]);

            coinPanel.add(coinItemPanels[0]);
            coinPanel.add(Box.createHorizontalStrut(135));
            coinPanel.add(coinItemPanels[1]);
        }

        else if ("HARD".equals(difficulty)) {
            for (int i = 0; i < billBtns.length; i++) {
                billPanel.add(billItemPanels[i]);
                if (i < billBtns.length - 1) {
                    billPanel.add(Box.createHorizontalStrut(50));
                }
            }
            for (int i = 0; i < coinBtns.length; i++) {
                coinPanel.add(coinItemPanels[i]);
                if (i < coinBtns.length - 1) {
                    coinPanel.add(Box.createHorizontalStrut(100));
                }
            }
        }
        billPanel.revalidate();
        billPanel.repaint();

        coinPanel.revalidate();
        coinPanel.repaint();
    }

    //손님의 순서를 섞기
    private void shuffleCustomers() {

        for (int i = 0; i < customerOrder.length; i++) {
            customerOrder[i] = i;
        }

        java.util.Random random = new java.util.Random();

        for (int i = customerOrder.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int temp = customerOrder[i];
            customerOrder[i] = customerOrder[j];
            customerOrder[j] = temp;
        }
    }

    //문제 순서에 맞춰서 손님 이미지를 차례대로 생성
    private void showCustomer() {

        int customerIndex = customerOrder[currentQuestion];
        double scale = game.getScale(getWidth(), getHeight());

        if (scale < 0.7) scale = 0.7;

        int width = (int)(150 * scale);
        int height = (int)(150 * scale);

        Image resized = customerOriginalImages[customerIndex].getScaledInstance(width, height, Image.SCALE_SMOOTH);
        customerLabel.setIcon(new ImageIcon(resized));
    }

    //거스름돈 실시간 변화
    private void updateSelectedMoneyLabel() {
        selectedMoneyLabel.setText(String.format("%,d원", selectedMoney));
    }

    //난이도에 따라 손님이 제출한 금액과 물건 가격 변동
    private void generateQuestion() {

        String difficulty = game.getDifficulty();

        if ("EASY".equals(difficulty)) {
            // 1,000원 ~ 9,000원 / 1000원 단위 /
            price = 1000 + (int)(Math.random() * 9) * 1000;
            // 물건값보다 큰 1,000원 단위 금액 선택
            int minPayment = price + 1000;
            // 최대 10,000원
            int count = ((10000 - minPayment) / 1000) + 1;
            payment = minPayment + (int)(Math.random() * count) * 1000;
        }

        else if ("NORMAL".equals(difficulty)) {
            // 10,000원 ~ 49,900원 / 100원 단위
            price = 10000 + (int)(Math.random() * 400) * 100;
            // 물건값보다 큰 1,000원 단위
            int minPayment = ((price / 10000) + 1) * 10000;
            // 최대 50,000원
            int count = ((50000 - minPayment) / 10000) + 1;
            payment = minPayment + (int)(Math.random() * count) * 10000;
        }

        else if ("HARD".equals(difficulty)) {
            // 50,000원 ~ 99,990원 / 10원 단위
            price = 50000 + (int)(Math.random() * 5000) * 10;
            // 물건값보다 큰 1,000원 단위
            int minPayment = ((price / 1000) + 1) * 1000;
            // 최대 100,000원
            int count = ((100000 - minPayment) / 1000) + 1;
            payment = minPayment + (int)(Math.random() * count) * 1000;
        }

        // 정답 거스름돈
        correctChange = payment - price;

        // 화면 표시
        paymentLabel.setText("여기 " + String.format("%,d", payment) + "원이요.");

        priceLabel.setText(
                "<html><center>"
                        + "물건 가격<br>"
                        + "<b>" + String.format("%,d", price) + "원</b>"
                        + "</center></html>"
        );
    }

    private void nextQuestion() {
        // 현재 문제 완료
        currentQuestion++;

        // 5문제를 모두 풀었으면 종료
        if (currentQuestion >= TOTAL_QUESTIONS) {
            //게임 종료
            gameRunning = false;

            questionTimer.stop();
            long gameEndTime = System.currentTimeMillis();
            totalPlayTimeSec = (int)((gameEndTime - gameStartTime) / 1000);
            //is_valid = 1 로 정상 종료로 DB에 저장
            saveScoreToDB(1);

            SoundManager.playSound("clear.wav"); // 5문제 모두 완료 - 게임 클리어 효과음

            game.showResultScreen();

            return;
        }

        updateRemainingCustomers();

        // 다음 문제는 다시 첫 번째 시도부터
        retry = false;
        // 선택한 거스름돈 초기화
        resetSelectedMoney();
        // 다음 손님
        showCustomer();
        // 다음 문제 생성
        generateQuestion();
        // 제한시간 다시 60초
        startQuestionTimer();
    }

    private void submitAnswer() {
        //제출한 순간 제한시간 정지
        if (questionTimer != null) {
            questionTimer.stop();
        }
        // 정답
        if (selectedMoney == correctChange) {
            correctCount++;
            if (retry) {
                score += 10;
            } else {
                score += 20;
            }
            SoundManager.playSound("correct.wav"); // 정답 효과음
            showMainFeedback(true, "정답입니다!", () -> {
                nextQuestion();
            });
            return;
        }
        // 첫 번째 오답
        if (!retry) {
            retry = true;
            // 선택한 거스름돈 초기화
            resetSelectedMoney();
            SoundManager.playSound("wrong.wav"); // 오답 효과음
            showMainFeedback(false, "오답입니다!", () -> {
                showMessageFeedback("한 번 더 도전할 수 있습니다!", () -> {
                            if (gameRunning) {
                                questionTimer.start();
                            }
                        }
                );
            });
            return;
        }
        //두 번째 오답
        SoundManager.playSound("wrong.wav"); // 오답 효과음
        showMainFeedback(false, "오답입니다!", () -> {
            showMessageFeedback(
                    "정답은 "
                            + String.format("%,d", correctChange)
                            + "원입니다.",
                    () -> {
                        nextQuestion();
                    }
            );
        });
    }

    // O X 이미지, 텍스트
    private void showMainFeedback(boolean correct, String title, Runnable afterFeedback) {
        if (questionTimer != null) {
            questionTimer.stop();
        }
        Image originalImage = correct ? correctImage : errorImage;
        Image scaledImage = originalImage.getScaledInstance(400, 400, Image.SCALE_SMOOTH);
        feedbackLabel.setIcon(new ImageIcon(scaledImage));
        feedbackTitleLabel.setText(title);

        // 첫 단계에서는 설명 없음
        feedbackTitleBox.setVisible(true);
        feedbackMessageBox.setVisible(false);
        feedbackOverlay.setVisible(true);

        //만약 이미지, 피드백 메세지가 출력되고 있다면 멈추기
        if (feedbackTimer != null && feedbackTimer.isRunning()) {
            feedbackTimer.stop();
        }

        feedbackTimer = new Timer(1500, e -> {
            feedbackTimer.stop();
            feedbackOverlay.setVisible(false);
            feedbackLabel.setIcon(null);
            feedbackTitleLabel.setText("");
            feedbackTitleBox.setVisible(false);
            if (gameRunning && afterFeedback != null) {
                afterFeedback.run();
            }
        });
        feedbackTimer.setRepeats(false);
        feedbackTimer.start();
    }

    private void showMessageFeedback(String message, Runnable afterFeedback) {

        feedbackLabel.setIcon(null);
        feedbackTitleBox.setVisible(false);
        feedbackMessageLabel.setText(
                "<html><div style='text-align:center;'>"
                        + message
                        + "</div></html>"
        );

        feedbackMessageBox.setVisible(true);
        // O X 이미지가 뜬 후 출력될 메세지
        feedbackOverlay.setVisible(true);

        if (feedbackTimer != null && feedbackTimer.isRunning()) {
            feedbackTimer.stop();
        }

        feedbackTimer = new Timer(2000, e -> {
            feedbackTimer.stop();
            feedbackOverlay.setVisible(false);
            feedbackMessageBox.setVisible(false);
            feedbackMessageLabel.setText("");
            if (gameRunning && afterFeedback != null) {
                afterFeedback.run();
            }
        });
        feedbackTimer.setRepeats(false);
        feedbackTimer.start();
    }

    //다음문제로 넘어갈 시 지폐 및 동전 개수 초기화
    private void resetSelectedMoney() {
        selectedMoney = 0;
        for (int i = 0; i < billCounts.length; i++) {
            billCounts[i] = 0;
            billCountLabels[i].setText("0");
        }
        for (int i = 0; i < coinCounts.length; i++) {
            coinCounts[i] = 0;
            coinCountLabels[i].setText("0");
        }
        updateSelectedMoneyLabel();
    }

    //문제가 넘어갈때마다 남은 손님 수 갱신
    private void updateRemainingCustomers() {
        int remainingCustomers = TOTAL_QUESTIONS - currentQuestion;
        remainingCustomerLabel.setText("남은 손님 수: " + remainingCustomers);
    }

    //다음 문제로 넘어갈 때 타이머 60초로 초기화
    private void startQuestionTimer() {
        // 혹시 기존 타이머가 실행 중이라면 정지
        if (questionTimer.isRunning()) questionTimer.stop();
        remainingTime = QUESTION_TIME;
        timeBar.setMaximum(QUESTION_TIME);
        timeBar.setValue(QUESTION_TIME);
        timeBar.setString(QUESTION_TIME + "초");
        questionTimer.start();
    }

    //시간초과 시 오답처리하고 다음 문제
    private void handleTimeOver() {
        questionTimer.stop();
        SoundManager.playSound("timeover.wav"); // 시간 초과 효과음
        showMainFeedback(false, "시간 초과!", () -> {
            showMessageFeedback(
                    "시간이 다 되었습니다.<br>"
                            + "정답은 "
                            + String.format("%,d", correctChange)
                            + "원입니다.",
                    () -> {
                        nextQuestion();
                    }
            );
        });
    }

    //점수 getter
    public int getScore() {
        return score;
    }
    //정답 개수 getter
    public int getCorrectCount() {
        return correctCount;
    }
    //총 소요시간 getter
    public int getTotalPlayTimeSec() {
        return totalPlayTimeSec;
    }

    //게임이 시작되면 실행
    public void startGame() {
        gameRunning = true;
        correctCount = 0;
        currentQuestion = 0;
        score = 0;
        retry = false;
        shuffleCustomers();
        updateMoneyButtons();
        showCustomer();
        generateQuestion();
        resetSelectedMoney();
        updateRemainingCustomers();
        //게임 시작 시 측정 시작
        gameStartTime = System.currentTimeMillis();
        startQuestionTimer();
    }

    //DB에 데이터 저장
    private void saveScoreToDB(int isValid) {

        // 현재 선택된 어르신
        model.Elder currentElder = view.SessionContext.getInstance().getCurrentMember();

        if (currentElder == null) {
            System.out.println("게임 기록 저장 실패: 선택된 어르신이 없습니다.");
            return;
        }

        int seniorId = currentElder.getSeniorId();

        String sql =
                "INSERT INTO play_record "
                        + "(senior_id, game_id, difficulty, play_time_sec, "
                        + "correct_count, error_count, base_score, final_score, "
                        + "converted_score, is_valid, played_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

        try (java.sql.Connection conn = dao.DBUtil.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int diffCode = 1;

            if ("NORMAL".equals(game.getDifficulty())) diffCode = 2;
            else if ("HARD".equals(game.getDifficulty())) diffCode = 3;

            int errorCount = TOTAL_QUESTIONS - correctCount;

            pstmt.setInt(1, seniorId);
            // DB에서 거스름돈 게임의 실제 game_id 확인
            pstmt.setInt(2, 6);
            pstmt.setInt(3, diffCode);
            // 전체 플레이 시간(초)
            pstmt.setInt(4, totalPlayTimeSec);
            // 최종적으로 맞힌 문제 수
            pstmt.setInt(5, correctCount);
            // 끝까지 못 맞힌 문제 수
            pstmt.setInt(6, errorCount);
            // 현재 점수 체계: 20 / 10 / 0 합산
            pstmt.setInt(7, score);
            pstmt.setInt(8, score);
            pstmt.setInt(9, score);
            pstmt.setInt(10, isValid);
            pstmt.executeUpdate();

            System.out.println("거스름돈 게임 기록 저장 성공!");
        }
        catch (Exception e) {
            e.printStackTrace();
            System.out.println("거스름돈 게임 기록 저장 실패: " + e.getMessage());
        }
    }
    //게임 도중에 화면 이탈 시 실행
    public void abortGame() {
        // 실제 게임 진행 중이 아니면 아무것도 하지 않음
        if (!gameRunning) return;

        gameRunning = false;

        // 문제 제한시간 종료
        if (questionTimer != null && questionTimer.isRunning()) {
            questionTimer.stop();
        }

        // O X 이미지 + 피드백 메세지 시간 종료
        if (feedbackTimer != null && feedbackTimer.isRunning()) {
            feedbackTimer.stop();
        }

        feedbackOverlay.setVisible(false);
        feedbackLabel.setIcon(null);
        feedbackTitleBox.setVisible(false);
        feedbackMessageBox.setVisible(false);

        // 지금까지의 전체 플레이 시간 계산
        long gameEndTime = System.currentTimeMillis();

        totalPlayTimeSec = (int)((gameEndTime - gameStartTime) / 1000);
        // 비정상 종료 기록 저장
        saveScoreToDB(0);
    }
}