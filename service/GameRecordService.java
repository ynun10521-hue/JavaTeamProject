package service;

import dao.GameRecordDao;
import model.Difficulty;
import model.Elder;
import model.GameRecord;
import model.GameResult;
import model.GameType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 게임 결과 저장/조회를 담당하는 서비스. 클래스설계서의 GameRecordService.saveResult()에 대응. 모든 미니게임의
 * 결과화면에서 게임 종류와 무관하게 이 메서드 하나로 기록을 저장함.
 */
public class GameRecordService {

	private final GameRecordDao gameRecordDao = new GameRecordDao();

	// 1. 활성 기록 조회 (is_valid == true)
	public List<GameRecord> getActiveRecords(int seniorId) {
		List<GameRecord> allRecords = GameRecordDao.findByElder(seniorId);
		if (allRecords == null) return new ArrayList<>();

		return allRecords.stream()
				.filter(GameRecord::isValid)
				.toList();
	}

	// 2. 비활성 기록 조회 (is_valid == false)
	public List<GameRecord> getInactiveRecords(int seniorId) {
		List<GameRecord> allRecords = GameRecordDao.findByElder(seniorId);
		if (allRecords == null) return new ArrayList<>();

		return allRecords.stream()
				.filter(r -> !r.isValid())
				.toList();
	}

	// 3. 기록 상태 변경 (활성화/비활성화 토글)
	public void updateRecordStatus(String recordId, boolean isValid) {
		// DAO에 상태를 업데이트하는 쿼리 메서드가 필요합니다. (아래 DAO 예시 참고)
		GameRecordDao.updateValidStatus(recordId, isValid ? 1 : 0);
	}

	// 게임 결과를 기록으로 저장
	public void saveResult(Elder elder, GameType gameType, Difficulty difficulty, GameResult result) {
		if (elder == null) {
			System.err.println("[GameRecordService] elder가 없어서 기록을 저장하지 않음 (테스트 실행 등)");
			return;
		}
		GameRecord record = new GameRecord(elder.getSeniorId(), gameType, difficulty, result.getScore(),
				LocalDateTime.now());
		record.getDetailData().putAll(result.getDetail());
		gameRecordDao.save(record); // 🚨 추후 DB 연동(play_record)에 맞춰 DAO 수정 필요!
	}

	public void savePlayRecord(int seniorId, int gameId, int difficultyValue, int playTimeSec, int correctCount,
			int errorCount, int baseScore, int finalScore, int isValid) {
		gameRecordDao.save(seniorId, gameId, difficultyValue, playTimeSec, correctCount, errorCount, baseScore,
				finalScore, isValid);
	}

	// 특정 어르신의 게임 기록 전체 조회
	public List<GameRecord> getRecordsOf(Integer seniorId) {
		return gameRecordDao.findByElder(seniorId);
	}

	// 기록 삭제 (관리자가 이상치 기록 보정할 때 사용)
	public void deleteRecord(String recordId) {
		try {
			int id = Integer.parseInt(recordId);
			gameRecordDao.delete(id); // 🌟 이 부분이 반드시 있어야 DAO의 DB 삭제 쿼리가 실행됩니다!
		} catch (NumberFormatException e) {
			System.err.println("[GameRecordService] 기록 ID 형식이 올바르지 않습니다: " + recordId);
		}
	}

	// [신규 추가] 명예의 전당 랭킹 데이터 가져오기!
	public List<String[]> getTopRankings(int gameId, int difficultyValue, int limit) {
		// GameRecordDao에 추가한 랭킹 조회 메서드를 호출합니다.
		return gameRecordDao.getTopRankings(gameId, difficultyValue, limit);
	}

	public int getHighestScore(int seniorId, int gameId, int difficultyValue) {
        return gameRecordDao.getHighestScore(seniorId, gameId, difficultyValue);
    }
	
}