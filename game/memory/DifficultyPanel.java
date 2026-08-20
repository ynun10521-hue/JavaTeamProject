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
	
	private MemoryPanel game;
	
	// 제목
    private JLabel titleLabel;

    // 난이도 버튼 영역
    private JPanel buttonPanel;

    // 난이도 버튼
    private JButton easyBtn;
    private JButton normalBtn;
    private JButton hardBtn;
	
    //난이도 이름
    private JLabel[] difficultyLabels = new JLabel[3];
    //목록 물품 개수
    private JLabel[] listLabels = new JLabel[3];
    //진열대 물품 개수
    private JLabel[] shelfLabels = new JLabel[3];

    private int labelIndex = 0;
    
	public DifficultyPanel(MemoryPanel game) {
		
		this.game = game;
		
		//바깥배경생성
		setLayout(new BorderLayout());
		setBackground(darkBg);
		
		//내부배경생성
		JPanel innerPanel = new JPanel(new BorderLayout());
		innerPanel.setBackground(creamBg);
		
		// 제목
        titleLabel = new JLabel("난이도를 선택하세요!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 36));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(40, 0, 30, 0));//위, 왼쪽, 아래, 오른쪽 순서

        // 난이도 버튼 영역
        buttonPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        buttonPanel.setBackground(creamBg);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(120, 60, 150, 60));

        //난이도 버튼 생성
        easyBtn = new JButton();
        easyBtn.setLayout(new BorderLayout());
        easyBtn.add(createDifficultyContent("쉬움", 3, 7), BorderLayout.CENTER);
        
        normalBtn = new JButton();
        normalBtn.setLayout(new BorderLayout());
        normalBtn.add(createDifficultyContent("보통", 4, 10), BorderLayout.CENTER);
        
        hardBtn = new JButton();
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
        	game.setDifficulty("EASY");//
        	game.startListScreen();
        });
        normalBtn.addActionListener(e -> {
        	game.setDifficulty("NORMAL");//
        	game.startListScreen();
        });
        hardBtn.addActionListener(e -> {
        	game.setDifficulty("HARD");//
        	game.startListScreen();
        });
        
        buttonPanel.add(easyBtn);
        buttonPanel.add(normalBtn);
        buttonPanel.add(hardBtn);

        innerPanel.add(titleLabel, BorderLayout.NORTH);
        innerPanel.add(buttonPanel, BorderLayout.CENTER);
		
		add(innerPanel, BorderLayout.CENTER);
		
		addComponentListener(new java.awt.event.ComponentAdapter() {
		    @Override
		    public void componentResized(java.awt.event.ComponentEvent e) {
		        resizeComponents();
		    }
		});
	}
	
	private void resizeComponents() {

	    double scale = game.getScale(getWidth(), getHeight());

	    // 제목 크기
	    titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, (int)(36 * scale)));

	    //난이도 버튼 내부 글자
	    for (int i = 0; i < 3; i++) {
	        difficultyLabels[i].setFont(new Font("맑은 고딕", Font.BOLD, (int)(40 * scale)));
	        listLabels[i].setFont(new Font("맑은 고딕", Font.PLAIN, (int)(24 * scale)));
	        shelfLabels[i].setFont(new Font("맑은 고딕", Font.PLAIN, (int)(24 * scale)));
	    }

	    // 버튼 영역 여백
	    buttonPanel.setBorder(BorderFactory.createEmptyBorder((int)(120 * scale), (int)(60 * scale), (int)(150 * scale), (int)(60 * scale)));

	    revalidate();
	    repaint();
	}
	
	private JPanel createDifficultyContent(String difficulty, int listCount, int shelfCount) {

	    JPanel panel = new JPanel();
	    panel.setOpaque(false);
	    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

	    // 난이도 이름
	    JLabel difficultyLabel = new JLabel(difficulty);
	    difficultyLabel.setFont(new Font("맑은 고딕", Font.BOLD, 40));
	    difficultyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

	    // 목록 물품 개수
	    JLabel listLabel = new JLabel("목록 물품 : " + listCount + "개");
	    listLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 24));
	    listLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

	    // 진열대 물품 개수
	    JLabel shelfLabel = new JLabel("진열대 물품 : " + shelfCount + "개");
	    shelfLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 24));
	    shelfLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

	    // 나중에 크기 조절할 수 있도록 저장
	    difficultyLabels[labelIndex] = difficultyLabel;
	    listLabels[labelIndex] = listLabel;
	    shelfLabels[labelIndex] = shelfLabel;

	    labelIndex++;
	    
	    panel.add(Box.createVerticalGlue());

	    panel.add(difficultyLabel);
	    panel.add(Box.createVerticalStrut(15));
	    panel.add(listLabel);
	    panel.add(Box.createVerticalStrut(5));
	    panel.add(shelfLabel);

	    panel.add(Box.createVerticalGlue());

	    return panel;
	}
}
