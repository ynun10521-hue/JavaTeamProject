package view;

import model.Elder;
import service.CertificateService;
import service.MemberService;
import service.StatsService;

import java.awt.Desktop;
import java.io.File;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * S-06 자랑하기 화면
 * - 왼쪽: 실제 등록된 회원(활성/비활성) 목록
 * - 오른쪽: 선택한 회원의 상장(인증서) 미리보기
 */
public class ShowOffPanel extends JPanel {

    private final MemberService memberService = new MemberService();
    private final CertificateService certificateService = new CertificateService();
    private final StatsService statsService = new StatsService();

    private final DefaultListModel<Elder> memberModel = new DefaultListModel<>();
    private final JList<Elder> memberList = new JList<>(memberModel);

    private JLabel infoLabel;
    private Elder selectedElder;

    private int currentAdminId() {
        Integer id = SessionContext.getInstance().getCurrentAdminId();
        return id != null ? id : 1;
    }

    public ShowOffPanel(MainFrame mainFrame) {
        setLayout(new GridBagLayout()); // 카드를 화면 중앙에 배치
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BorderLayout(50, 0));
        card.setBorder(BorderFactory.createEmptyBorder(32, 60, 32, 60));

        card.add(createLeftPanel(), BorderLayout.WEST);
        card.add(createRightPanel(), BorderLayout.CENTER);

        add(card);
        reloadMemberList();
    }

    // 좌측 회원 목록 패널 (실제 DB 데이터)
    private JPanel createLeftPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);

        JLabel title = new JLabel("회원 목록", SwingConstants.CENTER);
        title.setFont(ThemeManager.titleFont(22));
        title.setForeground(ThemeManager.MAIN_GREEN);
        outer.add(title, BorderLayout.NORTH);

        ThemeManager.RoundedPanel listCard = new ThemeManager.RoundedPanel(
                Color.WHITE, new Color(210, 210, 210), 1, ThemeManager.ARC_MID);
        listCard.setLayout(new BorderLayout());
        listCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        memberList.setFont(ThemeManager.bodyFont(22));
        memberList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        memberList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && memberList.getSelectedValue() != null) {
                onMemberSelected(memberList.getSelectedValue());
            }
        });

        JScrollPane scrollPane = new JScrollPane(memberList);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setPreferredSize(new Dimension(380, 520));

        listCard.add(scrollPane, BorderLayout.CENTER);
        outer.add(listCard, BorderLayout.CENTER);
        return outer;
    }

    // 우측 콘텐츠 패널 생성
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

        // 인증서(상장) 카드 미리보기 패널 - 둥근 모서리
        ThemeManager.RoundedPanel cardPanel = new ThemeManager.RoundedPanel(
                Color.WHITE, new Color(180, 180, 180), 2, ThemeManager.ARC_MID);
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setMaximumSize(new Dimension(380, 460));
        cardPanel.setPreferredSize(new Dimension(380, 460));
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel imgPlaceholder = new JLabel("👑", JLabel.CENTER);
        imgPlaceholder.setFont(new Font("SansSerif", Font.PLAIN, 64));
        imgPlaceholder.setAlignmentX(Component.CENTER_ALIGNMENT);

        infoLabel = new JLabel(buildInfoHtml(null), SwingConstants.CENTER);
        infoLabel.setFont(ThemeManager.titleFont(20));
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardPanel.add(Box.createVerticalStrut(30));
        cardPanel.add(imgPlaceholder);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(infoLabel);
        cardPanel.add(Box.createVerticalStrut(30));

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(createBtn);
        panel.add(Box.createVerticalStrut(20));
        panel.add(cardPanel);

        return panel;
    }

    // 실제 통계 서비스에서 등급을 가져와 미리보기에도 반영
    private String buildInfoHtml(Elder elder) {
        if (elder == null) {
            return "<html><div style='text-align: center;'>회원을 선택해주세요</div></html>";
        }
        String grade = statsService.getOverallGrade(statsService.getLatestScores(elder.getSeniorId()));
        String gradeLine = "-".equals(grade) ? "아직 기록이 없습니다" : "인지등급 " + grade + "급";
        return "<html><div style='text-align: center;'>20대 청춘 두뇌!<br>" + gradeLine + "<br><b>"
                + elder.getDisplayName() + "님</b></div></html>";
    }

    private void onMemberSelected(Elder elder) {
        selectedElder = elder;
        infoLabel.setText(buildInfoHtml(elder));
    }

    private void onCreateCertificateClicked() {
        if (selectedElder == null) {
            JOptionPane.showMessageDialog(this, "상장을 생성할 회원을 목록에서 먼저 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            // 통계 서비스에서 종합등급 / 카테고리별 등급을 따로 계산해서 넘김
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
        List<Elder> active = memberService.getActiveMembers(currentAdminId());
        List<Elder> inactive = memberService.getInactiveMembers(currentAdminId());
        for (Elder e : active) memberModel.addElement(e);
        for (Elder e : inactive) memberModel.addElement(e);

        if (!memberModel.isEmpty()) {
            memberList.setSelectedIndex(0);
        }
    }
}
