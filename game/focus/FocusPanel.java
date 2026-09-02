package game.focus;

import game.SoundManager;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static game.focus.FocusUiComponents.*;

/**
 * G1. 집중 타겟 - 컨트롤러.
 * CardLayout으로 인트로/난이도/플레이/결과 4개 화면을 전환하고,
 * 게임 진행 로직(타일 채우기, 정오답 판정, 타이머, 점수 계산)을 전부 여기서 관리함.
 */
public class FocusPanel {

    // 난이도 정의: 격자 크기, 제한시간, 목표 개수, 색상
    public enum Difficulty {
        EASY("쉬 움", 3, 30, 10, DIFF_EASY),
        NORMAL("보 통", 4, 30, 15, DIFF_NORMAL),
        HARD("어 려 움", 5, 25, 20, DIFF_HARD);

        final String label;
        final int gridSize;
        final int timeLimitSec;
        final int targetCount;
        final Color color;

        Difficulty(String label, int gridSize, int timeLimitSec, int targetCount, Color color) {
            this.label = label;
            this.gridSize = gridSize;
            this.timeLimitSec = timeLimitSec;
            this.targetCount = targetCount;
            this.color = color;
        }
    }

    private static final int SCORE_CORRECT = 10;
    private static final int SCORE_WRONG = -5;

    // 아이템 풀 (실제 리소스 폴더: /images/images.focusgame/*.png)
    private static final String[][] ITEM_POOL = {
            {"사과", "/images/images.focusgame/apple.png"}, {"바나나", "/images/images.focusgame/banana.png"}, {"맥주", "/images/images.focusgame/beer.png"},
            {"비빔밥", "/images/images.focusgame/bibimbap.png"}, {"치킨", "/images/images.focusgame/chicken.png"}, {"커피", "/images/images.focusgame/coffee.png"},
            {"햄버거", "/images/images.focusgame/hamberger.png"}, {"라면", "/images/images.focusgame/ramen.png"}, {"소주", "/images/images.focusgame/soju.png"}, {"수박", "/images/images.focusgame/watermelon.png"}
    };

    private final JPanel cardContent = new JPanel(new CardLayout());
    private final Runnable onExit;
    private final Random random = new Random();
    private final Map<Difficulty, Integer> highScoreMap = new HashMap<>();

    Difficulty difficulty = Difficulty.NORMAL;
    String targetName;
    String targetImagePath;
    RoundedTileButton[] tiles;
    String[] tileName;
    int score = 0;
    int correctCount = 0;
    int wrongCount = 0;
    int timeLeft;
    Timer countdownTimer;
    boolean cleared = false;
    int targetsSpawnedSoFar; // 지금까지 판에 등장시킨 목표그림 누적 개수(스폰 총량 제한용)

    private boolean gameEnded = false;
    
    private final FocusIntroPanel introPanel;
    private final FocusDifficultyPanel difficultyPanel;
    private final FocusPlayPanel playPanel;
    private final FocusResultPanel resultPanel;

    // 기존 호출부(정상 시작) 호환용 - 인트로부터 시작
    public FocusPanel(Runnable onExit) {
        this(onExit, false);
    }

    public FocusPanel(Runnable onExit, boolean skipIntro) {
        this.onExit = onExit;
        cardContent.setOpaque(true);
        cardContent.setBackground(COLOR_OUTER_BG);
        introPanel = new FocusIntroPanel(this);
        difficultyPanel = new FocusDifficultyPanel(this);
        playPanel = new FocusPlayPanel(this);
        resultPanel = new FocusResultPanel(this);
        cardContent.add(introPanel, "INTRO");
        cardContent.add(difficultyPanel, "DIFFICULTY");
        cardContent.add(playPanel, "PLAY");
        cardContent.add(resultPanel, "RESULT");

        if (skipIntro) {
            showCard("DIFFICULTY");
        }
    }

    public JPanel getPanel() {
        cardContent.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        return cardContent;
    }

    public double getScale(int width, int height) {
        double scaleX = width / 900.0;
        double scaleY = height / 600.0;
        return Math.min(scaleX, scaleY);
    }

    void showCard(String name) {
        ((CardLayout) cardContent.getLayout()).show(cardContent, name);
    }

    // 밖(MainFrame)에서 이 게임의 난이도 화면으로 바로 이동시킬 때 씀
    public void showDifficultyScreen() {
        showCard("DIFFICULTY");
    }

    // 결과 화면의 "다른 게임" 버튼 -> 게임 선택 화면으로 나가기
    void onOtherGameClicked() {
        if (onExit != null) onExit.run();
    }

    // 결과 화면의 "다시하기" 버튼 -> 난이도부터 다시 선택하게 이동
    void onRestartClicked() {
        showCard("DIFFICULTY");
    }

    // 난이도 선택 시 호출: 해당 난이도로 게임을 초기화하고 플레이 화면으로 전환
    void initGame(Difficulty d) {
    	
    	gameEnded = false;
    	
        difficulty = d;
        score = 0;
        correctCount = 0;
        wrongCount = 0;
        timeLeft = d.timeLimitSec;
        cleared = false;
        targetsSpawnedSoFar = 0;

        int gridSize = d.gridSize;
        int cellCount = gridSize * gridSize;
        tiles = new RoundedTileButton[cellCount];
        tileName = new String[cellCount];

        String[] targetItem = ITEM_POOL[random.nextInt(ITEM_POOL.length)];
        targetName = targetItem[0];
        targetImagePath = targetItem[1];

        ImageIcon bigTargetIcon = getItemIcon(targetImagePath, 90, 90);
        playPanel.targetImageLabel.setIcon(bigTargetIcon);
        playPanel.guideLabel.setText(targetName + particleEulReul(targetName) + " 모두 찾으세요!");

        updateStatusLabel();

        playPanel.gridPanel.removeAll();
        playPanel.gridPanel.setLayout(new GridLayout(gridSize, gridSize, 12, 12));
        for (int i = 0; i < cellCount; i++) {
            RoundedTileButton tile = new RoundedTileButton();
            final int index = i;
            tile.addActionListener(e -> onTileClicked(index));
            tiles[i] = tile;
            playPanel.gridPanel.add(tile);
        }

        // 처음 등장시킬 목표그림 개수: 쉬움은 1개, 보통/어려움은 1~2개 (총 스폰 예산=targetCount를 넘지 않게)
        int initialSpawnCount = (difficulty == Difficulty.EASY) ? 1 : (1 + random.nextInt(2));
        initialSpawnCount = Math.min(initialSpawnCount, difficulty.targetCount);

        List<Integer> targetIndices = new ArrayList<>();
        while (targetIndices.size() < initialSpawnCount) {
            int randIdx = random.nextInt(cellCount);
            if (!targetIndices.contains(randIdx)) {
                targetIndices.add(randIdx);
            }
        }
        targetsSpawnedSoFar += targetIndices.size();

        for (int i = 0; i < cellCount; i++) {
            assignRandomItemToTile(i, targetIndices.contains(i));
        }
        ensureAtLeastOneTarget();

        playPanel.gridPanel.revalidate();
        playPanel.gridPanel.repaint();

        updateClockLabel();

        if (countdownTimer != null && countdownTimer.isRunning()) {
            countdownTimer.stop();
        }
        countdownTimer = new Timer(1000, e -> {
            // 더 이상 카운트다운을 진행하지 않고, 무효 기록(is_valid=0)으로 즉시 저장 후 종료.
            if (!playPanel.isShowing()) {
                countdownTimer.stop();
                cleared = false;
                endGame(false);
                return;
            }

            timeLeft--;
            updateClockLabel();

            if (timeLeft > 0 && timeLeft <= 5) {
                SoundManager.playSound("tick.wav"); // 5초 이하 카운트다운 효과음
            }

            if (timeLeft <= 0) {
                countdownTimer.stop();
                cleared = false;
                endGame(true);
            }
        });
        countdownTimer.start();

        showCard("PLAY");
    }

    private ImageIcon getItemIcon(String path, int width, int height) {
        java.net.URL imgURL = getClass().getResource(path);
        if (imgURL != null) {
            ImageIcon icon = new ImageIcon(imgURL);
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } else {
            System.err.println("이미지를 찾을 수 없습니다: " + path);
            return null;
        }
    }

    // 타일에 아이템 배정 (상/하/좌/우 인접 칸 중복 방지 적용)
    private void assignRandomItemToTile(int index, boolean forceTarget) {
        String name;
        String imagePath;
        int gridSize = difficulty.gridSize;

        if (forceTarget) {
            name = targetName;
            imagePath = targetImagePath;
        } else {
            String[] item;
            int attempts = 0;
            do {
                item = ITEM_POOL[random.nextInt(ITEM_POOL.length)];
                name = item[0];
                imagePath = item[1];
                attempts++;
            } while (name.equals(targetName) || (isAdjacentDuplicate(index, name, gridSize) && attempts < 20));
        }

        tileName[index] = name;
        int iconSize = 80 - (gridSize - 3) * 15;
        ImageIcon icon = getItemIcon(imagePath, iconSize, iconSize);

        tiles[index].setText("");
        tiles[index].setIcon(icon);
        tiles[index].setBackground(COLOR_CARD);
    }

    private boolean isAdjacentDuplicate(int index, String candidateName, int gridSize) {
        int row = index / gridSize;
        int col = index % gridSize;
        int[] dRow = {-1, 1, 0, 0};
        int[] dCol = {0, 0, -1, 1};
        for (int i = 0; i < 4; i++) {
            int adjRow = row + dRow[i];
            int adjCol = col + dCol[i];
            if (adjRow >= 0 && adjRow < gridSize && adjCol >= 0 && adjCol < gridSize) {
                int adjIndex = adjRow * gridSize + adjCol;
                if (tileName[adjIndex] != null && candidateName.equals(tileName[adjIndex])) {
                    return true;
                }
            }
        }
        return false;
    }

    private void ensureAtLeastOneTarget() {
        int currentTargetCount = 0;
        for (String name : tileName) {
            if (targetName.equals(name)) currentTargetCount++;
        }
        int budget = difficulty.targetCount + wrongCount;
        if (currentTargetCount == 0 && tileName.length > 0 && targetsSpawnedSoFar < budget) {
            assignRandomItemToTile(random.nextInt(tileName.length), true);
            targetsSpawnedSoFar++;
        }
    }

    private void onTileClicked(int index) {
        if (countdownTimer == null || !countdownTimer.isRunning()) return;

        boolean isCorrect = targetName.equals(tileName[index]);
        if (isCorrect) {
            score += SCORE_CORRECT;
            correctCount++;
            SoundManager.playSound("correct.wav"); // 정답 효과음
        } else {
            score = Math.max(0, score + SCORE_WRONG);
            wrongCount++;
            SoundManager.playSound("wrong.wav"); // 오답 효과음
        }
        updateStatusLabel();

        // 1) 먼저 정답=초록 / 오답=빨강(분홍) 색으로 잠깐 표시
        RoundedTileButton clicked = tiles[index];
        clicked.setBackground(isCorrect ? COLOR_CORRECT : COLOR_WARN);
        clicked.setEnabled(false);

        // 2) 플래시가 눈에 보인 뒤(300ms) 처리 — 오답이면 다른 함정 그림으로, 정답이면 스폰 로직까지 진행
        Timer flashTimer = new Timer(300, e -> {
            clicked.setEnabled(true);

            if (!isCorrect) {
                assignRandomItemToTile(index, false);
                return;
            }

            if (correctCount >= difficulty.targetCount) {
                countdownTimer.stop();
                cleared = true;
                endGame(true);
                return;
            }

            // 클릭한 칸은 함정 그림으로 비움 (같은 자리에 다시 정답이 뜨는 건 아래 스폰 로직이 담당)
            assignRandomItemToTile(index, false);

            // 목표(정답) 그림을 새로 몇 개 더 등장시킬지 결정
            // 총 스폰 예산 = 목표 개수(targetCount) + 지금까지 틀린 횟수(wrongCount) -> 안 틀리면 딱 목표개수만큼만 등장
            int budget = difficulty.targetCount + wrongCount;
            int remainingBudget = budget - targetsSpawnedSoFar;
            if (remainingBudget > 0) {
                int desired = (difficulty == Difficulty.EASY) ? 1 : (1 + random.nextInt(2)); // 쉬움=1개, 보통/어려움=1~2개
                int spawnCount = Math.min(desired, remainingBudget);

                List<Integer> chosen = new ArrayList<>();
                int guard = 0;
                while (chosen.size() < spawnCount && guard < 50) {
                    int r = random.nextInt(tileName.length);
                    if (!targetName.equals(tileName[r]) && !chosen.contains(r)) {
                        chosen.add(r);
                        assignRandomItemToTile(r, true);
                    }
                    guard++;
                }
                targetsSpawnedSoFar += chosen.size();
            }

            ensureAtLeastOneTarget();
        });
        flashTimer.setRepeats(false);
        flashTimer.start();
    }

    // 단어의 마지막 글자 받침 유무로 "을"/"를" 조사를 판별
    private String particleEulReul(String word) {
        if (word == null || word.isEmpty()) return "을";
        char last = word.charAt(word.length() - 1);
        if (last >= 0xAC00 && last <= 0xD7A3) {
            int batchim = (last - 0xAC00) % 28;
            return batchim == 0 ? "를" : "을";
        }
        return "을";
    }

    private void updateClockLabel() {
        playPanel.clockLabel.setText("남은시간: " + timeLeft);
    }

    private void updateStatusLabel() {
        playPanel.statusLabel.setText(
                "점수 " + score + " · " + correctCount + "/" + difficulty.targetCount + " 찾음 · 오답 " + wrongCount);
    }

    /**
     * G1-03 결과 처리: 점수 계산 + DB 저장.
     * @param isValid true면 정상 종료(시간초과/클리어)라서 결과 화면까지 보여줌.
     *                false면 사이드바 등으로 화면을 벗어나 방치된 경우라서 DB에는 is_valid=0으로 남기되
     *                결과 화면으로 강제로 데려오지 않음*/
    private void endGame(boolean isValid) {
    	
    	 // 이미 종료 처리가 끝났다면 중복 실행 방지
        if (gameEnded) {
            return;
        }

        gameEnded = true;
    	
        int maxRawForDifficulty = difficulty.targetCount * SCORE_CORRECT;
        int displayScore = Math.max(0, Math.min(100, Math.round(score * 100f / maxRawForDifficulty)));

        saveScoreToDB(score, displayScore, isValid);

        if (!isValid) {
            return;
        }

        // 클리어 성공 여부에 따라 다른 종료 효과음 재생
        if (cleared) {
            SoundManager.playSound("clear.wav");
        } else {
            SoundManager.playSound("timeover.wav");
        }

        int previousHighScore = highScoreMap.getOrDefault(difficulty, 0);
        int highScore = Math.max(previousHighScore, displayScore);
        highScoreMap.put(difficulty, highScore);

        resultPanel.resultDifficultyBadge.setText("난이도 " + difficulty.label);
        resultPanel.resultDifficultyBadge.setBg(difficulty.color);
        resultPanel.resultChart.setValues(displayScore, highScore, 100, difficulty.color);

        showCard("RESULT");
    }

    private static final int FOCUS_GAME_ID = 2;

    private void saveScoreToDB(int rawScore, int convertedScore, boolean isValid) {
        model.Elder currentElder = view.SessionContext.getInstance().getCurrentMember();
        if (currentElder == null || currentElder.getSeniorId() == null) {
            System.out.println("[FocusPanel] 선택된 어르신이 없어서 기록을 저장하지 않음(단독 실행 테스트 등)");
            return;
        }

        String sql = "INSERT INTO play_record (senior_id, game_id, difficulty, play_time_sec, correct_count, "
                + "error_count, base_score, final_score, converted_score, is_valid, played_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

        try (java.sql.Connection conn = dao.DBUtil.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int diffCode = difficulty.ordinal() + 1; // EASY=1, NORMAL=2, HARD=3
            int elapsedSec = Math.max(0, difficulty.timeLimitSec - timeLeft);

            pstmt.setInt(1, currentElder.getSeniorId());
            pstmt.setInt(2, FOCUS_GAME_ID);
            pstmt.setInt(3, diffCode);
            pstmt.setInt(4, elapsedSec);
            pstmt.setInt(5, correctCount);
            pstmt.setInt(6, wrongCount);
            pstmt.setInt(7, rawScore);
            pstmt.setInt(8, rawScore);
            pstmt.setInt(9, convertedScore);
            pstmt.setInt(10, isValid ? 1 : 0); // 방치되어 끝난 경우 0으로 저장됨

            pstmt.executeUpdate();
            System.out.println("[FocusPanel] 점수 저장 성공! (유효여부=" + (isValid ? 1 : 0) + ")");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("[FocusPanel] 점수 저장 실패: " + e.getMessage());
        }
    }

    // 단독 실행 테스트용 main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("인지마루 v1.0");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1160, 900);
            frame.setLocationRelativeTo(null);

            FocusPanel game = new FocusPanel(
                    () -> JOptionPane.showMessageDialog(frame, "게임 선택 화면(S-12)으로 이동 (아직 미구현)")
            );
            frame.setContentPane(game.getPanel());
            frame.setVisible(true);
        });
    }
}