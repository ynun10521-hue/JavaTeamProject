package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import view.ThemeManager;

public class GameDifficultyPanel extends JPanel {

    /**
     * 난이도별 메인 텍스트와 서브 텍스트를 담는 데이터 클래스
     */
    public static class DifficultyContent {
        private final String mainText;
        private final String subText;

        public DifficultyContent(String mainText, String subText) {
            this.mainText = mainText;
            this.subText = subText;
        }

        public String getMainText() { return mainText; }
        public String getSubText() { return subText; }
    }

    private static final String DEFAULT_TITLE = "난이도를 선택하세요!";
    private static final String[] LABELS = {"쉬움", "보통", "어려움"};
    private static final Color[] COLORS = {
            ThemeManager.DF_GREEN,
            ThemeManager.DF_YELLOW,
            ThemeManager.DF_RED
    };

    /**
     * @param contents [쉬움용 컨텐츠, 보통용 컨텐츠, 어려움용 컨텐츠] 총 3개 배열
     */
    public GameDifficultyPanel(DifficultyContent[] contents, java.util.function.Consumer<Integer> onSelectCallback) {
        setLayout(new BorderLayout(0, 40));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(50, 60, 60, 60));

        JLabel title = new JLabel(DEFAULT_TITLE, SwingConstants.CENTER);
        title.setFont(new Font(ThemeManager.FONT_NAME, Font.BOLD, 34));
        title.setForeground(ThemeManager.TEXT_DARK);

        JPanel cardRow = new JPanel(new GridLayout(1, 3, 24, 0));
        cardRow.setOpaque(false);

        for (int i = 0; i < 3; i++) {
            final int index = i;
            DifficultyContent content = contents[i];
            cardRow.add(buildCard(LABELS[i], COLORS[i], content, e -> onSelectCallback.accept(index)));
        }

        add(title, BorderLayout.NORTH);
        add(cardRow, BorderLayout.CENTER);
    }

    /**
     * 게임 종류(gameType)에 따라 switch 문으로 알맞은 난이도 패널을 생성해주는 편의 팩토리 메서드
     * @param gameType "focus", "memory", "word", "picture", "flag", "change"
     * @param onSelectCallback 0: 쉬움, 1: 보통, 2: 어려움 선택 시 콜백
     */
    public static GameDifficultyPanel createFor(String gameType, java.util.function.Consumer<Integer> onSelectCallback) {
        DifficultyContent[] contents;

        switch (gameType.toLowerCase()) {
            case "focus":
                contents = new DifficultyContent[] {
                        new DifficultyContent("타일 개수 3*3", "30초 | 10개"),
                        new DifficultyContent("타일 개수 4*4", "30초 | 15개"),
                        new DifficultyContent("타일 개수 5*5", "25초 | 20개")
                };
                break;
            case "memory":
                contents = new DifficultyContent[] {
                        new DifficultyContent("목록 물품 3개", "진열대 7개"),
                        new DifficultyContent("목록 물품 4개", "진열대 10개"),
                        new DifficultyContent("목록 물품 5개", "진열대 12개")
                };
                break;
            case "word":
                contents = new DifficultyContent[] {
                        new DifficultyContent("사물 & 동물", "단어 맞추기"),
                        new DifficultyContent("사자성어", "한자 성어 퀴즈"),
                        new DifficultyContent("긴 속담", "속담 완성하기")
                };
                break;
            case "picture":
                contents = new DifficultyContent[] {
                        new DifficultyContent("그림 카드 짝", "6짝"),
                        new DifficultyContent("그림 카드 짝", "8짝"),
                        new DifficultyContent("그림 카드 짝", "10짝")
                };
                break;
            case "flag":
                contents = new DifficultyContent[] {
                        new DifficultyContent("느린 박자", "단순한 명령"),
                        new DifficultyContent("조금 빠른 박자", "복잡한 명령"),
                        new DifficultyContent("매우 빠른 박자", "복잡한 명령")
                };
                break;
            case "change":
                contents = new DifficultyContent[] {
                        new DifficultyContent("쉬운 계산 문제", "기본 동전/지폐"),
                        new DifficultyContent("다양한 지폐", "동전 사용"),
                        new DifficultyContent("거스름돈", "5만원권 추가")
                };
                break;
            default:
                throw new IllegalArgumentException("지원하지 않는 게임 타입입니다: " + gameType);
        }

        return new GameDifficultyPanel(contents, onSelectCallback);
    }

    private JComponent buildCard(String label, Color color, DifficultyContent content, ActionListener clickListener) {
        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(color, Color.BLACK, 2, ThemeManager.ARC_MID);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(200, 250));

        JLabel topText = new JLabel(label, SwingConstants.CENTER);
        topText.setFont(new Font(ThemeManager.FONT_NAME, Font.BOLD, 32));
        topText.setForeground(ThemeManager.TEXT_DARK);
        topText.setPreferredSize(new Dimension(100, 90));

        JPanel divider = new JPanel();
        divider.setOpaque(true);
        divider.setBackground(Color.BLACK);
        divider.setPreferredSize(new Dimension(100, 2));

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(topText, BorderLayout.CENTER);
        topWrap.add(divider, BorderLayout.SOUTH);

        JLabel mainTextLabel = new JLabel("<html><center><span style='font-size:22px;'><b>"
                + content.getMainText() + "</b></span></center></html>", SwingConstants.CENTER);
        mainTextLabel.setFont(new Font(ThemeManager.FONT_NAME, Font.PLAIN, 20));
        mainTextLabel.setForeground(ThemeManager.TEXT_DARK);

        JLabel subTextLabel = new JLabel("<html><center>" + content.getSubText() + "</center></html>", SwingConstants.CENTER);
        subTextLabel.setFont(new Font(ThemeManager.FONT_NAME, Font.BOLD, 18));
        subTextLabel.setForeground(ThemeManager.TEXT_DARK);

        mainTextLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subTextLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(mainTextLabel);
        textStack.add(Box.createVerticalStrut(10));
        textStack.add(subTextLabel);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(textStack);

        card.add(topWrap, BorderLayout.NORTH);
        card.add(centerWrap, BorderLayout.CENTER);

        JButton wrapperBtn = new JButton();
        wrapperBtn.setLayout(new BorderLayout());
        wrapperBtn.add(card, BorderLayout.CENTER);
        wrapperBtn.setBorder(BorderFactory.createEmptyBorder());
        wrapperBtn.setContentAreaFilled(false);
        wrapperBtn.setOpaque(false);
        wrapperBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 마우스 올렸을 때 카드 배경색을 직접 어둡게 바꿔줌
        wrapperBtn.getModel().addChangeListener(e -> {
            boolean hover = wrapperBtn.getModel().isRollover();
            card.setBg(hover ? color.darker() : color);
        });

        wrapperBtn.addActionListener(clickListener);

        return wrapperBtn;
    }
}