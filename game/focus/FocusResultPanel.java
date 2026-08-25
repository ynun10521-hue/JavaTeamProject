package game.focus;

import javax.swing.*;
import java.awt.*;

import static game.focus.FocusUiComponents.*;

// G1-03. 결과 화면 (난이도 배지 + 점수/신기록 막대그래프)
public class FocusResultPanel extends JPanel {

    RoundedLabel resultDifficultyBadge;
    ScoreRecordChart resultChart;

    public FocusResultPanel(FocusPanel controller) {
        setLayout(new BorderLayout());
        setBackground(COLOR_OUTER_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        RoundedPanel card = new RoundedPanel(COLOR_BG, COLOR_CARD, 3, ARC_LARGE);
        card.setLayout(new BorderLayout(0, 40));
        card.setBorder(BorderFactory.createEmptyBorder(60, 70, 60, 70));

        resultDifficultyBadge = new RoundedLabel("난이도 보통", DIFF_NORMAL, ARC_MID);
        resultDifficultyBadge.setFont(new Font("맑은 고딕", Font.BOLD, 34));
        resultDifficultyBadge.setForeground(COLOR_TEXT);
        resultDifficultyBadge.setPreferredSize(new Dimension(420, 90));

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        badgeWrap.setOpaque(false);
        badgeWrap.add(resultDifficultyBadge);

        resultChart = new ScoreRecordChart();

        JPanel chartWrap = new JPanel(new BorderLayout());
        chartWrap.setOpaque(false);
        chartWrap.setBorder(BorderFactory.createEmptyBorder(50, 10, 20, 10));
        chartWrap.add(resultChart, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(badgeWrap, BorderLayout.NORTH);
        center.add(chartWrap, BorderLayout.CENTER);

        RoundedButton retryBtn = new RoundedButton("다시하기", COLOR_MAIN, Color.WHITE);
        retryBtn.addActionListener(e -> controller.onRestartClicked());

        RoundedButton otherGameBtn = new RoundedButton("다른 게임", COLOR_MAIN, Color.WHITE);
        otherGameBtn.addActionListener(e -> controller.onOtherGameClicked());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        bottom.setOpaque(false);
        bottom.add(retryBtn);
        bottom.add(otherGameBtn);

        card.add(center, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }
}