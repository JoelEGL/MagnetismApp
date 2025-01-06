package me.joel.magnetismapp.fragments;

import android.media.MediaPlayer;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Switch;

import me.joel.magnetismapp.MainActivity;
import me.joel.magnetismapp.R;
import me.joel.magnetismapp.views.View_Detector;

public class Fragment_Detector extends Fragment {

    /* Declaration and partially initialization of variables and other objects */
    private View_Detector view_detector;
    private Handler handler;
    private Runnable runnable;

    private Switch switch_sound_enabled;
    private int sound_counter = 0;
    private int sound_counter_max = 20; // 20 (green) | 10 (yellow) | 5 (red)

    private MediaPlayer mediaPlayer;

    private MainActivity mainActivity;

    public Fragment_Detector() {

    }

    public static Fragment_Detector newInstance() {
        return new Fragment_Detector();
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment__detector, container, false);

        /* Initialization of variables and other objects */

        view_detector = view.findViewById(R.id.view_detector);

        this.mainActivity = (MainActivity) getActivity();

        this.mediaPlayer = MediaPlayer.create(this.mainActivity, R.raw.beep);

        this.switch_sound_enabled = view.findViewById(R.id.switch_detector_sound_enabled);

        handler = new Handler(Looper.getMainLooper());

        /* Start the update "thread" */
        this.startUpdateThread();

        return view;
    }

    public void startUpdateThread(){
        runnable = new Runnable() {
            @Override
            public void run() {
                EditText text_field = getActivity().findViewById(R.id.field_detector_value);
                if(text_field != null && text_field.getText() != null && !text_field.getText().toString().isEmpty()){ // Only run the detector if the user has entered a max value
                    float max_value = Float.parseFloat(text_field.getText().toString());
                    view_detector.update(max_value, mainActivity.current_value); // Based on the current value and the max value, update the detector's view

                    if(switch_sound_enabled.isChecked()){ // If the sound option has been activated
                        float fraction = mainActivity.current_value / max_value;

                        // Depends on how close the current magnetic field strength is to the user selected maximum, change the frequency of the sound being played
                        if(fraction <= 0.5){
                            sound_counter_max = 20; // 20 ^= once every two seconds
                        } else if(fraction <= 0.9){
                            sound_counter_max = 10; // 10 ^= once every one second
                        } else {
                            sound_counter_max = 5; // 5 ^= once every 0.5 seconds
                        }

                        if(sound_counter % sound_counter_max == 0){ // If the sound_counter is divisible by the sound_counter_max, play the sound
                            // Play the sound
                            if(mediaPlayer != null){
                                if(!mediaPlayer.isPlaying()){
                                    mediaPlayer.start();
                                }
                            }
                        }
                    } else if(mediaPlayer.isPlaying()){ // If the media player is still playing the sound when the sound has been disabled by the user
                        /* Stop the media player from playing the sound */
                        mediaPlayer.stop();
                    }

                    sound_counter = (sound_counter + 1) % 20; // Up the sound counter (every 100ms) by one in modulo 20
                } else {
                    /* If the user hasn't entered a maximum value or removed the maximum value, inform the detector view by passing "NEGATIVE_INFINITY" */
                    view_detector.update(Float.NEGATIVE_INFINITY, mainActivity.current_value);
                }

                /* Execute the Runnable every 100ms */
                handler.postDelayed(this, 100);
            }
        };

        /* Start the runnable */
        handler.post(runnable);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        /* Stop the runnable and release the media player if the fragment has been destroyed */
        handler.removeCallbacks(runnable);
        mediaPlayer.release();
    }

}