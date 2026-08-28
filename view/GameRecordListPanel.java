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

    private final DefaultListModel<GameRecordItem> activeRecordModel = new DefaultListModel<>();
    private final DefaultListModel<GameRecordItem> inactiveRecordModel = new DefaultListModel<>();
    private final JList<GameRecordItem> activeRecordList = new JList<>(activeRecordModel);
    private final JList<GameRecordItem> inactiveRecordList = new JList<>(inactiveRecordModel);

    private Elder selectedElder;
    private GameRecordItem selectedRecordItem;
    private static GameRecordListPanel instance;

    //커밋용 주석
    private int currentAdminId() {
        Integer id = SessionContext.getInstance().getCurrentAdminId();
        if (id == null) {
            System.err.println("[WARNING] 로그인된 관리자 ID가 없습니다!");
            return -1;
        }
        return id;
    }

    public GameRecordListPanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;
        instance = this;

        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        ThemeManager.RoundedPanel card = new ThemeManager.RoundedPanel(
                ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
        card.setLayout(new BorderLayout(50, 0));
        card.setBorder(BorderFactory.createEmptyBorder(32, 60, 32, 60));

        card.add(buildMemberListPanel(), BorderLayout.WEST);
        card.add(buildRightPanel(), BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
        reloadMemberLists();
    }

    private JPanel buildMemberListPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        panel.add(sectionLabel("활성회원"));
        panel.add(Box.createVerticalStrut(8));
        activeList.setVisibleRowCount(6);
        activeList.setFont(ThemeManager.bodyFont(20));
        activeList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && activeList.getSelectedValue() != null) {
                inactiveList.clearSelection();
                onMemberSelected(activeList.getSelectedValue()); // 일반 메서드 호출
            }
        });
        JScrollPane activeScroll = new JScrollPane(activeList);
        activeScroll.setPreferredSize(new Dimension(400, 400));
        activeScroll.setMaximumSize(new Dimension(400, 400));
        panel.add(activeScroll);

        panel.add(Box.createVerticalStrut(15));

        panel.add(sectionLabel("비활성회원"));
        panel.add(Box.createVerticalStrut(8));
        inactiveList.setVisibleRowCount(6);
        inactiveList.setFont(ThemeManager.bodyFont(20));
        inactiveList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && inactiveList.getSelectedValue() != null) {
                activeList.clearSelection();
                onMemberSelected(inactiveList.getSelectedValue()); // 일반 메서드 호출
            }
        });
        JScrollPane inactiveScroll = new JScrollPane(inactiveList);
        inactiveScroll.setPreferredSize(new Dimension(400, 400));
        inactiveScroll.setMaximumSize(new Dimension(400, 400));
        panel.add(inactiveScroll);

        return panel;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel("---------------" + text + "---------------", SwingConstants.CENTER);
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

        JLabel title = new JLabel("게임 기록 관리", SwingConstants.CENTER);
        title.setFont(ThemeManager.titleFont(32));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(15));

        JLabel activeRecordLabel = new JLabel("활성 게임 기록", SwingConstants.LEFT);
        activeRecordLabel.setFont(ThemeManager.titleFont(14));
        activeRecordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(activeRecordLabel);
        panel.add(Box.createVerticalStrut(10));

        activeRecordList.setFont(ThemeManager.bodyFont(16));
        activeRecordList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && activeRecordList.getSelectedValue() != null) {
                inactiveRecordList.clearSelection();
                selectedRecordItem = activeRecordList.getSelectedValue();
            }
        });
        JScrollPane activeRecordScroll = new JScrollPane(activeRecordList);
        activeRecordScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        activeRecordScroll.setPreferredSize(new Dimension(350, 300));
        activeRecordScroll.setMaximumSize(new Dimension(350, 300));
        panel.add(activeRecordScroll);

        panel.add(Box.createVerticalStrut(10));

        JLabel inactiveRecordLabel = new JLabel("비활성 게임 기록", SwingConstants.LEFT);
        inactiveRecordLabel.setFont(ThemeManager.titleFont(14));
        inactiveRecordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(inactiveRecordLabel);
        panel.add(Box.createVerticalStrut(10));

        inactiveRecordList.setFont(ThemeManager.bodyFont(16));
        inactiveRecordList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && inactiveRecordList.getSelectedValue() != null) {
                activeRecordList.clearSelection();
                selectedRecordItem = inactiveRecordList.getSelectedValue();
            }
        });
        JScrollPane inactiveRecordScroll = new JScrollPane(inactiveRecordList);
        inactiveRecordScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        inactiveRecordScroll.setPreferredSize(new Dimension(350, 300));
        inactiveRecordScroll.setMaximumSize(new Dimension(350, 300));
        panel.add(inactiveRecordScroll);

        panel.add(Box.createVerticalStrut(10));

        // 1번째 버튼 행: 삭제, 자세히 보기
        JPanel buttonRow1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonRow1.setOpaque(false);
        buttonRow1.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 삭제 버튼 (상단 좌측)
        ThemeManager.RoundedButton deleteBtn = new ThemeManager.RoundedButton("삭제", ThemeManager.DF_RED, Color.WHITE);
        deleteBtn.setFont(ThemeManager.titleFont(16));
        deleteBtn.addActionListener(e -> onDeleteClicked());

        // 자세히 보기 버튼 (상단 우측)
        ThemeManager.RoundedButton detailBtn = greenButton("자세히 보기");
        detailBtn.addActionListener(e -> onDetailClicked());

        buttonRow1.add(deleteBtn);
        buttonRow1.add(detailBtn);
        panel.add(buttonRow1);

        panel.add(Box.createVerticalStrut(10));

        // 2번째 버튼 행: 활성화, 비활성화, 뒤로가기
        JPanel buttonRow2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonRow2.setOpaque(false);
        buttonRow2.setAlignmentX(Component.CENTER_ALIGNMENT);

        ThemeManager.RoundedButton activateBtn = new ThemeManager.RoundedButton("활성화", ThemeManager.MAIN_GREEN, Color.WHITE);
        activateBtn.setFont(ThemeManager.titleFont(16));

        ThemeManager.RoundedButton inactivateBtn = new ThemeManager.RoundedButton("비활성화", new Color(180, 160, 140), Color.WHITE);
        inactivateBtn.setFont(ThemeManager.titleFont(16));

        ThemeManager.RoundedButton backBtn = new ThemeManager.RoundedButton("뒤로가기", new Color(150, 150, 150), Color.WHITE);
        backBtn.setFont(ThemeManager.titleFont(16));
        backBtn.addActionListener(e -> {mainFrame.showScreen("DASHBOARD");});

        inactivateBtn.addActionListener(e -> onInactivateClicked());
        activateBtn.addActionListener(e -> onActivateClicked());

        buttonRow2.add(activateBtn);
        buttonRow2.add(inactivateBtn);
        buttonRow2.add(backBtn);
        panel.add(buttonRow2);

        return panel;
    }

    private ThemeManager.RoundedButton greenButton(String text) {
        ThemeManager.RoundedButton btn = new ThemeManager.RoundedButton(text, ThemeManager.MAIN_GREEN, Color.WHITE);
        btn.setFont(ThemeManager.titleFont(16));
        return btn;
    }

    private void onMemberSelected(Elder elder) {
        this.selectedElder = elder;
        activeRecordModel.clear();
        inactiveRecordModel.clear();
        selectedRecordItem = null;

        if (elder == null) return;

        List<GameRecord> activeRecords = recordService.getActiveRecords(elder.getSeniorId());
        if (activeRecords != null) {
            for (GameRecord rec : activeRecords) {
                String displayText = rec.getRecordCode();
                if (displayText != null && !displayText.isEmpty()) {
                    activeRecordModel.addElement(new GameRecordItem(rec, displayText));
                }
            }
        }

        List<GameRecord> inactiveRecords = recordService.getInactiveRecords(elder.getSeniorId());
        if (inactiveRecords != null) {
            for (GameRecord rec : inactiveRecords) {
                String displayText = rec.getRecordCode();
                if (displayText != null && !displayText.isEmpty()) {
                    inactiveRecordModel.addElement(new GameRecordItem(rec, displayText));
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
            recordService.updateRecordStatus(record.getRecordId(), true);
            refreshRecordLists();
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
            recordService.updateRecordStatus(record.getRecordId(), false);
            refreshRecordLists();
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
                refreshRecordLists();
                selectedRecordItem = null;
                JOptionPane.showMessageDialog(this, "기록이 삭제되었습니다.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "기록 삭제 중 오류가 발생했습니다: " + e.getMessage(), "오류", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void refreshCurrentInstance() {
        if (instance != null) {
            instance.refreshRecordLists();
        }
    }

    private void refreshRecordLists() {
        if (selectedElder != null) {
            onMemberSelected(selectedElder);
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