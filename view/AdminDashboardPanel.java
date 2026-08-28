package view;

import service.AuthService;

import java.awt.*;
import javax.swing.*;

public class AdminDashboardPanel extends JPanel {

    private final AuthService authService = new AuthService();
    private JLabel adminWelcomeLabel;

    private int currentAdminId() {
        Integer id = SessionContext.getInstance().getCurrentAdminId();
        if (id == null) {
            System.err.println("[WARNING] 로그인된 관리자 ID가 없습니다!");
            return -1;
        }
        return id;
    }

    public AdminDashboardPanel(MainFrame mainFrame) {

        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 전체를 크림색 둥근 카드로 감쌈
        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);

        // 상단에 관리자 환영 문구를 배치하기 위해 BorderLayout 사용
        card.setLayout(new BorderLayout());

        // 화면 가장자리 여백
        card.setBorder(javax.swing.BorderFactory.createEmptyBorder(30, 50, 40, 50));

        // ==========================================
        // 상단 관리자 환영 문구 패널
        // ==========================================
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topPanel.setOpaque(false);

        adminWelcomeLabel = new JLabel();
        adminWelcomeLabel.setFont(ThemeManager.titleFont(20));
        adminWelcomeLabel.setForeground(ThemeManager.TEXT_DARK);
        loadAdminWelcomeText(); // 관리자 이름 조회 및 텍스트 설정

        topPanel.add(adminWelcomeLabel);
        card.add(topPanel, BorderLayout.NORTH);

        // ==========================================
        // 중앙 버튼 6개 그리드 패널 생성
        // ==========================================
        JPanel buttonGridPanel = new JPanel(new GridLayout(2, 3, 24, 24));
        buttonGridPanel.setOpaque(false);
        // 상단 환영 문구와 버튼 사이의 여백 추가
        buttonGridPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 0, 0, 0));

        // 🌟 팀원이 업데이트한 버튼 텍스트 배열 적용 ("게임 전환" -> "프로필 선택")
        String[] buttonTitles = {
                "프로필 선택",
                "회원 등록",
                "보호자 등록",
                "기록 관리",
                "통계 확인",
                "자랑하기"
        };

        // 반복문을 통해 버튼 생성 및 공통 옵션 설정 후 패널에 추가
        for (String title : buttonTitles) {
            // 각진 흰 버튼 대신, 둥근 카드 위에 큰 글씨를 얹는 방식으로 교체
            ThemeManager.RoundedCardButton button = new ThemeManager.RoundedCardButton(ThemeManager.ARC_LARGE);
            button.setBackground(Color.WHITE);
            button.setLayout(new BorderLayout());

            JLabel label = new JLabel(title, SwingConstants.CENTER);
            label.setFont(ThemeManager.titleFont(32));
            label.setForeground(ThemeManager.TEXT_DARK);
            button.add(label, BorderLayout.CENTER);

            // 꼬여있던 switch문과 괄호 완벽 정리!
            switch (title) {
                case "프로필 선택":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("PROFILE_SELECT");
                    });
                    break;
                case "회원 등록":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("MEMBER_MANAGE");
                    });
                    break;
                case "보호자 등록":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("GUARDIAN_MANAGE");
                    });
                    break;
                case "기록 관리":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("GAME_RECORD");
                    });
                    break;
                case "통계 확인":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("PERSONAL_STATS");
                    });
                    break;
                case "자랑하기":
                    button.addActionListener(e -> {
                        mainFrame.showScreen("SHOW_OFF");
                    });
                    break;
            }

            buttonGridPanel.add(button);
        }

        card.add(buttonGridPanel, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    //현재 로그인된 관리자의 이름을 불러와 환영 문구를 설정하는 메서드
    private void loadAdminWelcomeText() {
        int adminId = currentAdminId();
        if (adminId != -1) {
            String adminName = authService.getFacilityName(adminId);
            if (adminName == null || adminName.trim().isEmpty()) {
                adminName = "관리자 (ID: " + adminId + ")";
            }
            adminWelcomeLabel.setText(adminName + " 님, 안녕하세요!");
        } else {
            adminWelcomeLabel.setText("로그인 정보가 없습니다.");
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // 화면이 열릴 때마다 최신 세션의 관리자 정보를 다시 불러옵니다.
        loadAdminWelcomeText();
    }
}