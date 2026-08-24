package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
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

import game.change.ChangeGamePanel;
import game.flag.FlagGamePanel;
import game.focus.FocusPanel;
import game.picture.PictureDifficultyPanel;
import game.picture.PictureGamePanel;
import game.memory.MemoryPanel;
import game.word.WordGameContainer; // 🌟 성연님의 낱말 게임 import 유지

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel screenContainer;
    
    // 🌟 팀원이 추가한 사이드바 레이어 관련 변수 유지
    private JLayeredPane rootLayers;
    private JPanel sidebarPanel;
    private JButton hamburgerBtn;
    private boolean sidebarOpen = false;

    private static final int SIDEBAR_WIDTH = 180;
    private static final int SIDEBAR_HEIGHT = 460;
    private static final java.util.Set<String> SCREENS_WITHOUT_SIDEBAR = java.util.Set.of("ADMIN_LOGIN");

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

        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(darkBg);
        contentPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setContentPane(contentPane);

        cardLayout = new CardLayout();
        screenContainer = new JPanel(cardLayout);
        screenContainer.setBackground(creamBg);

        // 1. 패널 객체 생성 (🌟 성연님과 팀원의 패널 모두 등록!)
        AdminLoginPanel adminLoginPanel = new AdminLoginPanel(this);
        AdminDashboardPanel adminDashboardPanel = new AdminDashboardPanel(this);
        GameSelectPanel gameSelectPanel = new GameSelectPanel(this);
        PictureDifficultyPanel difficultyPanel = new PictureDifficultyPanel(this);
        ProfileSelectPanel profileSelectPanel = new ProfileSelectPanel(this);
        WordGameContainer wordGameContainer = new WordGameContainer(this);
        MemberManagePanel memberManagePanel = new MemberManagePanel(this);
        ShowOffPanel showOffPanel = new ShowOffPanel(this);
        MemoryPanel memoryPanel = new MemoryPanel(this);
        ChangeGamePanel changeGamePanel = new ChangeGamePanel(this);
        FocusPanel focusPanel = new FocusPanel(() -> showScreen("GAME_SELECT"));
        FlagGamePanel flagGamePanel = new FlagGamePanel(this);

        // 2. 화면 관리 컨테이너에 등록
        registerScreen(adminLoginPanel, "ADMIN_LOGIN");
        registerScreen(adminDashboardPanel, "DASHBOARD");
        registerScreen(gameSelectPanel, "GAME_SELECT");
        registerScreen(profileSelectPanel, "PROFILE_SELECT");
        registerScreen(difficultyPanel, "DIFFICULTY");
        registerScreen(wordGameContainer, "WORD_GAME");
        registerScreen(memberManagePanel, "MEMBER_MANAGE");
        registerScreen(showOffPanel, "SHOW_OFF");
        registerScreen(memoryPanel, "MEMORY_GAME");
        registerScreen(changeGamePanel, "CHANGE_GAME");
        registerScreen(flagGamePanel, "FLAG_GAME");
        registerScreen(focusPanel.getPanel(), "FOCUS_GAME");

        // 🌟 팀원이 작성한 레이어(JLayeredPane) 구조 유지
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
        hamburgerBtn.setBounds(900 - 65, 15, 50, 50);
        rootLayers.add(hamburgerBtn, Integer.valueOf(2));

        sidebarPanel = buildSidebar();
        sidebarPanel.setBounds(900, 15, SIDEBAR_WIDTH, SIDEBAR_HEIGHT);
        rootLayers.add(sidebarPanel, Integer.valueOf(3));

        hamburgerBtn.addActionListener(e -> toggleSidebar());

        rootLayers.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                syncLayerBounds();
            }
        });

        contentPane.add(rootLayers, BorderLayout.CENTER);

        // 3. 프로그램 시작 시 보여줄 화면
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

    private void syncLayerBounds() {
        int w = rootLayers.getWidth();
        int h = rootLayers.getHeight();
        if (w <= 0 || h <= 0) return;

        screenContainer.setBounds(0, 0, w, h);
        screenContainer.revalidate();
        screenContainer.repaint();

        int btnX = sidebarOpen ? (w - SIDEBAR_WIDTH - 55) : (w - 65);
        hamburgerBtn.setBounds(btnX, 15, 50, 50);

        sidebarPanel.setBounds(sidebarOpen ? w - SIDEBAR_WIDTH : w, 15, SIDEBAR_WIDTH, SIDEBAR_HEIGHT);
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
        String[] screenIds = {"PROFILE_SELECT", "MEMBER_MANAGE", null, null, null, "SHOW_OFF"};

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

    private void toggleSidebar() {
        sidebarOpen = !sidebarOpen;
        syncLayerBounds();
    }

    private void closeSidebar() {
        sidebarOpen = false;
        syncLayerBounds();
    }

    // 🌟 성연님의 게임 시작 로직 유지
    public void startPictureGame(String difficulty) {
        PictureGamePanel gamePanel = new PictureGamePanel(difficulty);
        registerScreen(gamePanel, "GAME_SCREEN");
        showScreen("GAME_SCREEN");
    }

    public void showScreen(String screenId) {
        cardLayout.show(screenContainer, screenId);
        
        // 🌟 팀원이 추가한 사이드바 상태 제어 로직 유지
        if (hamburgerBtn != null) {
            hamburgerBtn.setVisible(!SCREENS_WITHOUT_SIDEBAR.contains(screenId));
        }
        if (sidebarPanel != null) {
            closeSidebar();
        }
    }

    public void registerScreen(JPanel panel, String screenId) {
        screenContainer.add(panel, screenId);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}