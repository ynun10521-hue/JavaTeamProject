package game.picture;

import javax.swing.*;
import java.awt.*;
import view.MainFrame;
import view.ThemeManager;

public class PictureIntroPanel extends JPanel {

    private static final int BASE_W = 900;
    private static final int BASE_H = 600;

    private MainFrame mainFrame;

    // 반응형 처리를 위해 필드로 저장 (IntroPanel/FocusIntroPanel과 동일한 패턴)
    private JLabel title;
    private JLabel description;
    private ThemeManager.RoundedButton startBtn;
    private ThemeManager.RoundedPanel innerPanel;
    private JPanel buttonPanel;
    private JPanel titlePanel;

    public PictureIntroPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        // 바깥 배경
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // 내부 배경
        innerPanel = new ThemeManager.RoundedPanel(ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        innerPanel.setLayout(new BorderLayout());
        innerPanel.setBorder(BorderFactory.createEmptyBorder(50, 70, 50, 70));

     // 제목
        title = new JLabel("시각 인지 | 그림 맞추기", SwingConstants.CENTER);
        title.setFont(ThemeManager.titleFont(56));
        title.setForeground(ThemeManager.TEXT_DARK);

        // 제목 옆 이미지
        ImageIcon originalIcon = new ImageIcon(getClass().getResource("/images/images.picturegame/cardgame.png"));
        Image resizedImage = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        JLabel titleIcon = new JLabel(new ImageIcon(resizedImage));

        // 제목 + 이미지 패널
        titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));
        titlePanel.add(title);
        titlePanel.add(titleIcon);

        // 설명
        description = new JLabel(
                "<html><center>"
                        + "같은 그림의 짝을 <b>모두</b> 찾아내는 게임!<br>"
                        + "제한 시간 안에 모든 짝을 찾으면 <b>성공!</b><br>"
                        + "틀려도 괜찮아요! 천천히 도전해요"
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
        startBtn.setFont(ThemeManager.titleFont(36));
        startBtn.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));
        startBtn.addActionListener(e -> {
            // [게임시작] 버튼을 누르면 난이도 선택 화면으로 넘어가게 합니다!
            mainFrame.showScreen("DIFFICULTY");
        });

        buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
        buttonPanel.add(startBtn);

        innerPanel.add(titlePanel, BorderLayout.NORTH);
        innerPanel.add(descriptionWrap, BorderLayout.CENTER);
        innerPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(innerPanel, BorderLayout.CENTER);

        // 화면 크기 변경 감지 (반응형)
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                resizeComponents();
            }
        });
    }

    private void resizeComponents() {
        if (getWidth() == 0 || getHeight() == 0) return;

        double scale = Math.min(getWidth() / (double) BASE_W, getHeight() / (double) BASE_H);
        if (scale < 0.7) scale = 0.7;

        title.setFont(ThemeManager.titleFont((int) (56 * scale)));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, (int) (40 * scale), 0));

        description.setFont(ThemeManager.bodyFont((int) (28 * scale)));

        startBtn.setFont(ThemeManager.titleFont((int) (36 * scale)));
        startBtn.setBorder(BorderFactory.createEmptyBorder(
                (int) (20 * scale), (int) (60 * scale), (int) (20 * scale), (int) (60 * scale)));

        innerPanel.setBorder(BorderFactory.createEmptyBorder(
                (int) (50 * scale), (int) (70 * scale), (int) (50 * scale), (int) (70 * scale)));

        buttonPanel.setBorder(BorderFactory.createEmptyBorder((int) (50 * scale), 0, 0, 0));

        revalidate();
        repaint();
    }
}
