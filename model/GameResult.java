package model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 미니게임 결과를 게임 종류와 무관하게 통일된 형태로 담는 DTO.
 * detail 맵에는 게임별로 다른 부가정보(예: 성공/시간종료 여부, 신기록 등)를 자유롭게 넣음.
 */
public class GameResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int score;
    private final int highScore;
    private final int correctCount;
    private final int wrongCount;
    private final long elapsedTimeMillis;
    private final Map<String, Object> detail;

    public GameResult(int score, int highScore, int correctCount, int wrongCount, long elapsedTimeMillis) {
        this(score, highScore, correctCount, wrongCount, elapsedTimeMillis, new HashMap<>());
    }

    public GameResult(int score, int highScore, int correctCount, int wrongCount,
                       long elapsedTimeMillis, Map<String, Object> detail) {
        this.score = score;
        this.highScore = highScore;
        this.correctCount = correctCount;
        this.wrongCount = wrongCount;
        this.elapsedTimeMillis = elapsedTimeMillis;
        this.detail = detail;
    }

    public int getScore() {
        return score;
    }

    public int getHighScore() {
        return highScore;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getWrongCount() {
        return wrongCount;
    }

    public long getElapsedTimeMillis() {
        return elapsedTimeMillis;
    }

    public Map<String, Object> getDetail() {
        return detail;
    }
}
