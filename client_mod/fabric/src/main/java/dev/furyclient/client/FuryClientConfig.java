package dev.furyclient.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

/** Local client-only configuration. No world or server data is written. */
public final class FuryClientConfig {
    private static final int[] CROSSHAIR_COLORS = {
            0xFF37E1CF, 0xFFFFFFFF, 0xFFFFAA5B, 0xFFFF6677
    };

    private static FuryClientConfig instance;

    public boolean showFps = true;
    public boolean showCps = true;
    public boolean showKeystrokes = true;
    public boolean showCoordinates = true;
    public boolean showArmor = false;
    public boolean toggleSprintEnabled = false;
    public boolean toggleSneakEnabled = false;
    public boolean zoomEnabled = true;
    public boolean customCrosshairEnabled = false;
    public int hudScalePercent = 100;
    public int crosshairColorIndex = 0;
    public int crosshairScalePercent = 100;
    public float zoomFactor = 0.35f;

    private final Map<HudWidget, Position> positions = new EnumMap<>(HudWidget.class);

    private FuryClientConfig() {
        resetHudPositions();
    }

    public static synchronized void load() {
        instance = readFromDisk();
    }

    public static synchronized FuryClientConfig get() {
        if (instance == null) instance = readFromDisk();
        return instance;
    }

    private static FuryClientConfig readFromDisk() {
        FuryClientConfig config = new FuryClientConfig();
        Path path = configPath();
        if (!Files.isRegularFile(path)) return config;

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
        } catch (IOException | IllegalArgumentException e) {
            FuryClientMod.LOGGER.warn("Could not read FuryClient HUD settings; using defaults", e);
            return config;
        }

        config.showFps = readBoolean(properties, "hud.fps.enabled", config.showFps);
        config.showCps = readBoolean(properties, "hud.cps.enabled", config.showCps);
        config.showKeystrokes = readBoolean(properties, "hud.keystrokes.enabled", config.showKeystrokes);
        config.showCoordinates = readBoolean(properties, "hud.coordinates.enabled", config.showCoordinates);
        config.showArmor = readBoolean(properties, "hud.armor.enabled", config.showArmor);
        config.toggleSprintEnabled = readBoolean(properties, "module.toggle_sprint.enabled", config.toggleSprintEnabled);
        config.toggleSneakEnabled = readBoolean(properties, "module.toggle_sneak.enabled", config.toggleSneakEnabled);
        config.zoomEnabled = readBoolean(properties, "module.zoom.enabled", config.zoomEnabled);
        config.customCrosshairEnabled = readBoolean(properties, "module.crosshair.enabled", config.customCrosshairEnabled);
        config.hudScalePercent = clamp(readInt(properties, "hud.scale", config.hudScalePercent), 60, 160);
        config.crosshairColorIndex = Math.floorMod(readInt(properties, "crosshair.color", config.crosshairColorIndex), CROSSHAIR_COLORS.length);
        config.crosshairScalePercent = clamp(readInt(properties, "crosshair.scale", config.crosshairScalePercent), 70, 150);
        config.zoomFactor = clamp(readFloat(properties, "zoom.factor", config.zoomFactor), 0.15f, 0.70f);

        for (HudWidget widget : HudWidget.values()) {
            float x = readFloat(properties, "hud." + widget.configKey() + ".x", widget.defaultX());
            float y = readFloat(properties, "hud." + widget.configKey() + ".y", widget.defaultY());
            config.positions.put(widget, new Position(clamp(x, 0f, 1f), clamp(y, 0f, 1f)));
        }
        return config;
    }

    public synchronized void save() {
        Properties properties = new Properties();
        properties.setProperty("hud.fps.enabled", Boolean.toString(showFps));
        properties.setProperty("hud.cps.enabled", Boolean.toString(showCps));
        properties.setProperty("hud.keystrokes.enabled", Boolean.toString(showKeystrokes));
        properties.setProperty("hud.coordinates.enabled", Boolean.toString(showCoordinates));
        properties.setProperty("hud.armor.enabled", Boolean.toString(showArmor));
        properties.setProperty("module.toggle_sprint.enabled", Boolean.toString(toggleSprintEnabled));
        properties.setProperty("module.toggle_sneak.enabled", Boolean.toString(toggleSneakEnabled));
        properties.setProperty("module.zoom.enabled", Boolean.toString(zoomEnabled));
        properties.setProperty("module.crosshair.enabled", Boolean.toString(customCrosshairEnabled));
        properties.setProperty("hud.scale", Integer.toString(clamp(hudScalePercent, 60, 160)));
        properties.setProperty("crosshair.color", Integer.toString(Math.floorMod(crosshairColorIndex, CROSSHAIR_COLORS.length)));
        properties.setProperty("crosshair.scale", Integer.toString(clamp(crosshairScalePercent, 70, 150)));
        properties.setProperty("zoom.factor", Float.toString(clamp(zoomFactor, 0.15f, 0.70f)));

        for (HudWidget widget : HudWidget.values()) {
            Position position = positions.get(widget);
            if (position == null) position = new Position(widget.defaultX(), widget.defaultY());
            properties.setProperty("hud." + widget.configKey() + ".x", Float.toString(position.x));
            properties.setProperty("hud." + widget.configKey() + ".y", Float.toString(position.y));
        }

        Path path = configPath();
        try {
            Files.createDirectories(path.getParent());
            try (OutputStream output = Files.newOutputStream(path)) {
                properties.store(output, "FuryClient client-only HUD settings");
            }
        } catch (IOException e) {
            FuryClientMod.LOGGER.error("Could not save FuryClient HUD settings", e);
        }
    }

    public synchronized float positionX(HudWidget widget) {
        Position position = positions.get(widget);
        return position == null ? widget.defaultX() : position.x;
    }

    public synchronized float positionY(HudWidget widget) {
        Position position = positions.get(widget);
        return position == null ? widget.defaultY() : position.y;
    }

    public synchronized void setPosition(HudWidget widget, float x, float y) {
        positions.put(widget, new Position(clamp(x, 0f, 1f), clamp(y, 0f, 1f)));
    }

    public synchronized void resetHudPositions() {
        positions.clear();
        for (HudWidget widget : HudWidget.values()) {
            positions.put(widget, new Position(widget.defaultX(), widget.defaultY()));
        }
    }

    public boolean isHudWidgetEnabled(HudWidget widget) {
        switch (widget) {
            case FPS: return showFps;
            case CPS: return showCps;
            case KEYSTROKES: return showKeystrokes;
            case COORDINATES: return showCoordinates;
            case ARMOR: return showArmor;
            default: return false;
        }
    }

    public void setHudWidgetEnabled(HudWidget widget, boolean enabled) {
        switch (widget) {
            case FPS: showFps = enabled; break;
            case CPS: showCps = enabled; break;
            case KEYSTROKES: showKeystrokes = enabled; break;
            case COORDINATES: showCoordinates = enabled; break;
            case ARMOR: showArmor = enabled; break;
        }
    }

    public int crosshairColor() {
        return CROSSHAIR_COLORS[Math.floorMod(crosshairColorIndex, CROSSHAIR_COLORS.length)];
    }

    public static int[] crosshairPalette() {
        return CROSSHAIR_COLORS.clone();
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("furyclient.properties");
    }

    private static boolean readBoolean(Properties properties, String key, boolean fallback) {
        String value = properties.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value);
    }

    private static int readInt(Properties properties, String key, int fallback) {
        try {
            return Integer.parseInt(properties.getProperty(key));
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static float readFloat(Properties properties, String key, float fallback) {
        try {
            float value = Float.parseFloat(properties.getProperty(key));
            return Float.isFinite(value) ? value : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static final class Position {
        private final float x;
        private final float y;

        private Position(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }
}
