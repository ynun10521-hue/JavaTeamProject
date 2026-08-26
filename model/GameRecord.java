package model;
 
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
 
/**
 * 게임 한 판의 플레이 기록. S-05/S-06 게임 기록 화면, S-07/S-08 통계 화면에서 사용.
 */
public class GameRecord implements Serializable {
 
    private static final long serialVersionUID = 1L;
 
    private static final DateTimeFormatter CODE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
 
    private String recordId;
    private Integer seniorId;
    private GameType gameType;
    private Difficulty difficulty;
    private int score;
    private LocalDateTime playDateTime;
    private Map<String, Object> detailData = new HashMap<>();
    private boolean isValid;
 
    public GameRecord() {
    }
 
    public GameRecord(Integer seniorId, GameType gameType, Difficulty difficulty,
                       int score, LocalDateTime playDateTime) {
        this.seniorId = seniorId;
        this.gameType = gameType;
        this.difficulty = difficulty;
        this.score = score;
        this.playDateTime = playDateTime;
        this.recordId = getRecordCode();
    }
 
    public String getRecordId() {
        return recordId;
    }
 
    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }
 
    public Integer getSeniorId() {
        return seniorId;
    }
 
    public void setSeniorId(Integer seniorId) {
        this.seniorId = seniorId;
    }
 
    public GameType getGameType() {
        return gameType;
    }
 
    public void setGameType(GameType gameType) {
        this.gameType = gameType;
    }
 
    public Difficulty getDifficulty() {
        return difficulty;
    }
 
    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }
 
    public int getScore() {
        return score;
    }
 
    public void setScore(int score) {
        this.score = score;
    }
 
    public LocalDateTime getPlayDateTime() {
        return playDateTime;
    }
 
    public void setPlayDateTime(LocalDateTime playDateTime) {
        this.playDateTime = playDateTime;
    }
 
    public Map<String, Object> getDetailData() {
        return detailData;
    }
 
    public void setDetailData(Map<String, Object> detailData) {
        this.detailData = detailData;
    }

    public boolean isValid() {
        return isValid;
    }

    public void setValid(boolean valid) {
        isValid = valid;
    }
 
    // 예: 202608111624G1 -> "2026년 8월 11일 16시 24분" + 게임번호(G1 등)
    public String getRecordCode() {
        String timePart = (playDateTime != null) ? playDateTime.format(CODE_FORMAT) : "000000000000";
        return timePart + gameShortCode();
    }
 
    private String gameShortCode() {
        if (gameType == null) return "G0";
        return switch (gameType) {
            case FOCUS_TARGET -> "G1";
            case MART_SHOPPING -> "G2";
            case WORD_MATCH -> "G3";
            case CARD_MATCH -> "G4";
            case FLAG_GAME -> "G5";
            case CHANGE_GIVING -> "G6";
        };
    }
}
 
