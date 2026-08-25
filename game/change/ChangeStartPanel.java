package game.change;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import view.ThemeManager;

public class ChangeStartPanel extends JPanel {

    private ChangeGamePanel game;

    //반응형 처리를 위해 필드로 저장
    private JLabel title;
    private JLabel description;

    private ThemeManager.RoundedButton startBtn;
    private ThemeManager.RoundedPanel innerPanel;

    private JPanel buttonPanel;

    private Image cashImage;

    public ChangeStartPanel(ChangeGamePanel game) {

        this.game = game;

        //제목 옆에 추가할 미니카드 이미지
        ImageIcon originIcon = new ImageIcon(getClass().getResource("/images/images.changegame/cashIcon.png"));
        cashImage = originIcon.getImage();
        Image resizedImage = cashImage.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
        ImageIcon cashIcon = new ImageIcon(resizedImage);

        // 바깥 배경
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // 내부 배경
        innerPanel = new ThemeManager.RoundedPanel(ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        innerPanel.setLayout(new BorderLayout());
        innerPanel.setBorder(BorderFactory.createEmptyBorder(50, 70, 50, 70));

        //제목글자
        title = new JLabel("계산능력 | 거스름돈 주기", cashIcon, SwingConstants.CENTER);
        title.setFont(ThemeManager.titleFont(56));
        title.setForeground(ThemeManager.TEXT_DARK);
        title.setHorizontalTextPosition(SwingConstants.LEFT);
        title.setIconTextGap(14);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));

        //설명글자
        description = new JLabel(
                "<html><center>"
                        + "물건의 "
                        + "<b>가격 </b>"
                        + "과 "
                        + "<b>지불 금액</b>"
                        + "을 보고<br>"
                        + "알맞은 거스름돈을 계산하는 게임!"
                        + "</center></html>",
                SwingConstants.CENTER
        );

        description.setFont(ThemeManager.bodyFont(28));
        description.setForeground(ThemeManager.TEXT_DARK);

        JPanel descriptionWrap = new JPanel(new GridBagLayout());
        descriptionWrap.setOpaque(false);
        descriptionWrap.add(description);

        // 게임 시작 버튼
        startBtn = new ThemeManager.RoundedButton("게임시작", ThemeManager.MAIN_GREEN, Color.WHITE);
        startBtn.setFont(ThemeManager.titleFont(38));
        startBtn.setBorder(BorderFactory.createEmptyBorder(26, 70, 26, 70));

        // 시작버튼 클릭 이벤트
        startBtn.addActionListener(e -> {
            game.showScreen("DIFFICULTY");
        });

        // 버튼 영역
        buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
        buttonPanel.add(startBtn);

        //하얀 패널 안에 버튼과 텍스트가 들어가도록
        innerPanel.add(title, BorderLayout.NORTH);
        innerPanel.add(descriptionWrap, BorderLayout.CENTER);
        innerPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(innerPanel, BorderLayout.CENTER);

        //크기에 따라 바뀌는 코드를 화면에 불러오기
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                resizeComponents();
            }
        });
    }

    private void resizeComponents() {

        double scale = game.getScale(getWidth(), getHeight());

        // 너무 작아지는 것 방지
        if (scale < 0.7) scale = 0.7;

        // 제목
        title.setFont(ThemeManager.titleFont((int)(56 * scale)));

        // 설명
        description.setFont(ThemeManager.bodyFont((int)(28 * scale)));

        // 게임 시작 버튼 글자
        startBtn.setFont(ThemeManager.titleFont((int)(38 * scale)));

        // 시작 버튼 내부 여백
        startBtn.setBorder(BorderFactory.createEmptyBorder((int)(26 * scale), (int)(70 * scale), (int)(26 * scale), (int)(70 * scale)));

        // 내부 카드 여백
        innerPanel.setBorder(BorderFactory.createEmptyBorder((int)(50 * scale), (int)(70 * scale), (int)(50 * scale), (int)(70 * scale)));

        // 제목 아래 여백
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, (int)(40 * scale), 0));

        // 제목과 이미지 사이 간격
        title.setIconTextGap((int)(14 * scale));

        // 시작 버튼 위쪽 여백
        buttonPanel.setBorder(BorderFactory.createEmptyBorder((int)(50 * scale), 0, 0, 0));

        // 제목 옆 아이콘
        int iconSize = (int)(50 * scale);
        Image resized = cashImage.getScaledInstance(iconSize, iconSize, Image.SCALE_SMOOTH);
        title.setIcon(new ImageIcon(resized));

        revalidate();
        repaint();
    }
}