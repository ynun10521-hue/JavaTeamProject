package game.word;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import game.SoundManager;

import model.Difficulty;
import view.ThemeManager;
import view.HelpIcon;

public class WordGamePanel extends JPanel {

    // 🌟 게임 종료 신호와 점수를 메인 화면으로 전달할 리스너
    public interface WordGameListener {
        void onGameOver(int score, int correctCount, int errorCount, int playTimeSec, boolean isValid);
    }

    private WordGameListener gameListener;

    public void setGameListener(WordGameListener listener) {
        this.gameListener = listener;
    }

    class WordData {
        String imagePath;
        String answer;

        public WordData(String imagePath, String answer) {
            this.imagePath = imagePath;
            this.answer = answer;
        }
    }

    // 카테고리별 전체 문제 보관 창고
    private List<WordData> objPool = new ArrayList<>();
    private List<WordData> sokPool = new ArrayList<>();
    private List<WordData> sajaPool = new ArrayList<>();

    private JLayeredPane layeredPane = new JLayeredPane();

    private JPanel infoPanel = new JPanel(new BorderLayout());
    private JLabel progressLabel = new JLabel("문제: 1 / 10");
    private JLabel timeLabel = new JLabel("남은 시간: 120초");

    // 게임 콘텐츠를 담는 보정된 둥근 크림색 카드 패널
    private JPanel mainPanel = new ThemeManager.RoundedPanel(
            ThemeManager.CREAM_BG, ThemeManager.DARK_BG, ThemeManager.CARD_BORDER_WIDTH, ThemeManager.ARC_LARGE);
    private JPanel questionPanel = new JPanel(new BorderLayout());
    private JPanel answerPanel = new JPanel();
    private JPanel choicePanel = new JPanel();
    private JPanel bottomContainer = new JPanel(new BorderLayout());

    private JPanel feedbackPanel = new JPanel(new BorderLayout());
    private JLabel feedbackLabel = new JLabel("", SwingConstants.CENTER);

    private JLabel imageLabel = new JLabel("", SwingConstants.CENTER);
    private Image currentImage;

    private static final String DECOY_CHARS = "가나다라마바사아자차카타파하거너더러머버서어저처커터퍼허고노도로모보소오조초코토포호기니디리미비시이지치키티피히구누두루무부수우주추쿠투푸후";

    private final int MAX_QUESTIONS = 10;
    private List<WordData> problemList = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int correctCount = 0;
    private int wrongCount = 0;
    private int currentAttempt = 0;
    private int retryCount = 0;

    private Timer gameTimer;
    private int timeLeft = 120;
    private boolean isGameOver = false;

    private WordData currentProblem;
    private String currentAnswer = "";
    private List<String> userInputList = new ArrayList<>();
    private Difficulty currentDifficulty;

    public WordGamePanel() {
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG); // 모서리 외각에 비쳐 보이는 기본 배경색 지정

        layeredPane.setOpaque(false);
        layeredPane.setPreferredSize(new Dimension(800, 600));
        add(layeredPane, BorderLayout.CENTER);

        mainPanel.setLayout(new BorderLayout());
        mainPanel.setOpaque(false);

        // --- 상단 타이머 및 진행도 UI 세팅 ---
        infoPanel.removeAll();
        infoPanel.setLayout(new GridLayout(1, 3));

        HelpIcon helpIcon = new HelpIcon(
                "- 그림과 설명을 보고 알맞은 낱말을 맞춰 주세요.<br>"
                        + "- 아래 글자를 눌러 빈칸에 낱말을 완성해 주세요.<br>"
                        + "- 틀려도 한 번 더 도전할 수 있습니다."
        );

        JPanel progressHelpPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        progressHelpPanel.setOpaque(false);
        progressHelpPanel.add(progressLabel);
        progressHelpPanel.add(helpIcon);

        JPanel leftBox = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftBox.setOpaque(false);
        leftBox.add(progressHelpPanel);

        JPanel centerBox = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerBox.setOpaque(false);
        centerBox.add(timeLabel);

        JPanel rightBox = new JPanel();
        rightBox.setOpaque(false);

        infoPanel.add(leftBox);
        infoPanel.add(centerBox);
        infoPanel.add(rightBox);

        infoPanel.setBorder(BorderFactory.createEmptyBorder(25, 40, 10, 0));
        infoPanel.setOpaque(false);
        timeLabel.setForeground(Color.RED);

        // --- 배경색 투명화 세팅 ---
        questionPanel.setOpaque(false);
        answerPanel.setOpaque(false);
        choicePanel.setOpaque(false);
        bottomContainer.setOpaque(false);

        bottomContainer.add(answerPanel, BorderLayout.NORTH);
        bottomContainer.add(choicePanel, BorderLayout.CENTER);

        mainPanel.add(infoPanel, BorderLayout.NORTH);
        mainPanel.add(questionPanel, BorderLayout.CENTER);
        mainPanel.add(bottomContainer, BorderLayout.SOUTH);
        mainPanel.setBounds(0, 0, 800, 600);

        // --- 정오답 피드백 레이어 ---
        feedbackPanel.setBounds(0, 0, 800, 600);
        feedbackPanel.setOpaque(false);
        feedbackPanel.add(feedbackLabel, BorderLayout.CENTER);
        feedbackPanel.setVisible(false);

        layeredPane.add(mainPanel, Integer.valueOf(0));
        layeredPane.add(feedbackPanel, Integer.valueOf(1));

        initGameTimer();
        initDataPools();

        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int newWidth = getWidth();
                int newHeight = getHeight();
                mainPanel.setBounds(0, 0, newWidth, newHeight);
                feedbackPanel.setBounds(0, 0, newWidth, newHeight);
                adjustUIForScreenSize();
            }
        });
    }

    private void initDataPools() {
        // [1] obj (사물/동물)
        objPool.add(new WordData("images/images.wordgame/obj/bag.png", "가방"));
        objPool.add(new WordData("images/images.wordgame/obj/dog.png", "강아지"));
        objPool.add(new WordData("images/images.wordgame/obj/cat.png", "고양이"));
        objPool.add(new WordData("images/images.wordgame/obj/hat.png", "모자"));
        objPool.add(new WordData("images/images.wordgame/obj/banana.png", "바나나"));
        objPool.add(new WordData("images/images.wordgame/obj/pear.png", "배"));
        objPool.add(new WordData("images/images.wordgame/obj/apple.png", "사과"));
        objPool.add(new WordData("images/images.wordgame/obj/lion.png", "사자"));
        objPool.add(new WordData("images/images.wordgame/obj/watermelon.png", "수박"));
        objPool.add(new WordData("images/images.wordgame/obj/shoes.png", "신발"));
        objPool.add(new WordData("images/images.wordgame/obj/icecream.png", "아이스크림"));
        objPool.add(new WordData("images/images.wordgame/obj/glasses.png", "안경"));
        objPool.add(new WordData("images/images.wordgame/obj/key.png", "열쇠"));
        objPool.add(new WordData("images/images.wordgame/obj/umbrella.png", "우산"));
        objPool.add(new WordData("images/images.wordgame/obj/book.png", "책"));
        objPool.add(new WordData("images/images.wordgame/obj/bed.png", "침대"));
        objPool.add(new WordData("images/images.wordgame/obj/elephant.png", "코끼리"));
        objPool.add(new WordData("images/images.wordgame/obj/rabbit.png", "토끼"));
        objPool.add(new WordData("images/images.wordgame/obj/penguin.png", "펭귄"));
        objPool.add(new WordData("images/images.wordgame/obj/grape.png", "포도"));
        objPool.add(new WordData("images/images.wordgame/obj/pizza.png", "피자"));
        objPool.add(new WordData("images/images.wordgame/obj/hamburger.png", "햄버거"));
        objPool.add(new WordData("images/images.wordgame/obj/tiger.png", "호랑이"));

        // [2] sok (속담)
        sokPool.add(new WordData("images/images.wordgame/sok/frog.png", "개구리"));
        sokPool.add(new WordData("images/images.wordgame/sok/seeing_believing.png", "불여일견"));
        sokPool.add(new WordData("images/images.wordgame/sok/knock_bridge.png", "두들겨보고건너라"));
        sokPool.add(new WordData("images/images.wordgame/sok/dark_lamp.png", "어둡다"));
        sokPool.add(new WordData("images/images.wordgame/sok/habit_eighty.png", "여든까지간다"));
        sokPool.add(new WordData("images/images.wordgame/sok/nice_words.png", "오는말이곱다"));
        sokPool.add(new WordData("images/images.wordgame/sok/fix_barn.png", "외양간고친다"));
        sokPool.add(new WordData("images/images.wordgame/sok/dust_mountain.png", "태산"));
        sokPool.add(new WordData("images/images.wordgame/sok/first_step.png", "한걸음부터"));

        // [3] saja (사자성어)
        sajaPool.add(new WordData("images/images.wordgame/saja/sweet_bitter.png", "감탄고토"));
        sajaPool.add(new WordData("images/images.wordgame/saja/share_joys.png", "동거동락"));
        sajaPool.add(new WordData("images/images.wordgame/saja/wrong_answer.png", "동문서답"));
        sajaPool.add(new WordData("images/images.wordgame/saja/snow_frost.png", "설상가상"));
        sajaPool.add(new WordData("images/images.wordgame/saja/eight_nine.png", "십중팔구"));
        sajaPool.add(new WordData("images/images.wordgame/saja/other_shoes.png", "역지사지"));
        sajaPool.add(new WordData("images/images.wordgame/saja/ready_safe.png", "유비무환"));
        sajaPool.add(new WordData("images/images.wordgame/saja/two_birds.png", "일석이조"));
        sajaPool.add(new WordData("images/images.wordgame/saja/reap_sow.png", "자업자득"));
        sajaPool.add(new WordData("images/images.wordgame/saja/three_days.png", "작심삼일"));
        sajaPool.add(new WordData("images/images.wordgame/saja/horse_mountain.png", "주마간산"));
        sajaPool.add(new WordData("images/images.wordgame/saja/other_stone.png", "타산지석"));
    }

    private void adjustUIForScreenSize() {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;

        int paddingX = w / 10;
        choicePanel.setBorder(BorderFactory.createEmptyBorder(20, paddingX, 40, paddingX));

        int titleFontSize = Math.max(20, w / 50);
        progressLabel.setFont(new Font("맑은 고딕", Font.BOLD, titleFontSize));
        timeLabel.setFont(new Font("맑은 고딕", Font.BOLD, titleFontSize));

        int btnFontSize = Math.max(36, w / 35);
        for (Component c : choicePanel.getComponents()) {
            c.setFont(new Font("맑은 고딕", Font.BOLD, btnFontSize));
            c.setPreferredSize(null);
        }

        int slotFontSize = Math.max(40, w / 30);
        int slotSize = Math.max(80, w / 15);
        for (Component c : answerPanel.getComponents()) {
            c.setFont(new Font("맑은 고딕", Font.BOLD, slotFontSize));
            c.setPreferredSize(new Dimension(slotSize, slotSize));
        }

        if (currentImage != null) {
            int originalW = currentImage.getWidth(null);
            int originalH = currentImage.getHeight(null);

            if (originalW > 0 && originalH > 0) {
                int maxAllowedWidth = (int) (w * 0.7);
                int maxAllowedHeight = (int) (h * 0.45);

                double widthRatio = (double) maxAllowedWidth / originalW;
                double heightRatio = (double) maxAllowedHeight / originalH;
                double scale = Math.min(widthRatio, heightRatio);

                int scaledW = (int) (originalW * scale);
                int scaledH = (int) (originalH * scale);

                Image scaledImg = currentImage.getScaledInstance(scaledW, scaledH, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImg));
            }
        }

        revalidate();
        repaint();
    }

    private void initGameTimer() {
        gameTimer = new Timer(1000, e -> {
            if (!isShowing()) {
                gameTimer.stop();
                isGameOver = true;
                if (gameListener != null) {
                    int playedTime = 120 - timeLeft;
                    gameListener.onGameOver(0, correctCount, wrongCount, playedTime, false);
                }
                return;
            }

            if (isGameOver) return;
            timeLeft--;
            timeLabel.setText("남은 시간: " + timeLeft + "초");
            if (timeLeft <= 0) {
                timeOutEndGame();
            }
        });
    }

    public void startGame(Difficulty difficulty) {
        this.currentDifficulty = difficulty;
        this.isGameOver = false;
        this.currentQuestionIndex = 0;
        this.correctCount = 0;
        this.wrongCount = 0;
        this.timeLeft = 120;
        timeLabel.setText("남은 시간: " + timeLeft + "초");

        problemList.clear();

        Collections.shuffle(objPool);
        Collections.shuffle(sokPool);
        Collections.shuffle(sajaPool);

        if (difficulty == Difficulty.EASY) {
            problemList.addAll(objPool.subList(0, 8));
            problemList.addAll(sokPool.subList(0, 2));
        } else if (difficulty == Difficulty.NORMAL) {
            problemList.addAll(objPool.subList(0, 4));
            problemList.addAll(sokPool.subList(0, 4));
            problemList.addAll(sajaPool.subList(0, 2));
        } else if (difficulty == Difficulty.HARD) {
            problemList.addAll(objPool.subList(0, 2));
            problemList.addAll(sokPool.subList(0, 4));
            problemList.addAll(sajaPool.subList(0, 4));
        }

        Collections.shuffle(problemList);

        gameTimer.start();
        loadNextProblem();
    }

    private void loadNextProblem() {
        if (currentQuestionIndex >= MAX_QUESTIONS) {
            endGame();
            return;
        }

        progressLabel.setText("문제: " + (currentQuestionIndex + 1) + " / " + MAX_QUESTIONS);

        this.currentProblem = problemList.get(currentQuestionIndex);
        this.currentAnswer = currentProblem.answer;
        this.userInputList.clear();
        this.currentAttempt = 0;

        questionPanel.removeAll();
        currentImage = new ImageIcon(currentProblem.imagePath).getImage();
        questionPanel.add(imageLabel, BorderLayout.CENTER);

        updateAnswerPanel();
        feedbackPanel.setVisible(false);

        int rows = 2, cols = 4;
        if (currentDifficulty == Difficulty.NORMAL) { rows = 3; cols = 5; }
        else if (currentDifficulty == Difficulty.HARD) { rows = 3; cols = 6; }

        choicePanel.removeAll();
        choicePanel.setLayout(new GridLayout(rows, cols, 15, 15));

        List<String> charList = new ArrayList<>();
        for (char c : currentAnswer.toCharArray()) { charList.add(String.valueOf(c)); }

        int decoyCount = (rows * cols) - currentAnswer.length();
        for (int i = 0; i < decoyCount; i++) { charList.add(getRandomDecoyChar(currentAnswer)); }

        Collections.shuffle(charList);

        for (String text : charList) {
            JButton btn = new JButton(text);
            btn.setBackground(Color.WHITE);
            btn.setForeground(Color.BLACK);
            btn.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 3));
            btn.setFocusPainted(false);
            btn.addActionListener(e -> onChoiceButtonClicked(text));
            choicePanel.add(btn);
        }

        adjustUIForScreenSize();
    }

    private void onChoiceButtonClicked(String text) {
        if (isGameOver) return;
        if (userInputList.size() < currentAnswer.length()) {
            userInputList.add(text);
            updateAnswerPanel();
            if (userInputList.size() == currentAnswer.length()) { checkAnswer(); }
        }
    }

    private void updateAnswerPanel() {
        answerPanel.removeAll();
        answerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 30));

        for (int i = 0; i < currentAnswer.length(); i++) {
            JButton slotBtn = new JButton();
            slotBtn.setBackground(Color.WHITE);
            slotBtn.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));

            if (i < userInputList.size()) {
                slotBtn.setText(userInputList.get(i));
                final int indexToRemove = i;
                slotBtn.addActionListener(e -> undoInput(indexToRemove));
            }
            answerPanel.add(slotBtn);
        }
        adjustUIForScreenSize();
    }

    private void undoInput(int index) {
        if (isGameOver) return;
        while (userInputList.size() > index) {
            userInputList.remove(userInputList.size() - 1);
        }
        updateAnswerPanel();
    }

    private void checkAnswer() {
        String userAnswer = String.join("", userInputList);
        disableAllButtons(true);
        if (userAnswer.equals(currentAnswer)) {
            correctCount++;
            showCorrectFeedback();
        } else {
            currentAttempt++;

            if (currentAttempt == 1) {
                retryCount++;
                showRetryFeedback();
            } else {
                wrongCount++;
                showWrongFeedback();
            }
        }
    }

    private void showRetryFeedback() {
        feedbackLabel.setText("<html><div style='text-align: center;'><span style='font-size:350px; color:red;'>✕</span><br><h2 style='font-size:40px; color:black;'>한 번 더 기회를 드릴게요!</h2></div></html>");
        feedbackPanel.setOpaque(false);
        feedbackPanel.setVisible(true);

        Timer timer = new Timer(1500, e -> {
            if (!isGameOver) {
                feedbackPanel.setVisible(false);
                userInputList.clear();
                updateAnswerPanel();
                disableAllButtons(false);
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void showCorrectFeedback() {
        SoundManager.playSound("correct.wav");
        feedbackLabel.setText("◯");
        feedbackLabel.setFont(new Font("SansSerif", Font.PLAIN, 400));
        feedbackLabel.setForeground(new Color(80, 221, 60));

        feedbackPanel.setOpaque(false);
        feedbackPanel.setVisible(true);

        Timer timer = new Timer(1500, e -> {
            if (!isGameOver) {
                currentQuestionIndex++;
                disableAllButtons(false);
                loadNextProblem();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void showWrongFeedback() {
        SoundManager.playSound("wrong.wav");
        feedbackLabel.setText("✕");
        feedbackLabel.setFont(new Font("SansSerif", Font.PLAIN, 450));
        feedbackLabel.setForeground(Color.RED);

        feedbackPanel.setOpaque(false);
        feedbackPanel.setVisible(true);

        Timer blinkTimer = new Timer(400, null);
        blinkTimer.addActionListener(new ActionListener() {
            int blinkCount = 0;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isGameOver) { blinkTimer.stop(); return; }
                blinkCount++;
                feedbackLabel.setVisible(!feedbackLabel.isVisible());
                if (blinkCount >= 3) {
                    blinkTimer.stop();
                    feedbackLabel.setVisible(true);
                    showAnswerPopup();
                }
            }
        });
        blinkTimer.start();
    }

    private void showAnswerPopup() {
        if (isGameOver) return;

        String popupStyle = "<html><div style='text-align: center; background-color: white; padding: 40px; border: 5px solid red; border-radius: 20px;'>"
                + "<h1 style='font-size: 50px; color: black; margin: 0;'>오답</h1>"
                + "<h2 style='font-size: 30px; color: black;'>아쉽습니다!!</h2>"
                + "<h2 style='font-size: 30px; color: red; margin: 0;'>정답 : " + currentAnswer + "</h2></div></html>";

        feedbackLabel.setText(popupStyle);
        feedbackPanel.setBackground(new Color(0, 0, 0, 120));
        feedbackPanel.setOpaque(true);

        Timer timer = new Timer(2500, e -> {
            if (!isGameOver) {
                currentQuestionIndex++;
                disableAllButtons(false);
                loadNextProblem();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void timeOutEndGame() {
        isGameOver = true;
        gameTimer.stop();
        int unplayedCount = MAX_QUESTIONS - currentQuestionIndex;
        wrongCount += unplayedCount;
        disableAllButtons(true);
        endGame();
    }

    private void endGame() {
        isGameOver = true;
        if (gameTimer != null) gameTimer.stop();

        if (correctCount == MAX_QUESTIONS) {
            SoundManager.playSound("game_clear.wav");
        } else {
            SoundManager.playSound("game_over.wav");
        }

        int baseScore = correctCount * 7;
        int timeScore = 0;
        if (correctCount > 0) {
            if (timeLeft >= 90) {
                timeScore = 30;
            } else {
                timeScore = (int) Math.round(((double) timeLeft / 90.0) * 30.0);
            }
        }

        int penalty = retryCount;
        int finalScore = baseScore + timeScore - penalty;
        finalScore = Math.min(100, Math.max(0, finalScore));

        if (gameListener != null) {
            int playedTime = 120 - timeLeft;
            gameListener.onGameOver(finalScore, correctCount, wrongCount, playedTime, true);
        }
    }

    private void disableAllButtons(boolean disable) {
        for (Component c : choicePanel.getComponents()) { c.setEnabled(!disable); }
        for (Component c : answerPanel.getComponents()) { c.setEnabled(!disable); }
    }

    private String getRandomDecoyChar(String answer) {
        Random random = new Random();
        while (true) {
            int index = random.nextInt(DECOY_CHARS.length());
            String pick = String.valueOf(DECOY_CHARS.charAt(index));
            if (!answer.contains(pick)) { return pick; }
        }
    }
}