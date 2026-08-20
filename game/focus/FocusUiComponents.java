package game.focus;

import javax.swing.*;
import java.awt.*;
import view.ThemeManager;

/**
 * 집중 타겟 화면들(Intro/Difficulty/Play/Result)이 공통으로 쓰는
 * 색상 팔레트 + 둥근 UI 부품 모음. 인스턴스를 만들 필요 없이
 * 상수/중첩 클래스만 꺼내 쓰는 용도라 생성자는 막아둠.
 *
 * 색상 값 자체는 더 이상 여기서 직접 정의하지 않고 view.ThemeManager를 그대로 가져다 씀
 * (팀 전체 색상이 바뀌면 ThemeManager 한 곳만 고치면 여기도 자동으로 따라감).
 */
public class FocusUiComponents {

    private FocusUiComponents() {
    }

    // ===== 팀 확정 디자인 컬러 팔레트 (ThemeManager 참조) =====
    static final Color COLOR_MAIN = ThemeManager.MAIN_GREEN;
    static final Color COLOR_MAIN_DARK = ThemeManager.MAIN_GREEN_DARK;
    static final Color COLOR_BG = ThemeManager.CREAM_BG;
    static final Color COLOR_CARD = ThemeManager.DARK_BG;
    static final Color COLOR_BORDER = ThemeManager.LINE_GRAY;
    static final Color COLOR_TEXT = ThemeManager.TEXT_DARK;
    static final Color COLOR_WARN = ThemeManager.DF_RED;        // 오답 이펙트 = 어려움 색이랑 동일 톤
    static final Color COLOR_CORRECT = ThemeManager.DF_GREEN;   // 정답 이펙트 = 쉬움 색이랑 동일 톤
    static final Color COLOR_OUTER_BG = ThemeManager.DARK_BG;   // 카드 바깥쪽(창) 배경

    // ===== 난이도 컬러 =====
    static final Color DIFF_EASY = ThemeManager.DF_GREEN;
    static final Color DIFF_NORMAL = ThemeManager.DF_YELLOW;
    static final Color DIFF_HARD = ThemeManager.DF_RED;

    static final int ARC_LARGE = 40;
    static final int ARC_MID = 22;
    static final int ARC_SMALL = 14;

    /** ThemeManager.RoundedPanel 그대로 사용 (이름만 유지해서 다른 파일들 안 건드리게 함) */
    static class RoundedPanel extends ThemeManager.RoundedPanel {
        RoundedPanel(Color bg, Color borderColor, int borderWidth, int arc) {
            super(bg, borderColor, borderWidth, arc);
        }
    }

    /** ThemeManager.RoundedLabel 그대로 사용 */
    static class RoundedLabel extends ThemeManager.RoundedLabel {
        RoundedLabel(String text, Color bg, int arc) {
            super(text, bg, arc);
        }
    }

    /** ThemeManager.RoundedButton 그대로 사용 */
    static class RoundedButton extends ThemeManager.RoundedButton {
        RoundedButton(String text, Color bg, Color fg) {
            super(text, bg, fg);
        }
    }

    /** 게임판의 둥근 타일 버튼 (집중 타겟 전용이라 여긴 그대로 둠) */
    static class RoundedTileButton extends JButton {
        RoundedTileButton() {
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            setBackground(COLOR_CARD);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC_SMALL, ARC_SMALL);
            g2.setColor(COLOR_BORDER);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, ARC_SMALL, ARC_SMALL);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** 점수/신기록을 함께 그리는 막대그래프 (얇은 막대 + 공통 축선 + 연결선) */
    static class ScoreRecordChart extends JPanel {
        private int scoreVal = 0;
        private int recordVal = 0;
        private int maxVal = 1;
        private Color barColor = COLOR_MAIN;

        private static final int LABEL_COL_WIDTH = 130;
        private static final int NUMBER_COL_WIDTH = 90;
        private static final int BAR_HEIGHT = 34;
        private static final int BAR_ARC = 8;

        ScoreRecordChart() {
            setOpaque(false);
        }

        void setValues(int score, int record, int max, Color color) {
            this.scoreVal = score;
            this.recordVal = record;
            this.maxVal = Math.max(1, max);
            this.barColor = color;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(620, 220);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int chartStartX = LABEL_COL_WIDTH;
            int chartMaxWidth = w - LABEL_COL_WIDTH - NUMBER_COL_WIDTH - 20;
            int axisX = chartStartX + chartMaxWidth;

            int row1Y = (int) (h * 0.28);
            int row2Y = (int) (h * 0.72);

            g2.setFont(new Font("맑은 고딕", Font.BOLD, 30));
            g2.setColor(COLOR_TEXT);
            drawLabel(g2, "점수", 0, row1Y);
            drawLabel(g2, "신기록", 0, row2Y);

            drawBarRow(g2, scoreVal, chartStartX, row1Y, chartMaxWidth, axisX);
            drawBarRow(g2, recordVal, chartStartX, row2Y, chartMaxWidth, axisX);

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Color.BLACK);
            g2.drawLine(axisX, row1Y, axisX, row2Y);

            g2.dispose();
        }

        private void drawLabel(Graphics2D g2, String text, int x, int centerY) {
            FontMetrics fm = g2.getFontMetrics();
            int textY = centerY + fm.getAscent() / 2 - 2;
            g2.drawString(text, x, textY);
        }

        private void drawBarRow(Graphics2D g2, int value, int startX, int centerY, int maxWidth, int axisX) {
            double ratio = Math.max(0, Math.min(1.0, value / (double) maxVal));
            int barW = Math.max(4, (int) (maxWidth * ratio));
            int barY = centerY - BAR_HEIGHT / 2;

            g2.setColor(barColor);
            g2.fillRoundRect(startX, barY, barW, BAR_HEIGHT, BAR_ARC, BAR_ARC);
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Color.BLACK);
            g2.drawRoundRect(startX, barY, barW, BAR_HEIGHT, BAR_ARC, BAR_ARC);

            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(startX + barW, centerY, axisX, centerY);

            g2.setFont(new Font("맑은 고딕", Font.BOLD, 30));
            g2.setColor(COLOR_TEXT);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(String.valueOf(value), axisX + 14, centerY + fm.getAscent() / 2 - 2);
        }
    }
}
 