package game.focus;
 
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
 
/**
 * 집중 타겟 화면들(Intro/Difficulty/Play/Result)이 공통으로 쓰는
 * 색상 팔레트 + 둥근 UI 부품 모음. 인스턴스를 만들 필요 없이
 * 상수/중첩 클래스만 꺼내 쓰는 용도라 생성자는 막아둠.
 */
public class FocusUiComponents {
 
    private FocusUiComponents() {
    }
 
    // ===== 팀 확정 디자인 컬러 팔레트 =====
    static final Color COLOR_MAIN = new Color(46, 117, 89);       // 메인 진한 녹색 #2E7559
    static final Color COLOR_MAIN_DARK = COLOR_MAIN.darker();
    static final Color COLOR_BG = new Color(250, 248, 242);        // 연한 베이지(크림) #FAF8F2
    static final Color COLOR_CARD = new Color(235, 230, 220);      // 진한 베이지(타일 기본) #EBE6DC
    static final Color COLOR_BORDER = new Color(219, 219, 219);    // 선 회색 #DBDBDB
    static final Color COLOR_TEXT = new Color(0x2b, 0x2b, 0x28);
    static final Color COLOR_WARN = new Color(234, 176, 176);      // 오답 이펙트(분홍) #EAB0B0
    static final Color COLOR_CORRECT = new Color(192, 227, 189);   // 정답 이펙트(연두) #C0E3BD
    static final Color COLOR_OUTER_BG = new Color(230, 228, 222);  // 카드 바깥쪽(창) 배경
 
    // ===== 난이도 컬러 =====
    static final Color DIFF_EASY = new Color(192, 227, 189);
    static final Color DIFF_NORMAL = new Color(249, 227, 179);
    static final Color DIFF_HARD = new Color(234, 176, 176);
 
    static final int ARC_LARGE = 40;
    static final int ARC_MID = 22;
    static final int ARC_SMALL = 14;
 
    /** 둥근 배경 + 테두리 패널 (전체 화면을 감싸는 큰 카드용) */
    static class RoundedPanel extends JPanel {
        private final Color bg;
        private final Color borderColor;
        private final int borderWidth;
        private final int arc;
 
        RoundedPanel(Color bg, Color borderColor, int borderWidth, int arc) {
            this.bg = bg;
            this.borderColor = borderColor;
            this.borderWidth = borderWidth;
            this.arc = arc;
            setOpaque(false);
        }
 
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, arc, arc));
            if (borderColor != null && borderWidth > 0) {
                g2.setStroke(new BasicStroke(borderWidth));
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Double(borderWidth / 2.0, borderWidth / 2.0,
                        w - borderWidth, h - borderWidth, arc, arc));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
 
    /** 둥근 배지/박스 라벨 (배경색을 나중에 바꿀 수 있음) */
    static class RoundedLabel extends JLabel {
        private Color bg;
        private final int arc;
 
        RoundedLabel(String text, Color bg, int arc) {
            super(text, SwingConstants.CENTER);
            this.bg = bg;
            this.arc = arc;
            setOpaque(false);
        }
 
        void setBg(Color c) {
            this.bg = c;
            repaint();
        }
 
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }
 
    /** 둥근 버튼 (게임시작/다시하기/다른게임 등) */
    static class RoundedButton extends JButton {
        RoundedButton(String text, Color bg, Color fg) {
            super(text);
            setFont(new Font("맑은 고딕", Font.BOLD, 20));
            setForeground(fg);
            setBackground(bg);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorder(BorderFactory.createEmptyBorder(14, 34, 14, 34));
        }
 
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC_MID, ARC_MID);
            g2.dispose();
            super.paintComponent(g);
        }
    }
 
    /** 게임판의 둥근 타일 버튼 */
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
