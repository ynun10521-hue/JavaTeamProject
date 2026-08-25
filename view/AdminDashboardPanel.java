package view;

import java.awt.*;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class AdminDashboardPanel extends JPanel {

    public AdminDashboardPanel(MainFrame mainFrame) {
        // 바깥배경생성
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 전체를 크림색 둥근 카드로 감쌈
        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        // 1. 버튼 6개를 그리드로 정렬 (버튼 사이 간격 넉넉하게)
        card.setLayout(new GridLayout(2, 3, 24, 24));

        // 화면 가장자리 여백 
        card.setBorder(javax.swing.BorderFactory.createEmptyBorder(40, 50, 50, 50));

        // 🌟 팀원이 업데이트한 버튼 텍스트 배열 적용 ("게임 전환" -> "프로필 선택")
        String[] buttonTitles = {
                "프로필 선택",
                "회원 등록",
                "보호자 등록",
                "기록 관리",
                "통계 확인",
                "자랑하기"
        };

        // 반복문을 통해 버튼 생성 및 공통 옵션 설정 후 패널에 추가
        for (String title : buttonTitles) {
            // 각진 흰 버튼 대신, 둥근 카드 위에 큰 글씨를 얹는 방식으로 교체
            ThemeManager.RoundedCardButton button = new ThemeManager.RoundedCardButton(ThemeManager.ARC_LARGE);
            button.setBackground(Color.WHITE);
            button.setLayout(new BorderLayout());

            JLabel label = new JLabel(title, SwingConstants.CENTER);
            label.setFont(ThemeManager.titleFont(32));
            label.setForeground(ThemeManager.TEXT_DARK);
            button.add(label, BorderLayout.CENTER);

            // 🌟 꼬여있던 switch문과 괄호 완벽 정리!
            switch (title) {
                case "프로필 선택":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("PROFILE_SELECT");
                    });
                    break;
                case "회원 등록":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("MEMBER_MANAGE");
                    });
                    break;
                case "보호자 등록":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("GUARDIAN_MANAGE");
                    });
                    break;
                case "기록 관리":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("MEMBER_MANAGE");
                    });
                    break;
                case "통계 확인":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("MEMBER_MANAGE");
                    });
                    break;
                case "자랑하기":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("SHOW_OFF");
                    });
                    break;
            }

            card.add(button);
        }

        add(card, BorderLayout.CENTER);
    }
}