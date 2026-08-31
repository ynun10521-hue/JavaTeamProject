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
    
    private boolean isAdminMode = true; 
    private JLabel titleLabel;
    private JLabel subTitleLabel;
    private JLabel idLabel;
    private JPanel facilityRowPanel;

    public AdminLoginPanel(MainFrame mainFrame) {
        setLayout(new GridBagLayout());
        setBackground(ThemeManager.DARK_BG);

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(80, 110, 80, 110));

        // ========================================================
        // 1. 타이틀 및 전환 버튼 영역
        // ========================================================
        titleLabel = new JLabel("관리자 로그인");
        titleLabel.setFont(ThemeManager.titleFont(36));
        ThemeManager.Responsive.registerFont(titleLabel);
        titleLabel.setForeground(ThemeManager.TEXT_DARK);

        subTitleLabel = new JLabel("시설 관리자 계정 정보를 입력해주세요");
        subTitleLabel.setFont(ThemeManager.bodyFont(15));
        ThemeManager.Responsive.registerFont(subTitleLabel);
        subTitleLabel.setForeground(new Color(110, 110, 110));

        ThemeManager.RoundedButton toggleModeBtn = new ThemeManager.RoundedButton(
                "보호자 로그인 전환", new Color(130, 130, 130), Color.WHITE);
        toggleModeBtn.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        
        // 버튼 가로 길이를 170으로 늘려서 글씨 찌그러짐 방지!
        toggleModeBtn.setPreferredSize(new Dimension(170, 36));

        JPanel titleWrap = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        titleWrap.add(titleLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.insets = new Insets(0, 15, 0, 0); 
        gbc.anchor = GridBagConstraints.CENTER; // 버튼 높낮이를 제목과 자연스럽게 맞춤
        titleWrap.add(toggleModeBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 0, 0, 0); // 제목과 부제목 사이 간격
        gbc.anchor = GridBagConstraints.WEST;
        titleWrap.add(subTitleLabel, gbc);

        titleWrap.setOpaque(false);
        titleWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // 상자 높이는 100으로 설정 (글씨 안 잘리면서 너무 붕 뜨지 않는 최적의 높이)
        Dimension titleWrapSize = new Dimension(500, 130); 
        titleWrap.setPreferredSize(titleWrapSize);
        card.add(titleWrap);

        card.add(Box.createVerticalStrut(30));

        // ========================================================
        // 2. 입력 폼 영역 
        // ========================================================
        idLabel = new JLabel("ID");
        card.add(createFormRow(idLabel, idField, 500));
        card.add(Box.createVerticalStrut(20));

        card.add(createPasswordRow("PW", pwField));
        card.add(Box.createVerticalStrut(20));

        JLabel facilityLabel = new JLabel("시설번호");
        facilityRowPanel = createFormRow(facilityLabel, facilityField, 500);
        card.add(facilityRowPanel);

        card.add(Box.createVerticalStrut(40));

        // ========================================================
        // 3. 버튼 영역
        // ========================================================
        ThemeManager.RoundedButton okButton = new ThemeManager.RoundedButton(
                "확인", ThemeManager.MAIN_GREEN, Color.WHITE);
        okButton.setFont(ThemeManager.titleFont(26));
        
        ThemeManager.RoundedButton signupButton = new ThemeManager.RoundedButton(
                "회원가입", ThemeManager.MAIN_GREEN_DARK, Color.WHITE);
        signupButton.setFont(ThemeManager.titleFont(26));
        
        JPanel buttonWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonWrap.setOpaque(false);
        buttonWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonWrap.setPreferredSize(new Dimension(500, 70));
        
        buttonWrap.add(signupButton);
        buttonWrap.add(okButton);
        card.add(buttonWrap);
        ((FlowLayout) buttonWrap.getLayout()).setAlignment(FlowLayout.CENTER);
        buttonWrap.setBorder(BorderFactory.createEmptyBorder(0, 150, 0, 0));
        
        // ========================================================
        // 4. 이벤트 리스너
        // ========================================================
        toggleModeBtn.addActionListener(e -> {
            isAdminMode = !isAdminMode;
            if (isAdminMode) {
                titleLabel.setText("관리자 로그인");
                subTitleLabel.setText("시설 관리자 계정 정보를 입력해주세요");
                toggleModeBtn.setText("보호자 로그인 전환");
                idLabel.setText("ID");
                facilityRowPanel.setVisible(true); 
                signupButton.setVisible(true);
                ((FlowLayout) buttonWrap.getLayout()).setAlignment(FlowLayout.CENTER);
                buttonWrap.setBorder(BorderFactory.createEmptyBorder(0, 150, 0, 0));
            } else {
                titleLabel.setText("보호자 로그인");
                subTitleLabel.setText("보호자 계정 정보를 입력해주세요");
                toggleModeBtn.setText("관리자 로그인 전환");
                idLabel.setText("전화번호");
                facilityRowPanel.setVisible(false); 
                signupButton.setVisible(false);((FlowLayout) buttonWrap.getLayout()).setAlignment(FlowLayout.RIGHT);
                buttonWrap.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 200)); 
                
            }
            idField.setText("");
            pwField.setText("");
            facilityField.setText("");
            idField.requestFocus();
            
            buttonWrap.revalidate();
            buttonWrap.repaint();
        });

        Runnable performLogin = () -> {
            String id = idField.getText().trim();
            String pw = new String(pwField.getPassword()).trim();
            String facilityNoText = facilityField.getText().trim();

            if (id.isEmpty() || pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "입력창을 모두 채워주세요.", "알림", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (isAdminMode) {
                try {
                    int adminId = authService.loginAdmin(id, pw, facilityNoText);
                    SessionContext.getInstance().setRole("ADMIN"); 
                    SessionContext.getInstance().setCurrentAdminId(adminId);
                    mainFrame.showScreen("DASHBOARD");
                } catch (AuthService.LoginException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "로그인 실패", JOptionPane.WARNING_MESSAGE);
                }
            } else {
                String guardianId = id;
                if (guardianId.matches("^[0-9]{11}$")) { 
                    guardianId = guardianId.substring(0, 3) + "-" + guardianId.substring(3, 7) + "-" + guardianId.substring(7);
                }

                java.util.Map<String, Object> guardianInfo = authService.loginGuardian(guardianId, pw);

                if (guardianInfo != null) {
                    String seniorName = (String) guardianInfo.get("senior_name");
                    int seniorId = (int) guardianInfo.get("senior_id");
                    int adminId = (int) guardianInfo.get("admin_id"); 

                    SessionContext.getInstance().setRole("GUARDIAN");
                    SessionContext.getInstance().setCurrentSeniorId(seniorId);
                    SessionContext.getInstance().setCurrentSeniorName(seniorName);
                    SessionContext.getInstance().setCurrentAdminId(adminId); 

                    JOptionPane.showMessageDialog(this, seniorName + " 어르신의 보호자님, 환영합니다!", "로그인 성공", JOptionPane.INFORMATION_MESSAGE);
                    mainFrame.showScreen("PERSONAL_STATS"); 
                } else {
                    JOptionPane.showMessageDialog(this, "전화번호 또는 비밀번호가 일치하지 않습니다.", "로그인 실패", JOptionPane.WARNING_MESSAGE);
                }
            }
        };

        Runnable loginSignup = () -> {
        	AdminSignupPanel popup = new AdminSignupPanel(mainFrame);
            popup.setVisible(true);
        };
        
        okButton.addActionListener(e -> performLogin.run());
        signupButton.addActionListener(e -> loginSignup.run());
        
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
    }

    private JPanel createFormRow(JLabel label, JTextField textField, int rowWidth) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        rowPanel.setOpaque(false);
        rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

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