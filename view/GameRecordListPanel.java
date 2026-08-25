package view;

import model.Elder;
import model.GameRecord;
import service.GameRecordService;
import service.MemberService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * S-04 게임 기록 관리 화면 (목록 조회 및 DB 연동)
 */
public class GameRecordListPanel extends JPanel {

    private final MainFrame mainFrame;
    private final MemberService memberService = new MemberService();
    private final GameRecordService recordService = new GameRecordService();

    private final DefaultListModel<Elder> activeModel = new DefaultListModel<>();
    private final DefaultListModel<Elder> inactiveModel = new DefaultListModel<>();
    private final JList<Elder> activeList = new JList<>(activeModel);
    private final JList<Elder> inactiveList = new JList<>(inactiveModel);

    private final DefaultListModel<GameRecordItem> recordModel = new DefaultListModel<>();
    private final JList<GameRecordItem> recordList = new JList<>(recordModel);

    private Elder selectedElder;
    private GameRecordItem selectedRecordItem;

    private int currentAdminId() {
        Integer id = SessionContext.getInstance().getCurrentAdminId();
        if (id == null) {
            id = 1;
            SessionContext.getInstance().setCurrentAdminId(id);
        }
        return id;
    }

    public GameRecordListPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new GridBagLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BorderLayout(50, 0));
        card.setBorder(BorderFactory.createEmptyBorder(32, 60, 32, 60));

        card.add(buildMemberListPanel(), BorderLayout.WEST);
        card.add(buildRightPanel(), BorderLayout.CENTER);

        add(card);
        reloadMemberLists();
    }

    private JPanel buildMemberListPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        panel.add(sectionLabel("활성"));
        panel.add(Box.createVerticalStrut(8));
        activeList.setVisibleRowCount(6);
        activeList.setFont(ThemeManager.bodyFont(20));
        activeList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && activeList.getSelectedValue() != null) {
                inactiveList.clearSelection();
                onMemberSelected(activeList.getSelectedValue());
            }
        });
        JScrollPane activeScroll = new JScrollPane(activeList);
        activeScroll.setPreferredSize(new Dimension(300, 220));
        activeScroll.setMaximumSize(new Dimension(300, 220));
        panel.add(activeScroll);

        panel.add(Box.createVerticalStrut(15));

        panel.add(sectionLabel("비활성"));
        panel.add(Box.createVerticalStrut(8));
        inactiveList.setVisibleRowCount(6);
        inactiveList.setFont(ThemeManager.bodyFont(20));
        inactiveList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && inactiveList.getSelectedValue() != null) {
                activeList.clearSelection();
                onMemberSelected(inactiveList.getSelectedValue());
            }
        });
        JScrollPane inactiveScroll = new JScrollPane(inactiveList);
        inactiveScroll.setPreferredSize(new Dimension(300, 220));
        inactiveScroll.setMaximumSize(new Dimension(300, 220));
        panel.add(inactiveScroll);

        return panel;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel("--------------------" + text + "--------------------", SwingConstants.CENTER);
        label.setFont(ThemeManager.titleFont(16));
        label.setForeground(ThemeManager.TEXT_DARK);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JPanel buildRightPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 0, 0));

        JLabel title = new JLabel("게임 기록", SwingConstants.CENTER);
        title.setFont(ThemeManager.titleFont(36));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(20));

        recordList.setFont(ThemeManager.bodyFont(18));
        recordList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectedRecordItem = recordList.getSelectedValue();
            }
        });
        JScrollPane recordScroll = new JScrollPane(recordList);
        recordScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        recordScroll.setPreferredSize(new Dimension(350, 260));
        recordScroll.setMaximumSize(new Dimension(350, 260));
        panel.add(recordScroll);

        panel.add(Box.createVerticalStrut(30));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        ThemeManager.RoundedButton detailBtn = greenButton("자세히 보기");
        ThemeManager.RoundedButton deleteBtn = new ThemeManager.RoundedButton("삭제", ThemeManager.MAIN_GREEN_DARK, Color.WHITE);
        deleteBtn.setFont(ThemeManager.titleFont(20));

        detailBtn.addActionListener(e -> onDetailClicked());
        deleteBtn.addActionListener(e -> onDeleteClicked());

        buttonRow.add(detailBtn);
        buttonRow.add(deleteBtn);
        panel.add(buttonRow);

        return panel;
    }

    private ThemeManager.RoundedButton greenButton(String text) {
        ThemeManager.RoundedButton btn = new ThemeManager.RoundedButton(text, ThemeManager.MAIN_GREEN, Color.WHITE);
        btn.setFont(ThemeManager.titleFont(20));
        return btn;
    }

    private void onMemberSelected(Elder elder) {
        this.selectedElder = elder;
        recordModel.clear();
        selectedRecordItem = null;

        if (elder == null) return;

        List<GameRecord> records = recordService.getRecordsOf(elder.getSeniorId());
        if (records != null && !records.isEmpty()) {
            for (GameRecord rec : records) {
                String displayText = rec.getRecordCode();
                if (displayText != null && !displayText.isEmpty()) {
                    recordModel.addElement(new GameRecordItem(rec, displayText));
                }
            }
        }
    }

    private void onDetailClicked() {
        if (selectedRecordItem == null) {
            JOptionPane.showMessageDialog(this, "조회할 게임 기록을 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (mainFrame != null) {
            mainFrame.showGameRecordDetail(selectedRecordItem.getGameRecord());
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
                recordModel.removeElement(selectedRecordItem);
                selectedRecordItem = null;
                JOptionPane.showMessageDialog(this, "기록이 삭제되었습니다.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "기록 삭제 중 오류가 발생했습니다: " + e.getMessage(), "오류", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void reloadMemberLists() {
        activeModel.clear();
        inactiveModel.clear();

        for (Elder e : memberService.getActiveMembers(currentAdminId())) {
            activeModel.addElement(e);
        }
        for (Elder e : memberService.getInactiveMembers(currentAdminId())) {
            inactiveModel.addElement(e);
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
}