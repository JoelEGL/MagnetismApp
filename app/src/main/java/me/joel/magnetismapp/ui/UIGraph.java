package me.joel.magnetismapp.ui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.Log;

import androidx.annotation.ColorInt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class UIGraph {

    /* Declaration of variables */

    private String title, xLabel, yLabel;
    private ArrayList<Float> xValues, yValues;
    private float x, y, width, height;

    public UIGraph(String title, String xLabel, String yLabel, ArrayList<Float> xValues, ArrayList<Float> yValues, float x, float y, float width, float height){
        this.title = title;
        this.xLabel = xLabel;
        this.yLabel = yLabel;
        this.xValues = xValues;
        this.yValues = yValues;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void onDraw(Canvas canvas){
        /* Initialize the paints with that the graph should be drawn */
        Paint paint_axis = new Paint();
        paint_axis.setColor(Color.BLACK);
        paint_axis.setStrokeWidth(2f);

        Paint paint_label = new Paint();
        paint_label.setColor(Color.BLACK);

        Paint paint_data = new Paint();
        paint_data.setColor(Color.BLACK);
        paint_data.setStrokeWidth(2f);

        /* Clear the canvas */
        Paint paint_background = new Paint();
        paint_background.setColor(Color.WHITE);
        paint_background.setStyle(Paint.Style.FILL);
        canvas.drawRect(x, y, x + width, y + height, paint_background);

        /* Draw a frame around the graph object */
        paint_background.setColor(Color.BLACK);
        paint_background.setStyle(Paint.Style.STROKE);
        canvas.drawRect(x, y, x + width, y + height, paint_background);

        /* Calculate the actual graph's dimensions respecting the margins in order to have space for the labels */
        int margin_x_left = 110;
        int margin_x_right = 60;
        int margin_y_top = 80;
        int margin_y_bottom = 60;

        float x = this.x + margin_x_left;
        float y = this.y + margin_y_top;
        float width = this.width - margin_x_left - margin_x_right;
        float height = this.height - margin_y_top - margin_y_bottom;

        /* Draw the X- and Y-Axis */
        canvas.drawLine(x, y + height, x + width, y + height, paint_axis); // X-Axis
        canvas.drawLine(x, y, x + width, y, paint_axis); // X-Axis (Top)
        canvas.drawLine(x, y, x, y + height, paint_axis); // Y-Axis
        canvas.drawLine(x + width, y, x + width, y + height, paint_axis); // Y-Axis (Right)

        /* Draw the Y-Scale */
        float y_max = Collections.max(yValues);
        float y_min = Collections.min(yValues);
        float y_diff_abs = Math.abs(y_max - y_min);
        float y_axis_max_points = 10f;
        float dY = height / y_axis_max_points;
        float dY_value = y_diff_abs / y_axis_max_points;

        for(int i = 1; i < y_axis_max_points + 1; i++){
            canvas.drawLine(x, y + height - dY * i, x + 10, y + height - dY * i, paint_axis);
            canvas.drawLine(x + width, y + height - dY * i, x + width - 10, y + height - dY * i, paint_axis); // Right Side

            if(i%2 == 0){
                paint_label.setTextSize(0.015f*this.width);
                float text_height = paint_label.getFontMetrics().descent - paint_label.getFontMetrics().ascent;

                String str_scale_value = String.format(Locale.ENGLISH, "%.2f", y_min + (i - 1) * dY_value);
                canvas.drawText(str_scale_value, x - paint_label.measureText(str_scale_value) * 1.3f, y + height - dY * i + text_height / 2, paint_label);
            }
        }

        /* Draw the X-Scale */
        float x_max = Collections.max(xValues);
        float x_min = Collections.min(xValues);
        float x_axis_max_points = xValues.size() - 1;
        float dX = width / x_axis_max_points;
        int factor_mod_x = xValues.size()/10;

        if(factor_mod_x == 0){
            factor_mod_x = 1;
        }

        for(int i = 0; i < (x_axis_max_points+1); i++){
            int line_length = 10;
            paint_axis.setStrokeWidth(2.0f);

            if(i%factor_mod_x==0){
                line_length = 12;
                paint_axis.setStrokeWidth(3.0f);

                paint_label.setTextSize(0.025f * this.height);
                String str_xscale_value = String.valueOf(xValues.get(i));
                canvas.drawText(str_xscale_value, x + dX * i - paint_label.measureText(str_xscale_value) / 2.0f, y + height + 20, paint_label);
            }

            canvas.drawLine(x + dX * i, y + height, x + dX * i, y + height - line_length, paint_axis);
            canvas.drawLine(x + dX * i, y, x + dX * i, y + line_length, paint_axis); // Top
        }

        /* Draw the value points by connecting two points with a line */
        for(int i = 1; i < yValues.size(); i++){
            if(i >= xValues.size()){
                break;
            }

            float x1 = x + (float) (i-1) * dX;
            float x2 = x + (float) i  * dX;
            float y1 = y + height - (yValues.get(i - 1) - y_min) / (y_max - y_min) * height;
            float y2 = y + height - (yValues.get(i) - y_min) / (y_max - y_min) * height;

            canvas.drawLine(x1, y1, x2, y2, paint_data);
        }

        /* Draw the x-Label */
        paint_label.setTextSize(0.05f * this.height);
        canvas.drawText(xLabel, x + width / 2 - paint_label.measureText(xLabel) / 2, y + height + margin_y_bottom * 0.9f, paint_label);

        /* Draw the y-Label */
        canvas.save();
        canvas.rotate(-90, x - margin_x_left * 0.6f, y + height / 2 + paint_label.measureText(yLabel) / 2);
        canvas.drawText(yLabel, x - margin_x_left * 0.6f, y + height / 2 + paint_label.measureText(yLabel) / 2, paint_label);
        canvas.restore();

        /* Draw the title */
        paint_label.setTextSize(0.055f * this.height);
        paint_label.setTypeface(Typeface.DEFAULT_BOLD);
        canvas.drawText(title, x + width / 2 - paint_label.measureText(title) / 2, y - margin_y_top * 0.35f, paint_label);
    }

    public void setTitle(String title){
        this.title = title;
    }

    public void setXLabel(String xLabel){
        this.xLabel = xLabel;
    }

    public void setYLabel(String yLabel){
        this.yLabel = yLabel;
    }

    public void setXValues(ArrayList<Float> xValues){
        this.xValues = xValues;
    }

    public void setYValues(ArrayList<Float> yValues){
        this.yValues = yValues;
    }

    public void setX(float x){ this.x = x; }

    public void setY(float y){ this.y = y; }

    public void setWidth(float width) { this.width = width; }

    public void setHeight(float height) { this.height = height; }

    public boolean pointInGraph(float point_x, float point_y){
        /* Check if the point is inside the graph and return true if it is */
        return (point_x >= this.x && point_x <= this.x + this.width && point_y >= this.y && point_y <= this.y + this.height);
    }
}
