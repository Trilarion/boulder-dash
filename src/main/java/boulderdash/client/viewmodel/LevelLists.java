package boulderdash.client.viewmodel;

import boulderdash.client.service.DialogService;
import boulderdash.storage.LevelStore;

import java.io.IOException;
import java.util.List;

/**
 * Lists the levels a user can choose from.
 */
final class LevelLists {

    private LevelLists() {
    }

    /**
     * @return Identifiers of all levels, or only of the bundled ones if the saved ones cannot be listed
     */
    static List<String> available(LevelStore store, DialogService dialogs) {
        try {
            return store.listLevelIds();
        } catch (IOException e) {
            dialogs.showError("Saved levels could not be listed in " + store.userLevelDirectory(), e);
            return store.listBundledLevelIds();
        }
    }
}
