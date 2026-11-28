package dev.furyclient.client;

/** HUD widgets are deliberately limited to client-observable information. */
public enum HudWidget {
    FPS("fps", 0.02f, 0.02f),
    CPS("cps", 0.02f, 0.125f),
    KEYSTROKES("keystrokes", 0.98f, 0.98f),
    COORDINATES("coordinates", 0.02f, 0.23f),
    ARMOR("armor", 0.02f, 0.335f);

    private final String configKey;
    private final float defaultX;
    private final float defaultY;

    HudWidget(String configKey, float defaultX, float defaultY) {
        this.configKey = configKey;
        this.defaultX = defaultX;
        this.defaultY = defaultY;
    }

    public String configKey() {
        return configKey;
    }

    public float defaultX() {
        return defaultX;
    }

    public float defaultY() {
        return defaultY;
    }
}
