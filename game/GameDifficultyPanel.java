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
    private static final String[] LABELS = {"쉬  움", "보  통", "어 려 움"};
    private static final Color[] COLORS = {
            ThemeManager.DF_GREEN,
            ThemeManager.DF_YELLOW,
            ThemeManager.DF_RED
    };

    // 화면 비율에 따른 반응형 조정을 위한 컴포넌트 배열
    private final JLabel titleLabel;
    private final JLabel[] topTexts = new JLabel[3];
    private final JLabel[] mainTexts = new JLabel[3];
    private final JLabel[] subTexts = new JLabel[3];
    private final JPanel innerPanel;

    /**
     * @param contents [쉬움용 컨텐츠, 보통용 컨텐츠, 어려움용 컨텐츠] 총 3개 배열
     */
    public GameDifficultyPanel(DifficultyContent[] contents, java.util.function.Consumer<Integer> onSelectCallback) {
        setLayout(new BorderLayout());
        setOpaque(false);

        innerPanel = new JPanel(new BorderLayout(0, 40));
        innerPanel.setOpaque(false);
        innerPanel.setBorder(BorderFactory.createEmptyBorder(50, 60, 60, 60));

        titleLabel = new JLabel(DEFAULT_TITLE, SwingConstants.CENTER);
        titleLabel.setFont(ThemeManager.titleFont(34));
        titleLabel.setForeground(ThemeManager.TEXT_DARK);

        JPanel cardRow = new JPanel(new GridLayout(1, 3, 24, 0));
        cardRow.setOpaque(false);

        for (int i = 0; i < 3; i++) {
            final int index = i;
            DifficultyContent content = contents[i];
            cardRow.add(buildCard(LABELS[i], COLORS[i], content, e -> onSelectCallback.accept(index), i));
        }

        innerPanel.add(titleLabel, BorderLayout.NORTH);
        innerPanel.add(cardRow, BorderLayout.CENTER);
        add(innerPanel, BorderLayout.CENTER);

        // 컴포넌트 크기 변경 감지 리스너 추가 (반응형 대응)
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                resizeComponents();
            }
        });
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

    private JComponent buildCard(String label, Color color, DifficultyContent content, ActionListener clickListener, int index) {
        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(color, Color.BLACK, 2, ThemeManager.ARC_MID);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(200, 250));

        // 난이도 이름 (다른 분 코드의 56 사이즈와 타이틀 폰트 적용)
        JLabel topText = new JLabel(label, SwingConstants.CENTER);
        topText.setFont(ThemeManager.titleFont(56));
        topText.setForeground(ThemeManager.TEXT_DARK);
        topText.setPreferredSize(new Dimension(100, 90));

        // 구분선
        JPanel divider = new JPanel();
        divider.setOpaque(true);
        divider.setBackground(Color.BLACK);
        divider.setPreferredSize(new Dimension(100, 2));

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(topText, BorderLayout.CENTER);
        topWrap.add(divider, BorderLayout.SOUTH);

        // 메인 텍스트 및 서브 텍스트 (다른 분 코드의 bodyFont 24 사이즈 적용)
        JLabel mainTextLabel = new JLabel(content.getMainText(), SwingConstants.CENTER);
        mainTextLabel.setFont(ThemeManager.bodyFont(24));
        mainTextLabel.setForeground(ThemeManager.TEXT_DARK);
        mainTextLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTextLabel = new JLabel(content.getSubText(), SwingConstants.CENTER);
        subTextLabel.setFont(ThemeManager.bodyFont(24));
        subTextLabel.setForeground(ThemeManager.TEXT_DARK);
        subTextLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 반응형 조정을 위해 레퍼런스 저장
        topTexts[index] = topText;
        mainTexts[index] = mainTextLabel;
        subTexts[index] = subTextLabel;

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(mainTextLabel);
        textStack.add(Box.createVerticalStrut(20)); // 간격 조정
        textStack.add(subTextLabel);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));
        centerWrap.add(textStack);

        card.add(topWrap, BorderLayout.NORTH);
        card.add(centerWrap, BorderLayout.CENTER);

        JButton wrapperBtn = new JButton();
        wrapperBtn.setLayout(new BorderLayout());
        wrapperBtn.add(card, BorderLayout.CENTER);
        wrapperBtn.setBorder(BorderFactory.createEmptyBorder());
        wrapperBtn.setContentAreaFilled(false);
        wrapperBtn.setFocusPainted(false);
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

    /**
     * 화면 비율에 따른 크기 조정 (다른 분 코드의 resizeComponents 구조 반영)
     */
    private void resizeComponents() {
        // 패널 크기 기반 스케일 계산 (기준 크기 가령 800x600 혹은 현재 크기 대비 비율 연동)
        double scale = Math.min((double) getWidth() / 800, (double) getHeight() / 600);
        if (Double.isNaN(scale) || scale <= 0) scale = 1.0;

        // 제목 폰트 크기 조절
        titleLabel.setFont(ThemeManager.titleFont((int)(34 * scale)));

        // 내부 여백 조절
        innerPanel.setBorder(BorderFactory.createEmptyBorder(
                (int)(50 * scale), (int)(60 * scale), (int)(60 * scale), (int)(60 * scale)
        ));

        // 난이도 카드 내부 글자 및 컴포넌트 크기 조절
        for (int i = 0; i < 3; i++) {
            if (topTexts[i] != null && mainTexts[i] != null && subTexts[i] != null) {
                topTexts[i].setFont(ThemeManager.titleFont((int)(56 * scale)));
                mainTexts[i].setFont(ThemeManager.bodyFont((int)(24 * scale)));
                subTexts[i].setFont(ThemeManager.bodyFont((int)(24 * scale)));
                topTexts[i].setPreferredSize(new Dimension((int)(100 * scale), (int)(90 * scale)));
            }
        }

        revalidate();
        repaint();
    }
}