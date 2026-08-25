package game.word;

import javax.swing.*;
import java.awt.*;
import view.ThemeManager;

public class WordIntroPanel extends JPanel {

    // 컨테이너에게 "나 시작 버튼 눌렸어!"라고 알려줄 리스너
    public interface IntroListener {
        void onStartClicked();
    }

    public WordIntroPanel(IntroListener listener) {
        // 🌟 바깥 배경 + 카드로 감싸기 (GameSelectPanel과 동일한 구조)
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        // 1. 타이틀 영역
        gbc.insets = new Insets(0, 0, 80, 0);
        JLabel titleLabel = new JLabel("언어 능력 | 낱말 맞추기");
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 55));
        titleLabel.setForeground(ThemeManager.TEXT_DARK);
        card.add(titleLabel, gbc);

        // 2. 게임 설명 영역
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 120, 0);
        String descText = "<html><div style='text-align: center; line-height: 160%;'>"
                + "제시된 그림을 보고 빈칸에 들어갈<br>"
                + "알맞은 낱말을 찾아 완성하는 게임!<br><br>"
                + "제한 시간 안에 정답을 맞추면 <b>성공!</b>"
                + "</div></html>";
        JLabel descLabel = new JLabel(descText);
        descLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 28));
        descLabel.setForeground(ThemeManager.TEXT_DARK);
        card.add(descLabel, gbc);

        // 3. 게임 시작 버튼 영역
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);

        JButton startBtn = new JButton("게임시작") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.MAIN_GREEN);
                if (getModel().isRollover()) {
                    g2.setColor(ThemeManager.MAIN_GREEN.darker());
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        startBtn.setFont(new Font("맑은 고딕", Font.BOLD, 36));
        startBtn.setForeground(Color.WHITE);
        startBtn.setFocusPainted(false);
        startBtn.setContentAreaFilled(false);
        startBtn.setBorderPainted(false);
        startBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        startBtn.setPreferredSize(new Dimension(320, 90));

        startBtn.addActionListener(e -> {
            if (listener != null) listener.onStartClicked();
        });

        card.add(startBtn, gbc);

        add(card, BorderLayout.CENTER);
    }
}
