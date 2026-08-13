package game.picture;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PictureGamePanel extends JPanel {
    
    // 🌟 1. 행과 열 개수를 변수로 빼두기 (여기 숫자만 바꾸면 끝!)
    private final int ROWS = 5;
    private final int COLS = 4;

    public PictureGamePanel() {
        setBackground(new Color(250, 248, 242));
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("그림 맞추기 게임", SwingConstants.CENTER);
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 28));
        titleLabel.setForeground(new Color(50, 60, 55));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        JPanel boardPanel = new JPanel();
        
        // 🌟 2. 위에서 선언한 변수를 레이아웃에 그대로 넣기
        boardPanel.setLayout(new GridLayout(ROWS, COLS, 10, 10)); 
        boardPanel.setOpaque(false);

        // 🌟 3. 반복 횟수도 행 x 열 값으로 자동 계산되게 설정!
        int totalCards = ROWS * COLS;
        for (int i = 0; i < totalCards; i++) {
            JButton cardBtn = new JButton("그림 " + (i + 1));
            cardBtn.setFont(new Font("맑은 고딕", Font.PLAIN, 20));
            cardBtn.setBackground(Color.WHITE);
            boardPanel.add(cardBtn);
        }
        
        add(boardPanel, BorderLayout.CENTER);
    }
}