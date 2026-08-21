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
 * 왼쪽: 활성/비활성 회원 목록. 오른쪽: 선택한 회원 정보 폼(이름/별명/성별/생년월일) + 수정/확인/비활성화.
 * 목록에서 아무것도 선택 안 하고 "확인"을 누르면 새 회원으로 등록됨.
 */
public class MemberManagePanel extends JPanel {

    private final MainFrame mainFrame;
    private final MemberService memberService = new MemberService();

    private final DefaultListModel<Elder> activeModel = new DefaultListModel<>();
    private final DefaultListModel<Elder> inactiveModel = new DefaultListModel<>();
    private final JList<Elder> activeList = new JList<>(activeModel);
    private final JList<Elder> inactiveList = new JList<>(inactiveModel);

    private final ThemeManager.RoundedTextField nameField = new ThemeManager.RoundedTextField(15, ThemeManager.ARC_MID);
    private final ThemeManager.RoundedTextField nicknameField = new ThemeManager.RoundedTextField(15, ThemeManager.ARC_MID);
    private final ThemeManager.RoundedTextField genderField = new ThemeManager.RoundedTextField(15, ThemeManager.ARC_MID);
    private final ThemeManager.RoundedTextField birthField = new ThemeManager.RoundedTextField(15, ThemeManager.ARC_MID);

    private Elder selectedElder; // 현재 선택된 회원 (null이면 신규 등록 모드)

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // TODO: 로그인 화면에서 SessionContext.setCurrentAdminId()가 실제로 채워지면 그 값을 그대로 씀.
    // 아직 로그인 없이 단독 테스트할 때는 1(임시 관리자)로 대체.
    private int currentAdminId() {
        Integer id = SessionContext.getInstance().getCurrentAdminId();
        return id != null ? id : 1;
    }

    public MemberManagePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        // 바깥배경생성
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 전체를 크림색 둥근 카드로 감쌈 (AdminDashboardPanel과 같은 방식)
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
        JPanel listStack = new JPanel();
        listStack.setLayout(new BoxLayout(listStack, BoxLayout.Y_AXIS));
        listStack.setOpaque(false);

        JLabel activeLabel = sectionLabel("활성");
        activeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        activeLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        listStack.add(activeLabel);
        activeList.setVisibleRowCount(6);
        activeList.setFont(ThemeManager.bodyFont(18));
        activeList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && activeList.getSelectedValue() != null) {
                inactiveList.clearSelection();
                onMemberSelected(activeList.getSelectedValue());
            }
        });
        JScrollPane activeScroll = new JScrollPane(activeList);
        activeScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        activeScroll.setPreferredSize(new Dimension(400, 380));
        activeScroll.setMaximumSize(new Dimension(400, 380));
        activeScroll.setBorder(BorderFactory.createLineBorder(ThemeManager.LINE_GRAY, 1));
        listStack.add(activeScroll);

        listStack.add(Box.createVerticalStrut(20));
        JLabel inactiveLabel = sectionLabel("비활성");
        inactiveLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        inactiveLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        listStack.add(inactiveLabel);
        inactiveList.setVisibleRowCount(6);
        inactiveList.setFont(ThemeManager.bodyFont(18));
        inactiveList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && inactiveList.getSelectedValue() != null) {
                activeList.clearSelection();
                onMemberSelected(inactiveList.getSelectedValue());
            }
        });
        JScrollPane inactiveScroll = new JScrollPane(inactiveList);
        inactiveScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        inactiveScroll.setPreferredSize(new Dimension(400, 180));
        inactiveScroll.setMaximumSize(new Dimension(400, 180));
        inactiveScroll.setBorder(BorderFactory.createLineBorder(ThemeManager.LINE_GRAY, 1));
        listStack.add(inactiveScroll);

        // listStack을 세로로도 가운데 오게 감쌈 (오른쪽 입력폼 영역이랑 비슷한 위치에 오도록)
        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(listStack);

        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setPreferredSize(new Dimension(420, 0));
        outer.add(centerWrap, BorderLayout.CENTER);
        return outer;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(ThemeManager.titleFont(15));
        label.setForeground(ThemeManager.MAIN_GREEN);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private static final int FORM_WIDTH = 640; // 제목/입력줄/버튼줄이 전부 이 너비로 딱 맞춰짐

    private JPanel buildFormPanel() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel title = new JLabel("회원 관리");
        title.setFont(ThemeManager.titleFont(40));
        title.setForeground(ThemeManager.TEXT_DARK);
        title.setHorizontalAlignment(SwingConstants.LEFT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setPreferredSize(new Dimension(FORM_WIDTH, 50));
        title.setMaximumSize(new Dimension(FORM_WIDTH, 50));
        content.add(title);
        content.add(Box.createVerticalStrut(60));

        content.add(formRow("이름", nameField));
        content.add(Box.createVerticalStrut(30));
        content.add(formRow("별명", nicknameField));
        content.add(Box.createVerticalStrut(30));
        content.add(formRow("성별", genderField));
        content.add(Box.createVerticalStrut(30));
        content.add(formRow("생년월일", birthField));
        content.add(Box.createVerticalStrut(40));

        ThemeManager.RoundedButton editBtn = greenButton("수정");
        ThemeManager.RoundedButton confirmBtn = greenButton("확인");
        ThemeManager.RoundedButton deactivateBtn = greenButton("비활성화");

        setFieldsEditable(true); // 처음엔 선택된 회원이 없는 "신규 등록" 상태라 바로 입력 가능하게 함

        editBtn.addActionListener(e -> setFieldsEditable(true));
        confirmBtn.addActionListener(e -> onSaveClicked());
        deactivateBtn.addActionListener(e -> onDeactivateClicked());

        // 버튼 3개가 폼 너비(FORM_WIDTH)를 꽉 채우며 균등하게 나눠 갖도록 GridLayout 사용
        JPanel buttonRow = new JPanel(new GridLayout(1, 3, 16, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonRow.setPreferredSize(new Dimension(FORM_WIDTH, 56));
        buttonRow.setMaximumSize(new Dimension(FORM_WIDTH, 56));
        buttonRow.add(editBtn);
        buttonRow.add(confirmBtn);
        buttonRow.add(deactivateBtn);
        content.add(buttonRow);

        // content를 감싸는 바깥 패널: GridBagLayout이라 안의 content가 가로/세로 다 가운데로 옴
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.add(content);
        return wrap;
    }

    private JPanel formRow(String labelText, JTextField field) {
        // 라벨은 왼쪽 고정폭, 입력창은 남은 공간을 다 채워서 전체 줄 너비가 FORM_WIDTH로 고정되게 함
        JPanel row = new JPanel(new BorderLayout(20, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        row.setPreferredSize(new Dimension(FORM_WIDTH, 44));
        row.setMaximumSize(new Dimension(FORM_WIDTH, 44));

        JLabel label = new JLabel(labelText);
        label.setFont(ThemeManager.titleFont(26));
        label.setForeground(ThemeManager.TEXT_DARK);
        label.setPreferredSize(new Dimension(140, 40));

        row.add(label, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private ThemeManager.RoundedButton greenButton(String text) {
        ThemeManager.RoundedButton btn = new ThemeManager.RoundedButton(text, ThemeManager.MAIN_GREEN, Color.WHITE);
        btn.setFont(ThemeManager.titleFont(18));
        return btn;
    }

    private void setFieldsEditable(boolean editable) {
        nameField.setEditable(editable);
        nicknameField.setEditable(editable);
        genderField.setEditable(editable);
        birthField.setEditable(editable);
    }

    /** 목록에서 회원 클릭 시 폼에 정보 채워넣기 */
    public void onMemberSelected(Elder m) {
        selectedElder = m;
        nameField.setText(m.getName());
        nicknameField.setText(m.getNickname());
        genderField.setText(m.getGender());
        birthField.setText(m.getBirthDate() != null ? m.getBirthDate().format(DATE_FORMAT) : "");
        setFieldsEditable(false);
    }

    /** "확인" 버튼: 선택된 회원 있으면 수정 저장, 없으면 신규 등록 */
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
            Elder newElder = new Elder(currentAdminId(), name, birthDate, gender, nickname, null);
            memberService.register(newElder);
        }

        setFieldsEditable(false);
        clearForm();
        reloadLists();
    }

    /** "비활성화" 버튼 */
    public void onDeactivateClicked() {
        if (selectedElder == null) {
            JOptionPane.showMessageDialog(this, "비활성화할 회원을 먼저 선택해주세요.",
                    "알림", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        memberService.deactivate(selectedElder.getSeniorId());
        clearForm();
        reloadLists();
    }

    private void clearForm() {
        selectedElder = null;
        nameField.setText("");
        nicknameField.setText("");
        genderField.setText("");
        birthField.setText("");
    }

    private void reloadLists() {
        activeModel.clear();
        inactiveModel.clear();
        List<Elder> active = memberService.getActiveMembers(currentAdminId());
        List<Elder> inactive = memberService.getInactiveMembers(currentAdminId());
        for (Elder e : active) activeModel.addElement(e);
        for (Elder e : inactive) inactiveModel.addElement(e);
    }
}
