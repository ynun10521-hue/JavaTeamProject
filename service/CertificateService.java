package service;

import model.Elder;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 상장(인증서) 이미지(PNG) 생성 서비스.
 * - PDF 라이브러리 없이 Graphics2D로 직접 그려서 PNG로 저장한다.
 * - 통계 기능이 완성되면 grades 파라미터(예: "인지기능 A / 기억력 B")를 실제 계산값으로 교체
 */
public class CertificateService {

    private static final int WIDTH = 900;
    private static final int HEIGHT = 1200;
    private static final String OUTPUT_DIR = "certificates";
    private static final Color MAIN_GREEN = new Color(46, 117, 89);
    private static final Color TEXT_DARK = new Color(50, 50, 50);

    /**
     * 회원 상장을 PNG 이미지로 생성
     * @param elder  상장 대상 회원
     * @param grades 인지영역별 등급 텍스트 (예: "인지기능 A  |  기억력 B  |  집중력 A"). null이면 기본 문구 사용
     * @return 생성된 PNG 파일
     */
    public File generateCertificate(Elder elder, String grades) throws IOException {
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
        String gradeText = (grades != null && !grades.isBlank())
                ? grades
                : "인지기능 A  |  기억력 B  |  집중력 A";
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

        // 등급 (통계 연동 예정 구간)
        g2.setColor(MAIN_GREEN);
        drawCentered(g2, new Font("맑은 고딕", Font.BOLD, 30), gradeText, 650);

        // 왕관 이모지 자리 (선택)
        g2.setColor(TEXT_DARK);
        drawCentered(g2, new Font("Segoe UI Emoji", Font.PLAIN, 90), "\uD83D\uDC51", 800);

        // 날짜 / 발급 기관
        drawCentered(g2, new Font("맑은 고딕", Font.PLAIN, 22), dateText, 1020);
        g2.setColor(MAIN_GREEN);
        drawCentered(g2, new Font("맑은 고딕", Font.BOLD, 26), "인 지 마 루", 1070);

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
}