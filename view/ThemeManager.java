package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * 앱 전체 공용 디자인 토큰(색상/폰트) + 재사용 가능한 둥근 UI 부품 모음.
 * 팀 확정 컬러 팔레트를 한 곳에 모아둬서, 나중에 디자인 바꿀 때 여기만 고치면 되게 함.
 *
 * RoundedPanel / RoundedLabel / RoundedButton은 다른 화면(로그인/대시보드/게임선택 등)에서도
 * 그대로 갖다 써도 되는 공용 부품임. 예: new ThemeManager.RoundedButton("확인", ThemeManager.MAIN_GREEN, Color.WHITE)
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

    // ===== 폰트 =====
    public static final String FONT_NAME = "맑은 고딕";

    // 자주 쓰는 크기 기준값 (화면마다 상황 봐서 titleFont(원하는크기)로 자유롭게 조절 가능)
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

    // ===================== 공용 둥근 UI 부품 =====================

    /** 배경 + 테두리를 진짜로 둥글게 채워 그리는 패널 (카드/박스 감쌀 때 사용) */
    public static class RoundedPanel extends JPanel {
        private Color bg;
        private Color borderColor;
        private int borderWidth;
        private int arc;

        public RoundedPanel(Color bg, Color borderColor, int borderWidth, int arc) {
            this.bg = bg;
            this.borderColor = borderColor;
            this.borderWidth = borderWidth;
            this.arc = arc;
            setOpaque(false);
        }

        /** 배경색을 나중에 바꿀 수 있게 (예: 시간 얼마 안 남았을 때 경고색으로 깜빡이는 효과) */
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

    /** 배경/테두리까지 둥글게 채워 그리는 버튼 */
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

    /**
     * 텍스트필드/비밀번호필드를 둥근 배경 위에 얹어서 반환 (검색창에서 검증됐던 방식).
     * JTextField가 스스로 배경을 커스텀 그리기 하면 가끔 안 그려지는 스윙 버그가 있어서,
     * 배경은 따로 있는 RoundedPanel이 그리고, 필드 자체는 완전히 투명하게 만들어 그 위에 얹음.
     */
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
        return layered;
    }

    /** 배경/테두리까지 둥글게 그리는 텍스트 입력창 (알약 모양) */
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
            super.paintComponent(g);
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

    /** 배경/테두리까지 둥글게 그리는 비밀번호 입력창 (알약 모양, 마스킹 처리됨) */
    public static class RoundedPasswordField extends JPasswordField {
        private final int arc;

        public RoundedPasswordField(int columns, int arc) {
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
            super.paintComponent(g);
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

    /** 동그란 버튼 (청기백기 게임 등에서 사용) */
    public static class CircleButton extends JButton {
        private final Color unClickBackground;
        private final Color clickBackground;

        int size = 45;

        public CircleButton(String text, Color unClickBackground, Color clickBackground, Color foreground) {
            super(text);
            this.unClickBackground = unClickBackground;
            this.clickBackground = clickBackground;

            setPreferredSize(new Dimension(size, size));
            setOpaque(false);
            setBorder(null);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBackground(unClickBackground);
            setForeground(foreground);
            setFont(bodyFont(15));

            // 핵심: 레이아웃을 GridBagLayout으로 두면 내부 글자가 완벽한 정중앙에 배치됩니다.
            setLayout(new GridBagLayout());

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    setBackground(clickBackground);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    setBackground(unClickBackground);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 동그란 배경 채우기
            g2.setColor(getBackground());
            g2.fillOval(0, 0, size, size);

            g2.dispose();

            // 레이아웃이 글자를 그려주도록 부모 메서드 호출
            super.paintComponent(g);
        }
    }

    /** 배경만 둥글게 채워주는 버튼 (안에 직접 레이아웃/컴포넌트를 넣고 싶을 때 사용 - 예: 난이도 카드) */
    public static class RoundedCardButton extends JButton {
        private final int arc;

        public RoundedCardButton(int arc) {
            this.arc = arc;
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * 창 크기가 바뀔 때 등록된 컴포넌트들의 폰트/크기를 비율에 맞춰 자동으로 다시 조정해주는 유틸.
     * 사용법: 폰트/크기를 정한 직후 registerFont()/registerSize()로 "기준값(현재 창 크기 기준)"을 등록해두고,
     * MainFrame 맨 마지막에 attach() 한 번만 불러주면 그 뒤로 창 리사이즈될 때마다 자동으로 비율 계산해서 적용해줌.
     */
    public static class Responsive {
        private static final java.util.Map<Component, Font> fontBase = new java.util.IdentityHashMap<>();
        private static final java.util.Map<JComponent, Dimension> sizeBase = new java.util.IdentityHashMap<>();

        private Responsive() {
        }

        /** 지금 이 컴포넌트에 걸려있는 폰트를 "기준 폰트"로 등록 (setFont() 바로 다음 줄에서 호출) */
        public static void registerFont(Component c) {
            fontBase.put(c, c.getFont());
        }

        /** 지금 이 컴포넌트의 preferredSize를 "기준 크기"로 등록 (setPreferredSize() 바로 다음 줄에서 호출) */
        public static void registerSize(JComponent c) {
            sizeBase.put(c, c.getPreferredSize());
        }

        /** MainFrame 생성자 맨 끝에서 한 번만 호출. baseWidth/baseHeight는 지금 화면들을 디자인한 기준 창 크기 */
        public static void attach(JFrame frame, int baseWidth, int baseHeight) {
            frame.addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    float scale = Math.min(
                            frame.getWidth() / (float) baseWidth,
                            frame.getHeight() / (float) baseHeight);
                    scale = Math.max(0.5f, Math.min(scale, 2.5f)); // 너무 작아지거나 커지는 것 방지

                    for (java.util.Map.Entry<Component, Font> entry : fontBase.entrySet()) {
                        Font base = entry.getValue();
                        entry.getKey().setFont(base.deriveFont(base.getSize2D() * scale));
                    }
                    for (java.util.Map.Entry<JComponent, Dimension> entry : sizeBase.entrySet()) {
                        Dimension base = entry.getValue();
                        Dimension scaled = new Dimension(
                                Math.round(base.width * scale), Math.round(base.height * scale));
                        entry.getKey().setPreferredSize(scaled);
                    }
                    frame.revalidate();
                    frame.repaint();
                }
            });
        }
    }
}
