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

    // 1. 명예의 전당 랭킹 조회 (SELECT)
    public List<String[]> getTopRankings(int gameId, int difficulty, int limit) {
        List<String[]> rankings = new ArrayList<>();
        String sql = "SELECT u.name, u.nickname, MAX(r.final_score) as highest_score "
                + "FROM play_record r "
                + "JOIN user_senior u ON r.senior_id = u.senior_id "
                + "WHERE r.game_id = ? AND r.difficulty = ? "
                + "GROUP BY u.senior_id, u.name, u.nickname "
                + "ORDER BY highest_score DESC "
                + "LIMIT ?";

        try (java.sql.Connection conn = dao.DBUtil.getConnection();
                java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

               pstmt.setInt(1, gameId);
               pstmt.setInt(2, difficulty);
               pstmt.setInt(3, limit);

               try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                   int rank = 1;
                   while (rs.next()) {
                       String name = rs.getString("name");
                       String nickname = rs.getString("nickname");
                       
                       // 별명이 있으면 별명으로, 없으면 본명으로 표시
                       String displayName = (nickname != null && !nickname.isBlank()) ? nickname : name;
                       
                       // 최고 점수 가져오기
                       String score = String.valueOf(rs.getInt("highest_score"));

                       // 랭킹 리스트에 [순위, 이름, 점수] 추가
                       rankings.add(new String[]{ String.valueOf(rank) + "위", displayName, score + "점" });
                       rank++;
                   }
               }
           } catch (Exception e) {
               System.err.println("랭킹 조회 실패: " + e.getMessage());
           }
           return rankings;
       }
    
 // [신규 추가] 특정 어르신의 해당 게임/난이도 개인 최고 점수 조회
    public int getHighestScore(int seniorId, int gameId, int difficulty) {
        String sql = "SELECT MAX(final_score) FROM play_record WHERE senior_id = ? AND game_id = ? AND difficulty = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, seniorId);
            pstmt.setInt(2, gameId);
            pstmt.setInt(3, difficulty);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1); // 최고 점수 반환
                }
            }
        } catch (SQLException e) {
            System.err.println("개인 최고 기록 조회 실패: " + e.getMessage());
        }
        return 0; // 기록이 없으면 0점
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