package game.focus;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import view.ThemeManager;

public class FocusIntroPanel extends JPanel {

    private final FocusPanel game;

    // 반응형 처리를 위해 필드로 저장
    private JLabel title;
    private JLabel description;

    private ThemeManager.RoundedButton startBtn;
    private ThemeManager.RoundedPanel innerPanel;

    private JPanel buttonPanel;

    public FocusIntroPanel(FocusPanel game) {

        this.game = game;

        // 바깥 배경
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // 내부 배경
        innerPanel = new ThemeManager.RoundedPanel(ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        innerPanel.setLayout(new BorderLayout());
        innerPanel.setBorder(BorderFactory.createEmptyBorder(50, 70, 50, 70));

        // 제목
        title = new JLabel("집중력 향상 | 집중 타겟", SwingConstants.CENTER);
        title.setFont(ThemeManager.titleFont(56));
        title.setForeground(ThemeManager.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));

        // 설명
        description = new JLabel(
                "<html><center>"
                        + "집중 타겟은 제시된 그림과<br>"
                        + "같은 그림을 <b>모두</b> 선택하는 게임!<br><br>"
                        + "제한 시간 안에 목표 개수를 다 찾으면 <b>성공!</b>"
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

        startBtn.addActionListener(e -> {
            game.showCard("DIFFICULTY");
        });

        buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
        buttonPanel.add(startBtn);

        // 카드 안에 제목 / 설명 / 버튼
        innerPanel.add(title, BorderLayout.NORTH);
        innerPanel.add(descriptionWrap, BorderLayout.CENTER);
        innerPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(innerPanel, BorderLayout.CENTER);

        // 화면 크기 변경 감지
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                resizeComponents();
            }
        });
    }

    private void resizeComponents() {

        double scale = game.getScale(getWidth(), getHeight());
        if (scale < 0.7) scale = 0.7;
        title.setFont(ThemeManager.titleFont((int) (56 * scale)));
        description.setFont(ThemeManager.bodyFont((int) (28 * scale)));
        startBtn.setFont(ThemeManager.titleFont((int) (38 * scale)));
        startBtn.setBorder(BorderFactory.createEmptyBorder((int) (26 * scale), (int) (70 * scale), (int) (26 * scale), (int) (70 * scale)));
        innerPanel.setBorder(BorderFactory.createEmptyBorder((int) (50 * scale), (int) (70 * scale), (int) (50 * scale), (int) (70 * scale)));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, (int) (40 * scale), 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder((int) (50 * scale), 0, 0, 0));

        revalidate();
        repaint();
    }
}