package game.picture;

import view.MainFrame;
import view.ThemeManager;

import javax.swing.*;
import java.awt.*;

public class PictureResultPanel extends JPanel {
    private MainFrame mainFrame;

    public PictureResultPanel(MainFrame mainFrame, int score, int matchedPairs, int timeLeft) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BorderLayout(0, 40));
        card.setBorder(BorderFactory.createEmptyBorder(50, 60, 60, 60));

        // 1. 타이틀
        JLabel titleLabel = new JLabel("게임 종료!", SwingConstants.CENTER);
        titleLabel.setFont(ThemeManager.titleFont(36));
        titleLabel.setForeground(ThemeManager.TEXT_DARK);
        card.add(titleLabel, BorderLayout.NORTH);

        // 2. 점수 및 기록 표시
        JPanel scorePanel = new JPanel();
        scorePanel.setLayout(new BoxLayout(scorePanel, BoxLayout.Y_AXIS));
        scorePanel.setOpaque(false);

        JLabel scoreLbl = new JLabel("최종 점수: " + score + "점", SwingConstants.CENTER);
        scoreLbl.setFont(ThemeManager.titleFont(45));
        scoreLbl.setForeground(ThemeManager.MAIN_GREEN);
        scoreLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel detailLbl = new JLabel("맞춘 짝: " + matchedPairs + "개  |  남은 시간: " + timeLeft + "초", SwingConstants.CENTER);
        detailLbl.setFont(ThemeManager.bodyFont(20));
        detailLbl.setForeground(Color.DARK_GRAY);
        detailLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        scorePanel.add(scoreLbl);
        scorePanel.add(Box.createVerticalStrut(20));
        scorePanel.add(detailLbl);
        
        card.add(scorePanel, BorderLayout.CENTER);

        // 3. 하단 버튼 (다시하기, 랭킹보기, 메인으로)
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setOpaque(false);

        ThemeManager.RoundedButton retryBtn = new ThemeManager.RoundedButton("다시 하기", ThemeManager.MAIN_GREEN, Color.WHITE);
        retryBtn.setFont(ThemeManager.titleFont(20));
        retryBtn.setPreferredSize(new Dimension(150, 50));
        retryBtn.addActionListener(e -> mainFrame.showScreen("DIFFICULTY")); // 난이도 창으로

        ThemeManager.RoundedButton rankBtn = new ThemeManager.RoundedButton("랭킹 보기", ThemeManager.DF_YELLOW, ThemeManager.TEXT_DARK);
        rankBtn.setFont(ThemeManager.titleFont(20));
        rankBtn.setPreferredSize(new Dimension(150, 50));
        rankBtn.addActionListener(e -> {
            // TODO: 나중에 랭킹창(PICTURE_RANKING) 띄우기
            JOptionPane.showMessageDialog(this, "랭킹창은 개발 중입니다!"); 
        });

        ThemeManager.RoundedButton homeBtn = new ThemeManager.RoundedButton("메인으로", new Color(150, 150, 150), Color.WHITE);
        homeBtn.setFont(ThemeManager.titleFont(20));
        homeBtn.setPreferredSize(new Dimension(150, 50));
        homeBtn.addActionListener(e -> mainFrame.showScreen("DASHBOARD"));

        btnPanel.add(retryBtn);
        btnPanel.add(rankBtn);
        btnPanel.add(homeBtn);

        card.add(btnPanel, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }
}