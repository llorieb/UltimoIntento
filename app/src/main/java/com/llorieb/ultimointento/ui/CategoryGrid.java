package com.llorieb.ultimointento.ui;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;

/** Direct RadioButton children preserve RadioGroup selection and keyboard behaviour. */
public final class CategoryGrid extends RadioGroup {
    private int columns = 2;
    private int rowHeight;
    private final int gap;

    public CategoryGrid(Context context, AttributeSet attrs) {
        super(context, attrs);
        gap = dp(8);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    public void configure(int columns, int dialogHeight) {
        this.columns = columns;
        int iconHeight = dp(columns == 3 ? 64 : 58);
        if (dialogHeight < dp(575)) iconHeight = dp(44);
        if (dialogHeight < dp(400)) iconHeight = dp(34);

        for (int index = 0; index < getChildCount(); index++) {
            RadioButton choice = (RadioButton) getChildAt(index);
            Drawable picture = choice.getCompoundDrawables()[1];
            int width = Math.round(iconHeight * (float) picture.getIntrinsicWidth()
                    / picture.getIntrinsicHeight());
            picture.setBounds(0, 0, width, iconHeight);
            choice.setCompoundDrawables(null, picture, null, null);
            choice.setPadding(dp(3), gap, dp(3), gap);
        }
        requestLayout();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int cellWidth = Math.max(1, (width - (columns - 1) * gap) / columns);
        int childWidth = MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY);
        rowHeight = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            child.measure(childWidth, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            rowHeight = Math.max(rowHeight, child.getMeasuredHeight());
        }
        int childHeight = MeasureSpec.makeMeasureSpec(rowHeight, MeasureSpec.EXACTLY);
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).measure(childWidth, childHeight);
        }
        int rows = (getChildCount() + columns - 1) / columns;
        setMeasuredDimension(width, resolveSize(rows * rowHeight + (rows - 1) * gap, heightSpec));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            int x = (i % columns) * (child.getMeasuredWidth() + gap);
            int y = (i / columns) * (rowHeight + gap);
            child.layout(x, y, x + child.getMeasuredWidth(), y + rowHeight);
        }
    }
}
