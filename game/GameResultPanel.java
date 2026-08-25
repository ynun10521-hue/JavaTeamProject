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

    // 1. 생성자에서 score와 record를 추가로 받도록 수정
    public GameResultPanel(String difficultyText, int score, int record, ResultActionListener listener) {
        setLayout(new BorderLayout(0, 40));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(60, 70, 60, 70));

        resultDifficultyBadge = new ThemeManager.RoundedLabel(difficultyText, DF_YELLOW, ARC_MID);
        resultDifficultyBadge.setFont(new Font("맑은 고딕", Font.BOLD, 34));
        resultDifficultyBadge.setForeground(TEXT_DARK);
        resultDifficultyBadge.setPreferredSize(new Dimension(420, 90));

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        badgeWrap.setOpaque(false);
        badgeWrap.add(resultDifficultyBadge);

        resultChart = new ScoreRecordChart();

        // 2. 차트에 최종 점수와 최고 기록 세팅 (최대값 max는 기준에 맞춰 설정, 예: 100점 만점이면 100)
        // ※ 게임에 따라 만점 기준이 다르다면 max 값도 인자로 받거나 계산해서 넘겨주시면 됩니다.
        resultChart.setValues(score, record, 100, MAIN_GREEN);

        JPanel chartWrap = new JPanel(new BorderLayout());
        chartWrap.setOpaque(false);
        chartWrap.setBorder(BorderFactory.createEmptyBorder(50, 10, 20, 10));
        chartWrap.add(resultChart, BorderLayout.CENTER);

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

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        bottom.setOpaque(false);
        bottom.add(retryBtn);
        bottom.add(otherGameBtn);

        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    /**
     * 3. 팩토리 메서드에서도 score와 record를 파라미터로 받도록 확장
     */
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

        return new GameResultPanel(badgeText, score, record, listener);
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