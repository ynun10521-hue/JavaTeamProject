package view;

import model.Elder;
import service.MemberService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * S-03 회원 관리 화면 (테마 & 기능 통합본)
 * 왼쪽: 활성/비활성 회원 목록. 오른쪽: 선택한 회원 정보 폼 + 수정/확인/활성화토글/뒤로가기
 */
public class MemberManagePanel extends JPanel {

    private final MainFrame mainFrame;
    private final MemberService memberService = new MemberService();

    private final DefaultListModel<Elder> activeModel = new DefaultListModel<>();
    private final DefaultListModel<Elder> inactiveModel = new DefaultListModel<>();
    private final JList<Elder> activeList = new JList<>(activeModel);
    private final JList<Elder> inactiveList = new JList<>(inactiveModel);

    private final JTextField nameField = new JTextField(15);
    private final JTextField nicknameField = new JTextField(15);
    private final JTextField genderField = new JTextField(15);
    private final JTextField birthField = new JTextField(15);

    // 테마 버튼을 적용한 토글 버튼
    private ThemeManager.RoundedButton toggleActiveBtn; 

    private Elder selectedElder; 
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // 세션 기반 현재 관리자 ID 가져오기 로직 유지
    private int currentAdminId() {
        Integer id = SessionContext.getInstance().getCurrentAdminId();
        return id != null ? id : 1;
    }

    public MemberManagePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        // 바깥 배경 및 레이아웃 유지
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 크림색 둥근 카드 감싸기
        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BorderLayout(20, 0));
        card.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        card.add(buildListPanel(), BorderLayout.WEST);
        card.add(buildFormPanel(), BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);

        reloadLists();
    }

    private JPanel buildListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel listStack = new JPanel();
        listStack.setLayout(new BoxLayout(listStack, BoxLayout.Y_AXIS));
        listStack.setOpaque(false);

        listStack.add(sectionLabel("활성"));
        activeList.setVisibleRowCount(6);
        activeList.setFont(ThemeManager.bodyFont(16)); // 폰트 적용
        activeList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && activeList.getSelectedValue() != null) {
                inactiveList.clearSelection();
                onMemberSelected(activeList.getSelectedValue());
            }
        });
        JScrollPane activeScroll = new JScrollPane(activeList);
        activeScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        activeScroll.setPreferredSize(new Dimension(220, 180));
        listStack.add(activeScroll);

        listStack.add(Box.createVerticalStrut(20));
        
        listStack.add(sectionLabel("비활성"));
        inactiveList.setVisibleRowCount(6);
        inactiveList.setFont(ThemeManager.bodyFont(16));
        inactiveList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && inactiveList.getSelectedValue() != null) {
                activeList.clearSelection();
                onMemberSelected(inactiveList.getSelectedValue());
            }
        });
        JScrollPane inactiveScroll = new JScrollPane(inactiveList);
        inactiveScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        inactiveScroll.setPreferredSize(new Dimension(220, 180));
        listStack.add(inactiveScroll);

        panel.add(listStack, BorderLayout.CENTER);
        return panel;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(ThemeManager.titleFont(16));
        label.setForeground(ThemeManager.MAIN_GREEN);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 0)); // 폼 왼쪽 여백

        JLabel title = new JLabel("회원 관리");
        title.setFont(ThemeManager.titleFont(28));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(30));

        panel.add(formRow("이름", nameField));
        panel.add(Box.createVerticalStrut(15));
        panel.add(formRow("별명", nicknameField));
        panel.add(Box.createVerticalStrut(15));
        panel.add(formRow("성별", genderField));
        panel.add(Box.createVerticalStrut(15));
        panel.add(formRow("생년월일", birthField));
        panel.add(Box.createVerticalStrut(40));

        // 버튼 생성 (팀원의 테마 버튼 로직 + 성연님의 기능 통합)
        ThemeManager.RoundedButton editBtn = greenButton("수정");
        ThemeManager.RoundedButton confirmBtn = greenButton("확인");
        toggleActiveBtn = greenButton("비활성화");
        
        //뒤로 가기 버튼 (테마 적용)
        ThemeManager.RoundedButton backBtn = new ThemeManager.RoundedButton("뒤로 가기", new Color(150, 150, 150), Color.WHITE);
        backBtn.setFont(ThemeManager.titleFont(16));

        setFieldsEditable(false); // 처음엔 조회 전용, "수정" 눌러야 편집 가능

        // 기능 연결
        editBtn.addActionListener(e -> setFieldsEditable(true));
        confirmBtn.addActionListener(e -> onSaveClicked());
        toggleActiveBtn.addActionListener(e -> onToggleActiveClicked());
        backBtn.addActionListener(e -> {
            clearForm();
            mainFrame.showScreen("DASHBOARD");
        });

        // 버튼 행 정렬
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.add(editBtn);
        buttonRow.add(confirmBtn);
        buttonRow.add(toggleActiveBtn);
        buttonRow.add(backBtn);
        
        panel.add(buttonRow);

        return panel;
    }

    private JPanel formRow(String labelText, JTextField field) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel label = new JLabel(labelText);
        label.setFont(ThemeManager.titleFont(18));
        label.setForeground(ThemeManager.TEXT_DARK);
        label.setPreferredSize(new Dimension(80, 30));
        
        field.setPreferredSize(new Dimension(260, 34));
        field.setFont(ThemeManager.bodyFont(16));
        
        row.add(label);
        row.add(field);
        return row;
    }

    private ThemeManager.RoundedButton greenButton(String text) {
        ThemeManager.RoundedButton btn = new ThemeManager.RoundedButton(text, ThemeManager.MAIN_GREEN, Color.WHITE);
        btn.setFont(ThemeManager.titleFont(16));
        return btn;
    }

    private void setFieldsEditable(boolean editable) {
        nameField.setEditable(editable);
        nicknameField.setEditable(editable);
        genderField.setEditable(editable);
        birthField.setEditable(editable);
    }

    // 목록에서 회원 클릭 시 폼에 정보 채워넣기
    public void onMemberSelected(Elder m) {
        selectedElder = m;
        nameField.setText(m.getName());
        nicknameField.setText(m.getNickname());
        genderField.setText(m.getGender());
        birthField.setText(m.getBirthDate() != null ? m.getBirthDate().format(DATE_FORMAT) : "");
        setFieldsEditable(false);
        
        // 회원의 활성 상태에 따라 버튼 텍스트 변경!
        toggleActiveBtn.setText(m.isActive() ? "비활성화" : "활성화");
    }
    
    // "확인" 버튼: 선택된 회원 있으면 수정 저장, 없으면 신규 등록
    public void onSaveClicked() {
        String name = nameField.getText().trim();
        String nickname = nicknameField.getText().trim();
        String gender = genderField.getText().trim();
        String birthText = birthField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "이름을 입력해주세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate birthDate = null;
        if (!birthText.isEmpty()) {
            try {
                birthDate = LocalDate.parse(birthText, DATE_FORMAT);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "생년월일은 yyyy-MM-dd 형식으로 입력해주세요. (예: 1950-03-02)",
                        "입력 오류", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        if (selectedElder != null) {
            selectedElder.setName(name);
            selectedElder.setNickname(nickname);
            selectedElder.setGender(gender);
            selectedElder.setBirthDate(birthDate);
            memberService.updateInfo(selectedElder);
        } else {
            // 새 회원은 현재 로그인한 관리자 ID(currentAdminId)로 등록됩니다.
            Elder newElder = new Elder(currentAdminId(), name, birthDate, gender, nickname, null);
            memberService.register(newElder);
        }

        setFieldsEditable(false);
        clearForm();
        reloadLists();
    }

    // 상태 반전 (활성화 <-> 비활성화)
    public void onToggleActiveClicked() {
        if (selectedElder == null) {
            JOptionPane.showMessageDialog(this, "상태를 변경할 회원을 먼저 선택해주세요.",
                    "알림", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        selectedElder.setActive(!selectedElder.isActive());
        memberService.updateInfo(selectedElder);
        
        clearForm();
        reloadLists();
    }

    private void clearForm() {
        selectedElder = null;
        nameField.setText("");
        nicknameField.setText("");
        genderField.setText("");
        birthField.setText("");
        toggleActiveBtn.setText("비활성화");
        activeList.clearSelection();
        inactiveList.clearSelection();
    }

    private void reloadLists() {
        activeModel.clear();
        inactiveModel.clear();
        
        // 팀원이 적용한 세션 관리자 ID로 회원 목록 불러오기
        List<Elder> active = memberService.getActiveMembers(currentAdminId());
        List<Elder> inactive = memberService.getInactiveMembers(currentAdminId());
        
        for (Elder e : active) activeModel.addElement(e);
        for (Elder e : inactive) inactiveModel.addElement(e);
    }
}