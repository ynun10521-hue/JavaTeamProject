package game.flag;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

import game.change.ChangeGamePanel;
import view.MainFrame;
import view.ThemeManager;

public class FlagGamePanel extends JPanel {

    private final MainFrame mainFrame;
    private JLabel lblProblem;
    private JLabel lblInputDisplay;
    private JButton btnUp;
    private JButton btnDown;
    private JButton btnStart;

    private String[] flags = {"청기", "백기"};
    private String[] actions = {"올려", "내려", "내리지 마", "올리지 마"};
    private Random random = new Random();

    private String currentProblemFlag = "";
    private String currentProblemAction = "";
    private String playerInput = "";

    private Timer gameTimer;
    private int score = 0;
    private int missCount = 0;
    private int roundCount = 0;
    private final int MAX_ROUNDS = 10;
    private int gameSpeed = 1200; // '중' 난이도 기본값

    public FlagGamePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridLayout(5, 1, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        lblProblem = new JLabel("시작 버튼을 눌러주세요", SwingConstants.CENTER);
        lblProblem.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblProblem);

        lblInputDisplay = new JLabel("입력 대기중...", SwingConstants.CENTER);
        lblInputDisplay.setFont(new Font("SansSerif", Font.PLAIN, 16));
        add(lblInputDisplay);

        // 1. CircleButton 생성 (색상 인자 순서 확인: text, unClickBg, clickBg, foreground)
        btnUp = new ThemeManager.CircleButton("↑", Color.BLUE, Color.LIGHT_GRAY, Color.WHITE);
        btnUp.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnUp.setEnabled(false);

        // Grid가 버튼을 찌그러트리지 못하도록 패널로 감싸기
        JPanel pnlUp = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlUp.add(btnUp);
        add(pnlUp);

        btnDown = new ThemeManager.CircleButton("↓", Color.WHITE, Color.LIGHT_GRAY, ThemeManager.TEXT_DARK);
        btnDown.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnDown.setEnabled(false);

        JPanel pnlDown = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlDown.add(btnDown);
        add(pnlDown);

        btnStart = new JButton("게임 시작 (난이도: 중)");
        btnStart.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(btnStart);
    }
}