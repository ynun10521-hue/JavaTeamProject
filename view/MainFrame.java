package view;

import java.awt.CardLayout;
import java.awt.Color;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import game.picture.PictureGamePanel;
import game.memory.MemoryPanel;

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
        setSize(600, 400);
        setBackground(creamBg);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // CardLayout과 이를 담을 부모 패널 생성
        cardLayout = new CardLayout();
        screenContainer = new JPanel(cardLayout);
        
        //세션 초기화
        //session = SessionContext.getInstance();
        
        // 1. 로그인 패널 객체 생성 (MainFrame 자신을 통째로 넘겨줍니다)
        AdminLoginPanel adminLoginPanel = new AdminLoginPanel(this);
        AdminDashboardPanel adminDashboardPanel = new AdminDashboardPanel(this);
        
        //picture게임 패널
        PictureGamePanel pictureGamePanel = new PictureGamePanel();
        //memory게임 패널
        MemoryPanel memoryPanel = new MemoryPanel();
        
        // 2. 만들어두신 registerScreen 메서드로 등록
        registerScreen(adminLoginPanel, "ADMIN_LOGIN");
        registerScreen(adminDashboardPanel, "DASHBOARD");
        
        //카드 이름표("PICTURE_GAME")로 등록
        registerScreen(pictureGamePanel, "PICTURE_GAME");
        //카드 이름표("MEMORY_GAME")으로 등록
        registerScreen(memoryPanel, "MEMORY_GAME");
        
        // 3. 프로그램이 켜지자마자 "LOGIN" 화면을 보여주라고 명령
        showScreen("ADMIN_LOGIN");
        
        add(screenContainer);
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