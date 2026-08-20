package game.memory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import view.ThemeManager;

public class DifficultyPanel extends JPanel {

	private MemoryPanel memoryPanel;

	// 난이도별 정보를 한 곳에 묶어서 카드 만들 때 재사용
	private record DifficultyOption(String label, int listCount, int shelfCount, Color color, String key) {}

	public DifficultyPanel(MemoryPanel memoryPanel) {

		this.memoryPanel = memoryPanel;

		//바깥배경생성
		setLayout(new BorderLayout());
		setBackground(ThemeManager.DARK_BG);
		setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));//위, 왼쪽, 아래, 오른쪽 순서

		//내부배경생성
		ThemeManager.RoundedPanel innerPanel = new ThemeManager.RoundedPanel(
				ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
		innerPanel.setLayout(new BorderLayout(0, 40));
		innerPanel.setBorder(BorderFactory.createEmptyBorder(50, 60, 60, 60));

		// 제목
		JLabel titleLabel = new JLabel("난이도를 선택하세요!", SwingConstants.CENTER);
		titleLabel.setFont(ThemeManager.titleFont(34));
		titleLabel.setForeground(ThemeManager.TEXT_DARK);

		// 난이도 카드 3개를 나란히
		DifficultyOption[] options = {
				new DifficultyOption("쉬움", 3, 7, ThemeManager.DF_GREEN, "EASY"),
				new DifficultyOption("보통", 4, 10, ThemeManager.DF_YELLOW, "NORMAL"),
				new DifficultyOption("어려움", 5, 12, ThemeManager.DF_RED, "HARD")
		};

		JPanel cardRow = new JPanel(new GridLayout(1, 3, 24, 0));
		cardRow.setOpaque(false);
		for (DifficultyOption option : options) {
			cardRow.add(buildCard(option));
		}

		innerPanel.add(titleLabel, BorderLayout.NORTH);
		innerPanel.add(cardRow, BorderLayout.CENTER);

		add(innerPanel, BorderLayout.CENTER);
	}

	private JComponent buildCard(DifficultyOption option) {
		ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(option.color(), Color.BLACK, 2, ThemeManager.ARC_MID);
		card.setLayout(new BorderLayout());
		card.setPreferredSize(new Dimension(200, 250));

		JLabel topText = new JLabel(option.label(), SwingConstants.CENTER);
		topText.setFont(ThemeManager.titleFont(32));
		topText.setForeground(ThemeManager.TEXT_DARK);
		topText.setPreferredSize(new Dimension(100, 90));

		JPanel divider = new JPanel();
		divider.setOpaque(true);
		divider.setBackground(Color.BLACK);
		divider.setPreferredSize(new Dimension(100, 2));

		JLabel bottomText = new JLabel("<html><center>목록 물품<br><span style='font-size:40px;'><b>"
				+ option.listCount() + "개</b></span></center></html>", SwingConstants.CENTER);
		bottomText.setFont(ThemeManager.bodyFont(30));
		bottomText.setForeground(ThemeManager.TEXT_DARK);

		JLabel infoText = new JLabel("진열대 " + option.shelfCount() + "개", SwingConstants.CENTER);
		infoText.setFont(ThemeManager.titleFont(25));
		infoText.setForeground(ThemeManager.TEXT_DARK);

		JPanel topWrap = new JPanel(new BorderLayout());
		topWrap.setOpaque(false);
		topWrap.add(topText, BorderLayout.CENTER);
		topWrap.add(divider, BorderLayout.SOUTH);

		bottomText.setAlignmentX(Component.CENTER_ALIGNMENT);
		infoText.setAlignmentX(Component.CENTER_ALIGNMENT);
		JPanel textStack = new JPanel();
		textStack.setOpaque(false);
		textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
		textStack.add(bottomText);
		textStack.add(infoText);

		JPanel centerWrap = new JPanel(new GridBagLayout());
		centerWrap.setOpaque(false);
		centerWrap.add(textStack);

		card.add(topWrap, BorderLayout.NORTH);
		card.add(centerWrap, BorderLayout.CENTER);

		JButton wrapperBtn = new JButton();
		wrapperBtn.setLayout(new BorderLayout());
		wrapperBtn.add(card, BorderLayout.CENTER);
		wrapperBtn.setBorder(BorderFactory.createEmptyBorder());
		wrapperBtn.setContentAreaFilled(false);
		wrapperBtn.setFocusPainted(false);
		wrapperBtn.setOpaque(false);
		wrapperBtn.addActionListener(e -> {
			memoryPanel.setDifficulty(option.key());
			memoryPanel.startListScreen();
		});
		return wrapperBtn;
	}
}
