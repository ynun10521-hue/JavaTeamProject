package game.change;

import java.awt.BorderLayout;
import java.awt.CardLayout;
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
import javax.swing.SwingConstants;

import game.GameDifficultyPanel;
import game.GameIntroPanel;
import view.MainFrame;
import view.ThemeManager;

public class ChangeGamePanel extends JPanel {

    private CardLayout cardLayout;
    private JPanel container;
    private String difficulty; // "EASY", "NORMAL", "HARD"
    private ChangeCashPanel changeCashPanel;
    private MainFrame mainFrame;
    private ThemeManager.RoundedPanel mainCard;

    public ChangeGamePanel(MainFrame mainFrame, boolean skipIntro) {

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
    }

    // 인트로
    private void showIntroScreen() {
        mainCard.removeAll();

        GameIntroPanel introPanel = GameIntroPanel.createFor("change", onStartCallback -> {
            showDifficultyScreen();
        });

        mainCard.add(introPanel, BorderLayout.CENTER);
        mainCard.revalidate();
        mainCard.repaint();
    }

    // 난이도
    private void showDifficultyScreen() {
        mainCard.removeAll();

        GameDifficultyPanel difficultyPanel = GameDifficultyPanel.createFor("change", selectedIdx -> {
            startGame(selectedIdx);
        });

        mainCard.add(difficultyPanel, BorderLayout.CENTER);
        mainCard.revalidate();
        mainCard.repaint();
    }

    // 임시
    public void showScreen(String screenName) {
        cardLayout.show(container, screenName);
    }

    // 게임 시작 (스위치문 처리)
    public void startGame(int selectedIdx) {
        switch (selectedIdx) {
            case 0:
                difficulty = "EASY";
                break;
            case 1:
                difficulty = "NORMAL";
                break;
            case 2:
            default:
                difficulty = "HARD";
                break;
        }

        // 병합된 내부 패널 생성 및 부착
        changeCashPanel = new ChangeCashPanel();

        mainCard.removeAll();
        mainCard.add(changeCashPanel, BorderLayout.CENTER);
        mainCard.revalidate();
        mainCard.repaint();

        // 게임 내부 로직 시작
        changeCashPanel.startCashGame();
    }

    // 외부(내부 클래스)에서 난이도 접근할 수 있도록 제공
    public String getDifficulty() {
        return difficulty;
    }

    // 초기화면값을 기준으로 크기에 따라 같이 조정
    public double getScale(int width, int height) {
        double scaleX = width / 900.0;
        double scaleY = height / 600.0;

        return Math.min(scaleX, scaleY);
    }

    // ==========================================
    // 기존 ChangeCashPanel을 내부 클래스로 병합
    // ==========================================
    public class ChangeCashPanel extends JPanel {

        private JPanel controlPanel;
        // 손님 이미지
        private JLabel customerLabel;
        // 손님이 제출한 금액
        private JLabel paymentLabel;
        // 물건 금액
        private JLabel priceLabel;
        // 거스름돈
        private JLabel selectedMoneyLabel;

        // 화폐 버튼
        private JButton[] billBtns = new JButton[4];
        private JButton[] coinBtns = new JButton[4];
        // 원본 이미지 저장 배열
        private Image[] billOriginalImages = new Image[4];
        private Image[] coinOriginalImages = new Image[4];
        private Image[] customerOriginalImages = new Image[6];

        // 한 판에서 사용할 손님 순서
        private int[] customerOrder = new int[6];
        // 현재 문제 번호
        private int currentQuestion = 0;

        // 지폐 이미지 경로
        private String[] billImages = {
                "/images/images.changegame/50000.png",
                "/images/images.changegame/10000.png",
                "/images/images.changegame/5000.png",
                "/images/images.changegame/1000.png"
        };
        // 동전 이미지 경로
        private String[] coinImages = {
                "/images/images.changegame/500.png",
                "/images/images.changegame/100.png",
                "/images/images.changegame/50.png",
                "/images/images.changegame/10.png"
        };
        // 손님 이미지 경로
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

        // 난이도별로 코인 지폐 제외를 위한 선언
        private JPanel billPanel;
        private JPanel coinPanel;

        public ChangeCashPanel() {

            // 바깥쪽 테두리와 중복되는 innerPanel 제거 및 투명 배경 설정
            setLayout(new BorderLayout(0, 40));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(40, 20, 20, 20));

            // 하단 전체
            ThemeManager.RoundedPanel bottomPanel = new ThemeManager.RoundedPanel(
                    Color.WHITE,
                    ThemeManager.DARK_BG,
                    2,
                    ThemeManager.ARC_MID
            );

            bottomPanel.setLayout(new BorderLayout(20, 0));
            bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

            // 왼쪽 : 지폐 + 동전
            JPanel moneyArea = new JPanel(new GridLayout(2, 1, 0, 15));
            moneyArea.setOpaque(false);

            // 지폐 영역
            billPanel = new JPanel();
            billPanel.setLayout(new BoxLayout(billPanel, BoxLayout.X_AXIS));
            billPanel.setOpaque(false);

            // 동전 영역
            coinPanel = new JPanel();
            coinPanel.setLayout(new BoxLayout(coinPanel, BoxLayout.X_AXIS));
            coinPanel.setOpaque(false);

            // 지폐 양옆 빈 공간
            JPanel billWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            billWrapper.setOpaque(false);
            billWrapper.add(billPanel);
            // 동전 양옆 빈 공간
            JPanel coinWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            coinWrapper.setOpaque(false);
            coinWrapper.add(coinPanel);

            // 오른쪽 : 초기화 + 제출 영역
            controlPanel = new JPanel();
            controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
            controlPanel.setOpaque(false);

            // 상단 영역
            JPanel gameInfoPanel = new JPanel();
            gameInfoPanel.setOpaque(false);
            gameInfoPanel.setLayout(new BoxLayout(gameInfoPanel, BoxLayout.Y_AXIS));

            // 지폐 버튼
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
            }

            // 동전 버튼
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
            }

            // 초기화 / 제출
            resetBtn = new ThemeManager.RoundedButton("초기화", ThemeManager.MAIN_GREEN, Color.WHITE);
            resetBtn.setFont(ThemeManager.titleFont(18));
            resetBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

            submitBtn = new ThemeManager.RoundedButton("제출하기", ThemeManager.MAIN_GREEN, Color.WHITE);
            submitBtn.setFont(ThemeManager.titleFont(18));
            submitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

            controlPanel.add(Box.createVerticalGlue());
            controlPanel.add(resetBtn);
            controlPanel.add(Box.createVerticalStrut(10));
            controlPanel.add(submitBtn);
            controlPanel.add(Box.createVerticalGlue());

            // 원본 이미지 6장을 미리 읽어두기
            for (int i = 0; i < customerImages.length; i++) {
                ImageIcon icon = new ImageIcon(getClass().getResource(customerImages[i]));
                customerOriginalImages[i] = icon.getImage();
            }

            // 손님 이미지
            customerLabel = new JLabel();
            customerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            // 손님이 지불한 금액
            paymentLabel = new JLabel(
                    "여기 20,000원이요.",
                    SwingConstants.CENTER
            );
            paymentLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            // 물건 가격
            priceLabel = new JLabel(
                    "<html><center>물건 가격<br><b>15,350원</b></center></html>",
                    SwingConstants.CENTER
            );
            priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            // 거스름돈
            selectedMoneyLabel = new JLabel(
                    "<html><center>현재 거스름돈<br><b>0원</b></center></html>",
                    SwingConstants.CENTER
            );
            selectedMoneyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            // 모든 버튼 배치
            moneyArea.add(billWrapper);
            moneyArea.add(coinWrapper);

            bottomPanel.add(moneyArea, BorderLayout.CENTER);
            bottomPanel.add(controlPanel, BorderLayout.EAST);

            // 모든 영역 거리 조절 및 배치
            gameInfoPanel.add(customerLabel);
            gameInfoPanel.add(Box.createVerticalStrut(10));
            gameInfoPanel.add(paymentLabel);
            gameInfoPanel.add(Box.createVerticalStrut(25));
            gameInfoPanel.add(priceLabel);
            gameInfoPanel.add(Box.createVerticalStrut(25));
            gameInfoPanel.add(selectedMoneyLabel);

            // 패널에 직접 배치
            add(gameInfoPanel, BorderLayout.CENTER);
            add(bottomPanel, BorderLayout.SOUTH);

            // 화면 크기 변경 감지
            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    resizeComponents();
                }
            });
        }

        private void resizeComponents() {
            double scale = getScale(getWidth(), getHeight());

            if (scale < 0.7) scale = 0.7;

            Dimension buttonSize = new Dimension((int)(145 * scale), (int)(55 * scale));
            resetBtn.setPreferredSize(buttonSize);
            resetBtn.setMaximumSize(buttonSize);
            resetBtn.setFont(ThemeManager.titleFont((int)(18 * scale)));

            submitBtn.setPreferredSize(buttonSize);
            submitBtn.setMaximumSize(buttonSize);
            submitBtn.setFont(ThemeManager.titleFont((int)(18 * scale)));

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

            // 손님 이미지
            if (customerLabel.getIcon() != null) {
                int customerIndex = customerOrder[currentQuestion];
                int width = (int)(120 * scale);
                int height = (int)(140 * scale);

                Image resized = customerOriginalImages[customerIndex].getScaledInstance(width, height, Image.SCALE_SMOOTH);
                customerLabel.setIcon(new ImageIcon(resized));
            }

            revalidate();
            repaint();
        }

        // 난이도에 따라 필요한 화폐만 생성
        private void updateMoneyButtons() {
            billPanel.removeAll();
            coinPanel.removeAll();

            String currentDifficulty = getDifficulty();

            if ("EASY".equals(currentDifficulty)) {
                billPanel.add(billBtns[2]);
                billPanel.add(Box.createHorizontalStrut(80));
                billPanel.add(billBtns[3]);

                coinPanel.add(coinBtns[0]);
                coinPanel.add(Box.createHorizontalStrut(135));
                coinPanel.add(coinBtns[1]);
            }
            else if ("NORMAL".equals(currentDifficulty)) {
                billPanel.add(billBtns[1]);
                billPanel.add(Box.createHorizontalStrut(80));
                billPanel.add(billBtns[2]);
                billPanel.add(Box.createHorizontalStrut(80));
                billPanel.add(billBtns[3]);

                coinPanel.add(coinBtns[0]);
                coinPanel.add(Box.createHorizontalStrut(135));
                coinPanel.add(coinBtns[1]);
                coinPanel.add(Box.createHorizontalStrut(135));
                coinPanel.add(coinBtns[2]);
            }
            else if ("HARD".equals(currentDifficulty)) {
                for (int i = 0; i < billBtns.length; i++) {
                    billPanel.add(billBtns[i]);
                    if (i < billBtns.length - 1) {
                        billPanel.add(Box.createHorizontalStrut(50));
                    }
                }

                for (int i = 0; i < coinBtns.length; i++) {
                    coinPanel.add(coinBtns[i]);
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

        // 손님의 순서를 섞기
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

        // 문제 순서에 맞춰서 손님 이미지를 차례대로 생성
        private void showCustomer() {
            int customerIndex = customerOrder[currentQuestion];
            double scale = getScale(getWidth(), getHeight());

            if (scale < 0.7) scale = 0.7;

            int width = (int)(120 * scale);
            int height = (int)(140 * scale);

            Image resized = customerOriginalImages[customerIndex].getScaledInstance(width, height, Image.SCALE_SMOOTH);
            customerLabel.setIcon(new ImageIcon(resized));
        }

        // 게임이 시작되면 실행
        public void startCashGame() {
            currentQuestion = 0;
            shuffleCustomers();
            updateMoneyButtons();
            showCustomer();
        }
    }
}