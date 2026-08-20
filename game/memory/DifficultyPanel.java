package game.memory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DifficultyPanel extends JPanel {
	
	//배경색 지정
	Color mainGreen = new Color(46, 117, 89);
	Color creamBg = new Color(250, 248, 242);
	Color darkBg = new Color(235, 230, 220);
	
	//난이도 색 지정
	Color dfGreen = new Color(192, 227, 189);
    Color dfYellow = new Color(249, 227, 179);
    Color dfRed = new Color(234, 176, 176);
	
	private MemoryPanel memoryPanel;
	
	public DifficultyPanel(MemoryPanel memoryPanel) {
		
		this.memoryPanel = memoryPanel;
		
		//바깥배경생성
		setLayout(new BorderLayout());
		setBackground(darkBg);
		
		//내부배경생성
		JPanel innerPanel = new JPanel(new BorderLayout());
		innerPanel.setBackground(creamBg);
		
		//바깥 여백
		setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));//위, 왼쪽, 아래, 오른쪽 순서
		
		// 제목
        JLabel titleLabel = new JLabel("난이도를 선택하세요!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 36));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(40, 0, 30, 0));//위, 왼쪽, 아래, 오른쪽 순서

        // 난이도 버튼 영역
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        buttonPanel.setBackground(creamBg);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 180, 60));

        //난이도 버튼 생성
        JButton easyBtn = new JButton();
        easyBtn.setLayout(new BorderLayout());
        easyBtn.add(createDifficultyContent("쉬움", 3, 7), BorderLayout.CENTER);
        
        JButton normalBtn = new JButton();
        normalBtn.setLayout(new BorderLayout());
        normalBtn.add(createDifficultyContent("보통", 4, 10), BorderLayout.CENTER);
        
        JButton hardBtn = new JButton();
        hardBtn.setLayout(new BorderLayout());
        hardBtn.add(createDifficultyContent("어려움", 5, 12), BorderLayout.CENTER);
        
        //난이도 버튼 색깔지정
        easyBtn.setBackground(dfGreen);
        normalBtn.setBackground(dfYellow);
        hardBtn.setBackground(dfRed);

        //난이도 버튼 글자 폰트
        Font buttonFont = new Font("맑은 고딕", Font.BOLD, 28);
        easyBtn.setFont(buttonFont);
        normalBtn.setFont(buttonFont);
        hardBtn.setFont(buttonFont);

        //테두리 제거
        easyBtn.setFocusPainted(false);
        normalBtn.setFocusPainted(false);
        hardBtn.setFocusPainted(false);

        //난이도 버튼 크기 지정
        easyBtn.setPreferredSize(new Dimension(180, 130));
        normalBtn.setPreferredSize(new Dimension(180, 130));
        hardBtn.setPreferredSize(new Dimension(180, 130));

        //버튼을 누를 시 ListMemoryPanel로 넘어갈때 난이도 반영
        easyBtn.addActionListener(e -> {
        	memoryPanel.setDifficulty("EASY");//
        	memoryPanel.startListScreen();
        });
        normalBtn.addActionListener(e -> {
        	memoryPanel.setDifficulty("NORMAL");//
        	memoryPanel.startListScreen();
        });
        hardBtn.addActionListener(e -> {
        	memoryPanel.setDifficulty("HARD");//
        	memoryPanel.startListScreen();
        });
        
        buttonPanel.add(easyBtn);
        buttonPanel.add(normalBtn);
        buttonPanel.add(hardBtn);

        innerPanel.add(titleLabel, BorderLayout.NORTH);
        innerPanel.add(buttonPanel, BorderLayout.CENTER);
		
		add(innerPanel, BorderLayout.CENTER);
	}
	
	private JPanel createDifficultyContent(String difficulty, int listCount, int shelfCount) {

	    JPanel panel = new JPanel();
	    panel.setOpaque(false);
	    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

	    // 난이도 이름
	    JLabel difficultyLabel = new JLabel(difficulty);
	    difficultyLabel.setFont(new Font("맑은 고딕", Font.BOLD, 30));
	    difficultyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

	    // 목록 물품 개수
	    JLabel listLabel = new JLabel("목록 물품 : " + listCount + "개");
	    listLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
	    listLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

	    // 진열대 물품 개수
	    JLabel shelfLabel = new JLabel("진열대 물품 : " + shelfCount + "개");
	    shelfLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
	    shelfLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

	    panel.add(difficultyLabel);
	    panel.add(Box.createVerticalStrut(15));
	    panel.add(listLabel);
	    panel.add(Box.createVerticalStrut(5));
	    panel.add(shelfLabel);

	    return panel;
	}
}
