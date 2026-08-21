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
 * S-03 회원 관리 화면.
 * 왼쪽: 활성/비활성 회원 목록. 오른쪽: 선택한 회원 정보 폼(이름/별명/성별/생년월일) + 수정/확인/활성화토글.
 * 목록에서 아무것도 선택 안 하고 "확인"을 누르면 새 회원으로 등록됨.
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

    // 🌟 버튼 텍스트를 수시로 바꿔주기 위해 클래스 변수로 뺌
    private JButton toggleActiveBtn; 

    private Elder selectedElder; // 현재 선택된 회원 (null이면 신규 등록 모드)

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // TODO: 로그인 세션(SessionContext) 생기면 로그인한 시설 id로 교체
    private static final Integer TEMP_ADMIN_ID = 1;

    public MemberManagePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(20, 0));
        setBackground(mainFrame.creamBg);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        add(buildListPanel(), BorderLayout.WEST);
        add(buildFormPanel(), BorderLayout.CENTER);

        reloadLists();
    }

    private JPanel buildListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(260, 0));

        JPanel listStack = new JPanel();
        listStack.setLayout(new BoxLayout(listStack, BoxLayout.Y_AXIS));
        listStack.setOpaque(false);

        listStack.add(sectionLabel("활성"));
        activeList.setVisibleRowCount(6);
        activeList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && activeList.getSelectedValue() != null) {
                inactiveList.clearSelection();
                onMemberSelected(activeList.getSelectedValue());
            }
        });
        JScrollPane activeScroll = new JScrollPane(activeList);
        activeScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        listStack.add(activeScroll);

        listStack.add(Box.createVerticalStrut(15));
        listStack.add(sectionLabel("비활성"));
        inactiveList.setVisibleRowCount(6);
        inactiveList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && inactiveList.getSelectedValue() != null) {
                activeList.clearSelection();
                onMemberSelected(inactiveList.getSelectedValue());
            }
        });
        JScrollPane inactiveScroll = new JScrollPane(inactiveList);
        inactiveScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        listStack.add(inactiveScroll);

        panel.add(listStack, BorderLayout.CENTER);
        return panel;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel title = new JLabel("회원 관리");
        title.setFont(new Font("맑은 고딕", Font.BOLD, 28));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(30));

        panel.add(formRow("이름", nameField));
        panel.add(Box.createVerticalStrut(12));
        panel.add(formRow("별명", nicknameField));
        panel.add(Box.createVerticalStrut(12));
        panel.add(formRow("성별", genderField));
        panel.add(Box.createVerticalStrut(12));
        panel.add(formRow("생년월일", birthField));
        panel.add(Box.createVerticalStrut(30));

        JButton editBtn = greenButton("수정");
        JButton confirmBtn = greenButton("확인");
        toggleActiveBtn = greenButton("비활성화");
        
        // 🌟 뒤로가기 버튼 생성 (눈에 잘 띄게 회색으로 차별화)
        JButton backBtn = new JButton("뒤로 가기");
        backBtn.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        backBtn.setBackground(new Color(150, 150, 150));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);

        setFieldsEditable(false); // 처음엔 조회 전용, "수정" 눌러야 편집 가능

        editBtn.addActionListener(e -> setFieldsEditable(true));
        confirmBtn.addActionListener(e -> onSaveClicked());
        toggleActiveBtn.addActionListener(e -> onToggleActiveClicked()); // 🌟 통합된 토글 메서드 연결
        
        // 🌟 대시보드로 돌아가는 기능 연결
        backBtn.addActionListener(e -> {
            clearForm(); // 폼을 싹 비우고 돌아감
            mainFrame.showScreen("DASHBOARD");
        });

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.add(editBtn);
        buttonRow.add(confirmBtn);
        buttonRow.add(toggleActiveBtn);
        buttonRow.add(backBtn); // 패널에 뒤로가기 추가
        panel.add(buttonRow);

        return panel;
    }

    private JPanel formRow(String labelText, JTextField field) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        label.setPreferredSize(new Dimension(90, 30));
        field.setPreferredSize(new Dimension(260, 32));
        field.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        row.add(label);
        row.add(field);
        return row;
    }

    private JButton greenButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        btn.setBackground(mainFrame.mainGreen);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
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
        
        // 🌟 회원의 활성/비활성 상태에 따라 버튼 텍스트 변경!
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
            Elder newElder = new Elder(null, name, birthDate, gender, nickname, null);
            memberService.register(newElder);
        }

        setFieldsEditable(false);
        clearForm();
        reloadLists();
    }

    // 🌟 [통합] "활성화/비활성화" 버튼 클릭 시 상태 반전 기능
    public void onToggleActiveClicked() {
        if (selectedElder == null) {
            JOptionPane.showMessageDialog(this, "상태를 변경할 회원을 먼저 선택해주세요.",
                    "알림", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 현재 상태를 반대로 뒤집어서 DB에 업데이트 (true -> false, false -> true)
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
        toggleActiveBtn.setText("비활성화"); // 기본값으로 복구
    }

    private void reloadLists() {
        activeModel.clear();
        inactiveModel.clear();
        List<Elder> active = memberService.getActiveMembers(TEMP_ADMIN_ID);
        List<Elder> inactive = memberService.getInactiveMembers(TEMP_ADMIN_ID);
        for (Elder e : active) activeModel.addElement(e);
        for (Elder e : inactive) inactiveModel.addElement(e);
    }
}