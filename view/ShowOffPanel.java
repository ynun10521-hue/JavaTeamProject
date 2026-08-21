package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ShowOffPanel extends JPanel {

    public ShowOffPanel(MainFrame mainFrame) {
        // 전체 패널 설정 (좌우 배치를 위해 BorderLayout 사용)
        setLayout(new BorderLayout());
        setBackground(new Color(245, 242, 235)); // 배경색 (이미지와 유사한 연한 베이지톤)
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // 1. 좌측: 사용자 목록 영역 (JList 또는 커스텀 패널 활용)
        JPanel leftPanel = createLeftPanel();

        // 2. 우측: 자랑하기 타이틀 및 상자(카드) 영역
        JPanel rightPanel = createRightPanel();

        // 좌우 영역을 감싸는 분할 패널
        JPanel centerContainer = new JPanel(new GridLayout(1, 2, 30, 0));
        centerContainer.setOpaque(false);
        centerContainer.add(leftPanel);
        centerContainer.add(rightPanel);

        add(centerContainer, BorderLayout.CENTER);
    }

    // 좌측 목록 패널 생성
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)));

        // 임시 리스트 데이터 (활성 / 비활성)
        String[] data = {"-----------활성-----------", "이순자", " ", "-----------비활성-----------", "정덕배"};
        JList<String> list = new JList<>(data);
        list.setFont(new Font("SansSerif", Font.BOLD, 14));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setSelectedIndex(1); // '이순자' 기본 선택 느낌

        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setBorder(null);

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    // 우측 콘텐츠 패널 생성
    private JPanel createRightPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        // 상단 타이틀
        JLabel titleLabel = new JLabel("자랑하기");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 상장 생성 버튼
        JButton createBtn = new JButton("상장 생성");
        createBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        createBtn.setForeground(new Color(34, 112, 63));
        createBtn.setBackground(new Color(230, 245, 235));
        createBtn.setFocusPainted(false);
        createBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        createBtn.setMaximumSize(new Dimension(120, 35));

        // 인증서(상장) 카드 미리보기 패널
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));
        cardPanel.setMaximumSize(new Dimension(280, 340));
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 카드 내부 내용 (이미지 및 텍스트 렌더링 영역)
        JLabel imgPlaceholder = new JLabel("👑 (할머니 캐릭터 이미지)", JLabel.CENTER);
        imgPlaceholder.setFont(new Font("SansSerif", Font.PLAIN, 12));
        imgPlaceholder.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel infoLabel = new JLabel("<html><div style='text-align: center;'>20대 청춘 두뇌!<br>인지등급 A급<br><b>이순자님</b></div></html>");
        infoLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(imgPlaceholder);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(infoLabel);
        cardPanel.add(Box.createVerticalStrut(20));

        // 전체 우측 패널에 컴포넌트 조립
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(createBtn);
        panel.add(Box.createVerticalStrut(20));
        panel.add(cardPanel);

        return panel;
    }
}