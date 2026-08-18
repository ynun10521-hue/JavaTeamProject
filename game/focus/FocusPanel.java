package game.focus;
 
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
 
public class FocusPanel {
	 
    private static final Color COLOR_MAIN = new Color(46, 117, 89);
    private static final Color COLOR_MAIN_DARK = COLOR_MAIN.darker();
    private static final Color COLOR_BG = new Color(250, 248, 242);
    private static final Color COLOR_CARD = new Color(235, 230, 220);
    private static final Color COLOR_BORDER = new Color(219, 219, 219);
    private static final Color COLOR_TEXT = new Color(0x2b, 0x2b, 0x28);
    private static final Color COLOR_WARN = new Color(234, 176, 176);
    private static final Color COLOR_CORRECT = new Color(192, 227, 189);
    private static final Color COLOR_OUTER_BG = new Color(230, 228, 222);
 
    private static final Color DIFF_EASY = new Color(192, 227, 189);
    private static final Color DIFF_NORMAL = new Color(249, 227, 179);
    private static final Color DIFF_HARD = new Color(234, 176, 176);
 
    private static final int ARC_LARGE = 40;
    private static final int ARC_MID = 22;
    private static final int ARC_SMALL = 14;
 
    private enum Difficulty {
        EASY("쉬움", 3, 30, 10, DIFF_EASY),
        NORMAL("보통", 4, 30, 15, DIFF_NORMAL),
        HARD("어려움", 5, 25, 20, DIFF_HARD);
 
        final String label;
        final int gridSize;
        final int timeLimitSec;
        final int targetCount;
        final Color color;
 
        Difficulty(String label, int gridSize, int timeLimitSec, int targetCount, Color color) {
            this.label = label;
            this.gridSize = gridSize;
            this.timeLimitSec = timeLimitSec;
            this.targetCount = targetCount;
            this.color = color;
        }
    }
 
    private static final int SCORE_CORRECT = 10;
    private static final int SCORE_WRONG = -5;
    private static final double TARGET_REFILL_CHANCE = 0.20;
 
    private static final String[][] ITEM_POOL = {
            {"사과", "/images/apple.png"}, {"바나나", "/images/banana.png"}, {"맥주", "/images/beer.png"},
            {"비빔밥", "/images/bibimbap.png"}, {"치킨", "/images/chicken.png"}, {"커피", "/images/coffee.png"},
            {"햄버거", "/images/hamberger.png"}, {"라면", "/images/ramen.png"}, {"소주", "/images/soju.png"}, {"수박", "/images/watermelon.png"}
    };
 
    private final JPanel cardContent = new JPanel(new CardLayout());
    private final Runnable onExit;
    private final Random random = new Random();
    private final Map<Difficulty, Integer> highScoreMap = new HashMap<>();
 
    private Difficulty difficulty = Difficulty.NORMAL;
    private String targetName;
    private String targetImagePath;
    private RoundedTileButton[] tiles;
    private String[] tileName;
    private int score = 0;
    private int correctCount = 0;
    private int wrongCount = 0;
    private int timeLeft;
    private Timer countdownTimer;
    private boolean cleared = false;
    private int targetsSpawnedSoFar; // 지금까지 판에 등장시킨 목표그림 누적 개수(스폰 총량 제한용)
 
    private JLabel guideLabel;
    private JLabel targetImageLabel;
    private JLabel clockLabel;
    private JLabel statusLabel;
    private JPanel gridPanel;
 
    private RoundedLabel resultDifficultyBadge;
    private ScoreRecordChart resultChart;
 
    public FocusPanel(Runnable onExit) {
        this.onExit = onExit;
        cardContent.setOpaque(false);
        cardContent.add(buildIntroCard(), "INTRO");
        cardContent.add(buildDifficultyCard(), "DIFFICULTY");
        cardContent.add(buildPlayCard(), "PLAY");
        cardContent.add(buildResultCard(), "RESULT");
    }
 
    public JPanel getPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(COLOR_OUTER_BG);
        outer.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
 
        RoundedPanel roundedCard = new RoundedPanel(COLOR_BG, COLOR_CARD, 3, ARC_LARGE);
        roundedCard.setLayout(new BorderLayout());
        roundedCard.add(cardContent, BorderLayout.CENTER);
 
        outer.add(roundedCard, BorderLayout.CENTER);
        return outer;
    }
 
    private void showCard(String name) {
        ((CardLayout) cardContent.getLayout()).show(cardContent, name);
    }
 
    private static class RoundedPanel extends JPanel {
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
 
    private static class RoundedLabel extends JLabel {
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
 
    /** 점수/신기록을 함께 그리는 막대그래프 (얇은 막대 + 공통 축선 + 연결선) */
    private static class ScoreRecordChart extends JPanel {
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
 
            int barW1 = drawBarRow(g2, "점수", scoreVal, chartStartX, row1Y, chartMaxWidth, axisX);
            int barW2 = drawBarRow(g2, "신기록", recordVal, chartStartX, row2Y, chartMaxWidth, axisX);
 
            // 공통 축(세로) 선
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
 
        // 얇은 막대 + 끝에서 축까지 이어지는 연결선 + 값 숫자. 그린 막대의 실제 너비를 반환 
        private int drawBarRow(Graphics2D g2, String label, int value, int startX, int centerY, int maxWidth, int axisX) {
            double ratio = Math.max(0, Math.min(1.0, value / (double) maxVal));
            int barW = Math.max(4, (int) (maxWidth * ratio));
            int barY = centerY - BAR_HEIGHT / 2;
 
            g2.setColor(barColor);
            g2.fillRoundRect(startX, barY, barW, BAR_HEIGHT, BAR_ARC, BAR_ARC);
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Color.BLACK);
            g2.drawRoundRect(startX, barY, barW, BAR_HEIGHT, BAR_ARC, BAR_ARC);
 
            // 막대 끝 ~ 공통 축까지 이어지는 얇은 연결선
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(startX + barW, centerY, axisX, centerY);
 
            // 값 숫자 (축 바로 오른쪽)
            g2.setFont(new Font("맑은 고딕", Font.BOLD, 30));
            g2.setColor(COLOR_TEXT);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(String.valueOf(value), axisX + 14, centerY + fm.getAscent() / 2 - 2);
 
            return barW;
        }
    }
 
    private static class RoundedButton extends JButton {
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
 
    private static class RoundedTileButton extends JButton {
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
 
    private JPanel buildIntroCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(90, 90, 90, 90));
 
        JLabel title = new JLabel("집중력 향상 | 집중 타겟", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 58));
        title.setForeground(COLOR_TEXT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));
 
        JLabel rule = new JLabel(
                "<html><center>집중 타겟은 제시된 그림과 <br>같은 그림을 <b>모두</b> 선택하는 게임!<br><br>"
                        + "제한 시간 안에 목표 개수를 다 찾으면 <b>성공!</center></html>",
                SwingConstants.CENTER);
        rule.setFont(new Font("맑은 고딕", Font.PLAIN, 40));
        rule.setForeground(COLOR_TEXT);
 
        JPanel ruleWrap = new JPanel(new GridBagLayout());
        ruleWrap.setOpaque(false);
        ruleWrap.add(rule);
 
        RoundedButton startBtn = new RoundedButton("게임시작", COLOR_MAIN, Color.WHITE);
        startBtn.setFont(new Font("맑은 고딕", Font.BOLD, 38));
        startBtn.setBorder(BorderFactory.createEmptyBorder(26, 70, 26, 70));
 
        startBtn.addActionListener(e -> showCard("DIFFICULTY"));
 
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
        bottom.add(startBtn);
 
        panel.add(title, BorderLayout.NORTH);
        panel.add(ruleWrap, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }
 
    private JPanel buildDifficultyCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 40));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(50, 60, 60, 60));
 
        JLabel title = new JLabel("난이도를 선택하세요!", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 34));
        title.setForeground(COLOR_TEXT);
 
        JPanel cardRow = new JPanel(new GridLayout(1, 3, 24, 0));
        cardRow.setOpaque(false);
        for (Difficulty d : Difficulty.values()) {
            cardRow.add(buildDifficultyCardButton(d));
        }
 
        panel.add(title, BorderLayout.NORTH);
        panel.add(cardRow, BorderLayout.CENTER);
        return panel;
    }
 
    private JComponent buildDifficultyCardButton(Difficulty d) {
        RoundedPanel card = new RoundedPanel(d.color, Color.BLACK, 2, ARC_MID);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(200, 250));
 
        JLabel topText = new JLabel(d.label, SwingConstants.CENTER);
        topText.setFont(new Font("맑은 고딕", Font.BOLD, 32));
        topText.setForeground(COLOR_TEXT);
        topText.setPreferredSize(new Dimension(100, 90));
 
        JPanel divider = new JPanel();
        divider.setOpaque(true);
        divider.setBackground(Color.BLACK);
        divider.setPreferredSize(new Dimension(100, 2));
 
        JLabel bottomText = new JLabel("<html><center>타일개수<br><span style='font-size:40px;'><b>"
                + d.gridSize + " X " + d.gridSize + "</b></span></center><br></html>", SwingConstants.CENTER);
        bottomText.setFont(new Font("맑은 고딕", Font.PLAIN, 30));
        bottomText.setForeground(COLOR_TEXT);
 
        JLabel infoText = new JLabel(d.timeLimitSec + "초 | " + d.targetCount + "개", SwingConstants.CENTER);
        infoText.setFont(new Font("맑은 고딕", Font.BOLD, 25));
        infoText.setForeground(COLOR_TEXT);
 
        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(topText, BorderLayout.CENTER);
        topWrap.add(divider, BorderLayout.SOUTH);
 
        // 타일개수 + 시간|개수 텍스트를 딱 붙여서 쌓음 (BoxLayout -> 필요한 높이만 차지)
        bottomText.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoText.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(bottomText);
        textStack.add(infoText);
 
     // 스택을 GridBagLayout으로 감싸서 남는 공간 안에서 위아래/좌우 모두 정중앙에 오게 함
        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(textStack);
 
        card.add(topWrap, BorderLayout.NORTH);
        card.add(centerWrap, BorderLayout.CENTER);
 
        JButton wrapperBtn = new JButton();
        wrapperBtn.setLayout(new BorderLayout());
        wrapperBtn.add(card, BorderLayout.CENTER);
        wrapperBtn.setBorder(BorderFactory.createEmptyBorder());
        wrapperBtn.setContentAreaFilled(false);
        wrapperBtn.setOpaque(false);
        wrapperBtn.addActionListener(e -> {
            difficulty = d;
            startGame();
        });
        return wrapperBtn;
    }
 
    private JPanel buildPlayCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 40, 30, 40));
 
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
 
        guideLabel = new JLabel("", SwingConstants.CENTER);
        guideLabel.setFont(new Font("맑은 고딕", Font.BOLD, 26));
        guideLabel.setForeground(COLOR_TEXT);
 
        clockLabel = new JLabel("남은시간: 30", SwingConstants.RIGHT);
        clockLabel.setFont(new Font("맑은 고딕", Font.BOLD, 26));
        clockLabel.setForeground(COLOR_TEXT);
 
        statusLabel = new JLabel("", SwingConstants.RIGHT);
        statusLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 15));
        statusLabel.setForeground(COLOR_MAIN_DARK);
        statusLabel.setPreferredSize(new Dimension(260, 20)); // 게임 중 텍스트 길이 변화에도 폭 고정
 
        JPanel clockBox = new JPanel(new GridLayout(2, 1));
        clockBox.setOpaque(false);
        clockBox.add(clockLabel);
        clockBox.add(statusLabel);
 
        // 왼쪽 스페이서를 clockBox의 실제 측정 너비로 정확히 맞춰서, 한 줄 안에서도 안내문구가 정중앙에 오게 함
        Dimension clockPref = clockBox.getPreferredSize();
        JPanel leftSpacer = new JPanel();
        leftSpacer.setOpaque(false);
        leftSpacer.setPreferredSize(new Dimension(clockPref.width, 1));
 
        top.add(guideLabel, BorderLayout.CENTER);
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
 
        panel.add(topWrap, BorderLayout.NORTH);
        panel.add(gridPanel, BorderLayout.CENTER);
        return panel;
    }
 
    private JPanel buildResultCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 40));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(60, 70, 60, 70));
 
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
        retryBtn.addActionListener(e -> startGame());
 
        RoundedButton otherGameBtn = new RoundedButton("다른 게임", COLOR_MAIN, Color.WHITE);
        otherGameBtn.addActionListener(e -> {
            if (onExit != null) onExit.run();
        });
 
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        bottom.setOpaque(false);
        bottom.add(retryBtn);
        bottom.add(otherGameBtn);
 
        panel.add(center, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }
 
    private void startGame() {
        score = 0;
        correctCount = 0;
        wrongCount = 0;
        timeLeft = difficulty.timeLimitSec;
        cleared = false;
        targetsSpawnedSoFar = 0;
 
        int gridSize = difficulty.gridSize;
        int cellCount = gridSize * gridSize;
        tiles = new RoundedTileButton[cellCount];
        tileName = new String[cellCount];
 
        String[] targetItem = ITEM_POOL[random.nextInt(ITEM_POOL.length)];
        targetName = targetItem[0];
        targetImagePath = targetItem[1];
 
        ImageIcon bigTargetIcon = getItemIcon(targetImagePath, 90, 90);
        targetImageLabel.setIcon(bigTargetIcon);
        guideLabel.setText(targetName + particleEulReul(targetName) + " 모두 찾으세요!");
 
        updateStatusLabel();
 
        gridPanel.removeAll();
        gridPanel.setLayout(new GridLayout(gridSize, gridSize, 12, 12));
        for (int i = 0; i < cellCount; i++) {
            RoundedTileButton tile = new RoundedTileButton();
            final int index = i;
            tile.addActionListener(e -> onTileClicked(index));
            tiles[i] = tile;
            gridPanel.add(tile);
        }
 
        // 처음 등장시킬 목표그림 개수: 쉬움은 1개, 보통/어려움은 1~3개 (단, 총 스폰 예산=targetCount를 넘지 않게)
        int initialSpawnCount = (difficulty == Difficulty.EASY) ? 1 : (1 + random.nextInt(2));
        initialSpawnCount = Math.min(initialSpawnCount, difficulty.targetCount);
 
        List<Integer> targetIndices = new ArrayList<>();
        while (targetIndices.size() < initialSpawnCount) {
            int randIdx = random.nextInt(cellCount);
            if (!targetIndices.contains(randIdx)) {
                targetIndices.add(randIdx);
            }
        }
        targetsSpawnedSoFar += targetIndices.size();
 
        for (int i = 0; i < cellCount; i++) {
            assignRandomItemToTile(i, targetIndices.contains(i));
        }
        ensureAtLeastOneTarget();
 
        gridPanel.revalidate();
        gridPanel.repaint();
 
        updateClockLabel();
 
        if (countdownTimer != null && countdownTimer.isRunning()) {
            countdownTimer.stop();
        }
        countdownTimer = new Timer(1000, e -> {
            timeLeft--;
            updateClockLabel();
            if (timeLeft <= 0) {
                countdownTimer.stop();
                cleared = false;
                showResult();
            }
        });
        countdownTimer.start();
 
        showCard("PLAY");
    }
 
    private ImageIcon getItemIcon(String path, int width, int height) {
        java.net.URL imgURL = getClass().getResource(path);
        if (imgURL != null) {
            ImageIcon icon = new ImageIcon(imgURL);
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } else {
            System.err.println("이미지를 찾을 수 없습니다: " + path);
            return null;
        }
    }
 
    private void assignRandomItemToTile(int index, boolean forceTarget) {
        String name;
        String imagePath;
        int gridSize = difficulty.gridSize;
 
        if (forceTarget) {
            name = targetName;
            imagePath = targetImagePath;
        } else {
            String[] item;
            int attempts = 0;
            do {
                item = ITEM_POOL[random.nextInt(ITEM_POOL.length)];
                name = item[0];
                imagePath = item[1];
                attempts++;
            } while (name.equals(targetName) || (isAdjacentDuplicate(index, name, gridSize) && attempts < 20));
        }
 
        tileName[index] = name;
        int iconSize = 80 - (gridSize - 3) * 15;
        ImageIcon icon = getItemIcon(imagePath, iconSize, iconSize);
 
        tiles[index].setText("");
        tiles[index].setIcon(icon);
        tiles[index].setBackground(COLOR_CARD);
    }
 
    private boolean isAdjacentDuplicate(int index, String candidateName, int gridSize) {
        int row = index / gridSize;
        int col = index % gridSize;
        int[] dRow = {-1, 1, 0, 0};
        int[] dCol = {0, 0, -1, 1};
        for (int i = 0; i < 4; i++) {
            int adjRow = row + dRow[i];
            int adjCol = col + dCol[i];
            if (adjRow >= 0 && adjRow < gridSize && adjCol >= 0 && adjCol < gridSize) {
                int adjIndex = adjRow * gridSize + adjCol;
                if (tileName[adjIndex] != null && candidateName.equals(tileName[adjIndex])) {
                    return true;
                }
            }
        }
        return false;
    }
 
    private void ensureAtLeastOneTarget() {
        int currentTargetCount = 0;
        for (String name : tileName) {
            if (targetName.equals(name)) currentTargetCount++;
        }
        int budget = difficulty.targetCount + wrongCount;
        if (currentTargetCount == 0 && tileName.length > 0 && targetsSpawnedSoFar < budget) {
            assignRandomItemToTile(random.nextInt(tileName.length), true);
            targetsSpawnedSoFar++;
        }
    }
 
    private void onTileClicked(int index) {
        if (countdownTimer == null || !countdownTimer.isRunning()) return;
 
        boolean isCorrect = targetName.equals(tileName[index]);
        if (isCorrect) {
            score += SCORE_CORRECT;
            correctCount++;
        } else {
            score = Math.max(0, score + SCORE_WRONG);
            wrongCount++;
        }
        updateStatusLabel();
 
        // 1) 먼저 정답=초록 / 오답=빨강(분홍) 색으로 잠깐 표시
        RoundedTileButton clicked = tiles[index];
        clicked.setBackground(isCorrect ? COLOR_CORRECT : COLOR_WARN);
        clicked.setEnabled(false);
 
        // 2) 플래시가 눈에 보인 뒤(300ms) 처리 — 오답이면 타일은 그대로 두고, 정답일 때만 갱신
        Timer flashTimer = new Timer(300, e -> {
            clicked.setEnabled(true);
 
            if (!isCorrect) {
                // 오답: 배경 원래대로 되돌리고, 다른(정답이 아닌) 그림으로만 교체 (새 정답 스폰은 없음)
                assignRandomItemToTile(index, false);
                return;
            }
 
            if (correctCount >= difficulty.targetCount) {
                countdownTimer.stop();
                cleared = true;
                showResult();
                return;
            }
 
            // 클릭한 칸은 함정 그림으로 비움 (같은 자리에 다시 정답이 뜨는 건 아래 스폰 로직이 담당)
            assignRandomItemToTile(index, false);
 
            // 목표(정답) 그림을 새로 몇 개 더 등장시킬지 결정
            // 총 스폰 예산 = 목표 개수(targetCount) + 지금까지 틀린 횟수(wrongCount) -> 안 틀리면 딱 목표개수만큼만 등장
            int budget = difficulty.targetCount + wrongCount;
            int remainingBudget = budget - targetsSpawnedSoFar;
            if (remainingBudget > 0) {
                int desired = (difficulty == Difficulty.EASY) ? 1 : (1 + random.nextInt(2)); // 쉬움=1개, 보통/어려움=1~2개
                int spawnCount = Math.min(desired, remainingBudget);
 
                List<Integer> chosen = new ArrayList<>();
                int guard = 0;
                while (chosen.size() < spawnCount && guard < 50) {
                    int r = random.nextInt(tileName.length);
                    if (!targetName.equals(tileName[r]) && !chosen.contains(r)) {
                        chosen.add(r);
                        assignRandomItemToTile(r, true); // 목표 그림으로 강제 지정
                    }
                    guard++;
                }
                targetsSpawnedSoFar += chosen.size();
            }
 
            ensureAtLeastOneTarget();
        });
        flashTimer.setRepeats(false);
        flashTimer.start();
    }
 
    // 단어의 마지막 글자 받침 유무로 "을"/"를" 조사를 판별
    private String particleEulReul(String word) {
        if (word == null || word.isEmpty()) return "을";
        char last = word.charAt(word.length() - 1);
        if (last >= 0xAC00 && last <= 0xD7A3) {
            int batchim = (last - 0xAC00) % 28;
            return batchim == 0 ? "를" : "을";
        }
        return "을";
    }
 
    private void updateClockLabel() {
        clockLabel.setText("남은시간: " + timeLeft);
    }
 
    private void updateStatusLabel() {
        statusLabel.setText("점수 " + score + " · " + correctCount + "/" + difficulty.targetCount + " 찾음 · 오답 " + wrongCount);
    }
 
    private void showResult() {
        // 난이도 상관없이 항상 100점 만점으로 환산 (해당 난이도에서 낼 수 있는 이론상 최고 원점수 대비 비율)
        int maxRawForDifficulty = difficulty.targetCount * SCORE_CORRECT;
        int displayScore = Math.max(0, Math.min(100, Math.round(score * 100f / maxRawForDifficulty)));
 
        int previousHighScore = highScoreMap.getOrDefault(difficulty, 0);
        int highScore = Math.max(previousHighScore, displayScore);
        highScoreMap.put(difficulty, highScore);
 
        resultDifficultyBadge.setText("난이도 " + difficulty.label);
        resultDifficultyBadge.setBg(difficulty.color);
 
        // 막대그래프 축은 항상 100점 고정
        resultChart.setValues(displayScore, highScore, 100, difficulty.color);
 
        showCard("RESULT");
    }
 
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("인지마루 v1.0");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1160, 900);
            frame.setLocationRelativeTo(null);
 
            FocusPanel game = new FocusPanel(
                    () -> JOptionPane.showMessageDialog(frame, "게임 선택 화면(S-12)으로 이동 (아직 미구현)")
            );
            frame.setContentPane(game.getPanel());
            frame.setVisible(true);
        });
    }
}
