package game.change;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;

import javax.swing.JFrame;
import javax.swing.JPanel;

import game.memory.DifficultyPanel;
import game.memory.IntroPanel;
import game.memory.ListMemoryPanel;
import game.memory.ResultPanel;
import game.memory.ShoppingPanel;
import view.MainFrame;

public class ChangeGamePanel extends JPanel {

    private CardLayout cardLayout;
    private JPanel container;
    private String difficulty;
    private ChangeCashPanel changeCashPanel;
    private ChangeResultPanel resultPanel;
    private MainFrame mainFrame;

    public ChangeGamePanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());

        //화면 전환용 CardLayout();
        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        //각 화면 생성
        ChangeStartPanel startPanel = new ChangeStartPanel(this);
        ChangeDifficultyPanel difficultyPanel = new ChangeDifficultyPanel(this);
        changeCashPanel = new ChangeCashPanel(this);
        resultPanel = new ChangeResultPanel(this);

        // 화면 등록
        container.add(new ChangeStartPanel(this), "START");
        container.add(new ChangeDifficultyPanel(this), "DIFFICULTY");
        container.add(changeCashPanel, "CASH");
        container.add(resultPanel, "RESULT");
        add(container, BorderLayout.CENTER);

        // 처음 들어왔을 때 인트로 화면
        showScreen("START");
    }

    //화면 전환 역할
    public void showScreen(String screenName) {
        cardLayout.show(container, screenName);
    }

    public void startCashScreen() {
        changeCashPanel.startGame();
        showScreen("CASH");
    }

    public void showResultScreen() {
        resultPanel.showResult();
        showScreen("RESULT");
    }

    //초기화면값을 기준으로 크기에 따라 같이 조정
    public double getScale(int width, int height) {
        double scaleX = width / 900.0;
        double scaleY = height / 600.0;

        return Math.min(scaleX, scaleY);
    }

    //난이도 setter
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    //난이도 getter
    public String getDifficulty() {
        return difficulty;
    }

    public int getScore() {
        return changeCashPanel.getScore();
    }

    public int getCorrectCount() {
        return changeCashPanel.getCorrectCount();
    }

    public int getTotalPlayTimeSec() {
        return changeCashPanel.getTotalPlayTimeSec();
    }

    public static void main(String[] args) {

        JFrame frame = new JFrame("거스름돈 게임 테스트");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

        // 임시 테스트 화면
        frame.add(new ChangeGamePanel(null));
        frame.setVisible(true);
    }
}