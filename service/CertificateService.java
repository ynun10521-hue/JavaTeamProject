package service;

import model.Elder;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 상장(인증서) 이미지(PNG) 생성 서비스.
 * - PDF 라이브러리 없이 Graphics2D로 직접 그려서 PNG로 저장한다.
 * - "종합등급"은 위에 크게, 카테고리별 등급은 그 아래 나열하는 구조.
 * - 카테고리 등급이 많아서 폭을 넘으면 자동 줄바꿈.
 */
public class CertificateService {

    private static final int WIDTH = 900;
    private static final int HEIGHT = 1200;
    private static final int SIDE_MARGIN = 80; // 좌우 여백
    // 사용자 바탕화면에 바로 저장되도록 변경
    private static final String OUTPUT_DIR = System.getProperty("user.home") + File.separator + "Desktop";
    private static final Color MAIN_GREEN = new Color(46, 117, 89);
    private static final Color TEXT_DARK = new Color(50, 50, 50);

    /**
     * 회원 상장을 PNG 이미지로 생성
     * @param elder        상장 대상 회원
     * @param overallGrade 종합등급 문자 (예: "A"). null/빈값이면 "-" 표시
     * @param categoryLine 카테고리별 등급 나열 문자열 (예: "기억력 A  |  집중력 A  |  ..."). null/빈값이면 기본 문구 사용
     * @return 생성된 PNG 파일
     */
    public File generateCertificate(Elder elder, String overallGrade, String categoryLine) throws IOException {
        File dir = new File(OUTPUT_DIR);
        if (!dir.exists()) dir.mkdirs();

        String fileName = "certificate_" + elder.getSeniorId() + "_" + System.currentTimeMillis() + ".png";
        File outputFile = new File(dir, fileName);

        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 배경
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        // 테두리 (이중선)
        g2.setColor(MAIN_GREEN);
        g2.setStroke(new BasicStroke(6f));
        g2.drawRect(40, 40, WIDTH - 80, HEIGHT - 80);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(55, 55, WIDTH - 110, HEIGHT - 110);

        String displayName = elder.getDisplayName();
        String overall = (overallGrade != null && !overallGrade.isBlank()) ? overallGrade : "-";
        String categories = (categoryLine != null && !categoryLine.isBlank())
                ? categoryLine
                : "기억력 -  |  집중력 -  |  시각인지 -  |  언어능력 -  |  집행기능 -  |  계산능력 -";
        String dateText = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일"));

        // 제목
        g2.setColor(MAIN_GREEN);
        drawCentered(g2, new Font("맑은 고딕", Font.BOLD, 60), "상        장", 260);

        // 이름
        g2.setColor(TEXT_DARK);
        drawCentered(g2, new Font("맑은 고딕", Font.BOLD, 40), displayName + " 님", 420);

        // 본문
        drawCentered(g2, new Font("맑은 고딕", Font.PLAIN, 26),
                "위 회원은 인지마루 두뇌게임 프로그램에 성실히 참여하여", 500);
        drawCentered(g2, new Font("맑은 고딕", Font.PLAIN, 26),
                "아래와 같은 우수한 성과를 거두었기에 이 상장을 드립니다.", 545);

        // 1) 종합등급 - 맨 위, 크게
        g2.setColor(MAIN_GREEN);
        int overallY = 630;
        drawCentered(g2, new Font("맑은 고딕", Font.BOLD, 36), "종합등급  " + overall, overallY);

        // 2) 카테고리별 등급 - 그 아래, 필요하면 자동 줄바꿈 + 폰트 축소
        int maxTextWidth = WIDTH - SIDE_MARGIN * 2;
        int catFontSize = 24;
        Font catFont = new Font("맑은 고딕", Font.BOLD, catFontSize);
        List<String> catLines = wrapByDelimiter(g2, categories, catFont, maxTextWidth, "  |  ");

        while (catLines.size() > 3 && catFontSize > 16) {
            catFontSize -= 2;
            catFont = new Font("맑은 고딕", Font.BOLD, catFontSize);
            catLines = wrapByDelimiter(g2, categories, catFont, maxTextWidth, "  |  ");
        }

        g2.setColor(TEXT_DARK);
        int catStartY = overallY + 55;
        int catLineHeight = catFontSize + 12;
        for (int i = 0; i < catLines.size(); i++) {
            drawCentered(g2, catFont, catLines.get(i), catStartY + i * catLineHeight);
        }
        int catBlockBottom = catStartY + (catLines.size() - 1) * catLineHeight;

        // 왕관 이모지 (등급 블록 크기에 따라 위치 자동 조정)
        g2.setColor(TEXT_DARK);
        int crownY = catBlockBottom + 150;
        drawCentered(g2, new Font("Segoe UI Emoji", Font.PLAIN, 90), "\uD83D\uDC51", crownY);

        // 날짜 / 발급 기관 (항상 하단 고정)
        drawCentered(g2, new Font("맑은 고딕", Font.PLAIN, 22), dateText, HEIGHT - 180);
        g2.setColor(MAIN_GREEN);
        drawCentered(g2, new Font("맑은 고딕", Font.BOLD, 26), "인 지 마 루", HEIGHT - 130);

        g2.dispose();

        ImageIO.write(image, "png", outputFile);
        return outputFile;
    }

    private void drawCentered(Graphics2D g2, Font font, String text, int y) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics(font);
        int textWidth = fm.stringWidth(text);
        int x = (WIDTH - textWidth) / 2;
        g2.drawString(text, x, y);
    }

    /**
     * delimiter(예: "  |  ") 기준으로 항목을 나눠서, maxWidth를 넘지 않는 선에서
     * 최대한 많은 항목을 한 줄에 채우고 넘치면 다음 줄로 넘기는 방식으로 줄바꿈.
     */
    private List<String> wrapByDelimiter(Graphics2D g2, String text, Font font, int maxWidth, String delimiter) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics(font);

        String[] tokens = text.split(java.util.regex.Pattern.quote(delimiter));
        List<String> lines = new ArrayList<>();
        StringBuilder currentLine = new StringBuilder();

        for (String token : tokens) {
            String candidate = currentLine.length() == 0 ? token : currentLine + delimiter + token;
            if (fm.stringWidth(candidate) <= maxWidth || currentLine.length() == 0) {
                currentLine = new StringBuilder(candidate);
            } else {
                lines.add(currentLine.toString());
                currentLine = new StringBuilder(token);
            }
        }
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }
        return lines;
    }
}