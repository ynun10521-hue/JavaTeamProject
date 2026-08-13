package game.picture;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JButton;

public class MemoryCard extends JButton {
    private String cardImageName; // DB에서 가져온 이미지 경로(파일명)
    private boolean isFlipped = false; // 뒤집혔는지 여부

    public MemoryCard(String cardImageName) {
        this.cardImageName = cardImageName;
        setText("?"); // 처음에 뒷면은 물음표로 표시
        setFont(new Font("맑은 고딕", Font.BOLD, 20));
        setBackground(Color.WHITE);
        
        // 클릭 이벤트 등록
        addActionListener(e -> flipCard());
    }

    public void flipCard() {
        if (!isFlipped) {
            setText(cardImageName); // 실제로는 여기서 DB 이미지 로드
            setBackground(Color.LIGHT_GRAY);
            isFlipped = true;
        } else {
            setText("?");
            setBackground(Color.WHITE);
            isFlipped = false;
        }
    }
}