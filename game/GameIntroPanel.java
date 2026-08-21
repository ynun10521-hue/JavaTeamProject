package game;

import view.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class GameIntroPanel extends JPanel {

    public static class IntroContent {
        private final String titleText;
        private final String ruleText;

        public IntroContent(String titleText, String ruleText) {
            this.titleText = titleText;
            this.ruleText = ruleText;
        }

        public String getTitleText() { return titleText; }
        public String getRuleText() { return ruleText; }
    }

    public GameIntroPanel(IntroContent content, Consumer<Integer> onStartCallback) {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // 1. 게임별 타이틀
        JLabel title = new JLabel(content.getTitleText(), SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 58));
        title.setForeground(ThemeManager.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));

        // 2. 게임별 규칙/설명
        JLabel rule = new JLabel("<html><center>" + content.getRuleText() + "</center></html>", SwingConstants.CENTER);
        rule.setFont(new Font("맑은 고딕", Font.PLAIN, 30));
        rule.setForeground(ThemeManager.TEXT_DARK);

        JPanel ruleWrap = new JPanel(new BorderLayout());
        ruleWrap.setOpaque(false);
        ruleWrap.add(rule, BorderLayout.CENTER);

        // 3. 게임시작 버튼
        ThemeManager.RoundedButton startBtn = new ThemeManager.RoundedButton("게임시작", ThemeManager.MAIN_GREEN, Color.WHITE);
        startBtn.setFont(new Font("맑은 고딕", Font.BOLD, 38));
        startBtn.setBorder(BorderFactory.createEmptyBorder(26, 70, 26, 70));
        startBtn.addActionListener(e -> {
            if (onStartCallback != null) {
                onStartCallback.accept(0); // 시작 버튼 클릭 시 콜백 호출
            }
        });

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
        bottom.add(startBtn);

        add(title, BorderLayout.NORTH);
        add(ruleWrap, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    /**
     * 🎮 게임 타입별로 인트로 화면을 생성해주는 팩토리 메서드
     */
    public static GameIntroPanel createFor(String gameType, Consumer<Integer> onStartCallback) {
        IntroContent content;

        switch (gameType.toLowerCase()) {
            case "focus":
                content = new IntroContent(
                        "집중력 향상 | 집중 타겟",
                        "집중 타겟은 제시된 그림과 <br>같은 그림을 <b>모두</b> 선택하는 게임!<br><br>제한 시간 안에 목표 개수를 다 찾으면 <b>성공!</b>"
                );
                break;
            case "memory":
                content = new IntroContent(
                        "기억력 | 마트에서 장보기",
                        "기억력을 테스트하는 장보기 게임!<br><br>제시된 목록 물품을 잘 기억하고 진열대에서 찾아보세요."
                );
                break;
            case "word":
                content = new IntroContent(
                        "언어능력 | 낱말 초성카드 맞추기",
                        "어휘력과 연상력을 키우는 낱말 퀴즈!<br><br>그림을 보고 알맞은 단어를 유추해 맞혀보세요."
                );
                break;
            case "picture":
                content = new IntroContent(
                        "시지각능력 | 그림카드 짝 맞추기",
                        "카드 뒤집기 짝 맞추기 게임!<br><br>카드의 위치를 기억하고 같은 그림의 짝을 찾아보세요."
                );
                break;
            case "flag":
                content = new IntroContent(
                        "집행 기능 | 청기 백기",
                        "박자에 맞춰 깃발을 올리고 내리는 게임!<br><br>화면에 나오는 지시사항을 보고 정확한 동작을 입력하세요."
                );
                break;
            case "change":
                content = new IntroContent(
                        "계산능력 | 거스름돈 주기",
                        "올바른 거스름돈을 계산하여 건네주는 게임!<br><br>물건 가격에 맞춰 알맞은 지폐와 동전을 골라보세요."
                );
                break;
            default:
                throw new IllegalArgumentException("지원하지 않는 게임 타입입니다: " + gameType);
        }

        return new GameIntroPanel(content, onStartCallback);
    }
}