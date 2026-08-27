package game.picture;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import view.MainFrame;
import view.ThemeManager;

public class PictureDifficultyPanel extends JPanel {
    private MainFrame mainFrame;

    public PictureDifficultyPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        // 바깥배경생성
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 전체를 크림색 둥근 카드로 감쌈
        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        // 제 게임 FocusDifficultyPanel과 동일하게: 세로 간격 40, 안쪽 여백 50/60/60/60
        card.setLayout(new BorderLayout(0, 40));
        card.setBorder(BorderFactory.createEmptyBorder(50, 60, 60, 60));

        // 1. 상단 타이틀 영역
        JLabel titleLabel = new JLabel("난이도를 선택하세요!", SwingConstants.CENTER);
        titleLabel.setFont(ThemeManager.titleFont(34));
        titleLabel.setForeground(ThemeManager.TEXT_DARK);
        card.add(titleLabel, BorderLayout.NORTH);

        // 2. 중앙 난이도 카드 버튼 3개 배치 영역
        JPanel centerPanel = new JPanel(new GridLayout(1, 3, 24, 0));
        centerPanel.setOpaque(false);

        // 쉬움, 보통, 어려움 버튼 생성
        centerPanel.add(createDifficultyCard("쉬움", "6짝", ThemeManager.DF_GREEN, "EASY"));
        centerPanel.add(createDifficultyCard("보통", "8짝", ThemeManager.DF_YELLOW, "NORMAL"));
        centerPanel.add(createDifficultyCard("어려움", "10짝", ThemeManager.DF_RED, "HARD"));

        card.add(centerPanel, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }

    private JComponent createDifficultyCard(String title, String count, Color bgColor, String difficultyCode) {
        ThemeManager.RoundedPanel cardPanel = new ThemeManager.RoundedPanel(bgColor, Color.BLACK, 2, ThemeManager.ARC_MID);
        cardPanel.setLayout(new BorderLayout());
        cardPanel.setPreferredSize(new Dimension(200, 250));

        // 위쪽: 난이도 이름 (쉬움/보통/어려움)
        JLabel topText = new JLabel(title, SwingConstants.CENTER);
        topText.setFont(ThemeManager.titleFont(32));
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

        // 아래쪽: 그림 카드 짝 수 + 큰 숫자 강조
        JLabel bottomText = new JLabel("<html><center>그림 카드 짝 수<br><span style='font-size:40px;'><b>"
                + count + "</b></span></center></html>", SwingConstants.CENTER);
        bottomText.setFont(ThemeManager.bodyFont(30));
        bottomText.setForeground(ThemeManager.TEXT_DARK);
        bottomText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(bottomText);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(textStack);

        cardPanel.add(topWrap, BorderLayout.NORTH);
        cardPanel.add(centerWrap, BorderLayout.CENTER);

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
            cardPanel.setBg(hover ? bgColor.darker() : bgColor);
        });

        // 버튼 클릭 시 동작: 선택된 난이도 정보를 가지고 게임 화면으로 전환
        wrapperBtn.addActionListener(e -> {
            // MainFrame의 메서드를 호출해서 난이도를 넘기고 화면 전환
            mainFrame.startPictureGame(difficultyCode);
        });

        return wrapperBtn;
    }
}