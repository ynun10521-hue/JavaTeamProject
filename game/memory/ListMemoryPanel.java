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
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import view.ThemeManager;

public class ListMemoryPanel extends JPanel {

    private MemoryPanel memoryPanel;

    private JPanel itemPanel;
    private JLabel timerLabel;
    private Timer timer;
    private int elapsedSeconds = 0;

    // 반응형 처리를 위해 필드로 저장
    private JLabel titleLabel;
    private ThemeManager.RoundedButton shoppingBtn;

    private ThemeManager.RoundedPanel innerPanel;
    private JPanel timerPanel;
    private JPanel buttonPanel;

    // 물품 이미지/라벨 반응형 처리
    private ArrayList<JLabel> itemLabels = new ArrayList<>();
    private ArrayList<Image> itemImages = new ArrayList<>();

    public ListMemoryPanel(MemoryPanel memoryPanel) {

        this.memoryPanel = memoryPanel;

        // 바깥 배경
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);

        setBorder(
                BorderFactory.createEmptyBorder(
                        30, 30, 30, 30
                )
        );

        // 내부 큰 카드
        innerPanel = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG,
                ThemeManager.DARK_BG,
                3,
                ThemeManager.ARC_LARGE
        );

        innerPanel.setLayout(new BorderLayout());

        innerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        24, 40, 24, 40
                )
        );

        // 제목
        titleLabel = new JLabel(
                "물품 목록",
                SwingConstants.CENTER
        );

        titleLabel.setFont(
                ThemeManager.titleFont(32)
        );

        // 제목 틀
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);

        titlePanel.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 0, 20, 0
                )
        );

        // 타이머
        timerLabel = new JLabel(
                "00 : 00",
                SwingConstants.CENTER
        );

        timerLabel.setFont(
                ThemeManager.titleFont(36)
        );

        // 타이머 영역
        timerPanel = new JPanel(new BorderLayout());
        timerPanel.setOpaque(false);

        timerPanel.setPreferredSize(
                new Dimension(160, 100)
        );

        timerPanel.add(
                timerLabel,
                BorderLayout.NORTH
        );

        // 장보러 가기 버튼
        shoppingBtn = new ThemeManager.RoundedButton(
                "장보러 가기",
                ThemeManager.MAIN_GREEN,
                Color.WHITE
        );

        shoppingBtn.setFont(
                ThemeManager.titleFont(28)
        );

        // 다음 화면으로 넘어가기 전 알림창
        shoppingBtn.addActionListener(e -> {

            Object[] options = {
                    "네",
                    "아니요"
            };

            int result = JOptionPane.showOptionDialog(
                    this,
                    "목록 확인을 마치고 장보기를 시작하실건가요?",
                    "알림",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    null
            );

            if (result == 0) {

                timer.stop();

                memoryPanel.setMemoryTime(
                        elapsedSeconds
                );

                memoryPanel.startShoppingScreen();
            }
        });

        // 장보러 가기 버튼 영역
        buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);

        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 0, 10, 0
                )
        );

        // 물품 목록 영역
        itemPanel = new ThemeManager.RoundedPanel(
                Color.WHITE,
                Color.BLACK,
                2,
                ThemeManager.ARC_MID
        );

        titlePanel.add(titleLabel);
        buttonPanel.add(shoppingBtn);

        // 제목 / 목록 / 버튼을 묶는 영역
        JPanel centerArea =
                new JPanel(new BorderLayout());

        centerArea.setOpaque(false);

        centerArea.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 24, 0, 0
                )
        );

        centerArea.add(
                titlePanel,
                BorderLayout.NORTH
        );

        centerArea.add(
                itemPanel,
                BorderLayout.CENTER
        );

        centerArea.add(
                buttonPanel,
                BorderLayout.SOUTH
        );

        // 타이머 + 목록을 같은 큰 카드 안에 배치
        innerPanel.add(
                timerPanel,
                BorderLayout.WEST
        );

        innerPanel.add(
                centerArea,
                BorderLayout.CENTER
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

    private void resizeComponents() {

        double scale =
                memoryPanel.getScale(
                        getWidth(),
                        getHeight()
                );

        // 지나치게 작아지는 것 방지
        if (scale < 0.7) {
            scale = 0.7;
        }

        // 내부 카드 여백
        innerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        (int)(24 * scale),
                        (int)(40 * scale),
                        (int)(24 * scale),
                        (int)(40 * scale)
                )
        );

        // 제목
        titleLabel.setFont(
                ThemeManager.titleFont(
                        (int)(32 * scale)
                )
        );

        // 타이머
        timerLabel.setFont(
                ThemeManager.titleFont(
                        (int)(36 * scale)
                )
        );

        timerPanel.setPreferredSize(
                new Dimension(
                        (int)(160 * scale),
                        (int)(100 * scale)
                )
        );

        // 장보러 가기 버튼
        shoppingBtn.setFont(
                ThemeManager.titleFont(
                        (int)(28 * scale)
                )
        );

        // 물품 목록 글자 / 이미지
        for (int i = 0; i < itemLabels.size(); i++) {

            JLabel label =
                    itemLabels.get(i);

            Image originalImage =
                    itemImages.get(i);

            label.setFont(
                    ThemeManager.titleFont(
                            (int)(28 * scale)
                    )
            );

            int imageSize =
                    (int)(40 * scale);

            Image resizedImage =
                    originalImage.getScaledInstance(
                            imageSize,
                            imageSize,
                            Image.SCALE_SMOOTH
                    );

            label.setIcon(
                    new ImageIcon(resizedImage)
            );

            label.setIconTextGap(
                    (int)(10 * scale)
            );
        }

        revalidate();
        repaint();
    }

    private void createRandomList() {

        String[] allItems =
                memoryPanel.getAllItems();

        ArrayList<String> items =
                new ArrayList<>();

        for (String item : allItems) {
            items.add(item);
        }

        Collections.shuffle(items);

        int listCount =
                memoryPanel.getListCount();

        ArrayList<String> selectedItems =
                new ArrayList<>();

        for (int i = 0; i < listCount; i++) {
            selectedItems.add(
                    items.get(i)
            );
        }

        // ShoppingPanel에서도 사용할 수 있도록 저장
        memoryPanel.setShoppingList(
                selectedItems
        );

        // 기존 목록 제거
        itemPanel.removeAll();

        // 반응형용 목록 초기화
        itemLabels.clear();
        itemImages.clear();

        // 난이도에 맞춰 세로 배치
        itemPanel.setLayout(
                new GridLayout(
                        listCount,
                        1,
                        0,
                        10
                )
        );

        double scale =
                memoryPanel.getScale(
                        getWidth(),
                        getHeight()
                );

        if (scale < 0.7) {
            scale = 0.7;
        }

        // 랜덤 물품 표시
        for (String item : selectedItems) {

            String imagePath =
                    memoryPanel.getItemImagePath(item);

            ImageIcon originIcon =
                    new ImageIcon(
                            getClass().getResource(
                                    imagePath
                            )
                    );

            Image originalImage =
                    originIcon.getImage();

            int imageSize =
                    (int)(40 * scale);

            Image resizedImage =
                    originalImage.getScaledInstance(
                            imageSize,
                            imageSize,
                            Image.SCALE_SMOOTH
                    );

            ImageIcon itemIcon =
                    new ImageIcon(resizedImage);

            JLabel itemLabel =
                    new JLabel(
                            item,
                            itemIcon,
                            SwingConstants.CENTER
                    );

            itemLabel.setHorizontalTextPosition(
                    SwingConstants.LEFT
            );

            itemLabel.setIconTextGap(
                    (int)(10 * scale)
            );

            itemLabel.setFont(
                    ThemeManager.titleFont(
                            (int)(28 * scale)
                    )
            );

            // 리사이즈 때 다시 사용할 수 있도록 저장
            itemLabels.add(itemLabel);
            itemImages.add(originalImage);

            itemPanel.add(itemLabel);
        }

        itemPanel.revalidate();
        itemPanel.repaint();
    }

    // 처음 만들어질 때 바로 실행되는 것을 방지
    public void startList() {

        createRandomList();
        startTimer();
    }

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
}