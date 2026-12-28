package dev.ccnc.home;

/** Shared drawing and touch geometry for a wide Home widget, in card-local coordinates. */
final class RichWidgetLayout {
    final float width, height, pad, gap, buttonTop, buttonWidth, buttonHeight;
    final int details, buttons;

    static boolean fits(float w, float h, float dp) {
        return dp > 0 && w >= 300 * dp && h >= 170 * dp && w >= h * 1.05f;
    }

    RichWidgetLayout(float w, float h, float dp, int details, int buttons) {
        width = w; height = h;
        pad = Math.min(24 * dp, h * .08f);
        gap = 8 * dp;
        this.details = Math.min(Math.max(0, details), w >= 570 * dp ? 4 : 2);
        this.buttons = Math.min(3, Math.min(Math.max(0, buttons),
                Math.max(0, (int) ((w - 2 * pad + gap) / (88 * dp + gap)))));
        buttonHeight = Math.min(58 * dp, h * .22f);
        buttonTop = h - pad - buttonHeight;
        buttonWidth = this.buttons == 0 ? 0 : (w - 2 * pad - (this.buttons - 1) * gap) / this.buttons;
    }

    float buttonLeft(int i) { return pad + i * (buttonWidth + gap); }

    int hit(float x, float y) {
        if (y < buttonTop || y >= buttonTop + buttonHeight) return -1;
        for (int i = 0; i < buttons; i++)
            if (x >= buttonLeft(i) && x < buttonLeft(i) + buttonWidth) return i;
        return -1;
    }
}
