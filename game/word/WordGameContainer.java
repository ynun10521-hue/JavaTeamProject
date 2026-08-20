package game.word;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter; // 🌟 추가
import java.awt.event.ComponentEvent; // 🌟 추가

import view.MainFrame;
import model.Difficulty;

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
		int dummyHighScore = 0;

		WordResultPanel resultPanel = new WordResultPanel(finalScore, dummyHighScore, currentDifficulty,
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
						// 🌟 임시 알림창 대신 랭킹 화면 띄우기 메서드 호출!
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