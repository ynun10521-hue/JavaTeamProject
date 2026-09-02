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
    private ThemeManager.RoundedPanel innerPanel;
    private JLabel titleLabel;
    private JPanel cardRow;

    // 반응형 크기 조절을 위한 배열 선언
    private JLabel[] topTexts = new JLabel[3];
    private JLabel[] bottomTexts = new JLabel[3];
    private int cardIndex = 0;

    private record DifficultyOption(
            String label,
            String count,
            Color color,
            String key) {
    }

    public PictureDifficultyPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        innerPanel = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        innerPanel.setLayout(new BorderLayout(0, 40));
        innerPanel.setBorder(BorderFactory.createEmptyBorder(50, 60, 60, 60));

        titleLabel = new JLabel("난이도를 선택하세요!", SwingConstants.CENTER);
        titleLabel.setFont(ThemeManager.titleFont(34));
        titleLabel.setForeground(ThemeManager.TEXT_DARK);

        DifficultyOption[] options = {
                new DifficultyOption("쉬  움", "6짝", ThemeManager.DF_GREEN, "EASY"),
                new DifficultyOption("보  통", "8짝", ThemeManager.DF_YELLOW, "NORMAL"),
                new DifficultyOption("어 려 움", "10짝", ThemeManager.DF_RED, "HARD")
        };

        cardRow = new JPanel(new GridLayout(1, 3, 24, 0));
        cardRow.setOpaque(false);

        for (DifficultyOption option : options) {
            cardRow.add(buildCard(option)); 
        }

        innerPanel.add(titleLabel, BorderLayout.NORTH);
        innerPanel.add(cardRow, BorderLayout.CENTER);
        add(innerPanel, BorderLayout.CENTER);

        // 창 크기 변경 감지 리스너 추가
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                resizeComponents();
            }
        });
    }

    private JComponent buildCard(DifficultyOption option) {
        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(option.color(), Color.BLACK, 2, ThemeManager.ARC_MID);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(200, 250));

        JLabel topText = new JLabel(option.label(), SwingConstants.CENTER);
        topText.setFont(ThemeManager.titleFont(56)); 
        topText.setForeground(ThemeManager.TEXT_DARK);
        topText.setPreferredSize(new Dimension(100, 90));

        JPanel divider = new JPanel();
        divider.setOpaque(true);
        divider.setBackground(Color.BLACK);
        divider.setPreferredSize(new Dimension(100, 2));

        JLabel bottomText = new JLabel("<html><center>그림 카드 짝 수<br><span style='font-size:55px;'><b>"
                + option.count() + "</b></span></center></html>", SwingConstants.CENTER);
        bottomText.setFont(ThemeManager.bodyFont(40));
        bottomText.setForeground(ThemeManager.TEXT_DARK);
        bottomText.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 배열에 저장
        topTexts[cardIndex] = topText;
        bottomTexts[cardIndex] = bottomText;
        cardIndex++;

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(topText, BorderLayout.CENTER);
        topWrap.add(divider, BorderLayout.SOUTH);

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(bottomText);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(0, 0, 100, 0));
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

        wrapperBtn.getModel().addChangeListener(e -> {
            boolean hover = wrapperBtn.getModel().isRollover();
            card.setBg(hover ? option.color().darker() : option.color());
        });

        wrapperBtn.addActionListener(e -> {
            mainFrame.startPictureGame(option.key());
        });

        return wrapperBtn;
    }

    // 크기 조절 메서드 추가
    private void resizeComponents() {
        double scale = Math.min(getWidth() / 900.0, getHeight() / 600.0);
        if (scale < 0.7) scale = 0.7;

        titleLabel.setFont(ThemeManager.titleFont((int)(34 * scale)));
        innerPanel.setBorder(BorderFactory.createEmptyBorder((int)(50 * scale), (int)(60 * scale), (int)(60 * scale), (int)(60 * scale)));

        for (int i = 0; i < 3; i++) {
            if (topTexts[i] != null) {
                topTexts[i].setFont(ThemeManager.titleFont((int)(56 * scale)));
                topTexts[i].setPreferredSize(new Dimension((int)(100 * scale), (int)(90 * scale)));
                // HTML 태그 내부의 폰트 사이즈는 외부 설정이 먹히지 않아 기본 골격 비율만 유지시킵니다.
            }
        }
        revalidate();
        repaint();
    }
}