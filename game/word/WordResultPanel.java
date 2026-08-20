package game.word;

import javax.swing.*;
import java.awt.*;
import model.Difficulty;

public class WordResultPanel extends JPanel {

    public interface ResultListener {
        void onRetry();
        void onGoToMenu();
        void onShowRanking(); 
    }

    private ResultListener listener;

    public WordResultPanel(int currentScore, int highScore, Difficulty difficulty, ResultListener listener) {
        this.listener = listener;
        setLayout(new BorderLayout());
        
        setBackground(new Color(250, 248, 240)); 

        JPanel mainCard = new JPanel(new BorderLayout());
        mainCard.setBackground(new Color(242, 234, 211)); 
        mainCard.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60)); 
        
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(250, 248, 240));
        contentPanel.setBorder(BorderFactory.createLineBorder(new Color(80, 70, 50), 3)); 

        // --- 1. 상단: 난이도 타이틀 ---
        String diffText = "";
        Color diffColor = Color.WHITE;
        if (difficulty == Difficulty.EASY) {
            diffText = "난이도 쉬움";
            diffColor = new Color(180, 230, 180); 
        } else if (difficulty == Difficulty.NORMAL) {
            diffText = "난이도 보통";
            diffColor = new Color(255, 225, 160); 
        } else if (difficulty == Difficulty.HARD) {
            diffText = "난이도 어려움";
            diffColor = new Color(255, 180, 180); 
        }

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 50)); // 상단 여백 조금 더 확보
        topPanel.setOpaque(false);
        RoundedTitleLabel titleLabel = new RoundedTitleLabel(diffText, diffColor);
        topPanel.add(titleLabel);
        contentPanel.add(topPanel, BorderLayout.NORTH);

        // --- 2. 중앙: 반응형 점수 막대그래프 ---
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.VERTICAL;

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(20, 20, 20, 30); 
        JLabel currentLabel = new JLabel("점수");
        currentLabel.setFont(new Font("맑은 고딕", Font.BOLD, 55));
        centerPanel.add(currentLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1.0; 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(20, 0, 20, 30);
        centerPanel.add(createScoreBar(currentScore, diffColor), gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        gbc.gridheight = 2; 
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.insets = new Insets(10, 0, 10, 30);
        JPanel verticalLine = new JPanel();
        verticalLine.setBackground(Color.BLACK);
        verticalLine.setPreferredSize(new Dimension(3, 130)); 
        centerPanel.add(verticalLine, gbc);

        gbc.gridx = 3; gbc.gridy = 0;
        gbc.gridheight = 1;
        gbc.insets = new Insets(20, 0, 20, 20);
        JLabel currentScoreLabel = new JLabel(String.valueOf(currentScore));
        currentScoreLabel.setFont(new Font("맑은 고딕", Font.BOLD, 55));
        centerPanel.add(currentScoreLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(20, 20, 20, 30);
        JLabel highLabel = new JLabel("최고기록");
        highLabel.setFont(new Font("맑은 고딕", Font.BOLD, 55));
        centerPanel.add(highLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(20, 0, 20, 30);
        centerPanel.add(createScoreBar(highScore, diffColor), gbc);

        gbc.gridx = 3; gbc.gridy = 1;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(20, 0, 20, 20);
        JLabel highScoreLabel = new JLabel(String.valueOf(highScore));
        highScoreLabel.setFont(new Font("맑은 고딕", Font.BOLD, 55));
        centerPanel.add(highScoreLabel, gbc);

        contentPanel.add(centerPanel, BorderLayout.CENTER);

        // --- 3. 하단: [랭킹 보기] [다시하기] [다른 게임] 큼직하게 중앙 배치 ---
        // 🌟 FlowLayout.CENTER로 중앙 정렬하고, 버튼 간격(gap)을 40으로 넉넉하게 줌
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 40, 20));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 60, 0)); // 위아래 여백을 넉넉하게!

        ResultButton rankingBtn = new ResultButton("랭킹 보기");
        ResultButton retryBtn = new ResultButton("다시하기");
        ResultButton menuBtn = new ResultButton("다른 게임");

        rankingBtn.addActionListener(e -> listener.onShowRanking());
        retryBtn.addActionListener(e -> listener.onRetry());
        menuBtn.addActionListener(e -> listener.onGoToMenu());

        bottomPanel.add(rankingBtn);
        bottomPanel.add(retryBtn);
        bottomPanel.add(menuBtn);
        
        contentPanel.add(bottomPanel, BorderLayout.SOUTH);
        mainCard.add(contentPanel, BorderLayout.CENTER);
        
        setLayout(new BorderLayout());
        add(mainCard, BorderLayout.CENTER);
    }

    // =========================================================================
    // 🎨 UI 커스텀 컴포넌트
    // =========================================================================
    
    class RoundedTitleLabel extends JLabel {
        Color bgColor;
        public RoundedTitleLabel(String text, Color bgColor) {
            super(text, SwingConstants.CENTER);
            this.bgColor = bgColor;
            setFont(new Font("맑은 고딕", Font.BOLD, 60)); // 타이틀 폰트도 살짝 더 키움
            setPreferredSize(new Dimension(450, 100)); // 타이틀 상자 크기 증가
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

 // 🌟 가로 폭에 맞춰 꽉 차게 그려지는 '둥근 캡슐형' 반응형 막대그래프
    private JPanel createScoreBar(int score, Color fillColor) {
        JPanel barPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int arc = 35; // 🌟 모서리를 둥글게 깎는 수치 (캡슐 모양)
                
                // 1. 게이지 배경 트랙 (빈 공간을 하얀색으로 채워줍니다)
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                
                // 2. 점수만큼 색상 채우기
                int fillWidth = (int) ((score / 100.0) * getWidth());
                if (fillWidth > 0) { // 점수가 있을 때만 그리기
                    g2.setColor(fillColor);
                    g2.fillRoundRect(0, 0, fillWidth, getHeight() - 1, arc, arc);
                }
                
                // 3. 굵고 선명한 검은색 테두리 덮어씌우기
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc); 
            }
        };
        barPanel.setOpaque(false);
        barPanel.setPreferredSize(new Dimension(300, 50)); 
        return barPanel;
    }

    // 🌟 폰트와 크기를 어마어마하게 키운 슈퍼 사이즈 버튼!
    class ResultButton extends JButton {
        public ResultButton(String text) {
            super(text);
            setFont(new Font("맑은 고딕", Font.BOLD, 45)); // 28 -> 45로 확 키움!
            setForeground(Color.WHITE); 
            setFocusPainted(false);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(280, 100)); // 185x65 -> 280x100으로 거대화!
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2.setColor(new Color(60, 130, 100)); 
            if (getModel().isRollover()) g2.setColor(new Color(40, 100, 80)); 
            
            g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 25, 25); // 모서리도 더 둥글게
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(4)); // 버튼 테두리 굵기도 4로 살짝 강화
            g2.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 25, 25);
            
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("인지마루 결과 화면 - 슈퍼 사이즈 버튼 적용");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 800); // 넉넉하게 큰 창에서 테스트
        frame.setLocationRelativeTo(null);

        WordResultPanel resultPanel = new WordResultPanel(78, 90, Difficulty.EASY, new ResultListener() {
            @Override
            public void onRetry() {
                System.out.println("다시하기 클릭!");
            }
            @Override
            public void onGoToMenu() {
                System.out.println("다른 게임(메뉴) 클릭!");
            }
            @Override
            public void onShowRanking() {
                JOptionPane.showMessageDialog(null, "🏆 Word 게임 전체 랭킹 창을 띄웁니다!", "랭킹", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        frame.add(resultPanel);
        frame.setVisible(true);
    }
}