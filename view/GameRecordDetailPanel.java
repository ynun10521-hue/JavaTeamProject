package view;

import model.GameRecord;
import model.GameType;
import service.GameRecordService;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static model.GameType.*;

public class GameRecordDetailPanel extends JPanel {

    private final MainFrame mainFrame;
    private final GameRecordService recordService = new GameRecordService();

    private final DefaultListModel<GameRecordItem> recordListModel = new DefaultListModel<>();
    private final JList<GameRecordItem> recordList = new JList<>(recordListModel);

    private final JLabel headerTitleLabel = new JLabel("게임을 선택해주세요", SwingConstants.CENTER);
    private final JLabel dateLabel = new JLabel("• 게임하신 날짜 : -");
    private final JLabel difficultyLabel = new JLabel("• 게임 난이도 : -");
    private final JLabel scoreLabel = new JLabel("• 게임 점수 : -");

    private GameRecordItem selectedRecordItem;
    private int currentSeniorId;
    private final GameRecord initialTargetRecord;

    public GameRecordDetailPanel(MainFrame mainFrame, GameRecord record) {
        this.mainFrame = mainFrame;
        this.initialTargetRecord = record;
        this.currentSeniorId = (record != null) ? record.getSeniorId() : 1;

        setLayout(new GridBagLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BorderLayout(40, 0));
        card.setBorder(BorderFactory.createEmptyBorder(32, 40, 32, 40));

        card.add(buildLeftListPanel(), BorderLayout.WEST);
        card.add(buildRightDetailCard(), BorderLayout.CENTER);
        add(card);

        loadRecordsFromDB();
    }

    private JPanel buildLeftListPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel title = new JLabel("--------------------게임기록--------------------", SwingConstants.CENTER);
        title.setFont(ThemeManager.titleFont(16));
        title.setForeground(ThemeManager.TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(8));

        recordList.setFont(ThemeManager.bodyFont(18));
        recordList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && recordList.getSelectedValue() != null) {
                selectedRecordItem = recordList.getSelectedValue();
                updateDetailContent(selectedRecordItem);
            }
        });

        JScrollPane scrollPane = new JScrollPane(recordList);
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        scrollPane.setPreferredSize(new Dimension(320, 360));
        scrollPane.setMaximumSize(new Dimension(320, 360));
        panel.add(scrollPane);

        return panel;
    }

    private JPanel buildRightDetailCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        ThemeManager.RoundedPanel detailCard = new ThemeManager.RoundedPanel(
                Color.WHITE, new Color(210, 205, 195), 2, 16);
        detailCard.setLayout(new BorderLayout());
        detailCard.setPreferredSize(new Dimension(460, 360));
        detailCard.setMaximumSize(new Dimension(460, 360));

        JPanel cardTop = new JPanel(new BorderLayout());
        cardTop.setOpaque(false);
        headerTitleLabel.setFont(ThemeManager.titleFont(24));
        headerTitleLabel.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));
        cardTop.add(headerTitleLabel, BorderLayout.CENTER);

        JSeparator separator = new JSeparator();
        separator.setForeground(Color.LIGHT_GRAY);
        cardTop.add(separator, BorderLayout.SOUTH);
        detailCard.add(cardTop, BorderLayout.NORTH);

        JPanel cardBody = new JPanel();
        cardBody.setLayout(new BoxLayout(cardBody, BoxLayout.Y_AXIS));
        cardBody.setOpaque(false);
        cardBody.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 20));

        Font contentFont = ThemeManager.bodyFont(18);
        dateLabel.setFont(contentFont);
        difficultyLabel.setFont(contentFont);
        scoreLabel.setFont(contentFont);

        cardBody.add(dateLabel);
        cardBody.add(Box.createVerticalStrut(20));
        cardBody.add(difficultyLabel);
        cardBody.add(Box.createVerticalStrut(20));
        cardBody.add(scoreLabel);

        detailCard.add(cardBody, BorderLayout.CENTER);
        panel.add(detailCard, BorderLayout.CENTER);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        buttonRow.setOpaque(false);

        ThemeManager.RoundedButton backBtn = new ThemeManager.RoundedButton("돌아가기", ThemeManager.MAIN_GREEN, Color.WHITE);
        ThemeManager.RoundedButton deleteBtn = new ThemeManager.RoundedButton("삭제", ThemeManager.MAIN_GREEN_DARK, Color.WHITE);
        backBtn.setFont(ThemeManager.titleFont(18));
        deleteBtn.setFont(ThemeManager.titleFont(18));

        backBtn.addActionListener(e -> {
            if (mainFrame != null) mainFrame.showScreen("GAME_RECORD");
        });
        deleteBtn.addActionListener(e -> onDeleteClicked());

        buttonRow.add(backBtn);
        buttonRow.add(deleteBtn);
        panel.add(buttonRow, BorderLayout.SOUTH);

        return panel;
    }

    public void loadRecordsForSenior(int seniorId) {
        this.currentSeniorId = seniorId;
        loadRecordsFromDB();
    }

    private void loadRecordsFromDB() {
        recordListModel.clear();
        List<GameRecord> records = recordService.getRecordsOf(currentSeniorId);

        if (records == null || records.isEmpty()) {
            headerTitleLabel.setText("기록이 없습니다.");
            dateLabel.setText("• 게임하신 날짜 : -");
            difficultyLabel.setText("• 게임 난이도 : -");
            scoreLabel.setText("• 게임 점수 : -");
            return;
        }

        GameRecordItem targetItem = null;
        for (GameRecord rec : records) {
            GameRecordItem item = new GameRecordItem(rec, rec.getRecordCode());
            recordListModel.addElement(item);

            if (initialTargetRecord != null && rec.getRecordId().equals(initialTargetRecord.getRecordId())) {
                targetItem = item;
            }
        }

        recordList.setSelectedValue(targetItem != null ? targetItem : recordListModel.getElementAt(0), true);
    }

    private void updateDetailContent(GameRecordItem item) {
        GameRecord rec = item.getGameRecord();
        headerTitleLabel.setText(gameTypeToName(rec.getGameType()));

        String formattedDate = (rec.getPlayDateTime() != null)
                ? rec.getPlayDateTime().format(DateTimeFormatter.ofPattern("yyyy년 M월 d일 a h시 m분"))
                : "정보 없음";

        dateLabel.setText("• 게임하신 날짜 : " + formattedDate);
        difficultyLabel.setText("• 게임 난이도 : " + rec.getDifficulty());
        scoreLabel.setText("• 게임 점수 : " + rec.getScore() + "점");
    }

    private void onDeleteClicked() {
        if (selectedRecordItem == null) {
            JOptionPane.showMessageDialog(this, "삭제할 게임 기록을 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "선택한 게임 기록을 삭제하시겠습니까?", "기록 삭제", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                recordService.deleteRecord(selectedRecordItem.getGameRecord().getRecordId());
                recordListModel.removeElement(selectedRecordItem);
                selectedRecordItem = null;
                JOptionPane.showMessageDialog(this, "기록이 삭제되었습니다.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "오류가 발생했습니다: " + e.getMessage(), "오류", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static class GameRecordItem {
        private final GameRecord gameRecord;
        private final String displayString;

        public GameRecordItem(GameRecord gameRecord, String displayString) {
            this.gameRecord = gameRecord;
            this.displayString = displayString;
        }

        public GameRecord getGameRecord() {
            return gameRecord;
        }

        @Override
        public String toString() {
            return displayString;
        }
    }

    private String gameTypeToName(GameType gameType){
        if (gameType == null) return "G0";
        return switch (gameType) {
            case FOCUS_TARGET -> "집중 타겟";
            case MART_SHOPPING -> "마트에서 장보기";
            case WORD_MATCH -> "낱말 초성카드 맞추기";
            case CARD_MATCH -> "그림카드 짝맞추기";
            case FLAG_GAME -> "청기 백기";
            case CHANGE_GIVING -> "거스름돈 주기";
        };
    }

}