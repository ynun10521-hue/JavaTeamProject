package game.picture;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JButton;

public class MemoryCard extends JButton {
	private String cardImageName;
	private boolean isFlipped = false;
	private ImageIcon backIcon;

	public MemoryCard(String cardImageName) {
		this.cardImageName = cardImageName;

		setPreferredSize(new Dimension(110, 150));
		setMargin(new java.awt.Insets(0, 0, 0, 0));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		URL backImgUrl = getClass().getResource("/images/images.picturegame/cardback.gif");

		if (backImgUrl != null) {
			// 🌟 1. 원본 아이콘을 먼저 생성
			ImageIcon originalIcon = new ImageIcon(backImgUrl);

			// 🌟 2. SCALE_SMOOTH 대신 SCALE_DEFAULT를 쓰거나 이미지 로딩을 안전하게 처리
			Image img = originalIcon.getImage();
			Image updateImg = img.getScaledInstance(110, 150, Image.SCALE_DEFAULT);

			// 🌟 3. 새로운 ImageIcon 객체에 담기
			backIcon = new ImageIcon(updateImg);

			setIcon(backIcon);
		} else {
			setText("?");
		}

		setBackground(Color.WHITE);
		setFocusPainted(false);

		addActionListener(e -> flipCard());
	}
	
	// 크기를 외부에서 받을 수 있는 생성자 추가
	public MemoryCard(String cardImageName, int width, int height) {
        this.cardImageName = cardImageName;
        
        setPreferredSize(new Dimension(width, height));
        
        URL backImgUrl = getClass().getResource("/images/images.picturegame/cardback.gif");
        
        if (backImgUrl != null) {
            ImageIcon originalIcon = new ImageIcon(backImgUrl);
            Image img = originalIcon.getImage();
            Image updateImg = img.getScaledInstance(width, height, Image.SCALE_DEFAULT);
            backIcon = new ImageIcon(updateImg);
            setIcon(backIcon);
        } else {
            setText("?");
        }
        
        // 🌟 이 설정들이 핵심이야! 버튼의 기본 흰 배경과 여백을 싹 없애기
        setContentAreaFilled(false); // 버튼 배경 채우기 끄기 (흰 박스 제거)
        setOpaque(false);            // 투명하게 설정
        setBorderPainted(false);     // 기본 버튼 테두리 제거
        setFocusPainted(false);      // 클릭했을 때 생기는 포커스 테두리 제거
        
        setMargin(new java.awt.Insets(0, 0, 0, 0));
        
        addActionListener(e -> flipCard());
    }
	
	
	public void flipCard() {
		if (!isFlipped) {
			setIcon(null);
			setText(cardImageName);
			setBackground(Color.LIGHT_GRAY);
			isFlipped = true;
		} else {
			if (backIcon != null) {
				setIcon(backIcon);
			} else {
				setText("?");
			}
			setText("");
			setBackground(Color.WHITE);
			isFlipped = false;
		}
	}
}