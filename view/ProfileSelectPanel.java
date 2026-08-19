package view;
 
import model.Elder;
import service.MemberService;
 
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
 
/**
 * S-00 프로필 선택 화면. 어르신이 로그인 없이 자기 프로필 카드를 터치해서 게임 세션으로 들어감.
 * 검색바(실시간 필터링) + 초성 버튼(전체+ㄱ~ㅎ, 8/7 두 줄) + 프로필 카드 그리드(사진 위에 이름 표시)로 구성. */
public class ProfileSelectPanel extends JPanel {
 
    private final MainFrame mainFrame;
    private final MemberService memberService = new MemberService();
 
    private final JTextField searchField = new JTextField();
    private final JPanel cardGrid = new JPanel();
 
    private static final int GRID_COLS = 5;
    private static final Color BORDER_GRAY = new Color(0xDD, 0xDD, 0xDD);
    private static final Color PLACEHOLDER_GRAY = new Color(0xD9, 0xD9, 0xD9);
 
    // 화면설계서 순서 그대로: 1행 8개(전체 포함), 2행 7개
    private static final String[] CHOSUNG_ROW1 = {"전체", "ㄱ", "ㄴ", "ㄷ", "ㄹ", "ㅁ", "ㅂ", "ㅅ"};
    private static final String[] CHOSUNG_ROW2 = {"ㅇ", "ㅈ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"};
 
    // 초성 검색용
    private static final String CHOSUNG_CHAR_SET = "ㄱㄴㄷㄹㅁㅂㅅㅇㅈㅊㅋㅌㅍㅎ";
    private static final String[] CHOSUNG_TABLE = {
            "ㄱ", "ㄲ", "ㄴ", "ㄷ", "ㄸ", "ㄹ", "ㅁ", "ㅂ", "ㅃ", "ㅅ",
            "ㅆ", "ㅇ", "ㅈ", "ㅉ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"
    };
 
    // TODO: 관리자 로그인 세션 생기면 로그인한 시설 id로 교체
    //private static final String TEMP_FACILITY_ID = "default";
    private static final Integer TEMP_ADMIN_ID = 1;
 
    public ProfileSelectPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 24));
        setBackground(mainFrame.creamBg);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
 
        add(buildTopArea(), BorderLayout.NORTH);
 
        cardGrid.setOpaque(false);
        JScrollPane scroll = new JScrollPane(cardGrid);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUI(new RoundedScrollBarUI());
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(Integer.MAX_VALUE, 10));
        scroll.getHorizontalScrollBar().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setUI(new RoundedScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, Integer.MAX_VALUE));
        scroll.getVerticalScrollBar().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
 
        reloadCards(memberService.getActiveMembers(TEMP_ADMIN_ID));
    }
 
    private JPanel buildTopArea() {
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
 
        // ===== 검색창: 배경을 직접 둥글게 그리는 패널 위에, 투명한 JTextField를 얹는 방식 =====
        int searchW = 480, searchH = 46;
        RoundedBackground searchBg = new RoundedBackground(Color.WHITE, BORDER_GRAY, 24);
        searchBg.setBounds(0, 0, searchW, searchH);
 
        searchField.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        searchField.setOpaque(false);
        searchField.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        searchField.setBounds(0, 0, searchW, searchH);
        // 실시간 검색: 입력할 때마다 바로 필터링 (DocumentListener 활용)
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                onSearchTextChanged();
            }
 
            public void removeUpdate(DocumentEvent e) {
                onSearchTextChanged();
            }
 
            public void changedUpdate(DocumentEvent e) {
                onSearchTextChanged();
            }
        });
 
        JLabel placeholderHint = new JLabel("이름 또는 별명 검색");
        placeholderHint.setForeground(new Color(0x99, 0x99, 0x99));
        placeholderHint.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        placeholderHint.setBounds(20, 0, searchW - 40, searchH);
        // 텍스트가 비어있을 때만 힌트 보이게 (아주 단순한 플레이스홀더 흉내)
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                updateHint();
            }
 
            public void removeUpdate(DocumentEvent e) {
                updateHint();
            }
 
            public void changedUpdate(DocumentEvent e) {
                updateHint();
            }
 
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

        JPanel tempButtonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        tempButtonRow.setOpaque(false);

        RoundedButton tempBtn = new RoundedButton("임시버튼", Color.WHITE, new Color(0x2b, 0x2b, 0x28), BORDER_GRAY, 14);
        tempBtn.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        tempBtn.setPreferredSize(new Dimension(140, 56)); // 크기를 넓게 하고 싶다면 조절 가능
        tempBtn.addActionListener(e -> {
            mainFrame.showScreen("GAME_SELECT");
        });
        tempButtonRow.add(tempBtn);
 
        top.add(Box.createVerticalStrut(10));
        top.add(searchWrap);
        top.add(Box.createVerticalStrut(20));
        top.add(chosungRow1);
        top.add(chosungRow2);
        top.add(tempButtonRow);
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
 
    // 검색창 입력이 바뀔 때마다 실시간 필터링 (전부 초성이면 초성검색, 아니면 일반 키워드검색)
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
 
    // 초성 버튼 클릭 시 검색창에 이어붙이기 (덮어쓰지 않음)
    public void onInitialButtonClicked(String chosung) {
        searchField.setText(searchField.getText() + chosung);
    }
 
    // 문자열이 전부 초성(ㄱ~ㅎ)으로만 이루어져 있는지 검사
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
 
    // 한글 문자열을 초성만 뽑아낸 문자열로 변환 (예: "김수자" -> "ㄱㅅㅈ")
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
 
    // 프로필 카드 클릭 -> 세션에 선택된 어르신 저장 후 게임 선택 화면(S-12)으로 즉시 이동
    public void onProfileCardClicked(Elder m) {
        SessionContext.getInstance().setCurrentMember(m);
        mainFrame.showScreen("GAME_SELECT");
    }
 
    // 카드 그리드 다시 그리기. 결과가 없으면 안내 문구, 있으면 결과 카드만 표시
    private void reloadCards(List<Elder> elders) {
        cardGrid.removeAll();
 
        if (elders.isEmpty()) {
            cardGrid.setLayout(new BorderLayout());
            JLabel emptyLabel = new JLabel("검색 결과가 없습니다", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("맑은 고딕", Font.BOLD, 20));
            emptyLabel.setForeground(new Color(0x99, 0x99, 0x99));
            cardGrid.add(emptyLabel, BorderLayout.CENTER);
        } else {
            int count = elders.size();
            int rows = (int) Math.ceil(count / (double) GRID_COLS);
            cardGrid.setLayout(new GridLayout(rows, GRID_COLS, 20, 20));
            for (Elder e : elders) {
                cardGrid.add(buildProfileCard(e));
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
 
    private Image loadCharacterImage(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        java.net.URL url = getClass().getResource(path);
        if (url == null) {
            return null;
        }
        return new ImageIcon(url).getImage();
    }
 
    // 흰 배경 + 테두리를 진짜로 둥글게 채워 그리는 배경 패널 (검색창 밑에 깔림)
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
 
    // 배경/테두리를 직접 둥글게 그리는 버튼 (초성 버튼, 지우기 버튼 등에 사용)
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
 
    // 사진을 꽉 채우고 그 위에 이름을 흰색+검은 외곽선으로 표시하는 프로필 카드 버튼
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
            return new Dimension(150, 150);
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
 
    // 얇고 둥근 초록색 스크롤바 (팀 메인 컬러 톤에 맞춤)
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
            // 트랙(배경 레일)은 안 그려서 투명하게 둠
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
