package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.awt.geom.Path2D;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class PersonalStatsPanel extends JPanel {
	private MainFrame mainFrame;
	private JComboBox<SeniorComboItem> seniorComboBox;
	private JLabel seniorNameLabel;

	private List<Integer> recentScores = Arrays.asList(0, 0, 0, 0, 0, 0);
	private List<Integer> pastScores = Arrays.asList(0, 0, 0, 0, 0, 0);
	private String[] categories = { "기억력", "집중력", "시각능력", "언어능력", "집행기능", "계산능력" };

	private int currentSeniorId = 1;
	private JLabel[] scoreLabels = new JLabel[6];
	private JLabel[] statusLabels = new JLabel[6];

	// 🌟 외부에서 조종할 컴포넌트들
	private RadarChartPanel radarChartPanel;
	private LineChartPanel lineChartPanel;
	private JComboBox<String> periodComboBox; // 기간 선택 콤보박스
	private String currentCategory = "기억력"; // 꺾은선 그래프 현재 탭

	public PersonalStatsPanel(MainFrame mainFrame) {
		this.mainFrame = mainFrame;
		setLayout(new BorderLayout(20, 20));
		setBackground(ThemeManager.CREAM_BG);
		setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

		// =========================================================
		// 1. 상단 헤더: 이름 표시 및 기간 콤보박스
		// =========================================================
		JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		headerPanel.setOpaque(false);

		boolean isAdmin = checkIsAdmin();

		service.MemberService memberService = new service.MemberService();
		List<model.Elder> activeElders = memberService.getActiveMembers(1);

		if (isAdmin) {
			// 이름 콤보박스
			seniorComboBox = new JComboBox<>();
			seniorComboBox.setFont(new Font("맑은 고딕", Font.BOLD, 24));
			seniorComboBox.setBackground(Color.WHITE);
			seniorComboBox.setFocusable(false);
			seniorComboBox.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true),
					BorderFactory.createEmptyBorder(5, 10, 5, 10)));

			for (model.Elder elder : activeElders) {
				seniorComboBox.addItem(new SeniorComboItem(elder.getSeniorId(), elder.getName()));
			}

			seniorComboBox.addActionListener(e -> {
				SeniorComboItem selected = (SeniorComboItem) seniorComboBox.getSelectedItem();
				if (selected != null) {
					currentSeniorId = selected.id;
					loadStatsData(selected.id, selected.name);
				}
			});
			headerPanel.add(seniorComboBox);

			// 🌟 기간 콤보박스 추가!
			String[] periods = { "1주 전과 비교", "2주 전과 비교", "3주 전과 비교", "1달 전과 비교 (기본)" };
			periodComboBox = new JComboBox<>(periods);
			periodComboBox.setSelectedIndex(3);
			periodComboBox.setFont(new Font("맑은 고딕", Font.BOLD, 18));
			periodComboBox.setBackground(Color.WHITE);
			periodComboBox.setFocusable(false);
			periodComboBox.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true),
					BorderFactory.createEmptyBorder(5, 10, 5, 10)));

			periodComboBox.addActionListener(e -> {
				SeniorComboItem selected = (SeniorComboItem) seniorComboBox.getSelectedItem();
				if (selected != null) {
					loadStatsData(selected.id, selected.name);
				}
			});
			headerPanel.add(periodComboBox);

		} else {
			String currentName = "박성연 님";
			seniorNameLabel = new JLabel(currentName);
			seniorNameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 32));
			headerPanel.add(seniorNameLabel);
		}
		add(headerPanel, BorderLayout.NORTH);

		// =========================================================
		// 2. 메인 콘텐츠 (좌측: 꺾은선 그래프 / 우측: 레이더 차트 및 표)
		// =========================================================
		JPanel contentPanel = new JPanel(new GridLayout(1, 2, 30, 0));
		contentPanel.setOpaque(false);

		// --- 좌측 패널 ---
		JPanel leftPanel = new ThemeManager.RoundedPanel(Color.WHITE, Color.LIGHT_GRAY, 2, ThemeManager.ARC_LARGE);
		leftPanel.setLayout(new BorderLayout());
		leftPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		JPanel tabPanel = new JPanel(new GridLayout(1, 6, 5, 0));
		tabPanel.setOpaque(false);
		String[] tabs = { "기억력", "언어능력", "집행기능", "시각능력", "계산능력", "집중력" };

		lineChartPanel = new LineChartPanel();

		for (String tab : tabs) {
			JButton btn = new JButton(tab);
			btn.setFont(new Font("맑은 고딕", Font.BOLD, 14));
			btn.setBackground(Color.WHITE);

			btn.addActionListener(e -> {
				currentCategory = tab;
				refreshLineChart(); // 🌟 탭을 누르면 현재 선택된 기간에 맞게 꺾은선 갱신!
			});
			tabPanel.add(btn);
		}
		leftPanel.add(tabPanel, BorderLayout.NORTH);
		leftPanel.add(lineChartPanel, BorderLayout.CENTER);

		// --- 우측 패널 ---
		JPanel rightPanel = new JPanel(new BorderLayout(0, 20));
		rightPanel.setOpaque(false);

		radarChartPanel = new RadarChartPanel(recentScores, pastScores);
		JPanel radarCard = new ThemeManager.RoundedPanel(Color.WHITE, Color.LIGHT_GRAY, 2, ThemeManager.ARC_LARGE);
		radarCard.setLayout(new BorderLayout());
		radarCard.add(radarChartPanel, BorderLayout.CENTER);

		JPanel scoreTableCard = new ThemeManager.RoundedPanel(Color.WHITE, Color.LIGHT_GRAY, 2, ThemeManager.ARC_LARGE);
		scoreTableCard.setPreferredSize(new Dimension(0, 150));
		scoreTableCard.setLayout(new BorderLayout());
		scoreTableCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

		JPanel tableGrid = new JPanel(new GridLayout(3, 6, 5, 5));
		tableGrid.setOpaque(false);

		for (String header : categories) {
			JLabel lbl = new JLabel(header, SwingConstants.CENTER);
			lbl.setFont(new Font("맑은 고딕", Font.BOLD, 15));
			lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
			tableGrid.add(lbl);
		}

		for (int i = 0; i < 6; i++) {
			scoreLabels[i] = new JLabel("0", SwingConstants.CENTER);
			scoreLabels[i].setFont(new Font("맑은 고딕", Font.BOLD, 36));
			tableGrid.add(scoreLabels[i]);
		}
		for (int i = 0; i < 6; i++) {
			statusLabels[i] = new JLabel("-", SwingConstants.CENTER);
			statusLabels[i].setFont(new Font("맑은 고딕", Font.BOLD, 18));
			tableGrid.add(statusLabels[i]);
		}

		scoreTableCard.add(tableGrid, BorderLayout.CENTER);
		rightPanel.add(radarCard, BorderLayout.CENTER);
		rightPanel.add(scoreTableCard, BorderLayout.SOUTH);

		contentPanel.add(leftPanel);
		contentPanel.add(rightPanel);
		add(contentPanel, BorderLayout.CENTER);

		// =========================================================
		// 3. 하단 버튼
		// =========================================================
		JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
		bottomPanel.setOpaque(false);
		bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

		StyledButton exportBtn = new StyledButton("내보내기", new Color(46, 117, 89));
		StyledButton backBtn = new StyledButton("돌아가기", new Color(100, 100, 100));

		exportBtn.addActionListener(e -> {
			String targetName = isAdmin ? seniorComboBox.getSelectedItem().toString() : "박성연 님";

			String cleanName = targetName.replace(" 님", "");
			String desktopPath = System.getProperty("user.home") + "/Desktop/";
			String fileName = desktopPath + cleanName + "_통계리포트.png";

			try {
				BufferedImage image = new BufferedImage(this.getWidth(), this.getHeight(), BufferedImage.TYPE_INT_RGB);
				Graphics2D g2 = image.createGraphics();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
				this.paint(g2);
				g2.dispose();

				File outputFile = new File(fileName);
				ImageIO.write(image, "png", outputFile);

				JOptionPane.showMessageDialog(this, targetName + "의 통계 리포트가 바탕화면에 저장되었습니다!\n파일명: " + cleanName + "_통계리포트.png",
						"내보내기 완료", JOptionPane.INFORMATION_MESSAGE);
			} catch (Exception ex) {
				ex.printStackTrace();
				JOptionPane.showMessageDialog(this, "내보내기 중 오류가 발생했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
			}
		});

		backBtn.addActionListener(e -> {
			mainFrame.showScreen("DASHBOARD"); // 화면 이름 확인!
		});

		bottomPanel.add(exportBtn);
		bottomPanel.add(backBtn);
		add(bottomPanel, BorderLayout.SOUTH);

		// 🌟 [추가] 처음 켰을 때 텅 비는 현상 방지!
		if (isAdmin && seniorComboBox.getItemCount() > 0) {
			SeniorComboItem firstItem = (SeniorComboItem) seniorComboBox.getItemAt(0);
			currentSeniorId = firstItem.id;
			loadStatsData(currentSeniorId, firstItem.name);
		}
	}

	private boolean checkIsAdmin() {
		return true;
	}

	// 🌟 꺾은선 그래프만 기간에 맞춰서 잘라주는 전용 메서드!
	private void refreshLineChart() {
		int gameId = getGameIdByCategory(currentCategory);
		List<Integer> weekly = fetchWeeklyScores(currentSeniorId, gameId);

		int periodIdx = (periodComboBox != null) ? periodComboBox.getSelectedIndex() : 3;
		int startIndex = 3 - periodIdx;

		List<Integer> displayScores = new ArrayList<>();
		List<String> displayLabels = new ArrayList<>();
		String[] allLabels = { "4주 전", "3주 전", "2주 전", "1주 전", "이번 주" };

		for (int i = startIndex; i < 5; i++) {
			displayScores.add(weekly.get(i));
			displayLabels.add(allLabels[i]);
		}
		lineChartPanel.setScores(displayScores, displayLabels);
	}

	class RadarChartPanel extends JPanel {
		private List<Integer> scores1;
		private List<Integer> scores2;
		private String pastLabel = "1달 전";

		public RadarChartPanel(List<Integer> scores1, List<Integer> scores2) {
			this.scores1 = scores1;
			this.scores2 = scores2;
			setOpaque(false);
		}

		public void setScores(List<Integer> newScores1, List<Integer> newScores2, String pastLabel) {
			this.scores1 = newScores1;
			this.scores2 = newScores2;
			this.pastLabel = pastLabel;
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g;
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			g2.setFont(new Font("맑은 고딕", Font.BOLD, 14));
			FontMetrics fm = g2.getFontMetrics();

			g2.setColor(Color.BLACK);
			g2.drawString("최근", 20, 30);
			g2.setColor(Color.BLUE);
			g2.fillRoundRect(20 + fm.stringWidth("최근") + 10, 18, 40, 12, 10, 10);

			g2.setColor(Color.BLACK);
			g2.drawString(pastLabel, 20, 55);
			g2.setColor(Color.RED);
			g2.fillRoundRect(20 + fm.stringWidth(pastLabel) + 10, 43, 40, 12, 10, 10);

			int cx = getWidth() / 2;
			int cy = getHeight() / 2;
			int radius = Math.min(cx, cy) - 60;
			int sides = 6;

			g2.setColor(new Color(220, 220, 220));
			for (int step = 1; step <= 5; step++) {
				double r = radius * (step / 5.0);
				drawPolygon(g2, cx, cy, r, sides);
			}

			for (int i = 0; i < sides; i++) {
				double angle = Math.PI * 2 * i / sides - Math.PI / 2;
				g2.drawLine(cx, cy, cx + (int) (radius * Math.cos(angle)), cy + (int) (radius * Math.sin(angle)));
			}

			g2.setColor(Color.BLACK);
			for (int i = 0; i < sides; i++) {
				double angle = Math.PI * 2 * i / sides - Math.PI / 2;
				int tx = cx + (int) ((radius + 25) * Math.cos(angle));
				int ty = cy + (int) ((radius + 25) * Math.sin(angle));

				String text = categories[i];
				int textWidth = fm.stringWidth(text);
				g2.drawString(text, tx - textWidth / 2, ty + fm.getAscent() / 4);
			}

			drawDataPolygonLine(g2, cx, cy, radius, sides, scores2, Color.RED);
			drawDataPolygonLine(g2, cx, cy, radius, sides, scores1, Color.BLUE);

			drawDataText(g2, cx, cy, radius, sides, scores2, Color.RED, false, scores1, fm);
			drawDataText(g2, cx, cy, radius, sides, scores1, Color.BLUE, true, scores2, fm);
		}

		private void drawPolygon(Graphics2D g2, int cx, int cy, double r, int sides) {
			int[] xPoints = new int[sides];
			int[] yPoints = new int[sides];
			for (int i = 0; i < sides; i++) {
				double angle = Math.PI * 2 * i / sides - Math.PI / 2;
				xPoints[i] = cx + (int) (r * Math.cos(angle));
				yPoints[i] = cy + (int) (r * Math.sin(angle));
			}
			g2.drawPolygon(xPoints, yPoints, sides);
		}

		private void drawDataPolygonLine(Graphics2D g2, int cx, int cy, double maxR, int sides, List<Integer> scores, Color color) {
			int[] xPoints = new int[sides];
			int[] yPoints = new int[sides];
			for (int i = 0; i < sides; i++) {
				double angle = Math.PI * 2 * i / sides - Math.PI / 2;
				double r = maxR * (scores.get(i) / 100.0);
				xPoints[i] = cx + (int) (r * Math.cos(angle));
				yPoints[i] = cy + (int) (r * Math.sin(angle));
			}
			g2.setColor(color);
			g2.setStroke(new BasicStroke(2f));
			g2.drawPolygon(xPoints, yPoints, sides);
		}

		private void drawDataText(Graphics2D g2, int cx, int cy, double maxR, int sides, List<Integer> scores,
				Color color, boolean isRecent, List<Integer> otherScores, FontMetrics fm) {
			for (int i = 0; i < sides; i++) {
				double angle = Math.PI * 2 * i / sides - Math.PI / 2;
				double r = maxR * (scores.get(i) / 100.0);
				int px = cx + (int) (r * Math.cos(angle));
				int py = cy + (int) (r * Math.sin(angle));

				String scoreText = String.valueOf(scores.get(i));
				int textWidth = fm.stringWidth(scoreText);

				int textX = px - textWidth / 2;
				int textY = py - 6;

				if (Math.abs(scores.get(i) - otherScores.get(i)) <= 5) {
					if (isRecent) {
						textY -= 8;
					} else {
						textY += 12;
					}
				}

				g2.setColor(new Color(255, 255, 255, 240));
				g2.fillRect(textX - 2, textY - fm.getAscent(), textWidth + 4, fm.getHeight());

				g2.setColor(color);
				g2.drawString(scoreText, textX, textY);
			}
		}
	}

	private List<Integer> fetchWeeklyScores(int seniorId, int gameId) {
		List<Integer> weeklyScores = new ArrayList<>(Arrays.asList(0, 0, 0, 0, 0));
		String weightSql = "CASE difficulty WHEN 1 THEN converted_score * 0.6 WHEN 2 THEN converted_score * 0.8 ELSE converted_score END";
		String sql = "SELECT DATEDIFF(NOW(), played_at) DIV 7 AS weeks_ago, " + "       AVG(" + weightSql
				+ ") AS avg_val, " + "       MAX(" + weightSql + ") AS max_val " + "FROM play_record "
				+ "WHERE senior_id = ? AND game_id = ? AND is_valid = 1 "
				+ "  AND played_at >= DATE_SUB(NOW(), INTERVAL 35 DAY) " + "GROUP BY weeks_ago";

		try (java.sql.Connection conn = dao.DBUtil.getConnection();
				java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, seniorId);
			pstmt.setInt(2, gameId);
			try (java.sql.ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					int weeksAgo = rs.getInt("weeks_ago");
					if (weeksAgo >= 0 && weeksAgo < 5) {
						double avg = rs.getDouble("avg_val");
						double max = rs.getDouble("max_val");
						int finalScore = (int) Math.round((avg + max) / 2.0);
						weeklyScores.set(4 - weeksAgo, finalScore);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return weeklyScores;
	}

	private int getGameIdByCategory(String category) {
		switch (category) {
		case "기억력": return 3;
		case "언어능력": return 4;
		case "시각능력": return 1;
		case "집중력": return 2;
		case "집행기능": return 5;
		case "계산능력": return 6;
		default: return 1;
		}
	}

	class LineChartPanel extends JPanel {
		private List<Integer> scores = Arrays.asList(0, 0, 0, 0, 0);
		private List<String> labels = Arrays.asList("4주 전", "3주 전", "2주 전", "1주 전", "이번 주");

		public LineChartPanel() {
			setOpaque(false);
		}

		public void setScores(List<Integer> scores, List<String> labels) {
			this.scores = scores;
			this.labels = labels;
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g;
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			int padding = 45;
			int w = getWidth();
			int h = getHeight();

			g2.setColor(new Color(220, 220, 220));
			g2.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
			for (int i = 0; i <= 5; i++) {
				int y = h - padding - (i * (h - padding * 2) / 5);
				g2.drawLine(padding, y, w - padding, y);
				g2.setColor(Color.GRAY);
				g2.drawString(String.valueOf(i * 20), padding - 30, y + 4);
				g2.setColor(new Color(220, 220, 220));
			}

			g2.setColor(Color.BLACK);
			g2.drawLine(padding, h - padding, w - padding, h - padding);
			g2.drawLine(padding, padding, padding, h - padding);

			int xGap = (scores.size() > 1) ? (w - padding * 2) / (scores.size() - 1) : 0;

			List<Point> validPoints = new ArrayList<>();
			List<Integer> validScores = new ArrayList<>();

			for (int i = 0; i < scores.size(); i++) {
				int x = padding + i * xGap;
				g2.setColor(Color.BLACK);
				String xLabel = labels.get(i);
				g2.drawString(xLabel, x - 18, h - padding + 20);

				if (scores.get(i) > 0) {
					int y = h - padding - (int) ((scores.get(i) / 100.0) * (h - padding * 2));
					validPoints.add(new Point(x, y));
					validScores.add(scores.get(i));
				}
			}

			if (validPoints.size() > 1) {
				Path2D path = new Path2D.Double();
				path.moveTo(validPoints.get(0).x, validPoints.get(0).y);
				double tension = 0.15;

				for (int i = 0; i < validPoints.size() - 1; i++) {
					Point p0 = (i == 0) ? validPoints.get(i) : validPoints.get(i - 1);
					Point p1 = validPoints.get(i);
					Point p2 = validPoints.get(i + 1);
					Point p3 = (i == validPoints.size() - 2) ? validPoints.get(i + 1) : validPoints.get(i + 2);

					int ctrl1_x = (int) (p1.x + (p2.x - p0.x) * tension);
					int ctrl1_y = (int) (p1.y + (p2.y - p0.y) * tension);
					int ctrl2_x = (int) (p2.x - (p3.x - p1.x) * tension);
					int ctrl2_y = (int) (p2.y - (p3.y - p1.y) * tension);

					path.curveTo(ctrl1_x, ctrl1_y, ctrl2_x, ctrl2_y, p2.x, p2.y);
				}

				g2.setColor(new Color(46, 117, 89));
				g2.setStroke(new BasicStroke(3f));
				g2.draw(path);
			}

			for (int i = 0; i < validPoints.size(); i++) {
				Point p = validPoints.get(i);
				int score = validScores.get(i);

				g2.setColor(Color.WHITE);
				g2.fillOval(p.x - 7, p.y - 7, 14, 14);
				g2.setColor(new Color(46, 117, 89));
				g2.setStroke(new BasicStroke(2f));
				g2.drawOval(p.x - 7, p.y - 7, 14, 14);

				g2.setColor(Color.BLACK);
				g2.setFont(new Font("맑은 고딕", Font.BOLD, 13));
				g2.drawString(String.valueOf(score), p.x - 8, p.y - 15);
			}
		}
	}

	class StyledButton extends JButton {
		private Color bgColor;

		public StyledButton(String text, Color bgColor) {
			super(text);
			this.bgColor = bgColor;
			setFont(new Font("맑은 고딕", Font.BOLD, 18));
			setForeground(Color.WHITE);
			setFocusPainted(false);
			setContentAreaFilled(false);
			setBorderPainted(false);
			setCursor(new Cursor(Cursor.HAND_CURSOR));
			setPreferredSize(new Dimension(140, 50));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			if (getModel().isRollover())
				g2.setColor(bgColor.darker());
			else
				g2.setColor(bgColor);

			g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
			g2.dispose();
			super.paintComponent(g);
		}
	}

	class SeniorComboItem {
		int id;
		String name;

		public SeniorComboItem(int id, String name) {
			this.id = id;
			this.name = name;
		}

		@Override
		public String toString() {
			return name + " 님";
		}
	}

	private void loadStatsData(int seniorId, String seniorName) {
		System.out.println(seniorName + "(" + seniorId + ")님의 통계 데이터를 갱신합니다!");

		List<Integer> newRecentScores = new ArrayList<>();
		List<Integer> newPastScores = new ArrayList<>();

		int periodIdx = (periodComboBox != null) ? periodComboBox.getSelectedIndex() : 3;
		int targetPastIndex = 3 - periodIdx;
		
		String rawSelected = (periodComboBox != null) ? (String) periodComboBox.getSelectedItem() : "1달 전과 비교";
		String cleanPastLabel = rawSelected.split("과")[0].trim();
		
		for (String category : categories) {
			int gameId = getGameIdByCategory(category);
			List<Integer> weekly = fetchWeeklyScores(seniorId, gameId);

			int past = weekly.get(targetPastIndex);

			if (past == 0) {
				for (int i = targetPastIndex; i >= 0; i--) {
					if (weekly.get(i) > 0) {
						past = weekly.get(i);
						break;
					}
				}
			}

			int recent = 0;
			for (int i = 4; i >= 0; i--) {
				if (weekly.get(i) > 0) {
					recent = weekly.get(i);
					break;
				}
			}

			newRecentScores.add(recent);
			newPastScores.add(past);
		}
		this.recentScores = newRecentScores;
		this.pastScores = newPastScores;

		List<Integer> radarRecent = new ArrayList<>();
		List<Integer> radarPast = new ArrayList<>();
		for (int i = 0; i < 6; i++) {
			radarRecent.add(Math.max(20, newRecentScores.get(i))); 
			radarPast.add(Math.max(20, newPastScores.get(i)));
		}
		radarChartPanel.setScores(radarRecent, radarPast, cleanPastLabel);

		for (int i = 0; i < 6; i++) {
			int score = newRecentScores.get(i);

			if (score == 0) {
				scoreLabels[i].setText("-");
				statusLabels[i].setText("-");
				statusLabels[i].setForeground(Color.GRAY);
			} else {
				scoreLabels[i].setText(String.valueOf(score));
				String status = "주의";
				Color statusColor = new Color(237, 0, 0);

				if (score >= 90) {
					status = "최상";
					statusColor = new Color(255, 200, 100);
				} else if (score >= 80) {
					status = "좋음";
					statusColor = new Color(50, 225,255);
				} else if (score >= 70) {
					status = "양호";
					statusColor = new Color(46, 117, 89);
				} else if (score >= 60) {
					status = "보통";
					statusColor = Color.BLACK;
				} else if (score >= 50) {
					status = "미흡";
					statusColor = new Color(255, 40, 100);
				}

				statusLabels[i].setText(status);
				statusLabels[i].setForeground(statusColor);
			}
		}

		refreshLineChart(); // 🌟 왼쪽 꺾은선 그래프도 함께 갱신!
		revalidate();
		repaint();
	}
}