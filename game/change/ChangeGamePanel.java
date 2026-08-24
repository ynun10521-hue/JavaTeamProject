package game.change;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;

import javax.swing.*;

import game.GameDifficultyPanel;
import game.GameIntroPanel;
import game.memory.DifficultyPanel;
import game.memory.IntroPanel;
import game.memory.ListMemoryPanel;
import game.memory.ResultPanel;
import game.memory.ShoppingPanel;
import view.MainFrame;
import view.ThemeManager;

public class ChangeGamePanel extends JPanel {
	
	private CardLayout cardLayout;
	private JPanel container;
	private String difficulty;
	private ChangeCashPanel changeCashPanel;
	private MainFrame mainFrame;
    private ThemeManager.RoundedPanel mainCard;
	
	public ChangeGamePanel(MainFrame mainFrame, boolean skipIntro) {
		
		this.mainFrame = mainFrame;

        // 바깥 배경
        setBackground(ThemeManager.DARK_BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 메인 둥근 크림색 카드 생성
        mainCard = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        mainCard.setLayout(new BorderLayout(10, 10));
        mainCard.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        add(mainCard, BorderLayout.CENTER);

        if (skipIntro) {
            showDifficultyScreen();
        } else {
            showIntroScreen();
        }
	}

    // 인트로
    private void showIntroScreen() {
        mainCard.removeAll();

        GameIntroPanel introPanel = GameIntroPanel.createFor("change", onStartCallback -> {
            showDifficultyScreen();
        });

        mainCard.add(introPanel, BorderLayout.CENTER);
        mainCard.revalidate();
        mainCard.repaint();
    }

    // 난이도
    private void showDifficultyScreen() {
        mainCard.removeAll();

        GameDifficultyPanel difficultyPanel = GameDifficultyPanel.createFor("change", selectedIdx -> {
            startGame(selectedIdx);
        });

        mainCard.add(difficultyPanel, BorderLayout.CENTER);
        mainCard.revalidate();
        mainCard.repaint();
    }


    // 임시
    public void showScreen(String screenName) {
        cardLayout.show(container, screenName);
    }


    // 게임 시작
    public void startGame(int difficulty) {

        switch (difficulty) {
            case 0:

                break;

            case 1:

                break;

            case 2:
            default:

                break;
        }
    }
    
    //초기화면값을 기준으로 크기에 따라 같이 조정
    public double getScale(int width, int height) {
    	double scaleX = width / 900.0;
    	double scaleY = height / 600.0;
    	
    	return Math.min(scaleX, scaleY);
    }
}
