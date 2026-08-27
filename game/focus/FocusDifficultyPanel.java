package game.focus;

import javax.swing.*;
import java.awt.*;

import static game.focus.FocusUiComponents.*;

// G1-01. 난이도 선택 화면
public class FocusDifficultyPanel extends JPanel {

    public FocusDifficultyPanel(FocusPanel controller) {
        // 바깥 배경 + 크림색 카드
        setLayout(new BorderLayout());
        setBackground(COLOR_OUTER_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        RoundedPanel card = new RoundedPanel(COLOR_BG, COLOR_CARD, 3, ARC_LARGE);
        card.setLayout(new BorderLayout(0, 40));
        card.setBorder(BorderFactory.createEmptyBorder(50, 60, 60, 60));

        JLabel title = new JLabel("난이도를 선택하세요!", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 34));
        title.setForeground(COLOR_TEXT);

        JPanel cardRow = new JPanel(new GridLayout(1, 3, 24, 0));
        cardRow.setOpaque(false);
        for (FocusPanel.Difficulty d : FocusPanel.Difficulty.values()) {
            cardRow.add(buildCard(controller, d));
        }

        card.add(title, BorderLayout.NORTH);
        card.add(cardRow, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }

    private JComponent buildCard(FocusPanel controller, FocusPanel.Difficulty d) {
        RoundedPanel card = new RoundedPanel(d.color, Color.BLACK, 2, ARC_MID);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(200, 250));

        JLabel topText = new JLabel(d.label, SwingConstants.CENTER);
        topText.setFont(new Font("맑은 고딕", Font.BOLD, 32));
        topText.setForeground(COLOR_TEXT);
        topText.setPreferredSize(new Dimension(100, 90));

        JPanel divider = new JPanel();
        divider.setOpaque(true);
        divider.setBackground(Color.BLACK);
        divider.setPreferredSize(new Dimension(100, 2));

        JLabel bottomText = new JLabel("<html><center>타일개수<br><span style='font-size:40px;'><b>"
                + d.gridSize + " X " + d.gridSize + "</b></span></center></html>", SwingConstants.CENTER);
        bottomText.setFont(new Font("맑은 고딕", Font.PLAIN, 30));
        bottomText.setForeground(COLOR_TEXT);

        JLabel infoText = new JLabel(d.timeLimitSec + "초 | " + d.targetCount + "개", SwingConstants.CENTER);
        infoText.setFont(new Font("맑은 고딕", Font.BOLD, 25));
        infoText.setForeground(COLOR_TEXT);

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(topText, BorderLayout.CENTER);
        topWrap.add(divider, BorderLayout.SOUTH);

        bottomText.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoText.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(bottomText);
        textStack.add(infoText);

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
            card.setBg(hover ? d.color.darker() : d.color);
        });

        wrapperBtn.addActionListener(e -> controller.initGame(d));
        return wrapperBtn;
    }
}