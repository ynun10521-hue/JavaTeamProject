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
	
	private MemoryPanel memoryPanel;
	private JPanel resultArea;
	
	Color mainGreen = new Color(46, 117, 89);
	Color creamBg = new Color(250, 248, 242);
	Color darkBg = new Color(235, 230, 220);
	
	public ResultPanel(MemoryPanel memoryPanel) {
		
		this.memoryPanel = memoryPanel;
		
		//바깥배경생성
		setLayout(new BorderLayout());
		setBackground(darkBg);
		
		//바깥 여백
		setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));//위, 왼쪽, 아래, 오른쪽 순서
		
		//내부배경생성
		JPanel innerPanel = new JPanel(new BorderLayout());
		innerPanel.setBackground(creamBg);
		
		//제목 생성
        JLabel titleLabel = new JLabel("게임 결과", SwingConstants.CENTER);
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
        JPanel resultWrapper = new JPanel(new BorderLayout());
        resultWrapper.setBackground(creamBg);
        resultWrapper.setBorder(BorderFactory.createEmptyBorder(10, 100, 10, 100));
        
        //다시하기, 다른게임 버튼 생성
        JButton retryBtn = new JButton("다시 하기");
        JButton backBtn = new JButton("다른 게임 하러 가기");
        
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
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        buttonPanel.setBackground(creamBg);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 120, 10, 120));
        
        buttonPanel.add(retryBtn);
        buttonPanel.add(backBtn);

        //다시하기 버튼 실행
        retryBtn.addActionListener(e -> {
            memoryPanel.resetGame();
            memoryPanel.showScreen("DIFFICULTY");
        });
        
        //다른게임 버튼 실행
        backBtn.addActionListener(e -> {
        	memoryPanel.goToGameSelect();
        });
        
        //제목, 결과창, 버튼을 innerPanel 내부로 배치
        innerPanel.add(titlePanel, BorderLayout.NORTH);
        innerPanel.add(resultWrapper, BorderLayout.CENTER);
        innerPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        titlePanel.add(titleLabel);
        resultWrapper.add(resultArea, BorderLayout.CENTER);
        
		add(innerPanel, BorderLayout.CENTER);
	}
	
	//결과창에 결과물 출력
	public void showResult() {

		int memoryTime = memoryPanel.getMemoryTime();
		int shoppingTime = memoryPanel.getShoppingTime();
		int totalTime = memoryTime + shoppingTime;
		
	    resultArea.removeAll();
	    resultArea.setLayout(new GridLayout(7, 1, 0, 10));

	    String difficulty = memoryPanel.getDifficulty();
	    String difficultyText = "";
	    if (difficulty.equals("EASY")) difficultyText = "쉬움";
	    else if (difficulty.equals("NORMAL")) difficultyText = "보통";
	    else if (difficulty.equals("HARD")) difficultyText = "어려움";

	    int score = memoryPanel.getScore();

	    ArrayList<String> wrongItems = memoryPanel.getWrongItems();
	    ArrayList<String> missingItems = memoryPanel.getMissingItems();

	    JLabel difficultyLabel = new JLabel("난이도 : " + difficultyText);

	    JLabel scoreLabel = new JLabel("점수 : " + score + "점");

	    JLabel wrongLabel = new JLabel(
	            "잘못 고른 물품 : "
	           + (wrongItems.isEmpty()
	                ? "없음"
	                : String.join(", ", wrongItems))
	        );

	    JLabel missingLabel = new JLabel(
	            "고르지 못한 물품 : "
	            + (missingItems.isEmpty()
	                ? "없음"
	                : String.join(", ", missingItems))
	        );

	    JLabel memoryTimeLabel = new JLabel("물품 암기 시간 : " + formatTime(memoryTime));
    	JLabel shoppingTimeLabel = new JLabel("진열대 선택 시간 : " + formatTime(shoppingTime));
    	JLabel totalTimeLabel = new JLabel("총 소요 시간 : " + formatTime(totalTime));
	    
	    Font resultFont = new Font("맑은 고딕", Font.PLAIN, 22);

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
