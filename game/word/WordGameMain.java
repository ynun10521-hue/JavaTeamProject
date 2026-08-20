package game.word;

import view.GameSelectPanel; // GameSelectPanel 위치 알려주기
import model.Difficulty;     // Difficulty 위치 알려주기
import javax.swing.*; // 🌟 다른 패키지에 있는 화면을 불러오기 위해 추가!

public class WordGameMain extends JFrame {

	private Difficulty currentDifficulty; // 현재 선택된 난이도 저장

	public WordGameMain() {
		setTitle("인지마루 - 단어 맞추기 게임");
		setSize(1200, 800); // 큼직한 전체 창 크기
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null); // 화면 정중앙에 띄우기

		// 프로그램이 켜지면 가장 먼저 '난이도 선택 화면'을 띄웁니다.
		showDifficultyScreen();
	}

	// 📺 1. 난이도 선택 화면 띄우기
	private void showDifficultyScreen() {
		getContentPane().removeAll(); // 기존 화면 지우기

		WordDifficultyPanel diffPanel = new WordDifficultyPanel(difficulty -> {
			// 버튼을 누르면 난이도를 기억해두고 게임 화면으로 넘어감!
			this.currentDifficulty = difficulty;
			showGameScreen();
		});

		add(diffPanel);
		revalidate();
		repaint();
	}

	// 📺 2. 본 게임 화면 띄우기
	private void showGameScreen() {
		getContentPane().removeAll();

		WordGamePanel gamePanel = new WordGamePanel();

		// 🌟 게임이 끝나면 어떻게 할지 행동(리스너) 달아주기
		gamePanel.setGameListener(score -> {
			// 게임이 끝나면 전달받은 점수를 가지고 결과 화면으로 슝!
			showResultScreen(score);
		});

		gamePanel.startGame(currentDifficulty); // 기억해둔 난이도로 게임 시작
		add(gamePanel);

		revalidate();
		repaint();
	}

	// 📺 3. 게임 결과 화면 띄우기
	private void showResultScreen(int finalScore) {
		getContentPane().removeAll();

		int dummyHighScore = 0;

		WordResultPanel resultPanel = new WordResultPanel(finalScore, dummyHighScore, currentDifficulty,
				new WordResultPanel.ResultListener() {

					@Override
					public void onRetry() {
						// 🌟 다시하기: 본 게임이 아니라 '난이도 선택 화면'으로 돌아가도록 수정!
						showDifficultyScreen();
					}

					@Override
		            public void onGoToMenu() {
		                // 🌟 현재는 테스트 창이므로 에러가 나는 GameSelectPanel 호출 대신 메시지 띄우기!
		                JOptionPane.showMessageDialog(null, "실제 프로젝트 연동 시 'GameSelectPanel'로 이동합니다!", "화면 이동", JOptionPane.INFORMATION_MESSAGE);
		                
		                // 테스트를 계속할 수 있게 일단 난이도 선택 화면으로 돌려보냅니다.
		                showDifficultyScreen(); 
		            }

					@Override
					public void onShowRanking() {
						JOptionPane.showMessageDialog(null, "랭킹 시스템은 DB 연결 후 지원됩니다!", "안내",
								JOptionPane.INFORMATION_MESSAGE);
					}
				});

		add(resultPanel);
		revalidate();
		repaint();
	}

	// ==========================================
	// 🚀 프로그램 진짜 시작점!
	// ==========================================
	public static void main(String[] args) {
		// 이 메인 클래스를 실행하면 게임 전체 흐름이 시작됩니다.
		SwingUtilities.invokeLater(() -> {
			new WordGameMain().setVisible(true);
		});
	}
}