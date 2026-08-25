package view;

import model.Elder;
import model.GameRecord;
import service.GameRecordService;
import service.MemberService;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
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

    // 날짜+G+game_id 양식의 문자열 표시를 위해 Item Wrapper 클래스 사용
    private final DefaultListModel<GameRecordItem> recordModel = new DefaultListModel<>();
    private final JList<GameRecordItem> recordList = new JList<>(recordModel);

    private Elder selectedElder;
    private GameRecordItem selectedRecordItem;

    private int currentAdminId() {
        Integer id = SessionContext.getInstance().getCurrentAdminId();

        // 만약 세션에 ID가 없다면 임시로 1번을 세팅하고 사용
        if (id == null) {
            id = 1;
            SessionContext.getInstance().setCurrentAdminId(id);
        }

        System.out.println("현재 세션의 adminId: " + id);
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

    /** 왼쪽 활성/비활성 회원 목록 패널 (MemberManagePanel과 동일 스타일) */
    private JPanel buildMemberListPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel activeTitle = sectionLabel("활성");
        panel.add(activeTitle);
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

        JLabel inactiveTitle = sectionLabel("비활성");
        panel.add(inactiveTitle);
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

    /** 오른쪽 게임 기록 리스트 및 버튼 패널 */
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

        // 게임 기록 리스트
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

        // 버튼 행 ([자세히 보기], [삭제])
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        ThemeManager.RoundedButton detailBtn = greenButton("자세히 보기");
        ThemeManager.RoundedButton deleteBtn = new ThemeManager.RoundedButton("삭제", ThemeManager.DF_RED, Color.WHITE);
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

        // 1. 선택된 어르신 정보 확인
        System.out.println("=== 회원 선택됨: " + elder.getName() + " (ID: " + elder.getSeniorId() + ") ===");

        // 2. DB에서 기록 조회
        List<GameRecord> records = recordService.getRecordsOf(elder.getSeniorId());

        if (records != null && !records.isEmpty()) {
            System.out.println("조회된 기록 수: " + records.size());
            for (GameRecord rec : records) {
                // 각 필드 상태 확인
                System.out.println(" - playDateTime: " + rec.getPlayDateTime());
                System.out.println(" - getRecordCode 결과: " + rec.getRecordCode());

                String displayText = rec.getRecordCode();
                if (displayText != null && !displayText.isEmpty()) {
                    recordModel.addElement(new GameRecordItem(rec, displayText));
                }
            }
        } else {
            System.out.println("해당 회원의 게임 기록이 DB에 존재하지 않습니다.");
        }
    }

    private void onDetailClicked() {
        if (selectedRecordItem == null) {
            JOptionPane.showMessageDialog(this, "조회할 게임 기록을 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 선택된 GameRecord 객체 추출
        GameRecord selectedRecord = selectedRecordItem.getGameRecord();

        // MainFrame을 통해 상세 화면(GameRecordDetailPanel)으로 전환 요청
        if (mainFrame != null) {
            mainFrame.showGameRecordDetail(selectedRecord);
        }
    }

    private void onDeleteClicked() {
        if (selectedRecordItem == null) {
            JOptionPane.showMessageDialog(this, "삭제할 게임 기록을 선택해주세요.", "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "선택한 게임 기록을 삭제하시겠습니까?", "기록 삭제", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // GameRecordService의 deleteRecord는 void 타입이므로 예외가 발생하지 않으면 성공으로 처리합니다.
                String recordId = selectedRecordItem.getGameRecord().getRecordId();
                recordService.deleteRecord(recordId);

                // 화면 리스트 모델에서 제거 및 선택 초기화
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
        List<Elder> active = memberService.getActiveMembers(currentAdminId());
        List<Elder> inactive = memberService.getInactiveMembers(currentAdminId());

        for (Elder e : active) activeModel.addElement(e);
        for (Elder e : inactive) inactiveModel.addElement(e);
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
            return displayString; // 화면 리스트에 "202608111624G1" 형태로 출력됨
        }
    }
}