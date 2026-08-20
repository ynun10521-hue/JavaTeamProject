package game.word;

import javax.swing.*;
import java.awt.*;
import model.Difficulty;
import view.ThemeManager;

public class WordDifficultyPanel extends JPanel {

    public interface DifficultySelectionListener {
        void onDifficultySelected(Difficulty difficulty);
    }

    private DifficultySelectionListener listener;

    public WordDifficultyPanel(DifficultySelectionListener listener) {
        this.listener = listener;
        setLayout(new BorderLayout());

        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 전체를 크림색 둥근 카드로 감쌈
        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BorderLayout());

        // --- 상단 제목 ---
        JLabel titleLabel = new JLabel("난이도를 선택해주세요", SwingConstants.CENTER);
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 45)); // 폰트 크기 살짝 조절
        titleLabel.setBorder(BorderFactory.createEmptyBorder(80, 0, 40, 0));
        card.add(titleLabel, BorderLayout.NORTH);

        // --- 중앙 버튼 영역 ---
        // 🌟 버튼 사이의 간격을 50으로 더 넓혀서 답답함을 없앴습니다!
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 50, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(80, 60, 150, 60));

        // 🌟 텍스트에 이모지를 추가하고 레이아웃을 다듬어서 세련되게 변경!
        String easyText = "<html><div style='text-align:center;'><span style='font-size:50px;'>🌱</span><br><br>쉬움<br><span style='font-size:18px; color:#555555;'>(사물/동물)</span></div></html>";
        String normalText = "<html><div style='text-align:center;'><span style='font-size:50px;'>🎯</span><br><br>보통<br><span style='font-size:18px; color:#555555;'>(사자성어)</span></div></html>";
        String hardText = "<html><div style='text-align:center;'><span style='font-size:50px;'>🔥</span><br><br>어려움<br><span style='font-size:18px; color:#555555;'>(긴 속담)</span></div></html>";

        // 파스텔 톤을 조금 더 부드럽고 뽀얗게 조절
        JButton easyBtn = new RoundedButton(easyText, ThemeManager.DF_GREEN);
        JButton normalBtn = new RoundedButton(normalText, ThemeManager.DF_YELLOW);
        JButton hardBtn = new RoundedButton(hardText, ThemeManager.DF_RED);

        easyBtn.addActionListener(e -> listener.onDifficultySelected(Difficulty.EASY));
        normalBtn.addActionListener(e -> listener.onDifficultySelected(Difficulty.NORMAL));
        hardBtn.addActionListener(e -> listener.onDifficultySelected(Difficulty.HARD));

        buttonPanel.add(easyBtn);
        buttonPanel.add(normalBtn);
        buttonPanel.add(hardBtn);

        card.add(buttonPanel, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }

    // =========================================================================
    // 🌟 [핵심] 딱딱한 네모 버튼 대신 '둥근 모서리 버튼'을 만들어주는 마법의 클래스!
    // =========================================================================
    class RoundedButton extends JButton {
        private Color bgColor;

        public RoundedButton(String text, Color bgColor) {
            super(text);
            this.bgColor = bgColor;
            setFont(new Font("맑은 고딕", Font.BOLD, 36));
            setForeground(new Color(40, 40, 40)); // 완전 검은색보다 살짝 부드러운 다크 그레이

            setOpaque(false); // 배경 투명화 (직접 그릴 거니까!)
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false); // 촌스러운 테두리 제거!
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            // 계단현상(깨짐) 방지 - 모서리를 부드럽게!
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 마우스가 올라갔을 때(Hover) 살짝 진해지는 애니메이션 효과
            if (getModel().isRollover()) {
                g2.setColor(bgColor.darker());
            } else {
                g2.setColor(bgColor);
            }

            // 둥근 모서리의 사각형 그리기
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);

            g2.dispose();
            super.paintComponent(g);
        }
    }

}
