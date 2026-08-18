package game.focus;
 
import javax.swing.*;
import java.awt.*;
 
import static game.focus.FocusUiComponents.*;
 
/** G1-00. 집중 타겟 인트로 화면 */
public class FocusIntroPanel extends JPanel {
 
    public FocusIntroPanel(FocusPanel controller) {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(90, 90, 90, 90));
 
        JLabel title = new JLabel("집중력 향상 | 집중 타겟", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 58));
        title.setForeground(COLOR_TEXT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));
 
        JLabel rule = new JLabel(
                "<html><center>집중 타겟은 제시된 그림과 <br>같은 그림을 <b>모두</b> 선택하는 게임!<br><br>"
                        + "제한 시간 안에 목표 개수를 다 찾으면 <b>성공!</b></center></html>",
                SwingConstants.CENTER);
        rule.setFont(new Font("맑은 고딕", Font.PLAIN, 40));
        rule.setForeground(COLOR_TEXT);
 
        JPanel ruleWrap = new JPanel(new GridBagLayout());
        ruleWrap.setOpaque(false);
        ruleWrap.add(rule);
 
        RoundedButton startBtn = new RoundedButton("게임시작", COLOR_MAIN, Color.WHITE);
        startBtn.setFont(new Font("맑은 고딕", Font.BOLD, 38));
        startBtn.setBorder(BorderFactory.createEmptyBorder(26, 70, 26, 70));
        startBtn.addActionListener(e -> controller.showCard("DIFFICULTY"));
 
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
        bottom.add(startBtn);
 
        add(title, BorderLayout.NORTH);
        add(ruleWrap, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }
}
 
