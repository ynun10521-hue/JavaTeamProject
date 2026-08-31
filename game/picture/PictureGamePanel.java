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
import game.SoundManager;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import view.MainFrame;
import view.ThemeManager;
import view.HelpIcon;

public class PictureGamePanel extends JPanel {
	private MainFrame mainFrame;
	private String difficulty;

	private MemoryCard firstCard = null;
	private MemoryCard secondCard = null;
	private boolean isProcessing = false;
	private int matchedPairs = 0;
	private int totalPairs;

	// 오답 횟수(에러 카운트) 추적 변수 추가
	private int errorCount = 0;

	private Color correctColor = new Color(46, 117, 89);
	private Color wrongColor = new Color(234, 176, 176);

	private JLabel timeLbl;
	private Timer gameTimer;
	private int timeLeft = 120; // 100초 제한
	private final int MAX_TIME = 90; // 보너스 계산용 최대 시간

	private Color originalBgColor = ThemeManager.CREAM_BG;
	private Color warningBgColor = new Color(255, 230, 230);
	private boolean isWarningColor = false;

	private ThemeManager.RoundedPanel card;

	public PictureGamePanel(MainFrame mainFrame, String difficulty) {
		this.mainFrame = mainFrame;
		this.difficulty = difficulty;

		int centerRows = 3;
		int centerCols = 4;
		int leftWingCount = 0;
		int rightWingCount = 0;

		if (difficulty.equals("EASY")) {
		} else if (difficulty.equals("NORMAL")) {
			leftWingCount = 2;
			rightWingCount = 2;
		} else { // HARD
			leftWingCount = 4;
			rightWingCount = 4;
		}

		setLayout(new BorderLayout());
		setBackground(ThemeManager.DARK_BG);
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		card = new ThemeManager.RoundedPanel(originalBgColor, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
		card.setLayout(new BorderLayout(15, 15));
		card.setBorder(BorderFactory.createEmptyBorder(20, 30, 25, 30));

		JPanel topPanel = new JPanel(new BorderLayout());
		topPanel.setOpaque(false);
		JLabel titleLabel = new JLabel("그림 맞추기 게임 (" + difficulty + ")", SwingConstants.LEFT);
		titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 26));
		titleLabel.setForeground(new Color(50, 60, 55));

		// 도움말
		HelpIcon helpIcon = new HelpIcon(
		        "- 카드를 눌러 그림을 확인해 주세요.<br>"
		        + "- 같은 그림의 카드 두 장을 찾아 맞춰 주세요.<br>"
		        + "- 모든 카드의 짝을 찾으면 게임이 완료됩니다."
		);

		// 제목 + 도움말 묶기
		JPanel titleHelpPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		titleHelpPanel.setOpaque(false);
		titleHelpPanel.add(titleLabel);
		titleHelpPanel.add(helpIcon);

		// 기존 titleLabel 대신 묶음 패널 추가
		topPanel.add(titleHelpPanel, BorderLayout.WEST);
		
		JPanel timerBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		timerBox.setOpaque(false);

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

		gameTimer = new Timer(1000, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				
				// [추가된 궁극의 좀비 킬러] 1초마다 화면에 잘 붙어있는지 생존 검사
				if (!isShowing()) {
					gameTimer.stop(); // 1. 타이머 즉시 처형
					int playedTime = 120 - timeLeft;
					saveScoreToDB(0, playedTime, 0); // 2. 점수 0점, 유효여부 0(무효)으로 강제 저장!
					return; // 더 이상 밑으로 안 내려가게 방어
				}

				timeLeft--;

				if (timeLeft < 0) {
					gameTimer.stop();
					
					handleTimeOver();
					return;
				}

				int minutes = timeLeft / 60;
				int seconds = timeLeft % 60;
				timeLbl.setText(String.format("%d:%02d", minutes, seconds));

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

		totalCards = (centerRows * centerCols) + leftWingCount + rightWingCount;
		totalPairs = totalCards / 2;

		String[] imageNames = { "item_food_1", "item_food_2", "item_food_3", "item_food_4", "item_food_5", "item_obj_1",
				"item_obj_2", "item_obj_3", "item_obj_4", "item_obj_5" };

		List<String> deck = new ArrayList<>();
		for (int i = 0; i < totalPairs; i++) {
			deck.add(imageNames[i % imageNames.length]);
			deck.add(imageNames[i % imageNames.length]);
		}
		Collections.shuffle(deck);

		int deckIndex = 0;

		JPanel mainContainer = new JPanel(new GridBagLayout());
		mainContainer.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.BOTH;
		gbc.weighty = 1.0;
		gbc.insets = new java.awt.Insets(10, 10, 10, 10);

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

		JPanel centerBoardPanel = new JPanel(new GridLayout(centerRows, centerCols, 15, 15));
		centerBoardPanel.setOpaque(false);
		for (int i = 0; i < (centerRows * centerCols); i++) {
			centerBoardPanel.add(createCard(deck.get(deckIndex++)));
		}
		gbc.gridx = 1;
		gbc.weightx = (leftWingCount > 0 || rightWingCount > 0) ? 0.6 : 1.0;
		mainContainer.add(centerBoardPanel, gbc);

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

	private int totalCards;

	private MemoryCard createCard(String imageName) {
		MemoryCard card = new MemoryCard(imageName);
		card.addActionListener(e -> handleCardClick(card));
		return card;
	}

	private void handleCardClick(MemoryCard clickedCard) {
		if (clickedCard.isMatched() || clickedCard.isFlipped() || isProcessing || timeLeft <= 0)
			return;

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

				if (matchedPairs == totalPairs) {
					gameTimer.stop();
					handleGameClear();
				}
			} else {
				// 오답 시 카운트 1 증가
				errorCount++;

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

	// 꼼꼼하게 설계해주신 난이도별 배점 공식 적용!
	private int calculateScore() {
		double maxBaseScore = 0;
		double maxTimeBonus = 0;

		if (difficulty.equals("HARD")) {
			maxBaseScore = 70.0;
			maxTimeBonus = 30.0;
		} else if (difficulty.equals("NORMAL")) {
			maxBaseScore = 75.0;
			maxTimeBonus = 25.0;
		} else { // EASY
			maxBaseScore = 80.0;
			maxTimeBonus = 20.0;
		}

		// 맞춘 비율에 따른 기본 점수 계산
		double baseScore = ((double) matchedPairs / totalPairs) * maxBaseScore;
		// 남은 시간에 따른 보너스 점수 (최대 시간 100초 기준 비례 배분)
		double timeBonus = ((double) Math.max(0, timeLeft) / MAX_TIME) * maxTimeBonus;

		int totalScore = (int) Math.round(baseScore + timeBonus);
		return Math.min(100, totalScore); // 100점 초과 방지
	}

	private void handleTimeOver() {
		card.setBg(originalBgColor);
		int finalScore = calculateScore();
		saveScoreToDB(finalScore, 120, 1); // 100초 다 씀
		SoundManager.playSound("game_over.wav");
		showResultScreen(finalScore, matchedPairs, 0, errorCount); // 결과창으로 이동
	}

	private void handleGameClear() {
		card.setBg(originalBgColor);
		int finalScore = calculateScore();
		int playedTime = 120 - timeLeft;
		saveScoreToDB(finalScore, playedTime, 1);
		SoundManager.playSound("game_clear.wav");
		showResultScreen(finalScore, matchedPairs, timeLeft, errorCount); // 결과창으로 이동
	}

	// PictureResultPanel로 파라미터 전달
	private void showResultScreen(int score, int matched, int time, int errors) {
        model.Elder currentElder = view.SessionContext.getInstance().getCurrentMember();
        Integer seniorId = (currentElder != null) ? currentElder.getSeniorId() : 1;

        int diffCode = 1;
        if (this.difficulty.equals("NORMAL")) diffCode = 2;
        else if (this.difficulty.equals("HARD")) diffCode = 3;

        service.GameRecordService recordService = new service.GameRecordService();
        
        // 낱말 게임 때 이미 만들어둔 그 메서드를 그대로 호출! (그림 맞추기 게임 ID인 1번 전달)
        int realHighScore = recordService.getHighestScore(seniorId, 1, diffCode);

        // 방금 얻은 점수와 기존 최고기록 중 더 높은 것을 결과창에 표시
        int displayHighScore = Math.max(score, realHighScore);

        PictureResultPanel resultPanel = new PictureResultPanel(mainFrame, difficulty, score, displayHighScore, matched, time, errors); 
        mainFrame.registerScreen(resultPanel, "PICTURE_RESULT");
        mainFrame.showScreen("PICTURE_RESULT");
    }
	
	private void saveScoreToDB(int score, int playedTime, int isValid) {
		model.Elder currentElder = view.SessionContext.getInstance().getCurrentMember();
		Integer seniorId = (currentElder != null) ? currentElder.getSeniorId() : 1;

		// 쿼리문 VALUES의 10번째 값을 고정 1이 아니라 ?로 변경!
		String sql = "INSERT INTO play_record (senior_id, game_id, difficulty, play_time_sec, correct_count, error_count, base_score, final_score, converted_score, is_valid, played_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

		try (java.sql.Connection conn = dao.DBUtil.getConnection();
				java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

			int diffCode = 1;
			if (this.difficulty.equals("NORMAL"))
				diffCode = 2;
			else if (this.difficulty.equals("HARD"))
				diffCode = 3;

			pstmt.setInt(1, seniorId);
			pstmt.setInt(2, 1);
			pstmt.setInt(3, diffCode);
			pstmt.setInt(4, playedTime);
			pstmt.setInt(5, matchedPairs);
			pstmt.setInt(6, errorCount);
			pstmt.setInt(7, score);
			pstmt.setInt(8, score);
			pstmt.setInt(9, score);
			pstmt.setInt(10, isValid); // 정상일 땐 1, 도망갔을 땐 0이 들어감!

			pstmt.executeUpdate();
			System.out.println("점수 저장 성공! (유효여부: " + isValid + ")");
			if(isValid==0) {
				System.out.println("⚠️ 게임 강제 이탈 - 무효 기록(is_Valid="+isValid+") 저장 완료!");
			}
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("점수 저장 실패: " + e.getMessage());
		}
	}
}