package game.memory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

public class ShoppingPanel extends JPanel {
	
	private JPanel shelfPanel;
	private MemoryPanel memoryPanel;
	
	Color mainGreen = new Color(46, 117, 89);
	Color creamBg = new Color(250, 248, 242);
	Color darkBg = new Color(235, 230, 220);
	
	public ShoppingPanel(MemoryPanel memoryPanel) {
		
		this.memoryPanel = memoryPanel;                                        
		
		//진열대 생성
		shelfPanel = new JPanel();
		shelfPanel.setBackground(Color.WHITE);
		shelfPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
		
		// 진열대 위치/크기 조절용 패널
		JPanel shelfWrapper = new JPanel(new BorderLayout());
		shelfWrapper.setBackground(creamBg);
		// 위쪽에 두고, 좌우/아래 여백 확보
		shelfWrapper.setBorder(BorderFactory.createEmptyBorder(30, 40, 180, 40));
		
		//바깥배경생성
		setLayout(new BorderLayout());
		setBackground(darkBg);
		
		//내부배경생성
		JPanel innerPanel = new JPanel(new BorderLayout());
		innerPanel.setBackground(creamBg);
		
		//바깥 여백
		setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));//위, 왼쪽, 아래, 오른쪽 순서
		
		//진열대 패널을 내부 화면에 추가
		innerPanel.add(shelfWrapper, BorderLayout.CENTER);
		shelfWrapper.add(shelfPanel, BorderLayout.CENTER);
		
		//내부 화면을 ShoppingPanel에 추가
		add(innerPanel, BorderLayout.CENTER);
	}
	
	private void createShelfItems() {

	    // 1. 앞에서 외운 정답 목록 가져오기
	    ArrayList<String> shoppingList = memoryPanel.getShoppingList();

	    // 2. 진열대에 들어갈 전체 목록 생성
	    ArrayList<String> shelfItems = new ArrayList<>();

	    // 정답 물품 먼저 추가
	    shelfItems.addAll(shoppingList);

	    // 3. 정답이 아닌 물품만 따로 모으기
	    ArrayList<String> otherItems = new ArrayList<>();

	    for (String item : memoryPanel.getAllItems()) {
	        if (!shoppingList.contains(item)) {
	            otherItems.add(item);
	        }
	    }

	    // 방해 물품 순서 섞기
	    Collections.shuffle(otherItems);

	    // 4. 난이도에 따른 진열대 전체 개수
	    int shelfCount = memoryPanel.getShelfCount();

	    //한 줄로 길게 늘어지는 현상 방지
	    if (shelfCount == 7) shelfPanel.setLayout(new GridLayout(2, 4, 10, 10));
	    else if (shelfCount == 10) shelfPanel.setLayout(new GridLayout(2, 5, 10, 10));
	    else shelfPanel.setLayout(new GridLayout(2, 6, 10, 10));
	    
	    // 필요한 방해 물품 개수
	    int needCount = shelfCount - shoppingList.size();

	    // 필요한 만큼만 진열대에 추가
	    for (int i = 0; i < needCount; i++) {
	        shelfItems.add(otherItems.get(i));
	    }

	    // 5. 정답 위치가 티 나지 않도록 전체 순서 섞기
	    Collections.shuffle(shelfItems);
	    
	    //진열대 정렬 및 물품 세팅
	    shelfPanel.removeAll();

	    for (String item : shelfItems) {

	        JButton itemBtn = new JButton(item);

	        itemBtn.setFont(new Font("맑은 고딕", Font.BOLD, 18));
	        itemBtn.setBackground(Color.WHITE);
	        itemBtn.setFocusPainted(false);

	        shelfPanel.add(itemBtn);
	    }

	    shelfPanel.revalidate();
	    shelfPanel.repaint();
	}
	
	//ShoppingPanel이 처음 만들어질 때 바로 실행되는 것을 방지
	public void startShopping() {
	    createShelfItems();
	}
}
