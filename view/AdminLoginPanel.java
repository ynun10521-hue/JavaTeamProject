package view;

import service.AuthService;

import javax.swing.*;
import java.awt.*;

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

        // [수정] 카드 내 모든 요소의 X축 정렬 기준을 CENTER_ALIGNMENT로 통일
        JLabel titleLabel = new JLabel("관리자 로그인");
        titleLabel.setFont(ThemeManager.titleFont(36));
        ThemeManager.Responsive.registerFont(titleLabel);
        titleLabel.setForeground(ThemeManager.TEXT_DARK);

        JPanel titleWrap = new JPanel(new GridBagLayout());
        titleWrap.setOpaque(false);
        titleWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension titleWrapSize = new Dimension(500, 56); // PW 줄(가장 넓은 500)이랑 맞춰서, 그 폭 안에서 가운데 오게
        titleWrap.setPreferredSize(titleWrapSize);
        titleWrap.setMaximumSize(titleWrapSize);
        titleWrap.setMinimumSize(titleWrapSize);
        titleWrap.add(titleLabel);
        card.add(titleWrap);

        card.add(Box.createVerticalStrut(45));

        card.add(createFormRow("ID", idField, 390));
        card.add(Box.createVerticalStrut(20));

        card.add(createPasswordRow("PW", pwField)); // 비밀번호는 보기/숨기기 토글 버튼까지 같이 (줄 너비를 더 넓게 잡아서 버튼 자리까지 확보함)
        card.add(Box.createVerticalStrut(20));

        card.add(createFormRow("시설번호", facilityField, 390));

        card.add(Box.createVerticalStrut(40));

        ThemeManager.RoundedButton okButton = new ThemeManager.RoundedButton(
                "확인", ThemeManager.MAIN_GREEN, Color.WHITE);
        okButton.setFont(ThemeManager.titleFont(26));
        ThemeManager.Responsive.registerFont(okButton);

        JPanel okWrap = new JPanel(new GridBagLayout());
        okWrap.setOpaque(false);
        okWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension okWrapSize = new Dimension(500, 70); // PW 줄이랑 같은 폭으로 맞춰서 가운데 오게
        okWrap.setPreferredSize(okWrapSize);
        okWrap.setMaximumSize(okWrapSize);
        okWrap.setMinimumSize(okWrapSize);
        okWrap.add(okButton);
        card.add(okWrap);

        okButton.addActionListener(e -> {
            String id = idField.getText().trim();
            String pw = new String(pwField.getPassword()).trim();
            String facilityNo = facilityField.getText().trim();

            try {
                int adminId = authService.loginAdmin(id, pw, facilityNo);
                SessionContext.getInstance().setCurrentAdminId(adminId);
                mainFrame.showScreen("DASHBOARD");
            } catch (AuthService.LoginException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "로그인 실패", JOptionPane.WARNING_MESSAGE);
            }
        });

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

    /*라벨+텍스트필드 메서드 (rowWidth: 이 줄 전체가 차지할 고정 너비)*/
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

        // BoxLayout이 rowPanel의 크기를 구겨버리지 못하도록 Preferred Size 기반으로 MaximumSize 고정
        Dimension rowSize = new Dimension(rowWidth, 44);
        rowPanel.setPreferredSize(rowSize);
        rowPanel.setMaximumSize(rowSize);
        rowPanel.setMinimumSize(rowSize);

        return rowPanel;
    }

    /** 비밀번호 전용 줄: 라벨 + 입력창 + 보기/숨기기 토글 버튼. 버튼 자리까지 필요해서 다른 줄보다 너비를 더 넓게 잡음 */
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

        // 원래 마스킹 문자를 기억해뒀다가, "숨기기" 누르면 다시 그걸로 되돌림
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

        // ID/시설번호(390)보다 버튼 자리(95+간격15)만큼 더 넓게: 390 + 110 = 500
        Dimension rowSize = new Dimension(500, 44);
        rowPanel.setPreferredSize(rowSize);
        rowPanel.setMaximumSize(rowSize);
        rowPanel.setMinimumSize(rowSize);

        return rowPanel;
    }
}
