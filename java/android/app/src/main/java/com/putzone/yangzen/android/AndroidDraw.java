package com.putzone.yangzen.android;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.putzone.yangzen.core.Draw;

/**
 * Implementação de Draw com Canvas/Paint do Android.
 * É o espelho do SwingDraw do PC: mesmas primitivas, outra biblioteca.
 */
public class AndroidDraw implements Draw {
    private Canvas canvas;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rectF = new RectF();
    private final Path path = new Path();

    public AndroidDraw(Canvas canvas) {
        this.canvas = canvas;
    }

    /** Reapontar para o canvas do frame atual, para reutilizar o objeto. */
    public void setCanvas(Canvas canvas) {
        this.canvas = canvas;
    }

    private void fill(int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(null);
        paint.setColor(color);
    }

    @Override public void rect(float x, float y, float w, float h, int color) {
        fill(color);
        canvas.drawRect(x, y, x + w, y + h, paint);
    }

    @Override public void roundRect(float x, float y, float w, float h, float radius, int color) {
        fill(color);
        rectF.set(x, y, x + w, y + h);
        canvas.drawRoundRect(rectF, radius, radius, paint);
    }

    @Override public void oval(float x, float y, float w, float h, int color) {
        fill(color);
        rectF.set(x, y, x + w, y + h);
        canvas.drawOval(rectF, paint);
    }

    @Override public void circle(float cx, float cy, float r, int color) {
        fill(color);
        canvas.drawCircle(cx, cy, r, paint);
    }

    @Override public void line(float x1, float y1, float x2, float y2, float thickness, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setShader(null);
        paint.setColor(color);
        paint.setStrokeWidth(thickness);
        paint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawLine(x1, y1, x2, y2, paint);
    }

    @Override public void triangle(float x1, float y1, float x2, float y2,
                                   float x3, float y3, int color) {
        fill(color);
        path.reset();
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
        path.lineTo(x3, y3);
        path.close();
        canvas.drawPath(path, paint);
    }

    @Override public void text(String s, float x, float y, float size, int color,
                               boolean bold, int align) {
        fill(color);
        paint.setTextSize(size);
        paint.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        paint.setTextAlign(switch (align) {
            case 1 -> Paint.Align.CENTER;
            case 2 -> Paint.Align.RIGHT;
            default -> Paint.Align.LEFT;
        });
        canvas.drawText(s, x, y, paint);
    }

    @Override public void verticalGradient(float x, float y, float w, float h,
                                           int topColor, int bottomColor) {
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(x, y, x, y + h,
                topColor, bottomColor, Shader.TileMode.CLAMP));
        canvas.drawRect(x, y, x + w, y + h, paint);
        paint.setShader(null);
    }

    @Override public void save() { canvas.save(); }
    @Override public void restore() { canvas.restore(); }
    @Override public void translate(float x, float y) { canvas.translate(x, y); }
}
