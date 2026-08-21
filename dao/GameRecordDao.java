package dao;

import model.GameRecord;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// 기존 게임 기록(.dat 파일) 저장/조회 기능 유지 + DB 기반 랭킹 조회 기능 추가!
public class GameRecordDao extends GenericFileDAO<GameRecord> {

    public GameRecordDao() {
        super("game_records.dat");
    }

    @Override
    protected String extractId(GameRecord item) {
        return item.getRecordId();
    }

    // [기존 기능 유지] 특정 어르신의 게임 기록만 조회
    public List<GameRecord> findByElder(Integer seniorId) {
        return findAll().stream()
                .filter(r -> seniorId.equals(r.getSeniorId()))
                .collect(Collectors.toList());
    }

    // 🌟 [신규 추가] play_record 테이블 구조에 맞춘 명예의 전당 랭킹 조회 (DB 연동)
    public List<String[]> getTopRankings(int gameId, int difficultyValue, int limit) {
        List<String[]> rankings = new ArrayList<>();
        
        // 점수 내림차순, 동점이면 플레이 시간 오름차순으로 정렬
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

    // 순위를 동그라미 숫자(①, ②...)로 바꿔주는 유틸 메서드
    private String getRankCircle(int rank) {
        if (rank >= 1 && rank <= 15) {
            return String.valueOf((char) (0x245F + rank)); 
        }
        return rank + "위";
    }
}