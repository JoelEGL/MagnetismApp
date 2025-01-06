package me.joel.magnetismapp.fragments;

import android.app.AlertDialog;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import me.joel.magnetismapp.MainActivity;
import me.joel.magnetismapp.R;
import me.joel.magnetismapp.file.FileManager;
import me.joel.magnetismapp.views.View_Analysis;

public class Fragment_Analysis extends Fragment implements AdapterView.OnItemSelectedListener, View.OnClickListener {

    /* Declaration of variables */
    private View_Analysis view_analysis;
    private MainActivity mainActivity;
    private Spinner spinner_direction, spinner_time;
    private Button button_download_data, button_clear_data;

    public Fragment_Analysis() {}

    public static Fragment_Analysis newInstance(String param1, String param2) {
        return new Fragment_Analysis();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment__analysis, container, false);

        /* Initialization of variables */

        view_analysis = view.findViewById(R.id.view_analysis);

        this.mainActivity = (MainActivity) getActivity();

        this.spinner_time = view.findViewById(R.id.spinner_time);
        this.spinner_direction = view.findViewById(R.id.spinner_direction);

        this.spinner_time.setOnItemSelectedListener(this);
        this.spinner_direction.setOnItemSelectedListener(this);

        this.button_download_data = view.findViewById(R.id.button_download_data);
        this.button_download_data.setOnClickListener(this);

        this.button_clear_data = view.findViewById(R.id.button_clear_data);
        this.button_clear_data.setOnClickListener(this);

        this.view_analysis.updateGraph(getTime(), getDirection());

        return view;
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        /* When a new spinner item has been selected, update the graph */
        updateGraph();
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {}

    public void updateGraph(){
        /* Since drawing the graph is handled by the analysis view, the view's method "updateGraphe" is called */
        this.view_analysis.updateGraph(getTime(), getDirection());
    }

    private String getDirection(){
        String str_spinner_direction = spinner_direction.getSelectedItem().toString();
        String direction;

        /* Based on the direction-spinner's selection, return the corresponding File-String */
        switch(str_spinner_direction){
            case "Y-Values":
                direction = FileManager.FILE_Y;
                break;
            case "Z-Values":
                direction = FileManager.FILE_Z;
                break;
            case "Total-Values":
                direction = FileManager.FILE_TOTAL;
                break;
            default:
                direction = FileManager.FILE_X;
        }

        return direction;
    }

    private int getTime(){
        String str_spinner_time = spinner_time.getSelectedItem().toString();
        int time;

        /* Based on the time-spinner's selection, return the corresponding Time-String */
        switch(str_spinner_time){
            case "1 Day":
                time = FileManager.TIME_DAY;
                break;
            case "1 Week":
                time = FileManager.TIME_WEEK;
                break;
            case "1 Month":
                time = FileManager.TIME_MONTH;
                break;
            default:
                time = FileManager.TIME_HOUR;
        }

        return time;
    }

    @Override
    public void onClick(View v) {
        if(v.getId() == R.id.button_download_data){ // If the download button has been clicked
            /* Call the file manager's download method to move the measurement files into the Downloads folder */
            mainActivity.file_manager.downloadData();

            /* Open an information dialog to inform the user that the files have been copied into the Downloads folder */
            AlertDialog.Builder builder = new AlertDialog.Builder(mainActivity);
            builder.setTitle("Information");
            builder.setMessage("The Long-term data has been transferred into your Downloads-Folder.");
            builder.setPositiveButton("OK", null);
            AlertDialog dialog = builder.create();
            dialog.show();

        } else if(v.getId() == R.id.button_clear_data){ // If the clear data button has been clicked

            /* Call the file manager's method to get the current data size */
            long data_size = mainActivity.file_manager.getDataSize();
            String data_unit = "Byte";

            /* Transform the data size into a more readable format */
            if(data_size > 1000000000){
                data_size /= 1000000000;
                data_unit = "GB";
            } else if(data_size > 1000000){
                data_size /= 1000000;
                data_unit = "MB";
            } else if(data_size > 1000){
                data_size /= 1000;
                data_unit = "kB";
            }

            /* Open a confirmation dialog to ask the user if he really wants to clear the data, informing him/her about the current data size */
            AlertDialog.Builder builder = new AlertDialog.Builder(mainActivity);
            builder.setTitle("Confirmation");
            builder.setMessage("Are you sure you want to clear all data? (" + data_size + " " + data_unit + ")");

            builder.setPositiveButton("Yes", (dialog, which) -> { // If the user agrees to clear the data
                /* Clear the data and update the graph */
                this.mainActivity.file_manager.clearData();
                this.view_analysis.updateGraph(getTime(), getDirection());
                Toast.makeText(this.mainActivity, "Data has been cleared.", Toast.LENGTH_SHORT).show();
            });

            builder.setNegativeButton("No", (dialog, which) -> { // If the user refuses to clear the data
                /* Dismiss the dialog */
               dialog.dismiss();
            });

            /* Show the dialog */
            AlertDialog dialog = builder.create();
            dialog.show();

        }
    }
}