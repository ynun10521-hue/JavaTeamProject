package game.picture;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.net.URL;
import javax.imageio.ImageIO; 
import javax.swing.JButton;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;

public class MemoryCard extends JButton {
    private String imageName;
    private boolean isMatched = false;
    private boolean isFlipped = false;
    
    private Image backImg;
    private Image frontImg;
    
    private Color customBorderColor = null;

    public MemoryCard(String imageName) {
        this.imageName = imageName;

        try {
            URL backImgUrl = getClass().getResource("/images/images.picturegame/cardback.gif");
            if (backImgUrl != null) {
                backImg = ImageIO.read(backImgUrl); 
            }
            
            URL frontImgUrl = getClass().getResource("/images/images.picturegame/images.picturegame.item/" + imageName + ".png");
            if (frontImgUrl != null) {
                frontImg = ImageIO.read(frontImgUrl);
            }
        } catch (Exception e) {
            System.out.println("이미지 로드 실패: " + e.getMessage());
        }

        setContentAreaFilled(false);
        setOpaque(false);
        setFocusPainted(false);
        setBorderPainted(false);
    }

    @Override
    public void setBorder(Border border) {
        super.setBorder(border);
        if (border instanceof LineBorder) {
            customBorderColor = ((LineBorder) border).getLineColor();
        } else {
            customBorderColor = null;
        }
    }

    public String getImageName() { return imageName; }
    public boolean isMatched() { return isMatched; }
    public void setMatched(boolean matched) { this.isMatched = matched; }
    public boolean isFlipped() { return isFlipped; }

    public void showFront() {
        isFlipped = true;
        repaint();
    }

    public void showBack() {
        if (!isMatched) {
            isFlipped = false;
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int panelW = getWidth();
        int panelH = getHeight();

        // 🌟 카드의 황금 비율 (가로 1 : 세로 1.4)
        double targetRatio = 1.4;
        int cardW = panelW;
        int cardH = (int)(panelW * targetRatio);

        if (cardH > panelH) {
            cardH = panelH;
            cardW = (int)(panelH / targetRatio);
        }

        int cardX = (panelW - cardW) / 2;
        int cardY = (panelH - cardH) / 2;

        // [1] 하얀색 카드 배경 그리기
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(cardX, cardY, cardW, cardH, 15, 15);

        // [2] 🌟 앞면과 뒷면 그리는 방식을 분리!
        if (isFlipped && frontImg != null) {
            // ✅ 앞면 (과일/물건): 찌그러지지 않게 원본 비율 유지 + 여백(10px)을 주고 가운데 정렬!
            int imgW = frontImg.getWidth(null);
            int imgH = frontImg.getHeight(null);
            
            int padding = 10; // 여백을 15에서 10으로 줄여서 그림을 좀 더 크게 키웠어!
            int maxImgW = cardW - (padding * 2);
            int maxImgH = cardH - (padding * 2);
            
            double imgRatio = Math.min((double) maxImgW / imgW, (double) maxImgH / imgH);
            int newW = (int) (imgW * imgRatio);
            int newH = (int) (imgH * imgRatio);
            
            int imgX = cardX + (cardW - newW) / 2;
            int imgY = cardY + (cardH - newH) / 2;
            
            g2.drawImage(frontImg, imgX, imgY, newW, newH, null);

        } else if (!isFlipped && backImg != null) {
            // ✅ 뒷면 (카드 뒷장): 비율 상관없이 하얀색 카드를 꽉꽉 채워버리기!
            int padding = 0; // 초록색/빨간색 테두리에만 안 닿게 아주 살짝 3px만 띄움
            g2.drawImage(backImg, cardX + padding, cardY + padding, cardW - (padding * 2), cardH - (padding * 2), null);
        }

        // [3] 정답/오답 테두리 그리기
        if (customBorderColor != null) {
            g2.setColor(customBorderColor);
            g2.setStroke(new java.awt.BasicStroke(5));
            g2.drawRoundRect(cardX + 2, cardY + 2, cardW - 4, cardH - 4, 15, 15);
        }

        g2.dispose();
    }
    
    
}