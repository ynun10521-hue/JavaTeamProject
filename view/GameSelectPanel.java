package view;

import java.awt.*;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class GameSelectPanel extends JPanel {
    public GameSelectPanel(MainFrame mainFrame) {
        // 바깥배경생성
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 전체를 크림색 둥근 카드로 감쌈
        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        // 1. 버튼 6개를 그리드로 정렬
        card.setLayout(new GridLayout(2, 3, 24, 24));

        // 화면 가장자리 여백
        card.setBorder(javax.swing.BorderFactory.createEmptyBorder(40, 50, 50, 50));

        // 버튼에 들어갈 텍스트 배열 정의
        String[] buttonTitles = { "집중 타겟", "마트에서 장보기", "낱말 초성카드 맞추기", "그림카드 짝 맞추기", "청기 백기", "거스름돈 주기" };

        // 반복문을 통해 버튼 생성 및 공통 옵션 설정 후 패널에 추가
        for (String title : buttonTitles) {
            // 각진 흰 버튼 대신, 둥근 카드 위에 큰 글씨를 얹는 방식으로 교체
            ThemeManager.RoundedCardButton button = new ThemeManager.RoundedCardButton(ThemeManager.ARC_LARGE);
            button.setLayout(new BorderLayout());

            // 공통 스타일 설정
            button.setBackground(Color.WHITE);
            button.setFocusPainted(false);

            JLabel label = new JLabel(title, SwingConstants.CENTER);
            label.setFont(ThemeManager.titleFont(32));
            label.setForeground(ThemeManager.TEXT_DARK);
            button.add(label, BorderLayout.CENTER);

            switch (title) {
                case "집중 타겟":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("FOCUS_GAME");
                    });
                    break;

                case "마트에서 장보기":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("MEMORY_GAME");
                    });
                    break;

                case "낱말 초성카드 맞추기":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("WORD_GAME");
                    });
                    break;

                case "그림카드 짝 맞추기":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("PICTURE_INTRO");
                    });
                    break;

                case "청기 백기":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("FLAG_GAME");
                    });
                    break;

                case "거스름돈 주기":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("CHANGE_GAME");
                    });
                    break;

                default:
                    break;
            }

            card.add(button);
        }

        add(card, BorderLayout.CENTER);
    }
}
