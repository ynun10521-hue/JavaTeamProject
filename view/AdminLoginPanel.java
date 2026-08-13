package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class AdminLoginPanel extends JPanel {
    
    public AdminLoginPanel(MainFrame mainFrame) {
        // 1. 전체 패널을 세로(Y_AXIS) 정렬로 설정
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        
        // MainFrame에서 지정한 크림색 배경 적용
        setBackground(mainFrame.creamBg);

        // 위쪽 여백 (화면 최상단에서 살짝 띄우기)
        add(Box.createVerticalStrut(40));

        // 관리자 로그인
        JLabel titleLabel = new JLabel("관리자 로그인");
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 22));
        titleLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT); // 가운데 정렬
        add(titleLabel);

        add(Box.createVerticalStrut(35)); // 제목과 입력폼 사이 여백

        add(createFormRow("ID", new JTextField(15), mainFrame));
        add(Box.createVerticalStrut(15)); // 폼 사이 간격
        
        add(createFormRow("PW", new JTextField(15), mainFrame));
        add(Box.createVerticalStrut(15));
        
        add(createFormRow("시설번호", new JTextField(15), mainFrame));

        add(Box.createVerticalStrut(30));

        // [확인 버튼]
        JButton okButton = new JButton("확인");
        okButton.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        okButton.setBackground(mainFrame.mainGreen);
        okButton.setForeground(Color.WHITE);
        okButton.setFocusPainted(false);
        okButton.setAlignmentX(JButton.CENTER_ALIGNMENT);
        
        // 버튼 크기 고정
        okButton.setMaximumSize(new Dimension(100, 35));
        add(okButton);

        // 버튼 이벤트
        okButton.addActionListener(e -> {
            mainFrame.showScreen("DASHBOARD");
        });
    }

    /*라벨+텍스트필드 메서드*/
    private JPanel createFormRow(String labelText, JTextField textField, MainFrame mainFrame) {
        JPanel rowPanel = new JPanel();
        rowPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
        rowPanel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        label.setPreferredSize(new Dimension(70, 30));

        textField.setPreferredSize(new Dimension(180, 30));
        textField.setFont(new Font("맑은 고딕", Font.PLAIN, 14));

        rowPanel.add(label);
        rowPanel.add(textField);

        return rowPanel;
    }
}