package game.focus;

import javax.swing.*;
import java.awt.*;

import view.ThemeManager;

import static game.focus.FocusUiComponents.*;

// G1-01. 난이도 선택 화면
public class FocusDifficultyPanel extends JPanel {

    private final FocusPanel controller;

    private RoundedPanel card;
    private JLabel titleLabel;

    // 반응형으로 크기를 바꿀 카드 내부 글자
    private JLabel[] topTexts = new JLabel[3];
    private JLabel[] bottomTexts = new JLabel[3];
    private JLabel[] infoTexts = new JLabel[3];

    private int cardIndex = 0;

    public FocusDifficultyPanel(FocusPanel controller) {
        this.controller = controller;

        // 바깥 배경
        setLayout(new BorderLayout());
        setBackground(COLOR_OUTER_BG);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // 내부 패널
        card = new RoundedPanel(COLOR_BG, COLOR_CARD, 3, ARC_LARGE);
        card.setLayout(new BorderLayout(0, 40));
        card.setBorder(BorderFactory.createEmptyBorder(50, 60, 60, 60));

        // 제목
        titleLabel = new JLabel("난이도를 선택하세요!", SwingConstants.CENTER);
        titleLabel.setFont(ThemeManager.titleFont(34));
        titleLabel.setForeground(COLOR_TEXT);

        // 카드 3개
        JPanel cardRow = new JPanel(new GridLayout(1, 3, 24, 0));
        cardRow.setOpaque(false);
        for (FocusPanel.Difficulty d : FocusPanel.Difficulty.values()) {
            cardRow.add(buildCard(d));
        }

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(cardRow, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);

        // 창 크기가 바뀔 때 UI 크기 다시 계산
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                resizeComponents();
            }
        });
    }

    private JComponent buildCard(FocusPanel.Difficulty d) {

        RoundedPanel cardPanel = new RoundedPanel(d.color, Color.BLACK, 2, ARC_MID);
        cardPanel.setLayout(new BorderLayout());
        cardPanel.setPreferredSize(new Dimension(200, 250));

        // 난이도 이름
        JLabel topText = new JLabel(d.label, SwingConstants.CENTER);
        topText.setFont(ThemeManager.titleFont(56));
        topText.setForeground(COLOR_TEXT);
        topText.setPreferredSize(new Dimension(100, 90));

        // 구분선
        JPanel divider = new JPanel();
        divider.setOpaque(true);
        divider.setBackground(Color.BLACK);
        divider.setPreferredSize(new Dimension(100, 2));

        // 타일 개수 텍스트
        JLabel bottomText = new JLabel("타일 개수: " + d.gridSize + " X " + d.gridSize, SwingConstants.CENTER);
        bottomText.setFont(ThemeManager.bodyFont(24));
        bottomText.setForeground(COLOR_TEXT);
        bottomText.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 제한시간/목표개수 텍스트
        JLabel infoText = new JLabel(d.timeLimitSec + "초 | 목표 " + d.targetCount + "개", SwingConstants.CENTER);
        infoText.setFont(ThemeManager.bodyFont(24));
        infoText.setForeground(COLOR_TEXT);
        infoText.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 반응형 처리를 위해 저장
        topTexts[cardIndex] = topText;
        bottomTexts[cardIndex] = bottomText;
        infoTexts[cardIndex] = infoText;

        cardIndex++;

        // 난이도 이름과 구분선을 묶는 영역
        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(topText, BorderLayout.CENTER);
        topWrap.add(divider, BorderLayout.SOUTH);

        // 정보 텍스트를 묶는 영역
        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));

        // 텍스트 사이 간격 조정
        textStack.add(bottomText);
        textStack.add(Box.createVerticalStrut(90));
        textStack.add(infoText);

        // 난이도 패널 중앙 텍스트 영역
        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(0, 0, 100, 0));
        centerWrap.add(textStack);

        cardPanel.add(topWrap, BorderLayout.NORTH);
        cardPanel.add(centerWrap, BorderLayout.CENTER);

        // 카드 전체를 버튼처럼 사용
        JButton wrapperBtn = new JButton();
        wrapperBtn.setLayout(new BorderLayout());
        wrapperBtn.add(cardPanel, BorderLayout.CENTER);
        wrapperBtn.setBorder(BorderFactory.createEmptyBorder());
        wrapperBtn.setContentAreaFilled(false);
        wrapperBtn.setFocusPainted(false);
        wrapperBtn.setOpaque(false);
        wrapperBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 마우스 올렸을 때 카드 배경색을 직접 어둡게 바꿔줌
        wrapperBtn.getModel().addChangeListener(e -> {
            boolean hover = wrapperBtn.getModel().isRollover();
            cardPanel.setBg(hover ? d.color.darker() : d.color);
        });

        // 버튼 클릭 시 동작
        wrapperBtn.addActionListener(e -> controller.initGame(d));

        return wrapperBtn;
    }

    // 화면 비율에 따른 크기 조정
    private void resizeComponents() {

        double scale = controller.getScale(getWidth(), getHeight());

        // 제목
        titleLabel.setFont(ThemeManager.titleFont((int) (34 * scale)));

        // 내부 여백
        card.setBorder(BorderFactory.createEmptyBorder(
                (int) (50 * scale), (int) (60 * scale), (int) (60 * scale), (int) (60 * scale)));

        // 난이도 카드 글자
        for (int i = 0; i < 3; i++) {
            topTexts[i].setFont(ThemeManager.titleFont((int) (56 * scale)));
            bottomTexts[i].setFont(ThemeManager.bodyFont((int) (24 * scale)));
            infoTexts[i].setFont(ThemeManager.bodyFont((int) (24 * scale)));
            topTexts[i].setPreferredSize(new Dimension((int) (100 * scale), (int) (90 * scale)));
        }

        revalidate();
        repaint();
    }
}