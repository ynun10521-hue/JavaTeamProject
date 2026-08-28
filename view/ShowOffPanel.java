package view;

import model.Elder;
import service.CertificateService;
import service.MemberService;
import service.StatsService;

import java.awt.Desktop;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import javax.swing.*;
import java.awt.*;
import java.util.List;

// S-06 자랑하기 화면
public class ShowOffPanel extends JPanel {

    private final MainFrame mainFrame;
    private final MemberService memberService = new MemberService();
    private final CertificateService certificateService = new CertificateService();
    private final StatsService statsService = new StatsService();

    private final DefaultListModel<Elder> memberModel = new DefaultListModel<>();
    private final JList<Elder> memberList = new JList<>(memberModel);

    private JLabel previewNameLabel;
    private JLabel previewBodyLabel;
    private JLabel previewOverallLabel;
    private JLabel previewCategoryLabel;
    private JLabel previewDateLabel;
    private Elder selectedElder;
    private int adminId;

    private int currentAdminId() {
        Integer id = SessionContext.getInstance().getCurrentAdminId();
        if (id == null) {
            System.err.println("[WARNING] 로그인된 관리자 ID가 없습니다!");
            return -1;
        }
        return id;
    }

    public ShowOffPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BorderLayout(50, 0));
        card.setBorder(BorderFactory.createEmptyBorder(32, 60, 32, 60));

        card.add(createLeftPanel(), BorderLayout.WEST);
        card.add(createRightPanel(), BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }

    // 좌측 회원 목록 패널 (넓은 폭 + 상단 뒤로가기 버튼)
    private JPanel createLeftPanel() {
        JPanel outer = new JPanel(new BorderLayout(0, 10));
        outer.setOpaque(false);

        // 상단 뒤로가기 버튼 + 헤더 타이틀 패널
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        ThemeManager.RoundedButton backBtn = new ThemeManager.RoundedButton("뒤로가기", new Color(150, 150, 150), Color.WHITE);
        backBtn.setFont(ThemeManager.titleFont(20));
        backBtn.setPreferredSize(new Dimension(150, 36));
        backBtn.addActionListener(e -> {
            if (mainFrame != null) {
                mainFrame.showScreen("DASHBOARD");
            }
        });

        JLabel title = new JLabel("회원 목록", SwingConstants.CENTER);
        title.setFont(ThemeManager.titleFont(22));
        title.setForeground(ThemeManager.MAIN_GREEN);

        headerPanel.add(backBtn, BorderLayout.WEST);
        headerPanel.add(title, BorderLayout.CENTER);

        // 대칭 맞춤용 더미 공간
        JPanel dummy = new JPanel();
        dummy.setOpaque(false);
        dummy.setPreferredSize(new Dimension(110, 36));
        headerPanel.add(dummy, BorderLayout.EAST);

        outer.add(headerPanel, BorderLayout.NORTH);

        ThemeManager.RoundedPanel listCard = new ThemeManager.RoundedPanel(
                Color.WHITE, new Color(210, 210, 210), 1, ThemeManager.ARC_MID);
        listCard.setLayout(new BorderLayout());
        listCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        memberList.setFont(ThemeManager.bodyFont(22));
        memberList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        memberList.setVisibleRowCount(10);
        memberList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && memberList.getSelectedValue() != null) {
                onMemberSelected(memberList.getSelectedValue());
            }
        });

        JScrollPane scrollPane = new JScrollPane(memberList);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        listCard.add(scrollPane, BorderLayout.CENTER);

        // 회원 목록 가로 넓이 확장
        listCard.setPreferredSize(new Dimension(360, 0));

        outer.add(listCard, BorderLayout.CENTER);
        return outer;
    }

    // 우측 콘텐츠 패널
    private JPanel createRightPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("자랑하기");
        titleLabel.setFont(ThemeManager.titleFont(38));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        ThemeManager.RoundedButton createBtn = new ThemeManager.RoundedButton(
                "상장 생성", ThemeManager.MAIN_GREEN, Color.WHITE);
        createBtn.setFont(ThemeManager.titleFont(20));
        createBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        createBtn.addActionListener(e -> onCreateCertificateClicked());

        // 초기 원본 미리보기 카드 레이아웃
        ThemeManager.RoundedPanel cardPanel = new ThemeManager.RoundedPanel(
                Color.WHITE, ThemeManager.MAIN_GREEN, 4, ThemeManager.ARC_MID);
        cardPanel.setLayout(new BorderLayout());
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel innerBorderWrap = new JPanel(new BorderLayout());
        innerBorderWrap.setOpaque(false);
        innerBorderWrap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(14, 14, 14, 14),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeManager.MAIN_GREEN, 1),
                        BorderFactory.createEmptyBorder(24, 30, 24, 30)
                )
        ));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel certTitle = new JLabel("상        장", SwingConstants.CENTER);
        certTitle.setFont(ThemeManager.titleFont(32));
        certTitle.setForeground(ThemeManager.MAIN_GREEN);
        certTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        previewNameLabel = new JLabel("", SwingConstants.CENTER);
        previewNameLabel.setFont(ThemeManager.titleFont(22));
        previewNameLabel.setForeground(ThemeManager.TEXT_DARK);
        previewNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        previewBodyLabel = new JLabel("", SwingConstants.CENTER);
        previewBodyLabel.setFont(ThemeManager.bodyFont(14));
        previewBodyLabel.setForeground(ThemeManager.TEXT_DARK);
        previewBodyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        previewOverallLabel = new JLabel("", SwingConstants.CENTER);
        previewOverallLabel.setFont(ThemeManager.titleFont(18));
        previewOverallLabel.setForeground(ThemeManager.MAIN_GREEN);
        previewOverallLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        previewCategoryLabel = new JLabel("", SwingConstants.CENTER);
        previewCategoryLabel.setFont(ThemeManager.bodyFont(13));
        previewCategoryLabel.setForeground(ThemeManager.TEXT_DARK);
        previewCategoryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel crownLabel = new JLabel("\uD83D\uDC51", SwingConstants.CENTER);
        crownLabel.setFont(new Font("SansSerif", Font.PLAIN, 40));
        crownLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        previewDateLabel = new JLabel("", SwingConstants.CENTER);
        previewDateLabel.setFont(ThemeManager.bodyFont(13));
        previewDateLabel.setForeground(ThemeManager.TEXT_DARK);
        previewDateLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel orgLabel = new JLabel("인 지 마 루", SwingConstants.CENTER);
        orgLabel.setFont(ThemeManager.titleFont(15));
        orgLabel.setForeground(ThemeManager.MAIN_GREEN);
        orgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(certTitle);
        content.add(Box.createVerticalStrut(22));
        content.add(previewNameLabel);
        content.add(Box.createVerticalStrut(14));
        content.add(previewBodyLabel);
        content.add(Box.createVerticalStrut(18));
        content.add(previewOverallLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(previewCategoryLabel);
        content.add(Box.createVerticalStrut(16));
        content.add(crownLabel);
        content.add(Box.createVerticalStrut(20));
        content.add(previewDateLabel);
        content.add(Box.createVerticalStrut(4));
        content.add(orgLabel);

        innerBorderWrap.add(content, BorderLayout.CENTER);
        cardPanel.add(innerBorderWrap, BorderLayout.CENTER);

        updatePreview(null);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(createBtn);
        panel.add(Box.createVerticalStrut(20));
        panel.add(cardPanel);

        return panel;
    }

    private void updatePreview(Elder elder) {
        if (elder == null) {
            previewNameLabel.setText("회원을 선택해주세요");
            previewBodyLabel.setText("");
            previewOverallLabel.setText("");
            previewCategoryLabel.setText("");
            previewDateLabel.setText("");
            return;
        }

        Map<String, Integer> latest = statsService.getLatestScores(elder.getSeniorId());
        String overall = statsService.getOverallGrade(latest);
        String categoryLine = statsService.buildCategoryGradeLine(latest);
        String dateText = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일"));

        previewNameLabel.setText(elder.getDisplayName() + " 님");
        previewBodyLabel.setText("<html><div style='text-align:center;'>"
                + "인지마루 두뇌게임 프로그램에 성실히 참여하여<br>우수한 성과를 거두었기에 이 상장을 드립니다."
                + "</div></html>");
        previewOverallLabel.setText("종합등급  " + overall);
        previewCategoryLabel.setText("<html><div style='text-align:center;'>"
                + categoryLine.replace("  |  ", " | ") + "</div></html>");
        previewDateLabel.setText(dateText);
    }

    private void onMemberSelected(Elder elder) {
        selectedElder = elder;
        updatePreview(elder);
    }

    private void onCreateCertificateClicked() {
        if (selectedElder == null) {
            JOptionPane.showMessageDialog(this, "상장을 생성할 회원을 목록에서 먼저 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            java.util.Map<String, Integer> latest = statsService.getLatestScores(selectedElder.getSeniorId());
            String overallGrade = statsService.getOverallGrade(latest);
            String categoryLine = statsService.buildCategoryGradeLine(latest);
            File certFile = certificateService.generateCertificate(selectedElder, overallGrade, categoryLine);
            int open = JOptionPane.showConfirmDialog(this,
                    "상장이 생성되었습니다.\n" + certFile.getAbsolutePath() + "\n\n지금 열어볼까요?",
                    "상장 생성 완료", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (open == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(certFile);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "상장 생성 중 오류가 발생했습니다.\n" + ex.getMessage(),
                    "오류", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void reloadMemberList() {
        memberModel.clear();
        List<Elder> active = memberService.getActiveMembers(adminId);
        List<Elder> inactive = memberService.getInactiveMembers(adminId);
        for (Elder e : active) memberModel.addElement(e);
        for (Elder e : inactive) memberModel.addElement(e);

        if (!memberModel.isEmpty()) {
            memberList.setSelectedIndex(0);
        }
    }
    @Override
    public void addNotify() {
        super.addNotify();

        this.adminId = currentAdminId();

        System.out.println("👉 [DEBUG] ShowOffPanel addNotify() 실행 - 현재 적용된 adminId: " + this.adminId);

        if (this.adminId != -1) {
            reloadMemberList();
        } else {
            JOptionPane.showMessageDialog(this, "로그인 정보가 없습니다. 다시 로그인해주세요.", "경고", JOptionPane.WARNING_MESSAGE);
            mainFrame.showScreen("ADMIN_LOGIN");
        }
    }
}