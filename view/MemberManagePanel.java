package view;

import model.Elder;
import service.MemberService;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;

/**
 * S-03 회원 관리 화면 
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
    
    // 🌟 성별 라디오 버튼
    private JRadioButton maleRadio;
    private JRadioButton femaleRadio;
    private ButtonGroup genderGroup;

    // 🌟 생년월일 콤보박스
    private JComboBox<Integer> yearBox;
    private JComboBox<Integer> monthBox;
    private JComboBox<Integer> dayBox;

    private JLabel profileImageLabel;
    private JButton selectImageBtn;
    private String currentAvatarFileName = null; 

    private ThemeManager.RoundedButton toggleActiveBtn; 
    private Elder selectedElder; 
    private boolean isCreatingNew = false; 
    
    private static final String PROFILE_DIR_PATH = "images/images.profiles";

    private int currentAdminId() {
        Integer id = SessionContext.getInstance().getCurrentAdminId();
        return id != null ? id : 1;
    }

    public MemberManagePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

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
        activeList.setFont(ThemeManager.bodyFont(16)); 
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
        panel.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 0));

        JLabel title = new JLabel("회원 관리");
        title.setFont(ThemeManager.titleFont(28));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(20));

        JPanel picRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        picRow.setOpaque(false);
        picRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel picLabel = new JLabel("사진");
        picLabel.setFont(ThemeManager.titleFont(18));
        picLabel.setForeground(ThemeManager.TEXT_DARK);
        picLabel.setPreferredSize(new Dimension(80, 30));
        
        profileImageLabel = new JLabel();
        profileImageLabel.setPreferredSize(new Dimension(100, 100));
        profileImageLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        profileImageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        selectImageBtn = new JButton("내 컴퓨터에서 찾기");
        selectImageBtn.setFont(ThemeManager.bodyFont(14));
        selectImageBtn.addActionListener(e -> chooseProfileImage());
        
        picRow.add(picLabel);
        picRow.add(profileImageLabel);
        picRow.add(selectImageBtn);
        panel.add(picRow);
        panel.add(Box.createVerticalStrut(15));

        // 입력 폼
        panel.add(formRow("이름", nameField));
        panel.add(Box.createVerticalStrut(15));
        panel.add(formRow("별명", nicknameField));
        panel.add(Box.createVerticalStrut(15));
        
        // 🌟 성별 패널 (라디오 버튼) 생성
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        genderPanel.setOpaque(false);
        maleRadio = new JRadioButton("남성 (M)");
        femaleRadio = new JRadioButton("여성 (F)");
        maleRadio.setOpaque(false); femaleRadio.setOpaque(false);
        maleRadio.setFont(ThemeManager.bodyFont(16));
        femaleRadio.setFont(ThemeManager.bodyFont(16));
        genderGroup = new ButtonGroup();
        genderGroup.add(maleRadio);
        genderGroup.add(femaleRadio);
        genderPanel.add(maleRadio);
        genderPanel.add(femaleRadio);
        panel.add(formRow("성별", genderPanel));
        panel.add(Box.createVerticalStrut(15));
        
        // 🌟 생년월일 패널 (콤보박스) 생성
        JPanel birthPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        birthPanel.setOpaque(false);
        
        int currentYear = LocalDate.now().getYear();
        Integer[] years = new Integer[100];
        for (int i = 0; i < 100; i++) years[i] = currentYear - i;
        yearBox = new JComboBox<>(years);
        
        Integer[] months = new Integer[12];
        for (int i = 0; i < 12; i++) months[i] = i + 1;
        monthBox = new JComboBox<>(months);
        
        Integer[] days = new Integer[31];
        for (int i = 0; i < 31; i++) days[i] = i + 1;
        dayBox = new JComboBox<>(days);
        
        yearBox.setFont(ThemeManager.bodyFont(14));
        monthBox.setFont(ThemeManager.bodyFont(14));
        dayBox.setFont(ThemeManager.bodyFont(14));
        
        birthPanel.add(yearBox);
        birthPanel.add(createDateLabel("년 "));
        birthPanel.add(monthBox);
        birthPanel.add(createDateLabel("월 "));
        birthPanel.add(dayBox);
        birthPanel.add(createDateLabel("일"));
        
        panel.add(formRow("생년월일", birthPanel));
        panel.add(Box.createVerticalStrut(30));

        ThemeManager.RoundedButton newBtn = greenButton("신규 추가");
        ThemeManager.RoundedButton editBtn = greenButton("수정");
        ThemeManager.RoundedButton deleteBtn = new ThemeManager.RoundedButton("삭제", ThemeManager.DF_RED, Color.WHITE); 
        deleteBtn.setFont(ThemeManager.titleFont(16));
        ThemeManager.RoundedButton confirmBtn = greenButton("확인");
        toggleActiveBtn = greenButton("비활성화");
        ThemeManager.RoundedButton backBtn = new ThemeManager.RoundedButton("뒤로 가기", new Color(150, 150, 150), Color.WHITE);
        backBtn.setFont(ThemeManager.titleFont(16));

        setFieldsEditable(false); 

        newBtn.addActionListener(e -> {
            clearForm();
            isCreatingNew = true; 
            setFieldsEditable(true);
            JOptionPane.showMessageDialog(this, "새로운 회원 정보를 입력한 뒤 '확인'을 눌러주세요.", "신규 추가", JOptionPane.INFORMATION_MESSAGE);
        });

        editBtn.addActionListener(e -> {
            if (selectedElder == null) {
                JOptionPane.showMessageDialog(this, "수정할 회원을 목록에서 먼저 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
                return;
            }
            isCreatingNew = false; 
            setFieldsEditable(true);
        });

        deleteBtn.addActionListener(e -> onDeleteClicked());
        confirmBtn.addActionListener(e -> onSaveClicked());
        toggleActiveBtn.addActionListener(e -> onToggleActiveClicked());
        backBtn.addActionListener(e -> {
            clearForm();
            mainFrame.showScreen("DASHBOARD");
        });

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.add(newBtn); 
        buttonRow.add(editBtn);
        buttonRow.add(deleteBtn);
        buttonRow.add(confirmBtn);
        buttonRow.add(toggleActiveBtn);
        buttonRow.add(backBtn);
        
        panel.add(buttonRow);
        return panel;
    }

    private JLabel createDateLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(ThemeManager.bodyFont(16));
        lbl.setForeground(ThemeManager.TEXT_DARK);
        return lbl;
    }

    // 🌟 텍스트 필드나 패널을 유연하게 담을 수 있도록 JComponent로 변경
    private JPanel formRow(String labelText, JComponent comp) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel label = new JLabel(labelText);
        label.setFont(ThemeManager.titleFont(18));
        label.setForeground(ThemeManager.TEXT_DARK);
        label.setPreferredSize(new Dimension(80, 30));
        
        if (comp instanceof JTextField) {
            comp.setPreferredSize(new Dimension(260, 34));
            comp.setFont(ThemeManager.bodyFont(16));
        }
        
        row.add(label);
        row.add(comp);
        return row;
    }

    private ThemeManager.RoundedButton greenButton(String text) {
        ThemeManager.RoundedButton btn = new ThemeManager.RoundedButton(text, ThemeManager.MAIN_GREEN, Color.WHITE);
        btn.setFont(ThemeManager.titleFont(16));
        return btn;
    }

    // 🌟 입력 필드 활성/비활성 제어 (라디오 버튼과 콤보박스 포함)
    private void setFieldsEditable(boolean editable) {
        nameField.setEditable(editable);
        nicknameField.setEditable(editable);
        selectImageBtn.setEnabled(editable); 
        maleRadio.setEnabled(editable);
        femaleRadio.setEnabled(editable);
        yearBox.setEnabled(editable);
        monthBox.setEnabled(editable);
        dayBox.setEnabled(editable);
    }

    private void chooseProfileImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("프로필 사진 선택");
        chooser.setFileFilter(new FileNameExtensionFilter("이미지 파일 (JPG, PNG)", "jpg", "jpeg", "png"));
        
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            try {
                File dir = new File(PROFILE_DIR_PATH);
                if (!dir.exists()) dir.mkdirs(); 
                
                String ext = "";
                int i = selectedFile.getName().lastIndexOf('.');
                if (i > 0) ext = selectedFile.getName().substring(i);
                String newFileName = "avatar_" + System.currentTimeMillis() + ext;
                
                File destFile = new File(dir, newFileName);
                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                
                currentAvatarFileName = newFileName;
                loadProfileImage(currentAvatarFileName);
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "사진을 가져오는 중 오류가 발생했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    private void loadProfileImage(String fileName) {
        if (fileName != null && !fileName.isBlank()) {
            File imgFile = new File(PROFILE_DIR_PATH, fileName);
            if (imgFile.exists()) {
                ImageIcon originalIcon = new ImageIcon(imgFile.getAbsolutePath());
                Image scaledImg = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                profileImageLabel.setIcon(new ImageIcon(scaledImg));
                return;
            }
        }
        profileImageLabel.setIcon(null); 
        profileImageLabel.setText("No Image");
    }

    public void onMemberSelected(Elder m) {
        selectedElder = m;
        isCreatingNew = false; 
        
        nameField.setText(m.getName());
        nicknameField.setText(m.getNickname());
        
        // 🌟 성별 세팅
        if ("M".equalsIgnoreCase(m.getGender())) maleRadio.setSelected(true);
        else if ("F".equalsIgnoreCase(m.getGender())) femaleRadio.setSelected(true);
        else genderGroup.clearSelection();
        
        // 🌟 생년월일 세팅
        if (m.getBirthDate() != null) {
            yearBox.setSelectedItem(m.getBirthDate().getYear());
            monthBox.setSelectedItem(m.getBirthDate().getMonthValue());
            dayBox.setSelectedItem(m.getBirthDate().getDayOfMonth());
        } else {
            yearBox.setSelectedIndex(0);
            monthBox.setSelectedIndex(0);
            dayBox.setSelectedIndex(0);
        }
        
        currentAvatarFileName = m.getProfileAvatar();
        profileImageLabel.setText(""); 
        loadProfileImage(currentAvatarFileName);
        
        setFieldsEditable(false);
        toggleActiveBtn.setText(m.isActive() ? "비활성화" : "활성화");
    }
    
    public void onSaveClicked() {
        if (!isCreatingNew && selectedElder == null) {
            JOptionPane.showMessageDialog(this, "선택된 회원이 없습니다.\n새 회원을 등록하시려면 '신규 추가' 버튼을 먼저 눌러주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = nameField.getText().trim();
        String nickname = nicknameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "이름을 입력해주세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 🌟 성별 추출
        String gender = maleRadio.isSelected() ? "M" : (femaleRadio.isSelected() ? "F" : "");
        if (gender.isEmpty()) {
            JOptionPane.showMessageDialog(this, "성별을 선택해주세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 🌟 생년월일 유효성 검사 (예: 2월 30일 차단)
        LocalDate birthDate = null;
        try {
            int y = (Integer) yearBox.getSelectedItem();
            int m = (Integer) monthBox.getSelectedItem();
            int d = (Integer) dayBox.getSelectedItem();
            birthDate = LocalDate.of(y, m, d);
        } catch (DateTimeException ex) {
            JOptionPane.showMessageDialog(this, "유효하지 않은 날짜입니다. 달력을 다시 확인해주세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (isCreatingNew) {
            Elder newElder = new Elder(currentAdminId(), name, birthDate, gender, nickname, currentAvatarFileName);
            memberService.register(newElder);
            JOptionPane.showMessageDialog(this, "신규 회원이 성공적으로 등록되었습니다.");
        } else {
            selectedElder.setName(name);
            selectedElder.setNickname(nickname);
            selectedElder.setGender(gender);
            selectedElder.setBirthDate(birthDate);
            selectedElder.setProfileAvatar(currentAvatarFileName); 
            memberService.updateInfo(selectedElder);
            JOptionPane.showMessageDialog(this, "회원 정보가 수정되었습니다.");
        }

        isCreatingNew = false;
        setFieldsEditable(false);
        clearForm();
        reloadLists();
    }

    public void onDeleteClicked() {
        if (selectedElder == null) {
            JOptionPane.showMessageDialog(this, "삭제할 회원을 먼저 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
                "정말로 이 회원을 삭제하시겠습니까?\n(프로필 사진 파일과 기록도 함께 삭제될 수 있습니다)", 
                "회원 삭제 확인", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                
        if (confirm == JOptionPane.YES_OPTION) {
            if (selectedElder.getProfileAvatar() != null && !selectedElder.getProfileAvatar().isBlank()) {
                File imgFile = new File(PROFILE_DIR_PATH, selectedElder.getProfileAvatar());
                if (imgFile.exists()) {
                    imgFile.delete(); 
                }
            }
            
            memberService.deleteMember(selectedElder.getSeniorId());
            
            JOptionPane.showMessageDialog(this, "회원이 삭제되었습니다.");
            clearForm();
            reloadLists();
        }
    }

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
        isCreatingNew = false; 
        currentAvatarFileName = null; 
        
        nameField.setText("");
        nicknameField.setText("");
        genderGroup.clearSelection(); // 🌟 성별 선택 초기화
        yearBox.setSelectedIndex(0);  // 🌟 연도 초기화
        monthBox.setSelectedIndex(0); // 🌟 월 초기화
        dayBox.setSelectedIndex(0);   // 🌟 일 초기화
        toggleActiveBtn.setText("비활성화");
        
        profileImageLabel.setIcon(null);
        profileImageLabel.setText("No Image");
        
        activeList.clearSelection();
        inactiveList.clearSelection();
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