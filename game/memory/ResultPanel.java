package game.memory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import view.ThemeManager;

public class ResultPanel extends JPanel {

    private MemoryPanel memoryPanel;

    private JPanel resultArea;

    // 반응형 처리를 위해 필드로 저장
    private JLabel titleLabel;

    private ThemeManager.RoundedButton retryBtn;
    private ThemeManager.RoundedButton backBtn;

    private JPanel resultWrapper;
    private JPanel buttonPanel;

    private JLabel difficultyLabel;
    private JLabel scoreLabel;
    private JLabel wrongLabel;
    private JLabel missingLabel;
    private JLabel memoryTimeLabel;
    private JLabel shoppingTimeLabel;
    private JLabel totalTimeLabel;

    public ResultPanel(MemoryPanel memoryPanel) {

        this.memoryPanel = memoryPanel;

        // 바깥 배경
        setLayout(new BorderLayout());
        setBackground(ThemeManager.DARK_BG);

        // 바깥 여백
        setBorder(
                BorderFactory.createEmptyBorder(
                        30, 30, 30, 30
                )
        );

        // 내부 배경
        ThemeManager.RoundedPanel innerPanel =
                new ThemeManager.RoundedPanel(
                        ThemeManager.CREAM_BG,
                        ThemeManager.DARK_BG,
                        3,
                        ThemeManager.ARC_LARGE
                );

        innerPanel.setLayout(new BorderLayout());

        // 제목
        titleLabel = new JLabel(
                "게임 결과",
                SwingConstants.CENTER
        );

        titleLabel.setFont(
                ThemeManager.titleFont(36)
        );

        // 제목 영역
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);

        titlePanel.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 0, 10, 0
                )
        );

        // 결과창
        resultArea = new ThemeManager.RoundedPanel(
                Color.WHITE,
                Color.BLACK,
                2,
                ThemeManager.ARC_MID
        );

        // 결과창 바깥 영역
        resultWrapper = new JPanel(
                new BorderLayout()
        );

        resultWrapper.setOpaque(false);

        resultWrapper.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 100, 10, 100
                )
        );

        // 다시하기 버튼
        retryBtn = new ThemeManager.RoundedButton(
                "다시 하기",
                ThemeManager.MAIN_GREEN,
                Color.WHITE
        );

        // 다른 게임 버튼
        backBtn = new ThemeManager.RoundedButton(
                "다른 게임 하러 가기",
                ThemeManager.MAIN_GREEN,
                Color.WHITE
        );

        retryBtn.setFont(
                ThemeManager.titleFont(24)
        );

        backBtn.setFont(
                ThemeManager.titleFont(24)
        );

        // 버튼 영역
        buttonPanel = new JPanel(
                new GridLayout(1, 2, 30, 0)
        );

        buttonPanel.setOpaque(false);

        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 120, 10, 120
                )
        );

        buttonPanel.add(retryBtn);
        buttonPanel.add(backBtn);

        // 다시하기
        retryBtn.addActionListener(e -> {

            memoryPanel.resetGame();
            memoryPanel.showScreen("DIFFICULTY");
        });

        // 다른 게임
        backBtn.addActionListener(e -> {

            memoryPanel.goToGameSelect();
        });

        // 화면 배치
        titlePanel.add(titleLabel);

        resultWrapper.add(
                resultArea,
                BorderLayout.CENTER
        );

        innerPanel.add(
                titlePanel,
                BorderLayout.NORTH
        );

        innerPanel.add(
                resultWrapper,
                BorderLayout.CENTER
        );

        innerPanel.add(
                buttonPanel,
                BorderLayout.SOUTH
        );

        add(
                innerPanel,
                BorderLayout.CENTER
        );

        // 화면 크기 변경 감지
        addComponentListener(
                new java.awt.event.ComponentAdapter() {

                    @Override
                    public void componentResized(
                            java.awt.event.ComponentEvent e) {

                        resizeComponents();
                    }
                }
        );
    }

    private void resizeComponents() {

        double scale =
                memoryPanel.getScale(
                        getWidth(),
                        getHeight()
                );

        if (scale < 0.7) {
            scale = 0.7;
        }

        // 제목
        titleLabel.setFont(
                ThemeManager.titleFont(
                        (int)(36 * scale)
                )
        );

        // 버튼 글자
        retryBtn.setFont(
                ThemeManager.titleFont(
                        (int)(24 * scale)
                )
        );

        backBtn.setFont(
                ThemeManager.titleFont(
                        (int)(24 * scale)
                )
        );

        // 결과창 좌우 여백
        resultWrapper.setBorder(
                BorderFactory.createEmptyBorder(
                        (int)(10 * scale),
                        (int)(100 * scale),
                        (int)(10 * scale),
                        (int)(100 * scale)
                )
        );

        // 버튼 영역 여백
        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        (int)(10 * scale),
                        (int)(120 * scale),
                        (int)(10 * scale),
                        (int)(120 * scale)
                )
        );

        // 결과 글자
        Font resultFont =
                ThemeManager.bodyFont(
                        (int)(22 * scale)
                );

        // 아직 showResult()가 실행되기 전일 수 있으므로 null 검사
        if (difficultyLabel != null)
            difficultyLabel.setFont(resultFont);

        if (scoreLabel != null)
            scoreLabel.setFont(resultFont);

        if (wrongLabel != null)
            wrongLabel.setFont(resultFont);

        if (missingLabel != null)
            missingLabel.setFont(resultFont);

        if (memoryTimeLabel != null)
            memoryTimeLabel.setFont(resultFont);

        if (shoppingTimeLabel != null)
            shoppingTimeLabel.setFont(resultFont);

        if (totalTimeLabel != null)
            totalTimeLabel.setFont(resultFont);

        revalidate();
        repaint();
    }

    // 결과창 출력
    public void showResult() {

        int memoryTime =
                memoryPanel.getMemoryTime();

        int shoppingTime =
                memoryPanel.getShoppingTime();

        int totalTime =
                memoryTime + shoppingTime;

        resultArea.removeAll();

        resultArea.setLayout(
                new GridLayout(
                        7, 1, 0, 10
                )
        );

        String difficulty =
                memoryPanel.getDifficulty();

        String difficultyText = "";

        if ("EASY".equals(difficulty)) {
            difficultyText = "쉬움";
        }
        else if ("NORMAL".equals(difficulty)) {
            difficultyText = "보통";
        }
        else if ("HARD".equals(difficulty)) {
            difficultyText = "어려움";
        }

        int score =
                memoryPanel.getScore();

        ArrayList<String> wrongItems =
                memoryPanel.getWrongItems();

        ArrayList<String> missingItems =
                memoryPanel.getMissingItems();

        // 중앙 정렬 + 중요 정보 굵게
        difficultyLabel = new JLabel(
                "<html>난이도 : <b>"
                        + difficultyText
                        + "</b></html>",
                SwingConstants.CENTER
        );

        scoreLabel = new JLabel(
                "<html>점수 : <b>"
                        + score
                        + "점</b></html>",
                SwingConstants.CENTER
        );

        wrongLabel = new JLabel(
                "<html>잘못 고른 물품 : <b>"
                        + (wrongItems.isEmpty()
                        ? "없음"
                        : String.join(", ", wrongItems))
                        + "</b></html>",
                SwingConstants.CENTER
        );

        missingLabel = new JLabel(
                "<html>고르지 못한 물품 : <b>"
                        + (missingItems.isEmpty()
                        ? "없음"
                        : String.join(", ", missingItems))
                        + "</b></html>",
                SwingConstants.CENTER
        );

        memoryTimeLabel = new JLabel(
                "<html>물품 암기 시간 : <b>"
                        + formatTime(memoryTime)
                        + "</b></html>",
                SwingConstants.CENTER
        );

        shoppingTimeLabel = new JLabel(
                "<html>진열대 선택 시간 : <b>"
                        + formatTime(shoppingTime)
                        + "</b></html>",
                SwingConstants.CENTER
        );

        totalTimeLabel = new JLabel(
                "<html>총 소요 시간 : <b>"
                        + formatTime(totalTime)
                        + "</b></html>",
                SwingConstants.CENTER
        );

        double scale =
                memoryPanel.getScale(
                        getWidth(),
                        getHeight()
                );

        if (scale < 0.7) {
            scale = 0.7;
        }

        Font resultFont =
                ThemeManager.bodyFont(
                        (int)(22 * scale)
                );

        difficultyLabel.setFont(resultFont);
        scoreLabel.setFont(resultFont);
        wrongLabel.setFont(resultFont);
        missingLabel.setFont(resultFont);
        memoryTimeLabel.setFont(resultFont);
        shoppingTimeLabel.setFont(resultFont);
        totalTimeLabel.setFont(resultFont);

        resultArea.add(difficultyLabel);
        resultArea.add(scoreLabel);

        resultArea.add(memoryTimeLabel);
        resultArea.add(shoppingTimeLabel);
        resultArea.add(totalTimeLabel);

        resultArea.add(wrongLabel);
        resultArea.add(missingLabel);

        resultArea.revalidate();
        resultArea.repaint();
    }

    private String formatTime(int totalSeconds) {

        int minute =
                totalSeconds / 60;

        int second =
                totalSeconds % 60;

        if (minute > 0) {
            return minute + "분 " + second + "초";
        }
        else {
            return second + "초";
        }
    }
}