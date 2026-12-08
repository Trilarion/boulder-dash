package boulderdash.bridges;

import javazoom.jl.player.FactoryRegistry;
import javazoom.jl.player.advanced.AdvancedPlayer;
import javazoom.jl.player.advanced.PlaybackListener;

import java.io.InputStream;

/**
 * Sound bridge to the JLayer library.
 */
public class SoundJLayerBridge extends PlaybackListener implements Runnable {
    private static final System.Logger LOGGER = System.getLogger(SoundJLayerBridge.class.getName());
    private final InputStream inputStream;
    private static final long STOP_TIMEOUT_MILLIS = 1000;

    private volatile AdvancedPlayer player;
    private volatile Thread playerThread;
    private volatile boolean stopRequested;

    public SoundJLayerBridge(InputStream inputStream) {
        this.inputStream = inputStream;
    }

    /**
     * Play the target sound
     */
    public void play() {
        try {
            player = new AdvancedPlayer(inputStream, FactoryRegistry.systemRegistry().createAudioDevice());

            player.setPlayBackListener(this);
            stopRequested = false;

            playerThread = new Thread(this, "AudioPlayerThread");
            playerThread.start();
        } catch (Exception ex) {
            // sound is not essential, the game goes on without it
            LOGGER.log(System.Logger.Level.WARNING, "Sound could not be started", ex);
        }
    }

    /**
     * Stops the target sound by closing the player (which ends its decode loop)
     * and waits briefly for the player thread to finish.
     */
    public void stop() {
        stopRequested = true;

        AdvancedPlayer currentPlayer = player;
        if (currentPlayer != null) {
            currentPlayer.close();
        }

        Thread currentThread = playerThread;
        if (currentThread != null && currentThread != Thread.currentThread()) {
            try {
                currentThread.join(STOP_TIMEOUT_MILLIS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Runs the player thread
     */
    public void run() {
        try {
            player.play();
        } catch (Exception ex) {
            // closing the player from stop() can make the decoder fail mid-frame; that is expected
            if (!stopRequested) {
                LOGGER.log(System.Logger.Level.WARNING, "Sound playback failed", ex);
            }
        }
    }
}