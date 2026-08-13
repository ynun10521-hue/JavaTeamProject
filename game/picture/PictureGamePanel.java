package game.picture;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PictureGamePanel extends JPanel {
    private String difficulty;

    public PictureGamePanel(String difficulty) {
        this.difficulty = difficulty;
        
        int cardWidth = 100;
        int cardHeight = 140;
        int centerRows = 3;
        int centerCols = 4;
        int leftWingCount = 0;
        int rightWingCount = 0;

        // 🌟 난이도별 중앙 격자 및 양옆 날개 카드 개수 설정
        if (difficulty.equals("EASY")) {
            centerRows = 3; centerCols = 4; // 총 12장 (날개 없이 깔끔하게)
            cardWidth = 120; cardHeight = 165;
        } else if (difficulty.equals("NORMAL")) {
            centerRows = 3; centerCols = 4; // 총 16장 (중앙 12장 + 양옆 각각 2장)
            leftWingCount = 2; 
            rightWingCount = 2;
            cardWidth = 110; cardHeight = 150;
        } else { // HARD
            centerRows = 4; centerCols = 5; // 총 20장 (중앙 12장 + 양옆 각각 4장)
           // leftWingCount = 4; 
            //rightWingCount = 4;
            cardWidth = 100; cardHeight = 135;
        }

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(250, 248, 242));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 25, 30));

        // 1. 상단 헤더 (타이틀과 난이도 표시, 타이머)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("그림 맞추기 게임 (" + difficulty + ")", SwingConstants.LEFT);
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 26));
        titleLabel.setForeground(new Color(50, 60, 55));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel timerBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        timerBox.setOpaque(false);
        JLabel clockIconLbl = new JLabel("⏳");
        clockIconLbl.setFont(new Font("맑은 고딕", Font.PLAIN, 22));
        JLabel timeLbl = new JLabel("1:47");
        timeLbl.setFont(new Font("맑은 고딕", Font.BOLD, 22));
        timeLbl.setForeground(new Color(50, 60, 55));
        timerBox.add(clockIconLbl);
        timerBox.add(timeLbl);
        topPanel.add(timerBox, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // 2. 메인 컨테이너
        JPanel mainContainer = new JPanel(new BorderLayout(20, 0));
        mainContainer.setOpaque(false);

        // [왼쪽 날개 패널] (NORMAL/HARD일 때만 생성)
        if (leftWingCount > 0) {
            JPanel leftWingPanel = new JPanel(new GridLayout(leftWingCount, 1, 0, 10));
            leftWingPanel.setOpaque(false);
            for (int i = 0; i < leftWingCount; i++) {
                leftWingPanel.add(new MemoryCard("그림 L" + (i + 1), cardWidth, cardHeight));
            }
            JPanel leftAlignPanel = new JPanel(new BorderLayout());
            leftAlignPanel.setOpaque(false);
            leftAlignPanel.add(leftWingPanel, BorderLayout.CENTER); 
            mainContainer.add(leftAlignPanel, BorderLayout.WEST);
        }

        // [중앙 패널] (항상 3행 4열 유지)
        JPanel centerBoardPanel = new JPanel(new GridLayout(centerRows, centerCols, 12, 12));
        centerBoardPanel.setOpaque(false);
        int totalCenterCards = centerRows * centerCols;
        for (int i = 0; i < totalCenterCards; i++) {
            MemoryCard card = new MemoryCard("그림 " + (i + 1), cardWidth, cardHeight);
            centerBoardPanel.add(card);
        }
        mainContainer.add(centerBoardPanel, BorderLayout.CENTER);

        // [오른쪽 날개 패널] (NORMAL/HARD일 때만 생성)
        if (rightWingCount > 0) {
            JPanel rightWingPanel = new JPanel(new GridLayout(rightWingCount, 1, 0, 10));
            rightWingPanel.setOpaque(false);
            for (int i = 0; i < rightWingCount; i++) {
                rightWingPanel.add(new MemoryCard("그림 R" + (i + 1), cardWidth, cardHeight));
            }
            JPanel rightAlignPanel = new JPanel(new BorderLayout());
            rightAlignPanel.setOpaque(false);
            rightAlignPanel.add(rightWingPanel, BorderLayout.CENTER);
            mainContainer.add(rightAlignPanel, BorderLayout.EAST);
        }

        add(mainContainer, BorderLayout.CENTER);
    }
}