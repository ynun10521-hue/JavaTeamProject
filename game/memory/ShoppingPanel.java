package game.memory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.ArrayList;
import java.util.Collections;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import view.ThemeManager;

public class ShoppingPanel extends JPanel {

    private Timer timer;
    private int elapsedSeconds = 0;

    private MemoryPanel memoryPanel;

    private ArrayList<String> shelfItems = new ArrayList<>();
    private ArrayList<String> cartItems = new ArrayList<>();

    // 화면 구성 요소
    private JPanel shelfPanel;
    private JPanel basketPanel;

    private JPanel shelfWrapper;
    private JPanel basketWrapper;
    private JPanel resultButtonPanel;

    private JLabel timerLabel;

    private ThemeManager.RoundedButton resultBtn;

    public ShoppingPanel(MemoryPanel memoryPanel) {

        this.memoryPanel = memoryPanel;

        // =========================
        // 진열대
        // =========================

        shelfPanel = new ThemeManager.RoundedPanel(
                Color.WHITE,
                Color.BLACK,
                2,
                ThemeManager.ARC_MID
        );

        // 진열대 위치 / 크기 조절용
        shelfWrapper = new JPanel(
                new BorderLayout()
        );

        shelfWrapper.setOpaque(false);

        shelfWrapper.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 40, 40, 40
                )
        );

        // =========================
        // 장보기 완료 버튼
        // =========================

        resultBtn = new ThemeManager.RoundedButton(
                "장보기 완료",
                ThemeManager.MAIN_GREEN,
                Color.WHITE
        );

        resultBtn.setFont(
                ThemeManager.titleFont(28)
        );

        resultBtn.addActionListener(e -> {

            Object[] options = {
                    "네",
                    "아니요"
            };

            int result =
                    JOptionPane.showOptionDialog(
                            this,
                            "선택을 완료하고 결과를 확인하실건가요?",
                            "알림",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            options,
                            null
                    );

            if (result == 0) {

                timer.stop();

                memoryPanel.setShoppingTime(
                        elapsedSeconds
                );

                calculateResult();

                memoryPanel.showResultScreen();
            }
        });

        // 완료 버튼 + 타이머 영역
        resultButtonPanel =
                new JPanel(
                        new GridLayout(
                                2, 1, 0, 10
                        )
                );

        resultButtonPanel.setOpaque(false);

        resultButtonPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 20, 0, 20
                )
        );

        // =========================
        // 타이머
        // =========================

        timerLabel = new JLabel(
                "00 : 00",
                SwingConstants.CENTER
        );

        timerLabel.setFont(
                ThemeManager.titleFont(36)
        );

        // =========================
        // 바구니
        // =========================

        basketPanel = new ThemeManager.RoundedPanel(
                Color.WHITE,
                Color.BLACK,
                2,
                ThemeManager.ARC_MID
        );

        basketWrapper =
                new JPanel(
                        new BorderLayout()
                );

        basketWrapper.setOpaque(false);

        basketWrapper.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 0, 30, 40
                )
        );

        basketWrapper.setPreferredSize(
                new Dimension(
                        600,
                        140
                )
        );

        // =========================
        // ShoppingPanel 전체
        // =========================

        setLayout(
                new BorderLayout()
        );

        setBackground(
                ThemeManager.DARK_BG
        );

        ThemeManager.RoundedPanel innerPanel =
                new ThemeManager.RoundedPanel(
                        ThemeManager.CREAM_BG,
                        ThemeManager.DARK_BG,
                        3,
                        ThemeManager.ARC_LARGE
                );

        innerPanel.setLayout(
                new BorderLayout()
        );

        // 진열대 + 바구니 통합
        JPanel gameAreaPanel =
                new JPanel(
                        new BorderLayout()
                );

        gameAreaPanel.setOpaque(false);

        // 진열대
        shelfWrapper.add(
                shelfPanel,
                BorderLayout.CENTER
        );

        // 바구니
        basketWrapper.add(
                basketPanel,
                BorderLayout.CENTER
        );

        // 타이머 + 완료 버튼
        basketWrapper.add(
                resultButtonPanel,
                BorderLayout.WEST
        );

        gameAreaPanel.add(
                shelfWrapper,
                BorderLayout.CENTER
        );

        gameAreaPanel.add(
                basketWrapper,
                BorderLayout.SOUTH
        );

        innerPanel.add(
                gameAreaPanel,
                BorderLayout.CENTER
        );

        resultButtonPanel.add(
                timerLabel
        );

        resultButtonPanel.add(
                resultBtn
        );

        add(
                innerPanel,
                BorderLayout.CENTER
        );

        // 화면 크기 변경 감지
        addComponentListener(
                new java.awt.event.ComponentAdapter() {

                    @Override
                    public void componentResized(
                            java.awt.event.ComponentEvent e) {

                        resizeComponents();
                    }
                }
        );
    }

    // =========================
    // 화면 크기에 따른 반응형 처리
    // =========================

    private void resizeComponents() {

        double scale =
                memoryPanel.getScale(
                        getWidth(),
                        getHeight()
                );

        if (scale < 0.7) {
            scale = 0.7;
        }

        // 완료 버튼
        resultBtn.setFont(
                ThemeManager.titleFont(
                        (int)(28 * scale)
                )
        );

        // 타이머
        timerLabel.setFont(
                ThemeManager.titleFont(
                        (int)(36 * scale)
                )
        );

        // 진열대 여백
        shelfWrapper.setBorder(
                BorderFactory.createEmptyBorder(
                        0,
                        (int)(40 * scale),
                        (int)(40 * scale),
                        (int)(40 * scale)
                )
        );

        // 바구니 여백
        basketWrapper.setBorder(
                BorderFactory.createEmptyBorder(
                        (int)(10 * scale),
                        0,
                        (int)(30 * scale),
                        (int)(40 * scale)
                )
        );

        // 바구니 크기
        basketWrapper.setPreferredSize(
                new Dimension(
                        (int)(600 * scale),
                        (int)(140 * scale)
                )
        );

        // 타이머 / 완료 버튼 영역
        resultButtonPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        0,
                        (int)(20 * scale),
                        0,
                        (int)(20 * scale)
                )
        );

        // 이미 생성된 진열대 버튼 재생성
        if (!shelfItems.isEmpty()) {
            updateShelf();
        }

        // 이미 바구니에 물품이 있는 경우 재생성
        if (!cartItems.isEmpty()) {
            updateBasket();
        }

        revalidate();
        repaint();
    }

    // =========================
    // 진열대 생성
    // =========================

    private void createShelfItems() {

        shelfItems.clear();

        // 앞에서 외운 정답 목록
        ArrayList<String> shoppingList =
                memoryPanel.getShoppingList();

        // 정답 물품 먼저 추가
        shelfItems.addAll(
                shoppingList
        );

        // 정답이 아닌 물품
        ArrayList<String> otherItems =
                new ArrayList<>();

        for (String item :
                memoryPanel.getAllItems()) {

            if (!shoppingList.contains(item)) {
                otherItems.add(item);
            }
        }

        Collections.shuffle(
                otherItems
        );

        int shelfCount =
                memoryPanel.getShelfCount();

        // 난이도별 진열대 배치
        if (shelfCount == 7) {

            shelfPanel.setLayout(
                    new GridLayout(
                            2, 4, 10, 10
                    )
            );

        }
        else if (shelfCount == 10) {

            shelfPanel.setLayout(
                    new GridLayout(
                            2, 5, 10, 10
                    )
            );

        }
        else {

            shelfPanel.setLayout(
                    new GridLayout(
                            2, 6, 10, 10
                    )
            );
        }

        int needCount =
                shelfCount
                        - shoppingList.size();

        for (int i = 0;
             i < needCount;
             i++) {

            shelfItems.add(
                    otherItems.get(i)
            );
        }

        // 정답 위치 섞기
        Collections.shuffle(
                shelfItems
        );

        updateShelf();
    }

    // =========================
    // 진열대 화면 갱신
    // =========================

    private void updateShelf() {

        shelfPanel.removeAll();

        for (String item :
                shelfItems) {

            shelfPanel.add(
                    createShelfButton(item)
            );
        }

        shelfPanel.revalidate();
        shelfPanel.repaint();
    }

    // =========================
    // 바구니 화면 갱신
    // =========================

    private void updateBasket() {

        double scale =
                memoryPanel.getScale(
                        getWidth(),
                        getHeight()
                );

        if (scale < 0.7) {
            scale = 0.7;
        }

        int imageSize =
                (int)(60 * scale);

        basketPanel.removeAll();

        int maxCount =
                memoryPanel.getListCount();

        // 현재 담긴 물품
        for (String item :
                cartItems) {

            String imagePath =
                    memoryPanel.getItemImagePath(
                            item
                    );

            ImageIcon originIcon =
                    new ImageIcon(
                            getClass().getResource(
                                    imagePath
                            )
                    );

            Image resizedImage =
                    originIcon.getImage()
                            .getScaledInstance(
                                    imageSize,
                                    imageSize,
                                    Image.SCALE_SMOOTH
                            );

            ImageIcon itemIcon =
                    new ImageIcon(
                            resizedImage
                    );

            JButton cartBtn =
                    new JButton(
                            item,
                            itemIcon
                    );

            cartBtn.setFont(
                    ThemeManager.titleFont(
                            (int)(18 * scale)
                    )
            );

            cartBtn.setHorizontalTextPosition(
                    SwingConstants.CENTER
            );

            cartBtn.setVerticalTextPosition(
                    SwingConstants.BOTTOM
            );

            cartBtn.setIconTextGap(
                    (int)(3 * scale)
            );

            // 배경 제거
            cartBtn.setContentAreaFilled(false);
            cartBtn.setFocusPainted(false);
            cartBtn.setOpaque(false);

            // 바구니에서 다시 진열대로
            cartBtn.addActionListener(e -> {

                cartItems.remove(item);

                shelfItems.add(item);

                updateShelf();
                updateBasket();
            });

            basketPanel.add(
                    cartBtn
            );
        }

        // 남은 빈칸
        for (int i = cartItems.size();
             i < maxCount;
             i++) {

            JPanel emptySlot =
                    new ThemeManager.RoundedPanel(
                            Color.WHITE,
                            Color.LIGHT_GRAY,
                            1,
                            ThemeManager.ARC_SMALL
                    );

            basketPanel.add(
                    emptySlot
            );
        }

        basketPanel.revalidate();
        basketPanel.repaint();
    }

    // =========================
    // 바구니 기본 생성
    // =========================

    private void createBasket() {

        basketPanel.removeAll();

        int basketCount =
                memoryPanel.getListCount();

        basketPanel.setLayout(
                new GridLayout(
                        1,
                        basketCount,
                        0,
                        0
                )
        );

        for (int i = 0;
             i < basketCount;
             i++) {

            JPanel slot =
                    new ThemeManager.RoundedPanel(
                            Color.WHITE,
                            Color.LIGHT_GRAY,
                            1,
                            ThemeManager.ARC_SMALL
                    );

            basketPanel.add(
                    slot
            );
        }

        basketPanel.revalidate();
        basketPanel.repaint();
    }

    // =========================
    // 진열대 물품 버튼
    // =========================

    private JButton createShelfButton(
            String item) {

        double scale =
                memoryPanel.getScale(
                        getWidth(),
                        getHeight()
                );

        if (scale < 0.7) {
            scale = 0.7;
        }

        int imageSize =
                (int)(90 * scale);

        String imagePath =
                memoryPanel.getItemImagePath(
                        item
                );

        ImageIcon originIcon =
                new ImageIcon(
                        getClass().getResource(
                                imagePath
                        )
                );

        Image resizedImage =
                originIcon.getImage()
                        .getScaledInstance(
                                imageSize,
                                imageSize,
                                Image.SCALE_SMOOTH
                        );

        ImageIcon itemIcon =
                new ImageIcon(
                        resizedImage
                );

        JButton itemBtn =
                new JButton(
                        item,
                        itemIcon
                );

        itemBtn.setFont(
                ThemeManager.titleFont(
                        (int)(18 * scale)
                )
        );

        itemBtn.setHorizontalTextPosition(
                SwingConstants.CENTER
        );

        itemBtn.setVerticalTextPosition(
                SwingConstants.BOTTOM
        );

        itemBtn.setIconTextGap(
                (int)(5 * scale)
        );

        itemBtn.setFocusPainted(false);
        itemBtn.setContentAreaFilled(false);
        itemBtn.setBorderPainted(false);
        itemBtn.setOpaque(false);

        itemBtn.addActionListener(e -> {

            // 바구니가 가득 찬 경우
            if (cartItems.size()
                    >= memoryPanel.getListCount()) {

                return;
            }

            // 진열대에서 제거
            shelfItems.remove(item);

            // 바구니에 추가
            cartItems.add(item);

            updateShelf();
            updateBasket();
        });

        return itemBtn;
    }

    // =========================
    // 결과 계산
    // =========================

    private void calculateResult() {

        ArrayList<String> answerList =
                memoryPanel.getShoppingList();

        int correctCount = 0;

        ArrayList<String> wrongItems =
                new ArrayList<>();

        ArrayList<String> missingItems =
                new ArrayList<>();

        // 사용자가 고른 물품
        for (String item :
                cartItems) {

            if (answerList.contains(item)) {

                correctCount++;

            }
            else {

                wrongItems.add(item);
            }
        }

        // 정답인데 선택하지 않은 물품
        for (String item :
                answerList) {

            if (!cartItems.contains(item)) {

                missingItems.add(item);
            }
        }

        int score =
                (int)Math.round(
                        (double)correctCount
                                / answerList.size()
                                * 100
                );

        memoryPanel.setScore(
                score
        );

        memoryPanel.setWrongItems(
                wrongItems
        );

        memoryPanel.setMissingItems(
                missingItems
        );
    }

    // =========================
    // Shopping 화면 시작
    // =========================

    public void startShopping() {

        createShelfItems();
        createBasket();
        startTimer();
    }

    // =========================
    // 타이머
    // =========================

    private void startTimer() {

        elapsedSeconds = 0;

        timerLabel.setText(
                "00 : 00"
        );

        timer = new Timer(
                1000,
                e -> {

                    elapsedSeconds++;

                    int minute =
                            elapsedSeconds / 60;

                    int second =
                            elapsedSeconds % 60;

                    timerLabel.setText(
                            String.format(
                                    "%02d : %02d",
                                    minute,
                                    second
                            )
                    );
                }
        );

        timer.start();
    }

    // =========================
    // 초기화
    // =========================

    public void resetShopping() {

        cartItems.clear();

        shelfPanel.removeAll();
        basketPanel.removeAll();

        shelfPanel.revalidate();
        shelfPanel.repaint();

        basketPanel.revalidate();
        basketPanel.repaint();
    }
}