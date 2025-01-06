package me.joel.magnetismapp.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;

import me.joel.magnetismapp.MainActivity;
import me.joel.magnetismapp.R;
import me.joel.magnetismapp.adapters.Adapter_Anomaly;

public class Fragment_Anomaly_Detector extends Fragment {

    /* Declaration of objects */
    private MainActivity mainActivity;
    private Adapter_Anomaly adapter;

    public Fragment_Anomaly_Detector() {}

    public static Fragment_Anomaly_Detector newInstance() {
        return new Fragment_Anomaly_Detector();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment__anomaly__detector, container, false);

        /* Gather the Anomaly_Detectors recyclerView (List) */
        RecyclerView recyclerView = view.findViewById(R.id.anomaly_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        /* Initialization of the mainActivity-object */
        this.mainActivity = (MainActivity) getActivity();

        /* Gather the anomaly_values that has been collected in the mainActivity, change their time format and add them to the anomalyList */
        LinkedHashMap<LocalDateTime, Float> anomaly_values = mainActivity.anomaly_values;
        ArrayList<String> anomalyList = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        for(LocalDateTime time : anomaly_values.keySet()){
            anomalyList.add(formatter.format(time) + " - " + String.format(Locale.ENGLISH, "%.2f", anomaly_values.get(time)));
        }

        /* Initialization of the mainActivity-object */
        this.adapter = new Adapter_Anomaly(anomalyList);

        /* Set the recyclerView's adapter */
        recyclerView.setAdapter(adapter);

        /* Call the update method */
        this.update();

        return view;
    }

    public void update(){

        /* Gather the anomaly_values that has been collected in the mainActivity, change their time format and add them to the anomalyList */

        HashMap<LocalDateTime, Float> anomaly_values = mainActivity.anomaly_values;
        ArrayList<String> anomalyList = new ArrayList<>();

        if(!anomaly_values.keySet().isEmpty()){
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm:ss");

            for(LocalDateTime time : anomaly_values.keySet()){
                anomalyList.add(formatter.format(time) + " - " + String.format(Locale.ENGLISH, "%.2f", anomaly_values.get(time)) + " µT");
            }
        } else { // If there hasn't been any anomalies detected yet
            /* Add an information message to the anomalyList, that will be displayed in the recyclerView */
            anomalyList.add("No anomalies detected yet!");
        }

        /* Update the recyclerView's adapter with the new anomaly_values */
        this.adapter.updateData(anomalyList);
    }
}