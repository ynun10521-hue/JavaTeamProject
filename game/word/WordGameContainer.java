package game.word;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import view.MainFrame;
import model.Difficulty;
import view.SessionContext;
import model.Elder;
import service.GameRecordService;
import java.util.List;
import game.SoundManager;

public class WordGameContainer extends JPanel {
	private MainFrame mainFrame;
	private Difficulty currentDifficulty;

	public WordGameContainer(MainFrame mainFrame) {
		this.mainFrame = mainFrame;
		setLayout(new BorderLayout());

		this.addComponentListener(new ComponentAdapter() {
			@Override
			public void componentShown(ComponentEvent e) {
				showIntroScreen();
			}
		});

		showIntroScreen();
	}

	public void showIntroScreen() {
		removeAll();
		WordIntroPanel introPanel = new WordIntroPanel(() -> {
			// 게임 시작 버튼을 누르면 난이도 선택 화면으로 슝!
			showDifficultyScreen();
		});
		add(introPanel, BorderLayout.CENTER);
		revalidate();
		repaint();
	}

	public void showDifficultyScreen() {
		removeAll();
		WordDifficultyPanel diffPanel = new WordDifficultyPanel(difficulty -> {
			this.currentDifficulty = difficulty;
			showGameScreen();
		});
		add(diffPanel, BorderLayout.CENTER);
		revalidate();
		repaint();
	}

	private void showGameScreen() {
		removeAll();
		WordGamePanel gamePanel = new WordGamePanel();

		// 파라미터 개수 에러 해결!
		// 주의: 아직 WordGamePanel.java 안의 GameListener를 4개짜리로
		// 완벽하게 안 고치셨다면 임시로 이렇게 0을 넘겨두면 에러가 사라집니다!
		// (나중에 고치셨다면: gamePanel.setGameListener((score, correct, error, time) ->
		// showResultScreen(score, correct, error, time, true)); 로 변경)
		gamePanel.setGameListener((score, correct, error, time, isValid) -> {
			if (isValid) {
				// 정상 종료 시에는 예쁜 결과 화면 띄우기
				showResultScreen(score, correct, error, time, true);
			} else {
				// 🌟 비정상 종료 시 화면은 안 바꾸고 조용히 무효(0) 저장만 함!
				saveInvalidRecord(score, correct, error, time);
			}
		});

		gamePanel.startGame(currentDifficulty);
		add(gamePanel, BorderLayout.CENTER);
		revalidate();
		repaint();
	}

	// 랭킹 화면에서 돌아올 때 '중복 저장'을 막기 위해 shouldSave 플래그 추가!
	private void showResultScreen(int finalScore, int correctCount, int errorCount, int playTimeSec,
			boolean shouldSave) {
		removeAll();

		Elder currentElder = SessionContext.getInstance().getCurrentMember();
		GameRecordService recordService = new GameRecordService();

		int wordGameId = 4; // 단어 게임 ID
		int diffValue = (currentDifficulty == Difficulty.EASY) ? 1 : (currentDifficulty == Difficulty.NORMAL) ? 2 : 3;

		int realHighScore = 0;

		if (currentElder != null) {
			// 전체 1등 점수가 아니라, 방금 만든 '내 최고 점수' 메서드를 호출
			realHighScore = recordService.getHighestScore(currentElder.getSeniorId(), wordGameId, diffValue);

			if (finalScore > realHighScore) {
				realHighScore = finalScore;
				SoundManager.playSound("highscore.wav");
			}

			// 랭킹 화면에서 돌아온 게 아닐 때(shouldSave == true)만 DB에 저장합니다!
			if (shouldSave) {
				recordService.savePlayRecord(currentElder.getSeniorId(), wordGameId, diffValue, playTimeSec,
						correctCount, errorCount, finalScore, finalScore, 1);
			}
		} else {
			realHighScore = finalScore;
			System.out.println("로그인된 어르신 정보가 없어서 점수를 저장하지 않습니다.");
		}

		WordResultPanel resultPanel = new WordResultPanel(finalScore, realHighScore, currentDifficulty,
				new WordResultPanel.ResultListener() {
					@Override
					public void onRetry() {
						showDifficultyScreen();
					}

					@Override
					public void onGoToMenu() {
						mainFrame.showScreen("GAME_SELECT");
					}

					@Override
					public void onShowRanking() {
						// 랭킹 화면으로 갈 때 현재 데이터들도 같이 들고 갑니다.
						showRankingScreen(finalScore, correctCount, errorCount, playTimeSec);
					}
				});

		add(resultPanel, BorderLayout.CENTER);
		revalidate();
		repaint();
	}
	
	private void saveInvalidRecord(int score, int correctCount, int errorCount, int playTimeSec) {
        Elder currentElder = SessionContext.getInstance().getCurrentMember();
        if (currentElder != null) {
            GameRecordService recordService = new GameRecordService();
            int wordGameId = 4;
            int diffValue = (currentDifficulty == Difficulty.EASY) ? 1 : 
                            (currentDifficulty == Difficulty.NORMAL) ? 2 : 3;
            
            // 🌟 핵심: 맨 마지막 파라미터가 is_valid 자리입니다! 여기에 0을 던져줍니다.
            recordService.savePlayRecord(currentElder.getSeniorId(), wordGameId, diffValue, 
                                         playTimeSec, correctCount, errorCount, score, score, 0);
            System.out.println("⚠️ 게임 강제 이탈 - 무효 기록(is_valid=0) 저장 완료!");
        }
    }
	
	// 랭킹 화면 파라미터 4개로 맞춤
	private void showRankingScreen(int finalScore, int correctCount, int errorCount, int playTimeSec) {
		removeAll();
		WordRankingPanel rankingPanel = new WordRankingPanel(currentDifficulty, () -> {
			// [가장 중요] 뒤로가기를 눌러서 결과 화면으로 돌아갈 때는 '중복 저장'을 막기 위해 false를 던집니다!
			showResultScreen(finalScore, correctCount, errorCount, playTimeSec, false);
		});
		add(rankingPanel, BorderLayout.CENTER);
		revalidate();
		repaint();
	}
}