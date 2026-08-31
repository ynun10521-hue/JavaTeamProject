package game;

import view.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import static view.ThemeManager.*;

public class GameResultPanel extends JPanel {

    private ThemeManager.RoundedLabel resultDifficultyBadge;
    private ThemeManager.ScoreRecordChart resultChart;

    public interface ResultActionListener {
        void onRestart();
        void onOtherGame();
    }

    public GameResultPanel(String difficultyText, int difficulty, int score, int record, ResultActionListener listener) {
        setLayout(new BorderLayout(0, 40));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(60, 70, 60, 70));

        Color badgeColor;
        switch (difficulty) {
            case 0:
                badgeColor = DF_GREEN;
                break;
            case 1:
                badgeColor = DF_YELLOW;
                break;
            case 2:
                badgeColor = DF_RED;
                break;
            default:
                badgeColor = DF_YELLOW;
                break;
        }

        resultDifficultyBadge = new ThemeManager.RoundedLabel(difficultyText, badgeColor, ARC_MID);
        resultDifficultyBadge.setFont(new Font("맑은 고딕", Font.BOLD, 34));
        resultDifficultyBadge.setForeground(TEXT_DARK);
        resultDifficultyBadge.setPreferredSize(new Dimension(420, 90));

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        badgeWrap.setOpaque(false);
        badgeWrap.add(resultDifficultyBadge);

        resultChart = new ScoreRecordChart();
        resultChart.setValues(score, record, 100, MAIN_GREEN);

        JPanel chartWrap = new JPanel(new GridBagLayout());
        chartWrap.setOpaque(false);
        chartWrap.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        chartWrap.add(resultChart, gbc);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(badgeWrap, BorderLayout.NORTH);
        center.add(chartWrap, BorderLayout.CENTER);

        RoundedButton retryBtn = new RoundedButton("다시하기", MAIN_GREEN, Color.WHITE);
        retryBtn.addActionListener(e -> {
            if (listener != null) listener.onRestart();
        });

        RoundedButton otherGameBtn = new RoundedButton("다른 게임", MAIN_GREEN, Color.WHITE);
        otherGameBtn.addActionListener(e -> {
            if (listener != null) listener.onOtherGame();
        });

        JPanel bottom = new JPanel(new GridLayout(1, 2, 16, 0));
        bottom.setOpaque(false);
        bottom.add(retryBtn);
        bottom.add(otherGameBtn);

        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    public static GameResultPanel createFor(String gameType, int difficulty, int score, int record, ResultActionListener listener) {
        String badgeText;

        switch (difficulty) {
            case 0:
                badgeText = "난이도 쉬움";
                break;
            case 1:
                badgeText = "난이도 보통";
                break;
            case 2:
                badgeText = "난이도 어려움";
                break;
            default:
                badgeText = "난이도 보통";
                break;
        }

        return new GameResultPanel(badgeText, difficulty, score, record, listener);
    }

    public static int getBestScore(String gameType, int difficulty) {
        int gameId = convertGameTypeToId(gameType);

        if (gameId == -1) {
            return 0;
        }

        int bestScore = 0;
        String sql = "SELECT MAX(converted_score) FROM play_record WHERE game_id = ? AND difficulty = ?";

        try (Connection conn = dao.DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, gameId);
            pstmt.setInt(2, difficulty+1);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    bestScore = rs.getInt(1); // MAX(score) 결과값 가져오기
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return bestScore;
    }

    private static int convertGameTypeToId(String gameType) {
        switch (gameType.toLowerCase()) {
            case "focus":
                return 2;
            case "memory":
                return 3;
            case "word":
                return 4;
            case "picture":
                return 1;
            case "flag":
                return 5;
            case "change":
                return 6;
            default:
                return -1;
        }
    }
}