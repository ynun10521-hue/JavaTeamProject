package view;

import model.Elder;
import service.MemberService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * S-00 프로필 선택 화면 (반응형 무한 스크롤 적용)
 */
public class ProfileSelectPanel extends JPanel {

    private final MainFrame mainFrame;
    private final MemberService memberService = new MemberService();

    private final JTextField searchField = new JTextField();
    private final JPanel cardGrid = new JPanel();

    private static final int GRID_COLS = 4; // 한 줄에 4칸
    private static final Color BORDER_GRAY = new Color(0xDD, 0xDD, 0xDD);
    private static final Color PLACEHOLDER_GRAY = new Color(0xD9, 0xD9, 0xD9);

    private static final String[] CHOSUNG_ROW1 = {"전체", "ㄱ", "ㄴ", "ㄷ", "ㄹ", "ㅁ", "ㅂ", "ㅅ"};
    private static final String[] CHOSUNG_ROW2 = {"ㅇ", "ㅈ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"};

    private static final String CHOSUNG_CHAR_SET = "ㄱㄴㄷㄹㅁㅂㅅㅇㅈㅊㅋㅌㅍㅎ";
    private static final String[] CHOSUNG_TABLE = {
            "ㄱ", "ㄲ", "ㄴ", "ㄷ", "ㄸ", "ㄹ", "ㅁ", "ㅂ", "ㅃ", "ㅅ",
            "ㅆ", "ㅇ", "ㅈ", "ㅉ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"
    };

    private static final Integer TEMP_ADMIN_ID = 1;
    private static final String PROFILE_DIR_PATH = "images/images.profiles";

    public ProfileSelectPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 다른 화면들과 동일한 둥근 카드 배경
        ThemeManager.RoundedPanel innerPanel =
                new ThemeManager.RoundedPanel(mainFrame.creamBg, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        innerPanel.setLayout(new BorderLayout(0, 24));
        innerPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        innerPanel.add(buildTopArea(), BorderLayout.NORTH);

        // 반응형 마법 적용 (ScrollableWrapper 사용)
        ScrollableWrapper gridWrapper = new ScrollableWrapper();

        cardGrid.setOpaque(false);
        gridWrapper.add(cardGrid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(gridWrapper);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER); // 가로 스크롤 금지

        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.getVerticalScrollBar().setUI(new RoundedScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, Integer.MAX_VALUE));
        scroll.getVerticalScrollBar().setOpaque(false);

        innerPanel.add(scroll, BorderLayout.CENTER);

        add(innerPanel, BorderLayout.CENTER);

        reloadCards(memberService.getActiveMembers(TEMP_ADMIN_ID));
    }

    private JPanel buildTopArea() {
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        int searchW = 480, searchH = 46;
        RoundedBackground searchBg = new RoundedBackground(Color.WHITE, BORDER_GRAY, 24);
        searchBg.setBounds(0, 0, searchW, searchH);

        searchField.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        searchField.setOpaque(false);
        searchField.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        searchField.setBounds(0, 0, searchW, searchH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { onSearchTextChanged(); }
            public void removeUpdate(DocumentEvent e) { onSearchTextChanged(); }
            public void changedUpdate(DocumentEvent e) { onSearchTextChanged(); }
        });

        JLabel placeholderHint = new JLabel("이름 또는 별명 검색");
        placeholderHint.setForeground(new Color(0x99, 0x99, 0x99));
        placeholderHint.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        placeholderHint.setBounds(20, 0, searchW - 40, searchH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateHint(); }
            public void removeUpdate(DocumentEvent e) { updateHint(); }
            public void changedUpdate(DocumentEvent e) { updateHint(); }
            private void updateHint() {
                placeholderHint.setVisible(searchField.getText().isEmpty());
            }
        });

        JLayeredPane searchLayered = new JLayeredPane();
        searchLayered.setMaximumSize(new Dimension(searchW, searchH));
        searchLayered.setPreferredSize(new Dimension(searchW, searchH));
        searchLayered.setOpaque(false);
        searchLayered.add(searchBg, Integer.valueOf(0));
        searchLayered.add(searchField, Integer.valueOf(1));
        searchLayered.add(placeholderHint, Integer.valueOf(2));

        RoundedButton backspaceBtn = new RoundedButton("지우기", Color.WHITE, new Color(0x2b, 0x2b, 0x28), BORDER_GRAY, 20);
        backspaceBtn.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        backspaceBtn.setPreferredSize(new Dimension(80, 46));
        backspaceBtn.addActionListener(e -> {
            String t = searchField.getText();
            if (!t.isEmpty()) {
                searchField.setText(t.substring(0, t.length() - 1));
            }
        });

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        searchWrap.setOpaque(false);
        searchWrap.add(searchLayered);
        searchWrap.add(backspaceBtn);
        searchWrap.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel chosungRow1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        chosungRow1.setOpaque(false);
        for (String c : CHOSUNG_ROW1) {
            chosungRow1.add(chosungButton(c));
        }

        JPanel chosungRow2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        chosungRow2.setOpaque(false);
        for (String c : CHOSUNG_ROW2) {
            chosungRow2.add(chosungButton(c));
        }

        top.add(Box.createVerticalStrut(10));
        top.add(searchWrap);
        top.add(Box.createVerticalStrut(20));
        top.add(chosungRow1);
        top.add(chosungRow2);
        return top;
    }

    private RoundedButton chosungButton(String label) {
        RoundedButton btn = new RoundedButton(label, Color.WHITE, new Color(0x2b, 0x2b, 0x28), BORDER_GRAY, 14);
        btn.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        btn.setPreferredSize(new Dimension(64, 56));
        if (label.equals("전체")) {
            btn.addActionListener(e -> searchField.setText(""));
        } else {
            btn.addActionListener(e -> onInitialButtonClicked(label));
        }
        return btn;
    }

    public void onSearchTextChanged() {
        String query = searchField.getText();
        List<Elder> all = memberService.getActiveMembers(TEMP_ADMIN_ID);

        List<Elder> filtered;
        if (query.isEmpty()) {
            filtered = all;
        } else if (isChosungOnly(query)) {
            filtered = new ArrayList<>();
            for (Elder e : all) {
                if (toChosungString(e.getDisplayName()).startsWith(query)) {
                    filtered.add(e);
                }
            }
        } else {
            filtered = memberService.searchByKeyword(TEMP_ADMIN_ID, query);
        }
        reloadCards(filtered);
    }

    public void onInitialButtonClicked(String chosung) {
        searchField.setText(searchField.getText() + chosung);
    }

    private boolean isChosungOnly(String text) {
        if (text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (CHOSUNG_CHAR_SET.indexOf(text.charAt(i)) < 0) {
                return false;
            }
        }
        return true;
    }

    private String toChosungString(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch >= 0xAC00 && ch <= 0xD7A3) {
                int index = (ch - 0xAC00) / (21 * 28);
                sb.append(CHOSUNG_TABLE[index]);
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    public void onProfileCardClicked(Elder m) {
        SessionContext.getInstance().setCurrentMember(m);
        mainFrame.showScreen("GAME_SELECT");
    }

    private void reloadCards(List<Elder> elders) {
        cardGrid.removeAll();

        if (elders.isEmpty()) {
            cardGrid.setLayout(new BorderLayout());
            JLabel emptyLabel = new JLabel("검색 결과가 없습니다", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("맑은 고딕", Font.BOLD, 20));
            emptyLabel.setForeground(new Color(0x99, 0x99, 0x99));
            cardGrid.add(emptyLabel, BorderLayout.CENTER);
        } else {
            cardGrid.setLayout(new GridLayout(0, GRID_COLS, 20, 20)); // 무한 스크롤 설정

            for (Elder e : elders) {
                cardGrid.add(buildProfileCard(e));
            }

            int count = elders.size();
            int remainder = count % GRID_COLS;
            if (remainder > 0) {
                int emptySlots = GRID_COLS - remainder;
                for (int i = 0; i < emptySlots; i++) {
                    JPanel emptyPanel = new JPanel();
                    emptyPanel.setOpaque(false);
                    cardGrid.add(emptyPanel);
                }
            }
        }

        cardGrid.revalidate();
        cardGrid.repaint();
    }

    private ProfileCardButton buildProfileCard(Elder elder) {
        Image photo = loadCharacterImage(elder.getProfileAvatar());
        ProfileCardButton card = new ProfileCardButton(photo, elder.getDisplayName());
        card.addActionListener(e -> onProfileCardClicked(elder));
        return card;
    }

    private Image loadCharacterImage(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return null;
        }
        File imgFile = new File(PROFILE_DIR_PATH, fileName);
        if (imgFile.exists()) {
            return new ImageIcon(imgFile.getAbsolutePath()).getImage();
        }
        return null;
    }

    // 반응형 폭을 만들어주는 핵심 클래스 (JScrollPane 안에서 가로 길이를 창에 억지로 맞춤)
    private static class ScrollableWrapper extends JPanel implements Scrollable {
        ScrollableWrapper() {
            setOpaque(false);
            setLayout(new BorderLayout());
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 100; }

        // 가로 폭은 항상 부모 창을 따라가게 만듦
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static class RoundedBackground extends JPanel {
        private final Color bg;
        private final Color borderColor;
        private final int arc;

        RoundedBackground(Color bg, Color borderColor, int arc) {
            this.bg = bg;
            this.borderColor = borderColor;
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w, h, arc, arc);
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g2.dispose();
        }
    }

    private static class RoundedButton extends JButton {
        private final Color bg;
        private final Color borderColor;
        private final int arc;

        RoundedButton(String text, Color bg, Color fg, Color borderColor, int arc) {
            super(text);
            this.bg = bg;
            this.borderColor = borderColor;
            this.arc = arc;
            setForeground(fg);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w, h, arc, arc);
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ProfileCardButton extends JButton {
        private final Image photo;
        private final String displayName;

        ProfileCardButton(Image photo, String displayName) {
            this.photo = photo;
            this.displayName = displayName;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder());
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredSize() {
            // 카드의 가로 폭에 맞춰 세로 높이가 실시간(4:3 비율)으로 변하는 마법의 반응형 코드!
            Container parent = getParent();
            if (parent != null && parent.getWidth() > 0) {
                // 부모 창의 가로 폭에서 카드 사이 여백(20px * 3개)을 빼고 4칸으로 나눈 실제 카드 폭
                int cardWidth = (parent.getWidth() - (20 * 3)) / 4;
                int cardHeight = (int) (cardWidth * 0.75); // 세로 높이를 가로 폭의 75%로 자동 조절

                return new Dimension(cardWidth, cardHeight);
            }
            return new Dimension(210, 150); // 창이 완전히 뜨기 전 최초 기본값
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int arc = 20;

            Shape roundRect = new RoundRectangle2D.Float(0, 0, w, h, arc, arc);
            g2.clip(roundRect);

            if (photo != null) {
                g2.drawImage(photo, 0, 0, w, h, this);
            } else {
                g2.setColor(PLACEHOLDER_GRAY);
                g2.fillRect(0, 0, w, h);
            }

            if (displayName != null) {
                g2.setFont(new Font("맑은 고딕", Font.BOLD, 20));
                int textX = 12;
                int textY = h - 16;
                g2.setColor(Color.BLACK);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        if (dx != 0 || dy != 0) {
                            g2.drawString(displayName, textX + dx, textY + dy);
                        }
                    }
                }
                g2.setColor(Color.WHITE);
                g2.drawString(displayName, textX, textY);
            }

            g2.setClip(null);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(roundRect);
            g2.dispose();
        }
    }

    private static class RoundedScrollBarUI extends BasicScrollBarUI {
        private final Color thumbColor = new Color(46, 117, 89, 170);

        @Override
        protected void configureScrollBarColors() {
            this.trackColor = new Color(0, 0, 0, 0);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroSizeButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroSizeButton();
        }

        private JButton zeroSizeButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !c.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2,
                    thumbBounds.width - 4, thumbBounds.height - 4, 8, 8);
            g2.dispose();
        }
    }
}
