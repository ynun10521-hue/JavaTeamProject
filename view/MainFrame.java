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
import model.Elder;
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

    // 현재 선택된 회원 정보 관리
    private Elder selectedElder;
    private JLabel sidebarElderInfoLabel;
    private JLabel gameSidebarElderInfoLabel;

    private static final int SIDEBAR_WIDTH = 180;
    private static final int SIDEBAR_HEIGHT = 520; // 메인메뉴 버튼 추가로 높이 확장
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

    //커밋용 주석

    public MainFrame() {
        setTitle("인지마루 v1.0");

        URL imgUrl = MainFrame.class.getResource("injimaru_favicon.png");
        if (imgUrl != null) {
            ImageIcon icon = new ImageIcon(imgUrl);
            setIconImage(icon.getImage());
        }

        Toolkit tk = Toolkit.getDefaultToolkit();
        Dimension di = tk.getScreenSize();
        this.setBounds(0, 0, (int) di.getWidth(), (int) di.getHeight());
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
        GameSelectPanel gameSelectPanel = new GameSelectPanel(this);
        PictureDifficultyPanel difficultyPanel = new PictureDifficultyPanel(this);
        WordGameContainer wordGameContainer = new WordGameContainer(this);
        memoryPanel = new MemoryPanel(this);
        changeGamePanel = new ChangeGamePanel(this);
        FocusPanel focusPanel = new FocusPanel(() -> showScreen("GAME_SELECT"));
        FlagGamePanel flagGamePanel = new FlagGamePanel(this, false);
        PictureIntroPanel pictureIntroPanel = new PictureIntroPanel(this);

        // 2. 화면 관리 컨테이너에 등록
        registerScreen(adminLoginPanel, "ADMIN_LOGIN");
        registerScreen(gameSelectPanel, "GAME_SELECT");
        registerScreen(difficultyPanel, "DIFFICULTY");
        registerScreen(wordGameContainer, "WORD_GAME");
        registerScreen(memoryPanel, "MEMORY_GAME");
        registerScreen(changeGamePanel, "CHANGE_GAME");
        registerScreen(flagGamePanel, "FLAG_GAME");
        registerScreen(focusPanel.getPanel(), "FOCUS_GAME");
        registerScreen(pictureIntroPanel, "PICTURE_INTRO");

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

    public void setSelectedElder(Elder elder) {
        this.selectedElder = elder;
        updateSidebarElderInfo();
    }

    public Elder getSelectedElder() {
        return this.selectedElder;
    }

    // 사이드바의 회원 프로필 라벨 텍스트 동기화
    private void updateSidebarElderInfo() {
        String infoText;
        if (selectedElder == null) {
            infoText = "<html><div style='text-align:center;'><span style='color:#888888;'>미선택 회원</span></div></html>";
        } else {
            String name = selectedElder.getName() != null ? selectedElder.getName() : "회원";
            infoText = "<html><div style='text-align:center;'>"
                    + "👤 <b>" + name + "</b> 님<br>"
                    + "<span style='font-size:11px; color:#555555;'>선택됨</span>"
                    + "</div></html>";
        }

        if (sidebarElderInfoLabel != null) {
            sidebarElderInfoLabel.setText(infoText);
        }
        if (gameSidebarElderInfoLabel != null) {
            gameSidebarElderInfoLabel.setText(infoText);
        }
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

    // 회원 정보 영역이 추가된 일반 사이드바
    private JPanel buildSidebar() {
        ThemeManager.RoundedPanel sidebar = new ThemeManager.RoundedPanel(ThemeManager.DARK_BG, lineGray, 1, ThemeManager.ARC_MID);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 12, 15, 12));

        JLabel title = new JLabel("메뉴", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        title.setForeground(ThemeManager.TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(10));

        // 회원 정보 패널 영역
        ThemeManager.RoundedPanel profileBox = new ThemeManager.RoundedPanel(Color.WHITE, lineGray, 1, ThemeManager.ARC_SMALL);
        profileBox.setLayout(new BorderLayout());
        profileBox.setMaximumSize(new Dimension(150, 45));
        profileBox.setPreferredSize(new Dimension(150, 45));
        profileBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebarElderInfoLabel = new JLabel("", SwingConstants.CENTER);
        sidebarElderInfoLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        profileBox.add(sidebarElderInfoLabel, BorderLayout.CENTER);

        sidebar.add(profileBox);
        sidebar.add(Box.createVerticalStrut(15));

        String[] titles = {"메인메뉴", "프로필 선택", "회원등록", "보호자 등록", "기록관리", "통계관리", "자랑하기"};
        String[] screenIds = {"DASHBOARD", "PROFILE_SELECT", "MEMBER_MANAGE", "GUARDIAN_MANAGE", "GAME_RECORD", "PERSONAL_STATS", "SHOW_OFF"};

        for (int i = 0; i < titles.length; i++) {
            String label = titles[i];
            String screenId = screenIds[i];

            ThemeManager.RoundedCardButton btn = new ThemeManager.RoundedCardButton(ThemeManager.ARC_SMALL);
            btn.setBackground(Color.WHITE);
            btn.setLayout(new BorderLayout());
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);

            Dimension btnSize = new Dimension(150, 38);
            btn.setPreferredSize(btnSize);
            btn.setMaximumSize(btnSize);

            JLabel btnLabel = new JLabel(label, SwingConstants.CENTER);
            btnLabel.setFont(new Font("맑은 고딕", Font.BOLD, 13));
            btnLabel.setForeground(ThemeManager.TEXT_DARK);
            btn.add(btnLabel, BorderLayout.CENTER);

            btn.addActionListener(e -> {
                if (screenId != null){
                    showScreen(screenId);
                }
                closeSidebar();
            });

            // 관리자 재인증 주석입니다: 지우지 말 것!
            /*
            btn.addActionListener(e -> {
                if (screenId != null && screenId != "PROFILE_SELECT") {
                    showAdminAuthPanel(screenId);
                } else if (screenId != null) {
                    showScreen(screenId);
                }
                closeSidebar();
            });
             */

            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(8));
        }

        updateSidebarElderInfo();
        return sidebar;
    }

    // 회원 정보 영역이 추가된 게임 사이드바
    private JPanel buildGameSidebar() {
        ThemeManager.RoundedPanel sidebar = new ThemeManager.RoundedPanel(ThemeManager.DARK_BG, lineGray, 1, ThemeManager.ARC_MID);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 12, 15, 12));

        JLabel title = new JLabel("게임 메뉴", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        title.setForeground(ThemeManager.TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(10));

        // 회원 정보 패널 영역
        ThemeManager.RoundedPanel profileBox = new ThemeManager.RoundedPanel(Color.WHITE, lineGray, 1, ThemeManager.ARC_SMALL);
        profileBox.setLayout(new BorderLayout());
        profileBox.setMaximumSize(new Dimension(150, 45));
        profileBox.setPreferredSize(new Dimension(150, 45));
        profileBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        gameSidebarElderInfoLabel = new JLabel("", SwingConstants.CENTER);
        gameSidebarElderInfoLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        profileBox.add(gameSidebarElderInfoLabel, BorderLayout.CENTER);

        sidebar.add(profileBox);
        sidebar.add(Box.createVerticalStrut(15));

        // 메인메뉴 버튼
        sidebar.add(createSidebarButton("메인메뉴", "DASHBOARD"));
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createSidebarButton("프로필 선택", "PROFILE_SELECT"));
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createSidebarButton("게임 선택", "GAME_SELECT"));
        sidebar.add(Box.createVerticalStrut(10));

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

        updateSidebarElderInfo();
        return sidebar;
    }

    private ThemeManager.RoundedCardButton createSidebarButton(String label, String screenId) {
        ThemeManager.RoundedCardButton btn = new ThemeManager.RoundedCardButton(ThemeManager.ARC_SMALL);
        btn.setBackground(Color.WHITE);
        btn.setLayout(new BorderLayout());
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        Dimension btnSize = new Dimension(150, 38);
        btn.setPreferredSize(btnSize);
        btn.setMaximumSize(btnSize);

        JLabel btnLabel = new JLabel(label, SwingConstants.CENTER);
        btnLabel.setFont(new Font("맑은 고딕", Font.BOLD, 13));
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

    private void navigateToDifficulty() {
        switch (currentGameType) {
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
                memoryPanel.showScreen("DIFFICULTY");
                showScreen("MEMORY_GAME");
                break;
            case "CHANGE":
                changeGamePanel.showScreen("DIFFICULTY");
                showScreen("CHANGE_GAME");
                break;
            case "WORD":
                WordGameContainer newWordContainer = new WordGameContainer(this);
                newWordContainer.showDifficultyScreen();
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
        } else if ("MEMORY".equals(currentGameType)) {
            memoryPanel.abortGame();
        }
    }

    public void setCurrentGameType(String gameType) {
        this.currentGameType = gameType;
    }

    public void showScreen(String screenId) {
        this.currentScreenId = screenId;

        if ("DASHBOARD".equals(screenId)){
            AdminDashboardPanel adminDashboardPanel = new AdminDashboardPanel(this);
            registerScreen(adminDashboardPanel, "DASHBOARD");
        }
        if ("PROFILE_SELECT".equals(screenId)) {
            ProfileSelectPanel profileSelectPanel = new ProfileSelectPanel(this);
            registerScreen(profileSelectPanel, "PROFILE_SELECT");
        } else if ("MEMBER_MANAGE".equals(screenId)) {
            MemberManagePanel memberManagePanel = new MemberManagePanel(this);
            registerScreen(memberManagePanel, "MEMBER_MANAGE");
        } else if ("GUARDIAN_MANAGE".equals(screenId)) {
            GuardianManagePanel guardianManagePanel = new GuardianManagePanel(this);
            registerScreen(guardianManagePanel, "GUARDIAN_MANAGE");
        } else if ("GAME_RECORD".equals(screenId)) {
            GameRecordListPanel gameRecordListPanel = new GameRecordListPanel(this);
            registerScreen(gameRecordListPanel, "GAME_RECORD");
        } else if ("PERSONAL_STATS".equals(screenId)) {
            PersonalStatsPanel personalStats = new PersonalStatsPanel(this);
            registerScreen(personalStats, "PERSONAL_STATS");
        } else if ("SHOW_OFF".equals(screenId)){
            ShowOffPanel showOffPanel = new ShowOffPanel(this);
            registerScreen(showOffPanel, "SHOW_OFF");
        }

        if ("FACILITY_STATS".equals(screenId)){
            FacilityStatsPanel facilityStats = new FacilityStatsPanel(this);
            registerScreen(facilityStats, "FACILITY_STATS");
        }

        if ("FOCUS_GAME".equals(screenId) || "FOCUS_DIFFICULTY".equals(screenId)) {
            this.currentGameType = "FOCUS";
        } else if ("MEMORY_GAME".equals(screenId) || "MEMORY_DIFFICULTY".equals(screenId)) {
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
            // 1. 기존 로그인창 숨김 규칙 적용
            boolean isHiddenScreen = SCREENS_WITHOUT_SIDEBAR.contains(screenId);
            
            // 2. 세션의 권한(Role)이 "GUARDIAN"이면 강제로 무조건 햄버거 버튼 숨기기!
            boolean isGuardian = "GUARDIAN".equals(SessionContext.getInstance().getRole());
            
            if (isHiddenScreen || isGuardian) {
                hamburgerBtn.setVisible(false); // 보호자이거나 로그인 창이면 버튼 증발
            } else {
                hamburgerBtn.setVisible(true);  // 관리자면 버튼 등장
            }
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

    public void showAdminAuthPanel(String screenId){
        AdminAuthPanel adminAuthPanel = new AdminAuthPanel(this, screenId);
        registerScreen(adminAuthPanel, "ADMIN_AUTH");
        showScreen("ADMIN_AUTH");
    }

    public void registerScreen(JPanel panel, String screenId) {
        screenContainer.add(panel, screenId);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}