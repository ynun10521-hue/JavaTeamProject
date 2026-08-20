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
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import view.ThemeManager;

public class ListMemoryPanel extends JPanel {

	private MemoryPanel memoryPanel;
	private JPanel itemPanel;
	private JLabel timerLabel;
	private Timer timer;
	private int elapsedSeconds = 0;

	public ListMemoryPanel(MemoryPanel memoryPanel) {

		this.memoryPanel = memoryPanel;

		//바깥배경생성
		setLayout(new BorderLayout());
		setBackground(ThemeManager.DARK_BG);

		//내부배경생성 (전체를 크림색 둥근 카드로 감쌈 - 제 게임 getPanel()이랑 같은 방식)
		ThemeManager.RoundedPanel innerPanel = new ThemeManager.RoundedPanel(
				ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
		innerPanel.setLayout(new BorderLayout());

		//바깥 여백
		setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));//위, 왼쪽, 아래, 오른쪽 순서
		innerPanel.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));//위, 왼쪽, 아래, 오른쪽 순서

		//제목 생성
		JLabel titleLabel = new JLabel("물품 목록", SwingConstants.CENTER);
		titleLabel.setFont(ThemeManager.titleFont(32));

		//제목 틀 생성
		JPanel titlePanel = new JPanel();
		titlePanel.setBackground(ThemeManager.CREAM_BG);
		titlePanel.setOpaque(false);
		titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));

		//타이머 생성
		timerLabel = new JLabel("00 : 00", SwingConstants.CENTER);
		timerLabel.setFont(ThemeManager.titleFont(36));

		//타이머 틀 생성 (더 이상 카드 밖에 따로 안 두고, 아래에서 innerPanel 안으로 넣음)
		JPanel timerPanel = new JPanel(new BorderLayout());
		timerPanel.setOpaque(false);
		timerPanel.setPreferredSize(new Dimension(160, 100));
		timerPanel.add(timerLabel, BorderLayout.NORTH);

		// 장보러 가기 버튼 생성 (ThemeManager 공용 둥근 버튼으로 교체)
		ThemeManager.RoundedButton shoppingBtn = new ThemeManager.RoundedButton(
				"장보러 가기", ThemeManager.MAIN_GREEN, Color.WHITE);
		shoppingBtn.setFont(ThemeManager.titleFont(28));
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
				memoryPanel.setMemoryTime(elapsedSeconds);
				memoryPanel.startShoppingScreen();
			}
		});

		//장보러 가기 버튼 틀 생성
		JPanel buttonPanel = new JPanel();
		buttonPanel.setBackground(ThemeManager.CREAM_BG);
		buttonPanel.setOpaque(false);
		buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

		//리스트생성 (테두리를 각진 사각형 대신 둥근 카드로 교체)
		itemPanel = new ThemeManager.RoundedPanel(Color.WHITE, Color.BLACK, 2, ThemeManager.ARC_MID);

		titlePanel.add(titleLabel);
		buttonPanel.add(shoppingBtn);

		// 제목/목록/버튼을 세로로 묶는 가운데 영역 (카드 안, 타이머 오른쪽에 위치)
		JPanel centerArea = new JPanel(new BorderLayout());
		centerArea.setOpaque(false);
		centerArea.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 0));
		centerArea.add(titlePanel, BorderLayout.NORTH);
		centerArea.add(itemPanel, BorderLayout.CENTER);
		centerArea.add(buttonPanel, BorderLayout.SOUTH);

		// 타이머까지 전부 같은 크림색 큰 카드(innerPanel) 안에 넣음 -> 카드 밖에 따로 떠있던 흰 박스 제거
		innerPanel.add(timerPanel, BorderLayout.WEST);
		innerPanel.add(centerArea, BorderLayout.CENTER);

		add(innerPanel, BorderLayout.CENTER);
	}

	private void createRandomList() {

		String[] allItems = memoryPanel.getAllItems();

		ArrayList<String> items = new ArrayList<>();

		for (String item : allItems) {
			items.add(item);
		}

		Collections.shuffle(items);

		int listCount = memoryPanel.getListCount();

		ArrayList<String> selectedItems = new ArrayList<>();

		for (int i = 0; i < listCount; i++) {
			selectedItems.add(items.get(i));
		}

		//ShoppingPanel 에서도 사용할 수 있도록 저장
		memoryPanel.setShoppingList(selectedItems);

		// 기존에 표시된 목록 제거
		itemPanel.removeAll();

		// 난이도에 맞춰 세로로 표시
		itemPanel.setLayout(new GridLayout(listCount, 1, 0, 10));

		//물품 목록에서 랜덤한 물품을 나열
		for (String item : selectedItems) {

			String imagePath = memoryPanel.getItemImagePath(item);

			ImageIcon originIcon = new ImageIcon(getClass().getResource(imagePath));

			Image resizedImage = originIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);

			ImageIcon itemIcon = new ImageIcon(resizedImage);

			JLabel itemLabel = new JLabel(item, itemIcon, SwingConstants.CENTER);

			itemLabel.setHorizontalTextPosition(SwingConstants.LEFT);
			itemLabel.setIconTextGap(10);

			// 기존 폰트 유지
			itemLabel.setFont(ThemeManager.titleFont(28));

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