import javax.sound.sampled.*;

public class SoundManager {
    private static final int SAMPLE_RATE = 44100;
    
    // Frequencies for each color (Hz)
    private static final int[] FREQUENCIES = {
            330,  // Green - E4
            250,  // Red - B3
            330,  // Yellow - E4
            494   // Blue - B4
    };
    
    public void playSound(int colorIndex) {
        new Thread(() -> {
            try {
                byte[] soundData = generateTone(FREQUENCIES[colorIndex], 250);
                playAudio(soundData);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    public void playGameOverSound() {
        new Thread(() -> {
            try {
                // Play a descending tone
                byte[] sound1 = generateTone(400, 150);
                byte[] sound2 = generateTone(300, 150);
                playAudio(concatenate(sound1, sound2));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    public void playErrorSound() {
        new Thread(() -> {
            try {
                // Play a buzzer sound
                byte[] soundData = generateTone(200, 300);
                playAudio(soundData);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    private byte[] generateTone(int frequency, int durationMs) {
        int samples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        byte[] soundData = new byte[samples * 2]; // 16-bit audio = 2 bytes per sample
        
        for (int i = 0; i < samples; i++) {
            double angle = 2.0 * Math.PI * frequency * i / SAMPLE_RATE;
            short sample = (short) (32767 * Math.sin(angle) * 0.3); // 30% volume
            
            // Little-endian encoding
            soundData[2 * i] = (byte) (sample & 0xFF);
            soundData[2 * i + 1] = (byte) ((sample >> 8) & 0xFF);
        }
        
        return soundData;
    }
    
    private void playAudio(byte[] audioData) throws LineUnavailableException {
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
        SourceDataLine line = AudioSystem.getSourceDataLine(format);
        line.open(format, audioData.length);
        line.start();
        line.write(audioData, 0, audioData.length);
        line.drain();
        line.close();
    }
    
    private byte[] concatenate(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }
}
