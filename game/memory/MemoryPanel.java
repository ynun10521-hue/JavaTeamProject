package game.memory;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JPanel;

import view.MainFrame;

public class MemoryPanel extends JPanel {

    private CardLayout cardLayout;
    private JPanel container;
    private String difficulty;
    private ArrayList<String> shoppingList;
    private ListMemoryPanel listMemoryPanel;
    private ShoppingPanel shoppingPanel;
    private ResultPanel resultPanel;
    private int score;
    private int shoppingTime;
    private int memoryTime;
    private ArrayList<String> wrongItems;
    private ArrayList<String> missingItems;
    private MainFrame mainFrame;
    
    private String[] allItems = {
    	"사과", "바나나", "우유", "계란", "빵", 
    	"두부", "당근", "생수", "휴지", "비누",
    	"치약", "샴푸", "라면", "과자", "콜라",
    	"오렌지", "양파", "감자", "쌀", "세제"
    };
    
    public MemoryPanel(MainFrame mainFrame) {
    	
    	System.out.println(
    		    "MemoryPanel 생성됨 ID : " + System.identityHashCode(this)
    		);
    	
    	this.mainFrame = mainFrame;
    	
        setLayout(new BorderLayout());

        //화면 전환용 CardLayout();
        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        //각 화면 생성
        IntroPanel introPanel = new IntroPanel(this);
        DifficultyPanel difficultyPanel = new DifficultyPanel(this);
        listMemoryPanel = new ListMemoryPanel(this);
        shoppingPanel = new ShoppingPanel(this);
        resultPanel = new ResultPanel(this);

        // 화면 등록
        container.add(new IntroPanel(this), "INTRO");
        container.add(new DifficultyPanel(this), "DIFFICULTY");
        container.add(listMemoryPanel, "LIST");
        container.add(shoppingPanel, "SHOPPING");
        container.add(resultPanel, "RESULT");
        add(container, BorderLayout.CENTER);

        // 처음 들어왔을 때 인트로 화면
        showScreen("INTRO");
    }

    //화면 전환 역할
    public void showScreen(String screenName) {
        cardLayout.show(container, screenName);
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
    
    //물품 리스트에 들어갈 물품 setter
    public void setShoppingList(ArrayList<String> shoppingList) {
        this.shoppingList = shoppingList;
    }

    //물품 리스트에 들어갈 물품 getter
    public ArrayList<String> getShoppingList() {
        return shoppingList;
    }
    
    //물품 리스트 내에 들어갈 모든 물품 getter
    public String[] getAllItems() {
    	return allItems;
    }
    
    //점수 계산 setter
    public void setScore(int score) {
        this.score = score;
    }

    //점수 계산 getter
    public int getScore() {
        return score;
    }

    //잘못 골라온 물품 목록 setter
    public void setWrongItems(ArrayList<String> wrongItems) {
        this.wrongItems = wrongItems;
    }

    //잘못 골라온 물품 목록 getter
    public ArrayList<String> getWrongItems() {
        return wrongItems;
    }

    //놓친 물품 목록 setter
    public void setMissingItems(ArrayList<String> missingItems) {
        this.missingItems = missingItems;
    }

    //놓친 물품 목록 getter
    public ArrayList<String> getMissingItems() {
        return missingItems;
    }
    
    //쇼핑 시간 setter
    public void setShoppingTime(int shoppingTime) {
    	this.shoppingTime = shoppingTime;
    }
    
    //쇼핑 시간 getter
    public int getShoppingTime() {
    	return shoppingTime;
    }
    
    //목록 암기 시간 setter
    public void setMemoryTime(int memoryTime) {
    	this.memoryTime = memoryTime;
    }
    
    //목록 암기 시간 getter
    public int getMemoryTime() {
    	return memoryTime;
    }
    
    //난이도에 따른 목록 암기 물품 개수
    public int getListCount() {
    	if("EASY".equals(difficulty)) return 3;
    	else if("NORMAL".equals(difficulty)) return 4;
    	else return 5;
    }
    
    //난이도에 따른 진열대 물품 개수
    public int getShelfCount() {
    	if(difficulty.equals("EASY")) return 7;
    	else if(difficulty.equals("NORMAL")) return 10;
    	else return 12;
    }
    
    //랜덤 목록 생성 + 목록 화면 전환
    public void startListScreen() {
        listMemoryPanel.startList();
        showScreen("LIST");
    }
    
    //랜덤 진열대 생성 + 진열대 화면 전환
    public void startShoppingScreen() {
        shoppingPanel.startShopping();
        showScreen("SHOPPING");
    }
    
    //결과 화면 전환
    public void showResultScreen() {
        resultPanel.showResult();
        showScreen("RESULT");
    }
    
    //다시하기를 누를 시 이전 게임 기록 초기화
    public void resetGame() {
    	difficulty = null;
    	shoppingList = null;
    	score = 0;
    	wrongItems = null;
    	missingItems = null;
    	shoppingPanel.resetShopping();
    }
    
    //이미지 소스 저장
    public String getItemImagePath(String item) {

        switch (item) {

        case "사과":
            return "/images/images.memorygame/apple.png";

        case "바나나":
            return "/images/images.memorygame/banana.png";

        case "우유":
            return "/images/images.memorygame/milk.png";

        case "계란":
            return "/images/images.memorygame/egg.png";

        case "빵":
            return "/images/images.memorygame/bread.png";

        case "두부":
            return "/images/images.memorygame/tofu.png";

        case "당근":
            return "/images/images.memorygame/carrot.png";

        case "생수":
            return "/images/images.memorygame/water.png";

        case "휴지":
            return "/images/images.memorygame/tissue.png";

        case "비누":
            return "/images/images.memorygame/soap.png";

        case "치약":
            return "/images/images.memorygame/toothpaste.png";

        case "샴푸":
            return "/images/images.memorygame/shampoo.png";

        case "라면":
            return "/images/images.memorygame/ramen.png";

        case "과자":
            return "/images/images.memorygame/cracker.png";

        case "콜라":
            return "/images/images.memorygame/cola.png";

        case "오렌지":
            return "/images/images.memorygame/orange.png";

        case "양파":
            return "/images/images.memorygame/onion.png";

        case "감자":
            return "/images/images.memorygame/potato.png";

        case "쌀":
            return "/images/images.memorygame/rice.png";

        case "세제":
            return "/images/images.memorygame/detergent.png";

        default:
            return null;
        }
    }
    
    public void goToGameSelect() {
    	resetGame();
    	mainFrame.showScreen("GAME_SELECT");
    }
    
    public void returnToDifficulty() {
    	
    	System.out.println(
    		    "난이도 복귀 MemoryPanel ID : " + System.identityHashCode(this)
    		);
    	
	    if (listMemoryPanel != null) {
	        listMemoryPanel.stopTimer();
	    }
	
	    if (shoppingPanel != null) {
        	shoppingPanel.stopTimer();
    	}
    	   
    	resetGame();
        cardLayout.show(container, "DIFFICULTY");
    }
}