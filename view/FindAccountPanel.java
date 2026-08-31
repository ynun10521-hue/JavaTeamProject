package view;

import javax.swing.*;
import java.awt.*;

public class FindAccountPanel extends JDialog {

	private final service.AuthService authService = new service.AuthService();
	private JPanel cardPanel;
	private CardLayout cardLayout;

	// 상단 탭 버튼들
	private JButton findIdTabBtn;
	private JButton findPwTabBtn;
	private JButton findFacilityTabBtn;

	public FindAccountPanel(JFrame parentFrame) {
		super(parentFrame, "계정 정보 찾기", true);
		setSize(450, 500);
		setLocationRelativeTo(parentFrame);
		setLayout(new BorderLayout());
		getContentPane().setBackground(ThemeManager.CREAM_BG);

		// ==========================================
		// 1. 상단 탭 (아이디/비밀번호/시설번호)
		// ==========================================
		JPanel tabContainer = new JPanel(new GridLayout(1, 3));
		tabContainer.setPreferredSize(new Dimension(450, 50));

		findIdTabBtn = createTabButton("아이디 찾기", true);
		findPwTabBtn = createTabButton("비밀번호 찾기", false);
		findFacilityTabBtn = createTabButton("시설번호 찾기", false);

		tabContainer.add(findIdTabBtn);
		tabContainer.add(findPwTabBtn);
		tabContainer.add(findFacilityTabBtn);
		add(tabContainer, BorderLayout.NORTH);

		// ==========================================
		// 2. 카드 레이아웃 (탭 클릭 시 화면 전환)
		// ==========================================
		cardLayout = new CardLayout();
		cardPanel = new JPanel(cardLayout);
		cardPanel.setBackground(ThemeManager.CREAM_BG);
		cardPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 20, 40));

		cardPanel.add(createFindIdPanel(), "FIND_ID");
		cardPanel.add(createFindPwPanel(), "FIND_PW");
		cardPanel.add(createFindFacilityPanel(), "FIND_FACILITY");

		add(cardPanel, BorderLayout.CENTER);

		// 탭 버튼 클릭 이벤트 (색상 변경 및 화면 전환)
		findIdTabBtn.addActionListener(e -> switchTab("FIND_ID", findIdTabBtn));
		findPwTabBtn.addActionListener(e -> switchTab("FIND_PW", findPwTabBtn));
		findFacilityTabBtn.addActionListener(e -> switchTab("FIND_FACILITY", findFacilityTabBtn));
	}

	// 탭 버튼 생성 도우미
	private JButton createTabButton(String text, boolean isSelected) {
		JButton btn = new JButton(text);
		btn.setFont(new Font("맑은 고딕", Font.BOLD, 14));
		btn.setFocusPainted(false);
		btn.setBorderPainted(false);
		if (isSelected) {
			btn.setBackground(ThemeManager.MAIN_GREEN);
			btn.setForeground(Color.WHITE);
		} else {
			btn.setBackground(Color.LIGHT_GRAY);
			btn.setForeground(Color.DARK_GRAY);
		}
		return btn;
	}

	// 탭 전환 로직
	private void switchTab(String cardName, JButton selectedBtn) {
		cardLayout.show(cardPanel, cardName);

		findIdTabBtn.setBackground(Color.LIGHT_GRAY);
		findIdTabBtn.setForeground(Color.DARK_GRAY);
		findPwTabBtn.setBackground(Color.LIGHT_GRAY);
		findPwTabBtn.setForeground(Color.DARK_GRAY);
		findFacilityTabBtn.setBackground(Color.LIGHT_GRAY);
		findFacilityTabBtn.setForeground(Color.DARK_GRAY);

		selectedBtn.setBackground(ThemeManager.MAIN_GREEN);
		selectedBtn.setForeground(Color.WHITE);
	}

	// ==========================================
    // 3. 아이디 찾기 패널
    // ==========================================
    private JPanel createFindIdPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 0, 15));
        panel.setOpaque(false);
        
        JTextField nameField = new JTextField();
        JTextField facilityNoField = new JTextField();
        JTextField facilityNameField = new JTextField();

        panel.add(createInputRow("이름", nameField));
        panel.add(createInputRow("시설번호", facilityNoField));
        panel.add(createInputRow("시설명", facilityNameField));
        
        ThemeManager.RoundedButton submitBtn = new ThemeManager.RoundedButton("아이디 찾기", ThemeManager.MAIN_GREEN, Color.WHITE);
        submitBtn.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        
        submitBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String facNoStr = facilityNoField.getText().trim();
            String facName = facilityNameField.getText().trim();

            if (name.isEmpty() || facNoStr.isEmpty() || facName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "모든 정보를 입력해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int adminId = Integer.parseInt(facNoStr);
                String foundId = authService.findLoginId(name, adminId, facName);

                if (foundId != null) {
                    JOptionPane.showMessageDialog(this, "일치하는 아이디는 [ " + foundId + " ] 입니다.", "조회 성공", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "일치하는 회원 정보가 없습니다.", "조회 실패", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "시설번호는 숫자로만 입력해주세요.", "입력 오류", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        btnPanel.add(submitBtn);
        panel.add(btnPanel);
        
        return panel;
    }

    // ==========================================
    // 4. 비밀번호 찾기 (변경) 패널
    // ==========================================
    private JPanel createFindPwPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 0, 15));
        panel.setOpaque(false);
        
        JTextField nameField = new JTextField();
        JTextField idField = new JTextField();
        JTextField facilityNoField = new JTextField();

        panel.add(createInputRow("이름", nameField));
        panel.add(createInputRow("아이디", idField));
        panel.add(createInputRow("시설번호", facilityNoField));
        
        ThemeManager.RoundedButton submitBtn = new ThemeManager.RoundedButton("비밀번호 변경", ThemeManager.MAIN_GREEN, Color.WHITE);
        submitBtn.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        
        submitBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String id = idField.getText().trim();
            String facNoStr = facilityNoField.getText().trim();

            if (name.isEmpty() || id.isEmpty() || facNoStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "모든 정보를 입력해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int adminId = Integer.parseInt(facNoStr);
                boolean isVerified = authService.verifyAdminForPwReset(name, id, adminId);

                if (isVerified) {
                    String newPw = JOptionPane.showInputDialog(this, "정보가 확인되었습니다.\n새로운 비밀번호를 입력해주세요.", "비밀번호 변경", JOptionPane.PLAIN_MESSAGE);
                    if (newPw != null && !newPw.trim().isEmpty()) {
                        if (authService.updatePassword(id, newPw.trim())) {
                            JOptionPane.showMessageDialog(this, "비밀번호가 성공적으로 변경되었습니다.", "변경 완료", JOptionPane.INFORMATION_MESSAGE);
                            dispose();
                        } else {
                            JOptionPane.showMessageDialog(this, "비밀번호 변경에 실패했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "일치하는 회원 정보가 없습니다.", "인증 실패", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "시설번호는 숫자로만 입력해주세요.", "입력 오류", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        btnPanel.add(submitBtn);
        panel.add(btnPanel);
        
        return panel;
    }

    // ==========================================
    // 5. 시설번호 찾기 패널
    // ==========================================
    private JPanel createFindFacilityPanel() {
        // 입력창 3개 + 버튼 1개 = 4행으로 변경
        JPanel panel = new JPanel(new GridLayout(4, 1, 0, 15));
        panel.setOpaque(false);
        
        JTextField idField = new JTextField();
        JPasswordField pwField = new JPasswordField();
        JTextField facilityNameField = new JTextField(); // 시설명 입력창 추가

        panel.add(createInputRow("아이디", idField));
        panel.add(createInputRow("비밀번호", pwField));
        panel.add(createInputRow("시설명", facilityNameField)); 
        
        ThemeManager.RoundedButton submitBtn = new ThemeManager.RoundedButton("시설번호 조회", ThemeManager.MAIN_GREEN, Color.WHITE);
        submitBtn.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        
        submitBtn.addActionListener(e -> {
            String id = idField.getText().trim();
            String pw = new String(pwField.getPassword()).trim();
            String facName = facilityNameField.getText().trim();

            if (id.isEmpty() || pw.isEmpty() || facName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "모든 정보를 입력해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 서비스 호출 시 시설명 함께 전달
            Integer foundFacilityNo = authService.findFacilityNo(id, pw, facName);

            if (foundFacilityNo != null) {
                JOptionPane.showMessageDialog(this, facName + "의 시설번호는 [ " + foundFacilityNo + " ]번 입니다.", "조회 성공", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "입력하신 정보와 일치하는 시설이 없습니다.", "조회 실패", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        btnPanel.add(submitBtn);
        panel.add(btnPanel);
        
        return panel;
    }

	// 입력창 생성 헬퍼
    private JPanel createInputRow(String labelText, JTextField field) {
        // 1. FlowLayout을 사용하여 위아래로 무식하게 늘어나는 현상 방지
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        row.setOpaque(false);
        
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        label.setPreferredSize(new Dimension(70, 35)); // 라벨 높이를 입력창과 맞춤
        
        field.setFont(new Font("맑은 고딕", Font.PLAIN, 15));
        
        // 2. 메인 화면과 동일한 둥근 테두리 래퍼 적용 (가로 230, 세로 44 고정)
        JLayeredPane fieldWrap = ThemeManager.wrapFieldRounded(field, 230, 35, ThemeManager.ARC_MID);
        
        row.add(label);
        row.add(fieldWrap);
        
        return row;
    }
}