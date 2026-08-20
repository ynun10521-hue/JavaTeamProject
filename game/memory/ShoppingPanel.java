package game.memory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.ArrayList;
import java.util.Collections;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class ShoppingPanel extends JPanel {

	private Timer timer;
	private int elapsedSeconds = 0;
	private MemoryPanel game;
	private ArrayList<String> shelfItems = new ArrayList<>();
	private ArrayList<String> cartItems = new ArrayList<>();

	Color mainGreen = new Color(46, 117, 89);
	Color creamBg = new Color(250, 248, 242);
	Color darkBg = new Color(235, 230, 220);

	private JPanel shelfWrapper;
	private JPanel basketWrapper;
	private JPanel resultButtonPanel;

	private JButton resultBtn;
	
	private JPanel shelfPanel;
	private JPanel basketPanel;
	private JLabel timerLabel;
	
	public ShoppingPanel(MemoryPanel game) {

		this.game = game;

		// 진열대 생성
		shelfPanel = new JPanel();
		shelfPanel.setBackground(Color.WHITE);
		shelfPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
		// 진열대 위치/크기 조절용 패널
		shelfWrapper = new JPanel(new BorderLayout());
		shelfWrapper.setBackground(creamBg);
		// 위쪽에 두고, 좌우/아래 여백 확보
		shelfWrapper.setBorder(BorderFactory.createEmptyBorder(0, 40, 40, 40));

		//장보기 완료 버튼 생성
		resultBtn = new JButton("장보기 완료");
		resultBtn.setFont(new Font("맑은 고딕", Font.BOLD, 28));
		resultBtn.setBackground(mainGreen);
		resultBtn.setForeground(Color.WHITE);
		resultBtn.setFocusPainted(false);
		//다음 화면으로 넘어가기 전 알림창
		resultBtn.addActionListener(e -> {
			
			Object[] options = {"네", "아니요"};
			int result = JOptionPane.showOptionDialog(
			    this,
			    "선택을 완료하고 결과를 확인하실건가요?",
			    "알림",
			    JOptionPane.YES_NO_OPTION,
			    JOptionPane.QUESTION_MESSAGE,
			    null,
			    options,
			    null
			);
			if (result == 0) {
				timer.stop();
				game.setShoppingTime(elapsedSeconds);
				calculateResult();
			    game.showResultScreen();
			}
		});
		//장보기 버튼용 패널
		resultButtonPanel = new JPanel(new GridLayout(2, 1, 0, 10));
		resultButtonPanel.setBackground(creamBg);
		resultButtonPanel.setBorder(
		    BorderFactory.createEmptyBorder(0, 20, 0, 20)
		);
		
		//타이머 생성
		timerLabel = new JLabel("00 : 00", SwingConstants.CENTER);
		timerLabel.setFont(new Font("맑은 고딕", Font.BOLD, 36));
		
		// 바구니 생성
		basketPanel = new JPanel();
		basketPanel.setBackground(Color.WHITE);
		basketPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
		// 바구니 위치/크기 조절용 패널
		basketWrapper = new JPanel(new BorderLayout());
		basketWrapper.setBackground(creamBg);
		// 아래쪽에 두고, 좌우/위 여백 확보
		basketWrapper.setBorder(BorderFactory.createEmptyBorder(10, 0, 30, 40));
		// 바구니 크기 지정
		basketWrapper.setPreferredSize(new Dimension(600, 140));

		// 바깥배경생성
		setLayout(new BorderLayout());
		setBackground(darkBg);

		// 내부배경생성
		JPanel innerPanel = new JPanel(new BorderLayout());
		innerPanel.setBackground(creamBg);

		// 진열대, 바구니 통합 패널
		JPanel gameAreaPanel = new JPanel(new BorderLayout());
		gameAreaPanel.setBackground(creamBg);
		// 진열대 패널을 wrapper 에 추가
		shelfWrapper.add(shelfPanel, BorderLayout.CENTER);
		// 바구니 패널을 wrapper 에 추가
		basketWrapper.add(basketPanel, BorderLayout.CENTER);
		//장보기 완료 버튼 패널을 wrapper 에 추가
		basketWrapper.add(resultButtonPanel, BorderLayout.WEST);
		
		// wrapper 들을 통합 패널에 배치
		gameAreaPanel.add(shelfWrapper, BorderLayout.CENTER);
		gameAreaPanel.add(basketWrapper, BorderLayout.SOUTH);

		// 통합 패널을 내부 화면에 배치
		innerPanel.add(gameAreaPanel, BorderLayout.CENTER);

		// 장보기 완료 버튼을 패널 안에 배치
		resultButtonPanel.add(timerLabel);
		resultButtonPanel.add(resultBtn);
		
		// 내부 화면을 ShoppingPanel에 추가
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

	    // 완료 버튼
	    resultBtn.setFont(new Font("맑은 고딕", Font.BOLD, (int)(28 * scale)));

	    // 타이머
	    timerLabel.setFont(new Font("맑은 고딕", Font.BOLD, (int)(36 * scale)));

	    // 진열대 바깥 여백
	    shelfWrapper.setBorder(BorderFactory.createEmptyBorder(0, (int)(40 * scale), (int)(40 * scale), (int)(40 * scale)));

	    // 바구니 바깥 여백
	    basketWrapper.setBorder(BorderFactory.createEmptyBorder((int)(10 * scale), 0, (int)(30 * scale), (int)(40 * scale)));

	    // 바구니 영역 크기
	    basketWrapper.setPreferredSize(new Dimension((int)(600 * scale), (int)(140 * scale)));

	    // 완료 버튼 영역 좌우 여백
	    resultButtonPanel.setBorder(BorderFactory.createEmptyBorder(0, (int)(20 * scale), 0, (int)(20 * scale)));

	    // 현재 생성되어 있는 물품 버튼들도 새 크기로 다시 생성
	    if (!shelfItems.isEmpty()) updateShelf();

	    if (!cartItems.isEmpty()) updateBasket();
	    
	    revalidate();
	    repaint();
	}
	
	private void createShelfItems() {

		shelfItems.clear();
		
		// 1. 앞에서 외운 정답 목록 가져오기
		ArrayList<String> shoppingList = game.getShoppingList();

		// 정답 물품 먼저 추가
		shelfItems.addAll(shoppingList);

		// 3. 정답이 아닌 물품만 따로 모으기
		ArrayList<String> otherItems = new ArrayList<>();

		for (String item : game.getAllItems()) {
			if (!shoppingList.contains(item)) {
				otherItems.add(item);
			}
		}

		// 방해 물품 순서 섞기
		Collections.shuffle(otherItems);

		// 4. 난이도에 따른 진열대 전체 개수
		int shelfCount = game.getShelfCount();

		// 한 줄로 길게 늘어지는 현상 방지
		if (shelfCount == 7)
			shelfPanel.setLayout(new GridLayout(2, 4, 10, 10));
		else if (shelfCount == 10)
			shelfPanel.setLayout(new GridLayout(2, 5, 10, 10));
		else
			shelfPanel.setLayout(new GridLayout(2, 6, 10, 10));

		// 필요한 방해 물품 개수
		int needCount = shelfCount - shoppingList.size();

		// 필요한 만큼만 진열대에 추가
		for (int i = 0; i < needCount; i++) {
			shelfItems.add(otherItems.get(i));
		}

		// 5. 정답 위치가 티 나지 않도록 전체 순서 섞기
		Collections.shuffle(shelfItems);

		updateShelf();
	}

	private void updateShelf() {

	    shelfPanel.removeAll();

	    for (String item : shelfItems) {
	        shelfPanel.add(createShelfButton(item));
	    }

	    shelfPanel.revalidate();
	    shelfPanel.repaint();
	}
	
	private void updateBasket() {

		double scale = game.getScale(getWidth(), getHeight());

		int imageSize = (int)(60 * scale);
		
		basketPanel.removeAll();

		int maxCount = game.getListCount();

		// 현재 담긴 물품 버튼 생성
		for (String item : cartItems) {

		    String imagePath = game.getItemImagePath(item);

		    ImageIcon originIcon = new ImageIcon(getClass().getResource(imagePath));
		    Image resizedImage = originIcon.getImage().getScaledInstance(imageSize, imageSize, Image.SCALE_SMOOTH);

		    ImageIcon itemIcon = new ImageIcon(resizedImage);
		    JButton cartBtn = new JButton(item, itemIcon);
		    cartBtn.setFont(new Font("맑은 고딕", Font.BOLD, (int)(18 * scale)));

		    // 이미지 위 / 글자 아래
		    cartBtn.setHorizontalTextPosition(SwingConstants.CENTER);
		    cartBtn.setVerticalTextPosition(SwingConstants.BOTTOM);
		    cartBtn.setIconTextGap((int)(3 * scale));

		    // 진열대와 동일하게 버튼 배경 제거
		    cartBtn.setContentAreaFilled(false);
		    cartBtn.setFocusPainted(false);
		    cartBtn.setOpaque(false);

			cartBtn.addActionListener(e -> {
				// 바구니에서 제거
				cartItems.remove(item);

				//진열대에 다시 추가
				shelfItems.add(item);

				//진열대와 바구니 화면 갱신
				updateShelf();
				updateBasket();
			});

			basketPanel.add(cartBtn);
		}

		// 남은 빈칸 생성
		for (int i = cartItems.size(); i < maxCount; i++) {

			JPanel emptySlot = new JPanel();
			emptySlot.setBackground(Color.WHITE);
			emptySlot.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));

			basketPanel.add(emptySlot);
		}

		basketPanel.revalidate();
		basketPanel.repaint();
	}

	private void createBasket() {

		basketPanel.removeAll();

		// 난이도에 따라 바구니의 칸 수 증가
		int basketCount = game.getListCount();
		basketPanel.setLayout(new GridLayout(1, basketCount, 0, 0));

		// 테스트용 빈 Label
		for (int i = 0; i < basketCount; i++) {
			JPanel slot = new JPanel();
			slot.setBackground(Color.WHITE);
			slot.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
			basketPanel.add(slot);
		}

		basketPanel.revalidate();
		basketPanel.repaint();
	}

	private JButton createShelfButton(String item) {

		double scale = game.getScale(getWidth(), getHeight());
		
		int imageSize = (int)(90 * scale);
		
	    // MemoryPanel에서 이미지 경로 가져오기
	    String imagePath = game.getItemImagePath(item);
	    ImageIcon originIcon = new ImageIcon(getClass().getResource(imagePath));

	    // 진열대에서는 크게 표시
	    Image resizedImage = originIcon.getImage().getScaledInstance(imageSize, imageSize, Image.SCALE_SMOOTH);
	    ImageIcon itemIcon = new ImageIcon(resizedImage);

	    // 텍스트 + 이미지 버튼
	    JButton itemBtn = new JButton(item, itemIcon);
	    itemBtn.setFont(new Font("맑은 고딕", Font.BOLD, (int)(18 * scale)));

	    // 이미지 위 / 글자 아래
	    itemBtn.setHorizontalTextPosition(SwingConstants.CENTER);
	    itemBtn.setVerticalTextPosition(SwingConstants.BOTTOM);
	    itemBtn.setIconTextGap((int)(5 * scale));
	    
	    // 포커스 테두리 제거
	    itemBtn.setFocusPainted(false);
	    // 버튼 배경 제거
	    itemBtn.setContentAreaFilled(false);
	    // 버튼 테두리 제거
	    itemBtn.setBorderPainted(false);
	    // 버튼 자체를 투명하게
	    itemBtn.setOpaque(false);
	    
	    itemBtn.addActionListener(e -> {
	       //바구니 최대 개수 확인
	    	if (cartItems.size() >= game.getListCount()) {
	           return;
	        } 
	    	
	    	//진열대 목록에서 제거
	    	shelfItems.remove(item);
	    	
	    	//바구니 목록에 추가
	    	cartItems.add(item);
	    	
	        updateShelf();
	        updateBasket();
	    });
	    return itemBtn;
	}
	
	private void calculateResult() {

	    ArrayList<String> answerList = game.getShoppingList();

	    int correctCount = 0;

	    ArrayList<String> wrongItems = new ArrayList<>();
	    ArrayList<String> missingItems = new ArrayList<>();

	    // 사용자가 고른 물품 검사
	    for (String item : cartItems) {

	        if (answerList.contains(item)) {
	            correctCount++;
	        } else {
	            wrongItems.add(item);
	        }
	    }

	    // 정답인데 사용자가 고르지 않은 물품 검사
	    for (String item : answerList) {

	        if (!cartItems.contains(item)) {
	            missingItems.add(item);
	        }
	    }

	    // 100점 기준 점수 계산
	    int score = (int) Math.round(
	        (double) correctCount / answerList.size() * 100
	    );

	    // MemoryPanel에 결과 저장
	    game.setScore(score);
	    game.setWrongItems(wrongItems);
	    game.setMissingItems(missingItems);
	}
	
	// ShoppingPanel이 처음 만들어질 때 바로 실행되는 것을 방지
	public void startShopping() {
		createShelfItems();
		createBasket();
		startTimer();
	}
	
	//타이머 시간 기능
	private void startTimer() {
	    elapsedSeconds = 0;
	    timerLabel.setText("00 : 00");
	    timer = new Timer(1000, e -> {

	        elapsedSeconds++;

	        int minute = elapsedSeconds / 60;
	        int second = elapsedSeconds % 60;

	        timerLabel.setText(String.format("%02d : %02d", minute, second));
	    });
	    timer.start();
	}
	
	//진열대, 바구니 목록 초기화
	public void resetShopping() {
	    cartItems.clear();
	    shelfPanel.removeAll();
	    basketPanel.removeAll();
	    shelfPanel.revalidate();
	    shelfPanel.repaint();
	    basketPanel.revalidate();
	    basketPanel.repaint();
	}
}
