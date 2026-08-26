package view;

import java.awt.*;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import game.change.ChangeDifficultyPanel;
import game.change.ChangeGamePanel;
import game.flag.FlagGamePanel;
import game.focus.FocusPanel;
import game.picture.PictureDifficultyPanel;
import game.picture.PictureGamePanel;
import game.memory.DifficultyPanel;
import game.memory.MemoryPanel;
import game.word.WordGameContainer;
import game.picture.PictureIntroPanel;
import model.GameRecord;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel screenContainer;

    private JLayeredPane rootLayers;
    private JPanel sidebarPanel;
    private JPanel gameSidebarPanel;
    private JButton hamburgerBtn;
    private boolean sidebarOpen = false;
    private String currentScreenId = "ADMIN_LOGIN";
    private String currentGameType = "PICTURE";
    private MemoryPanel memoryPanel;
    private ChangeGamePanel changeGamePanel;
    
    private static final int SIDEBAR_WIDTH = 180;
    private static final int SIDEBAR_HEIGHT = 460;
    private static final int TOPBAR_Y = 5;
    private static final int BTN_RIGHT_MARGIN = 75;
    private static final java.util.Set<String> SCREENS_WITHOUT_SIDEBAR = java.util.Set.of("ADMIN_LOGIN");

    private static final java.util.Set<String> GAME_SCREENS = java.util.Set.of(
            "FOCUS_GAME", "MEMORY_GAME", "WORD_GAME", "DIFFICULTY", "GAME_SCREEN", "FLAG_GAME", "CHANGE_GAME",
            "FLAG_DIFFICULTY", "FOCUS_DIFFICULTY", "MEMORY_DIFFICULTY","PICTURE_INTRO", "CHANGE_DIFFICULTY");

    Color mainGreen = new Color(46, 117, 89);
    Color creamBg = new Color(250, 248, 242);
    Color darkBg = new Color(235, 230, 220);
    Color dfGreen = new Color(192, 227, 189);
    Color dfYellow = new Color(249, 227, 179);
    Color dfRed = new Color(234, 176, 176);
    Color lineGray = new Color(219, 219, 219);

    public MainFrame() {
        setTitle("인지마루 v1.0");

        URL imgUrl = MainFrame.class.getResource("injimaru_favicon.png");
        if (imgUrl != null) {
            ImageIcon icon = new ImageIcon(imgUrl);
            setIconImage(icon.getImage());
        }

        Toolkit tk = Toolkit.getDefaultToolkit();
        Dimension di = tk.getScreenSize();
        this.setBounds( 0,0, (int) di.getWidth(), (int) di.getHeight());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(darkBg);
        contentPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setContentPane(contentPane);

        cardLayout = new CardLayout();
        screenContainer = new JPanel(cardLayout);
        screenContainer.setBackground(creamBg);

        // 1. 패널 객체 생성
        AdminLoginPanel adminLoginPanel = new AdminLoginPanel(this);
        AdminDashboardPanel adminDashboardPanel = new AdminDashboardPanel(this);
        GameSelectPanel gameSelectPanel = new GameSelectPanel(this);
        PictureDifficultyPanel difficultyPanel = new PictureDifficultyPanel(this);
        ProfileSelectPanel profileSelectPanel = new ProfileSelectPanel(this);
        WordGameContainer wordGameContainer = new WordGameContainer(this);
        MemberManagePanel memberManagePanel = new MemberManagePanel(this);
        GuardianManagePanel guardianManagePanel = new GuardianManagePanel(this);
        ShowOffPanel showOffPanel = new ShowOffPanel(this);
        memoryPanel = new MemoryPanel(this);
        changeGamePanel = new ChangeGamePanel(this);
        FocusPanel focusPanel = new FocusPanel(() -> showScreen("GAME_SELECT"));
        FlagGamePanel flagGamePanel = new FlagGamePanel(this, false);
        PictureIntroPanel pictureIntroPanel = new PictureIntroPanel(this);
        PersonalStatsPanel personalstats = new PersonalStatsPanel(this);
        GameRecordListPanel gameRecordListPanel = new GameRecordListPanel(this);
        
        // 2. 화면 관리 컨테이너에 등록
        registerScreen(adminLoginPanel, "ADMIN_LOGIN");
        registerScreen(adminDashboardPanel, "DASHBOARD");
        registerScreen(gameSelectPanel, "GAME_SELECT");
        registerScreen(profileSelectPanel, "PROFILE_SELECT");
        registerScreen(difficultyPanel, "DIFFICULTY");
        registerScreen(wordGameContainer, "WORD_GAME");
        registerScreen(memberManagePanel, "MEMBER_MANAGE");
        registerScreen(guardianManagePanel, "GUARDIAN_MANAGE");
        registerScreen(gameRecordListPanel, "GAME_RECORD");
        registerScreen(showOffPanel, "SHOW_OFF");
        registerScreen(memoryPanel, "MEMORY_GAME");
        registerScreen(changeGamePanel, "CHANGE_GAME");
        registerScreen(flagGamePanel, "FLAG_GAME");
        registerScreen(focusPanel.getPanel(), "FOCUS_GAME");
        registerScreen(pictureIntroPanel, "PICTURE_INTRO");
        registerScreen(personalstats, "PERSONAL_STATS");

        rootLayers = new JLayeredPane();
        rootLayers.setLayout(null);

        screenContainer.setBounds(0, 0, 900, 600);
        rootLayers.add(screenContainer, Integer.valueOf(0));

        hamburgerBtn = new JButton("≡");
        hamburgerBtn.setOpaque(false);
        hamburgerBtn.setContentAreaFilled(false);
        hamburgerBtn.setBorderPainted(false);
        hamburgerBtn.setFocusPainted(false);
        hamburgerBtn.setFont(new Font("맑은 고딕", Font.BOLD, 30));
        hamburgerBtn.setForeground(mainGreen);
        hamburgerBtn.setBounds(900 - BTN_RIGHT_MARGIN, TOPBAR_Y, 50, 50);
        rootLayers.add(hamburgerBtn, Integer.valueOf(2));

        sidebarPanel = buildSidebar();
        sidebarPanel.setBounds(900, TOPBAR_Y, SIDEBAR_WIDTH, SIDEBAR_HEIGHT);
        rootLayers.add(sidebarPanel, Integer.valueOf(3));

        gameSidebarPanel = buildGameSidebar();
        gameSidebarPanel.setBounds(900, TOPBAR_Y, SIDEBAR_WIDTH, SIDEBAR_HEIGHT);
        rootLayers.add(gameSidebarPanel, Integer.valueOf(3));

        hamburgerBtn.addActionListener(e -> toggleSidebar());

        rootLayers.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                syncLayerBounds();
            }
        });

        contentPane.add(rootLayers, BorderLayout.CENTER);

        showScreen("ADMIN_LOGIN");

        setLocationRelativeTo(null);
        ThemeManager.Responsive.attach(this, 900, 600);
        setResizable(true);
        setVisible(true);

        SwingUtilities.invokeLater(() -> {
            syncLayerBounds();
            revalidate();
            repaint();
        });
    }

    private JPanel getActiveSidebar() {
        if (GAME_SCREENS.contains(currentScreenId)) {
            return gameSidebarPanel;
        }
        return sidebarPanel;
    }

    private void syncLayerBounds() {
        int w = rootLayers.getWidth();
        int h = rootLayers.getHeight();
        if (w <= 0 || h <= 0) return;

        screenContainer.setBounds(0, 0, w, h);
        screenContainer.revalidate();
        screenContainer.repaint();

        int btnX = sidebarOpen ? (w - SIDEBAR_WIDTH - BTN_RIGHT_MARGIN + 10) : (w - BTN_RIGHT_MARGIN);
        hamburgerBtn.setBounds(btnX, TOPBAR_Y, 50, 50);

        sidebarPanel.setBounds(w, TOPBAR_Y, SIDEBAR_WIDTH, SIDEBAR_HEIGHT);
        gameSidebarPanel.setBounds(w, TOPBAR_Y, SIDEBAR_WIDTH, SIDEBAR_HEIGHT);

        JPanel activeSidebar = getActiveSidebar();
        activeSidebar.setBounds(sidebarOpen ? w - SIDEBAR_WIDTH : w, TOPBAR_Y, SIDEBAR_WIDTH, SIDEBAR_HEIGHT);

        rootLayers.repaint();
    }

    private JPanel buildSidebar() {
        ThemeManager.RoundedPanel sidebar = new ThemeManager.RoundedPanel(ThemeManager.DARK_BG, lineGray, 1, ThemeManager.ARC_MID);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 20, 15));

        JLabel title = new JLabel("메뉴", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 17));
        title.setForeground(ThemeManager.TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(15));

        String[] titles = {"프로필 선택", "회원등록", "보호자 등록", "기록관리", "통계관리", "자랑하기"};
        String[] screenIds = {"PROFILE_SELECT", "MEMBER_MANAGE", "GUARDIAN_MANAGE", "GAME_RECORD", "PERSONAL_STATS", "SHOW_OFF"};

        for (int i = 0; i < titles.length; i++) {
            String label = titles[i];
            String screenId = screenIds[i];

            ThemeManager.RoundedCardButton btn = new ThemeManager.RoundedCardButton(ThemeManager.ARC_SMALL);
            btn.setBackground(Color.WHITE);
            btn.setLayout(new BorderLayout());
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);

            Dimension btnSize = new Dimension(150, 42);
            btn.setPreferredSize(btnSize);
            btn.setMaximumSize(btnSize);

            JLabel btnLabel = new JLabel(label, SwingConstants.CENTER);
            btnLabel.setFont(new Font("맑은 고딕", Font.BOLD, 14));
            btnLabel.setForeground(ThemeManager.TEXT_DARK);
            btn.add(btnLabel, BorderLayout.CENTER);

            btn.addActionListener(e -> {
                if (screenId != null) {
                    showScreen(screenId);
                }
                closeSidebar();
            });

            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(10));
        }
        return sidebar;
    }

    private JPanel buildGameSidebar() {
        ThemeManager.RoundedPanel sidebar = new ThemeManager.RoundedPanel(ThemeManager.DARK_BG, lineGray, 1, ThemeManager.ARC_MID);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 20, 15));

        JLabel title = new JLabel("게임 메뉴", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 17));
        title.setForeground(ThemeManager.TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(25));

        sidebar.add(createSidebarButton("프로필 선택", "PROFILE_SELECT"));
        sidebar.add(Box.createVerticalStrut(15));

        sidebar.add(createSidebarButton("게임 선택", "GAME_SELECT"));
        sidebar.add(Box.createVerticalStrut(15));

        ThemeManager.RoundedCardButton diffBtn = createSidebarButton("난이도 선택", null);
        for (java.awt.event.ActionListener al : diffBtn.getActionListeners()) {
            diffBtn.removeActionListener(al);
        }
        diffBtn.addActionListener(e -> {
        	abortCurrentGame();
            navigateToDifficulty();
            closeSidebar();
        });
        sidebar.add(diffBtn);

        return sidebar;
    }

    private ThemeManager.RoundedCardButton createSidebarButton(String label, String screenId) {
        ThemeManager.RoundedCardButton btn = new ThemeManager.RoundedCardButton(ThemeManager.ARC_SMALL);
        btn.setBackground(Color.WHITE);
        btn.setLayout(new BorderLayout());
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        Dimension btnSize = new Dimension(150, 42);
        btn.setPreferredSize(btnSize);
        btn.setMaximumSize(btnSize);

        JLabel btnLabel = new JLabel(label, SwingConstants.CENTER);
        btnLabel.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        btnLabel.setForeground(ThemeManager.TEXT_DARK);
        btn.add(btnLabel, BorderLayout.CENTER);

        btn.addActionListener(e -> {
            if (screenId != null) {
            	abortCurrentGame();
                showScreen(screenId);
            }
            closeSidebar();
        });
        return btn;
    }

    // 난이도 선택 버튼 클릭 시 -> '난이도 선택 화면'으로 바로 이동
    private void navigateToDifficulty() {

        switch (currentGameType){
            case ("PICTURE"):
                PictureDifficultyPanel newPictureDifficulty = new PictureDifficultyPanel(this);
                registerScreen(newPictureDifficulty, "PICTURE_DIFFICULTY");
                showScreen("PICTURE_DIFFICULTY");
                break;
            case ("FLAG"):
                FlagGamePanel newFlagDifficulty = new FlagGamePanel(this, true);
                registerScreen(newFlagDifficulty, "FLAG_DIFFICULTY");
                showScreen("FLAG_DIFFICULTY");
                break;
            case ("FOCUS"):
                FocusPanel newFocusDifficulty = new FocusPanel(() -> showScreen("GAME_SELECT"), true);
                registerScreen(newFocusDifficulty.getPanel(), "FOCUS_DIFFICULTY");
                showScreen("FOCUS_DIFFICULTY");
                break;
            case "MEMORY":
                MemoryPanel newMemoryPanel = new MemoryPanel(this);
                DifficultyPanel newMemoryDifficulty = new DifficultyPanel(newMemoryPanel);
                registerScreen(newMemoryDifficulty, "MEMORY_DIFFICULTY");
                showScreen("MEMORY_DIFFICULTY");
                break;
            case "CHANGE":
                ChangeGamePanel newChangeGamePanel = new ChangeGamePanel(this);
                ChangeDifficultyPanel newChangeDifficulty = new ChangeDifficultyPanel(newChangeGamePanel);
                registerScreen(newChangeDifficulty, "CHANGE_DIFFICULTY");
                showScreen("CHANGE_DIFFICULTY");
                break;
            case "WORD":
                WordGameContainer newWordContainer = new WordGameContainer(this);
                newWordContainer.showDifficultyScreen(); // 인트로 스킵하고 바로 난이도 화면 세팅!
                registerScreen(newWordContainer, "WORD_GAME");
                showScreen("WORD_GAME");
                break;
        }
    }

    private void toggleSidebar() {
        sidebarOpen = !sidebarOpen;
        syncLayerBounds();
    }

    private void closeSidebar() {
        sidebarOpen = false;
        syncLayerBounds();
    }

    // 게임 선택 메뉴 등에서 새로 진입 시 사용
    public void resetAndStartGame(String gameType) {
        this.currentGameType = gameType;
        switch (gameType) {
            case "PICTURE":
                PictureIntroPanel newPICTURE_INTRO = new PictureIntroPanel(this);
                registerScreen(newPICTURE_INTRO, "PICTURE_INTRO");
                showScreen("PICTURE_INTRO");
                break;
            case "FOCUS":
                FocusPanel newFocus = new FocusPanel(() -> showScreen("GAME_SELECT"));
                registerScreen(newFocus.getPanel(), "FOCUS_GAME");
                showScreen("FOCUS_GAME");
                break;
            case "MEMORY":
                memoryPanel = new MemoryPanel(this);
                registerScreen(memoryPanel, "MEMORY_GAME");
                showScreen("MEMORY_GAME");
                break;
            case "WORD":
                WordGameContainer newWord = new WordGameContainer(this);
                registerScreen(newWord, "WORD_GAME");
                showScreen("WORD_GAME");
                break;
            case "FLAG":
                FlagGamePanel newFlag = new FlagGamePanel(this, false);
                registerScreen(newFlag, "FLAG_GAME");
                showScreen("FLAG_GAME");
                break;
            case "CHANGE":
                changeGamePanel = new ChangeGamePanel(this);
                registerScreen(changeGamePanel, "CHANGE_GAME");
                showScreen("CHANGE_GAME");
                break;
            default:
                showScreen("GAME_SELECT");
                break;
        }
    }

    public void startPictureGame(String difficulty) {
        this.currentGameType = "PICTURE";
        PictureGamePanel gamePanel = new PictureGamePanel(this, difficulty);
        registerScreen(gamePanel, "GAME_SCREEN");
        showScreen("GAME_SCREEN");
    }
    
    private void abortCurrentGame() {
        if ("CHANGE".equals(currentGameType)) {
            changeGamePanel.abortGame();
        }
        else if ("MEMORY".equals(currentGameType)) {
        	memoryPanel.abortGame();
        }
    }
    
    public void setCurrentGameType(String gameType) {
        this.currentGameType = gameType;
    }

    public void showScreen(String screenId) {
        this.currentScreenId = screenId;

        if ("FOCUS_GAME".equals(screenId) || "FOCUS_DIFFICULTY".equals(screenId)) {
            this.currentGameType = "FOCUS";
        }  else if ("MEMORY_GAME".equals(screenId) || "MEMORY_DIFFICULTY".equals(screenId)) {
            this.currentGameType = "MEMORY";
        } else if ("WORD_GAME".equals(screenId)) {
            this.currentGameType = "WORD";
        } else if ("DIFFICULTY".equals(screenId) || "GAME_SCREEN".equals(screenId) || "PICTURE_INTRO".equals(screenId)) {
            this.currentGameType = "PICTURE";
        } else if ("FLAG_GAME".equals(screenId) || "FLAG_DIFFICULTY".equals(screenId)) {
            this.currentGameType = "FLAG";
        } else if ("CHANGE_GAME".equals(screenId) || "CHANGE_DIFFICULTY".equals(screenId)) {
            this.currentGameType = "CHANGE";
        }

        cardLayout.show(screenContainer, screenId);

        if (hamburgerBtn != null) {
            hamburgerBtn.setVisible(!SCREENS_WITHOUT_SIDEBAR.contains(screenId));
        }
        if (sidebarPanel != null || gameSidebarPanel != null) {
            closeSidebar();
        }
    }

    public void showGameRecordDetail(GameRecord record) {

        GameRecordDetailPanel detailPanel = new GameRecordDetailPanel(this, record);

        registerScreen(detailPanel, "GAME_RECORD_DETAIL");
        showScreen("GAME_RECORD_DETAIL");
    }

    public void registerScreen(JPanel panel, String screenId) {
        screenContainer.add(panel, screenId);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}