package game.flag;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

import view.MainFrame;
import view.ThemeManager;

public class FlagGamePanel extends JPanel {

    private final MainFrame mainFrame;
    private JLabel lblTitle;
    private JPanel pnlWordCards; // 청기 | 올리고 | 백기 | 내려 카드 4개 들어갈 곳
    private ThemeManager.CircleButton btnBlueUp;
    private ThemeManager.CircleButton btnBlueDown;
    private ThemeManager.CircleButton btnWhiteUp;
    private ThemeManager.CircleButton btnWhiteDown;
    private JPanel[] inputSlots = new JPanel[4]; // 중앙 하단 4개 빈 박스

    private String[] flags = {"청기", "백기"};
    // 난이도에 따라 바뀔 부분
    private String[] actions = {"올려", "내려", "올리고", "내리고", "올리지 말고", "내리지 말고", "올리지 마", "내리지 마"};
    // 마지막 명령은 통일성 유지
    private String[] lastAction = {"올려", "내려", "올리지 마", "내리지 마"};
    private Random random = new Random();

    private Timer gameTimer;
    private int score = 0;
    private int missCount = 0;
    private int roundCount = 0;
    // 난이도에 따라 바뀔 부분
    private final int MAX_ROUNDS = 10;
    private int gameSpeed = 1200;

    public FlagGamePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        // 전체 배경색 설정 (ThemeManager의 CREAM_BG 활용)
        setBackground(ThemeManager.CREAM_BG);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // ================= 1. 상단 타이틀 =================
        lblTitle = new JLabel("청 기 백 기", SwingConstants.CENTER);
        lblTitle.setFont(ThemeManager.titleFont(ThemeManager.SIZE_TITLE + 4));
        lblTitle.setForeground(ThemeManager.TEXT_DARK);
        add(lblTitle, BorderLayout.NORTH);

        // ================= 2. 중앙 컨텐츠 영역 (카드 + 깃발/버튼 + 입력슬롯) =================
        JPanel pnlCenter = new JPanel(null); // 절대 배치 또는 복합 레이아웃 활용 (여기서는 자유 배치를 위해 null 레이아웃 혹은 GridBag 사용)
        pnlCenter.setOpaque(false);
        pnlCenter.setLayout(new BoxLayout(pnlCenter, BoxLayout.Y_AXIS));

        // 2-1. 상단 문제 단어 4개 카드 (청기 | 올리고 | 백기 | 내려)
        pnlWordCards = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlWordCards.setOpaque(false);

        String[] sampleWords = {"청기", "올리고", "백기", "내려"};
        for (int i = 0; i < 4; i++) {
            // 특정 카드가 강조된 형태 (예시로 두 번째 카드에 테두리나 배경 효과)
            ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                    Color.WHITE,
                    i == 1 ? new Color(74, 144, 226) : ThemeManager.LINE_GRAY,
                    i == 1 ? 2 : 1,
                    ThemeManager.ARC_SMALL
            );
            card.setPreferredSize(new Dimension(85, 85));
            card.setLayout(new GridBagLayout());

            JLabel lblWord = new JLabel(sampleWords[i], SwingConstants.CENTER);
            lblWord.setFont(ThemeManager.titleFont(18));
            lblWord.setForeground(ThemeManager.TEXT_DARK);
            card.add(lblWord);

            pnlWordCards.add(card);
        }
        pnlCenter.add(Box.createVerticalStrut(15));
        pnlCenter.add(pnlWordCards);
        pnlCenter.add(Box.createVerticalStrut(20));

        // 2-2. 하단 게임 조작부 (좌: 청기+버튼, 중앙: 입력슬롯4개, 우: 백기+버튼)
        JPanel pnlGameBody = new JPanel(new GridLayout(1, 3, 20, 0));
        pnlGameBody.setOpaque(false);

        // --- [왼쪽] 청기 영역 ---
        JPanel pnlLeft = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlLeft.setOpaque(false);

        // 깃발 이미지 라벨 (blueflag.png 로드, 없으면 텍스트 대체)
        JLabel lblBlueFlag = createFlagLabel("/images/flaggame/blueflag.png", "청기");

        // 청기 조작 버튼 패널 (위/아래 CircleButton)
        JPanel pnlBlueBtns = new JPanel(new GridLayout(2, 1, 0, 15));
        pnlBlueBtns.setOpaque(false);
        btnBlueUp = new ThemeManager.CircleButton("↑", Color.BLUE, ThemeManager.LINE_GRAY, Color.BLACK);
        btnBlueDown = new ThemeManager.CircleButton("↓", Color.BLUE, ThemeManager.LINE_GRAY, Color.BLACK);
        pnlBlueBtns.add(btnBlueUp);
        pnlBlueBtns.add(btnBlueDown);

        pnlLeft.add(lblBlueFlag);
        pnlLeft.add(pnlBlueBtns);

        // --- [중앙] 입력 대기 빈 박스 4개 ---
        JPanel pnlInputSlots = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 30));
        pnlInputSlots.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            JPanel slot = new ThemeManager.RoundedPanel(Color.WHITE, ThemeManager.LINE_GRAY, 1, ThemeManager.ARC_SMALL);
            slot.setPreferredSize(new Dimension(50, 50));
            inputSlots[i] = slot;
            pnlInputSlots.add(slot);
        }

        // --- [오른쪽] 백기 영역 ---
        JPanel pnlRight = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlRight.setOpaque(false);

        // 백기 조작 버튼 패널
        JPanel pnlWhiteBtns = new JPanel(new GridLayout(2, 1, 0, 15));
        pnlWhiteBtns.setOpaque(false);
        btnWhiteUp = new ThemeManager.CircleButton("↑", Color.WHITE, ThemeManager.LINE_GRAY, ThemeManager.TEXT_DARK);
        btnWhiteDown = new ThemeManager.CircleButton("↓", Color.WHITE, ThemeManager.LINE_GRAY, ThemeManager.TEXT_DARK);
        pnlWhiteBtns.add(btnWhiteUp);
        pnlWhiteBtns.add(btnWhiteDown);

        // 깃발 이미지 라벨 (whiteflag.png 로드)
        JLabel lblWhiteFlag = createFlagLabel("/images/flaggame/whiteflag.png", "백기");

        pnlRight.add(pnlWhiteBtns);
        pnlRight.add(lblWhiteFlag);

        pnlGameBody.add(pnlLeft);
        pnlGameBody.add(pnlInputSlots);
        pnlGameBody.add(pnlRight);

        pnlCenter.add(pnlGameBody);
        add(pnlCenter, BorderLayout.CENTER);
    }

    /**
     * 이미지 파일을 안전하게 로드하고, 파일이 없을 경우 텍스트 라벨로 대체해주는 헬퍼 메서드
     */
    private JLabel createFlagLabel(String fileName, String fallbackText) {
        JLabel label = new JLabel();
        label.setHorizontalAlignment(SwingConstants.CENTER);
        try {
            java.net.URL imgUrl = getClass().getResource(fileName);
            if (imgUrl != null) {
                ImageIcon originalIcon = new ImageIcon(imgUrl);
                // 이미지 크기 조절 (예: 너비 100, 높이 130 정도)
                Image scaledImg = originalIcon.getImage().getScaledInstance(100, 130, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledImg));
            } else {
                label.setText(fallbackText);
                label.setFont(ThemeManager.titleFont(16));
                label.setForeground(ThemeManager.TEXT_DARK);
                label.setPreferredSize(new Dimension(100, 130));
            }
        } catch (Exception e) {
            label.setText(fallbackText);
            label.setPreferredSize(new Dimension(100, 130));
        }
        return label;
    }
}