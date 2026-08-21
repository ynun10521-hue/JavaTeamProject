package game.word;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import model.Difficulty;
import service.GameRecordService;
import model.GameType;
import java.util.List;

public class WordRankingPanel extends JPanel {

	public interface RankingListener {
		void onBack();
	}

	// 색상 팔레트
	private final Color dfYellow = new Color(249, 227, 179);
	private final Color dfGreen = new Color(192, 227, 189);
	private final Color dfRed = new Color(234, 176, 176);
	private final Color dfGray = new Color(225, 225, 225);
	private final Color mainGreen = new Color(46, 117, 89);

	public WordRankingPanel(Difficulty difficulty, RankingListener listener) {
		setLayout(new BorderLayout());
		setBackground(new Color(250, 248, 242)); // creamBg
		setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

		// 1. 타이틀 영역 (고급스러운 둥근 라벨 스타일)
		String diffText = (difficulty == Difficulty.EASY) ? "쉬움" : (difficulty == Difficulty.NORMAL) ? "보통" : "어려움";

		JLabel titleLabel = new JLabel("★ 명예의 전당 - 낱말카드 (" + diffText + ") ★", SwingConstants.CENTER);
		titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 36));
		titleLabel.setForeground(new Color(50, 50, 50));

		JPanel titlePanel = new JPanel();
		titlePanel.setOpaque(false);
		titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
		titlePanel.add(titleLabel);
		add(titlePanel, BorderLayout.NORTH);

		// 2. 랭킹 리스트 영역 (스크롤 가능하도록 세팅)
		JPanel listPanel = new JPanel();
		listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
		listPanel.setOpaque(false);

		// 🌟 스크롤 테스트를 위해 12등까지 추가된 더미 데이터!
		GameRecordService recordService = new GameRecordService();

		// 1. 단어 게임의 ID 번호 (팀 DB 설계에 맞게 숫자로 지정. 예: 3)
		int wordGameId = 3;

		// 2. 난이도 객체를 DB용 숫자 값으로 변환 (쉬움=1, 보통=2, 어려움=3)
		int diffValue = (difficulty == Difficulty.EASY) ? 1 : (difficulty == Difficulty.NORMAL) ? 2 : 3;

		// 3. 변환된 숫자(int)를 서비스 메서드에 넘겨줌!
		List<String[]> realRankings = recordService.getTopRankings(wordGameId, diffValue, 10);

		if (realRankings.isEmpty()) {
			// DB에 기록이 하나도 없을 때 보여줄 안내 문구
			JLabel emptyLabel = new JLabel("아직 등록된 랭킹이 없습니다. 첫 1위의 주인공이 되어보세요!");
			emptyLabel.setFont(new Font("맑은 고딕", Font.BOLD, 18));
			emptyLabel.setForeground(new Color(150, 150, 150));
			emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			listPanel.add(Box.createVerticalStrut(50));
			listPanel.add(emptyLabel);
		} else {
			// DB에서 가져온 랭킹 데이터로 예쁜 막대 그리기
			for (int i = 0; i < realRankings.size(); i++) {
				String[] rankData = realRankings.get(i);

				Color rowColor = dfGray;
				if (i == 0)
					rowColor = dfYellow;
				else if (i == 1)
					rowColor = dfGreen;
				else if (i == 2)
					rowColor = dfRed;

				RankRowPanel row = new RankRowPanel(rankData[0], rankData[1], rankData[2], rowColor);
				listPanel.add(row);
				listPanel.add(Box.createVerticalStrut(15));
			}
		}

		// 스크롤 패널 씌우기
		JScrollPane scrollPane = new JScrollPane(listPanel);
		scrollPane.setOpaque(false);
		scrollPane.getViewport().setOpaque(false);
		scrollPane.setBorder(BorderFactory.createEmptyBorder());
		scrollPane.getVerticalScrollBar().setUnitIncrement(20); // 마우스 휠 속도 조절
		scrollPane.getVerticalScrollBar().setUI(new CustomScrollBarUI()); // 예쁜 스크롤바 적용
		scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0)); // 스크롤바 굵기

		add(scrollPane, BorderLayout.CENTER);

		// 3. 하단 버튼 영역 (직접 둥글게 깎은 버튼 적용)
		RoundedButton backButton = new RoundedButton("결과 화면으로 돌아가기", mainGreen, Color.WHITE);
		backButton.setFont(new Font("맑은 고딕", Font.BOLD, 22));
		backButton.setPreferredSize(new Dimension(350, 60));
		backButton.addActionListener(e -> {
			if (listener != null)
				listener.onBack();
		});

		JPanel bottomPanel = new JPanel();
		bottomPanel.setOpaque(false);
		bottomPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
		bottomPanel.add(backButton);
		add(bottomPanel, BorderLayout.SOUTH);
	}

	// 🌟 가로 길이를 650px로 키워 안정감을 준 랭킹 막대
	private class RankRowPanel extends JPanel {
		private String rank, name, score;
		private Color bgColor;

		public RankRowPanel(String rank, String name, String score, Color bgColor) {
			this.rank = rank;
			this.name = name;
			this.score = score;
			this.bgColor = bgColor;
			setOpaque(false);

			// 크기 강제 고정 및 중앙 정렬 (꽉 찬 느낌을 주기 위해 650px로 확장!)
			Dimension size = new Dimension(650, 60);
			setPreferredSize(size);
			setMinimumSize(size);
			setMaximumSize(size);
			setAlignmentX(Component.CENTER_ALIGNMENT);
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			int w = getWidth(), h = getHeight();
			int arc = 25; // 둥글기

			// 배경 및 테두리
			g2.setColor(bgColor);
			g2.fillRoundRect(0, 0, w, h, arc, arc);
			g2.setColor(new Color(150, 150, 150));
			g2.setStroke(new BasicStroke(1.2f));
			g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);

			// 텍스트 설정
			g2.setFont(new Font("맑은 고딕", Font.BOLD, 20));
			g2.setColor(Color.BLACK);
			FontMetrics fm = g2.getFontMetrics();

			// 순위 및 이름
			String leftText = rank + "  " + name;
			g2.drawString(leftText, 25, (h - fm.getHeight()) / 2 + fm.getAscent());

			// 점수
			int scoreWidth = fm.stringWidth(score);
			g2.drawString(score, w - scoreWidth - 25, (h - fm.getHeight()) / 2 + fm.getAscent());

			// 가운데 점선 (Dotted Line)
			int lineStartX = 25 + fm.stringWidth(leftText) + 15;
			int lineEndX = w - scoreWidth - 40;
			int lineY = h / 2 + 5;

			Stroke dashed = new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[] { 5 },
					0);
			g2.setStroke(dashed);
			g2.setColor(new Color(120, 120, 120));
			g2.drawLine(lineStartX, lineY, lineEndX, lineY);

			g2.dispose();
		}
	}

	// 🌟 모서리가 둥근 고급 버튼 커스텀
	private class RoundedButton extends JButton {
		private Color bgColor;

		public RoundedButton(String text, Color bgColor, Color fgColor) {
			super(text);
			this.bgColor = bgColor;
			setForeground(fgColor);
			setFocusPainted(false);
			setContentAreaFilled(false);
			setBorderPainted(false);
			setCursor(new Cursor(Cursor.HAND_CURSOR));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(bgColor);
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
			g2.dispose();
			super.paintComponent(g);
		}
	}

	// 🌟 투명하고 깔끔한 스크롤바 UI 커스텀
	private class CustomScrollBarUI extends BasicScrollBarUI {
		@Override
		protected void configureScrollBarColors() {
			this.trackColor = new Color(0, 0, 0, 0);
		}

		@Override
		protected JButton createDecreaseButton(int orientation) {
			return createZeroButton();
		}

		@Override
		protected JButton createIncreaseButton(int orientation) {
			return createZeroButton();
		}

		private JButton createZeroButton() {
			JButton btn = new JButton();
			btn.setPreferredSize(new Dimension(0, 0));
			return btn;
		}

		@Override
		protected void paintThumb(Graphics g, JComponent c, Rectangle bounds) {
			if (bounds.isEmpty() || !c.isEnabled())
				return;
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(new Color(46, 117, 89, 150)); // 초록색 반투명 스크롤
			g2.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 8, 8);
			g2.dispose();
		}

		@Override
		protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) {
		}
	}
}