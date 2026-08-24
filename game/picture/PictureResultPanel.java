package game.picture;

import view.MainFrame;
import view.ThemeManager;

import javax.swing.*;
import java.awt.*;

public class PictureResultPanel extends JPanel {

    private MainFrame mainFrame;

    // 🌟 그림 게임의 상세 기록(matchedPairs, timeLeft, errorCount)을 모두 받도록 세팅!
    public PictureResultPanel(MainFrame mainFrame, String difficulty, int currentScore, int highScore, int matchedPairs, int timeLeft, int errorCount) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);

        JPanel mainCard = new JPanel(new BorderLayout());
        mainCard.setOpaque(false);
        mainCard.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        ThemeManager.RoundedPanel contentPanel = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        contentPanel.setLayout(new BorderLayout());

        // --- 1. 상단: 난이도 타이틀 ---
        String diffText = "난이도 쉬움";
        Color diffColor = ThemeManager.DF_GREEN;
        if ("NORMAL".equals(difficulty)) {
            diffText = "난이도 보통";
            diffColor = ThemeManager.DF_YELLOW;
        } else if ("HARD".equals(difficulty)) {
            diffText = "난이도 어려움";
            diffColor = ThemeManager.DF_RED;
        }

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 50)); 
        topPanel.setOpaque(false);
        RoundedTitleLabel titleLabel = new RoundedTitleLabel(diffText, diffColor);
        topPanel.add(titleLabel);
        contentPanel.add(topPanel, BorderLayout.NORTH);

        // --- 2. 중앙: 반응형 점수 막대그래프 ---
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.VERTICAL;

        // 현재 점수 라벨
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(20, 20, 5, 30);
        JLabel currentLabel = new JLabel("점수");
        currentLabel.setFont(new Font("맑은 고딕", Font.BOLD, 55));
        centerPanel.add(currentLabel, gbc);

        // 현재 점수 바
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(20, 0, 5, 30);
        centerPanel.add(createScoreBar(currentScore, diffColor), gbc);

        // 중앙 구분선
        gbc.gridx = 2; gbc.gridy = 0;
        gbc.gridheight = 3;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.insets = new Insets(10, 0, 10, 30);
        JPanel verticalLine = new JPanel();
        verticalLine.setBackground(Color.BLACK);
        verticalLine.setPreferredSize(new Dimension(3, 160));
        centerPanel.add(verticalLine, gbc);

        // 현재 점수 숫자
        gbc.gridx = 3; gbc.gridy = 0;
        gbc.gridheight = 1;
        gbc.insets = new Insets(20, 0, 5, 20);
        JLabel currentScoreLabel = new JLabel(String.valueOf(currentScore));
        currentScoreLabel.setFont(new Font("맑은 고딕", Font.BOLD, 55));
        centerPanel.add(currentScoreLabel, gbc);

        // 🌟 상세 기록 (맞춘 짝, 시간, 오답) 추가!
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 5, 20, 30);
        JLabel detailLbl = new JLabel("맞춘 짝: " + matchedPairs + "쌍   |   남은 시간: " + timeLeft + "초");
        detailLbl.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        detailLbl.setForeground(new Color(100, 100, 100));
        centerPanel.add(detailLbl, gbc);

        // 최고 기록 라벨
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.insets = new Insets(10, 20, 20, 30);
        JLabel highLabel = new JLabel("최고기록");
        highLabel.setFont(new Font("맑은 고딕", Font.BOLD, 55));
        centerPanel.add(highLabel, gbc);

        // 최고 기록 바
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 20, 30);
        centerPanel.add(createScoreBar(highScore, diffColor), gbc);

        // 최고 기록 숫자
        gbc.gridx = 3; gbc.gridy = 2;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.insets = new Insets(10, 0, 20, 20);
        JLabel highScoreLabel = new JLabel(String.valueOf(highScore));
        highScoreLabel.setFont(new Font("맑은 고딕", Font.BOLD, 55));
        centerPanel.add(highScoreLabel, gbc);

        contentPanel.add(centerPanel, BorderLayout.CENTER);

        // --- 3. 하단: [랭킹 보기] [다시하기] [다른 게임] ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 40, 20));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 60, 0)); 

        ResultButton rankingBtn = new ResultButton("랭킹 보기");
        ResultButton retryBtn = new ResultButton("다시하기");
        ResultButton menuBtn = new ResultButton("다른 게임");

        rankingBtn.addActionListener(e -> {
            PictureRankingPanel rankingPanel = new PictureRankingPanel(difficulty, () -> {
                // "결과 화면으로 돌아가기" 버튼을 누르면 다시 현재 결과창으로 돌아옴
                mainFrame.showScreen("PICTURE_RESULT"); 
            });
            mainFrame.registerScreen(rankingPanel, "PICTURE_RANKING");
            mainFrame.showScreen("PICTURE_RANKING");
        });
        retryBtn.addActionListener(e -> mainFrame.showScreen("DIFFICULTY"));
        menuBtn.addActionListener(e -> mainFrame.showScreen("GAME_SELECT"));

        bottomPanel.add(rankingBtn);
        bottomPanel.add(retryBtn);
        bottomPanel.add(menuBtn);

        contentPanel.add(bottomPanel, BorderLayout.SOUTH);
        mainCard.add(contentPanel, BorderLayout.CENTER);

        add(mainCard, BorderLayout.CENTER);
    }

    // =========================================================================
    // 🎨 UI 커스텀 컴포넌트 (WordResultPanel과 100% 동일)
    // =========================================================================

    class RoundedTitleLabel extends JLabel {
        Color bgColor;
        public RoundedTitleLabel(String text, Color bgColor) {
            super(text, SwingConstants.CENTER);
            this.bgColor = bgColor;
            setFont(new Font("맑은 고딕", Font.BOLD, 60)); 
            setPreferredSize(new Dimension(450, 100)); 
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 25, 25);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 25, 25);
            super.paintComponent(g);
        }
    }

    private JPanel createScoreBar(int score, Color fillColor) {
        JPanel barPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int arc = 35; 
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);

                int fillWidth = (int) ((score / 100.0) * getWidth());
                if (fillWidth > 0) { 
                    g2.setColor(fillColor);
                    g2.fillRoundRect(0, 0, fillWidth, getHeight() - 1, arc, arc);
                }

                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);
            }
        };
        barPanel.setOpaque(false);
        barPanel.setPreferredSize(new Dimension(300, 50));
        return barPanel;
    }

    class ResultButton extends JButton {
        public ResultButton(String text) {
            super(text);
            setFont(new Font("맑은 고딕", Font.BOLD, 45)); 
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(280, 100)); 
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(ThemeManager.MAIN_GREEN);
            if (getModel().isRollover()) g2.setColor(ThemeManager.MAIN_GREEN_DARK);

            g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 25, 25); 
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(4)); 
            g2.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 25, 25);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}