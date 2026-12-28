package dev.ccnc.home;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.text.TextUtils;

/** A wide card's actual content, instead of enlarging its compact icon. No car calls from drawing. */
final class RichWidget {
    static final class Data {
        String title = "", value = "", line = "";
        Bitmap image;
        Drawable drawable;
        String[] labels = {}, values = {}, ids = {}, buttons = {};
        boolean[] buttonOn = {};
        int progress = -1;
        boolean busy, on;
        Data(String title, String value, String line) { this.title = title; this.value = value; this.line = line; }
        Data details(String[] labels, String[] values) { this.labels = labels; this.values = values; return this; }
    }
    private final float dp;
    private final TextPaint bold = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint normal = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bitmap = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF rect = new RectF();

    RichWidget(float dp, Typeface b, Typeface n) { this.dp = dp; bold.setTypeface(b); normal.setTypeface(n); }

    boolean fits(RectF r) { return RichWidgetLayout.fits(r.width(), r.height(), dp); }

    private RichWidgetLayout layout(RectF r, Data d) {
        return new RichWidgetLayout(r.width(), r.height(), dp, Math.min(d.labels.length, d.values.length),
                Math.min(d.ids.length, d.buttons.length));
    }

    String buttonAt(RectF r, Data d, float x, float y) {
        if (d == null || !fits(r)) return null;
        int i = layout(r, d).hit(x - r.left, y - r.top);
        return i < 0 ? null : d.ids[i];
    }

    void draw(Canvas c, RectF r, Data d) {
        RichWidgetLayout l = layout(r, d);
        Theme t = Theme.current;
        c.save(); c.translate(r.left, r.top); c.clipRect(0, 0, l.width, l.height);
        float p = l.pad, bottom = l.buttons > 0 ? l.buttonTop - p * .5f : l.height - p;
        float inner = l.width - p * 2;
        float leftWidth = l.details == 0 ? inner : inner * .52f;
        float right = p + leftWidth + l.gap * 1.5f;
        float rightWidth = l.width - p - right;
        float contentTop = p + 22 * dp;
        float art = Math.min(76 * dp, Math.min(leftWidth * .31f, Math.max(0, bottom - contentTop - 8 * dp)));
        float textX = p, textWidth = leftWidth;
        if ((d.image != null || d.drawable != null) && art >= 32 * dp) {
            image(c, d, p, contentTop + 12 * dp, art);
            textX += art + l.gap * 1.5f; textWidth -= art + l.gap * 1.5f;
        }
        text(c, bold, d.title, p, p + 18 * dp, inner, 18 * dp, t.subtitle);
        float contentHeight = Math.max(0, bottom - contentTop);
        float valueSize = Math.min(48 * dp, contentHeight * .38f);
        text(c, bold, d.value, textX, contentTop + valueSize + 4 * dp, textWidth, valueSize, t.title);
        float lineY = contentTop + valueSize + 26 * dp;
        if (lineY < bottom) text(c, normal, d.line, textX, lineY, textWidth, 18 * dp, t.subtitle);
        if (d.progress >= 0 && bottom - contentTop >= 60 * dp) {
            float y = bottom - 8 * dp;
            rect.set(p, y, p + leftWidth, y + 5 * dp);
            fill.setColor(t.press); c.drawRoundRect(rect, 3 * dp, 3 * dp, fill);
            rect.right = rect.left + rect.width() * Math.min(100, d.progress) / 100f;
            fill.setColor(t.accent()); c.drawRoundRect(rect, 3 * dp, 3 * dp, fill);
        }
        int cols = l.details > 2 ? 2 : 1;
        int rows = (l.details + cols - 1) / cols;
        float cellWidth = (rightWidth - (cols - 1) * l.gap) / cols;
        float cellHeight = rows == 0 ? 0 : contentHeight / rows;
        for (int i = 0; i < l.details && cellWidth > 0; i++) {
            float x = right + (i % cols) * (cellWidth + l.gap), y = contentTop + (i / cols) * cellHeight;
            float labelSize = Math.min(16 * dp, cellHeight * .28f);
            float itemSize = Math.min(28 * dp, cellHeight * .37f);
            text(c, normal, d.labels[i], x, y + labelSize, cellWidth, labelSize, t.subtitle);
            text(c, bold, d.values[i], x, y + labelSize + itemSize + 4 * dp, cellWidth, itemSize, t.title);
        }
        for (int i = 0; i < l.buttons; i++) {
            float x = l.buttonLeft(i);
            rect.set(x, l.buttonTop, x + l.buttonWidth, l.buttonTop + l.buttonHeight);
            boolean on = i < d.buttonOn.length && d.buttonOn[i];
            fill.setColor(on && !d.busy ? t.accent() : t.press);
            c.drawRoundRect(rect, 10 * dp, 10 * dp, fill);
            bold.setTextAlign(Paint.Align.CENTER);
            text(c, bold, d.buttons[i], rect.centerX(), rect.centerY() + 6 * dp,
                    rect.width() - l.gap, 18 * dp, on && !d.busy ? 0xFF102030 : t.title);
            bold.setTextAlign(Paint.Align.LEFT);
        }
        if (d.on) {
            fill.setStyle(Paint.Style.STROKE); fill.setStrokeWidth(2 * dp); fill.setColor(t.accent());
            rect.set(dp, dp, l.width - dp, l.height - dp);
            c.drawRoundRect(rect, 14 * dp, 14 * dp, fill); fill.setStyle(Paint.Style.FILL);
        }
        c.restore();
    }

    private void image(Canvas c, Data d, float x, float y, float size) {
        if (d.image != null) {
            float scale = Math.min(size / d.image.getWidth(), size / d.image.getHeight());
            float w = d.image.getWidth() * scale, h = d.image.getHeight() * scale;
            rect.set(x + (size - w) / 2, y + (size - h) / 2, x + (size + w) / 2, y + (size + h) / 2);
            c.drawBitmap(d.image, null, rect, bitmap);
        } else if (d.drawable != null) {
            d.drawable.setBounds(Math.round(x), Math.round(y), Math.round(x + size), Math.round(y + size)); d.drawable.draw(c);
        }
    }

    private static void text(Canvas c, TextPaint p, String value, float x, float y, float w, float size, int color) {
        if (value == null || value.isEmpty() || w <= 0 || size <= 0) return;
        p.setColor(color); p.setTextSize(size);
        c.drawText(TextUtils.ellipsize(value, p, w, TextUtils.TruncateAt.END).toString(), x, y, p);
    }
}
