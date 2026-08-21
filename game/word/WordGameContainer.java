package game.word;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter; // 🌟 추가
import java.awt.event.ComponentEvent; // 🌟 추가

import view.MainFrame;
import model.Difficulty;
import view.SessionContext;
import model.Elder;
import service.GameRecordService;
import java.util.List;

public class WordGameContainer extends JPanel {
	private MainFrame mainFrame;
	private Difficulty currentDifficulty;

	public WordGameContainer(MainFrame mainFrame) {
		this.mainFrame = mainFrame;
		setLayout(new BorderLayout());

		// 🌟 [핵심 해결책] 이 화면이 사용자에게 '보여질 때마다' 자동으로 난이도 화면으로 초기화!
		this.addComponentListener(new ComponentAdapter() {
			@Override
			public void componentShown(ComponentEvent e) {
				showDifficultyScreen();
			}
		});

		showDifficultyScreen();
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
		gamePanel.setGameListener(score -> showResultScreen(score));
		gamePanel.startGame(currentDifficulty);
		add(gamePanel, BorderLayout.CENTER);
		revalidate();
		repaint();
	}

	// ... (위쪽 코드 동일) ...

	private void showResultScreen(int finalScore) {
        removeAll();
        
        Elder currentElder = SessionContext.getInstance().getCurrentMember();
        GameRecordService recordService = new GameRecordService();
        
        int wordGameId = 3; // 단어 게임 ID
        int diffValue = (currentDifficulty == Difficulty.EASY) ? 1 : 
                        (currentDifficulty == Difficulty.NORMAL) ? 2 : 3;
        
        // 🌟 1. 현재 플레이 중인 어르신이 있다면 DB에 점수 저장! (방아쇠 당기기)
        if (currentElder != null) {
            // playTimeSec는 일단 0으로 둡니다. (시간 측정 로직이 있다면 그 변수를 넣으세요!)
            recordService.savePlayRecord(currentElder.getSeniorId(), wordGameId, diffValue, 0, finalScore);
        } else {
            System.out.println("로그인된 어르신 정보가 없어서 점수를 저장하지 않습니다.");
        }

        // 🌟 2. DB에서 현재 랭킹 1위의 점수를 가져와서 '최고 기록'으로 표시!
        int realHighScore = 0;
        List<String[]> top = recordService.getTopRankings(wordGameId, diffValue, 1);
        if (!top.isEmpty()) {
            // "100점" 이라는 문자열에서 "점"을 떼고 숫자만 추출
            String scoreStr = top.get(0)[2].replace("점", ""); 
            realHighScore = Integer.parseInt(scoreStr);
        }
        
        // 만약 방금 내가 얻은 점수가 기존 1위 점수보다 높다면 최고기록 갱신!
        if (finalScore > realHighScore) {
            realHighScore = finalScore;
        }

        WordResultPanel resultPanel = new WordResultPanel(finalScore, realHighScore, currentDifficulty, new WordResultPanel.ResultListener() {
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
                showRankingScreen(finalScore);
            }
        });
        
        add(resultPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
	
	// 🌟 [신규 추가] 랭킹 화면을 보여주는 메서드
	private void showRankingScreen(int finalScore) {
		removeAll();
		WordRankingPanel rankingPanel = new WordRankingPanel(currentDifficulty, () -> {
			showResultScreen(finalScore);
		});
		add(rankingPanel, BorderLayout.CENTER);
		revalidate();
		repaint();
	}
}