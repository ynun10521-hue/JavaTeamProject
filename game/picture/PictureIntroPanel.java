package game.picture;

import javax.swing.*;
import java.awt.*;
import view.MainFrame;
import view.ThemeManager;

public class PictureIntroPanel extends JPanel {

    private MainFrame mainFrame;

    public PictureIntroPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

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
        gbc.insets = new Insets(0, 0, 80, 0); // 타이틀 아래 여백 80px
        JLabel titleLabel = new JLabel("시각 인지 | 그림 맞추기"); // 카테고리 이름은 원하시는 대로 수정하세요!
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 55));
        titleLabel.setForeground(ThemeManager.TEXT_DARK);
        card.add(titleLabel, gbc);

        // 2. 게임 설명 영역
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 120, 0); // 설명 아래 여백 120px
        String descText = "<html><div style='text-align: center; line-height: 160%;'>"
                + "같은 그림의 짝을 <b>모두</b> 찾아내는 게임!<br>"
                + "제한 시간 안에 모든 짝을 찾으면 <b>성공!</b><br>"
                + "틀려도 괜찮아요! 천천히 도전해요"
                + "</div></html>";
        JLabel descLabel = new JLabel(descText);
        descLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 28));
        descLabel.setForeground(ThemeManager.TEXT_DARK);
        card.add(descLabel, gbc);

        // 3. 게임 시작 버튼 영역
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);

        // 사진에 있는 둥근 초록색 버튼 디자인 완벽 재현
        JButton startBtn = new JButton("게임시작") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.MAIN_GREEN);
                // 마우스 올렸을 때 색상 살짝 어두워지는 디테일
                if (getModel().isRollover()) {
                    g2.setColor(ThemeManager.MAIN_GREEN.darker());
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20); // 둥근 모서리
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
        startBtn.setPreferredSize(new Dimension(320, 90)); // 사진처럼 가로로 넓직한 사이즈

        startBtn.addActionListener(e -> {
            // [게임시작] 버튼을 누르면 난이도 선택 화면으로 넘어가게 합니다!
            mainFrame.showScreen("DIFFICULTY");
        });

        card.add(startBtn, gbc);

        add(card, BorderLayout.CENTER);
    }
}
