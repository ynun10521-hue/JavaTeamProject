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

public class ListMemoryPanel extends JPanel {
	
	private MemoryPanel game;
	private JPanel itemPanel;
	private JLabel timerLabel;
	private Timer timer;
	private int elapsedSeconds = 0;
	
	Color mainGreen = new Color(46, 117, 89);
	Color creamBg = new Color(250, 248, 242);
	Color darkBg = new Color(235, 230, 220);
	
	private JLabel titleLabel;
	private JButton shoppingBtn;

	private JPanel innerPanel;
	private JPanel timerPanel;
	private JPanel buttonPanel;

	private ArrayList<JLabel> itemLabels = new ArrayList<>();
	private ArrayList<Image> itemImages = new ArrayList<>();
	
	public ListMemoryPanel(MemoryPanel game) {
		
		this.game = game;
		
		//바깥배경생성
		setLayout(new BorderLayout());
		setBackground(darkBg);
		
		//내부배경생성
		innerPanel = new JPanel(new BorderLayout());
		innerPanel.setBackground(creamBg);
		
		//바깥 여백
		innerPanel.setBorder(BorderFactory.createEmptyBorder(0, 70, 0, 250));//위, 왼쪽, 아래, 오른쪽 순서
		
		//제목 생성
		titleLabel = new JLabel("물품 목록", SwingConstants.CENTER);
		titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 32));
		
		//제목 틀 생성
		JPanel titlePanel = new JPanel();
		titlePanel.setBackground(creamBg);
		titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
		
		//타이머 생성
		timerLabel = new JLabel("00 : 00", SwingConstants.CENTER);
		timerLabel.setFont(new Font("맑은 고딕", Font.BOLD, 36));
		
		//타이머 틀 생성
		timerPanel = new JPanel(new BorderLayout());
		timerPanel.setBackground(creamBg);
		timerPanel.setPreferredSize(new Dimension(160, 100));
		timerPanel.add(timerLabel, BorderLayout.NORTH);
		
		// 장보러 가기 버튼 생성
		shoppingBtn = new JButton("장보러 가기");
		shoppingBtn.setFont(new Font("맑은 고딕", Font.BOLD, 28));
		shoppingBtn.setBackground(mainGreen);
		shoppingBtn.setForeground(Color.WHITE);
		shoppingBtn.setFocusPainted(false);
		//다음 화면으로 넘어가기 전 알림창
		shoppingBtn.addActionListener(e -> {
			
			Object[] options = {"네", "아니요"};
			
			int result = JOptionPane.showOptionDialog(
			    this,
			    "목록 확인을 마치고 장보기를 시작하실건가요?",
			    "알림",
			    JOptionPane.YES_NO_OPTION,
			    JOptionPane.QUESTION_MESSAGE,
			    null,
			    options,
			    null
			);
		
			if (result == 0) {
				timer.stop();
				game.setMemoryTime(elapsedSeconds);
			    game.startShoppingScreen();
			}
		});
		
		//장보러 가기 버튼 틀 생성
		buttonPanel = new JPanel();
		buttonPanel.setBackground(creamBg);
		buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
		
		//리스트생성
		itemPanel = new JPanel();
		itemPanel.setBackground(Color.WHITE);
		//테두리 두께
		itemPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
		
		titlePanel.add(titleLabel);
		buttonPanel.add(shoppingBtn);
		
		innerPanel.add(titlePanel, BorderLayout.NORTH);
		innerPanel.add(itemPanel, BorderLayout.CENTER);
		innerPanel.add(buttonPanel, BorderLayout.SOUTH);
		
		add(timerPanel, BorderLayout.WEST);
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

	    // 전체 내용 영역 여백
	    innerPanel.setBorder(BorderFactory.createEmptyBorder(0, (int)(70 * scale), 0, (int)(250 * scale)));

	    // 제목
	    titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, (int)(32 * scale)));

	    // 타이머
	    timerLabel.setFont(new Font("맑은 고딕", Font.BOLD, (int)(36 * scale)));

	    timerPanel.setPreferredSize(new Dimension((int)(160 * scale), (int)(100 * scale)));

	    // 장보러 가기 버튼
	    shoppingBtn.setFont(new Font("맑은 고딕", Font.BOLD, (int)(28 * scale)));

	    // 물품 목록
	    for (int i = 0; i < itemLabels.size(); i++) {
	        JLabel label = itemLabels.get(i);
	        Image originalImage = itemImages.get(i);
	        label.setFont(new Font("맑은 고딕", Font.BOLD, (int)(32 * scale)));

	        int imageSize = (int)(50 * scale);

	        Image resizedImage = originalImage.getScaledInstance(
	            imageSize,
	            imageSize,
	            Image.SCALE_SMOOTH
	        );

	        label.setIcon(new ImageIcon(resizedImage));
	        label.setIconTextGap((int)(10 * scale));
	    }

	    revalidate();
	    repaint();
	}
	
	private void createRandomList() {

	    String[] allItems = game.getAllItems();
	    
	    ArrayList<String> items = new ArrayList<>();
	    
	    for (String item : allItems) {
	        items.add(item);
	    }
	    
	    Collections.shuffle(items);

	    int listCount = game.getListCount();

	    ArrayList<String> selectedItems = new ArrayList<>();

	    for (int i = 0; i < listCount; i++) {
	        selectedItems.add(items.get(i));
	    }

	    //ShoppingPanel 에서도 사용할 수 있도록 저장
	    game.setShoppingList(selectedItems);

	    // 기존에 표시된 목록 제거
	    itemPanel.removeAll();
	    
	    itemLabels.clear();
	    itemImages.clear();

	    // 난이도에 맞춰 세로로 표시
	    itemPanel.setLayout(new GridLayout(listCount, 1, 0, 10));

	    //물품 목록에서 랜덤한 물품을 나열
	    for (String item : selectedItems) {

	    	String imagePath = game.getItemImagePath(item);

	    	ImageIcon originIcon = new ImageIcon(getClass().getResource(imagePath));

	    	Image originalImage = originIcon.getImage();

	        double scale = game.getScale(getWidth(), getHeight());
	        int imageSize = (int)(40 * scale);
	    	
	    	Image resizedImage = originalImage.getScaledInstance(imageSize, imageSize, Image.SCALE_SMOOTH);

	    	ImageIcon itemIcon = new ImageIcon(resizedImage);

	    	JLabel itemLabel = new JLabel(item, itemIcon, SwingConstants.CENTER);

	    	itemLabel.setHorizontalTextPosition(SwingConstants.LEFT);
	    	itemLabel.setIconTextGap((int)(10 * scale));
	        
	        // 기존 폰트 유지
	        itemLabel.setFont(new Font("맑은 고딕", Font.BOLD, (int)(32 * scale)));
	    	
	        // 화면 크기가 바뀔 때 다시 사용할 수 있도록 저장
	        itemLabels.add(itemLabel);
	        itemImages.add(originalImage);
	        
	    	itemPanel.add(itemLabel);
	    }
	    // 화면 새로고침
	    itemPanel.revalidate();
	    itemPanel.repaint();
	}
	
	//ListMemoryPanel이 처음 만들어질 때 바로 실행되는 것을 방지
	public void startList() {
		createRandomList();
		startTimer();
	}
	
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
}
