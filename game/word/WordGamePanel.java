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

    // 게임 콘텐츠를 담는 카드 배경을 둥근 크림색 카드로 교체 (그 외 이 필드를 쓰는 로직은 전혀 안 건드림)
    private JPanel mainPanel = new ThemeManager.RoundedPanel(
            ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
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
        setBackground(ThemeManager.DARK_BG); // 카드 모서리가 둥글게 깎이는 부분에 비치는 바깥 배경색
        mainPanel.setLayout(new BorderLayout()); // RoundedPanel로 바뀌면서 레이아웃을 따로 지정해줌
        layeredPane.setPreferredSize(new Dimension(800, 600));
        add(layeredPane, BorderLayout.CENTER);

     // --- 상단 타이머 및 진행도 UI 세팅 ---
        infoPanel.removeAll(); // 기존 세팅 지우기
        infoPanel.setLayout(new GridLayout(1, 3)); // 상단을 3등분으로 쪼개서 영역 분리!
        
        //도움말 아이콘 추가 + 아이콘과 제목 공간 병합
        HelpIcon helpIcon = new HelpIcon(
                "- 그림과 설명을 보고 알맞은 낱말을 맞춰 주세요.<br>"
                + "- 아래 글자를 눌러 빈칸에 낱말을 완성해 주세요.<br>"
                + "- 틀려도 한 번 더 도전할 수 있습니다."
        );

        JPanel progressHelpPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        progressHelpPanel.setOpaque(false);
        progressHelpPanel.add(progressLabel);
        progressHelpPanel.add(helpIcon);
        
        // 1. 왼쪽 구역 (33%): 현재 문제 진행도
        JPanel leftBox = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftBox.setOpaque(false);
        leftBox.add(progressHelpPanel);
        
        // 2. 가운데 구역 (33%): 타이머 (화면 정중앙 고정 = 절대 안 겹치는 안전지대!)
        JPanel centerBox = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerBox.setOpaque(false);
        centerBox.add(timeLabel);
        
        // 3. 오른쪽 구역 (33%): 텅 빈 공간 (햄버거 메뉴와 사이드바가 덮을 수 있게 비워둠!)
        JPanel rightBox = new JPanel(); 
        rightBox.setOpaque(false);

        // 조립하기
        infoPanel.add(leftBox);
        infoPanel.add(centerBox);
        infoPanel.add(rightBox);

        // 햄버거 버튼과 높이가 맞도록 위쪽 여백(25)을 주고 좌측 여백(40) 확보
        infoPanel.setBorder(BorderFactory.createEmptyBorder(25, 40, 10, 0));
        infoPanel.setOpaque(false); // 배경 투명화
        timeLabel.setForeground(Color.RED);

       
        // --- 배경색 세팅 ---
        Color lightYellowBg = ThemeManager.CREAM_BG;
        ((ThemeManager.RoundedPanel) mainPanel).setBg(lightYellowBg);
        questionPanel.setBackground(lightYellowBg);
        answerPanel.setBackground(lightYellowBg);
        choicePanel.setBackground(lightYellowBg);
        bottomContainer.setBackground(lightYellowBg);

        // 레이아웃 구조 개선
        bottomContainer.add(answerPanel, BorderLayout.NORTH);
        bottomContainer.add(choicePanel, BorderLayout.CENTER);

        mainPanel.add(infoPanel, BorderLayout.NORTH);
        mainPanel.add(questionPanel, BorderLayout.CENTER);
        mainPanel.add(bottomContainer, BorderLayout.SOUTH);
        mainPanel.setBounds(0, 0, 800, 600);

        // --- [2층] 정오답 피드백 화면 세팅 ---
        feedbackPanel.setBounds(0, 0, 800, 600);
        feedbackPanel.setOpaque(false);
        feedbackPanel.add(feedbackLabel, BorderLayout.CENTER);
        feedbackPanel.setVisible(false);

        layeredPane.add(mainPanel, Integer.valueOf(0));
        layeredPane.add(feedbackPanel, Integer.valueOf(1));

        initGameTimer();
        initDataPools(); // 데이터 풀 초기화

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

    // 게임에 쓰일 모든 문제 데이터를 창고에 미리 채워두기 (경로 수정 완벽 적용!)
    private void initDataPools() {
        // [1] obj (사물/동물) - 23개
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

        // [2] sok (속담) - 9개
        sokPool.add(new WordData("images/images.wordgame/sok/frog.png", "개구리"));
        sokPool.add(new WordData("images/images.wordgame/sok/seeing_believing.png", "불여일견"));
        sokPool.add(new WordData("images/images.wordgame/sok/knock_bridge.png", "두들겨보고건너라"));
        sokPool.add(new WordData("images/images.wordgame/sok/dark_lamp.png", "어둡다"));
        sokPool.add(new WordData("images/images.wordgame/sok/habit_eighty.png", "여든까지간다"));
        sokPool.add(new WordData("images/images.wordgame/sok/nice_words.png", "오는말이곱다"));
        sokPool.add(new WordData("images/images.wordgame/sok/fix_barn.png", "외양간고친다"));
        sokPool.add(new WordData("images/images.wordgame/sok/dust_mountain.png", "태산"));
        sokPool.add(new WordData("images/images.wordgame/sok/first_step.png", "한걸음부터"));

        // [3] saja (사자성어) - 12개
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

        // 🌟 이미지 크기 동적 조절 (가로로 긴 속담/사자성어 이미지 대응 완벽 패치!)
        if (currentImage != null) {
            int originalW = currentImage.getWidth(null);
            int originalH = currentImage.getHeight(null);

            if (originalW > 0 && originalH > 0) {
                // 1. 화면에서 이미지가 차지할 수 있는 '최대 허용 공간' 지정 (너비의 70%, 높이의 45%)
                int maxAllowedWidth = (int) (w * 0.7);
                int maxAllowedHeight = (int) (h * 0.45);

                // 2. 가로 비율과 세로 비율 중 더 '작은' 쪽을 선택해야 원본 비율이 찌그러지지 않고 화면에 다 들어옴
                double widthRatio = (double) maxAllowedWidth / originalW;
                double heightRatio = (double) maxAllowedHeight / originalH;
                double scale = Math.min(widthRatio, heightRatio);

                // 3. 최종 크기 계산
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
            
            // [추가된 궁극의 좀비 킬러] 1초마다 화면에 잘 붙어있는지 생존 검사!
            if (!isShowing()) {
                gameTimer.stop(); // 화면에서 안 보이면 즉시 타이머 처형!
                isGameOver = true;
                if (gameListener != null) {
                    int playedTime = 120 - timeLeft;
                    // 강제 종료 신호(false) 발사! -> 컨테이너가 이걸 받고 DB에 0으로 저장함
                    gameListener.onGameOver(0, correctCount, wrongCount, playedTime, false);
                }
                return; // 0초로 가는 걸 막기 위해 바로 여기서 멈춤
            }

            // --- 아래는 원래 있던 정상 카운트다운 로직 ---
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

        // 1. 카테고리 창고 무작위 섞기
        Collections.shuffle(objPool);
        Collections.shuffle(sokPool);
        Collections.shuffle(sajaPool);

        // 2. 난이도별 비율에 맞춰 문제 뽑기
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

        // 3. 추출된 10문제를 한 번 더 섞기 (출제 순서 랜덤화)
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

        // 원본 이미지를 메모리에 로드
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
                retryCount++; // 처음 틀렸을 때 감점 카운트 1 증가!
                showRetryFeedback();
            } else {
                wrongCount++;
                showWrongFeedback();
            }
        }
    }

    private void showRetryFeedback() {
        // 어르신들이 당황하지 않게 다정한 안내 문구 추가
        feedbackLabel.setText("<html><div style='text-align: center;'><span style='font-size:350px; color:red;'>✕</span><br><h2 style='font-size:40px; color:black;'>한 번 더 기회를 드릴게요!</h2></div></html>");
        feedbackPanel.setOpaque(false);
        feedbackPanel.setVisible(true);

        Timer timer = new Timer(1500, e -> {
            if (!isGameOver) {
                feedbackPanel.setVisible(false);
                userInputList.clear(); // 입력한 글자만 싹 지워주기
                updateAnswerPanel();   // 빈칸으로 업데이트
                disableAllButtons(false); // 버튼 다시 누를 수 있게 활성화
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
        //JOptionPane.showMessageDialog(this, "시간 초과!\n남은 " + unplayedCount + "문제는 오답 처리됩니다.", "알림", JOptionPane.WARNING_MESSAGE);
        endGame();
    }

    private void endGame() {
        isGameOver = true;
        if (gameTimer != null) gameTimer.stop();

        if (correctCount == MAX_QUESTIONS) {
            SoundManager.playSound("game_clear.wav"); // 퍼펙트 클리어!
        } else {
            SoundManager.playSound("game_over.wav"); // 게임 종료 (타임오버 또는 다 못 맞춤)
        }
        // 기획하신 황금 밸런스 점수 공식 적용!

        // 1. 기본 점수 (정답 1개당 7점 = 10문제 다 맞추면 80점)
        int baseScore = correctCount * 7;

        // 2. 시간 보너스 (최대 20점)
        int timeScore = 0;
        if (correctCount > 0) {
            // 남은 시간이 90초 이상이면 스피드 만점(30점), 그 이하면 비율대로 획득
            if (timeLeft >= 90) {
                timeScore = 30;
            } else {
                timeScore = (int) Math.round(((double) timeLeft / 90.0) * 30.0);
            }
        }

        // 3. 오답 감점 (처음 오답 시 1점씩 감점)
        int penalty = retryCount;

        // 4. 최종 점수 계산 (기본 80 + 시간 30 - 감점 10)
        int finalScore = baseScore + timeScore - penalty;

        // 최고점이 110점이 넘더라도 100점 만점으로 제한하고, 최하점은 0점으로 방어
        finalScore = Math.min(100, Math.max(0, finalScore));

        if (gameListener != null) {
            int playedTime = 120 - timeLeft;
            // 정상 종료이므로 마지막에 true를 전달!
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
