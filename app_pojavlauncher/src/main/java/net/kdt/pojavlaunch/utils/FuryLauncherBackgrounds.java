package net.kdt.pojavlaunch.utils;

import androidx.annotation.DrawableRes;

import net.kdt.pojavlaunch.R;

/** Resolves the persisted launcher background ID to a bundled, known-safe drawable. */
public final class FuryLauncherBackgrounds {
    public static final String DEFAULT_ID = "default";

    private FuryLauncherBackgrounds() { }

    @DrawableRes
    public static int drawableFor(String backgroundId) {
        if ("aurora".equals(backgroundId)) return R.drawable.fury_background_aurora;
        if ("ember".equals(backgroundId)) return R.drawable.fury_background_ember;
        if ("glacier".equals(backgroundId)) return R.drawable.fury_background_glacier;
        return R.drawable.fury_launcher_background;
    }
}
