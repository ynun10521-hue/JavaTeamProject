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
        // 1. 전체를 감싸는 패널을 BoxLayout (세로 방향)으로 설정
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        // 2. 상세 카드 생성 (RoundedPanel)
        ThemeManager.RoundedPanel detailCard = new ThemeManager.RoundedPanel(
                Color.WHITE, new Color(210, 205, 195), 2, 16);
        detailCard.setLayout(new BorderLayout());
        detailCard.setPreferredSize(new Dimension(460, 310)); // 높이를 버튼 공간에 맞춰 살짝 조절
        detailCard.setMaximumSize(new Dimension(460, 310));
        detailCard.setAlignmentX(Component.CENTER_ALIGNMENT); // 가운데 정렬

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
        cardBody.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 20));

        Font contentFont = ThemeManager.bodyFont(18);
        dateLabel.setFont(contentFont);
        difficultyLabel.setFont(contentFont);
        scoreLabel.setFont(contentFont);

        cardBody.add(dateLabel);
        cardBody.add(Box.createVerticalStrut(15));
        cardBody.add(difficultyLabel);
        cardBody.add(Box.createVerticalStrut(15));
        cardBody.add(scoreLabel);

        detailCard.add(cardBody, BorderLayout.CENTER);

        // 3. 상세 카드를 메인 패널에 추가
        panel.add(detailCard);
        panel.add(Box.createVerticalStrut(15)); // 카드와 버튼 사이 간격

        // 4. 첫 번째 버튼 행 (돌아가기, 활성화)
        JPanel buttonRow1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonRow1.setOpaque(false);
        buttonRow1.setAlignmentX(Component.CENTER_ALIGNMENT);

        ThemeManager.RoundedButton backBtn = greenButton("돌아가기");
        ThemeManager.RoundedButton activateBtn = new ThemeManager.RoundedButton("활성화", ThemeManager.MAIN_GREEN, Color.WHITE);
        activateBtn.setFont(ThemeManager.titleFont(16));

        backBtn.addActionListener(e -> {
            mainFrame.showScreen("GAME_RECORD");
        });
        activateBtn.addActionListener(e -> onActivateClicked());

        buttonRow1.add(backBtn);
        buttonRow1.add(activateBtn);
        panel.add(buttonRow1);

        panel.add(Box.createVerticalStrut(10)); // 버튼 행 사이 간격

        // 5. 두 번째 버튼 행 (비활성화, 삭제)
        JPanel buttonRow2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonRow2.setOpaque(false);
        buttonRow2.setAlignmentX(Component.CENTER_ALIGNMENT);

        ThemeManager.RoundedButton inactivateBtn = new ThemeManager.RoundedButton("비활성화", new Color(180, 160, 140), Color.WHITE);
        inactivateBtn.setFont(ThemeManager.titleFont(16));
        ThemeManager.RoundedButton deleteBtn = new ThemeManager.RoundedButton("삭제", ThemeManager.MAIN_GREEN_DARK, Color.WHITE);
        deleteBtn.setFont(ThemeManager.titleFont(16));

        inactivateBtn.addActionListener(e -> onInactivateClicked());
        deleteBtn.addActionListener(e -> onDeleteClicked());

        buttonRow2.add(inactivateBtn);
        buttonRow2.add(deleteBtn);
        panel.add(buttonRow2);

        return panel;
    }

    private ThemeManager.RoundedButton greenButton(String text) {
        ThemeManager.RoundedButton btn = new ThemeManager.RoundedButton(text, ThemeManager.MAIN_GREEN, Color.WHITE);
        btn.setFont(ThemeManager.titleFont(16));
        return btn;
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
            String statusText = rec.isValid() ? "[활성] " : "[비활성] ";
            GameRecordItem item = new GameRecordItem(rec, statusText + rec.getRecordCode());
            recordListModel.addElement(item);

            if (initialTargetRecord != null && rec.getRecordId().equals(initialTargetRecord.getRecordId())) {
                targetItem = item;
            }
        }

        if (selectedRecordItem != null) {
            for (int i = 0; i < recordListModel.getSize(); i++) {
                GameRecordItem item = recordListModel.getElementAt(i);
                if (item.getGameRecord().getRecordId().equals(selectedRecordItem.getGameRecord().getRecordId())) {
                    targetItem = item;
                    break;
                }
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

    // 활성화 버튼 로직
    private void onActivateClicked() {
        if (selectedRecordItem == null) {
            JOptionPane.showMessageDialog(this, "활성화할 게임 기록을 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }

        GameRecord record = selectedRecordItem.getGameRecord();
        if (record.isValid()) {
            JOptionPane.showMessageDialog(this, "이미 활성화된 기록입니다.", "알림", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            recordService.updateRecordStatus(record.getRecordId(), true); // DB 업데이트
            loadRecordsFromDB(); // 💡 내 화면 새로고침
            GameRecordListPanel.refreshCurrentInstance(); // 💡 목록 화면 새로고침
            JOptionPane.showMessageDialog(this, "기록이 활성화되었습니다.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "오류가 발생했습니다: " + e.getMessage(), "오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onInactivateClicked() {
        if (selectedRecordItem == null) {
            JOptionPane.showMessageDialog(this, "비활성화할 게임 기록을 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }

        GameRecord record = selectedRecordItem.getGameRecord();
        if (!record.isValid()) {
            JOptionPane.showMessageDialog(this, "이미 비활성화된 기록입니다.", "알림", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            recordService.updateRecordStatus(record.getRecordId(), false); // DB 업데이트
            loadRecordsFromDB(); // 💡 내 화면 새로고침
            GameRecordListPanel.refreshCurrentInstance(); // 💡 목록 화면 새로고침
            JOptionPane.showMessageDialog(this, "기록이 비활성화되었습니다.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "오류가 발생했습니다: " + e.getMessage(), "오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDeleteClicked() {
        if (selectedRecordItem == null) {
            JOptionPane.showMessageDialog(this, "삭제할 게임 기록을 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "선택한 게임 기록을 삭제하시겠습니까?", "기록 삭제", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                recordService.deleteRecord(selectedRecordItem.getGameRecord().getRecordId());
                selectedRecordItem = null;
                loadRecordsFromDB();
                GameRecordListPanel.refreshCurrentInstance();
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