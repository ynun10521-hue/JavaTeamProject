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

            // 기존에는 showScreen(고정ID)로 예전 인스턴스를 재사용해서
            // 사이드바로 나갔다가 다시 들어오면 마지막으로 보던 내부 화면(난이도 등)이
            // 그대로 남아있는 문제가 있었음.
            // resetAndStartGame()은 매번 새 인스턴스를 만들어 등록하므로
            // 각 게임 패널 생성자의 인트로 화면부터 항상 다시 시작됨.
            switch (title) {
                case "집중 타겟":
                    button.addActionListener(e -> {
                        mainFrame.resetAndStartGame("FOCUS");
                    });
                    break;

                case "마트에서 장보기":
                    button.addActionListener(e -> {
                        mainFrame.resetAndStartGame("MEMORY");
                    });
                    break;

                case "낱말 초성카드 맞추기":
                    button.addActionListener(e -> {
                        mainFrame.resetAndStartGame("WORD");
                    });
                    break;

                case "그림카드 짝 맞추기":
                    button.addActionListener(e -> {
                        mainFrame.resetAndStartGame("PICTURE");
                    });
                    break;

                case "청기 백기":
                    button.addActionListener(e -> {
                        mainFrame.resetAndStartGame("FLAG");
                    });
                    break;

                case "거스름돈 주기":
                    button.addActionListener(e -> {
                        mainFrame.resetAndStartGame("CHANGE");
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
