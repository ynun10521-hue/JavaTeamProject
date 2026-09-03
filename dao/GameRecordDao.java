package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.GameRecord;
import view.SessionContext;

public class GameRecordDao extends GenericFileDAO<GameRecord> {

	public GameRecordDao() {
		super("game_records.dat");
	}

	@Override
	protected String extractId(GameRecord item) {
		return item.getRecordId();
	}

	/*public List<GameRecord> findByElder(Integer seniorId) {
		return findAll().stream().filter(r -> seniorId.equals(r.getSeniorId())).collect(Collectors.toList());
	}*/

	public static List<GameRecord> findByElder(Integer seniorId) {
		List<GameRecord> records = new ArrayList<>();
		// is_valid 조건 없이 전체 조회 (서비스에서 활성/비활성 필터링 하거나 여기서 다 가져옴)
		String sql = "SELECT * FROM play_record WHERE senior_id = ? ORDER BY played_at DESC";

		try (Connection conn = DBUtil.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, seniorId);

			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					GameRecord record = new GameRecord();

					// 1. 기본 필드 매핑
					int recordDbId = rs.getInt("record_id");
					record.setRecordId(String.valueOf(recordDbId));
					record.setSeniorId(rs.getInt("senior_id"));

					// 2. 점수 매핑
					int score = rs.getInt("final_score");
					record.setScore(score);

					// 3. 플레이 시간 (LocalDateTime 변환)
					java.sql.Timestamp playedAt = rs.getTimestamp("played_at");
					if (playedAt != null) {
						record.setPlayDateTime(playedAt.toLocalDateTime());
					}

					// 4. game_id를 GameType으로 변환
					int gameId = rs.getInt("game_id");
					record.setGameType(parseGameType(gameId));

					// 5. difficulty
					int diffValue = rs.getInt("difficulty") - 1;
					record.setDifficulty(parseDifficulty(diffValue));

					// 6. is_valid 매핑 추가 (DB 컬럼 'is_valid'가 1이면 true, 0이면 false)
					int isValidVal = rs.getInt("is_valid");
					record.setValid(isValidVal == 1);

					records.add(record);
				}
			}
		} catch (SQLException e) {
			System.err.println("[GameRecordDao] findByElder DB 조회 실패: " + e.getMessage());
		}

		return records;
	}

	public static void updateValidStatus(String recordId, int isValid) {
		String sql = "UPDATE play_record SET is_valid = ? WHERE record_id = ?";

		try (Connection conn = DBUtil.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, isValid);
			pstmt.setInt(2, Integer.parseInt(recordId)); // recordId가 String 형태라면 변환
			pstmt.executeUpdate();

		} catch (SQLException e) {
			System.err.println("[GameRecordDao] updateValidStatus DB 수정 실패: " + e.getMessage());
		}
	}

	// game_id 숫자를 GameType Enum으로 변환해주는 헬퍼 메서드
	private static model.GameType parseGameType(int gameId) {
		return switch (gameId) {
			case 1 -> model.GameType.FOCUS_TARGET;
			case 2 -> model.GameType.MART_SHOPPING;
			case 3 -> model.GameType.WORD_MATCH;
			case 4 -> model.GameType.CARD_MATCH;
			case 5 -> model.GameType.FLAG_GAME;
			case 6 -> model.GameType.CHANGE_GIVING;
			default -> null;
		};
	}

	// 난이도 숫자를 Difficulty Enum으로 변환해주는 헬퍼 메서드 (Difficulty 구조에 맞게 조절 가능)
	private static model.Difficulty parseDifficulty(int diffValue) {
		if (diffValue >= 0 && diffValue < model.Difficulty.values().length) {
			return model.Difficulty.values()[diffValue];
		}
		return null;
	}

	// 1. 명예의 전당 랭킹 조회 (SELECT)
	public List<String[]> getTopRankings(int gameId, int difficulty, int limit) {
		List<String[]> rankings = new ArrayList<>();
		String sql = "SELECT u.name, u.nickname, MAX(r.final_score) as highest_score, MIN(r.play_time_sec) as best_time "
		           + "FROM play_record r " 
		           + "JOIN user_senior u ON r.senior_id = u.senior_id "
		           + "WHERE r.game_id = ? AND r.difficulty = ? AND r.is_valid = 1 AND u.admin_id = ? " // 🌟 admin_id 조건 추가
		           + "GROUP BY u.senior_id, u.name, u.nickname " 
		           + "ORDER BY highest_score DESC, best_time ASC "
		           + "LIMIT ?";

		try (java.sql.Connection conn = dao.DBUtil.getConnection();
				java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, gameId);
			pstmt.setInt(2, difficulty);
			pstmt.setInt(3, SessionContext.getInstance().getAdminId()); 
			pstmt.setInt(4, limit);

			try (java.sql.ResultSet rs = pstmt.executeQuery()) {
				int rank = 1;
				while (rs.next()) {
					String name = rs.getString("name");
					String nickname = rs.getString("nickname");

					String displayName = (nickname != null && !nickname.isBlank()) ? nickname : name;
					String score = String.valueOf(rs.getInt("highest_score"));
					String time = String.valueOf(rs.getInt("best_time"));
					// 랭킹 리스트에 [순위, 이름, 점수] 추가
					rankings.add(new String[] { String.valueOf(rank) + "위", displayName, score + "점(" + time + "초)" });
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

		try (Connection conn = DBUtil.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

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
	public void save(int seniorId, int gameId, int difficultyValue, int playTimeSec, int correctCount, int errorCount,
			int baseScore, int finalScore, int isValid) {

		String sql = "INSERT INTO play_record (senior_id, game_id, difficulty, play_time_sec, "
				+ "correct_count, error_count, base_score, final_score, converted_score, is_valid, played_at) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

		try (Connection conn = DBUtil.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, seniorId);
			pstmt.setInt(2, gameId);
			pstmt.setInt(3, difficultyValue);
			pstmt.setInt(4, playTimeSec);
			pstmt.setInt(5, correctCount);
			pstmt.setInt(6, errorCount);
			pstmt.setInt(7, baseScore);
			pstmt.setInt(8, finalScore);
			pstmt.setInt(9, finalScore); // 변환 점수 아직 안됨
			pstmt.setInt(10, isValid); // 1(유효) 또는 0(무효) - 게임중 종료,뒤로가기 추가시 0으로 반환

			pstmt.executeUpdate();
			System.out.println("[GameRecordDao] DB 기록 저장 완료! (유효여부: " + isValid + ")");

		} catch (SQLException e) {
			System.err.println("[GameRecordDao] DB 기록 저장 실패: " + e.getMessage());
		}
	}

	// DB에서 특정 게임 기록 삭제
	public void delete(int recordId) {
		String sql = "DELETE FROM play_record WHERE record_id = ?";

		try (Connection conn = DBUtil.getConnection();
		     PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, recordId);
			int rows = pstmt.executeUpdate();

			if (rows > 0) {
				System.out.println("[GameRecordDao] DB 기록 삭제 완료! (ID: " + recordId + ")");
			}
		} catch (SQLException e) {
			System.err.println("[GameRecordDao] DB 기록 삭제 실패: " + e.getMessage());
		}
	}

}