package view;

import service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class AdminLoginPanel extends JPanel {

    private final AuthService authService = new AuthService();

    private final JTextField idField = new JTextField(15);
    private final JPasswordField pwField = new JPasswordField(15);
    private final JTextField facilityField = new JTextField(15);

    public AdminLoginPanel(MainFrame mainFrame) {
        setLayout(new GridBagLayout());
        setBackground(ThemeManager.DARK_BG);

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(80, 110, 80, 110));

        JLabel titleLabel = new JLabel("관리자 로그인");
        titleLabel.setFont(ThemeManager.titleFont(36));
        ThemeManager.Responsive.registerFont(titleLabel);
        titleLabel.setForeground(ThemeManager.TEXT_DARK);

        JLabel subTitleLabel = new JLabel("시설 관리자 계정 정보를 입력해주세요");
        subTitleLabel.setFont(ThemeManager.bodyFont(15));
        ThemeManager.Responsive.registerFont(subTitleLabel);
        subTitleLabel.setForeground(new Color(110, 110, 110));

        JPanel titleWrap = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        titleWrap.add(titleLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        titleWrap.add(subTitleLabel, gbc);

        titleWrap.setOpaque(false);
        titleWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension titleWrapSize = new Dimension(500, 65);
        titleWrap.setPreferredSize(titleWrapSize);
        ThemeManager.Responsive.registerSize(titleWrap);
        card.add(titleWrap);

        card.add(Box.createVerticalStrut(45));

        card.add(createFormRow("ID", idField, 500));
        card.add(Box.createVerticalStrut(20));

        card.add(createPasswordRow("PW", pwField));
        card.add(Box.createVerticalStrut(20));

        card.add(createFormRow("시설번호", facilityField, 500));

        card.add(Box.createVerticalStrut(40));

        ThemeManager.RoundedButton okButton = new ThemeManager.RoundedButton(
                "확인", ThemeManager.MAIN_GREEN, Color.WHITE);
        okButton.setFont(ThemeManager.titleFont(26));
        ThemeManager.Responsive.registerFont(okButton);
        
        ThemeManager.RoundedButton signupButton = new ThemeManager.RoundedButton(
                "회원가입", ThemeManager.MAIN_GREEN_DARK, Color.WHITE);
        signupButton.setFont(ThemeManager.titleFont(26));
        ThemeManager.Responsive.registerFont(signupButton);
        
        JPanel buttonWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonWrap.setOpaque(false);
        buttonWrap.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 3. 패널 크기 지정
        Dimension buttonWrapSize = new Dimension(500, 70);
        buttonWrap.setPreferredSize(buttonWrapSize);
        ThemeManager.Responsive.registerSize(buttonWrap);

        // 4. 하나의 패널에 두 버튼을 모두 추가
        buttonWrap.add(okButton);
        buttonWrap.add(signupButton);

        // 5. 최종적으로 card에 패널 추가
        card.add(buttonWrap);
        
     // 로그인 처리 동작 분리 (이 블록 하나만 남기세요!)
        Runnable performLogin = () -> {
            String id = idField.getText().trim();
            String pw = new String(pwField.getPassword()).trim();
            String facilityNoText = facilityField.getText().trim();

            if (id.isEmpty() || pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "ID와 비밀번호를 입력해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                // 1. 관리자 로그인 시도
                int adminId = authService.loginAdmin(id, pw, facilityNoText);
                SessionContext.getInstance().setRole("ADMIN"); 
                SessionContext.getInstance().setCurrentAdminId(adminId);
                mainFrame.showScreen("DASHBOARD");

            } catch (AuthService.LoginException ex) {
                // 2. 관리자 실패 시 -> 보호자 로그인 시도
                java.util.Map<String, Object> guardianInfo = authService.loginGuardian(id, pw);

                if (guardianInfo != null) {
                    String seniorName = (String) guardianInfo.get("senior_name");
                    int seniorId = (int) guardianInfo.get("senior_id");
                    int adminId = (int) guardianInfo.get("admin_id"); 

                    // 🌟 보호자 정보 세션에 완벽 저장!
                    SessionContext.getInstance().setRole("GUARDIAN");
                    SessionContext.getInstance().setCurrentSeniorId(seniorId);
                    SessionContext.getInstance().setCurrentSeniorName(seniorName);
                    SessionContext.getInstance().setCurrentAdminId(adminId); 

                    JOptionPane.showMessageDialog(this, seniorName + " 어르신의 보호자님, 환영합니다!", "로그인 성공", JOptionPane.INFORMATION_MESSAGE);
                    mainFrame.showScreen("PERSONAL_STATS"); 
                } else {
                    JOptionPane.showMessageDialog(this, "입력하신 계정 정보(관리자/보호자)가 일치하지 않습니다.", "로그인 실패", JOptionPane.WARNING_MESSAGE);
                }
            }
        };

        Runnable LoginSighup = () ->{
        	AdminSignupPanel popup = new AdminSignupPanel(mainFrame);
            popup.setVisible(true);
        };
        
        
        okButton.addActionListener(e -> performLogin.run());
        signupButton.addActionListener(e -> LoginSighup.run());
        
        
        // 엔터키 키 리스너 등록
        KeyAdapter enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin.run();
                }
            }
        };

        idField.addKeyListener(enterKeyListener);
        pwField.addKeyListener(enterKeyListener);
        facilityField.addKeyListener(enterKeyListener);

        add(card);

        card.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && card.isShowing()) {
                SwingUtilities.invokeLater(() -> {
                    card.revalidate();
                    card.repaint();
                });
            }
        });
    }

    /* 라벨 + 텍스트필드 메서드 */
    private JPanel createFormRow(String labelText, JTextField textField, int rowWidth) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        rowPanel.setOpaque(false);
        rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(ThemeManager.titleFont(24));
        ThemeManager.Responsive.registerFont(label);
        label.setForeground(ThemeManager.TEXT_DARK);
        label.setPreferredSize(new Dimension(100, 44));
        ThemeManager.Responsive.registerSize(label);

        textField.setFont(ThemeManager.bodyFont(20));
        ThemeManager.Responsive.registerFont(textField);

        JLayeredPane fieldWrap = ThemeManager.wrapFieldRounded(textField, 260, 44, ThemeManager.ARC_MID);
        ThemeManager.Responsive.registerSize(fieldWrap);

        rowPanel.add(label);
        rowPanel.add(fieldWrap);

        Dimension rowSize = new Dimension(rowWidth, 44);
        rowPanel.setPreferredSize(rowSize);
        ThemeManager.Responsive.registerSize(rowPanel);

        return rowPanel;
    }

    /* 비밀번호 전용 줄: 라벨 + 입력창 + 보기/숨기기 버튼 */
    private JPanel createPasswordRow(String labelText, JPasswordField pwField) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        rowPanel.setOpaque(false);
        rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(ThemeManager.titleFont(24));
        ThemeManager.Responsive.registerFont(label);
        label.setForeground(ThemeManager.TEXT_DARK);
        label.setPreferredSize(new Dimension(100, 44));
        ThemeManager.Responsive.registerSize(label);

        pwField.setFont(ThemeManager.bodyFont(20));
        ThemeManager.Responsive.registerFont(pwField);

        JLayeredPane fieldWrap = ThemeManager.wrapFieldRounded(pwField, 260, 44, ThemeManager.ARC_MID);
        ThemeManager.Responsive.registerSize(fieldWrap);

        char maskChar = pwField.getEchoChar();

        ThemeManager.RoundedButton toggleBtn = new ThemeManager.RoundedButton(
                "보기", ThemeManager.MAIN_GREEN, Color.WHITE);
        toggleBtn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        toggleBtn.setFont(ThemeManager.bodyFont(18));
        ThemeManager.Responsive.registerFont(toggleBtn);
        toggleBtn.setPreferredSize(new Dimension(95, 44));
        ThemeManager.Responsive.registerSize(toggleBtn);
        toggleBtn.addActionListener(e -> {
            if (pwField.getEchoChar() == 0) {
                pwField.setEchoChar(maskChar);
                toggleBtn.setText("보기");
            } else {
                pwField.setEchoChar((char) 0);
                toggleBtn.setText("숨기기");
            }
        });

        rowPanel.add(label);
        rowPanel.add(fieldWrap);
        rowPanel.add(toggleBtn);

        Dimension rowSize = new Dimension(500, 44);
        rowPanel.setPreferredSize(rowSize);
        ThemeManager.Responsive.registerSize(rowPanel);

        return rowPanel;
    }
}