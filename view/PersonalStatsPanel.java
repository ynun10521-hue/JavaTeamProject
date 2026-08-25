package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.awt.geom.Path2D;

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

	// 🌟 레이더 차트를 밖에서도 조종할 수 있게 전역 변수로 승격!
	private RadarChartPanel radarChartPanel;

	public PersonalStatsPanel(MainFrame mainFrame) {
		this.mainFrame = mainFrame;
		setLayout(new BorderLayout(20, 20));
		setBackground(ThemeManager.CREAM_BG);
		setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

		// =========================================================
		// 1. 상단 헤더: 이름 표시 또는 관리자용 콤보박스
		// =========================================================
		JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		headerPanel.setOpaque(false);

		boolean isAdmin = checkIsAdmin();

		// DB에서 활성화된 시니어 목록 가져오기 (세션의 adminId를 넣어야 하지만 일단 1로 테스트)
		service.MemberService memberService = new service.MemberService();
		List<model.Elder> activeElders = memberService.getActiveMembers(1);

		if (isAdmin) {
			seniorComboBox = new JComboBox<>();
			seniorComboBox.setFont(new Font("맑은 고딕", Font.BOLD, 24));
			seniorComboBox.setBackground(Color.WHITE);
			seniorComboBox.setFocusable(false);
			seniorComboBox.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true),
					BorderFactory.createEmptyBorder(5, 10, 5, 10)));

			// DB에서 가져온 목록을 콤보박스에 차곡차곡 넣기
			for (model.Elder elder : activeElders) {
				seniorComboBox.addItem(new SeniorComboItem(elder.getSeniorId(), elder.getName()));
			}

			// 시니어 선택 시 작동할 기능
			seniorComboBox.addActionListener(e -> {
				SeniorComboItem selected = (SeniorComboItem) seniorComboBox.getSelectedItem();
				if (selected != null) {
					currentSeniorId = selected.id; // 현재 ID 갱신!
					loadStatsData(selected.id, selected.name); // 데이터 새로고침!
				}
			});
			headerPanel.add(seniorComboBox);
		} else {
			String currentName = "이순자 님";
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

		// --- 좌측 패널 (영역 탭 + 꺾은선 그래프) ---
		JPanel leftPanel = new ThemeManager.RoundedPanel(Color.WHITE, Color.LIGHT_GRAY, 2, ThemeManager.ARC_LARGE);
		leftPanel.setLayout(new BorderLayout());
		leftPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		JPanel tabPanel = new JPanel(new GridLayout(1, 6, 5, 0));
		tabPanel.setOpaque(false);
		String[] tabs = { "기억력", "언어능력", "집행기능", "시각능력", "계산능력", "집중력" };

		LineChartPanel lineChartPanel = new LineChartPanel();

		for (String tab : tabs) {
			JButton btn = new JButton(tab);
			btn.setFont(new Font("맑은 고딕", Font.BOLD, 14));
			btn.setBackground(Color.WHITE);

			btn.addActionListener(e -> {
				int gameId = getGameIdByCategory(tab);
				List<Integer> newWeeklyScores = fetchWeeklyScores(currentSeniorId, gameId);
				lineChartPanel.setScores(newWeeklyScores);
			});
			tabPanel.add(btn);
		}
		leftPanel.add(tabPanel, BorderLayout.NORTH);
		leftPanel.add(lineChartPanel, BorderLayout.CENTER);

		// --- 우측 패널 (레이더 차트 + 점수 표) ---
		JPanel rightPanel = new JPanel(new BorderLayout(0, 20));
		rightPanel.setOpaque(false);

		// 새로 만들지 않고 전역 변수에 생성하여 쏙 넣기!
		radarChartPanel = new RadarChartPanel(recentScores, pastScores);
		JPanel radarCard = new ThemeManager.RoundedPanel(Color.WHITE, Color.LIGHT_GRAY, 2, ThemeManager.ARC_LARGE);
		radarCard.setLayout(new BorderLayout());
		radarCard.add(radarChartPanel, BorderLayout.CENTER);

		// 점수 표 영역 세팅
		JPanel scoreTableCard = new ThemeManager.RoundedPanel(Color.WHITE, Color.LIGHT_GRAY, 2, ThemeManager.ARC_LARGE);
		scoreTableCard.setPreferredSize(new Dimension(0, 150));
		scoreTableCard.setLayout(new BorderLayout());
		scoreTableCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

		JPanel tableGrid = new JPanel(new GridLayout(3, 6, 5, 5));
		tableGrid.setOpaque(false);

		// 1열: 카테고리 이름
		for (String header : categories) {
			JLabel lbl = new JLabel(header, SwingConstants.CENTER);
			lbl.setFont(new Font("맑은 고딕", Font.BOLD, 15));
			lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
			tableGrid.add(lbl);
		}

		// 2열 & 3열: 처음엔 0점 세팅 (나중에 loadStatsData가 글자를 바꿔줌!)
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
		// 3. 하단 버튼 (내보내기, 돌아가기)
		// =========================================================
		JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
		bottomPanel.setOpaque(false);
		bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

		StyledButton exportBtn = new StyledButton("내보내기", new Color(46, 117, 89));
		StyledButton backBtn = new StyledButton("돌아가기", new Color(100, 100, 100));

		exportBtn.addActionListener(e -> {
			String target = isAdmin ? seniorComboBox.getSelectedItem().toString() : "이순자 님";
			JOptionPane.showMessageDialog(this, target + "의 통계 리포트가 PDF로 내보내기 되었습니다!", "내보내기 완료",
					JOptionPane.INFORMATION_MESSAGE);
		});

		backBtn.addActionListener(e -> {
			mainFrame.showScreen("DASHBOARD"); // 화면 전환 이름 맞는지 체크!
		});

		bottomPanel.add(exportBtn);
		bottomPanel.add(backBtn);
		add(bottomPanel, BorderLayout.SOUTH);
	}

	// 세션 정보 확인 (관리자인지?)
	private boolean checkIsAdmin() {
		return true; // 테스트용: true면 콤보박스, false면 일반 라벨이 뜹니다.
	}

	// 카테고리별로 DB(play_record)에서 평균 점수를 뽑아오는 핵심 쿼리!
	private int fetchScoreFromDB(int seniorId, String category, String period) {
		int gameId = -1;

		switch (category) {
		case "기억력":
			gameId = 3;
			break;
		case "언어능력":
			gameId = 4;
			break;
		case "시각능력":
			gameId = 1;
			break;
		case "집중력":
			gameId = 2;
			break;
		case "집행기능":
			gameId = 5;
			break;
		case "계산능력":
			gameId = 6;
			break;
		default:
			return 0;
		}

		String dateCondition = "";
		if (period.equals("RECENT")) {
			dateCondition = "AND played_at >= DATE_SUB(NOW(), INTERVAL 1 MONTH)";
		} else {
			dateCondition = "AND played_at >= DATE_SUB(NOW(), INTERVAL 2 MONTH) AND played_at < DATE_SUB(NOW(), INTERVAL 1 MONTH)";
		}

		String sql = "SELECT AVG(converted_score) AS avg_score FROM play_record WHERE senior_id = ? AND game_id = ? AND is_valid = 1 "
				+ dateCondition;

		try (java.sql.Connection conn = dao.DBUtil.getConnection();
				java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, seniorId);
			pstmt.setInt(2, gameId);

			try (java.sql.ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					int avg = rs.getInt("avg_score");
					return avg; // 🌟 데이터가 없으면 깔끔하게 0점 반환!
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return 0;
	}

	// =========================================================
	// 🎨 [커스텀] 육각형 레이더 차트 (순수 Graphics2D 렌더링)
	// =========================================================
	class RadarChartPanel extends JPanel {
		private List<Integer> scores1; // 최근 (파란색)
		private List<Integer> scores2; // 과거 (빨간색)

		public RadarChartPanel(List<Integer> scores1, List<Integer> scores2) {
			this.scores1 = scores1;
			this.scores2 = scores2;
			setOpaque(false);
		}

		// 🌟 새로운 점수를 받아오는 입구 뚫어주기!
		public void setScores(List<Integer> newScores1, List<Integer> newScores2) {
			this.scores1 = newScores1;
			this.scores2 = newScores2;
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g;
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			int cx = getWidth() / 2;
			int cy = getHeight() / 2;
			int radius = Math.min(cx, cy) - 60;
			int sides = 6;

			// 1. 배경 거미줄 (회색 선) 그리기
			g2.setColor(new Color(220, 220, 220));
			for (int step = 1; step <= 5; step++) {
				double r = radius * (step / 5.0);
				drawPolygon(g2, cx, cy, r, sides);
			}

			// 2. 중심에서 뻗어나가는 선
			for (int i = 0; i < sides; i++) {
				double angle = Math.PI * 2 * i / sides - Math.PI / 2;
				g2.drawLine(cx, cy, cx + (int) (radius * Math.cos(angle)), cy + (int) (radius * Math.sin(angle)));
			}

			// 3. 바깥쪽 카테고리 텍스트 그리기
			g2.setColor(Color.BLACK);
			g2.setFont(new Font("맑은 고딕", Font.BOLD, 14));
			FontMetrics fm = g2.getFontMetrics();

			for (int i = 0; i < sides; i++) {
				double angle = Math.PI * 2 * i / sides - Math.PI / 2;
				int tx = cx + (int) ((radius + 25) * Math.cos(angle));
				int ty = cy + (int) ((radius + 25) * Math.sin(angle));

				String text = categories[i];
				int textWidth = fm.stringWidth(text);
				g2.drawString(text, tx - textWidth / 2, ty + fm.getAscent() / 4);
			}

			// 4. '선'부터 무조건 먼저 전부 다 그리기! (배경으로 깔림)
			drawDataPolygonLine(g2, cx, cy, radius, sides, scores2, Color.RED);
			drawDataPolygonLine(g2, cx, cy, radius, sides, scores1, Color.BLUE);

			// 5. '점수 글자'는 맨 마지막에 최상단에 그리기!
			drawDataText(g2, cx, cy, radius, sides, scores2, Color.RED, false, scores1);
			drawDataText(g2, cx, cy, radius, sides, scores1, Color.BLUE, true, scores2);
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

		private void drawDataPolygonLine(Graphics2D g2, int cx, int cy, double maxR, int sides, List<Integer> scores,
				Color color) {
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
				Color color, boolean isRecent, List<Integer> otherScores) {
			g2.setFont(new Font("맑은 고딕", Font.BOLD, 13));
			FontMetrics fm = g2.getFontMetrics();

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

	// 탭을 누를 때마다 해당 게임의 주차별 데이터를 불러오는 핵심 메서드!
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
		case "기억력":
			return 1;
		case "언어능력":
			return 2;
		case "시각능력":
			return 3;
		case "집중력":
			return 4;
		case "집행기능":
			return 5;
		case "계산능력":
			return 6;
		default:
			return 1;
		}
	}

	// =========================================================
    // 🎨 [커스텀] 꺾은선 그래프 (데이터 없는 구간 스킵 & 부드러운 곡선)
    // =========================================================
    class LineChartPanel extends JPanel {
        private List<Integer> scores = Arrays.asList(0, 0, 0, 0, 0); 

        public LineChartPanel() {
            setOpaque(false);
        }

        public void setScores(List<Integer> scores) {
            this.scores = scores;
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

            // 1. 배경 가이드선
            g2.setColor(new Color(220, 220, 220));
            g2.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
            for (int i = 0; i <= 5; i++) {
                int y = h - padding - (i * (h - padding * 2) / 5);
                g2.drawLine(padding, y, w - padding, y); 
                g2.setColor(Color.GRAY);
                g2.drawString(String.valueOf(i * 20), padding - 30, y + 4); 
                g2.setColor(new Color(220, 220, 220));
            }

            // 2. X축, Y축 선
            g2.setColor(Color.BLACK);
            g2.drawLine(padding, h - padding, w - padding, h - padding); 
            g2.drawLine(padding, padding, padding, h - padding); 

            int xGap = (w - padding * 2) / (scores.size() - 1);
            
            // 🌟 3. 유효한 데이터(0점 초과)만 따로 걸러내서 저장!
            List<Point> validPoints = new ArrayList<>();
            List<Integer> validScores = new ArrayList<>();
            
            for (int i = 0; i < scores.size(); i++) {
                int x = padding + i * xGap;
                
                // X축 하단 텍스트는 데이터 유무 상관없이 모두 그려줌
                g2.setColor(Color.BLACK);
                String xLabel = (4 - i == 0) ? "이번 주" : (4 - i) + "주 전";
                g2.drawString(xLabel, x - 18, h - padding + 20);
                
                if (scores.get(i) > 0) {
                    int y = h - padding - (int) ((scores.get(i) / 100.0) * (h - padding * 2));
                    validPoints.add(new Point(x, y));
                    validScores.add(scores.get(i));
                }
            }

         // 4. 데이터의 흐름(기울기)을 계산해서 자연스럽게 이어주는 스플라인 곡선 알고리즘!
            if (validPoints.size() > 1) {
                Path2D path = new Path2D.Double();
                path.moveTo(validPoints.get(0).x, validPoints.get(0).y);

                // 💡 곡선의 휘어짐 정도를 튜닝하는 값! 
                // (0.0 = 완전 뾰족한 직선, 0.15 = 빨간 선 느낌의 부드러운 직선, 0.5 = 많이 휨)
                double tension = 0.15; 

                for (int i = 0; i < validPoints.size() - 1; i++) {
                    Point p0 = (i == 0) ? validPoints.get(i) : validPoints.get(i - 1);
                    Point p1 = validPoints.get(i);
                    Point p2 = validPoints.get(i + 1);
                    Point p3 = (i == validPoints.size() - 2) ? validPoints.get(i + 1) : validPoints.get(i + 2);

                    // 앞뒤 데이터의 좌표 차이를 이용해 제어점(Control Point) 동적 계산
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

            // 5. 유효한 데이터 위치에만 동그라미 점 찍기 & 점수 텍스트 표시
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

	// =========================================================
	// 🎨 [커스텀] 세련된 둥근 버튼
	// =========================================================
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

	// =========================================================
	// 🎨 [커스텀] 콤보박스용 시니어 데이터 보따리
	// =========================================================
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

	// 데이터를 새로고침하고 화면의 라벨과 레이더 차트를 전부 싹 업데이트 해주는 궁극의 메서드
	private void loadStatsData(int seniorId, String seniorName) {
		System.out.println(seniorName + "(" + seniorId + ")님의 통계 데이터를 갱신합니다!");

		List<Integer> newRecentScores = new ArrayList<>();
		List<Integer> newPastScores = new ArrayList<>();

		for (String category : categories) {
			newRecentScores.add(fetchScoreFromDB(seniorId, category, "RECENT"));
			newPastScores.add(fetchScoreFromDB(seniorId, category, "PAST"));
		}

		this.recentScores = newRecentScores;
		this.pastScores = newPastScores;

		radarChartPanel.setScores(newRecentScores, newPastScores);

		// 하단 표 숫자와 상태 텍스트 실시간으로 갈아끼우기!
		for (int i = 0; i < 6; i++) {
			int score = newRecentScores.get(i);

			// 💡 데이터가 없어서 0점일 경우 예외 처리
			if (score == 0) {
				scoreLabels[i].setText("-");
				statusLabels[i].setText("-");
				statusLabels[i].setForeground(Color.GRAY);
			} else {
				scoreLabels[i].setText(String.valueOf(score));
				String status = "주의";
				Color statusColor = Color.RED;

				if (score >= 80) {
					status = "좋음";
					statusColor = new Color(46, 117, 89);
				} else if (score >= 60) {
					status = "양호";
					statusColor = Color.BLACK;
				}

				statusLabels[i].setText(status);
				statusLabels[i].setForeground(statusColor);
			}
		}

		revalidate();
		repaint();
	}
}