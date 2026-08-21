package game.change;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

import view.ThemeManager;

public class ChangeCashPanel extends JPanel {

	private ThemeManager.RoundedPanel innerPanel;
	
	private ChangeGamePanel game;

	// 화폐 버튼
	private JButton[] billBtns = new JButton[4];
	private JButton[] coinBtns = new JButton[4];

	private String[] billImages = {
		    "/images/images.changegame/50000.png",
		    "/images/images.changegame/10000.png",
		    "/images/images.changegame/5000.png",
		    "/images/images.changegame/1000.png"
		};

		private String[] coinImages = {
		    "/images/images.changegame/500.png",
		    "/images/images.changegame/100.png",
		    "/images/images.changegame/50.png",
		    "/images/images.changegame/10.png"
		};
	
	// 조작 버튼
	private JButton resetBtn;
	private JButton submitBtn;
	
	//난이도별로 코인 지폐 제외를 위한 선언
	private JPanel billPanel;
	private JPanel coinPanel;
	
	public ChangeCashPanel(ChangeGamePanel game) {
		
		this.game = game;
		
		// 바깥 배경
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // 내부 패널
        innerPanel = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG,
                ThemeManager.DARK_BG,
                3,
                ThemeManager.ARC_LARGE
        );

        // 하단 전체
        JPanel bottomPanel = new JPanel(new BorderLayout(20, 0));
        bottomPanel.setOpaque(false);

        // 왼쪽 : 지폐 + 동전
        JPanel moneyArea = new JPanel(new GridLayout(2, 1, 0, 15));
        moneyArea.setOpaque(false);

        // 지폐 한 줄
        billPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        billPanel.setOpaque(false);

        // 동전 한 줄
        coinPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        coinPanel.setOpaque(false);

        // 오른쪽 : 초기화 + 제출
        JPanel controlPanel = new JPanel(new GridLayout(2, 1, 0, 15));
        controlPanel.setOpaque(false);
        
        //지폐 버튼
        for (int i = 0; i < billBtns.length; i++) {
            ImageIcon originIcon = new ImageIcon(getClass().getResource(billImages[i]));
            Image resizedImage = originIcon.getImage().getScaledInstance(140, 70, Image.SCALE_SMOOTH);
            billBtns[i] = new JButton(new ImageIcon(resizedImage));
            billBtns[i].setFocusPainted(false);
            billBtns[i].setContentAreaFilled(false);
            billBtns[i].setBorderPainted(false);
        }
        
        //동전 버튼
        for (int i = 0; i < coinBtns.length; i++) {
            ImageIcon originIcon = new ImageIcon(getClass().getResource(coinImages[i]));
            Image resizedImage = originIcon.getImage().getScaledInstance(75, 75, Image.SCALE_SMOOTH);
            coinBtns[i] = new JButton(new ImageIcon(resizedImage));
            coinBtns[i].setFocusPainted(false);
            coinBtns[i].setContentAreaFilled(false);
            coinBtns[i].setBorderPainted(false);
        }

        // 초기화 / 제출
        resetBtn = new JButton("초기화");
        submitBtn = new JButton("제출");
        
        controlPanel.add(resetBtn);
        controlPanel.add(submitBtn);
        
        // 모든 버튼 배치
        moneyArea.add(billPanel);
        moneyArea.add(coinPanel);

        bottomPanel.add(moneyArea, BorderLayout.CENTER);
        bottomPanel.add(controlPanel, BorderLayout.EAST);
        
        innerPanel.setLayout(new BorderLayout(0, 40));
        innerPanel.setBorder(BorderFactory.createEmptyBorder(50, 60, 60, 60));
        innerPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(innerPanel, BorderLayout.CENTER);
	}
	
	private void updateMoneyButtons() {

	    billPanel.removeAll();
	    coinPanel.removeAll();

	    String difficulty = game.getDifficulty();

	    if ("EASY".equals(difficulty)) {

	        billPanel.setLayout(new GridLayout(1, 2, 15, 0));
	        coinPanel.setLayout(new GridLayout(1, 2, 15, 0));

	        billPanel.add(billBtns[2]); // 5000
	        billPanel.add(billBtns[3]); // 1000

	        coinPanel.add(coinBtns[0]); // 500
	        coinPanel.add(coinBtns[1]); // 100
	    }

	    else if ("NORMAL".equals(difficulty)) {

	        billPanel.setLayout(new GridLayout(1, 3, 15, 0));
	        coinPanel.setLayout(new GridLayout(1, 3, 15, 0));

	        billPanel.add(billBtns[1]); // 10000
	        billPanel.add(billBtns[2]); // 5000
	        billPanel.add(billBtns[3]); // 1000

	        coinPanel.add(coinBtns[0]); // 500
	        coinPanel.add(coinBtns[1]); // 100
	        coinPanel.add(coinBtns[2]); // 50
	    }

	    else if ("HARD".equals(difficulty)) {

	        billPanel.setLayout(new GridLayout(1, 4, 15, 0));
	        coinPanel.setLayout(new GridLayout(1, 4, 15, 0));

	        for (JButton btn : billBtns) {
	            billPanel.add(btn);
	        }

	        for (JButton btn : coinBtns) {
	            coinPanel.add(btn);
	        }
	    }

	    billPanel.revalidate();
	    billPanel.repaint();

	    coinPanel.revalidate();
	    coinPanel.repaint();
	}
	
	public void startGame() {
		updateMoneyButtons();
	}
}
