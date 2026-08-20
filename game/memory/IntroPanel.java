package game.memory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagLayout;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import view.ThemeManager;

public class IntroPanel extends JPanel {

	private MemoryPanel game;

	//MartShoppingGame
	public IntroPanel(MemoryPanel game) {

		this.game = game;

		//제목 옆에 추가할 미니카드 이미지
		ImageIcon originIcon = new ImageIcon(getClass().getResource("/images/images.memorygame/mini-cart.png"));
		Image cartImage = originIcon.getImage();
		Image resizedImage = cartImage.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
		ImageIcon cartIcon = new ImageIcon(resizedImage);

		//바깥배경생성
		setLayout(new BorderLayout());
		setBackground(ThemeManager.DARK_BG);
		setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));//위, 왼쪽, 아래, 오른쪽 순서

		//내부배경생성
		ThemeManager.RoundedPanel innerPanel = new ThemeManager.RoundedPanel(
				ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
		innerPanel.setLayout(new BorderLayout());
		// 제 게임 FocusIntroPanel과 동일하게 카드 안쪽 여백 90으로 널찍하게
		innerPanel.setBorder(BorderFactory.createEmptyBorder(90, 90, 90, 90));

		//제목글자
		JLabel title = new JLabel("기억력 | 마트에서 장보기", cartIcon, SwingConstants.CENTER);
		title.setFont(ThemeManager.titleFont(58));
		title.setForeground(ThemeManager.TEXT_DARK);
		title.setHorizontalTextPosition(SwingConstants.LEFT);
		title.setIconTextGap(14);
		title.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));

		//설명글자
		JLabel description = new JLabel(
				"<html><center>"
						+ "장보기 "
						+ "<b>목록</b>"
						+ "을"
						+ " <b>기억</b>"
						+ "한 후<br>"
						+ "진열장에서 물품을 선택하는 게임!"
						+ "</center></html>",
				SwingConstants.CENTER);
		description.setFont(ThemeManager.bodyFont(40));
		description.setForeground(ThemeManager.TEXT_DARK);

		JPanel descriptionWrap = new JPanel(new GridBagLayout());
		descriptionWrap.setOpaque(false);
		descriptionWrap.add(description);

		//시작버튼
		ThemeManager.RoundedButton startBtn = new ThemeManager.RoundedButton(
				"게임시작", ThemeManager.MAIN_GREEN, Color.WHITE);
		startBtn.setFont(ThemeManager.titleFont(38));
		startBtn.setBorder(BorderFactory.createEmptyBorder(26, 70, 26, 70));

		// 시작버튼 클릭 이벤트
		startBtn.addActionListener(e -> {
			game.showScreen("DIFFICULTY");
		});

		//시작버튼 배경
		JPanel buttonPanel = new JPanel();
		buttonPanel.setOpaque(false);
		buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
		buttonPanel.add(startBtn);

		//카드 안에 제목/설명/버튼 배치
		innerPanel.add(title, BorderLayout.NORTH);
		innerPanel.add(descriptionWrap, BorderLayout.CENTER);
		innerPanel.add(buttonPanel, BorderLayout.SOUTH);

		add(innerPanel, BorderLayout.CENTER);
	}
}
