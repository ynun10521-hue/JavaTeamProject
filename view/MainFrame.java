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

import game.flag.FlagGamePanel;
import game.focus.FocusPanel;
import game.picture.PictureDifficultyPanel;
import game.picture.PictureGamePanel;
import game.memory.MemoryPanel;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel screenContainer;
    private JLayeredPane rootLayers;   // 화면 전체 + 햄버거버튼 + 사이드바를 겹쳐서 올려두는 곳
    private JPanel sidebarPanel;       // 오른쪽 위에서 뜨는 작은 팝업 메뉴
    private JButton hamburgerBtn;      // showScreen()에서 보이기/숨기기 조절해야 해서 필드로 뺌
    private boolean sidebarOpen = false; // 사이드바가 지금 열려있는지 진짜로 기억해두는 값 (좌표로 추측하면 리사이즈할 때 틀림)

    // 슬림한 폭(180)과 높이(460) 설정
    private static final int SIDEBAR_WIDTH = 180;
    private static final int SIDEBAR_HEIGHT = 460;

    // 로그인 화면만 햄버거/사이드바 숨김, 나머지 화면(게임 포함)은 다 보임
    private static final java.util.Set<String> SCREENS_WITHOUT_SIDEBAR =
            java.util.Set.of("ADMIN_LOGIN");

    Color mainGreen = new Color(46, 117, 89);
    Color creamBg = new Color(250, 248, 242);
    Color darkBg = new Color(235, 230, 220);

    Color dfGreen = new Color(192, 227, 189);
    Color dfYellow = new Color(249, 227, 179);
    Color dfRed = new Color(234, 176, 176);

    Color lineGray = new Color(219, 219, 219);

    public MainFrame() {
        setTitle("인지마루 v1.0");

        // 🌟 질문자님이 작성한 안전한 아이콘 로드 방식 유지[cite: 2]
        URL imgUrl = MainFrame.class.getResource("injimaru_favicon.png");
        if (imgUrl != null) {
            ImageIcon icon = new ImageIcon(imgUrl);
            setIconImage(icon.getImage());
        }

        setSize(900, 600); // 🌟 팀원이 맞춘 900, 600 사이즈 유지[cite: 2]
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 🌟 팀원이 추가한 테두리 디자인용 패널 유지[cite: 2]
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(darkBg);
        contentPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setContentPane(contentPane);

        cardLayout = new CardLayout();
        screenContainer = new JPanel(cardLayout);
        screenContainer.setBackground(creamBg);

        // 1. 패널 객체 생성 (팀원의 화면 + 질문자님의 난이도 화면 모두 포함)[cite: 2]
        AdminLoginPanel adminLoginPanel = new AdminLoginPanel(this);
        AdminDashboardPanel adminDashboardPanel = new AdminDashboardPanel(this);
        GameSelectPanel gameSelectPanel = new GameSelectPanel(this);
        PictureDifficultyPanel difficultyPanel = new PictureDifficultyPanel(this);
        ProfileSelectPanel profileSelectPanel = new ProfileSelectPanel(this);
        MemberManagePanel memberManagePanel = new MemberManagePanel(this);

        // 집중타겟 게임
        // "다른 게임" 버튼 누르면 게임 선택 화면(GAME_SELECT)으로 돌아가게 콜백 연결
        FocusPanel focusPanel = new FocusPanel(() -> showScreen("GAME_SELECT"));

        // 청기백기 게임(임시)
        FlagGamePanel flagGamePanel = new FlagGamePanel(this);

        // 2. 화면 관리 컨테이너에 등록[cite: 2]
        registerScreen(adminLoginPanel, "ADMIN_LOGIN");
        registerScreen(adminDashboardPanel, "DASHBOARD");
        registerScreen(gameSelectPanel, "GAME_SELECT");
        registerScreen(profileSelectPanel, "PROFILE_SELECT");
        registerScreen(memberManagePanel, "MEMBER_MANAGE");
        registerScreen(difficultyPanel, "DIFFICULTY");

        // 게임 등록
        registerScreen(flagGamePanel, "FLAG_GAME"); // 청기백기 게임
        registerScreen(focusPanel.getPanel(), "FOCUS_GAME"); // 집중 타겟 게임

        // ===== 햄버거 버튼 + 사이드바: 화면 전체를 JLayeredPane으로 감싸서 그 위에 항상 떠있게 함 =====
        rootLayers = new JLayeredPane();
        rootLayers.setLayout(null); // 레이어끼리 겹쳐놔야 해서 절대좌표 배치로

        screenContainer.setBounds(0, 0, 900, 600);
        rootLayers.add(screenContainer, Integer.valueOf(0));

        // 흰 배경 없이 아이콘만 뜨는 완전히 투명한 버튼 (평범한 JButton이라 확실하게 배경이 안 그려짐)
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
        sidebarPanel.setBounds(900, 15, SIDEBAR_WIDTH, SIDEBAR_HEIGHT); // 처음엔 화면 오른쪽 밖에 숨겨둠
        rootLayers.add(sidebarPanel, Integer.valueOf(3));

        hamburgerBtn.addActionListener(e -> toggleSidebar());

        // 창 크기 바뀔 때 레이어들 위치/크기도 같이 맞춰줌
        rootLayers.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                syncLayerBounds();
            }
        });

        // 컨텐츠 패널에 스크린 컨테이너 부착[cite: 2]
        contentPane.add(rootLayers, BorderLayout.CENTER);

        // 3. 프로그램 시작 시 보여줄 화면[cite: 2]
        // (주의: 로그인 화면부터 시작하게 설정함. 바로 게임을 보고 싶다면 "DIFFICULTY"로 수정하세요!)
        showScreen("ADMIN_LOGIN");

        setLocationRelativeTo(null); // 화면 가운데 정렬[cite: 2]

        // 창 크기 바뀔 때 등록된 폰트/버튼크기들이 비율에 맞춰 자동으로 커지고 작아지게 연결
        // (900,600 = 지금 화면들을 디자인한 기준 창 크기)
        ThemeManager.Responsive.attach(this, 900, 600);
        setResizable(true);

        setVisible(true);

        // 창이 맨 처음 뜰 때, 커스텀으로 직접 그리는 둥근 컴포넌트 일부가 안 그려지는
        // 스윙 특유의 타이밍 버그 방지용 - 창이 확실히 다 뜬 다음에 한 번 더 강제로 다시 그림
        // + 처음 만들 때 임시로 넣어둔 크기(900,600)가 실제 창 크기(타이틀바/테두리 뺀 크기)랑 안 맞아서
        //   생기던 여백도 이때 진짜 크기로 다시 맞춰서 없앰
        SwingUtilities.invokeLater(() -> {
            syncLayerBounds();
            revalidate();
            repaint();
        });
    }

    /** rootLayers의 실제 크기에 맞춰 화면/햄버거버튼/사이드바 위치·크기를 다시 계산 */
    private void syncLayerBounds() {
        int w = rootLayers.getWidth();
        int h = rootLayers.getHeight();
        if (w <= 0 || h <= 0) return; // 아직 실제 크기를 모르는 시점이면 건너뜀

        screenContainer.setBounds(0, 0, w, h);
        screenContainer.revalidate(); // setBounds만으로는 안에 있는 카드가 새 크기로 안 다시 배치돼서 강제로 알려줌
        screenContainer.repaint();

        // 사이드바 열려있을 땐 햄버거 버튼이 사이드바에 가려지지 않게 그 왼쪽으로 같이 옮겨줌
        int btnX = sidebarOpen ? (w - SIDEBAR_WIDTH - 55) : (w - 65);
        hamburgerBtn.setBounds(btnX, 15, 50, 50);

        // 세로 길이를 전체 높이(h) 대신 고정 길이(SIDEBAR_HEIGHT)로 적용
        sidebarPanel.setBounds(sidebarOpen ? w - SIDEBAR_WIDTH : w, 15, SIDEBAR_WIDTH, SIDEBAR_HEIGHT);

        rootLayers.repaint();
    }

    /** 오른쪽 위에서 뜨는 작은 팝업 메뉴 (게임전환/회원등록/보호자등록/기록관리/통계관리/자랑하기) */
    private JPanel buildSidebar() {
        // 모서리를 살짝 둥글게(ARC_MID) 만든 짙은 베이지 팝업 패널
        ThemeManager.RoundedPanel sidebar = new ThemeManager.RoundedPanel(ThemeManager.DARK_BG, lineGray, 1, ThemeManager.ARC_MID);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 20, 15)); // 상단 여백 축소

        JLabel title = new JLabel("메뉴", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 17));
        title.setForeground(ThemeManager.TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(15));

        // 화면설계서 순서 그대로: 게임전환/회원등록/보호자 등록/기록관리/통계관리/자랑하기
        // 화면 ID가 null인 것들은 아직 만들어진 화면이 없어서 우선 자리만 잡아둠(눌러도 아무 반응 없음)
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

    // 🌟 질문자님이 만든 게임 동적 생성 로직 완벽 보존![cite: 2]
    public void startPictureGame(String difficulty) {
        PictureGamePanel gamePanel = new PictureGamePanel(difficulty);
        registerScreen(gamePanel, "GAME_SCREEN");
        showScreen("GAME_SCREEN");
    }

    public void startMemoryGame() {
        MemoryPanel memoryPanel = new MemoryPanel(this);
        registerScreen(memoryPanel, "MEMORY_GAME");
        showScreen("MEMORY_GAME");
    }

    public void showScreen(String screenId) {
        cardLayout.show(screenContainer, screenId);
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
