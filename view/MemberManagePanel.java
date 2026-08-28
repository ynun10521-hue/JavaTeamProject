package view;

import model.Elder;
import service.MemberService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;

public class MemberManagePanel extends JPanel {

    private final MainFrame mainFrame;
    private final MemberService memberService = new MemberService();

    private final DefaultListModel<Elder> activeModel = new DefaultListModel<>();
    private final DefaultListModel<Elder> inactiveModel = new DefaultListModel<>();
    private final JList<Elder> activeList = new JList<>(activeModel);
    private final JList<Elder> inactiveList = new JList<>(inactiveModel);

    private final JTextField nameField = new RoundedTextField(15);
    private final JTextField nicknameField = new RoundedTextField(15);

    private JToggleButton maleRadio;
    private JToggleButton femaleRadio;
    private ButtonGroup genderGroup;

    private JComboBox<Integer> yearBox;
    private JComboBox<Integer> monthBox;
    private JComboBox<Integer> dayBox;

    private JLabel profileImageLabel;
    private ThemeManager.RoundedButton selectImageBtn;
    private String currentAvatarFileName = null;

    private ThemeManager.RoundedButton toggleActiveBtn;
    private Elder selectedElder;
    private boolean isCreatingNew = false;

    private static final String PROFILE_DIR_PATH = "images/images.profiles";

    private int currentAdminId() {
        Integer id = SessionContext.getInstance().getCurrentAdminId();
        if (id == null) {
            System.err.println("[WARNING] 로그인된 관리자 ID가 없습니다!");
            return -1;
        }
        return id;
    }

    public MemberManagePanel(MainFrame mainFrame) {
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
        reloadLists();
    }

    // 왼쪽 리스트 패널
    private JPanel buildListPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel activeTitle = sectionLabel("활성");
        activeTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(activeTitle);
        panel.add(Box.createVerticalStrut(8)); // 간격 추가

        activeList.setVisibleRowCount(6);
        activeList.setFont(ThemeManager.bodyFont(20));
        activeList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && activeList.getSelectedValue() != null) {
                inactiveList.clearSelection();
                onMemberSelected(activeList.getSelectedValue());
            }
        });
        JScrollPane activeScroll = new JScrollPane(activeList);
        activeScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        activeScroll.setPreferredSize(new Dimension(400, 400));
        activeScroll.setMaximumSize(new Dimension(400, 400));
        panel.add(activeScroll);

        panel.add(Box.createVerticalStrut(20));

        JLabel inactiveTitle = sectionLabel("비활성");
        inactiveTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(inactiveTitle);
        panel.add(Box.createVerticalStrut(8)); // 간격 추가

        inactiveList.setVisibleRowCount(6);
        inactiveList.setFont(ThemeManager.bodyFont(20));
        inactiveList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && inactiveList.getSelectedValue() != null) {
                activeList.clearSelection();
                onMemberSelected(inactiveList.getSelectedValue());
            }
        });
        JScrollPane inactiveScroll = new JScrollPane(inactiveList); // 스크롤 페인 적용
        inactiveScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        inactiveScroll.setPreferredSize(new Dimension(400, 400));
        inactiveScroll.setMaximumSize(new Dimension(400, 400));
        panel.add(inactiveScroll);

        return panel;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(ThemeManager.titleFont(20));
        label.setForeground(ThemeManager.MAIN_GREEN);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    // 우측 회원 폼
    private JPanel buildFormPanel() {

        JPanel outerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        outerPanel.setOpaque(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("회원 관리", SwingConstants.CENTER);
        title.setFont(ThemeManager.titleFont(36));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(20));

        JPanel picRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        picRow.setOpaque(false);
        picRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel picLabel = new JLabel("사진");
        picLabel.setFont(ThemeManager.titleFont(20));
        picLabel.setForeground(ThemeManager.TEXT_DARK);
        picLabel.setPreferredSize(new Dimension(100, 34));
        picLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        profileImageLabel = new JLabel();
        profileImageLabel.setPreferredSize(new Dimension(110, 110));
        profileImageLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        profileImageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        selectImageBtn = new ThemeManager.RoundedButton("내 컴퓨터에서 찾기", Color.WHITE, ThemeManager.MAIN_GREEN);
        selectImageBtn.setFont(ThemeManager.titleFont(14));
        selectImageBtn.addActionListener(e -> chooseProfileImage());

        picRow.add(picLabel);
        picRow.add(profileImageLabel);
        picRow.add(selectImageBtn);
        panel.add(picRow);
        panel.add(Box.createVerticalStrut(18));

        panel.add(formRow("이름", nameField));
        panel.add(Box.createVerticalStrut(14));

        panel.add(formRow("별명", nicknameField));
        panel.add(Box.createVerticalStrut(14));

        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        genderPanel.setOpaque(false);
        maleRadio = new RoundedToggleButton("남성 (M)");
        femaleRadio = new RoundedToggleButton("여성 (F)");
        maleRadio.setOpaque(false);
        femaleRadio.setOpaque(false);
        maleRadio.setFont(ThemeManager.bodyFont(18));
        femaleRadio.setFont(ThemeManager.bodyFont(18));
        genderGroup = new ButtonGroup();
        genderGroup.add(maleRadio);
        genderGroup.add(femaleRadio);
        genderPanel.add(maleRadio);
        genderPanel.add(femaleRadio);

        panel.add(formRow("성별", genderPanel));
        panel.add(Box.createVerticalStrut(14));

        JPanel birthPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        birthPanel.setOpaque(false);

        int currentYear = LocalDate.now().getYear();
        Integer[] years = new Integer[100];
        for (int i = 0; i < 100; i++) years[i] = currentYear - i;

        Integer[] months = new Integer[12];
        for (int i = 0; i < 12; i++) months[i] = i + 1;

        Integer[] days = new Integer[31];
        for (int i = 0; i < 31; i++) days[i] = i + 1;

        yearBox = new JComboBox<>(years);
        monthBox = new JComboBox<>(months);
        dayBox = new JComboBox<>(days);

        yearBox.setFont(ThemeManager.bodyFont(17));
        monthBox.setFont(ThemeManager.bodyFont(17));
        dayBox.setFont(ThemeManager.bodyFont(17));

        birthPanel.add(yearBox);
        birthPanel.add(createDateLabel("년 "));
        birthPanel.add(monthBox);
        birthPanel.add(createDateLabel("월 "));
        birthPanel.add(dayBox);
        birthPanel.add(createDateLabel("일"));

        panel.add(formRow("생년월일", birthPanel));
        panel.add(Box.createVerticalStrut(26));

        ThemeManager.RoundedButton newBtn = greenButton("신규 추가");
        ThemeManager.RoundedButton editBtn = greenButton("수정");
        ThemeManager.RoundedButton deleteBtn = new ThemeManager.RoundedButton("삭제", ThemeManager.DF_RED, Color.WHITE);
        deleteBtn.setFont(ThemeManager.titleFont(20));
        ThemeManager.RoundedButton confirmBtn = greenButton("확인");
        toggleActiveBtn = greenButton("비활성화");
        ThemeManager.RoundedButton backBtn = new ThemeManager.RoundedButton("뒤로 가기", new Color(150, 150, 150), Color.WHITE);
        backBtn.setFont(ThemeManager.titleFont(20));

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
            mainFrame.showScreen("DASHBOARD"); // 대시보드 화면으로 이동
        });

        JPanel buttonRow = new JPanel(new GridLayout(2, 3, 16, 12));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT); // 🌟 버튼 그룹도 왼쪽 정렬
        buttonRow.add(newBtn);
        buttonRow.add(editBtn);
        buttonRow.add(deleteBtn);
        buttonRow.add(confirmBtn);
        buttonRow.add(toggleActiveBtn);
        buttonRow.add(backBtn);

        panel.add(buttonRow);

        outerPanel.add(panel);

        return outerPanel;
    }

    private JLabel createDateLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(ThemeManager.bodyFont(17));
        lbl.setForeground(ThemeManager.TEXT_DARK);
        return lbl;
    }

    private JPanel formRow(String labelText, JComponent comp) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText, SwingConstants.RIGHT);
        label.setFont(ThemeManager.titleFont(20));
        label.setForeground(ThemeManager.TEXT_DARK);
        label.setPreferredSize(new Dimension(100, 34));

        if (comp instanceof JTextField) {
            comp.setPreferredSize(new Dimension(420, 48));
            comp.setFont(ThemeManager.bodyFont(19));
        }

        row.add(label);
        row.add(comp);
        return row;
    }

    private ThemeManager.RoundedButton greenButton(String text) {
        ThemeManager.RoundedButton btn = new ThemeManager.RoundedButton(text, ThemeManager.MAIN_GREEN, Color.WHITE);
        btn.setFont(ThemeManager.titleFont(20));
        return btn;
    }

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
                Image scaledImg = originalIcon.getImage().getScaledInstance(110, 110, Image.SCALE_SMOOTH);
                profileImageLabel.setIcon(new ImageIcon(scaledImg));
                profileImageLabel.setText("");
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

        if ("M".equalsIgnoreCase(m.getGender())) maleRadio.setSelected(true);
        else if ("F".equalsIgnoreCase(m.getGender())) femaleRadio.setSelected(true);
        else genderGroup.clearSelection();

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

        String gender = maleRadio.isSelected() ? "M" : (femaleRadio.isSelected() ? "F" : "");
        if (gender.isEmpty()) {
            JOptionPane.showMessageDialog(this, "성별을 선택해주세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        }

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
        selectedElder.setActive(!selectedElder.isActive()); // 활성 상태 반전
        memberService.updateInfo(selectedElder); // 정보 업데이트
        clearForm();
        reloadLists();
    }

    private void clearForm() {
        selectedElder = null;
        isCreatingNew = false;
        currentAvatarFileName = null;

        nameField.setText("");
        nicknameField.setText("");
        genderGroup.clearSelection(); // 성별 선택 초기화
        yearBox.setSelectedIndex(0);  // 연도 초기화
        monthBox.setSelectedIndex(0); // 월 초기화
        dayBox.setSelectedIndex(0);   // 일 초기화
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

    private static class RoundedToggleButton extends JToggleButton {
        private static final int ARC = 12; // 캡슐형(999) 대신 모서리가 부드러운 12px 라운드로 변경

        RoundedToggleButton(String text) {
            super(text);
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setFont(ThemeManager.bodyFont(16)); // 폰트 크기 정돈
            setBorder(new EmptyBorder(8, 20, 8, 20)); // 여백 조절
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (!isEnabled()) {
                // 비활성 상태: 연한 회색 배경
                g2.setColor(new Color(242, 242, 238));
                setForeground(new Color(170, 170, 165));
            } else if (isSelected()) {
                // 선택된 상태: 메인 그린 + 텍스트 화이트
                g2.setColor(ThemeManager.MAIN_GREEN);
                setForeground(Color.WHITE);
            } else {
                // 기본 상태: 크림톤/화이트 카드 느낌의 배경
                g2.setColor(Color.WHITE);
                setForeground(ThemeManager.TEXT_DARK);
            }

            // 배경 채우기 (Arc를 12로 주어 세련된 카드 모서리 구현)
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), ARC, ARC));
            g2.dispose();

            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 테두리 색상: 선택됐을 때는 메인 그린, 평소에는 은은한 고급 테두리 톤 (#E3E0D7)
            g2.setColor(isSelected() ? ThemeManager.MAIN_GREEN : new Color(227, 224, 215));
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC));

            g2.dispose();
        }
    }

    private static class RoundedTextField extends JTextField {
        private static final int ARC = 16; // 테두리 둥글기 정도

        RoundedTextField(int columns) {
            super(columns);
            setOpaque(false);
            setBorder(new EmptyBorder(5, 12, 5, 12));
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

        int currentId = currentAdminId();

        System.out.println("👉 [DEBUG] MemberManagePanel addNotify() 실행 - 현재 적용된 adminId: " + currentId);

        if (currentId != -1) {
            reloadLists();
        } else {
            JOptionPane.showMessageDialog(this, "로그인 정보가 없습니다. 다시 로그인해주세요.", "경고", JOptionPane.WARNING_MESSAGE);
            mainFrame.showScreen("ADMIN_LOGIN");
        }
    }
}