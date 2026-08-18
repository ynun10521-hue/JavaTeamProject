package model;

import java.io.Serializable;

/** 6개 미니게임 종류. GameRecord/GameRecordService에서 어떤 게임인지 구분할 때 사용 */
public enum GameType implements Serializable {
    FOCUS_TARGET,
    MART_SHOPPING,
    WORD_MATCH,
    CARD_MATCH,
    FLAG_GAME,
    CHANGE_GIVING
}
