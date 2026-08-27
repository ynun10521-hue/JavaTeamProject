package view;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class AdminSignupPanel extends JDialog {

    private CustomTextField idField = new CustomTextField();
    private CustomPasswordField pwField = new CustomPasswordField();
    private CustomPasswordField pwConfirmField = new CustomPasswordField();
    private CustomTextField nameField = new CustomTextField();
    private CustomTextField facilityField = new CustomTextField();

    // 중복확인 통과 여부를 기억할 자물쇠 변수
    private boolean isIdChecked = false;
    
    // DB 통신을 담당할 서비스 객체 생성 (AuthService 연동용)
    // private final service.AuthService authService = new service.AuthService();

    public AdminSignupPanel(MainFrame mainFrame) {
        super(mainFrame, "관리자 회원가입", true);

        setSize(480, 750);
        setLocationRelativeTo(mainFrame);
        setLayout(new BorderLayout());

        getContentPane().setBackground(ThemeManager.DARK_BG);

        JPanel marginPanel = new JPanel(new BorderLayout());
        marginPanel.setOpaque(false);
        marginPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 2, ThemeManager.ARC_LARGE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(35, 35, 35, 35));

        // --- 상단 타이틀 ---
        JLabel titleLabel = new JLabel("계정 만들기", SwingConstants.CENTER);
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 28));
        titleLabel.setForeground(ThemeManager.TEXT_DARK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(35));

        // 1. 아이디
        card.add(createLabel("아이디"));
        card.add(Box.createVerticalStrut(8));
        JPanel idPanel = new JPanel(new BorderLayout(10, 0));
        idPanel.setOpaque(false);
        idPanel.setMaximumSize(new Dimension(400, 42));
        idPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        idPanel.add(idField, BorderLayout.CENTER);

        ThemeManager.RoundedButton checkBtn = new ThemeManager.RoundedButton(
                "중복확인", ThemeManager.MAIN_GREEN_DARK, Color.WHITE);
        checkBtn.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        checkBtn.setPreferredSize(new Dimension(130, 42)); 
        checkBtn.addActionListener(e -> {
            String id = idField.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "아이디를 입력해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "사용 가능한 아이디입니다!", "확인", JOptionPane.INFORMATION_MESSAGE);
                isIdChecked = true;
                
                idField.setEditable(false);
                idField.setFocusable(false);
                idField.setForeground(new Color(130, 130, 130)); 
                idField.repaint(); 
                
                checkBtn.setText("확인완료");
                for (java.awt.event.ActionListener al : checkBtn.getActionListeners()) {
                    checkBtn.removeActionListener(al);
                }
            }
        });
        idPanel.add(checkBtn, BorderLayout.EAST);
        card.add(idPanel);
        card.add(Box.createVerticalStrut(15));

        // =======================================================
        // 2. 비밀번호 (실시간 보안 수준 표시 기능 추가)
        JPanel pwHeaderPanel = new JPanel(new BorderLayout());
        pwHeaderPanel.setOpaque(false);
        pwHeaderPanel.setMaximumSize(new Dimension(400, 20));
        pwHeaderPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        pwHeaderPanel.add(createLabel("비밀번호"), BorderLayout.WEST);
        
        // 보안 수준을 표시할 텍스트 라벨
        JLabel pwStrengthLabel = new JLabel("최소 8자 영문+숫자");
        pwStrengthLabel.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        pwStrengthLabel.setForeground(new Color(130, 130, 130));
        pwHeaderPanel.add(pwStrengthLabel, BorderLayout.EAST);
        
        card.add(pwHeaderPanel);
        card.add(Box.createVerticalStrut(8));
        card.add(pwField);
        card.add(Box.createVerticalStrut(15));
        
        // 🌟 실시간 타이핑 감지 리스너
        pwField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { updateStrength(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updateStrength(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updateStrength(); }

            private void updateStrength() {
                String pw = new String(pwField.getPassword());
                
                if (pw.isEmpty()) {
                    pwStrengthLabel.setText("최소 8자 영문+숫자");
                    pwStrengthLabel.setForeground(new Color(130, 130, 130));
                    return;
                }

                boolean hasLower = pw.matches(".*[a-z].*");
                boolean hasUpper = pw.matches(".*[A-Z].*");
                boolean hasNum = pw.matches(".*\\d.*");
                boolean hasSpecial = pw.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
                
                // 기본 조건(8자 이상, 영문+숫자) 미달 시
                if (pw.length() < 8 || (!hasLower && !hasUpper) || !hasNum) {
                    pwStrengthLabel.setText("보안 수준: 사용 불가");
                    pwStrengthLabel.setForeground(new Color(229, 57, 53)); // 빨간색
                    return;
                }

                int score = 0;
                if (hasLower) score++;
                if (hasUpper) score++;
                if (hasNum) score++;
                if (hasSpecial) score++;

                if (score == 4) { // 대+소+숫자+특수문자 (Admin1234@)
                    pwStrengthLabel.setText("보안 수준: 좋음");
                    pwStrengthLabel.setForeground(new Color(67, 160, 71)); // 초록색
                } else if (score == 3) { // 3가지 조합 (Admin1234)
                    pwStrengthLabel.setText("보안 수준: 보통");
                    pwStrengthLabel.setForeground(new Color(251, 140, 0)); // 주황색
                } else { // 2가지 조합 (admin1234)
                    pwStrengthLabel.setText("보안 수준: 부족");
                    pwStrengthLabel.setForeground(new Color(229, 57, 53)); // 빨간색
                }
            }
        });
        // =======================================================

        // 3. 비밀번호 확인
        card.add(createLabel("비밀번호 확인"));
        card.add(Box.createVerticalStrut(8));
        card.add(pwConfirmField);
        card.add(Box.createVerticalStrut(15));

        // 4. 이름
        card.add(createLabel("사용자명 (담당자)"));
        card.add(Box.createVerticalStrut(8));
        card.add(nameField);
        card.add(Box.createVerticalStrut(15));

        // 5. 시설번호
        card.add(createLabel("근무 기관 코드"));
        card.add(Box.createVerticalStrut(8));
        card.add(facilityField);
        card.add(Box.createVerticalStrut(35));

        // --- 하단 계정 만들기 버튼 ---
        ThemeManager.RoundedButton submitBtn = new ThemeManager.RoundedButton(
                "계정 만들기", ThemeManager.MAIN_GREEN, Color.WHITE);
        submitBtn.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        submitBtn.setMaximumSize(new Dimension(400, 48)); 
        submitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        submitBtn.addActionListener(e -> handleSignup());
        card.add(submitBtn);
        card.add(Box.createVerticalStrut(15));

        // --- 로그인 창으로 돌아가기 ---
        JLabel loginLink = new JLabel("이미 계정이 있나요? 로그인하세요");
        loginLink.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        loginLink.setForeground(new Color(110, 110, 110)); 
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linkPanel.setOpaque(false);
        linkPanel.setMaximumSize(new Dimension(400, 20));
        linkPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        linkPanel.add(loginLink);
        
        loginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { dispose(); }
            @Override
            public void mouseEntered(MouseEvent e) { loginLink.setText("<html><u>이미 계정이 있나요? 로그인하세요</u></html>"); }
            @Override
            public void mouseExited(MouseEvent e) { loginLink.setText("이미 계정이 있나요? 로그인하세요"); }
        });
        card.add(linkPanel);

        marginPanel.add(card, BorderLayout.CENTER);
        add(marginPanel, BorderLayout.CENTER);
    }

    private JPanel createLabel(String text) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(400, 20)); 
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel label = new JLabel("<html><span style='color:#333333;'>" + text + " </span><span style='color:#E53935;'>*</span></html>");
        label.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        panel.add(label);
        
        return panel;
    }

    private void handleSignup() {
        if (!isIdChecked) {
            JOptionPane.showMessageDialog(this, "아이디 중복확인을 먼저 진행해주세요.", "확인 필요", JOptionPane.WARNING_MESSAGE);
            idField.requestFocus();
            return;
        }

        String id = idField.getText().trim();
        String pw = new String(pwField.getPassword()).trim();
        String pwConfirm = new String(pwConfirmField.getPassword()).trim();
        String name = nameField.getText().trim();
        String facility = facilityField.getText().trim();

        if (pw.isEmpty() || pwConfirm.isEmpty() || name.isEmpty() || facility.isEmpty()) {
            JOptionPane.showMessageDialog(this, "모든 입력 항목을 빠짐없이 채워주세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // =======================================================
        // 특수문자는 필수가 아님! (최소 8자 이상, 영문+숫자 포함)
        String pwRegex = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$";
        
        if (!pw.matches(pwRegex)) {
            JOptionPane.showMessageDialog(this, 
                "비밀번호는 8자 이상이어야 하며, 영문과 숫자를 최소 1개씩 포함해야 합니다.", 
                "보안 경고", JOptionPane.WARNING_MESSAGE);
            pwField.setText(""); 
            pwConfirmField.setText("");
            pwField.requestFocus(); 
            return;
        }
        // =======================================================

        if (!pw.equals(pwConfirm)) {
            JOptionPane.showMessageDialog(this, "비밀번호와 비밀번호 확인이 일치하지 않습니다.", "비밀번호 불일치", JOptionPane.WARNING_MESSAGE);
            pwConfirmField.requestFocus();
            return;
        }

        // TODO: 실제 DB 등록 서비스 연동 (authService.signupAdmin(...) 호출)
        JOptionPane.showMessageDialog(this, name + " 관리자님, 환영합니다!", "가입 완료", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    // =========================================================================
    // 🎨 UI 커스텀 컴포넌트
    // =========================================================================

    class CustomTextField extends JTextField {
        public CustomTextField() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
            setFont(new Font("맑은 고딕", Font.PLAIN, 15));
            setMaximumSize(new Dimension(400, 42));
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (!isEditable()) {
                g2.setColor(new Color(230, 230, 230)); 
            } else {
                g2.setColor(Color.WHITE); 
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            
            g2.setColor(new Color(210, 210, 210));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            
            g2.dispose();
            super.paintComponent(g);
        }
    }

    class CustomPasswordField extends JPasswordField {
        public CustomPasswordField() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
            setFont(new Font("맑은 고딕", Font.PLAIN, 15));
            setMaximumSize(new Dimension(400, 42));
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            
            g2.setColor(new Color(210, 210, 210));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            
            g2.dispose();
            super.paintComponent(g);
        }
    }
}