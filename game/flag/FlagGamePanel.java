package game.flag;

import view.MainFrame;

import javax.swing.*;
import java.awt.*;

public class FlagGamePanel extends JPanel {
    private MainFrame mainFrame;
    private JLabel statusLabel;

    public FlagGamePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(250, 248, 242));

        // 상단 타이틀
        JLabel titleLabel = new JLabel("청기 백기 게임", JLabel.CENTER);
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        // 중앙 상태 표시 (지시 사항)
        statusLabel = new JLabel("청기 올려! 백기 내리지 마!", JLabel.CENTER);
        statusLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        add(statusLabel, BorderLayout.CENTER);

        // 하단 버튼 영역 (청기/백기 조작 또는 뒤로가기)
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(250, 248, 242));

        JButton blueButton = new JButton("청기 조작");
        JButton whiteButton = new JButton("백기 조작");
        JButton backButton = new JButton("게임 선택으로 돌아가기");

        buttonPanel.add(blueButton);
        buttonPanel.add(whiteButton);
        buttonPanel.add(backButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // 뒤로 가기 버튼 이벤트 (GameSelectPanel로 이동)
        backButton.addActionListener(e -> mainFrame.showScreen("GAME_SELECT"));

        // 임시 버튼 이벤트
        blueButton.addActionListener(e -> statusLabel.setText("청기 버튼 클릭됨!"));
        whiteButton.addActionListener(e -> statusLabel.setText("백기 버튼 클릭됨!"));
    }
}