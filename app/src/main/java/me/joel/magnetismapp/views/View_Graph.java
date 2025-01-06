package me.joel.magnetismapp.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;

import java.util.ArrayList;

import me.joel.magnetismapp.ui.UIGraph;

public class View_Graph extends View {

    /* Declaration and partially initialization of the variables needed for the graphs */
    private ArrayList<Float> values_x, values_y, values_z;

    private UIGraph graph_x, graph_y, graph_z;

    private boolean graph_x_paused = false, graph_y_paused = false, graph_z_paused = false;

    public View_Graph(Context context) {
        super(context);
    }

    public View_Graph(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        /* Call each graph objects onDraw method as long as the graph object exists */

        if(graph_x != null){
            graph_x.onDraw(canvas);
        }

        if(graph_y != null){
            graph_y.onDraw(canvas);
        }

        if(graph_z != null){
            graph_z.onDraw(canvas);
        }
    }

    public void setXValues(ArrayList<Float> values_x){
        this.values_x = values_x;
    }

    public void setYValues(ArrayList<Float> values_y){
        this.values_y = values_y;
    }

    public void setZValues(ArrayList<Float> values_z){
        this.values_z = values_z;
    }

    public void updateGraph(){

        if(values_x != null && !graph_x_paused){ // If there a x-Values and the x graph hasn't been paused
            int max_time = 21;

            /* Fill in the y-Values */

            ArrayList<Float> values = new ArrayList<>();

            if(values_x.size() < max_time){
                max_time = values_x.size();
                values = values_x;
            } else {
                for(int i = 0; i < max_time; i++){
                    values.add(values_x.get(values_x.size() - 21 + i));
                }
            }

            /* Fill in the x-Values */

            ArrayList<Float> time = new ArrayList<>();

            for(int i = -max_time + 1; i <= 0; i++){
                time.add((float) i);
            }

            /* Initialize the graph_x object */
            graph_x = new UIGraph("Magnetische Feldstärke X-Richtung", "Zeit (s)", "Bx (µT)", time, values, 10, 10, getWidth() - 20, getHeight() * 0.3f);
        }

        if(values_y != null && !graph_y_paused){ // If there a y-Values and the y graph hasn't been paused
            int max_time = 21;

            /* Fill in the y-Values */

            ArrayList<Float> values = new ArrayList<>();

            if(values_y.size() < max_time){
                max_time = values_y.size();
                values = values_y;
            } else {
                for(int i = 0; i < max_time; i++){
                    values.add(values_y.get(values_y.size() - 21 + i));
                }
            }

            /* Fill in the x-Values */

            ArrayList<Float> time = new ArrayList<>();

            for(int i = -max_time + 1; i <= 0; i++){
                time.add((float) i);
            }

            /* Initialize the graph_y object */
            graph_y = new UIGraph("Magnetische Feldstärke Y-Richtung", "Zeit (s)", "By (µT)", time, values, 10, 10 + getHeight() * 0.33f, getWidth() - 20, getHeight() * 0.3f);
        }

        if(values_z != null && !graph_z_paused){ // If there a z-Values and the z graph hasn't been paused
            int max_time = 21;

            /* Fill in the y-Values */

            ArrayList<Float> values = new ArrayList<>();

            if(values_z.size() < max_time){
                max_time = values_z.size();
                values = values_z;
            } else {
                for(int i = 0; i < max_time; i++){
                    values.add(values_z.get(values_z.size() - 21 + i));
                }
            }

            /* Fill in the x-Values */

            ArrayList<Float> time = new ArrayList<>();

            for(int i = -max_time + 1; i <= 0; i++){
                time.add((float) i);
            }

            /* Initialize the graph_z object */
            graph_z = new UIGraph("Magnetische Feldstärke Z-Richtung", "Zeit (s)", "Bz (µT)", time, values, 10, 10 + getHeight() * 0.66f, getWidth() - 20, getHeight() * 0.3f);
        }

        /* Invalidate the view */
        this.invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if(event.getAction() == MotionEvent.ACTION_DOWN){ // If the user has pressed once onto the display
            float x = event.getX();
            float y = event.getY();

            /* Check if the display touch was in one of the graphs and if so, pause the graph */

            if(graph_x != null){
                if(graph_x.pointInGraph(x, y)){
                    graph_x_paused = !graph_x_paused;
                }
            }

            if(graph_y != null){
                if(graph_y.pointInGraph(x, y)){
                    graph_y_paused = !graph_y_paused;
                }
            }

            if(graph_z != null){
                if(graph_z.pointInGraph(x, y)){
                    graph_z_paused = !graph_z_paused;
                }
            }
        }

        return true;
    }
}
