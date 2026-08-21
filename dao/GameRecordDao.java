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

    // DB game_record 처리 하는 쿼리
    public void save(int seniorId, int gameId, int difficultyValue, int playTimeSec, 
            int correctCount, int errorCount, int baseScore, int finalScore, int isValid) {
                
String sql = "INSERT INTO play_record (senior_id, game_id, difficulty, play_time_sec, " +
            "correct_count, error_count, base_score, final_score, converted_score, is_valid, played_at) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

try (Connection conn = DBUtil.getConnection();
    PreparedStatement pstmt = conn.prepareStatement(sql)) {

   pstmt.setInt(1, seniorId);
   pstmt.setInt(2, gameId);
   pstmt.setInt(3, difficultyValue);
   pstmt.setInt(4, playTimeSec); 
   pstmt.setInt(5, correctCount);
   pstmt.setInt(6, errorCount);    
   pstmt.setInt(7, baseScore);     
   pstmt.setInt(8, finalScore);    
   pstmt.setInt(9, finalScore);    // 변환 점수 아직 안됨
   pstmt.setInt(10, isValid);      // 1(유효) 또는 0(무효) - 게임중 종료,뒤로가기 추가시 0으로 반환
   
   pstmt.executeUpdate();
   System.out.println("[GameRecordDao] DB 기록 저장 완료! (유효여부: " + isValid + ")");

} catch (SQLException e) {
   System.err.println("[GameRecordDao] DB 기록 저장 실패: " + e.getMessage());
}
}
}