package view;

import model.Elder;
import model.Guardian;
import service.GuardianService;
import service.MemberService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * S-04 보호자 등록 화면
 * - 왼쪽: 회원(어르신) 목록 + 선택한 회원의 보호자 목록
 * - 오른쪽: 보호자 등록/수정 폼
 */
public class GuardianManagePanel extends JPanel {

    private final MainFrame mainFrame;
    private final MemberService memberService = new MemberService();
    private final GuardianService guardianService = new GuardianService();

    private final DefaultListModel<Elder> memberModel = new DefaultListModel<>();
    private final DefaultListModel<Guardian> guardianModel = new DefaultListModel<>();
    private final JList<Elder> memberList = new JList<>(memberModel);
    private final JList<Guardian> guardianList = new JList<>(guardianModel);

    private final JTextField nameField = new RoundedTextField(15);
    private final JTextField phoneField = new RoundedTextField(15);       // 전화번호 = login_id
    private final JPasswordField pwField = new RoundedPasswordField(15);  // login_pw

    private int adminId;

    private Elder selectedElder;
    private Guardian selectedGuardian;

    private int currentAdminId() {
        Integer id = SessionContext.getInstance().getCurrentAdminId();
        if (id == null) {
            System.err.println("[WARNING] 로그인된 관리자 ID가 없습니다!");
            return -1;
        }
        return id;
    }

    public GuardianManagePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BorderLayout(20, 20));
        card.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        card.add(buildListPanel(), BorderLayout.WEST);
        card.add(buildFormPanel(), BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }

    private JPanel buildListPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel memberTitle = sectionLabel("회원");
        memberTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(memberTitle);
        memberList.setVisibleRowCount(6);
        memberList.setFont(ThemeManager.bodyFont(20));
        memberList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && memberList.getSelectedValue() != null) {
                onMemberSelected(memberList.getSelectedValue());
            }
        });
        JScrollPane memberScroll = new JScrollPane(memberList);
        memberScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        memberScroll.setPreferredSize(new Dimension(400, 400));
        memberScroll.setMaximumSize(new Dimension(400, 400));
        panel.add(memberScroll);

        panel.add(Box.createVerticalStrut(20));

        JLabel guardianTitle = sectionLabel("보호자");
        guardianTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(guardianTitle);
        guardianList.setVisibleRowCount(6);
        guardianList.setFont(ThemeManager.bodyFont(20));
        guardianList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && guardianList.getSelectedValue() != null) {
                onGuardianSelected(guardianList.getSelectedValue());
            }
        });
        JScrollPane guardianScroll = new JScrollPane(guardianList);
        guardianScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        guardianScroll.setPreferredSize(new Dimension(400, 400));
        guardianScroll.setMaximumSize(new Dimension(400, 400));
        panel.add(guardianScroll);

        return panel;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(ThemeManager.titleFont(20));
        label.setForeground(ThemeManager.MAIN_GREEN);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    // 우측 폼
    private JPanel buildFormPanel() {

        // Wrapper
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setOpaque(false);

        // Form
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // 타이틀
        JLabel title = new JLabel("보호자 등록");
        title.setFont(ThemeManager.titleFont(34));
        title.setForeground(ThemeManager.TEXT_DARK);

        ThemeManager.RoundedButton editBtn = new ThemeManager.RoundedButton("수정", ThemeManager.MAIN_GREEN, Color.WHITE);
        ThemeManager.RoundedButton confirmBtn = new ThemeManager.RoundedButton("확인", ThemeManager.MAIN_GREEN_DARK, Color.WHITE);
        ThemeManager.RoundedButton deleteBtn = new ThemeManager.RoundedButton("삭제", ThemeManager.DF_RED, Color.WHITE);
        deleteBtn.setFont(ThemeManager.titleFont(20));
        ThemeManager.RoundedButton backBtn = new ThemeManager.RoundedButton("뒤로 가기", new Color(150, 150, 150), Color.WHITE);
        backBtn.setFont(ThemeManager.titleFont(20));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); // 우측 정렬로 깔끔하게 배치
        buttonRow.setOpaque(false);
        buttonRow.add(editBtn);
        buttonRow.add(confirmBtn);
        buttonRow.add(deleteBtn);
        buttonRow.add(backBtn);

        // 타이틀과 버튼을 한 행(gridy = 0)에 좌우로 배치하여 틀을 맞춤
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(title, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(buttonRow, gbc);

        // 서브타이틀
        JLabel subtitle = new JLabel("회원의 보호자 정보를 관리합니다.");
        subtitle.setFont(ThemeManager.bodyFont(14));
        subtitle.setForeground(new Color(125, 125, 120));

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 15, 0);
        panel.add(subtitle, gbc);

        // 구분선
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(225, 223, 215));

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 25, 0);
        panel.add(separator, gbc);

        //이름
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 0, 14, 18);
        panel.add(createGridFormLabel("이름"), gbc);

        nameField.setPreferredSize(new Dimension(0, 46));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 14, 0);
        panel.add(nameField, gbc);

        // 전화번호
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 0, 14, 18);
        panel.add(createGridFormLabel("전화번호"), gbc);

        phoneField.setPreferredSize(new Dimension(0, 46));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 14, 0);
        panel.add(phoneField, gbc);

        // 비밀번호
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 0, 14, 18);
        panel.add(createGridFormLabel("비밀번호"), gbc);

        pwField.setPreferredSize(new Dimension(0, 46));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 14, 0);
        panel.add(pwField, gbc);

        // 구분선
        JSeparator formSeparator = new JSeparator();
        formSeparator.setForeground(new Color(225, 223, 215));

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 18, 0);
        panel.add(formSeparator, gbc);

        // 이벤트 리스너 설정
        setFieldsEditable(false);

        editBtn.addActionListener(e -> {
            if (selectedGuardian == null) {
                JOptionPane.showMessageDialog(this, "수정할 보호자를 목록에서 먼저 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
                return;
            }
            setFieldsEditable(true);
        });

        confirmBtn.addActionListener(e -> onSaveClicked());
        deleteBtn.addActionListener(e -> onDeleteClicked());
        backBtn.addActionListener(e -> {
            clearForm();
            mainFrame.showScreen("DASHBOARD");
        });

        // ----------------------------------------------------
        // 전체 panel을 outerPanel에 꽉 차게 감싸기
        // ----------------------------------------------------
        GridBagConstraints outerGbc = new GridBagConstraints();
        outerGbc.gridx = 0;
        outerGbc.gridy = 0;
        outerGbc.weightx = 1.0;
        outerGbc.weighty = 1.0;
        outerGbc.fill = GridBagConstraints.BOTH;
        outerPanel.add(panel, outerGbc);

        return outerPanel;
    }

// =========================================================
// GridBag용 라벨
// =========================================================

    private JLabel createGridFormLabel(
            String text
    ) {

        JLabel label =
                new JLabel(text);

        label.setFont(
                ThemeManager.titleFont(17)
        );

        label.setForeground(
                ThemeManager.TEXT_DARK
        );

        label.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        label.setPreferredSize(
                new Dimension(95, 46)
        );

        return label;
    }


// =========================================================
// 라벨용 GridBagConstraints
// =========================================================

    private GridBagConstraints createLabelGbc(
            GridBagConstraints original
    ) {

        GridBagConstraints gbc =
                (GridBagConstraints)
                        original.clone();

        gbc.gridx = 0;

        gbc.gridwidth = 1;

        gbc.weightx = 0;

        gbc.fill =
                GridBagConstraints.NONE;

        gbc.anchor =
                GridBagConstraints.WEST;

        gbc.insets =
                new Insets(
                        0,
                        0,
                        14,
                        18
                );

        return gbc;
    }


    private void setFieldsEditable(boolean editable) {
        nameField.setEditable(editable);
        phoneField.setEditable(editable);
        pwField.setEditable(editable);
    }

    // 회원을 고르면 그 회원의 보호자 목록을 불러온다
    private void onMemberSelected(Elder elder) {
        selectedElder = elder;
        selectedGuardian = null;
        guardianList.clearSelection();

        reloadGuardianList();

        if (guardianModel.isEmpty()) {
            // 등록된 보호자가 없으면 바로 입력할 수 있도록 폼을 열어준다
            clearFormFieldsOnly();
            setFieldsEditable(true);
        } else {
            // 첫 번째 보호자를 기본으로 보여준다 (읽기 전용)
            guardianList.setSelectedIndex(0);
        }
    }

    // 보호자 목록에서 하나를 고르면 폼에 채워준다 (읽기 전용, 비밀번호는 보안상 표시하지 않음)
    private void onGuardianSelected(Guardian guardian) {
        selectedGuardian = guardian;
        nameField.setText(guardian.getName());
        phoneField.setText(guardian.getLoginId());
        pwField.setText(""); // 비밀번호는 다시 보여주지 않음. 비워두면 기존 비밀번호 유지됨
        setFieldsEditable(false);
    }

    private void onSaveClicked() {
        if (selectedElder == null) {
            JOptionPane.showMessageDialog(this, "보호자를 등록할 회원을 목록에서 먼저 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String pw = new String(pwField.getPassword()).trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "이름을 입력해주세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "전화번호를 입력해주세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedGuardian == null) {
            // 신규 등록은 비밀번호 필수
            if (pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "비밀번호를 입력해주세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Guardian newGuardian = new Guardian(selectedElder.getSeniorId(), name, phone, pw);
            guardianService.register(newGuardian);
            JOptionPane.showMessageDialog(this, "보호자가 등록되었습니다.");
        } else {
            selectedGuardian.setName(name);
            selectedGuardian.setLoginId(phone);
            // 비밀번호 칸을 비워두면 기존 비밀번호를 그대로 유지
            if (!pw.isEmpty()) {
                selectedGuardian.setLoginPw(pw);
            }
            guardianService.updateInfo(selectedGuardian);
            JOptionPane.showMessageDialog(this, "보호자 정보가 수정되었습니다.");
        }

        setFieldsEditable(false);
        reloadGuardianList();
    }

    private void onDeleteClicked() {
        if (selectedGuardian == null) {
            JOptionPane.showMessageDialog(this, "삭제할 보호자를 목록에서 먼저 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "정말로 이 보호자를 삭제하시겠습니까?",
                "보호자 삭제 확인", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            guardianService.deleteGuardian(selectedGuardian.getGuardianId());
            JOptionPane.showMessageDialog(this, "보호자가 삭제되었습니다.");
            selectedGuardian = null;
            reloadGuardianList();
            if (guardianModel.isEmpty()) {
                clearFormFieldsOnly();
                setFieldsEditable(true);
            }
        }
    }

    private void clearFormFieldsOnly() {
        nameField.setText("");
        phoneField.setText("");
        pwField.setText("");
    }

    private void clearForm() {
        selectedElder = null;
        selectedGuardian = null;
        clearFormFieldsOnly();
        setFieldsEditable(false);
        memberList.clearSelection();
        guardianModel.clear();
    }

    private void reloadMemberList() {
        memberModel.clear();
        List<Elder> active = memberService.getActiveMembers(adminId);
        List<Elder> inactive = memberService.getInactiveMembers(adminId);
        for (Elder e : active) memberModel.addElement(e);
        for (Elder e : inactive) memberModel.addElement(e);
    }

    private void reloadGuardianList() {
        guardianModel.clear();
        if (selectedElder == null) return;
        List<Guardian> guardians = guardianService.getGuardiansBySeniorId(selectedElder.getSeniorId());
        for (Guardian g : guardians) guardianModel.addElement(g);
    }

    // 모서리가 둥근 입력창 (이름/전화번호용)
    private static class RoundedTextField extends JTextField {
        private static final int ARC = 18;

        RoundedTextField(int columns) {
            super(columns);
            setOpaque(false);
            setBorder(new EmptyBorder(6, 16, 6, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEditable() ? Color.WHITE : new Color(240, 240, 235));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), ARC, ARC));
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(210, 205, 195));
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC));
            g2.dispose();
        }
    }

    // 모서리가 둥근 비밀번호 입력창
    private static class RoundedPasswordField extends JPasswordField {
        private static final int ARC = 18;

        RoundedPasswordField(int columns) {
            super(columns);
            setOpaque(false);
            setBorder(new EmptyBorder(6, 16, 6, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEditable() ? Color.WHITE : new Color(240, 240, 235));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), ARC, ARC));
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(210, 205, 195));
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC));
            g2.dispose();
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();

        this.adminId = currentAdminId();

        System.out.println("👉 [DEBUG] GuardianManagePanel addNotify() 실행 - 현재 적용된 adminId: " + this.adminId);

        if (this.adminId != -1) {
            reloadMemberList();
        } else {
            JOptionPane.showMessageDialog(this, "로그인 정보가 없습니다. 다시 로그인해주세요.", "경고", JOptionPane.WARNING_MESSAGE);
            mainFrame.showScreen("ADMIN_LOGIN");
        }
    }

}
