package me.joel.magnetismapp.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import me.joel.magnetismapp.MainActivity;
import me.joel.magnetismapp.R;

public class Fragment_Compass extends Fragment {

    /* Declaration of objects */
    private MainActivity mainActivity;
    private ImageView image_compass_needle;
    private View view;

    public Fragment_Compass() {}

    public static Fragment_Compass newInstance(String param1, String param2) {
        return new Fragment_Compass();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        /* Initialization of objects */

        this.view = inflater.inflate(R.layout.fragment__compass, container, false);
        this.mainActivity = (MainActivity) getActivity();
        this.image_compass_needle = view.findViewById(R.id.image_compass_needle);

        /* Since the compass fragment is the first fragment that's being opened when the app has been started, initialize the compass fragment in the mainActivity */
        if(this.mainActivity != null){
            this.mainActivity.fragment_compass = this;
        }

        return view;
    }

    public void updateCompass(int angle){
        if(this.view != null){
            /* Change the rotation of the compass needle and invalidate the view */
            this.image_compass_needle.setRotation(angle);
            this.view.invalidate();
        }
    }

}