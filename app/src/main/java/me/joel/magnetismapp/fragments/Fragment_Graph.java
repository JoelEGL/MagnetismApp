package me.joel.magnetismapp.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import me.joel.magnetismapp.MainActivity;
import me.joel.magnetismapp.R;
import me.joel.magnetismapp.views.View_Graph;

public class Fragment_Graph extends Fragment {

    /* Declaration of variables */
    private View_Graph view_graph;
    private Handler handler;
    private Runnable runnable;

    private MainActivity mainActivity;

    public Fragment_Graph() {}
    public static Fragment_Graph newInstance() {
        return new Fragment_Graph();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment__graph, container, false);

        /* Initialization of variables */

        view_graph = view.findViewById(R.id.view_graph);

        this.mainActivity = (MainActivity) getActivity();

        handler = new Handler(Looper.getMainLooper());

        startUpdateThread(); // Start the graph's update "thread"

        return view;
    }

    private void startUpdateThread(){
        runnable = new Runnable() {
            @Override
            public void run() {

                if(mainActivity.values_x != null && mainActivity.values_y != null && mainActivity.values_z != null){ // If the values have been collected
                    /* Update the graph's values */
                    view_graph.setXValues(mainActivity.values_x);
                    view_graph.setYValues(mainActivity.values_y);
                    view_graph.setZValues(mainActivity.values_z);

                    /* Update the graph */
                    view_graph.updateGraph();
                }

                /* Run this runnable once in a second */
                handler.postDelayed(this, 1000);

            }
        };

        /* Start the runnable */
        handler.post(runnable);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        /* Stop the runnable when the fragment has been destroyed */
        handler.removeCallbacks(runnable);
    }
}