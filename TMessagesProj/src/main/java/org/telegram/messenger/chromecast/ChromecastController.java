package org.telegram.messenger.chromecast;

import java.io.File;

// ponytail: GMS Cast removed for FLOSS; casting disabled.
public class ChromecastController {
    private static final ChromecastController INSTANCE = new ChromecastController();

    private ChromecastController() {
    }

    public static ChromecastController getInstance() {
        return INSTANCE;
    }

    public boolean isCasting() {
        return false;
    }

    public void setCurrentMediaAndCastIfNeeded(ChromecastMediaVariations newMedia) {
    }

    public String setCover(File file) {
        return "";
    }
}
