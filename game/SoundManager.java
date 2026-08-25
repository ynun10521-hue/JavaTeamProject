package game; // 팀 프로젝트 패키지 구조에 맞게 변경하세요!

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;

public class SoundManager {
    // 사운드 파일을 재생하는 핵심 메서드
    public static void playSound(String fileName) {
        try {
            // 사운드 파일이 들어있는 폴더 경로 (예: 프로젝트 최상단 sounds 폴더)
            File soundFile = new File("sounds/" + fileName); 
            if (soundFile.exists()) {
                AudioInputStream audioInput = AudioSystem.getAudioInputStream(soundFile);
                Clip clip = AudioSystem.getClip();
                clip.open(audioInput);
                clip.start(); // 소리 재생!
            } else {
                System.out.println("사운드 파일을 찾을 수 없습니다: " + fileName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}