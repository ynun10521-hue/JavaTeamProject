package game.change;

import java.awt.BorderLayout;
import java.awt.CardLayout;

import javax.swing.JPanel;

import view.MainFrame;

public class ChangeGamePanel extends JPanel {
	
	private CardLayout cardLayout;
	private JPanel container;
	private String difficulty;
	private ChangeCashPanel cashPanel;
	private ChangeResultPanel resultPanel;
	private MainFrame mainFrame;
	
	public ChangeGamePanel(MainFrame mainFrame) {
		
		this.mainFrame = mainFrame;

		setLayout(new BorderLayout());
		
		//화면 전환용 CardLayout();
		cardLayout = new CardLayout();
		container = new JPanel(cardLayout);
		
		//각 화면 생성
        ChangeStartPanel startPanel = new ChangeStartPanel(this);
        ChangeDifficultyPanel difficultyPanel = new ChangeDifficultyPanel(this);
        cashPanel = new ChangeCashPanel(this);
        resultPanel = new ChangeResultPanel(this);

        // 화면 등록
        container.add(startPanel, "START");
        container.add(difficultyPanel, "DIFFICULTY");
        container.add(cashPanel, "CASH");
        container.add(resultPanel, "RESULT");
        add(container, BorderLayout.CENTER);
        
        // 처음 들어왔을 때 인트로 화면
        showScreen("START");
	}
	
	  //화면 전환 역할
    public void showScreen(String screenName) {
        cardLayout.show(container, screenName);
    }
	
    public void startCashScreen() {
        cashPanel.startGame();
        showScreen("CASH");
    }
    
    public void showResultScreen() {
        resultPanel.showResult();
        showScreen("RESULT");
    }
    
    //초기화면값을 기준으로 크기에 따라 같이 조정
    public double getScale(int width, int height) {
    	double scaleX = width / 900.0;
    	double scaleY = height / 600.0;
    	
    	return Math.min(scaleX, scaleY);
    }
    
    //난이도 setter
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
    
    //난이도 getter
    public String getDifficulty() {
        return difficulty;
    }
    
    public int getScore() {
        return cashPanel.getScore();
    }

    public int getCorrectCount() {
        return cashPanel.getCorrectCount();
    }

    public int getTotalPlayTimeSec() {
        return cashPanel.getTotalPlayTimeSec();
    }
    //난이도 선택 화면으로 이동
    public void retryGame() {
    	showScreen("DIFFICULTY");
    }
    //게임 선택 화면으로 이동
    public void goToGameSelect() {
    	mainFrame.showScreen("GAME_SELECT");
    }
    //게임 중도 이탈 시 cashPanel에 abortGame 메소드 실행
    public void abortGame() {
        cashPanel.abortGame();
    }
}
