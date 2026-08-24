package game.picture;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import view.MainFrame;

import view.ThemeManager;


public class PictureGamePanel extends JPanel {
	private MainFrame mainFrame;
    private String difficulty;

    private MemoryCard firstCard = null;
    private MemoryCard secondCard = null;
    private boolean isProcessing = false;
    private int matchedPairs = 0;
    private int totalPairs;

    private Color correctColor = new Color(46, 117, 89);
    private Color wrongColor = new Color(234, 176, 176);

    private JLabel timeLbl;
    private Timer gameTimer;
    private int timeLeft = 100; // 100초 제한

    // 점멸 효과를 위한 색상 설정
    private Color originalBgColor = ThemeManager.CREAM_BG;
    private Color warningBgColor = new Color(255, 230, 230);
    private boolean isWarningColor = false;

    // 실제 콘텐츠(제목/타이머/카드판)를 담는 둥근 크림색 카드 (배경 점멸도 이 카드 위에서 일어남)
    private ThemeManager.RoundedPanel card;

    public PictureGamePanel(MainFrame mainFrame, String difficulty) {
    	this.mainFrame = mainFrame;
        this.difficulty = difficulty;

        int centerRows = 3; int centerCols = 4;
        int leftWingCount = 0; int rightWingCount = 0;

        if (difficulty.equals("EASY")) {
            // EASY는 날개 없이 중앙 3x4만 사용
        } else if (difficulty.equals("NORMAL")) {
            leftWingCount = 2; rightWingCount = 2;
        } else { // HARD
            leftWingCount = 4; rightWingCount = 4;
        }

        // 바깥배경생성
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 전체를 크림색 둥근 카드로 감쌈 (제 게임 getPanel()이랑 같은 방식)
        card = new ThemeManager.RoundedPanel(originalBgColor, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BorderLayout(15, 15));
        card.setBorder(BorderFactory.createEmptyBorder(20, 30, 25, 30));

        // 1. 상단 헤더
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("그림 맞추기 게임 (" + difficulty + ")", SwingConstants.LEFT);
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 26));
        titleLabel.setForeground(new Color(50, 60, 55));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel timerBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        timerBox.setOpaque(false);

        // 폰트 깨짐 방지를 위해 텍스트 기호 대신 깔끔한 글자 "시간:"으로 대체 (추후 시계 이미지로 교체 가능)
        JLabel clockIconLbl = new JLabel("시간 :");
        clockIconLbl.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        clockIconLbl.setForeground(new Color(50, 60, 55));

        int initialMin = timeLeft / 60;
        int initialSec = timeLeft % 60;
        timeLbl = new JLabel(String.format("%d:%02d", initialMin, initialSec));
        timeLbl.setFont(new Font("맑은 고딕", Font.BOLD, 22));
        timeLbl.setForeground(new Color(50, 60, 55));

        timerBox.add(clockIconLbl);
        timerBox.add(timeLbl);
        topPanel.add(timerBox, BorderLayout.EAST);
        card.add(topPanel, BorderLayout.NORTH);

        // 2. 100초 카운트다운 타이머
        gameTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timeLeft--;

                if (timeLeft < 0) {
                    gameTimer.stop();
                    handleTimeOver();
                    return;
                }

                int minutes = timeLeft / 60;
                int seconds = timeLeft % 60;
                timeLbl.setText(String.format("%d:%02d", minutes, seconds));

                // 남은 시간이 10초 이하일 때 배경색 및 글씨 점멸
                if (timeLeft <= 10) {
                    timeLbl.setForeground(Color.RED);
                    if (isWarningColor) {
                        card.setBg(originalBgColor);
                    } else {
                        card.setBg(warningBgColor);
                    }
                    isWarningColor = !isWarningColor;
                }
            }
        });
        gameTimer.start();

        // 3. 덱(Deck) 생성
        int totalCards = (centerRows * centerCols) + leftWingCount + rightWingCount;
        totalPairs = totalCards / 2;

        String[] imageNames = {
                "item_food_1", "item_food_2", "item_food_3", "item_food_4", "item_food_5",
                "item_obj_1", "item_obj_2", "item_obj_3", "item_obj_4", "item_obj_5"
        };

        List<String> deck = new ArrayList<>();
        for (int i = 0; i < totalPairs; i++) {
            deck.add(imageNames[i % imageNames.length]);
            deck.add(imageNames[i % imageNames.length]);
        }
        Collections.shuffle(deck);

        int deckIndex = 0;

        // 4. 메인 컨테이너
        JPanel mainContainer = new JPanel(new GridBagLayout());
        mainContainer.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        gbc.insets = new java.awt.Insets(10, 10, 10, 10);

        // [왼쪽 날개]
        if (leftWingCount > 0) {
            JPanel leftWingPanel = new JPanel(new GridLayout(leftWingCount, 1, 0, 15));
            leftWingPanel.setOpaque(false);
            for (int i = 0; i < leftWingCount; i++) {
                leftWingPanel.add(createCard(deck.get(deckIndex++)));
            }
            gbc.gridx = 0;
            gbc.weightx = 0.2;
            mainContainer.add(leftWingPanel, gbc);
        }

        // [중앙 패널]
        JPanel centerBoardPanel = new JPanel(new GridLayout(centerRows, centerCols, 15, 15));
        centerBoardPanel.setOpaque(false);
        for (int i = 0; i < (centerRows * centerCols); i++) {
            centerBoardPanel.add(createCard(deck.get(deckIndex++)));
        }
        gbc.gridx = 1;
        gbc.weightx = (leftWingCount > 0 || rightWingCount > 0) ? 0.6 : 1.0;
        mainContainer.add(centerBoardPanel, gbc);

        // [오른쪽 날개]
        if (rightWingCount > 0) {
            JPanel rightWingPanel = new JPanel(new GridLayout(rightWingCount, 1, 0, 15));
            rightWingPanel.setOpaque(false);
            for (int i = 0; i < rightWingCount; i++) {
                rightWingPanel.add(createCard(deck.get(deckIndex++)));
            }
            gbc.gridx = 2;
            gbc.weightx = 0.2;
            mainContainer.add(rightWingPanel, gbc);
        }

        card.add(mainContainer, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }

    private MemoryCard createCard(String imageName) {
        MemoryCard card = new MemoryCard(imageName);
        card.addActionListener(e -> handleCardClick(card));
        return card;
    }

    private void handleCardClick(MemoryCard clickedCard) {
        if (clickedCard.isMatched() || clickedCard.isFlipped() || isProcessing || timeLeft <= 0) return;

        clickedCard.showFront();

        if (firstCard == null) {
            firstCard = clickedCard;
        } else {
            secondCard = clickedCard;
            isProcessing = true;

            if (firstCard.getImageName().equals(secondCard.getImageName())) {
                firstCard.setMatched(true);
                secondCard.setMatched(true);

                firstCard.setBorder(BorderFactory.createLineBorder(correctColor, 5, true));
                secondCard.setBorder(BorderFactory.createLineBorder(correctColor, 5, true));

                matchedPairs++;

                firstCard = null;
                secondCard = null;
                isProcessing = false;

                // 모든 카드를 다 맞췄을 때 (게임 성공)
                if (matchedPairs == totalPairs) {
                    gameTimer.stop();
                    handleGameClear();
                }
            } else {
                firstCard.setBorder(BorderFactory.createLineBorder(wrongColor, 5, true));
                secondCard.setBorder(BorderFactory.createLineBorder(wrongColor, 5, true));

                Timer timer = new Timer(1000, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        firstCard.showBack();
                        secondCard.showBack();

                        firstCard.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                        secondCard.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                        firstCard = null;
                        secondCard = null;
                        isProcessing = false;
                    }
                });
                timer.setRepeats(false);
                timer.start();
            }
        }
    }

    // 100초 초과 시 (몇 문제 맞췄는지 안내)
    private void handleTimeOver() {
    	card.setBg(originalBgColor);
        int finalScore = matchedPairs * 10; 
        saveScoreToDB(finalScore, 0);       

        // 결과창으로 이동!
        showResultScreen(finalScore, matchedPairs, 0);
    }

    // 100초 이내 성공 시 몇 초 남겼는지 안내
    private void handleGameClear() {
    	card.setBg(originalBgColor);
        int secondsLeft = timeLeft; 
        int finalScore = (matchedPairs * 10) + secondsLeft; 
        saveScoreToDB(finalScore, secondsLeft);             

        // 결과창으로 이동!
        showResultScreen(finalScore, matchedPairs, secondsLeft);
    }
    
    private void showResultScreen(int score, int matched, int time) {
        PictureResultPanel resultPanel = new PictureResultPanel(mainFrame, score, matched, time);
        mainFrame.registerScreen(resultPanel, "PICTURE_RESULT");
        mainFrame.showScreen("PICTURE_RESULT");
    }

    private void saveScoreToDB(int score, int time) {
        // 1. 세션에서 현재 어르신 ID 가져오기
        model.Elder currentElder = view.SessionContext.getInstance().getCurrentMember();
        Integer seniorId = (currentElder != null) ? currentElder.getSeniorId() : 1;

        // 2. base_score, converted_score 등 필수 컬럼들을 모두 SQL문에 포함시킴
        String sql = "INSERT INTO play_record (senior_id, game_id, difficulty, play_time_sec, correct_count, error_count, base_score, final_score, converted_score, is_valid, played_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1, NOW())";

        try (java.sql.Connection conn = dao.DBUtil.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int diffCode = 1;
            if (this.difficulty.equals("NORMAL")) diffCode = 2;
            else if (this.difficulty.equals("HARD")) diffCode = 3;

            //Todo 임시
            pstmt.setInt(1, seniorId); // senior_id (문자열인 경우) 혹은 setInt
            pstmt.setInt(2, 1);               // game_id (그림 맞추기 게임 번호)
            pstmt.setInt(3, diffCode);        // difficulty
            pstmt.setInt(4, 100 - time);      // play_time_sec (걸린 시간)
            pstmt.setInt(5, matchedPairs);    // correct_count (맞춘 쌍 개수)
            pstmt.setInt(6, 0);               // error_count (틀린 횟수)
            pstmt.setInt(7, score);           // base_score (기본 점수)
            pstmt.setInt(8, score);           // final_score (최종 점수)
            pstmt.setInt(9, score);           // converted_score (환산 점수)

            pstmt.executeUpdate();
            System.out.println("점수 저장 성공!");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("점수 저장 실패: " + e.getMessage());
        }
    }
}
