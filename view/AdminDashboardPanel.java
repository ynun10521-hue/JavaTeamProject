package view;

import java.awt.*;

import javax.swing.JButton;
import javax.swing.JPanel;

public class AdminDashboardPanel extends JPanel {
    
    public AdminDashboardPanel(MainFrame mainFrame) {
        // 1. 전체 패널을 세로(Y_AXIS) 정렬로 설정
        setLayout(new GridLayout(2,3,15,15));
        
        // MainFrame에서 지정한 크림색 배경 적용
        setBackground(mainFrame.creamBg);
        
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
            JButton button = new JButton(title);
            
            // 공통 스타일 설정
            button.setSize(130,130);
            button.setFont(new Font("맑은 고딕", Font.BOLD, 14));
            button.setBackground(Color.WHITE);
            button.setForeground(Color.BLACK);
            button.setFocusPainted(false);

            if (title.equals("게임 전환")) {
                button.addActionListener(e -> {
                    // MainFrame의 카드 레이아웃 전환 메서드 호출
                    mainFrame.showScreen("PROFILE_SELECT");
                });
            }

            add(button);
        }
    }
}