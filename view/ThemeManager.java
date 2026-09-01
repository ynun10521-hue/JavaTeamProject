package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * 앱 전체 공용 디자인 토큰(색상/폰트) + 재사용 가능한 둥근 UI 부품 모음.
 */
public class ThemeManager {

    private ThemeManager() {
    }

    // ===== 색상 =====
    public static final Color MAIN_GREEN = new Color(46, 117, 89);
    public static final Color MAIN_GREEN_DARK = MAIN_GREEN.darker();
    public static final Color CREAM_BG = new Color(250, 248, 242);
    public static final Color DARK_BG = new Color(235, 230, 220);

    public static final Color DF_GREEN = new Color(192, 227, 189);  // 쉬움 / 정답 이펙트
    public static final Color DF_YELLOW = new Color(249, 227, 179); // 보통
    public static final Color DF_RED = new Color(234, 176, 176);    // 어려움 / 오답 이펙트

    public static final Color LINE_GRAY = new Color(219, 219, 219);
    public static final Color TEXT_DARK = new Color(0x2b, 0x2b, 0x28);

    // ===== 모서리 둥근 정도 =====
    public static final int ARC_LARGE = 40; // 화면 전체를 감싸는 큰 카드용
    public static final int ARC_MID = 22;   // 버튼/카드용
    public static final int ARC_SMALL = 14; // 작은 타일용
    public static int CARD_BORDER_WIDTH = 5;

    // ===== 폰트 =====
    public static final String FONT_NAME = "맑은 고딕";

    public static final int SIZE_TITLE = 32;
    public static final int SIZE_SUBTITLE = 22;
    public static final int SIZE_BODY = 18;
    public static final int SIZE_BUTTON = 20;

    public static Font titleFont(int size) {
        return new Font(FONT_NAME, Font.BOLD, size);
    }

    public static Font bodyFont(int size) {
        return new Font(FONT_NAME, Font.PLAIN, size);
    }

    // 버튼 계열 공용 마우스오버 색상 계산 (배경색을 살짝 어둡게)
    private static Color hoverColor(Color base) {
        if (base == null) return null;
        return base.darker();
    }

    // ===================== 공용 둥근 UI 부품 =====================
    public static class RoundedPanel extends JPanel {
        private Color bg;
        private Color borderColor;
        private int borderWidth;
        private int arc;

        public RoundedPanel(Color bg, Color borderColor, int borderWidth, int arc) {
            this.bg = bg;
            this.borderColor = borderColor;
            this.borderWidth = (borderColor == DARK_BG) ? CARD_BORDER_WIDTH : borderWidth;
            this.arc = arc;
            setOpaque(false);
        }

        public void setBg(Color c) {
            this.bg = c;
            repaint();
        }

        public void setBorderColor(Color borderColor){
            this.borderColor = borderColor;
            repaint();
        }

        public void setBorderWidth(int borderWidth){
            this.borderWidth = borderWidth;
            repaint();
        }

        public void setArc(int arc){
            this.arc = arc;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            int w = getWidth();
            int h = getHeight();

            // 테두리가 있을 경우 외곽선 두께만큼 오프셋 및 수치 보정
            if (borderColor != null && borderWidth > 0) {
                double stroke = borderWidth;
                double halfStroke = stroke / 2.0;

                // 내부 배경 채우기 (테두리 내부 영역에 딱 맞게 채움)
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, w, h, arc, arc));
                g2.setStroke(new BasicStroke((float) stroke));
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Double(
                        halfStroke,
                        halfStroke,
                        w - stroke,
                        h - stroke,
                        Math.max(0, arc - stroke),
                        Math.max(0, arc - stroke)
                ));
            } else {
                // 테두리가 없는 단순 배경일 때
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, w, h, arc, arc));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** 둥근 배지/박스 라벨 */
    public static class RoundedLabel extends JLabel {
        private Color bg;
        private final int arc;

        public RoundedLabel(String text, Color bg, int arc) {
            super(text, SwingConstants.CENTER);
            this.bg = bg;
            this.arc = arc;
            setOpaque(false);
        }

        public void setBg(Color c) {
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

    public static class RoundedButton extends JButton {
        public RoundedButton(String text, Color bg, Color fg) {
            super(text);
            setFont(titleFont(SIZE_BUTTON));
            setForeground(fg);
            setBackground(bg);
            setOpaque(false);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setBorder(BorderFactory.createEmptyBorder(14, 34, 14, 34));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = getBackground();
            g2.setColor((isEnabled() && getModel().isRollover()) ? hoverColor(base) : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC_MID, ARC_MID);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 텍스트필드/비밀번호필드를 둥근 배경 위에 얹어서 반환
    public static JLayeredPane wrapFieldRounded(JTextField field, int width, int height, int arc) {
        JLayeredPane layered = new JLayeredPane();
        layered.setPreferredSize(new Dimension(width, height));

        RoundedPanel bg = new RoundedPanel(Color.WHITE, LINE_GRAY, 1, arc);
        bg.setBounds(0, 0, width, height);

        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        field.setBounds(0, 0, width, height);

        layered.add(bg, Integer.valueOf(0));
        layered.add(field, Integer.valueOf(1));

        layered.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w = layered.getWidth();
                int h = layered.getHeight();
                bg.setBounds(0, 0, w, h);
                field.setBounds(0, 0, w, h);
                layered.revalidate();
                layered.repaint();
            }
        });

        return layered;
    }

    // 배경/테두리까지 둥글게 그리는 텍스트 입력창
    public static class RoundedTextField extends JTextField {
        private final int arc;

        public RoundedTextField(int columns, int arc) {
            super(columns);
            this.arc = arc;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            setFont(bodyFont(SIZE_BODY));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEnabled() ? Color.WHITE : DARK_BG);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(LINE_GRAY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
        }
    }

    // 동그란 버튼
    public static class CircleButton extends JButton {
        private final Color unClickBackground;
        private final Color clickBackground;
        private final Color hoverBackground;

        int size = 45;

        public CircleButton(String text, Color unClickBackground, Color clickBackground, Color foreground) {
            super(text);
            this.unClickBackground = unClickBackground;
            this.clickBackground = clickBackground;
            this.hoverBackground = hoverColor(unClickBackground);

            setPreferredSize(new Dimension(size, size));
            setOpaque(false);
            setBorder(null);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBackground(unClickBackground);
            setForeground(foreground);
            setFont(bodyFont(15));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            setLayout(new GridBagLayout());

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    setBackground(clickBackground);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    setBackground(contains(e.getPoint()) ? hoverBackground : unClickBackground);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    if (getBackground() != clickBackground) {
                        setBackground(hoverBackground);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(unClickBackground);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            g2.fillOval(0, 0, size, size);

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // 배경만 둥글게 채워주는 버튼
    public static class RoundedCardButton extends JButton {
        private final int arc;

        public RoundedCardButton(int arc) {
            this.arc = arc;
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = getBackground();
            g2.setColor((isEnabled() && getModel().isRollover()) ? hoverColor(base) : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 점수 및 최고기록 차트 패널
    public static class ScoreRecordChart extends JPanel {
        private int scoreVal = 0;
        private int recordVal = 0;
        private int maxVal = 1;
        private Color barColor = MAIN_GREEN;

        private static final int LABEL_COL_WIDTH = 130;
        private static final int NUMBER_COL_WIDTH = 90;
        private static final int BAR_HEIGHT = 34;
        private static final int BAR_ARC = 8;

        public ScoreRecordChart() {
            setOpaque(false);
        }

        public void setValues(int score, int record, int max, Color color) {
            this.scoreVal = score;
            this.recordVal = record;
            this.maxVal = Math.max(1, max);
            this.barColor = color;
            repaint();
        }

        @Override
        public Dimension getMinimumSize() {
            return new Dimension(200, 180);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension parentSize = getParent() != null ? getParent().getSize() : new Dimension(620, 220);
            int parentWidth = parentSize.width > 0 ? parentSize.width - 40 : 620;
            return new Dimension(parentWidth, 220);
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
            int axisX = chartStartX + Math.max(100, chartMaxWidth);

            int row1Y = (int) (h * 0.28);
            int row2Y = (int) (h * 0.72);

            g2.setFont(new Font("맑은 고딕", Font.BOLD, 30));
            g2.setColor(TEXT_DARK);
            drawLabel(g2, "점수", 0, row1Y);
            drawLabel(g2, "최고기록", 0, row2Y);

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
            g2.setColor(TEXT_DARK);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(String.valueOf(value), axisX + 14, centerY + fm.getAscent() / 2 - 2);
        }
    }

    // 반응형 서포트
    public static class Responsive {
        private static final java.util.Map<Component, Font> fontBase = new java.util.IdentityHashMap<>();
        private static final java.util.Map<JComponent, Dimension> sizeBase = new java.util.IdentityHashMap<>();

        private Responsive() {
        }

        public static void registerFont(Component c) {
            fontBase.put(c, c.getFont());
        }

        public static void registerSize(JComponent c) {
            sizeBase.put(c, c.getPreferredSize());
        }

        public static void attach(JFrame frame, int baseWidth, int baseHeight) {
            frame.addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    float scale = Math.min(
                            frame.getWidth() / (float) baseWidth,
                            frame.getHeight() / (float) baseHeight);
                    scale = Math.max(0.5f, Math.min(scale, 2.5f));

                    for (java.util.Map.Entry<Component, Font> entry : fontBase.entrySet()) {
                        Font base = entry.getValue();
                        entry.getKey().setFont(base.deriveFont(base.getSize2D() * scale));
                    }
                    for (java.util.Map.Entry<JComponent, Dimension> entry : sizeBase.entrySet()) {
                        Dimension base = entry.getValue();
                        Dimension scaled = new Dimension(
                                Math.round(base.width * scale), Math.round(base.height * scale));

                        JComponent comp = entry.getKey();
                        comp.setPreferredSize(scaled);
                        comp.setMaximumSize(scaled);
                        comp.setMinimumSize(scaled);
                    }
                    frame.revalidate();
                    frame.repaint();
                }
            });
        }
    }
}