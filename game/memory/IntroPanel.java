package game.memory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagLayout;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import view.ThemeManager;

public class IntroPanel extends JPanel {

    private MemoryPanel game;

    // 반응형 처리를 위해 필드로 저장
    private JLabel title;
    private JLabel description;

    private ThemeManager.RoundedButton startBtn;
    private ThemeManager.RoundedPanel innerPanel;

    private JPanel buttonPanel;

    private Image cartImage;

    // MartShoppingGame
    public IntroPanel(MemoryPanel game) {

        this.game = game;

        // 제목 옆 미니카트 이미지
        ImageIcon originIcon = new ImageIcon(
                getClass().getResource(
                        "/images/images.memorygame/mini-cart.png"
                )
        );

        cartImage = originIcon.getImage();

        Image resizedImage = cartImage.getScaledInstance(
                50,
                50,
                Image.SCALE_SMOOTH
        );

        ImageIcon cartIcon = new ImageIcon(resizedImage);

        // 바깥 배경
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);

        setBorder(
                BorderFactory.createEmptyBorder(
                        30, 30, 30, 30
                )
        );

        // 내부 배경
        innerPanel = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG,
                ThemeManager.DARK_BG,
                3,
                ThemeManager.ARC_LARGE
        );

        innerPanel.setLayout(new BorderLayout());

        innerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        90, 90, 90, 90
                )
        );

        // 제목
        title = new JLabel(
                "기억력 | 마트에서 장보기",
                cartIcon,
                SwingConstants.CENTER
        );

        title.setFont(
                ThemeManager.titleFont(58)
        );

        title.setForeground(
                ThemeManager.TEXT_DARK
        );

        title.setHorizontalTextPosition(
                SwingConstants.LEFT
        );

        title.setIconTextGap(14);

        title.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 0, 40, 0
                )
        );

        // 설명
        description = new JLabel(
                "<html><center>"
                        + "장보기 "
                        + "<b>목록</b>"
                        + "을"
                        + " <b>기억</b>"
                        + "한 후<br>"
                        + "진열장에서 물품을 선택하는 게임!"
                        + "</center></html>",
                SwingConstants.CENTER
        );

        description.setFont(
                ThemeManager.bodyFont(40)
        );

        description.setForeground(
                ThemeManager.TEXT_DARK
        );

        JPanel descriptionWrap =
                new JPanel(new GridBagLayout());

        descriptionWrap.setOpaque(false);
        descriptionWrap.add(description);

        // 게임 시작 버튼
        startBtn = new ThemeManager.RoundedButton(
                "게임시작",
                ThemeManager.MAIN_GREEN,
                Color.WHITE
        );

        startBtn.setFont(
                ThemeManager.titleFont(38)
        );

        startBtn.setBorder(
                BorderFactory.createEmptyBorder(
                        26, 70, 26, 70
                )
        );

        // 시작 버튼 클릭
        startBtn.addActionListener(e -> {
            game.showScreen("DIFFICULTY");
        });

        // 버튼 영역
        buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);

        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        50, 0, 0, 0
                )
        );

        buttonPanel.add(startBtn);

        // 카드 안에 제목 / 설명 / 버튼
        innerPanel.add(
                title,
                BorderLayout.NORTH
        );

        innerPanel.add(
                descriptionWrap,
                BorderLayout.CENTER
        );

        innerPanel.add(
                buttonPanel,
                BorderLayout.SOUTH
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
                game.getScale(
                        getWidth(),
                        getHeight()
                );

        // 지나치게 작아지는 것 방지
        if (scale < 0.7) {
            scale = 0.7;
        }

        // 제목
        title.setFont(
                ThemeManager.titleFont(
                        (int)(58 * scale)
                )
        );

        // 설명
        description.setFont(
                ThemeManager.bodyFont(
                        (int)(40 * scale)
                )
        );

        // 게임 시작 버튼 글자
        startBtn.setFont(
                ThemeManager.titleFont(
                        (int)(38 * scale)
                )
        );

        // 시작 버튼 내부 여백
        startBtn.setBorder(
                BorderFactory.createEmptyBorder(
                        (int)(26 * scale),
                        (int)(70 * scale),
                        (int)(26 * scale),
                        (int)(70 * scale)
                )
        );

        // 내부 카드 여백
        innerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        (int)(90 * scale),
                        (int)(90 * scale),
                        (int)(90 * scale),
                        (int)(90 * scale)
                )
        );

        // 제목 아래 여백
        title.setBorder(
                BorderFactory.createEmptyBorder(
                        0,
                        0,
                        (int)(40 * scale),
                        0
                )
        );

        // 제목과 이미지 사이 간격
        title.setIconTextGap(
                (int)(14 * scale)
        );

        // 시작 버튼 위쪽 여백
        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        (int)(50 * scale),
                        0,
                        0,
                        0
                )
        );

        // 제목 옆 카트 이미지
        int iconSize =
                (int)(50 * scale);

        Image resized =
                cartImage.getScaledInstance(
                        iconSize,
                        iconSize,
                        Image.SCALE_SMOOTH
                );

        title.setIcon(
                new ImageIcon(resized)
        );

        revalidate();
        repaint();
    }
}