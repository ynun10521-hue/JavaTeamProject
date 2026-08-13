package game.memory;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class MemoryPanel extends JPanel {

    private CardLayout cardLayout;
    private JPanel container;
    private String difficulty;
    private ArrayList<String> shoppingList;
    private ListMemoryPanel listMemoryPanel;
    private ShoppingPanel shoppingPanel;
    
    private String[] allItems = {
    	"사과", "바나나", "우유", "계란", "빵", 
    	"두부", "당근", "생수", "휴지", "비누",
    	"치약", "샴푸", "라면", "과자", "콜라",
    	"오렌지", "양파", "감자", "쌀", "세제"
    };
    
    public MemoryPanel() {
    	
        setLayout(new BorderLayout());

        //화면 전환용 CardLayout();
        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        //각 화면 생성
        IntroPanel introPanel = new IntroPanel(this);
        DifficultyPanel difficultyPanel = new DifficultyPanel(this);
        listMemoryPanel = new ListMemoryPanel(this);
        shoppingPanel = new ShoppingPanel(this);

        // 화면 등록
        container.add(new IntroPanel(this), "INTRO");
        container.add(new DifficultyPanel(this), "DIFFICULTY");
        container.add(listMemoryPanel, "LIST");
        container.add(shoppingPanel, "SHOPPING");
        add(container, BorderLayout.CENTER);

        // 처음 들어왔을 때 인트로 화면
        showScreen("INTRO");
    }

    //화면 전환 역할
    public void showScreen(String screenName) {
        cardLayout.show(container, screenName);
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
    
    //난이도에 따른 목록 암기 물품 개수
    public int getListCount() {
    	if(difficulty.equals("EASY")) return 3;
    	else if(difficulty.equals("NORMAL")) return 4;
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
    
    public static void main(String[] args) {
    	//임시 실행용 코드(MainFrame 완성되면 없어도 됨)
        JFrame frame = new JFrame("인지마루 v1.0");

        frame.setSize(850, 550);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.add(new MemoryPanel());

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}