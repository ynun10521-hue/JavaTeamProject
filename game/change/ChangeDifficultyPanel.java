package game.change;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import view.ThemeManager;

public class ChangeDifficultyPanel extends JPanel {

    private ChangeGamePanel game;

    private ThemeManager.RoundedPanel innerPanel;
    private JLabel titleLabel;
    private JPanel cardRow;

    // 반응형으로 크기를 바꿀 카드 내부 글자
    private JLabel[] topTexts = new JLabel[3];
    private JLabel[] bottomTexts = new JLabel[3];
    private JLabel[] infoTexts = new JLabel[3];
    private JLabel[] unitTexts = new JLabel[3];

    private int cardIndex = 0;

    // 난이도별 정보를 한 곳에 묶어서 관리
    private record DifficultyOption(
            String label,
            String moneyInfo,
            String RangeInfo,
            String unitInfo,
            Color color,
            String key) {
    }

    public ChangeDifficultyPanel(ChangeGamePanel game) {

        this.game = game;

        // 바깥 배경
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // 내부 패널
        innerPanel = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG,
                ThemeManager.DARK_BG,
                3,
                ThemeManager.ARC_LARGE
        );

        innerPanel.setLayout(new BorderLayout(0, 40));
        innerPanel.setBorder(BorderFactory.createEmptyBorder(50, 60, 60, 60));

        // 제목
        titleLabel = new JLabel("난이도를 선택하세요!", SwingConstants.CENTER);
        titleLabel.setFont(ThemeManager.titleFont(34));
        titleLabel.setForeground(ThemeManager.TEXT_DARK);

        // 난이도 정보
        DifficultyOption[] options = {
                new DifficultyOption(
                        "쉬  움",
                        "금액 범위: 1만원 내",
                        "사용 화폐: 2종류",
                        "계산 단위: 1,000원",
                        ThemeManager.DF_GREEN, "EASY"),

                new DifficultyOption(
                        "보  통",
                        "금액 범위: 5만원 내",
                        "사용 화폐: 5종류",
                        "계산 단위: 100원",
                        ThemeManager.DF_YELLOW, "NORMAL"),

                new DifficultyOption(
                        "어 려 움",
                        "금액 범위: 10만원 내",
                        "사용 화폐: 8종류",
                        "계산 단위: 10원",
                        ThemeManager.DF_RED, "HARD")
        };

        // 카드 3개
        cardRow = new JPanel(new GridLayout(1, 3, 24, 0));
        cardRow.setOpaque(false);

        for (DifficultyOption option : options) {
            cardRow.add(buildCard(option));
        }

        innerPanel.add(titleLabel, BorderLayout.NORTH);
        innerPanel.add(cardRow, BorderLayout.CENTER);

        add(innerPanel, BorderLayout.CENTER);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                resizeComponents();
            }
        });
    }

    private void resizeComponents() {

        double scale = game.getScale(getWidth(), getHeight());

        if (scale < 0.7) scale = 0.7;

        titleLabel.setFont(ThemeManager.titleFont((int)(34 * scale)));

        innerPanel.setBorder(BorderFactory.createEmptyBorder(
                        (int)(50 * scale),
                        (int)(60 * scale),
                        (int)(60 * scale),
                        (int)(60 * scale)
                )
        );

        for (int i = 0; i < 3; i++) {
            topTexts[i].setFont(ThemeManager.titleFont((int)(56 * scale)));
            bottomTexts[i].setFont(ThemeManager.bodyFont((int)(24 * scale)));
            infoTexts[i].setFont(ThemeManager.bodyFont((int)(24 * scale)));
            topTexts[i].setPreferredSize(new Dimension((int)(100 * scale), (int)(90 * scale)));
            unitTexts[i].setFont(ThemeManager.bodyFont((int)(24 * scale)));
        }

        revalidate();
        repaint();
    }

    private JComponent buildCard(DifficultyOption option) {

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(option.color(), Color.BLACK, 2, ThemeManager.ARC_MID);

        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(200, 250));

        // 난이도 이름
        JLabel topText = new JLabel(option.label(), SwingConstants.CENTER);

        topText.setFont(ThemeManager.titleFont(56));
        topText.setForeground(ThemeManager.TEXT_DARK);
        topText.setPreferredSize(new Dimension(100, 90));

        // 구분선
        JPanel divider = new JPanel();
        divider.setOpaque(true);
        divider.setBackground(Color.BLACK);
        divider.setPreferredSize(new Dimension(100, 2));

        // 사용 화폐
        JLabel bottomText = new JLabel(option.moneyInfo(), SwingConstants.CENTER);
        bottomText.setFont(ThemeManager.bodyFont(24));
        bottomText.setForeground(ThemeManager.TEXT_DARK);

        // 최소 단위
        JLabel infoText = new JLabel(option.RangeInfo(), SwingConstants.CENTER);
        infoText.setFont(ThemeManager.bodyFont(24));
        infoText.setForeground(ThemeManager.TEXT_DARK);

        //계산 단위
        JLabel unitText = new JLabel(option.unitInfo(), SwingConstants.CENTER);
        unitText.setFont(ThemeManager.bodyFont(24));
        unitText.setForeground(ThemeManager.TEXT_DARK);
        unitText.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 반응형 처리를 위해 저장
        topTexts[cardIndex] = topText;
        bottomTexts[cardIndex] = bottomText;
        infoTexts[cardIndex] = infoText;
        unitTexts[cardIndex] = unitText;

        cardIndex++;

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(topText, BorderLayout.CENTER);
        topWrap.add(divider, BorderLayout.SOUTH);

        bottomText.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(Box.createVerticalGlue());
        textStack.add(bottomText);
        textStack.add(Box.createVerticalStrut(50));
        textStack.add(infoText);
        textStack.add(Box.createVerticalStrut(50));
        textStack.add(unitText);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(0, 0, 100, 0));
        centerWrap.add(textStack);

        card.add(topWrap, BorderLayout.NORTH);
        card.add(centerWrap, BorderLayout.CENTER);

        // 카드 전체를 버튼처럼 사용
        JButton wrapperBtn = new JButton();
        wrapperBtn.setLayout(new BorderLayout());
        wrapperBtn.add(card,BorderLayout.CENTER);
        wrapperBtn.setBorder(BorderFactory.createEmptyBorder());
        wrapperBtn.setContentAreaFilled(false);
        wrapperBtn.setFocusPainted(false);
        wrapperBtn.setOpaque(false);
        wrapperBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 마우스 올렸을 때 카드 배경색을 직접 어둡게 바꿔줌
        wrapperBtn.getModel().addChangeListener(e -> {
            boolean hover = wrapperBtn.getModel().isRollover();
            card.setBg(hover ? option.color().darker() : option.color());
        });

        wrapperBtn.addActionListener(e -> {
            game.setDifficulty(option.key());
            game.startCashScreen();
        });

        return wrapperBtn;
    }
}