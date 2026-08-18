package service;

import dao.GameRecordDao;
import model.Difficulty;
import model.Elder;
import model.GameRecord;
import model.GameResult;
import model.GameType;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 게임 결과 저장/조회를 담당하는 서비스.
 * 클래스설계서의 GameRecordService.saveResult()에 대응.
 * 모든 미니게임의 결과화면에서 게임 종류와 무관하게 이 메서드 하나로 기록을 저장함.
 */
public class GameRecordService {

    private final GameRecordDao gameRecordDao = new GameRecordDao();

    /** 게임 결과를 기록으로 저장 */
    public void saveResult(Elder elder, GameType gameType, Difficulty difficulty, GameResult result) {
        if (elder == null) {
            System.err.println("[GameRecordService] elder가 없어서 기록을 저장하지 않음 (테스트 실행 등)");
            return;
        }
        GameRecord record = new GameRecord(
                elder.getElderId(), gameType, difficulty, result.getScore(), LocalDateTime.now());
        record.getDetailData().putAll(result.getDetail());
        gameRecordDao.save(record);
    }

    /** 특정 어르신의 게임 기록 전체 조회 */
    public List<GameRecord> getRecordsOf(String elderId) {
        return gameRecordDao.findByElder(elderId);
    }

    /** 기록 삭제 (관리자가 이상치 기록 보정할 때 사용) */
    public void deleteRecord(String recordId) {
        gameRecordDao.delete(recordId);
    }
}
