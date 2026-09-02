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


public class ProfileSelectPanel extends JPanel {

    private final MainFrame mainFrame;
    private final MemberService memberService = new MemberService();

    private final JTextField searchField = new JTextField();
    private final JPanel cardGrid = new ResponsiveCardGrid();

    private static final int GRID_COLS = 4;
    private static final int GRID_GAP = 20;

    private static final Color BORDER_GRAY =
            new Color(0xDD, 0xDD, 0xDD);

    private static final Color PLACEHOLDER_GRAY =
            new Color(0xD9, 0xD9, 0xD9);

    private static final String[] CHOSUNG_ROW1 = {
            "전체", "ㄱ", "ㄲ", "ㄴ", "ㄷ", "ㄸ", "ㄹ", "ㅁ"
    };

    private static final String[] CHOSUNG_ROW2 = {
            "ㅂ", "ㅃ", "ㅅ", "ㅆ", "ㅇ", "ㅈ", "ㅉ"
    };

    private static final String[] CHOSUNG_ROW3 = {
            "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"
    };

    private static final String CHOSUNG_CHAR_SET =
            "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ";

    private static final String[] CHOSUNG_TABLE = {
            "ㄱ", "ㄲ", "ㄴ", "ㄷ", "ㄸ", "ㄹ", "ㅁ", "ㅂ", "ㅃ", "ㅅ",
            "ㅆ", "ㅇ", "ㅈ", "ㅉ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"
    };

    private Integer adminId;

    private static final String PROFILE_DIR_PATH =
            "images/images.profiles";


    public ProfileSelectPanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());

        setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15
                )
        );

        setBackground(ThemeManager.DARK_BG);



        ThemeManager.RoundedPanel innerPanel =
                new ThemeManager.RoundedPanel(
                        mainFrame.creamBg,
                        ThemeManager.DARK_BG,
                        3,
                        ThemeManager.ARC_LARGE
                );

        innerPanel.setLayout(
                new BorderLayout(0, 20)
        );

        innerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        15,
                        25,
                        40,
                        20
                )
        );



        innerPanel.add(
                buildTopArea(),
                BorderLayout.NORTH
        );



        JPanel gridWrapper = new JPanel(
                new BorderLayout()
        );

        gridWrapper.setOpaque(true);
        gridWrapper.setBackground(
                ThemeManager.CREAM_BG
        );

        gridWrapper.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 30, 0)
        );

        gridWrapper.add(
                cardGrid,
                BorderLayout.NORTH
        );



        CreamViewport viewport =
                new CreamViewport();

        viewport.setOpaque(true);
        viewport.setBackground(
                ThemeManager.CREAM_BG
        );

        viewport.setScrollMode(
                JViewport.SIMPLE_SCROLL_MODE
        );

        viewport.setView(gridWrapper);


        JScrollPane scroll =
                new JScrollPane();

        scroll.setViewport(viewport);

        scroll.setOpaque(true);
        scroll.setBackground(
                ThemeManager.CREAM_BG
        );

        scroll.setBorder(
                BorderFactory.createEmptyBorder()
        );

        scroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );




        JScrollBar verticalBar =
                scroll.getVerticalScrollBar();

        verticalBar.setUnitIncrement(20);

        verticalBar.setPreferredSize(
                new Dimension(10, 0)
        );

        verticalBar.setOpaque(false);

        verticalBar.setUI(
                new RoundedScrollBarUI()
        );


        innerPanel.add(
                scroll,
                BorderLayout.CENTER
        );


        add(
                innerPanel,
                BorderLayout.CENTER
        );
    }




    private JPanel buildTopArea() {

        JPanel top = new JPanel();

        top.setLayout(
                new BoxLayout(
                        top,
                        BoxLayout.Y_AXIS
                )
        );

        top.setOpaque(false);



        JPanel topBar =
                new JPanel(
                        new BorderLayout()
                );

        topBar.setOpaque(false);



        ThemeManager.RoundedButton backBtn =
                new ThemeManager.RoundedButton(
                        "뒤로가기",
                        new Color(150, 150, 150),
                        Color.WHITE
                );

        backBtn.setFont(
                new Font(
                        "맑은 고딕",
                        Font.BOLD,
                        15
                )
        );

        backBtn.setPreferredSize(
                new Dimension(130, 42)
        );

        backBtn.setMinimumSize(
                new Dimension(130, 42)
        );

        backBtn.setMaximumSize(
                new Dimension(130, 42)
        );

        backBtn.addActionListener(
                e -> mainFrame.showScreen("DASHBOARD")
        );


        JPanel leftWrap =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                0,
                                0
                        )
                );

        leftWrap.setOpaque(false);

        //leftWrap.add(backBtn); //[뒤로가기]버튼


        int searchW = 440;
        int searchH = 46;


        ThemeManager.RoundedPanel searchBg =
                new ThemeManager.RoundedPanel(
                        Color.WHITE,
                        BORDER_GRAY,
                        2,
                        24
                );

        searchBg.setBounds(
                0,
                0,
                searchW,
                searchH
        );


        searchField.setFont(
                new Font(
                        "맑은 고딕",
                        Font.PLAIN,
                        18
                )
        );

        searchField.setOpaque(false);

        searchField.setBorder(
                BorderFactory.createEmptyBorder(
                        8,
                        20,
                        8,
                        20
                )
        );

        searchField.setBounds(
                0,
                0,
                searchW,
                searchH
        );


        JLabel placeholderHint =
                new JLabel(
                        "이름 또는 별명 검색"
                );

        placeholderHint.setForeground(
                new Color(
                        0x99,
                        0x99,
                        0x99
                )
        );

        placeholderHint.setFont(
                new Font(
                        "맑은 고딕",
                        Font.PLAIN,
                        18
                )
        );

        placeholderHint.setBounds(
                20,
                0,
                searchW - 40,
                searchH
        );


        searchField
                .getDocument()
                .addDocumentListener(
                        new DocumentListener() {

                            @Override
                            public void insertUpdate(
                                    DocumentEvent e) {
                                onChanged();
                            }

                            @Override
                            public void removeUpdate(
                                    DocumentEvent e) {
                                onChanged();
                            }

                            @Override
                            public void changedUpdate(
                                    DocumentEvent e) {
                                onChanged();
                            }

                            private void onChanged() {

                                placeholderHint.setVisible(
                                        searchField
                                                .getText()
                                                .isEmpty()
                                );

                                onSearchTextChanged();
                            }
                        }
                );



        JLayeredPane searchLayered =
                new JLayeredPane();

        searchLayered.setPreferredSize(
                new Dimension(
                        searchW,
                        searchH
                )
        );

        searchLayered.setMinimumSize(
                new Dimension(
                        searchW,
                        searchH
                )
        );

        searchLayered.setMaximumSize(
                new Dimension(
                        searchW,
                        searchH
                )
        );

        searchLayered.setOpaque(false);


        searchLayered.add(
                searchBg,
                Integer.valueOf(0)
        );

        searchLayered.add(
                searchField,
                Integer.valueOf(1)
        );

        searchLayered.add(
                placeholderHint,
                Integer.valueOf(2)
        );




        RoundedButton backspaceBtn =
                new RoundedButton(
                        "지우기",
                        Color.WHITE,
                        new Color(
                                0x2b,
                                0x2b,
                                0x28
                        ),
                        BORDER_GRAY,
                        20
                );

        backspaceBtn.setFont(
                new Font(
                        "맑은 고딕",
                        Font.BOLD,
                        16
                )
        );

        backspaceBtn.setPreferredSize(
                new Dimension(70, 46)
        );

        backspaceBtn.addActionListener(
                e -> {

                    String t =
                            searchField.getText();

                    if (!t.isEmpty()) {

                        searchField.setText(
                                t.substring(
                                        0,
                                        t.length() - 1
                                )
                        );
                    }
                }
        );


        JPanel searchWrap =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                0
                        )
                );

        searchWrap.setOpaque(false);

        searchWrap.add(searchLayered);

        searchWrap.add(backspaceBtn);

        JPanel leftDummy =
                new JPanel();

        leftDummy.setOpaque(false);

        leftDummy.setPreferredSize(
                new Dimension(
                        130,
                        42
                )
        );

        leftDummy.setMinimumSize(
                new Dimension(
                        130,
                        42
                )
        );

        leftDummy.setMaximumSize(
                new Dimension(
                        130,
                        42
                )
        );

        JPanel rightDummy =
                new JPanel();

        rightDummy.setOpaque(false);

        rightDummy.setPreferredSize(
                new Dimension(
                        130,
                        42
                )
        );

        rightDummy.setMinimumSize(
                new Dimension(
                        130,
                        42
                )
        );

        rightDummy.setMaximumSize(
                new Dimension(
                        130,
                        42
                )
        );


        topBar.add(
                leftDummy,
                BorderLayout.WEST
        );

        topBar.add(
                searchWrap,
                BorderLayout.CENTER
        );

        topBar.add(
                rightDummy,
                BorderLayout.EAST
        );


        JPanel chosungRow1 =
                createChosungRow(
                        CHOSUNG_ROW1
                );

        JPanel chosungRow2 =
                createChosungRow(
                        CHOSUNG_ROW2
                );

        JPanel chosungRow3 =
                createChosungRow(
                        CHOSUNG_ROW3
                );


        top.add(topBar);

        top.add(
                Box.createVerticalStrut(12)
        );

        top.add(chosungRow1);

        top.add(chosungRow2);

        top.add(chosungRow3);


        return top;
    }


    private JPanel createChosungRow(
            String[] labels) {

        JPanel row =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                5
                        )
                );

        row.setOpaque(false);

        for (String c : labels) {

            row.add(
                    chosungButton(c)
            );
        }

        return row;
    }


    private RoundedButton chosungButton(
            String label) {

        RoundedButton btn =
                new RoundedButton(
                        label,
                        Color.WHITE,
                        new Color(
                                0x2b,
                                0x2b,
                                0x28
                        ),
                        BORDER_GRAY,
                        14
                );

        btn.setFont(
                new Font(
                        "맑은 고딕",
                        Font.BOLD,
                        17
                )
        );

        btn.setPreferredSize(
                new Dimension(
                        54,
                        46
                )
        );


        if (label.equals("전체")) {

            btn.addActionListener(
                    e -> searchField.setText("")
            );

        } else {

            btn.addActionListener(
                    e -> onInitialButtonClicked(label)
            );
        }


        return btn;
    }


    public void onSearchTextChanged() {

        String query =
                searchField.getText();

        List<Elder> all =
                memberService.getActiveMembers(
                        adminId
                );

        List<Elder> filtered;


        if (query.isEmpty()) {

            filtered = all;

        } else if (isChosungOnly(query)) {

            filtered =
                    new ArrayList<>();

            for (Elder e : all) {

                if (toChosungString(
                        e.getDisplayName()
                ).startsWith(query)) {

                    filtered.add(e);
                }
            }

        } else {

            filtered =
                    memberService.searchByKeyword(
                            adminId,
                            query
                    );
        }


        reloadCards(filtered);
    }



    public void onInitialButtonClicked(
            String chosung) {

        searchField.setText(
                searchField.getText()
                        + chosung
        );
    }


    private boolean isChosungOnly(
            String text) {

        if (text.isEmpty()) {
            return false;
        }

        for (int i = 0;
             i < text.length();
             i++) {

            if (CHOSUNG_CHAR_SET.indexOf(
                    text.charAt(i)
            ) < 0) {

                return false;
            }
        }

        return true;
    }



    private String toChosungString(
            String text) {

        StringBuilder sb =
                new StringBuilder();

        for (int i = 0;
             i < text.length();
             i++) {

            char ch =
                    text.charAt(i);

            if (ch >= 0xAC00 &&
                    ch <= 0xD7A3) {

                int index =
                        (ch - 0xAC00)
                                / (21 * 28);

                sb.append(
                        CHOSUNG_TABLE[index]
                );

            } else {

                sb.append(ch);
            }
        }

        return sb.toString();
    }



    public void onProfileCardClicked(
            Elder m) {

        SessionContext
                .getInstance()
                .setCurrentMember(m);

        mainFrame.setSelectedElder(m);

        mainFrame.showScreen(
                "GAME_SELECT"
        );
    }


    private void reloadCards(
            List<Elder> elders) {

        cardGrid.removeAll();


        if (elders.isEmpty()) {

            cardGrid.setLayout(
                    new BorderLayout()
            );

            JLabel emptyLabel =
                    new JLabel(
                            "검색 결과가 없습니다",
                            SwingConstants.CENTER
                    );

            emptyLabel.setFont(
                    new Font(
                            "맑은 고딕",
                            Font.BOLD,
                            20
                    )
            );

            emptyLabel.setForeground(
                    new Color(
                            0x99,
                            0x99,
                            0x99
                    )
            );

            cardGrid.add(
                    emptyLabel,
                    BorderLayout.CENTER
            );

        } else {


            cardGrid.setLayout(
                    new ResponsiveCardLayout(
                            GRID_COLS,
                            GRID_GAP
                    )
            );


            for (Elder e : elders) {

                cardGrid.add(
                        buildProfileCard(e)
                );
            }
        }


        cardGrid.revalidate();
        cardGrid.repaint();

        // Viewport도 확실하게 다시 그림
        SwingUtilities.invokeLater(() -> {

            Container parent =
                    cardGrid.getParent();

            if (parent != null) {

                parent.revalidate();
                parent.repaint();
            }
        });
    }


    private ProfileCardButton buildProfileCard(
            Elder elder) {

        Image photo =
                loadCharacterImage(
                        elder.getProfileAvatar()
                );

        ProfileCardButton card =
                new ProfileCardButton(
                        photo,
                        elder.getDisplayName()
                );

        card.addActionListener(
                e -> onProfileCardClicked(elder)
        );

        return card;
    }


    private Image loadCharacterImage(
            String fileName) {

        if (fileName == null ||
                fileName.isBlank()) {

            return null;
        }

        File imgFile =
                new File(
                        PROFILE_DIR_PATH,
                        fileName
                );

        if (imgFile.exists()) {

            return new ImageIcon(
                    imgFile.getAbsolutePath()
            ).getImage();
        }

        return null;
    }



    private static class ResponsiveCardGrid
            extends JPanel {

        ResponsiveCardGrid() {

            setOpaque(true);

            setBackground(
                    ThemeManager.CREAM_BG
            );

            setLayout(
                    new ResponsiveCardLayout(
                            GRID_COLS,
                            GRID_GAP
                    )
            );
        }


        @Override
        protected void paintComponent(
                Graphics g) {

            // 항상 현재 영역 전체를 먼저 깨끗하게 지움
            Graphics2D g2 =
                    (Graphics2D) g.create();

            g2.setColor(
                    ThemeManager.CREAM_BG
            );

            g2.fillRect(
                    0,
                    0,
                    getWidth(),
                    getHeight()
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }



    private static class ResponsiveCardLayout
            implements LayoutManager {

        private final int columns;
        private final int gap;


        ResponsiveCardLayout(
                int columns,
                int gap) {

            this.columns = columns;
            this.gap = gap;
        }


        @Override
        public void addLayoutComponent(
                String name,
                Component comp) {
        }


        @Override
        public void removeLayoutComponent(
                Component comp) {
        }


        @Override
        public Dimension preferredLayoutSize(
                Container parent) {

            Insets insets =
                    parent.getInsets();

            int count =
                    parent.getComponentCount();

            if (count == 0) {

                return new Dimension(
                        0,
                        0
                );
            }


            int width =
                    parent.getWidth();

            if (width <= 0) {

                width = 1000;
            }


            int availableWidth =
                    width
                            - insets.left
                            - insets.right;

            int cardWidth =
                    (availableWidth
                            - gap * (columns - 1))
                            / columns;

            cardWidth =
                    Math.max(
                            cardWidth,
                            100
                    );

            int cardHeight =
                    (int) (
                            cardWidth * 0.75
                    );


            int rows =
                    (int) Math.ceil(
                            (double) count
                                    / columns
                    );


            int height =
                    rows * cardHeight
                            + (rows - 1) * gap
                            + insets.top
                            + insets.bottom;


            return new Dimension(
                    width,
                    height
            );
        }


        @Override
        public Dimension minimumLayoutSize(
                Container parent) {

            return new Dimension(
                    0,
                    0
            );
        }


        @Override
        public void layoutContainer(
                Container parent) {

            Insets insets =
                    parent.getInsets();

            int width =
                    parent.getWidth()
                            - insets.left
                            - insets.right;

            if (width <= 0) {
                return;
            }


            int count =
                    parent.getComponentCount();


            if (count == 0) {
                return;
            }


            int cardWidth =
                    (width
                            - gap * (columns - 1))
                            / columns;

            cardWidth =
                    Math.max(
                            cardWidth,
                            50
                    );


            int cardHeight =
                    (int) (
                            cardWidth * 0.75
                    );


            for (int i = 0;
                 i < count;
                 i++) {

                Component comp =
                        parent.getComponent(i);


                int row =
                        i / columns;

                int col =
                        i % columns;


                int x =
                        insets.left
                                + col
                                * (cardWidth + gap);

                int y =
                        insets.top
                                + row
                                * (cardHeight + gap);


                comp.setBounds(
                        x,
                        y,
                        cardWidth,
                        cardHeight
                );
            }
        }
    }



    private static class CreamViewport
            extends JViewport {

        @Override
        protected void paintComponent(
                Graphics g) {

            Graphics2D g2 =
                    (Graphics2D) g.create();


            g2.setColor(
                    ThemeManager.CREAM_BG
            );

            g2.fillRect(
                    0,
                    0,
                    getWidth(),
                    getHeight()
            );

            g2.dispose();

            super.paintComponent(g);
        }


        @Override
        public void paint(
                Graphics g) {

            Graphics2D g2 =
                    (Graphics2D) g.create();


            g2.setColor(
                    ThemeManager.CREAM_BG
            );

            g2.fillRect(
                    0,
                    0,
                    getWidth(),
                    getHeight()
            );

            g2.dispose();

            super.paint(g);
        }
    }



    private static class RoundedButton
            extends JButton {

        private final Color bg;
        private final Color borderColor;
        private final int arc;


        RoundedButton(
                String text,
                Color bg,
                Color fg,
                Color borderColor,
                int arc) {

            super(text);

            this.bg = bg;
            this.borderColor = borderColor;
            this.arc = arc;

            setForeground(fg);

            setContentAreaFilled(false);

            setFocusPainted(false);

            setBorder(
                    BorderFactory.createEmptyBorder(
                            6,
                            10,
                            6,
                            10
                    )
            );

            setCursor(
                    new Cursor(
                            Cursor.HAND_CURSOR
                    )
            );
        }


        @Override
        protected void paintComponent(
                Graphics g) {

            Graphics2D g2 =
                    (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );


            int w = getWidth();
            int h = getHeight();


            Color paintColor =
                    (isEnabled()
                            && getModel()
                            .isRollover())
                            ? bg.darker()
                            : bg;


            g2.setColor(
                    paintColor
            );

            g2.fillRoundRect(
                    0,
                    0,
                    w,
                    h,
                    arc,
                    arc
            );


            g2.setColor(
                    borderColor
            );

            g2.setStroke(
                    new BasicStroke(
                            1.5f
                    )
            );

            g2.drawRoundRect(
                    0,
                    0,
                    w - 1,
                    h - 1,
                    arc,
                    arc
            );


            g2.dispose();

            super.paintComponent(g);
        }
    }


    private static class ProfileCardButton
            extends JButton {

        private final Image photo;
        private final String displayName;


        ProfileCardButton(
                Image photo,
                String displayName) {

            this.photo = photo;
            this.displayName = displayName;


            setContentAreaFilled(false);

            setFocusPainted(false);

            setBorder(
                    BorderFactory.createEmptyBorder()
            );

            setOpaque(false);

            setCursor(
                    new Cursor(
                            Cursor.HAND_CURSOR
                    )
            );
        }


        @Override
        protected void paintComponent(
                Graphics g) {

            int w = getWidth();
            int h = getHeight();


            if (w <= 0 || h <= 0) {
                return;
            }


            Graphics2D g2 =
                    (Graphics2D) g.create();


            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );


            int arc = 20;


            RoundRectangle2D roundRect =
                    new RoundRectangle2D.Float(
                            0,
                            0,
                            w,
                            h,
                            arc,
                            arc
                    );


            g2.setColor(
                    PLACEHOLDER_GRAY
            );

            g2.fill(roundRect);


            if (photo != null) {

                g2.setClip(roundRect);

                g2.drawImage(
                        photo,
                        0,
                        0,
                        w,
                        h,
                        this
                );

                g2.setClip(null);
            }

            if (getModel().isRollover()) {

                g2.setColor(
                        new Color(
                                0,
                                0,
                                0,
                                60
                        )
                );

                g2.setClip(roundRect);

                g2.fillRect(
                        0,
                        0,
                        w,
                        h
                );

                g2.setClip(null);
            }


            if (displayName != null &&
                    !displayName.isEmpty()) {

                g2.setFont(
                        new Font(
                                "맑은 고딕",
                                Font.BOLD,
                                20
                        )
                );


                FontMetrics fm =
                        g2.getFontMetrics();


                int textX = 12;

                int textY =
                        h
                                - 12
                                - fm.getDescent();


                g2.setColor(
                        Color.BLACK
                );


                for (int dx = -1;
                     dx <= 1;
                     dx++) {

                    for (int dy = -1;
                         dy <= 1;
                         dy++) {

                        if (dx != 0 ||
                                dy != 0) {

                            g2.drawString(
                                    displayName,
                                    textX + dx,
                                    textY + dy
                            );
                        }
                    }
                }


                // 흰색 글자
                g2.setColor(
                        Color.WHITE
                );

                g2.drawString(
                        displayName,
                        textX,
                        textY
                );
            }


            g2.setColor(
                    new Color(
                            255,
                            255,
                            255,
                            220
                    )
            );

            g2.setStroke(
                    new BasicStroke(
                            1.5f
                    )
            );

            g2.draw(
                    new RoundRectangle2D.Float(
                            0.5f,
                            0.5f,
                            w - 1f,
                            h - 1f,
                            arc,
                            arc
                    )
            );


            g2.dispose();
        }
    }



    private static class RoundedScrollBarUI
            extends BasicScrollBarUI {

        private final Color thumbColor =
                new Color(
                        46,
                        117,
                        89,
                        170
                );


        @Override
        protected void configureScrollBarColors() {

            this.trackColor =
                    ThemeManager.CREAM_BG;
        }


        @Override
        protected JButton createDecreaseButton(
                int orientation) {

            return zeroSizeButton();
        }


        @Override
        protected JButton createIncreaseButton(
                int orientation) {

            return zeroSizeButton();
        }


        private JButton zeroSizeButton() {

            JButton btn =
                    new JButton();

            btn.setPreferredSize(
                    new Dimension(
                            0,
                            0
                    )
            );

            btn.setMinimumSize(
                    new Dimension(
                            0,
                            0
                    )
            );

            btn.setMaximumSize(
                    new Dimension(
                            0,
                            0
                    )
            );

            btn.setOpaque(false);

            return btn;
        }


        @Override
        protected void paintTrack(
                Graphics g,
                JComponent c,
                Rectangle trackBounds) {


            Graphics2D g2 =
                    (Graphics2D) g.create();

            g2.setColor(
                    ThemeManager.CREAM_BG
            );

            g2.fillRect(
                    trackBounds.x,
                    trackBounds.y,
                    trackBounds.width,
                    trackBounds.height
            );

            g2.dispose();
        }


        @Override
        protected void paintThumb(
                Graphics g,
                JComponent c,
                Rectangle thumbBounds) {

            if (thumbBounds.isEmpty()
                    || !c.isEnabled()) {

                return;
            }


            Graphics2D g2 =
                    (Graphics2D) g.create();


            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );


            g2.setColor(
                    thumbColor
            );


            int width =
                    thumbBounds.width - 4;

            int height =
                    thumbBounds.height - 4;


            if (width > 0 &&
                    height > 0) {

                g2.fillRoundRect(
                        thumbBounds.x + 2,
                        thumbBounds.y + 2,
                        width,
                        height,
                        8,
                        8
                );
            }


            g2.dispose();
        }
    }


    private int currentAdminId() {

        Integer id =
                SessionContext
                        .getInstance()
                        .getCurrentAdminId();


        if (id == null) {

            System.err.println(
                    "[WARNING] 로그인된 관리자 ID가 없습니다!"
            );

            return -1;
        }


        return id;
    }

    @Override
    public void addNotify() {

        super.addNotify();


        this.adminId =
                currentAdminId();


        System.out.println(
                "[DEBUG] ProfileSelectPanel addNotify() 실행 - 현재 적용된 adminId: "
                        + this.adminId
        );


        if (this.adminId != -1) {

            reloadCards(
                    memberService.getActiveMembers(
                            adminId
                    )
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "로그인 정보가 없습니다. 다시 로그인해주세요.",
                    "경고",
                    JOptionPane.WARNING_MESSAGE
            );

            mainFrame.showScreen(
                    "ADMIN_LOGIN"
            );
        }
    }
}