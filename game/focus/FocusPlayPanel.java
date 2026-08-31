package game.focus;

import javax.swing.*;
import java.awt.*;

import view.HelpIcon;

import static game.focus.FocusUiComponents.*;

/**
 * G1-02. 게임 플레이 화면.
 * 이 클래스는 화면 뼈대(라벨/격자 패널)만 만들고, 실제 게임 진행 로직
 * (타일 채우기, 정오답 판정, 타이머 등)은 FocusPanel(컨트롤러)이
 * 이 안의 필드(guideLabel, gridPanel 등)를 직접 갱신하는 방식으로 동작함. */
public class FocusPlayPanel extends JPanel {

    JLabel guideLabel;
    JLabel clockLabel;
    JLabel statusLabel;
    JLabel targetImageLabel;
    JPanel gridPanel;

    public FocusPlayPanel(FocusPanel controller) {
        setLayout(new BorderLayout());
        setBackground(COLOR_OUTER_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        RoundedPanel card = new RoundedPanel(COLOR_BG, COLOR_CARD, 3, ARC_LARGE);
        card.setLayout(new BorderLayout(0, 20));
        card.setBorder(BorderFactory.createEmptyBorder(24, 40, 30, 40));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        guideLabel = new JLabel("", SwingConstants.CENTER);
        guideLabel.setFont(new Font("맑은 고딕", Font.BOLD, 26));
        guideLabel.setForeground(COLOR_TEXT);

        // 도움말
        HelpIcon helpIcon = new HelpIcon(
                "- 목표 그림과 같은 그림을 찾아 눌러주세요.<br>"
                + "- 목표가 아닌 그림을 누르면 오답으로 처리됩니다."
        );
        
        // 안내문 + 도움말
        JPanel guideHelpPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        guideHelpPanel.setOpaque(false);
        guideHelpPanel.add(guideLabel);
        guideHelpPanel.add(helpIcon);
        
        clockLabel = new JLabel("남은시간: 30", SwingConstants.RIGHT);
        clockLabel.setFont(new Font("맑은 고딕", Font.BOLD, 26));
        clockLabel.setForeground(COLOR_TEXT);

        statusLabel = new JLabel("", SwingConstants.RIGHT);
        statusLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 15));
        statusLabel.setForeground(COLOR_MAIN_DARK);
        statusLabel.setPreferredSize(new Dimension(260, 20));

        JPanel clockBox = new JPanel(new GridLayout(2, 1));
        clockBox.setOpaque(false);
        clockBox.add(clockLabel);
        clockBox.add(statusLabel);

        // 왼쪽 스페이서를 clockBox의 실제 측정 너비로 맞춰서, 안내문구가 한 줄 안에서도 정중앙에 오게 함
        Dimension clockPref = clockBox.getPreferredSize();
        JPanel leftSpacer = new JPanel();
        leftSpacer.setOpaque(false);
        leftSpacer.setPreferredSize(new Dimension(clockPref.width, 1));

        top.add(guideHelpPanel, BorderLayout.CENTER);
        top.add(clockBox, BorderLayout.EAST);
        top.add(leftSpacer, BorderLayout.WEST);

        targetImageLabel = new JLabel("", SwingConstants.CENTER);
        JPanel targetWrap = new JPanel();
        targetWrap.setOpaque(false);
        targetWrap.add(targetImageLabel);

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(top, BorderLayout.NORTH);
        topWrap.add(targetWrap, BorderLayout.CENTER);

        gridPanel = new JPanel();
        gridPanel.setOpaque(false);

        card.add(topWrap, BorderLayout.NORTH);
        card.add(gridPanel, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }
}