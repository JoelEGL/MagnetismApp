package me.joel.magnetismapp.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.joel.magnetismapp.R;

public class View_Detector extends View {

    /* Declaration and initialization of variables */
    float max_value = Float.NEGATIVE_INFINITY;
    float current_value = Float.NEGATIVE_INFINITY;

    public View_Detector(Context context) {
        super(context);
    }

    public View_Detector(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        Paint paint_filling = new Paint();
        paint_filling.setStyle(Paint.Style.FILL);

        if(max_value != Float.NEGATIVE_INFINITY && current_value != Float.NEGATIVE_INFINITY){ // Fill the bar only if current_value and max_value aren't NEGATIVE_INFINITY
            float fraction = current_value / max_value;

            if(fraction > 1.0){
                fraction = 1;
            }

            /* Depends on how close the current_value is to the max value, change the bar filling color to either green, yellow or red */
            if(fraction <= 0.5f){
                paint_filling.setColor(Color.GREEN);
            } else if(fraction <= 0.9f){
                paint_filling.setColor(Color.YELLOW);
            } else {
                paint_filling.setColor(Color.RED);
            }

            /* Draw the bar filling */
            canvas.drawRect(0.4f * getWidth(), 0.9f * getHeight() - fraction * 0.8f * getHeight(), 0.6f * getWidth(), 0.9f * getHeight(), paint_filling);
        }

        /* Draw the bar's frame */

        Paint paint_frame = new Paint();
        paint_frame.setStrokeWidth(2.0f);
        paint_frame.setColor(Color.BLACK);
        paint_frame.setStyle(Paint.Style.STROKE);

        canvas.drawRect(0.4f * this.getWidth(), 0.1f * getHeight(), 0.6f * getWidth(), 0.9f * this.getHeight(), paint_frame);

    }

    public void update(float max_value, float current_value){
        /* Change the current_value and max_value and invalidate the view */
        this.max_value = max_value;
        this.current_value = current_value;
        this.invalidate();
    }
}
