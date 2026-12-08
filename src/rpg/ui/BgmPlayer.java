// BGM 출처:
// battle1: https://www.youtube.com/watch?v=yQCg-uHOrZk
// battle2: https://www.youtube.com/watch?v=FPQPJwVX-60
// boss: https://www.youtube.com/watch?v=aHwWoo3sEDE

package rpg.ui;

import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

// 게임 배경음악(BGM) 재생과 전환을 담당하는 클래스.
public class BgmPlayer {
    private Clip clip;
    private String currentPath;
    private float volume = 0.7f; // 0.0(무음) ~ 1.0(최대)

    // 지정한 경로의 wav 파일을 무한 반복 재생한다.
    // 이미 같은 곡이 재생 중이면 처음부터 다시 틀지 않고 그대로 유지한다.
    public void play(String filePath) {
        if (filePath == null) {
            return;
        }
        if (filePath.equals(currentPath) && clip != null && clip.isRunning()) {
            return;
        }

        stop();

        File audioFile = new File(filePath);
        if (!audioFile.exists()) {
            System.err.println("BGM 파일을 찾을 수 없습니다: " + audioFile.getAbsolutePath());
            return;
        }

        try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile)) {
            clip = AudioSystem.getClip();
            clip.open(audioStream);
            applyVolume();
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            currentPath = filePath;
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("BGM 재생 실패 (" + filePath + "): " + e.getMessage());
            stop();
        }
    }

    // 현재 재생 중인 BGM을 멈추고 리소스를 해제한다.
    public void stop() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
        currentPath = null;
    }
  private void applyVolume() {
        if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        if (volume <= 0.0f) {
            gainControl.setValue(gainControl.getMinimum());
        } else {
            // 0.0~1.0 선형 볼륨을 데시벨(dB)로 변환
            float dB = (float) (20.0 * Math.log10(volume));
            float clamped = Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), dB));
            gainControl.setValue(clamped);
        }
}
}
