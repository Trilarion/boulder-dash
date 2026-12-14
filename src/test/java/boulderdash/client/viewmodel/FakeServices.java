package boulderdash.client.viewmodel;

import boulderdash.client.service.AudioService;
import boulderdash.client.service.DialogService;
import boulderdash.client.service.HelpPage;
import boulderdash.client.service.Navigator;
import boulderdash.client.service.Sound;
import boulderdash.model.GameResult;
import boulderdash.model.InvalidLevelException;
import boulderdash.storage.LevelLoadException;

import java.util.ArrayList;
import java.util.List;

/**
 * Records what a view model does, instead of playing sound and opening windows.
 */
final class FakeServices implements AudioService, DialogService, Navigator {
    final List<String> calls = new ArrayList<>();
    /** Is thrown when a game is started, if not null. */
    LevelLoadException gameProblem;

    /** Returns the calls since the last time. */
    List<String> takeCalls() {
        List<String> taken = List.copyOf(calls);
        calls.clear();
        return taken;
    }

    @Override
    public void startMusic() {
        calls.add("start music");
    }

    @Override
    public void stopMusic() {
        calls.add("stop music");
    }

    @Override
    public void play(Sound sound) {
        calls.add("play " + sound);
    }

    @Override
    public void showInfo(String message) {
        calls.add("info " + message);
    }

    @Override
    public void showWarning(String message) {
        calls.add("warning " + message);
    }

    @Override
    public void showError(String message, Throwable error) {
        calls.add("error " + message);
    }

    @Override
    public void showMenu() {
        calls.add("menu");
    }

    @Override
    public void showGame(String levelId) throws LevelLoadException, InvalidLevelException {
        if (gameProblem != null) {
            throw gameProblem;
        }
        calls.add("game " + levelId);
    }

    @Override
    public void showEditor() {
        calls.add("editor");
    }

    @Override
    public void showHelp(HelpPage page) {
        calls.add("help " + page);
    }

    @Override
    public void showResult(GameResult result) {
        calls.add("result " + result);
    }

    @Override
    public void quit() {
        calls.add("quit");
    }
}
