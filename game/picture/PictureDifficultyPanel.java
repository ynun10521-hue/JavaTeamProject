package game.picture;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import view.MainFrame;

public class PictureDifficultyPanel extends JPanel {
    private MainFrame mainFrame;

    
    public PictureDifficultyPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(250, 248, 242)); // 공통 크림색 배경
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // 1. 상단 타이틀 영역
        JLabel titleLabel = new JLabel("난이도를 선택하세요!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 32));
        titleLabel.setForeground(new Color(50, 60, 55));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // 2. 중앙 난이도 카드 버튼 3개 배치 영역
        JPanel centerPanel = new JPanel(new GridLayout(1, 3, 25, 0));
        centerPanel.setOpaque(false);

        // 쉬움, 보통, 어려움 버튼 생성
        centerPanel.add(createDifficultyCard("쉬움", "6짝", new Color(192, 227, 189), "EASY"));
        centerPanel.add(createDifficultyCard("보통", "8짝", new Color(249, 227, 179), "NORMAL"));
        centerPanel.add(createDifficultyCard("어려움", "10짝", new Color(234, 176, 176), "HARD"));

        add(centerPanel, BorderLayout.CENTER);
    }

    // 카드 모양의 이쁜 버튼을 만들어주는 헬퍼 메서드
    private JButton createDifficultyCard(String title, String count, Color bgColor, String difficultyCode) {
        JButton cardBtn = new JButton();
        cardBtn.setLayout(new BorderLayout());
        cardBtn.setBackground(bgColor);
        cardBtn.setFocusPainted(false);
        cardBtn.setBorder(BorderFactory.createLineBorder(new Color(50, 60, 55), 2, true));

        // 위쪽: 난이도 이름 (쉬움/보통/어려움)
        JLabel nameLbl = new JLabel(title, SwingConstants.CENTER);
        nameLbl.setFont(new Font("맑은 고딕", Font.BOLD, 28));
        nameLbl.setForeground(new Color(50, 60, 55));
        nameLbl.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        // 중간: 안내 문구
        JLabel descLbl = new JLabel("그림 카드 짝 수", SwingConstants.CENTER);
        descLbl.setFont(new Font("맑은 고딕", Font.PLAIN, 16));
        descLbl.setForeground(new Color(80, 90, 85));

        // 아래쪽: 숫자 (6, 10, 15)
        JLabel numLbl = new JLabel(count, SwingConstants.CENTER);
        numLbl.setFont(new Font("맑은 고딕", Font.BOLD, 64));
        numLbl.setForeground(Color.BLACK);
        numLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        JPanel innerPanel = new JPanel(new GridLayout(3, 1));
        innerPanel.setOpaque(false);
        innerPanel.add(nameLbl);
        innerPanel.add(descLbl);
        innerPanel.add(numLbl);

        cardBtn.add(innerPanel, BorderLayout.CENTER);

     // 버튼 클릭 시 동작: 선택된 난이도 정보를 가지고 게임 화면으로 전환!
        cardBtn.addActionListener(e -> {
            // MainFrame의 메서드를 호출해서 난이도를 넘기고 화면 전환!
            mainFrame.startPictureGame(difficultyCode);        });

        return cardBtn;
    }
}