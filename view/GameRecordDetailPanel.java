package view;

import model.GameRecord; // 실제 게임 기록 모델
import service.GameRecordService; // DB에서 기록을 조회/삭제하는 서비스 클래스 (예시)

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * S-05 게임 기록 상세 조회 화면 (DB 연동 및 '날짜+G+game_id' 양식 적용)
 */
public class GameRecordDetailPanel extends JPanel {

    private final MainFrame mainFrame;
    private final GameRecordService recordService = new GameRecordService(); // DB 서비스 객체

    // 리스트 양식을 '날짜 + G + game_id (또는 recordId)' 형태로 다루기 위한 Wrapper 클래스 또는 String 형태 사용
    private final DefaultListModel<GameRecordItem> recordListModel = new DefaultListModel<>();
    private final JList<GameRecordItem> recordList = new JList<>(recordListModel);

    // 상세 정보를 표시할 컴포넌트들
    private final JLabel headerTitleLabel = new JLabel("게임을 선택해주세요", SwingConstants.CENTER);
    private final JLabel dateLabel = new JLabel("• 게임하신 날짜 : -");
    private final JLabel difficultyLabel = new JLabel("• 게임 난이도 : -");
    private final JLabel scoreLabel = new JLabel("• 게임 점수 : -");

    private GameRecordItem selectedRecordItem = null;

    // 현재 선택된 어르신의 ID (넘어온 record 객체에서 추출)
    private int currentSeniorId = 1;
    private final GameRecord initialTargetRecord; // 사용자가 클릭해서 넘어온 초기 기록

    public GameRecordDetailPanel(MainFrame mainFrame, GameRecord record) {
        this.mainFrame = mainFrame;
        this.initialTargetRecord = record;

        // 전달받은 record가 있다면 해당 기록의 어르신 ID를 설정
        if (record != null) {
            this.currentSeniorId = record.getSeniorId();
        }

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

        // 패널이 열릴 때 DB에서 데이터 로드 및 초기 선택 맞춤
        loadRecordsFromDB();
    }

    /** 왼쪽 게임 기록 리스트 패널 */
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

    /** 오른쪽 상세 정보 카드 및 버튼 패널 */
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
            if (mainFrame != null) {
                mainFrame.showScreen("GAME_RECORD"); // 목록 화면으로 이동
            }
        });

        deleteBtn.addActionListener(e -> onDeleteClicked());

        buttonRow.add(backBtn);
        buttonRow.add(deleteBtn);

        panel.add(buttonRow, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * DB에서 해당 회원의 게임 기록 목록을 가져와서
     * '날짜 + G + game_id' 양식으로 리스트 모델에 채우는 메서드
     */
    public void loadRecordsForSenior(int seniorId) {
        this.currentSeniorId = seniorId;
        loadRecordsFromDB();
    }

    private void loadRecordsFromDB() {
        recordListModel.clear();

        List<GameRecord> records = recordService.getRecordsOf(currentSeniorId);

        if (records != null && !records.isEmpty()) {
            GameRecordItem targetItem = null;

            for (GameRecord rec : records) {
                String displayText = rec.getRecordCode();
                GameRecordItem item = new GameRecordItem(rec, displayText);
                recordListModel.addElement(item);

                // 이전 화면에서 클릭하여 넘어온 기록과 일치한다면 해당 항목을 타겟으로 지정
                if (initialTargetRecord != null && rec.getRecordId().equals(initialTargetRecord.getRecordId())) {
                    targetItem = item;
                }
            }

            // 타겟이 있으면 해당 항목을 선택, 없으면 첫 번째 항목 선택
            if (targetItem != null) {
                recordList.setSelectedValue(targetItem, true);
            } else {
                recordList.setSelectedIndex(0);
            }
        } else {
            headerTitleLabel.setText("기록이 없습니다.");
            dateLabel.setText("• 게임하신 날짜 : -");
            difficultyLabel.setText("• 게임 난이도 : -");
            scoreLabel.setText("• 게임 점수 : -");
        }
    }

    private void updateDetailContent(GameRecordItem item) {
        GameRecord rec = item.getGameRecord();

        // 게임 종류 이름 매핑
        String gameTypeName = String.valueOf(rec.getGameType());
        headerTitleLabel.setText(gameTypeName);

        // 날짜 상세 포맷
        if (rec.getPlayDateTime() != null) {
            String formattedDate = rec.getPlayDateTime().format(DateTimeFormatter.ofPattern("yyyy년 M월 d일 a h시 m분"));
            dateLabel.setText("• 게임하신 날짜 : " + formattedDate);
        } else {
            dateLabel.setText("• 게임하신 날짜 : 정보 없음");
        }

        difficultyLabel.setText("• 게임 난이도 : " + rec.getDifficulty());
        scoreLabel.setText("• 게임 점수 : " + rec.getScore() + "점");
    }

    private void onDeleteClicked() {
        if (selectedRecordItem == null) {
            JOptionPane.showMessageDialog(this, "삭제할 게임 기록을 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "선택한 게임 기록을 삭제하시겠습니까?", "기록 삭제", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String recordId = selectedRecordItem.getGameRecord().getRecordId();
                recordService.deleteRecord(recordId);

                // 화면 리스트 모델에서 제거 및 선택 초기화
                recordListModel.removeElement(selectedRecordItem);
                selectedRecordItem = null;

                JOptionPane.showMessageDialog(this, "기록이 삭제되었습니다.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "기록 삭제 중 오류가 발생했습니다: " + e.getMessage(), "오류", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** 리스트에 객체를 담기 위한 내부 Wrapper 클래스 (toString()이 JList에 표시됨) */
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
}