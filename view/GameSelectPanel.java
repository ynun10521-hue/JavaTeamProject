package view;

import java.awt.*;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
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
        String[] cognitiveAreas = { "집중력", "기억력", "언어능력", "시각인지", "집행기능", "계산능력" };
        
        // 반복문을 통해 버튼 생성 및 공통 옵션 설정 후 패널에 추가
        for (int i = 0; i < buttonTitles.length; i++) {
        	
        	String title = buttonTitles[i];
            String cognitiveArea = cognitiveAreas[i];
        	
            // 각진 흰 버튼 대신, 둥근 카드 위에 큰 글씨를 얹는 방식으로 교체
            ThemeManager.RoundedCardButton button = new ThemeManager.RoundedCardButton(ThemeManager.ARC_LARGE);
            button.setLayout(new BorderLayout());

            // 공통 스타일 설정
            button.setBackground(Color.WHITE);
            button.setFocusPainted(false);

            // 게임 제목 + 대표 이미지를 담을 영역
            JPanel gameContentPanel = new JPanel();
            gameContentPanel.setOpaque(false);
            gameContentPanel.setLayout(new BoxLayout(gameContentPanel, BoxLayout.Y_AXIS));

            // 게임 제목
            JLabel label = new JLabel(title, SwingConstants.CENTER);
            label.setFont(ThemeManager.titleFont(32));
            label.setForeground(ThemeManager.TEXT_DARK);
            label.setAlignmentX(Component.CENTER_ALIGNMENT);

            gameContentPanel.add(Box.createVerticalGlue());
            gameContentPanel.add(label);
            gameContentPanel.add(Box.createVerticalStrut(20));

            // 대표 이미지
            JLabel imageLabel = new JLabel();
            imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            String imagePath = null;

            if (title.equals("마트에서 장보기")) {
                imagePath = "/images/images.memorygame/mini-cart.png";
            } else if (title.equals("거스름돈 주기")) {
                imagePath = "/images/images.changegame/cashIcon.png";
            } else if (title.equals("낱말 초성카드 맞추기")) {
                imagePath = "/images/images.wordgame/wordgame.png";
            } else if (title.equals("그림카드 짝 맞추기")) {
                imagePath = "/images/images.picturegame/cardgame.png";
            } else if (title.equals("청기 백기")) {
                imagePath = "/images/images.flaggame/flaggame.png";
            } else if (title.equals("집중 타겟")) {
                imagePath = "/images/images.focusgame/targetgame.png";
            }

            if (imagePath != null) {
                ImageIcon originalIcon = new ImageIcon(getClass().getResource(imagePath));
                Image resizedImage =originalIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(resizedImage));
                gameContentPanel.add(imageLabel);
            }

            gameContentPanel.add(Box.createVerticalGlue());
            button.add(gameContentPanel, BorderLayout.CENTER);

            //인지영역 패널 생성
            JPanel cognitivePanel = new JPanel(new BorderLayout());
            cognitivePanel.setOpaque(false);
            // 게임 영역과 인지영역 사이 구분선
            cognitivePanel.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 0, 0, 0, ThemeManager.DARK_BG));
            JLabel cognitiveLabel = new JLabel(cognitiveArea, SwingConstants.CENTER);
            cognitiveLabel.setFont(ThemeManager.titleFont(24));
            cognitiveLabel.setForeground(ThemeManager.MAIN_GREEN);
            // 인지영역 내부 여백
            cognitivePanel.add(cognitiveLabel, BorderLayout.CENTER);
            cognitivePanel.setPreferredSize(new Dimension(0, 65));
            button.add(cognitivePanel, BorderLayout.SOUTH);
            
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

            // 버튼 바깥 테두리용 패널
            ThemeManager.RoundedPanel buttonBorderPanel =
                    new ThemeManager.RoundedPanel(
                            Color.WHITE,
                            ThemeManager.DARK_BG,
                            2,
                            ThemeManager.ARC_LARGE
                    );

            buttonBorderPanel.setLayout(new BorderLayout());
            // 테두리가 보이도록 버튼을 안쪽으로 살짝 넣기
            buttonBorderPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 2, 2, 2));
            buttonBorderPanel.add(button, BorderLayout.CENTER);
            card.add(button);
        }

        add(card, BorderLayout.CENTER);
    }
}
