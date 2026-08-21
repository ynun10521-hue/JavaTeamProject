package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;

import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class AdminLoginPanel extends JPanel {

    public AdminLoginPanel(MainFrame mainFrame) {
        // 바깥배경생성
        setLayout(new GridBagLayout());
        setBackground(ThemeManager.DARK_BG);

        // 로그인 폼을 감싸는 둥근 카드
        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(50, 70, 50, 70));

        // 관리자 로그인
        JLabel titleLabel = new JLabel("관리자 로그인");
        titleLabel.setFont(ThemeManager.titleFont(28));
        ThemeManager.Responsive.registerFont(titleLabel);
        titleLabel.setForeground(ThemeManager.TEXT_DARK);
        titleLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT); // 가운데 정렬
        card.add(titleLabel);

        card.add(Box.createVerticalStrut(35)); // 제목과 입력폼 사이 여백

        card.add(createFormRow("ID", new ThemeManager.RoundedTextField(15, ThemeManager.ARC_MID)));
        card.add(Box.createVerticalStrut(15)); // 폼 사이 간격

        card.add(createFormRow("PW", new ThemeManager.RoundedTextField(15, ThemeManager.ARC_MID)));
        card.add(Box.createVerticalStrut(15));

        card.add(createFormRow("시설번호", new ThemeManager.RoundedTextField(15, ThemeManager.ARC_MID)));

        card.add(Box.createVerticalStrut(30));

        // [확인 버튼] (각진 흰 버튼 대신 ThemeManager 공용 둥근 버튼으로 교체)
        ThemeManager.RoundedButton okButton = new ThemeManager.RoundedButton(
                "확인", ThemeManager.MAIN_GREEN, Color.WHITE);
        okButton.setFont(ThemeManager.titleFont(20));
        ThemeManager.Responsive.registerFont(okButton);
        okButton.setAlignmentX(ThemeManager.RoundedButton.CENTER_ALIGNMENT);
        card.add(okButton);

        // 버튼 이벤트
        okButton.addActionListener(e -> {
            mainFrame.showScreen("DASHBOARD");
        });

        add(card);
    }

    /*라벨+텍스트필드 메서드*/
    private JPanel createFormRow(String labelText, JTextField textField) {
        JPanel rowPanel = new JPanel();
        rowPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
        rowPanel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(ThemeManager.titleFont(18));
        ThemeManager.Responsive.registerFont(label);
        label.setForeground(ThemeManager.TEXT_DARK);
        label.setPreferredSize(new Dimension(80, 34));
        ThemeManager.Responsive.registerSize(label);

        textField.setPreferredSize(new Dimension(200, 34));
        ThemeManager.Responsive.registerSize(textField);
        textField.setFont(ThemeManager.bodyFont(16));
        ThemeManager.Responsive.registerFont(textField);

        rowPanel.add(label);
        rowPanel.add(textField);

        return rowPanel;
    }
}
