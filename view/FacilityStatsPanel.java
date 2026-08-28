package view;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class FacilityStatsPanel extends JPanel {
    private MainFrame mainFrame;
    private int adminId;

    private final service.StatsService statsService = new service.StatsService();
    private final service.MemberService memberService = new service.MemberService();

    // 상단 요약 카드 라벨들
    private JLabel totalMembersLabel;
    private JLabel noRecordMembersLabel;
    private JLabel lowestScoreMemberLabel;
    private JLabel weakestCategoryLabel;

    // 테이블 모델 및 컴포넌트
    private JTable memberStatsTable;
    private MemberStatsTableModel tableModel;
    private JComboBox<String> filterComboBox;

    // 통일된 테마 색상 정의 (PersonalStatsPanel과 동일)
    private final Color COLOR_PRIMARY = new Color(46, 117, 89); // 시그니처 초록색
    private final Color COLOR_WARN = new Color(237, 0, 0);     // 경고/주의 색상
    private final Color COLOR_USER = new Color(0, 168, 252);

    private int currentAdminId() {
        Integer id = SessionContext.getInstance().getCurrentAdminId();
        if (id == null) {
            System.err.println("[WARNING] 로그인된 관리자 ID가 없습니다!");
            return -1;
        }
        return id;
    }

    public FacilityStatsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 전체를 감싸는 메인 카드 (Cream BG)
        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BorderLayout(20, 20));
        card.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        add(card, BorderLayout.CENTER);

        // ====================================================================
        // 1. 상단 헤더 (타이틀 및 필터 콤보박스)
        // ====================================================================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JLabel titleLabel = new JLabel("기관 통합 통계 및 현황 관리");
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 24));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        card.add(headerPanel, BorderLayout.NORTH);

        // ====================================================================
        // 2. 메인 콘텐츠 영역 (상단 요약 카드 4개 + 하단 상세 테이블)
        // ====================================================================
        JPanel contentPanel = new JPanel(new BorderLayout(0, 20));
        contentPanel.setOpaque(false);

        // --- 2-1. 상단 요약 지표 카드 4개 (GridLayout) ---
        JPanel summaryGrid = new JPanel(new GridLayout(1, 4 , 15, 0));
        summaryGrid.setOpaque(false);
        summaryGrid.setPreferredSize(new Dimension(0, 110));

        totalMembersLabel = createSummaryCard(summaryGrid, "소속 전체 어르신", "- 명", COLOR_PRIMARY);
        noRecordMembersLabel = createSummaryCard(summaryGrid, "미플레이 회원", "- 명", COLOR_WARN);
        lowestScoreMemberLabel = createSummaryCard(summaryGrid, "집중 관리 대상", "-", new Color(200, 100, 0));
        weakestCategoryLabel = createSummaryCard(summaryGrid, "기관 최약체 영역", "-", new Color(150, 50, 150));

        contentPanel.add(summaryGrid, BorderLayout.NORTH);

        // --- 2-2. 하단 상세 데이터 테이블 패널 ---
        JPanel tableCard = new ThemeManager.RoundedPanel(Color.WHITE, Color.LIGHT_GRAY, 2, ThemeManager.ARC_LARGE);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] columnNames = {"회원 번호", "이름", "최근 활동일", "평균 점수", "상태 / 특징"};
        tableModel = new MemberStatsTableModel(columnNames);
        memberStatsTable = new JTable(tableModel);
        memberStatsTable.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        memberStatsTable.getTableHeader().setFont(new Font("맑은 고딕", Font.BOLD, 15));
        memberStatsTable.setRowHeight(35);
        memberStatsTable.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(memberStatsTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        contentPanel.add(tableCard, BorderLayout.CENTER);
        card.add(contentPanel, BorderLayout.CENTER);

        // ====================================================================
        // 3. 하단 버튼 영역 (뒤로가기 및 새로고침)
        // ====================================================================
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        StyledButton refreshBtn = new StyledButton("새로고침", COLOR_PRIMARY);
        StyledButton backBtn = new StyledButton("뒤로가기", new Color(100, 100, 100));

        refreshBtn.addActionListener(e -> {
            loadFacilityStatsData();
            JOptionPane.showMessageDialog(this, "기관 통계 데이터가 갱신되었습니다.", "완료", JOptionPane.INFORMATION_MESSAGE);
        });

        backBtn.addActionListener(e -> mainFrame.showScreen("DASHBOARD"));

        bottomPanel.add(refreshBtn);
        bottomPanel.add(backBtn);
        card.add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * 상단 요약 카드 생성 헬퍼 메서드
     */
    private JLabel createSummaryCard(JPanel parent, String title, String initialValue, Color accentColor) {
        JPanel card = new ThemeManager.RoundedPanel(Color.WHITE, Color.LIGHT_GRAY, 1, ThemeManager.ARC_MID);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("맑은 고딕", Font.BOLD, 13));
        titleLbl.setForeground(Color.GRAY);
        card.add(titleLbl, BorderLayout.NORTH);

        JLabel valLbl = new JLabel(initialValue, SwingConstants.CENTER);
        valLbl.setFont(new Font("맑은 고딕", Font.BOLD, 22));
        valLbl.setForeground(accentColor);
        card.add(valLbl, BorderLayout.CENTER);

        parent.add(card);
        return valLbl;
    }

    /**
     * 데이터 로드 및 통계 계산 메인 메서드
     */
    private void loadFacilityStatsData() {
        this.adminId = currentAdminId();
        if (this.adminId == -1) return;

        List<model.Elder> activeElders = memberService.getActiveMembers(this.adminId);
        int totalMembers = activeElders.size();
        int noRecordCount = 0;

        String lowestMemberName = "없음";
        int lowestMemberScore = 999;

        String[] categories = {"기억력", "집중력", "시각능력", "언어능력", "집행기능", "계산능력"};
        int[] categorySum = new int[6];
        int[] categoryCount = new int[6];

        tableModel.setRowCount(0); // 테이블 초기화

        for (model.Elder elder : activeElders) {
            int seniorId = elder.getSeniorId();
            List<Integer> recentScores = new ArrayList<>();
            boolean hasRecord = false;
            int totalScoreSum = 0;
            int validCount = 0;

            for (int i = 0; i < categories.length; i++) {
                List<Integer> weekly = statsService.getWeeklyScoresByCategory(seniorId, categories[i]);
                // 최신 주차(인덱스 4) 점수 확인
                int score = (weekly != null && !weekly.isEmpty()) ? weekly.get(4) : 0;
                recentScores.add(score);

                if (score > 0) {
                    hasRecord = true;
                    totalScoreSum += score;
                    validCount++;
                    categorySum[i] += score;
                    categoryCount[i]++;
                }
            }

            double avgScore = (validCount > 0) ? (double) totalScoreSum / validCount : 0.0;

            if (!hasRecord) {
                noRecordCount++;
            } else {
                if (avgScore < lowestMemberScore) {
                    lowestMemberScore = (int) avgScore;
                    lowestMemberName = elder.getName();
                }
            }

            // 테이블 행 추가 (회원번호, 이름, 최근활동일(예시), 평균점수, 상태)
            String status = hasRecord ? (avgScore >= 70 ? "양호" : "관심 필요") : "기록 없음 (미플레이)";
            if (hasRecord) {
                tableModel.addRow(new Object[]{
                        String.valueOf(seniorId),
                        elder.getName() + " 님",
                        "이번 주",
                        String.format("%.1f점", avgScore),
                        status,
                        "상세보기"
                });
            } else {
                tableModel.addRow(new Object[]{
                        String.valueOf(seniorId),
                        elder.getName() + " 님",
                        "-",
                        "0점",
                        status,
                        "알림 발송"
                });
            }
        }

        // 기관 최약체 영역 계산
        String weakestCategory = "분석 불가";
        double lowestCategoryAvg = 999.0;
        for (int i = 0; i < categories.length; i++) {
            if (categoryCount[i] > 0) {
                double catAvg = (double) categorySum[i] / categoryCount[i];
                if (catAvg < lowestCategoryAvg) {
                    lowestCategoryAvg = catAvg;
                    weakestCategory = categories[i] + String.format(" (%.1f점)", catAvg);
                }
            }
        }

        // 상단 카드 레이블 갱신
        totalMembersLabel.setText(totalMembers + " 명");
        noRecordMembersLabel.setText(noRecordCount + " 명");
        lowestScoreMemberLabel.setText(lowestMemberName.equals("없음") ? "없음" : lowestMemberName + " (" + lowestMemberScore + "점)");
        weakestCategoryLabel.setText(weakestCategory);
    }


    /**
     * 커스텀 테이블 모델 클래스
     */
    class MemberStatsTableModel extends javax.swing.table.DefaultTableModel {
        public MemberStatsTableModel(String[] columnNames) {
            super(columnNames, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 5; // 관리 버튼 컬럼만 상호작용 가능하도록 설정
        }
    }

    class StyledButton extends JButton {
        private Color bgColor;

        public StyledButton(String text, Color bgColor) {
            super(text);
            this.bgColor = bgColor;
            setFont(new Font("맑은 고딕", Font.BOLD, 16));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(130, 45));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (getModel().isRollover())
                g2.setColor(bgColor.darker());
            else
                g2.setColor(bgColor);

            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        this.adminId = currentAdminId();
        if (this.adminId != -1) {
            loadFacilityStatsData();
        } else {
            JOptionPane.showMessageDialog(this, "로그인 정보가 없습니다. 다시 로그인해주세요.", "경고", JOptionPane.WARNING_MESSAGE);
            mainFrame.showScreen("ADMIN_LOGIN");
        }
    }
}