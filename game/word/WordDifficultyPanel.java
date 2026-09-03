package game.word;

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

import model.Difficulty;
import view.ThemeManager;

public class WordDifficultyPanel extends JPanel {

    public interface DifficultySelectionListener {
        void onDifficultySelected(Difficulty difficulty);
    }

    private DifficultySelectionListener listener;
    private ThemeManager.RoundedPanel innerPanel;
    private JLabel titleLabel;
    private JPanel cardRow;

    // 반응형 크기 조절 배열 (상세 텍스트는 최대 3줄이므로 2차원 배열 사용)
    private JLabel[] topTexts = new JLabel[3];
    private JLabel[][] detailTexts = new JLabel[3][3];
    private int cardIndex = 0;

    // 상세 내용을 배열로 받도록 레코드 수정
    private record DifficultyOption(
            String label,
            String[] details,
            Color color,
            Difficulty key) {
    }

    public WordDifficultyPanel(DifficultySelectionListener listener) {
        this.listener = listener;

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

        // 이모지 대신 문제 구성 내용으로 변경 (총 10문제 세팅)
        DifficultyOption[] options = {
                new DifficultyOption("쉬  움", new String[]{"사물/동물 (8)", "속담 (2)"}, ThemeManager.DF_GREEN, Difficulty.EASY),
                new DifficultyOption("보  통", new String[]{"사물/동물 (4)", "속담 (4)", "사자성어 (2)"}, ThemeManager.DF_YELLOW, Difficulty.NORMAL),
                new DifficultyOption("어 려 움", new String[]{"속담 (4)", "사자성어 (6)"}, ThemeManager.DF_RED, Difficulty.HARD)
        };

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

        topTexts[cardIndex] = topText;

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(topText, BorderLayout.CENTER);
        topWrap.add(divider, BorderLayout.SOUTH);

        // 문제 구성 텍스트들을 쌓아올릴 패널
        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));

        for (int i = 0; i < option.details().length; i++) {
            JLabel detailLbl = new JLabel(option.details()[i], SwingConstants.CENTER);
            detailLbl.setFont(ThemeManager.bodyFont(28));
            detailLbl.setForeground(ThemeManager.TEXT_DARK);
            detailLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            detailTexts[cardIndex][i] = detailLbl; // 리사이즈를 위한 배열 저장
            
            textStack.add(detailLbl);
            if (i < option.details().length - 1) {
                textStack.add(Box.createVerticalStrut(40)); // 줄 사이 간격
            }
        }
        cardIndex++;

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(0, 0, 90, 0));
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
            listener.onDifficultySelected(option.key());
        });

        return wrapperBtn;
    }

    private void resizeComponents() {
        double scale = Math.min(getWidth() / 900.0, getHeight() / 600.0);
        if (scale < 0.7) scale = 0.7;

        titleLabel.setFont(ThemeManager.titleFont((int)(34 * scale)));
        innerPanel.setBorder(BorderFactory.createEmptyBorder((int)(50 * scale), (int)(60 * scale), (int)(60 * scale), (int)(60 * scale)));

        for (int i = 0; i < 3; i++) {
            if (topTexts[i] != null) {
                topTexts[i].setFont(ThemeManager.titleFont((int)(56 * scale)));
                topTexts[i].setPreferredSize(new Dimension((int)(100 * scale), (int)(90 * scale)));
                
                // 상세 텍스트(배열)들도 크기에 맞춰 일괄 리사이즈
                for (int j = 0; j < 3; j++) {
                    if (detailTexts[i][j] != null) {
                        detailTexts[i][j].setFont(ThemeManager.bodyFont((int)(28 * scale)));
                    }
                }
            }
        }
        revalidate();
        repaint();
    }
}