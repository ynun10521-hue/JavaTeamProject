package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import game.flag.FlagGamePanel;
import game.focus.FocusPanel;
import game.focus.FocusPlayPanel;
import game.picture.PictureDifficultyPanel;
import game.picture.PictureGamePanel;
import game.memory.MemoryPanel;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel screenContainer;
    //private SessionContext session; // 임시 주석 처리 상태 유지[cite: 2]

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

        // 3. 프로그램 시작 시 보여줄 화면[cite: 2]
        // (주의: 로그인 화면부터 시작하게 설정함. 바로 게임을 보고 싶다면 "DIFFICULTY"로 수정하세요!)
        showScreen("ADMIN_LOGIN");

        // 컨텐츠 패널에 스크린 컨테이너 부착[cite: 2]
        contentPane.add(screenContainer, BorderLayout.CENTER);

        setLocationRelativeTo(null); // 화면 가운데 정렬[cite: 2]

        // 창 크기 바뀔 때 등록된 폰트/버튼크기들이 비율에 맞춰 자동으로 커지고 작아지게 연결
        // (900,600 = 지금 화면들을 디자인한 기준 창 크기)
        ThemeManager.Responsive.attach(this, 900, 600);
        setResizable(true);

        setVisible(true);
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
    }

    public void registerScreen(JPanel panel, String screenId) {
        screenContainer.add(panel, screenId);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
