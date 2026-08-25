package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;
import java.util.List;

public class PersonalStatsPanel extends JPanel {
    private MainFrame mainFrame;
    private JComboBox<String> seniorComboBox;
    private JLabel seniorNameLabel;
    
    // 임시 데이터 (나중에 DB에서 가져온 데이터로 교체하세요!)
    private List<Integer> recentScores = Arrays.asList(68, 89, 61, 53, 45, 71);
    private List<Integer> pastScores = Arrays.asList(50, 70, 55, 60, 40, 60);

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

        // 🌟 현재 로그인한 유저가 관리자인지 확인 (세션 컨텍스트 활용)
        boolean isAdmin = checkIsAdmin(); 

        if (isAdmin) {
            // 관리자일 경우: 전체 어르신 목록을 드롭다운으로 제공
            String[] seniors = {"이순자 님", "김영수 님", "박할머니 님"}; // DB에서 목록 조회
            seniorComboBox = new JComboBox<>(seniors);
            seniorComboBox.setFont(new Font("맑은 고딕", Font.BOLD, 28));
            seniorComboBox.addActionListener(e -> {
                String selected = (String) seniorComboBox.getSelectedItem();
                loadStatsData(selected); // 선택된 어르신 데이터 새로고침
            });
            headerPanel.add(seniorComboBox);
        } else {
            // 일반 어르신/보호자일 경우: 본인 이름만 텍스트로 표시
            String currentName = "이순자 님"; // DB에서 세션 이름 가져오기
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
        
        // 탭 버튼 영역 (기억력, 언어능력 등)
        JPanel tabPanel = new JPanel(new GridLayout(1, 6, 5, 0));
        tabPanel.setOpaque(false);
        String[] tabs = {"기억력", "언어능력", "집행기능", "시각능력", "계산능력", "집중력"};
        for (String tab : tabs) {
            JButton btn = new JButton(tab);
            btn.setFont(new Font("맑은 고딕", Font.BOLD, 14));
            btn.setBackground(Color.WHITE);
            tabPanel.add(btn);
        }
        leftPanel.add(tabPanel, BorderLayout.NORTH);
        
        // 🌟 커스텀 꺾은선 그래프 추가
        leftPanel.add(new LineChartPanel(), BorderLayout.CENTER);

        // --- 우측 패널 (레이더 차트 + 점수 표) ---
        JPanel rightPanel = new JPanel(new BorderLayout(0, 20));
        rightPanel.setOpaque(false);

        // 🌟 커스텀 레이더 차트 추가
        JPanel radarCard = new ThemeManager.RoundedPanel(Color.WHITE, Color.LIGHT_GRAY, 2, ThemeManager.ARC_LARGE);
        radarCard.setLayout(new BorderLayout());
        radarCard.add(new RadarChartPanel(recentScores, pastScores), BorderLayout.CENTER);
        
        // 점수 표 영역 (하단)
        JPanel scoreTableCard = new ThemeManager.RoundedPanel(Color.WHITE, Color.LIGHT_GRAY, 2, ThemeManager.ARC_LARGE);
        scoreTableCard.setPreferredSize(new Dimension(0, 150));
        // TODO: 기획안의 68, 89 등 숫자와 상태 텍스트를 GridLayout으로 배치하세요!
        
        rightPanel.add(radarCard, BorderLayout.CENTER);
        rightPanel.add(scoreTableCard, BorderLayout.SOUTH);

        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);
        add(contentPanel, BorderLayout.CENTER);

        // =========================================================
        // 3. 하단 버튼 (내보내기, 돌아가기)
        // =========================================================
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setOpaque(false);
        
        JButton exportBtn = new JButton("내보내기");
        JButton backBtn = new JButton("돌아가기");
        backBtn.addActionListener(e -> mainFrame.showScreen("MAIN_MENU")); // 이전 화면으로
        
        bottomPanel.add(exportBtn);
        bottomPanel.add(backBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // 세션 정보 확인 (관리자인지?)
    private boolean checkIsAdmin() {
        // 실제 SessionContext 로직으로 교체하세요!
        // return SessionContext.getInstance().getCurrentRole().equals("ADMIN");
        return true; // 테스트용: true면 콤보박스, false면 일반 라벨이 뜹니다.
    }

    // 선택된 어르신의 데이터를 DB에서 다시 불러오는 메서드
    private void loadStatsData(String seniorName) {
        System.out.println(seniorName + "의 통계 데이터를 DB에서 불러옵니다...");
        // TODO: DB 조회 후 그래프 갱신 로직 (repaint 등)
    }

    // =========================================================
    // 🎨 [커스텀] 육각형 레이더 차트 (순수 Graphics2D 렌더링)
    // =========================================================
    class RadarChartPanel extends JPanel {
        private List<Integer> scores1; // 최근
        private List<Integer> scores2; // 한달 전

        public RadarChartPanel(List<Integer> scores1, List<Integer> scores2) {
            this.scores1 = scores1;
            this.scores2 = scores2;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cx = getWidth() / 2;
            int cy = getHeight() / 2 + 10;
            int radius = Math.min(cx, cy) - 40;
            int sides = 6; // 육각형 (6개 지표)

            // 1. 배경 거미줄 (회색 선) 그리기
            g2.setColor(new Color(220, 220, 220));
            for (int step = 1; step <= 5; step++) {
                double r = radius * (step / 5.0);
                drawPolygon(g2, cx, cy, r, sides);
            }
            
            // 중심에서 뻗어나가는 선
            for (int i = 0; i < sides; i++) {
                double angle = Math.PI * 2 * i / sides - Math.PI / 2;
                g2.drawLine(cx, cy, cx + (int)(radius * Math.cos(angle)), cy + (int)(radius * Math.sin(angle)));
            }

            // 2. 과거 데이터 (빨간색 선)
            g2.setColor(Color.RED);
            g2.setStroke(new BasicStroke(2f));
            drawDataPolygon(g2, cx, cy, radius, sides, scores2);

            // 3. 최근 데이터 (파란색 선)
            g2.setColor(Color.BLUE);
            g2.setStroke(new BasicStroke(2f));
            drawDataPolygon(g2, cx, cy, radius, sides, scores1);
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

        private void drawDataPolygon(Graphics2D g2, int cx, int cy, double maxR, int sides, List<Integer> scores) {
            int[] xPoints = new int[sides];
            int[] yPoints = new int[sides];
            for (int i = 0; i < sides; i++) {
                double angle = Math.PI * 2 * i / sides - Math.PI / 2;
                double r = maxR * (scores.get(i) / 100.0); // 100점 만점 기준 비율
                xPoints[i] = cx + (int) (r * Math.cos(angle));
                yPoints[i] = cy + (int) (r * Math.sin(angle));
            }
            g2.drawPolygon(xPoints, yPoints, sides);
        }
    }

    // =========================================================
    // 🎨 [커스텀] 꺾은선 그래프 (뼈대)
    // =========================================================
    class LineChartPanel extends JPanel {
        public LineChartPanel() { setOpaque(false); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padding = 40;
            int w = getWidth();
            int h = getHeight();

            // X축, Y축 그리기
            g2.setColor(Color.BLACK);
            g2.drawLine(padding, h - padding, w - padding, h - padding); // X축
            g2.drawLine(padding, padding, padding, h - padding); // Y축

            // TODO: List에 저장된 주차별 점수 데이터를 바탕으로 선을 이어주는 로직을 추가하세요!
            // (좌표 계산 로직은 레이더 차트의 비율 계산 방식을 참고하시면 됩니다.)
        }
    }
}