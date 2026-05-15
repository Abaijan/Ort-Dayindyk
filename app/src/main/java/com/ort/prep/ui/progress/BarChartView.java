package com.ort.prep.ui.progress;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import java.util.*;

/**
 * Простой столбчатый график прогресса по темам.
 * Написан на чистом Canvas — никаких сторонних библиотек.
 */
public class BarChartView extends View {

    private final Paint barPaint    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint weakPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bgPaint     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);

    private List<BarEntry> entries = new ArrayList<>();

    private static final int COLOR_GOOD  = Color.parseColor("#2E7D32");
    private static final int COLOR_MID   = Color.parseColor("#F57F17");
    private static final int COLOR_WEAK  = Color.parseColor("#C62828");
    private static final int COLOR_GRID  = Color.parseColor("#22000000");
    private static final int COLOR_BG    = Color.parseColor("#F5F7FA");
    private static final float WEAK_LINE = 60f;

    public static class BarEntry {
        public final String label;
        public final float  value;  // 0–100
        public BarEntry(String label, float value) {
            this.label = label;
            this.value = value;
        }
    }

    public BarChartView(Context context) { this(context, null); }
    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        barPaint.setStyle(Paint.Style.FILL);

        weakPaint.setStyle(Paint.Style.STROKE);
        weakPaint.setColor(COLOR_WEAK);
        weakPaint.setStrokeWidth(2f);
        weakPaint.setPathEffect(new DashPathEffect(new float[]{8, 6}, 0));

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(28f);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        labelPaint.setColor(Color.parseColor("#555555"));
        labelPaint.setTextSize(22f);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        bgPaint.setColor(COLOR_BG);
        bgPaint.setStyle(Paint.Style.FILL);

        gridPaint.setColor(COLOR_GRID);
        gridPaint.setStrokeWidth(1f);
    }

    public void setEntries(List<BarEntry> entries) {
        this.entries = entries != null ? entries : new ArrayList<>();
        invalidate();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        setMeasuredDimension(w, 320);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (entries.isEmpty()) return;

        float W = getWidth();
        float H = getHeight();
        float paddingLeft   = 16f;
        float paddingRight  = 16f;
        float paddingTop    = 20f;
        float paddingBottom = 56f;  // room for labels

        float chartH = H - paddingTop - paddingBottom;
        float chartW = W - paddingLeft - paddingRight;

        // Background
        canvas.drawRect(0, 0, W, H, bgPaint);

        // Grid lines at 25, 50, 75, 100
        int[] gridLines = {25, 50, 75, 100};
        for (int g : gridLines) {
            float y = paddingTop + chartH * (1f - g / 100f);
            canvas.drawLine(paddingLeft, y, W - paddingRight, y, gridPaint);
        }

        // Dashed line at 60% (weak threshold)
        float weakY = paddingTop + chartH * (1f - WEAK_LINE / 100f);
        canvas.drawLine(paddingLeft, weakY, W - paddingRight, weakY, weakPaint);

        // Draw bars
        int n = entries.size();
        float totalGap = chartW * 0.3f;
        float barW = (chartW - totalGap) / n;
        float gap   = totalGap / (n + 1);

        for (int i = 0; i < n; i++) {
            BarEntry e = entries.get(i);
            float val = Math.max(0, Math.min(100, e.value));

            float left   = paddingLeft + gap + i * (barW + gap);
            float right  = left + barW;
            float top    = paddingTop + chartH * (1f - val / 100f);
            float bottom = paddingTop + chartH;

            // Color by value
            if (val >= 80)       barPaint.setColor(COLOR_GOOD);
            else if (val >= 60)  barPaint.setColor(COLOR_MID);
            else                 barPaint.setColor(COLOR_WEAK);

            RectF rect = new RectF(left, top, right, bottom);
            canvas.drawRoundRect(rect, 8f, 8f, barPaint);

            // Percent label inside bar (if bar tall enough)
            if (val > 15) {
                textPaint.setTextSize(Math.min(28f, barW * 0.5f));
                canvas.drawText(
                        Math.round(val) + "%",
                        left + barW / 2f,
                        top + (bottom - top) / 2f + 10f,
                        textPaint
                );
            }

            // Topic label below bar
            labelPaint.setTextSize(Math.min(22f, barW * 0.4f));
            // Truncate long labels
            String lbl = e.label.length() > 8 ? e.label.substring(0, 7) + "…" : e.label;
            canvas.drawText(lbl, left + barW / 2f, H - 14f, labelPaint);
        }
    }
}
