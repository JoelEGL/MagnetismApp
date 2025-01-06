package me.joel.magnetismapp.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;

import me.joel.magnetismapp.MainActivity;
import me.joel.magnetismapp.file.FileManager;
import me.joel.magnetismapp.fragments.Fragment_Analysis;
import me.joel.magnetismapp.ui.UIGraph;

public class View_Analysis extends View {

    /* Declaration of variables */
    private FileManager fileManager;

    private UIGraph graph;

    public View_Analysis(Context context, AttributeSet attrs) {
        super(context, attrs);

        /* Initialize the file manager */
        MainActivity mainActivity = (MainActivity) getContext();
        this.fileManager = mainActivity.file_manager;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        if(this.graph != null){ // If the graph object isn't null
            /* Call the onDraw method of the graph object */
            graph.onDraw(canvas);
        } else { // If the graph is null (so there's not enough data to draw it)
            /* Inform the user through a message that there isn't enough data available */
            Paint paint = new Paint();
            paint.setColor(Color.BLACK);
            paint.setTextSize(50.0f);
            paint.setTextAlign(Paint.Align.CENTER);

            canvas.drawText("Not enough data available.", this.getWidth()/2.0f, this.getHeight() * 0.4f, paint);
        }
    }

    public void updateGraph(int time, String file_name){
        /* Receive the requested timed (last hour, last day, ..) data from the file manager */
        LinkedHashMap<LocalDateTime, Float> values = fileManager.getTimedData(time, file_name);

        ArrayList<Float> xValues = new ArrayList<>();
        ArrayList<Float> yValues = new ArrayList<>();

        String xLabel, yLabel, title;

        /* Based on what data the current graph should show, set the appropriate yLabel, xLabel and title */
        switch(file_name){
            case FileManager.FILE_Y:
                yLabel = "By (µT)";
                title = "Magnetische Feldstärke in Y-Richtung";
                break;
            case FileManager.FILE_Z:
                yLabel = "Bz (µT)";
                title = "Magnetische Feldstärke in Z-Richtung";
                break;
            case FileManager.FILE_TOTAL:
                yLabel = "B (µT)";
                title = "Magnetische Feldstärke";
                break;
            default:
                yLabel = "Bx (µT)";
                title = "Magnetische Feldstärke in X-Richtung";
        }

        switch(time) {
            case FileManager.TIME_DAY:
                xLabel = "Zeit (Hour of Day)";
                break;
            case FileManager.TIME_WEEK:
            case FileManager.TIME_MONTH:
                xLabel = "Zeit (Day of Month)";
                break;
            default:
                xLabel = "Zeit (Minute of Hour)";
                break;
        }

        if(time == FileManager.TIME_HOUR){ // If the time is set to "last hour"
            LocalDateTime[] time_values = values.keySet().toArray(new LocalDateTime[0]);

            if(values.size() > 1){
                for(int i = 0; i < values.keySet().size(); i++){
                    LocalDateTime time_value = time_values[i];
                    int minute = time_value.getMinute();

                    /* If there's a time difference of more than one minute between two consecutive values, fill in the missing values for UIGraph */
                    if(i > 0){
                        LocalDateTime time_value_pre = time_values[i-1];
                        int minute_pre = time_value_pre.getMinute();

                        int minute_diff = (minute - minute_pre)%60;

                        if(minute_diff > 1){ // Time difference grater than one minute
                            for(int j = 0; j < minute_diff - 1; j++){
                                /* Fill up the missing values with the previous value */
                                xValues.add((float) ((minute_pre + j + 1)%60));
                                yValues.add(values.get(time_value_pre));
                            }
                        }
                    }

                    /* Add the current value to the xValues and yValues */
                    xValues.add((float) minute);
                    yValues.add(values.get(time_value));
                }
            }

        } else if(time == FileManager.TIME_DAY){ // If the time is set to last day
            values = this.fileManager.getAverageTimedData(FileManager.TIME_DAY, file_name);
            LocalDateTime[] time_values = values.keySet().toArray(new LocalDateTime[0]);

            if(values.size() > 1){
                for(int i = 0; i < values.keySet().size(); i++){
                    LocalDateTime time_value = time_values[i];
                    int hour = time_value.getHour();

                    /* If there's a time difference of more than one hour between two consecutive values, fill in the missing values for UIGraph */
                    if(i > 0){
                        LocalDateTime time_value_pre = time_values[i-1];
                        int hour_pre = time_value_pre.getHour();

                        int hour_diff = (hour - hour_pre)%24;

                        if(hour_diff > 1){ // Time difference of more than one hour
                            for(int j = 0; j < hour_diff - 1; j++){
                                /* Fill up the missing values with the previous value */
                                xValues.add((float) ((hour_pre + j + 1)%24));
                                yValues.add(values.get(time_value_pre));
                            }
                        }
                    }

                    /* Add the current value to the xValues and yValues */
                    xValues.add((float) hour);
                    yValues.add(values.get(time_value));
                }
            }
        } else if(time == FileManager.TIME_WEEK || time == FileManager.TIME_MONTH){ // If the time is set to last week or last month
            values = this.fileManager.getAverageTimedData(time, file_name);
            LocalDateTime[] time_values = values.keySet().toArray(new LocalDateTime[0]);

            if(values.size() > 1){
                for(int i = 0; i < values.keySet().size(); i++){
                    LocalDateTime time_value = time_values[i];
                    int day = time_value.getDayOfMonth();

                    /* If there's a time difference of more than one day between two consecutive values, fill in the missing values for UIGraph */
                    if(i > 0){
                        LocalDateTime time_value_pre = time_values[i-1];
                        int day_pre = time_value_pre.getDayOfMonth();

                        int day_diff = (day - day_pre) % time_value_pre.getMonth().length(false);

                        if(day_diff > 1){ // Time difference of more than one day
                            for(int j = 0; j < day_diff - 1; j++){
                                /* Fill up the missing values with the previous value */
                                xValues.add((float) ((day_pre + j + 1) % time_value_pre.getMonth().length(false)));
                                yValues.add(values.get(time_value_pre));
                            }
                        }
                    }

                    /* Add the current value to the xValues and yValues */
                    xValues.add((float) day);
                    yValues.add(values.get(time_value));
                }
            }
        }

        if(!xValues.isEmpty() && !yValues.isEmpty() && xValues.size() == yValues.size()){ // If there's enough data for the current time-direction selection
            /* Create the graph object */
            this.graph = new UIGraph(title, xLabel, yLabel, xValues, yValues,
                    0.1f * this.getWidth(), 0.1f * this.getHeight(), 0.8f*this.getWidth(), 0.6f*this.getHeight());
        } else { // If there's not enough data for the current time-direction selection
            /* Set the graph to null */
            this.graph = null;
        }

        /* Invalidate the view */
        this.invalidate();

    }

}
