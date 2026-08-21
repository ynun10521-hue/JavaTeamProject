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

        // 화면 가장자리 여백 (제 게임 FocusDifficultyPanel과 동일한 톤)
        card.setBorder(javax.swing.BorderFactory.createEmptyBorder(40, 50, 50, 50));

        // 버튼에 들어갈 텍스트 배열 정의
        String[] buttonTitles = {
                "게임 전환",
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

<<<<<<< HEAD
            if (title.equals("게임 전환")) {
                button.addActionListener(e -> {
                    // MainFrame의 카드 레이아웃 전환 메서드 호출
                    mainFrame.showScreen("PROFILE_SELECT");
                });
            } else if (title.equals("회원 등록")) { // 🌟 새로 추가한 부분!
                button.addActionListener(e -> {
                    mainFrame.showScreen("MEMBER_MANAGE");
                });
=======
            switch (title) {
                case "게임 전환":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("PROFILE_SELECT");
                    });
                    break;

                case "회원 등록":
                    button.addActionListener(e -> { // 잘못된 ActiveEvent 타입 수정 (일반적으로 e 또는 ActionEvent 사용)
                        mainFrame.showScreen("MEMBER_MANAGE");
                    });
                    break;

                case "보호자 등록":
                    button.addActionListener(e -> { // 잘못된 ActiveEvent 타입 수정 (일반적으로 e 또는 ActionEvent 사용)
                        mainFrame.showScreen("MEMBER_MANAGE");
                    });
                    break;

                case "기록 관리":
                    button.addActionListener(e -> { // 잘못된 ActiveEvent 타입 수정 (일반적으로 e 또는 ActionEvent 사용)
                        mainFrame.showScreen("MEMBER_MANAGE");
                    });
                    break;

                case "통계 확인":
                    button.addActionListener(e -> { // 잘못된 ActiveEvent 타입 수정 (일반적으로 e 또는 ActionEvent 사용)
                        mainFrame.showScreen("MEMBER_MANAGE");
                    });
                    break;

                case "자랑하기":
                    button.addActionListener(e -> { // 잘못된 ActiveEvent 타입 수정 (일반적으로 e 또는 ActionEvent 사용)
                        mainFrame.showScreen("SHOW_OFF");
                    });
                    break;

>>>>>>> branch 'main' of https://github.com/ynun10521-hue/JavaTeamProject.git
            }
<<<<<<< HEAD
            
=======


>>>>>>> branch 'main' of https://github.com/ynun10521-hue/JavaTeamProject.git
            card.add(button);
        }

        add(card, BorderLayout.CENTER);
    }
    
    
}
