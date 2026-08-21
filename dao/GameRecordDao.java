package dao;

import model.GameRecord;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GameRecordDao extends GenericFileDAO<GameRecord> {

    public GameRecordDao() {
        super("game_records.dat");
    }

    @Override
    protected String extractId(GameRecord item) {
        return item.getRecordId();
    }

    public List<GameRecord> findByElder(Integer seniorId) {
        return findAll().stream()
                .filter(r -> seniorId.equals(r.getSeniorId()))
                .collect(Collectors.toList());
    }

    // 🌟 1. 명예의 전당 랭킹 조회 (SELECT)
    public List<String[]> getTopRankings(int gameId, int difficultyValue, int limit) {
        List<String[]> rankings = new ArrayList<>();
        String sql = "SELECT s.name, p.final_score " +
                     "FROM play_record p " +
                     "JOIN user_senior s ON p.senior_id = s.senior_id " +
                     "WHERE p.game_id = ? AND p.difficulty = ? AND p.is_valid = 1 " +
                     "ORDER BY p.final_score DESC, p.play_time_sec ASC " +
                     "LIMIT ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, gameId); 
            pstmt.setInt(2, difficultyValue);
            pstmt.setInt(3, limit);

            try (ResultSet rs = pstmt.executeQuery()) {
                int rank = 1;
                while (rs.next()) {
                    String name = rs.getString("name");
                    String score = rs.getInt("final_score") + "점";
                    String rankStr = getRankCircle(rank); 
                    rankings.add(new String[]{rankStr, name, score});
                    rank++;
                }
            }
        } catch (SQLException e) {
            System.err.println("[GameRecordDao] 랭킹 조회 실패: " + e.getMessage());
        }
        return rankings;
    }

    private String getRankCircle(int rank) {
        if (rank >= 1 && rank <= 15) {
            return String.valueOf((char) (0x245F + rank)); 
        }
        return rank + "위";
    }

    // 🌟 2. 게임 결과 DB에 저장 (INSERT) - 이 부분이 없어서 에러가 났던 겁니다!
    public void save(int seniorId, int gameId, int difficultyValue, int playTimeSec, int finalScore) {
        String sql = "INSERT INTO play_record (senior_id, game_id, difficulty, play_time_sec, final_score, is_valid, played_at) " +
                     "VALUES (?, ?, ?, ?, ?, 1, NOW())";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, seniorId);
            pstmt.setInt(2, gameId);
            pstmt.setInt(3, difficultyValue);
            pstmt.setInt(4, playTimeSec); 
            pstmt.setInt(5, finalScore);
            
            pstmt.executeUpdate();
            System.out.println("[GameRecordDao] DB 기록 저장 성공! (점수: " + finalScore + ")");

        } catch (SQLException e) {
            System.err.println("[GameRecordDao] DB 기록 저장 실패: " + e.getMessage());
        }
    }
}