package game.word;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter; // 🌟 추가
import java.awt.event.ComponentEvent;   // 🌟 추가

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

    private void showResultScreen(int finalScore) {
        removeAll();
        int dummyHighScore = 0; 
        
        WordResultPanel resultPanel = new WordResultPanel(finalScore, dummyHighScore, currentDifficulty, new WordResultPanel.ResultListener() {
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
                javax.swing.JOptionPane.showMessageDialog(null, "DB 연결 후 랭킹 시스템이 추가됩니다!", "알림", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            }
        });
        add(resultPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}