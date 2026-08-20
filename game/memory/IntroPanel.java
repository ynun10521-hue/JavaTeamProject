package game.memory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class IntroPanel extends JPanel {

	Color mainGreen = new Color(46, 117, 89);
	Color creamBg = new Color(250, 248, 242);
	Color darkBg = new Color(235, 230, 220);
	
	private MemoryPanel game;
	
	private JLabel title;
	private JLabel description;
	private JButton startBtn;
	
	private Image cartImage;
	
	//MartShoppingGame
	public IntroPanel(MemoryPanel game) {
		
		this.game = game;
		double scale = game.getScale(getWidth(), getHeight());
		
		//제목 옆에 추가할 미니카드 이미지
		ImageIcon originIcon = new ImageIcon(getClass().getResource("/images/images.memorygame/mini-cart.png"));
		cartImage = originIcon.getImage();
		Image resizedImage = cartImage.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
		ImageIcon cartIcon = new ImageIcon(resizedImage);
		
		//바깥배경생성
		setLayout(new BorderLayout());
		setBackground(darkBg);
		
		//내부배경생성
		JPanel innerPanel = new JPanel(new BorderLayout());
		innerPanel.setBackground(creamBg);
		
		//제목글자
		title = new JLabel("기억력 | 마트에서 장보기", cartIcon, SwingConstants.CENTER);
		title.setFont(new Font("맑은 고딕", Font.BOLD, 48));
		title.setHorizontalTextPosition(SwingConstants.LEFT);
		title.setIconTextGap(10);
		
		//설명글자
		description = new JLabel(
				"<html><center>"
				+ "장보기 "
				+ "<b>목록 </b>"
				+ "을 "
				+ "<b>기억</b>"
				+ "한 후<br>"
				+ "진열장에서 물품을 선택하는 게임!"
				+ "</center></html>",
				SwingConstants.CENTER);
		description.setFont(new Font("맑은 고딕", Font.PLAIN, 56));
		
		//시작버튼
		startBtn = new JButton("게임시작");
		startBtn.setFont(new Font("맑은 고딕", Font.BOLD, 50));
		startBtn.setBackground(mainGreen);
		startBtn.setForeground(Color.WHITE);
		startBtn.setPreferredSize(new Dimension(250, 90));
		startBtn.setFocusPainted(false);// 클릭/포커스 표시 제거
		
		// 시작버튼 클릭 이벤트
		startBtn.addActionListener(e -> {
		    game.showScreen("DIFFICULTY");
		});
		
		//시작버튼 배경
		JPanel buttonPanel = new JPanel();
		buttonPanel.setBackground(creamBg);
		buttonPanel.add(startBtn);
		
		//하얀 패널 안에 버튼과 텍스트가 들어가도록
		innerPanel.add(title, BorderLayout.NORTH);
		innerPanel.add(description, BorderLayout.CENTER);
		innerPanel.add(buttonPanel, BorderLayout.SOUTH);
		
		add(innerPanel, BorderLayout.CENTER);
		
		//크기에 따라 바뀌는 코드를 화면에 불러오기
		addComponentListener(new java.awt.event.ComponentAdapter() {
		    @Override
		    public void componentResized(java.awt.event.ComponentEvent e) {
		        resizeComponents();
		    }
		});
	}
	
	private void resizeComponents() {

	    // 지금 디자인을 만든 기준 화면 크기
	    double scaleX = getWidth() / 900.0;
	    double scaleY = getHeight() / 600.0;

	    // 가로/세로 비율 중 작은 값을 사용
	    double scale = Math.min(scaleX, scaleY);

	    // 너무 작아지는 것 방지
	    if (scale < 0.7) scale = 0.7;

	    // 제목
	    title.setFont(new Font("맑은 고딕", Font.BOLD, (int)(48 * scale)));

	    // 설명
	    description.setFont(new Font("맑은 고딕", Font.PLAIN, (int)(56 * scale)));

	    // 버튼 글자
	    startBtn.setFont(new Font("맑은 고딕", Font.BOLD, (int)(50 * scale)));

	    // 버튼 크기
	    startBtn.setPreferredSize(new Dimension((int)(250 * scale), (int)(90 * scale)));

	    // 제목 옆 아이콘
	    int iconSize = (int)(50 * scale);
	    Image resized = cartImage.getScaledInstance(iconSize, iconSize, Image.SCALE_SMOOTH);
	    title.setIcon(new ImageIcon(resized));

	    revalidate();
	    repaint();
	}
}
