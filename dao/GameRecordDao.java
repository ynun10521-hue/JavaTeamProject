package dao;

import model.GameRecord;

import java.util.List;
import java.util.stream.Collectors;

/** 게임 플레이 기록(GameRecord) 파일 저장/조회 담당 */
public class GameRecordDao extends GenericFileDAO<GameRecord> {

    public GameRecordDao() {
        super("game_records.dat");
    }

    @Override
    protected String extractId(GameRecord item) {
        return item.getRecordId();
    }

    /** 특정 어르신의 게임 기록만 조회 (S-05/S-06 게임 기록 화면에서 사용) */
    public List<GameRecord> findByElder(String elderId) {
        return findAll().stream()
                .filter(r -> elderId.equals(r.getElderId()))
                .collect(Collectors.toList());
    }
}
