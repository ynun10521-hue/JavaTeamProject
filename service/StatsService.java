package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 인지영역별 통계 조회 서비스.
 * PersonalStatsPanel 안에 있던 getGameIdByCategory() / fetchWeeklyScores()를
 * 재사용 가능하게 이쪽으로 옮겨온 것.
 *
 * game_master 테이블 기준 카테고리 <-> game_id 매핑 (정답 매핑):
 *   시각능력=1, 집중력=2, 기억력=3, 언어능력=4, 집행기능=5, 계산능력=6
 */
public class StatsService {

    public static final String[] CATEGORIES = {"기억력", "집중력", "시각능력", "언어능력", "집행기능", "계산능력"};

    /** 카테고리 이름 -> 실제 game_master.game_id */
    public int getGameIdByCategory(String category) {
        switch (category) {
            case "기억력": return 3;
            case "언어능력": return 4;
            case "시각능력": return 1;
            case "집중력": return 2;
            case "집행기능": return 5;
            case "계산능력": return 6;
            default: return -1;
        }
    }

    /**
     * 최근 5주(이번 주 포함) 주차별 점수를 반환. index 0=4주 전 ... index 4=이번 주.
     * (PersonalStatsPanel.fetchWeeklyScores 원본 그대로 옮김)
     */
    public List<Integer> getWeeklyScores(int seniorId, int gameId) {
        List<Integer> weeklyScores = new ArrayList<>(Arrays.asList(0, 0, 0, 0, 0));

        String weightSql = "CASE difficulty WHEN 1 THEN converted_score * 0.6 WHEN 2 THEN converted_score * 0.8 ELSE converted_score END";
        String sql = "SELECT DATEDIFF(NOW(), played_at) DIV 7 AS weeks_ago, " + "       AVG(" + weightSql
                + ") AS avg_val, " + "       MAX(" + weightSql + ") AS max_val " + "FROM play_record "
                + "WHERE senior_id = ? AND game_id = ? AND is_valid = 1 "
                + "  AND played_at >= DATE_SUB(NOW(), INTERVAL 35 DAY) " + "GROUP BY weeks_ago";

        try (Connection conn = dao.DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, seniorId);
            pstmt.setInt(2, gameId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int weeksAgo = rs.getInt("weeks_ago");
                    if (weeksAgo >= 0 && weeksAgo < 5) {
                        double avg = rs.getDouble("avg_val");
                        double max = rs.getDouble("max_val");
                        int finalScore = (int) Math.round((avg + max) / 2.0);
                        weeklyScores.set(4 - weeksAgo, finalScore);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return weeklyScores;
    }

    /** 카테고리 이름으로 바로 주차별 점수 조회 (게임 ID 매핑까지 한번에 처리) */
    public List<Integer> getWeeklyScoresByCategory(int seniorId, String category) {
        return getWeeklyScores(seniorId, getGameIdByCategory(category));
    }

    /** 최근 5주 데이터 중 가장 최신(0점이 아닌) 점수 하나를 반환. 데이터 없으면 0 */
    public int getLatestScore(int seniorId, String category) {
        List<Integer> weekly = getWeeklyScoresByCategory(seniorId, category);
        for (int i = weekly.size() - 1; i >= 0; i--) {
            if (weekly.get(i) > 0) return weekly.get(i);
        }
        return 0;
    }

    /** 카테고리별 최신 점수 전체 조회 (순서: CATEGORIES 순서 그대로) */
    public Map<String, Integer> getLatestScores(int seniorId) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (String category : CATEGORIES) {
            result.put(category, getLatestScore(seniorId, category));
        }
        return result;
    }

    /** 점수 -> 등급 문자 변환 (80점 이상 A / 60점 이상 B / 그 외(데이터 있음) C / 데이터 없음 "-") */
    public String scoreToGrade(int score) {
        if (score <= 0) return "-";
        if (score >= 80) return "A";
        if (score >= 60) return "B";
        return "C";
    }

    /** 카테고리별 최신 점수 맵으로 종합 "인지기능" 등급 계산 (유효 점수 평균) */
    public String getOverallGrade(Map<String, Integer> scores) {
        int sum = 0, count = 0;
        for (int score : scores.values()) {
            if (score > 0) {
                sum += score;
                count++;
            }
        }
        if (count == 0) return "-";
        return scoreToGrade(sum / count);
    }

    /** 카테고리별 등급을 "기억력 A  |  집중력 A  |  ..." 형태로 나열 (종합등급은 포함 안 함) */
    public String buildCategoryGradeLine(Map<String, Integer> scores) {
        StringBuilder sb = new StringBuilder();
        for (String category : CATEGORIES) {
            String grade = scoreToGrade(scores.get(category));
            if (!"-".equals(grade)) {
                if (sb.length() > 0) sb.append("  |  ");
                sb.append(category).append(" ").append(grade);
            }
        }
        return sb.length() == 0 ? "-" : sb.toString();
    }

    /** 회원의 seniorId로 카테고리별 등급 나열 문자열을 바로 뽑는 편의 메서드 */
    public String buildCategoryGradeLine(int seniorId) {
        return buildCategoryGradeLine(getLatestScores(seniorId));
    }
    
    /** 기관 전체 평균을 구하는 메서드*/
    public List<Integer> getAdminWeeklyAverageByCategory(int adminId, String category) {
        int gameId = getGameIdByCategory(category); // 카테고리 이름을 game_id(1~6)로 변환!
        List<Integer> weeklyScores = new ArrayList<>(Arrays.asList(0, 0, 0, 0, 0));

        // 기존에 사용하시던 난이도별 가중치 수식 그대로 적용 (pr. 별칭 추가)
        String weightSql = "CASE pr.difficulty WHEN 1 THEN pr.converted_score * 0.6 WHEN 2 THEN pr.converted_score * 0.8 ELSE pr.converted_score END";
        
        // 완벽하게 연결된 진짜 SQL 쿼리
        String sql = "SELECT DATEDIFF(NOW(), pr.played_at) DIV 7 AS weeks_ago, " 
                   + "       AVG(" + weightSql + ") AS avg_val " 
                   + "FROM play_record pr "
                   + "JOIN user_senior us ON pr.senior_id = us.senior_id " // 테이블 연결
                   + "WHERE us.admin_id = ? AND pr.game_id = ? AND pr.is_valid = 1 " // 내 기관 소속, 해당 게임, 무효데이터(0) 제외
                   + "  AND pr.played_at >= DATE_SUB(NOW(), INTERVAL 35 DAY) " // 최근 35일 치만
                   + "GROUP BY weeks_ago";

        try (java.sql.Connection conn = dao.DBUtil.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, adminId);
            pstmt.setInt(2, gameId);
            
            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int weeksAgo = rs.getInt("weeks_ago");
                    if (weeksAgo >= 0 && weeksAgo < 5) {
                        double avg = rs.getDouble("avg_val");
                        // 평균 점수를 반올림해서 해당 주차(4 - weeksAgo)에 쏙 넣습니다.
                        weeklyScores.set(4 - weeksAgo, (int) Math.round(avg));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("기관 평균 점수 불러오기 실패: " + e.getMessage());
            e.printStackTrace();
        }
        
        return weeklyScores;
    }
    
}
