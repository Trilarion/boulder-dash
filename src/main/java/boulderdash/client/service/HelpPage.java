package boulderdash.client.service;

import org.jetbrains.annotations.NotNull;

/**
 * The pages of the user manual that can be opened directly. The manual is built from {@code docs/manual}.
 */
public enum HelpPage {
    CONTENTS("index"),
    PLAYING("playing"),
    EDITOR("editor");

    private final String name;

    HelpPage(String name) {
        this.name = name;
    }

    /**
     * @return Path in the resources
     */
    public @NotNull String path() {
        return "/manual/" + name + ".html";
    }
}
