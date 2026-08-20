package view;

import java.awt.*;

import javax.swing.JButton;
import javax.swing.JPanel;

public class GameSelectPanel extends JPanel {
    public GameSelectPanel(MainFrame mainFrame) {
        // 1. 전체 패널을 세로(Y_AXIS) 정렬로 설정
        setLayout(new GridLayout(2,3,15,15));

        // MainFrame에서 지정한 크림색 배경 적용
        setBackground(mainFrame.creamBg);

        // 버튼에 들어갈 텍스트 배열 정의
        String[] buttonTitles = {
                "집중 타겟",
                "마트에서 장보기",
                "낱말 초성카드 맞추기",
                "그림카드 짝 맞추기",
                "청기 백기",
                "거스름돈 주기"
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

            if (title.equals("그림카드 짝 맞추기")) {
                button.addActionListener(e -> {
                    // MainFrame의 카드 레이아웃 전환 메서드 호출
                    mainFrame.showScreen("DIFFICULTY");
                });
            } else if (title.equals("마트에서 장보기")) {
            	button.addActionListener(e -> {
                    mainFrame.startMemoryGame();
            	});
            } else if (title.equals("청기 백기")){
                button.addActionListener(e -> {
                    mainFrame.showScreen("FLAG_GAME");
                });
            }else if (title.equals("집중 타겟")) {
                button.addActionListener(e -> {
                    mainFrame.showScreen("FOCUS_GAME");
                });
            }
            add(button);
        }
    }
}
