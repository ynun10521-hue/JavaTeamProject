package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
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
	private JComboBox<String> periodComboBox; 
	
	// 권한에 따라 숨기거나 보여줄 버튼들
	private StyledButton nextBtn;
	private StyledButton backBtn;

	private final service.StatsService statsService = new service.StatsService();

	private List<Integer> recentScores = Arrays.asList(0, 0, 0, 0, 0, 0);
	private List<Integer> pastScores = Arrays.asList(0, 0, 0, 0, 0, 0);
	private List<Integer> avgScoresRadar = Arrays.asList(0, 0, 0, 0, 0, 0); 
	private String[] categories = {"기억력", "집중력", "시각능력", "언어능력", "집행기능", "계산능력"};

	private int currentSeniorId = 1;
	private JLabel[] scoreLabels = new JLabel[6];
	private JLabel[] statusLabels = new JLabel[6];

	private RadarChartPanel radarChartPanel;
	private LineChartPanel lineChartPanel;
	private String currentCategory = "기억력"; 

	private final Color COLOR_USER = new Color(0, 168, 252); 
	private final Color COLOR_AVG = new Color(46, 117, 89);  
	private final Color COLOR_PAST = Color.RED;              

	public PersonalStatsPanel(MainFrame mainFrame) {
		this.mainFrame = mainFrame;

		setLayout(new BorderLayout());
		setBackground(ThemeManager.DARK_BG);
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
				ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
		card.setLayout(new BorderLayout(20, 20));
		card.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

		add(card, BorderLayout.CENTER);

		// ====================================================================
		// 1. 상단 헤더 구성 (모든 요소를 미리 만들고 권한에 따라 숨김 처리)
		// ====================================================================
		JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
		headerPanel.setOpaque(false);
		headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

		// 관리자용 콤보박스
		seniorComboBox = new JComboBox<>();
		seniorComboBox.setFont(new Font("맑은 고딕", Font.BOLD, 18)); 
		seniorComboBox.setPreferredSize(new Dimension(170, 42)); 
		seniorComboBox.setBackground(Color.WHITE);
		seniorComboBox.setFocusable(false);
		seniorComboBox.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 2)); 

		seniorComboBox.addActionListener(e -> {
			if (seniorComboBox.isVisible() && seniorComboBox.getSelectedItem() != null) {
				SeniorComboItem selected = (SeniorComboItem) seniorComboBox.getSelectedItem();
				currentSeniorId = selected.id;
				loadStatsData(currentSeniorId, selected.name);
			}
		});
		headerPanel.add(seniorComboBox);

		// 보호자용 이름 라벨
		seniorNameLabel = new JLabel("어르신 님");
		seniorNameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 26));
		seniorNameLabel.setPreferredSize(new Dimension(170, 42)); 
		headerPanel.add(seniorNameLabel);

		// 기간 선택 콤보박스 (공통)
		String[] periods = {"1주 전과 비교", "2주 전과 비교", "3주 전과 비교", "1달 전과 비교 (기본)"};
		periodComboBox = new JComboBox<>(periods);
		periodComboBox.setSelectedIndex(3);
		periodComboBox.setFont(new Font("맑은 고딕", Font.BOLD, 16));
		periodComboBox.setPreferredSize(new Dimension(210, 42)); 
		periodComboBox.setBackground(Color.WHITE);
		periodComboBox.setFocusable(false);
		periodComboBox.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 2));

		periodComboBox.addActionListener(e -> {
			if (checkIsAdmin()) {
				SeniorComboItem selected = (SeniorComboItem) seniorComboBox.getSelectedItem();
				if (selected != null) loadStatsData(selected.id, selected.name);
			} else {
				loadStatsData(currentSeniorId, SessionContext.getInstance().getCurrentSeniorName());
			}
		});
		headerPanel.add(periodComboBox);

		// 기관 평균 토글 버튼
		StyledButton showAvgBtn = new StyledButton("기관 평균 ON", COLOR_AVG);
		showAvgBtn.setFont(new Font("맑은 고딕", Font.BOLD, 15));
		showAvgBtn.setPreferredSize(new Dimension(160, 42)); 

		final boolean[] isShowAvg = {true}; 
		showAvgBtn.addActionListener(e -> {
			isShowAvg[0] = !isShowAvg[0];
			if (isShowAvg[0]) {
				showAvgBtn.setText("기관 평균 ON");
				showAvgBtn.setBgColor(COLOR_AVG); 
			} else {
				showAvgBtn.setText("기관 평균 OFF");
				showAvgBtn.setBgColor(new Color(160, 160, 160)); 
			}
			lineChartPanel.setShowAverage(isShowAvg[0]);
			radarChartPanel.setShowAverage(isShowAvg[0]);
		});
		headerPanel.add(showAvgBtn);

		card.add(headerPanel, BorderLayout.NORTH);

		// ====================================================================
		// 2. 메인 콘텐츠
		// ====================================================================
		JPanel contentPanel = new JPanel(new GridLayout(1, 2, 30, 0));
		contentPanel.setOpaque(false);

		JPanel leftPanel = new ThemeManager.RoundedPanel(Color.WHITE, Color.LIGHT_GRAY, 2, ThemeManager.ARC_LARGE);
		leftPanel.setLayout(new BorderLayout());
		leftPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		JPanel tabPanel = new JPanel(new GridLayout(1, 6, 5, 0));
		tabPanel.setOpaque(false);
		String[] tabs = {"기억력", "언어능력", "집행기능", "시각능력", "계산능력", "집중력"};

		lineChartPanel = new LineChartPanel();

		for (String tab : tabs) {
			JButton btn = new JButton(tab);
			btn.setFont(new Font("맑은 고딕", Font.BOLD, 14));
			btn.setBackground(Color.WHITE);
			btn.addActionListener(e -> {
				currentCategory = tab;
				refreshLineChart(); 
			});
			tabPanel.add(btn);
		}
		leftPanel.add(tabPanel, BorderLayout.NORTH);
		leftPanel.add(lineChartPanel, BorderLayout.CENTER);

		JPanel rightPanel = new JPanel(new BorderLayout(0, 20));
		rightPanel.setOpaque(false);

		radarChartPanel = new RadarChartPanel(recentScores, pastScores, avgScoresRadar);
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
		card.add(contentPanel, BorderLayout.CENTER);

		// ====================================================================
		// 3. 하단 버튼
		// ====================================================================
		JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
		bottomPanel.setOpaque(false);
		bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

		nextBtn = new StyledButton("다음", new Color(46, 117, 89));
		StyledButton exportBtn = new StyledButton("내보내기", new Color(46, 117, 89));
		backBtn = new StyledButton("뒤로가기", new Color(100, 100, 100));

		nextBtn.addActionListener(e -> mainFrame.showScreen("FACILITY_STATS"));
		backBtn.addActionListener(e -> mainFrame.showScreen("DASHBOARD"));

		exportBtn.addActionListener(e -> {
			String targetName = checkIsAdmin() ? seniorComboBox.getSelectedItem().toString() : SessionContext.getInstance().getCurrentSeniorName();
			String cleanName = targetName.replace(" 님", "");
			String desktopPath = System.getProperty("user.home") + "/Desktop/";
			String fileName = desktopPath + cleanName + "_통계리포트.png";

			try {
				BufferedImage image = new BufferedImage(card.getWidth(), card.getHeight(), BufferedImage.TYPE_INT_RGB);
				Graphics2D g2 = image.createGraphics();
				card.paint(g2);
				ImageIO.write(image, "png", new File(fileName));
				JOptionPane.showMessageDialog(this, cleanName + " 님의 리포트가 바탕화면에 저장되었습니다!", "내보내기 완료", JOptionPane.INFORMATION_MESSAGE);
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "오류가 발생했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
			}
		});

		bottomPanel.add(nextBtn);
		bottomPanel.add(exportBtn);
		bottomPanel.add(backBtn);
		card.add(bottomPanel, BorderLayout.SOUTH);

		// 🌟 화면이 나타날 때마다 실행되는 스마트 리스너! (에러 완벽 방지)
		this.addComponentListener(new ComponentAdapter() {
			@Override
			public void componentShown(ComponentEvent e) {
				refreshOnShow();
			}
		});
	}

	// 🌟 세션 확인 및 화면 동적 세팅 (핵심 로직)
	private void refreshOnShow() {
		boolean isAdmin = checkIsAdmin();

		// 권한에 따라 콤보박스와 버튼들의 숨김/보임 처리
		seniorComboBox.setVisible(isAdmin);
		seniorNameLabel.setVisible(!isAdmin);
		nextBtn.setVisible(isAdmin);
		backBtn.setVisible(isAdmin);

		if (isAdmin) {
			Integer adminId = SessionContext.getInstance().getCurrentAdminId();
			if (adminId != null && adminId != -1) {
				service.MemberService memberService = new service.MemberService();
				List<model.Elder> activeElders = memberService.getActiveMembers(adminId);

				// 콤보박스 아이템 교체 중 이벤트가 중복 실행되지 않도록 잠시 끄기
				java.awt.event.ActionListener[] listeners = seniorComboBox.getActionListeners();
				for (java.awt.event.ActionListener al : listeners) seniorComboBox.removeActionListener(al);

				seniorComboBox.removeAllItems();
				for (model.Elder elder : activeElders) {
					seniorComboBox.addItem(new SeniorComboItem(elder.getSeniorId(), elder.getName()));
				}

				for (java.awt.event.ActionListener al : listeners) seniorComboBox.addActionListener(al);

				if (seniorComboBox.getItemCount() > 0) {
					SeniorComboItem firstItem = (SeniorComboItem) seniorComboBox.getItemAt(0);
					currentSeniorId = firstItem.id;
					loadStatsData(currentSeniorId, firstItem.name);
				}
			}
		} else {
			// 보호자 모드: 세션 정보로 즉시 그래프 로드
			int sessionSeniorId = SessionContext.getInstance().getCurrentSeniorId();
			String sessionSeniorName = SessionContext.getInstance().getCurrentSeniorName();

			if (sessionSeniorId != -1 && sessionSeniorName != null) {
				currentSeniorId = sessionSeniorId;
				seniorNameLabel.setText(sessionSeniorName + " 님");
				loadStatsData(currentSeniorId, sessionSeniorName);
			} else {
				// 예외 상황 시에만 경고창
				JOptionPane.showMessageDialog(this, "로그인 정보가 만료되었습니다. 다시 로그인해주세요.", "경고", JOptionPane.WARNING_MESSAGE);
				mainFrame.showScreen("ADMIN_LOGIN");
			}
		}
	}

	private boolean checkIsAdmin() {
		return "ADMIN".equals(SessionContext.getInstance().getRole());
	}

	private void refreshLineChart() {
		List<Integer> weekly = statsService.getWeeklyScoresByCategory(currentSeniorId, currentCategory);
		Integer adminId = SessionContext.getInstance().getCurrentAdminId();
		List<Integer> avgWeekly = statsService.getAdminWeeklyAverageByCategory(adminId != null ? adminId : 1, currentCategory);

		int periodIdx = (periodComboBox != null) ? periodComboBox.getSelectedIndex() : 3;
		int startIndex = 3 - periodIdx;

		List<Integer> displayScores = new ArrayList<>();
		List<Integer> displayAvgScores = new ArrayList<>();
		List<String> displayLabels = new ArrayList<>();
		String[] allLabels = {"4주 전", "3주 전", "2주 전", "1주 전", "이번 주"};

		for (int i = startIndex; i < 5; i++) {
			displayScores.add(weekly.get(i));
			displayAvgScores.add(avgWeekly.get(i)); 
			displayLabels.add(allLabels[i]);
		}
		lineChartPanel.setScores(displayScores, displayAvgScores, displayLabels); 
	}

	// ====================================================================
	// 하위 컴포넌트 클래스들 (그대로 유지)
	// ====================================================================
	class RadarChartPanel extends JPanel {
		private List<Integer> scores1; 
		private List<Integer> scores2; 
		private List<Integer> scores3; 
		private String pastLabel = "1달 전";
		private boolean showAverage = true; 

		public RadarChartPanel(List<Integer> scores1, List<Integer> scores2, List<Integer> scores3) {
			this.scores1 = scores1;
			this.scores2 = scores2;
			this.scores3 = scores3;
			setOpaque(false);
		}

		public void setScores(List<Integer> newScores1, List<Integer> newScores2, List<Integer> newScores3, String pastLabel) {
			this.scores1 = newScores1;
			this.scores2 = newScores2;
			this.scores3 = newScores3;
			this.pastLabel = pastLabel;
		}
		
		public void setShowAverage(boolean show) {
			this.showAverage = show;
			repaint();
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
			g2.setColor(COLOR_USER);
			g2.fillRoundRect(20 + fm.stringWidth("최근") + 10, 18, 40, 12, 10, 10);

			g2.setColor(Color.BLACK);
			g2.drawString(pastLabel, 20, 55);
			g2.setColor(COLOR_PAST);
			g2.fillRoundRect(20 + fm.stringWidth(pastLabel) + 10, 43, 40, 12, 10, 10);

			if (showAverage) {
				g2.setColor(Color.BLACK);
				g2.drawString("기관평균", 20, 80);
				g2.setColor(COLOR_AVG); 
				g2.fillRoundRect(20 + fm.stringWidth("기관평균") + 10, 68, 40, 12, 10, 10);
			}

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

			drawDataPolygonLine(g2, cx, cy, radius, sides, scores2, COLOR_PAST);
			
			if (showAverage) {
				drawDataPolygonLine(g2, cx, cy, radius, sides, scores3, COLOR_AVG); 
			}
			
			drawDataPolygonLine(g2, cx, cy, radius, sides, scores1, COLOR_USER);

			drawDataText(g2, cx, cy, radius, sides, scores2, COLOR_PAST, false, scores1, fm);
			drawDataText(g2, cx, cy, radius, sides, scores1, COLOR_USER, true, scores2, fm);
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

	class LineChartPanel extends JPanel {
		private List<Integer> scores = Arrays.asList(0, 0, 0, 0, 0); 
		private List<Integer> avgScores = Arrays.asList(0, 0, 0, 0, 0); 
		private List<String> labels = Arrays.asList("4주 전", "3주 전", "2주 전", "1주 전", "이번 주");
		private boolean showAverage = true; 

		public LineChartPanel() { setOpaque(false); }

		public void setScores(List<Integer> scores, List<Integer> avgScores, List<String> labels) {
			this.scores = scores;
			this.avgScores = avgScores;
			this.labels = labels;
			repaint();
		}
		
		public void setShowAverage(boolean show) {
			this.showAverage = show;
			repaint();
		}

		class ChartData {
			Path2D linePath;
			Path2D fillPath;
			List<Point> points = new ArrayList<>();
			List<Integer> validScores = new ArrayList<>();
			List<Integer> originalIndices = new ArrayList<>(); 
		}

		private ChartData buildChartData(List<Integer> dataList, int padding, int w, int h, int xGap) {
			ChartData data = new ChartData();
			for (int i = 0; i < dataList.size(); i++) {
				int x = padding + i * xGap;
				if (dataList.get(i) > 0) {
					int y = h - padding - (int) ((dataList.get(i) / 100.0) * (h - padding * 2));
					data.points.add(new Point(x, y));
					data.validScores.add(dataList.get(i));
					data.originalIndices.add(i); 
				}
			}

			if (data.points.size() > 1) {
				data.linePath = new Path2D.Double();
				data.linePath.moveTo(data.points.get(0).x, data.points.get(0).y);
				double tension = 0.15;

				for (int i = 0; i < data.points.size() - 1; i++) {
					Point p0 = (i == 0) ? data.points.get(i) : data.points.get(i - 1);
					Point p1 = data.points.get(i);
					Point p2 = data.points.get(i + 1);
					Point p3 = (i == data.points.size() - 2) ? data.points.get(i + 1) : data.points.get(i + 2);

					int ctrl1_x = (int) (p1.x + (p2.x - p0.x) * tension);
					int ctrl1_y = (int) (p1.y + (p2.y - p0.y) * tension);
					int ctrl2_x = (int) (p2.x - (p3.x - p1.x) * tension);
					int ctrl2_y = (int) (p2.y - (p3.y - p1.y) * tension);

					data.linePath.curveTo(ctrl1_x, ctrl1_y, ctrl2_x, ctrl2_y, p2.x, p2.y);
				}

				data.fillPath = new Path2D.Double(data.linePath);
				data.fillPath.lineTo(data.points.get(data.points.size() - 1).x, h - padding);
				data.fillPath.lineTo(data.points.get(0).x, h - padding);
				data.fillPath.closePath();
			}
			return data;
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

			for (int i = 0; i < scores.size(); i++) {
				int x = padding + i * xGap;
				g2.setColor(Color.BLACK);
				String xLabel = labels.get(i);
				g2.drawString(xLabel, x - 18, h - padding + 20);
			}

			g2.setFont(new Font("맑은 고딕", Font.BOLD, 12));
			
			if (showAverage) {
				g2.setColor(COLOR_AVG);
				g2.fillOval(w - padding - 100, padding - 30, 10, 10);
				g2.setColor(Color.GRAY);
				g2.drawString("기관 평균", w - padding - 85, padding - 20);
			}

			g2.setColor(COLOR_USER);
			g2.fillOval(w - padding - 30, padding - 30, 10, 10);
			g2.setColor(Color.GRAY);
			g2.drawString("개인", w - padding - 15, padding - 20);

			ChartData avgData = buildChartData(avgScores, padding, w, h, xGap);
			ChartData userData = buildChartData(scores, padding, w, h, xGap);

			if (showAverage && avgData.fillPath != null) {
				g2.setColor(new Color(46, 117, 89, 35)); 
				g2.fill(avgData.fillPath);
			}
			
			if (userData.fillPath != null) {
				g2.setColor(new Color(0, 168, 252, 35)); 
				g2.fill(userData.fillPath);
			}

			if (showAverage && avgData.linePath != null) {
				g2.setColor(COLOR_AVG);
				g2.setStroke(new BasicStroke(3f));
				g2.draw(avgData.linePath);
			}
			
			if (userData.linePath != null) {
				g2.setColor(COLOR_USER);
				g2.setStroke(new BasicStroke(3f));
				g2.draw(userData.linePath);
			}

			if (showAverage) {
				drawPointsAndText(g2, avgData, COLOR_AVG, false, avgScores, scores, true);
			}
			
			drawPointsAndText(g2, userData, COLOR_USER, true, scores, avgScores, showAverage);
		}

		private void drawPointsAndText(Graphics2D g2, ChartData data, Color color, boolean isUser, List<Integer> myScores, List<Integer> otherScores, boolean compareScores) {
			FontMetrics fm = g2.getFontMetrics(new Font("맑은 고딕", Font.BOLD, 13));
			g2.setFont(new Font("맑은 고딕", Font.BOLD, 13));

			for (int i = 0; i < data.points.size(); i++) {
				Point p = data.points.get(i);
				int score = data.validScores.get(i);
				
				String scoreText = String.valueOf(score);
				int textWidth = fm.stringWidth(scoreText);

				g2.setColor(Color.WHITE);
				g2.fillOval(p.x - 7, p.y - 7, 14, 14);
				g2.setColor(color);
				g2.setStroke(new BasicStroke(2.5f));
				g2.drawOval(p.x - 7, p.y - 7, 14, 14);

				boolean textAbove = true;

				if (compareScores) {
					int originalIdx = data.originalIndices.get(i);
					int otherScore = otherScores.get(originalIdx);
					
					if (score < otherScore) {
						textAbove = false;
					} else if (score == otherScore) {
						if (!isUser) {
							textAbove = false;
						}
					}
				}

				if (isUser) {
					g2.setColor(new Color(0, 130, 220)); 
				} else {
					g2.setColor(new Color(35, 90, 65));
				}

				if (textAbove) {
					g2.drawString(scoreText, p.x - (textWidth / 2), p.y - 12);
				} else {
					g2.drawString(scoreText, p.x - (textWidth / 2), p.y + 24);
				}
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

		public void setBgColor(Color color) {
			this.bgColor = color;
			repaint();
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
		List<Integer> newAvgScores = new ArrayList<>(); 

		int periodIdx = (periodComboBox != null) ? periodComboBox.getSelectedIndex() : 3;
		int targetPastIndex = 3 - periodIdx;
		
		Integer adminId = SessionContext.getInstance().getCurrentAdminId(); 
		int safeAdminId = (adminId != null) ? adminId : 1;

		String rawSelected = (periodComboBox != null) ? (String) periodComboBox.getSelectedItem() : "1달 전과 비교";
		String cleanPastLabel = rawSelected.split("과")[0].trim();

		for (String category : categories) {
			List<Integer> weekly = statsService.getWeeklyScoresByCategory(seniorId, category);
			List<Integer> avgWeekly = statsService.getAdminWeeklyAverageByCategory(safeAdminId, category);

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

			int avgRecent = 0;
			for (int i = 4; i >= 0; i--) {
				if (avgWeekly.get(i) > 0) {
					avgRecent = avgWeekly.get(i);
					break;
				}
			}

			newRecentScores.add(recent);
			newPastScores.add(past);
			newAvgScores.add(avgRecent); 
		}
		
		this.recentScores = newRecentScores;
		this.pastScores = newPastScores;
		this.avgScoresRadar = newAvgScores;

		List<Integer> radarRecent = new ArrayList<>();
		List<Integer> radarPast = new ArrayList<>();
		List<Integer> radarAvg = new ArrayList<>(); 
		for (int i = 0; i < 6; i++) {
			radarRecent.add(Math.max(20, newRecentScores.get(i)));
			radarPast.add(Math.max(20, newPastScores.get(i)));
			radarAvg.add(Math.max(20, newAvgScores.get(i))); 
		}
		
		radarChartPanel.setScores(radarRecent, radarPast, radarAvg, cleanPastLabel);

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
					statusColor = new Color(50, 225, 255);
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

		refreshLineChart(); 
		revalidate();
		repaint();
	}
}