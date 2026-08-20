package game.memory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class ResultPanel extends JPanel {
	
	private MemoryPanel game;
	private JPanel resultArea;
	
	Color mainGreen = new Color(46, 117, 89);
	Color creamBg = new Color(250, 248, 242);
	Color darkBg = new Color(235, 230, 220);
	
	private JLabel titleLabel;

	private JButton retryBtn;
	private JButton backBtn;

	private JPanel resultWrapper;
	private JPanel buttonPanel;

	private JLabel difficultyLabel;
	private JLabel scoreLabel;
	private JLabel wrongLabel;
	private JLabel missingLabel;
	private JLabel memoryTimeLabel;
	private JLabel shoppingTimeLabel;
	private JLabel totalTimeLabel;
	
	public ResultPanel(MemoryPanel game) {
		
		this.game = game;
		
		//바깥배경생성
		setLayout(new BorderLayout());
		setBackground(darkBg);
		
		//내부배경생성
		JPanel innerPanel = new JPanel(new BorderLayout());
		innerPanel.setBackground(creamBg);
		
		//제목 생성
        titleLabel = new JLabel("게임 결과", SwingConstants.CENTER);
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 36));
		
        //제목 틀 생성
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(creamBg);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        //결과창 생성
        resultArea = new JPanel();
        resultArea.setBackground(Color.WHITE);
        resultArea.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        
        //결과창 틀 생성
        resultWrapper = new JPanel(new BorderLayout());
        resultWrapper.setBackground(creamBg);
        resultWrapper.setBorder(BorderFactory.createEmptyBorder(10, 200, 10, 200));
        
        //다시하기, 다른게임 버튼 생성
        retryBtn = new JButton("다시 하기");
        backBtn = new JButton("다른 게임 하러 가기");
        
        //다시하기, 다른게임 텍스트
        retryBtn.setFont(new Font("맑은 고딕", Font.BOLD, 24));
        backBtn.setFont(new Font("맑은 고딕", Font.BOLD, 24));
        
        //다시하기, 다른게임 버튼 뒷배경 생성
        retryBtn.setBackground(mainGreen);
        retryBtn.setForeground(Color.WHITE);
        retryBtn.setFocusPainted(false);
        backBtn.setBackground(mainGreen);
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);

        //다시하기, 다른게임 버튼 틀 생성
        buttonPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        buttonPanel.setBackground(creamBg);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 200, 10, 200));
        
        buttonPanel.add(retryBtn);
        buttonPanel.add(backBtn);

        //다시하기 버튼 실행
        retryBtn.addActionListener(e -> {
            game.resetGame();
            game.showScreen("DIFFICULTY");
        });
        
        //다른게임 버튼 실행
        backBtn.addActionListener(e -> {
        	game.goToGameSelect();
        });
        
        //제목, 결과창, 버튼을 innerPanel 내부로 배치
        innerPanel.add(titlePanel, BorderLayout.NORTH);
        innerPanel.add(resultWrapper, BorderLayout.CENTER);
        innerPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        titlePanel.add(titleLabel);
        resultWrapper.add(resultArea, BorderLayout.CENTER);
        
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

	    // 제목
	    titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, (int)(36 * scale)));

	    // 버튼 글자
	    Font buttonFont = new Font("맑은 고딕", Font.BOLD, (int)(24 * scale));

	    retryBtn.setFont(buttonFont);
	    backBtn.setFont(buttonFont);

	    // 결과창 좌우 여백
	    resultWrapper.setBorder(BorderFactory.createEmptyBorder((int)(10 * scale), (int)(200 * scale), (int)(10 * scale), (int)(200 * scale)));

	    // 버튼 영역 여백
	    buttonPanel.setBorder(BorderFactory.createEmptyBorder((int)(10 * scale), (int)(200 * scale), (int)(10 * scale), (int)(200 * scale)));

	    // showResult()가 이미 실행된 경우 결과 글자 크기도 변경
	    Font resultFont = new Font("맑은 고딕", Font.PLAIN, (int)(22 * scale));

	    if (difficultyLabel != null) difficultyLabel.setFont(resultFont);
	    if (scoreLabel != null) scoreLabel.setFont(resultFont);
	    if (wrongLabel != null) wrongLabel.setFont(resultFont);
	    if (missingLabel != null) missingLabel.setFont(resultFont);
	    if (memoryTimeLabel != null) memoryTimeLabel.setFont(resultFont);
	    if (shoppingTimeLabel != null) shoppingTimeLabel.setFont(resultFont);
	    if (totalTimeLabel != null) totalTimeLabel.setFont(resultFont);

	    revalidate();
	    repaint();
	}
	
	//결과창에 결과물 출력
	public void showResult() {

		int memoryTime = game.getMemoryTime();
		int shoppingTime = game.getShoppingTime();
		int totalTime = memoryTime + shoppingTime;
		
	    resultArea.removeAll();
	    resultArea.setLayout(new GridLayout(7, 1, 0, 10));

	    String difficulty = game.getDifficulty();
	    String difficultyText = "";
	    if (difficulty.equals("EASY")) difficultyText = "쉬움";
	    else if (difficulty.equals("NORMAL")) difficultyText = "보통";
	    else if (difficulty.equals("HARD")) difficultyText = "어려움";

	    int score = game.getScore();

	    ArrayList<String> wrongItems = game.getWrongItems();
	    ArrayList<String> missingItems = game.getMissingItems();

	    difficultyLabel = new JLabel("난이도 : " + difficultyText, SwingConstants.CENTER);

	    scoreLabel = new JLabel("점수 : " + score + "점", SwingConstants.CENTER);

	    wrongLabel = new JLabel(
	            "잘못 고른 물품 : "
	           + (wrongItems.isEmpty()
	                ? "없음"
	                : String.join(", ", wrongItems)),
	           SwingConstants.CENTER
	        );

	    missingLabel = new JLabel(
	            "고르지 못한 물품 : "
	            + (missingItems.isEmpty()
	                ? "없음"
	                : String.join(", ", missingItems)),
	            SwingConstants.CENTER
	        );

	    memoryTimeLabel = new JLabel("물품 암기 시간 : " + formatTime(memoryTime), SwingConstants.CENTER);
    	shoppingTimeLabel = new JLabel("진열대 선택 시간 : " + formatTime(shoppingTime), SwingConstants.CENTER);
    	totalTimeLabel = new JLabel("총 소요 시간 : " + formatTime(totalTime), SwingConstants.CENTER);
	    
    	double scale = game.getScale(getWidth(), getHeight());
	    Font resultFont = new Font("맑은 고딕", Font.PLAIN, (int)(22 * scale));

	    difficultyLabel.setFont(resultFont);
	    scoreLabel.setFont(resultFont);
	    wrongLabel.setFont(resultFont);
	    missingLabel.setFont(resultFont);
	    memoryTimeLabel.setFont(resultFont);
	    shoppingTimeLabel.setFont(resultFont);
	    totalTimeLabel.setFont(resultFont);

	    resultArea.add(difficultyLabel);
	    resultArea.add(scoreLabel);
	    
	    resultArea.add(memoryTimeLabel);
	    resultArea.add(shoppingTimeLabel);
	    resultArea.add(totalTimeLabel);
	    
	    resultArea.add(wrongLabel);
	    resultArea.add(missingLabel);

	    resultArea.revalidate();
	    resultArea.repaint();
	}
	
	private String formatTime(int totalSeconds) {

	    int minute = totalSeconds / 60;
	    int second = totalSeconds % 60;

	    if (minute > 0) return minute + "분 " + second + "초";
	    else return second + "초";
	}
}
