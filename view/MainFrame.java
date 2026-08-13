package view;

import java.awt.*;

import javax.swing.*;

import game.picture.PictureGamePanel;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel screenContainer;
    //private SessionContext session;

    Color mainGreen = new Color(46, 117, 89);
    Color creamBg = new Color(250, 248, 242);
    Color darkBg = new Color(235, 230, 220);

    Color dfGreen = new Color(192, 227, 189);
    Color dfYellow = new Color(249, 227, 179);
    Color dfRed = new Color(234, 176, 176);

    Color lineGray = new Color(219, 219, 219);

    public MainFrame() {
        setTitle("인지마루 v1.0");
        ImageIcon icon = new ImageIcon(MainFrame.class.getResource("injimaru_favicon.png"));
        setIconImage(icon.getImage());
        setSize(900, 600); //너무 작아서 비율 맞춰 900,600으로 사이즈 변경
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //테두리 디자인용 패널
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(darkBg);
        contentPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15)); // 상하좌우 테두리 두께
        setContentPane(contentPane);

        //내용물 담기는 부분
        cardLayout = new CardLayout();
        screenContainer = new JPanel(cardLayout);
        screenContainer.setBackground(creamBg);

        //세션 초기화
        //session = SessionContext.getInstance();

        // 1. 로그인 패널 객체 생성 (MainFrame 자신을 통째로 넘겨줍니다)
        AdminLoginPanel adminLoginPanel = new AdminLoginPanel(this);
        AdminDashboardPanel adminDashboardPanel = new AdminDashboardPanel(this);

        // 1-1. 게임 관련 패널 객체
        GameSelectPanel gameSelectPanel = new GameSelectPanel(this);

        //picture게임 패널
        PictureGamePanel pictureGamePanel = new PictureGamePanel();

        // 2. 만들어두신 registerScreen 메서드로 등록
        registerScreen(adminLoginPanel, "ADMIN_LOGIN");
        registerScreen(adminDashboardPanel, "DASHBOARD");
        registerScreen(gameSelectPanel,"GAME_SELECT");

        //카드 이름표("PICTURE_GAME")로 등록
        registerScreen(pictureGamePanel, "PICTURE_GAME");

        // 3. 프로그램이 켜지자마자 "LOGIN" 화면을 보여주라고 명령
        showScreen("ADMIN_LOGIN");

        contentPane.add(screenContainer, BorderLayout.CENTER);

        setLocationRelativeTo(null); // 화면 가운데 정렬
        setVisible(true);
    }

    public void showScreen(String screenId) {
    	cardLayout.show(screenContainer, screenId);
    }

    public void registerScreen(JPanel panel, String screenId) {
    	screenContainer.add(panel, screenId);
    }

    /*
    public SessionContext getSession() {
    	return session;
    };*/

    public static void main(String[] args) {
        // 프로그램 실행
        SwingUtilities.invokeLater(MainFrame::new);
    }
}