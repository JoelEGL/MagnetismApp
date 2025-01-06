package me.joel.magnetismapp;

import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.util.AttributeSet;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.navigation.NavigationView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

import me.joel.magnetismapp.file.FileManager;
import me.joel.magnetismapp.fragments.Fragment_Analysis;
import me.joel.magnetismapp.fragments.Fragment_Anomaly_Detector;
import me.joel.magnetismapp.fragments.Fragment_Compass;
import me.joel.magnetismapp.fragments.Fragment_Detector;
import me.joel.magnetismapp.fragments.Fragment_Graph;

public class MainActivity extends AppCompatActivity implements SensorEventListener, NavigationView.OnNavigationItemSelectedListener {

    /* Variables for the Side-Menu */
    private DrawerLayout drawerLayout;
    private Toolbar toolbar;
    private ActionBarDrawerToggle toggle;

    /* Variables for the sensors */
    private SensorManager sensorManager;
    private Sensor sensor_magnetometer, sensor_accelerometer;

    public float[] values_gravity, values_magnetic;
    public ArrayList<Float> values_x, values_y, values_z, values;
    public float current_value = 0.0f;
    public LinkedHashMap<LocalDateTime, Float> anomaly_values = new LinkedHashMap<>();

    /* Variables for the compass fragment */
    private int time_counter = 0;
    private ArrayList<Integer> compass_rotation = new ArrayList<>();

    /* Variables for the runnable and its execution */
    private Handler handler;
    private Runnable runnable;

    /* Variables for some of the fragments needed in the MainActivity */
    private Fragment selectedFragment = null;
    private Fragment_Anomaly_Detector fragment_anomaly_detector;
    private Fragment_Analysis fragment_analysis;
    public Fragment_Compass fragment_compass;

    public FileManager file_manager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        file_manager = new FileManager(this);

        /* Setup the Side-Menu */
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);

        navigationView.setNavigationItemSelectedListener(this);

        toggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.nav_open, R.string.nav_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        /* Initialization of variables and sensors */

        values_gravity = new float[3];
        values_magnetic = new float[3];

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        if(sensorManager != null){
            sensor_magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
            sensor_accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        } else {
            return;
        }

        if(sensor_magnetometer != null){
            sensorManager.registerListener(this, sensor_magnetometer, SensorManager.SENSOR_DELAY_NORMAL);
        }

        if(sensor_accelerometer != null){
            sensorManager.registerListener(this, sensor_accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }

        values_x = new ArrayList<>();
        values_y = new ArrayList<>();
        values_z = new ArrayList<>();
        values = new ArrayList<>();

        handler = new Handler(Looper.getMainLooper());

        startThread();
    }

    private void startThread(){
        runnable = new Runnable() {
            @Override
            public void run() {

                /* Execution occurs once every second */
                if(time_counter % 10 == 0){
                    if(values_magnetic != null){
                        /* Save the current measured values into the corresponding ArrayLists for the graph fragment  */
                        values_x.add(values_magnetic[0]);
                        values_y.add(values_magnetic[1]);
                        values_z.add(values_magnetic[2]);
                        values.add(current_value);

                        LocalDateTime time = LocalDateTime.now();
                        if(time.getSecond() == 0){
                            /* Save the current measured values into files via the file manager for the long-term analysis */
                            file_manager.addData(time, current_value, FileManager.FILE_TOTAL);
                            file_manager.addData(time, values_magnetic[0], FileManager.FILE_X);
                            file_manager.addData(time, values_magnetic[1], FileManager.FILE_Y);
                            file_manager.addData(time, values_magnetic[2], FileManager.FILE_Z);

                            if(selectedFragment == fragment_analysis) {
                                if(fragment_analysis != null){
                                    fragment_analysis.updateGraph();
                                }
                            }
                        }
                    }

                    if(values.size() >= 3){
                        int index = values.size() - 1;

                        float rel_pre = Math.abs(values.get(index) - values.get(index - 1))/values.get(index - 1);

                        /* A measurement has a relative difference of >= 100% to it's previous measurement */
                        if(rel_pre >= 1.0f){
                            LocalDateTime time = LocalDateTime.now();
                            anomaly_values.put(time, values.get(index)); // Save the value in the anomaly_values HashMap

                            /* Update the anomaly_detector fragment, since a new anomaly has been recorded */
                            if(fragment_anomaly_detector != null){
                                fragment_anomaly_detector.update();
                            }
                        }
                    }
                }

                /* Calculate the compass' rotation and save it into the ArrayList "compass_rotation" */
                float[] rMat = new float[9];
                float[] iMat = new float[9];
                float[] orientation = new float[3];
                SensorManager.getRotationMatrix(rMat, iMat, values_gravity, values_magnetic);
                SensorManager.getOrientation(rMat, orientation);

                int azimuth = (int) Math.toDegrees(orientation[0]);
                compass_rotation.add(azimuth);

                /* As soon as at least three compass_rotations have been calculated, calculate the average and update the compass */
                /* Using the average of the last three measurements instead of the current value gives a smoother result (lowering disruptions) */
                if(compass_rotation.size() >= 3){
                    int azimuth_med = 0;

                    for(int i = 0; i < compass_rotation.size(); i++){
                        azimuth_med += compass_rotation.get(i);
                    }

                    azimuth_med /= compass_rotation.size();

                    if(fragment_compass != null){
                        fragment_compass.updateCompass(azimuth_med);
                    }

                    compass_rotation.remove(0);
                }

                /* Up the time_counter by 1 % 10 */
                time_counter = (time_counter + 1) % 10;

                handler.postDelayed(this, 100);
            }
        };

        runnable.run();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        /* When a menu items has been selected, swap to the corresponding fragment */

        if(item.getItemId() == R.id.nav_item_compass){
            selectedFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_Compass);

            if(selectedFragment == null){
                selectedFragment = new Fragment_Compass();
            }

            this.fragment_compass = (Fragment_Compass) selectedFragment;
        } else if(item.getItemId() == R.id.nav_item_graph){
            selectedFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_Graph);

            if(selectedFragment == null){
                selectedFragment = new Fragment_Graph();
            }
        } else if(item.getItemId() == R.id.nav_item_detector){
            selectedFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_Detector);

            if(selectedFragment == null){
                selectedFragment = new Fragment_Detector();
            }
        } else if(item.getItemId() == R.id.nav_item_anomaly_detector){
            selectedFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_Anomaly_Detector);

            if(selectedFragment == null){
                selectedFragment = new Fragment_Anomaly_Detector();
            }

            this.fragment_anomaly_detector = (Fragment_Anomaly_Detector) selectedFragment;
        } else if(item.getItemId() == R.id.nav_item_long_term_analysis){
            selectedFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_Analysis);

            if(selectedFragment == null){
                selectedFragment = new Fragment_Analysis();
            }

            this.fragment_analysis = (Fragment_Analysis) selectedFragment;
        }

        if(selectedFragment != null){
            getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainerView, selectedFragment, item.getTitle().toString()).commit();
        }

        /* Close the Side-Menu */
        drawerLayout.closeDrawer(GravityCompat.START);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        /* Open the Side-Menu */

        if (toggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        /* If the sensors have collected new data, save it in the appropriate variable */

        if(event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            values_magnetic = event.values.clone();
            this.current_value = (float) Math.sqrt(Math.pow(values_magnetic[0], 2) + Math.pow(values_magnetic[1], 2) + Math.pow(values_magnetic[2], 2));
        } else if(event.sensor.getType() == Sensor.TYPE_ACCELEROMETER){
            values_gravity = event.values.clone();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onPause() {
        super.onPause();

        /* Stop the Runnable and unregister the SensorManager's listeners when the app has been paused */

        this.handler.removeCallbacks(this.runnable);
        this.sensorManager.unregisterListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();

        /* Register the SensorManager's listeners and start the Runnable again, when the app has been resumed */

        if(sensor_magnetometer != null){
            sensorManager.registerListener(this, sensor_magnetometer, SensorManager.SENSOR_DELAY_NORMAL);
        }

        if(sensor_accelerometer != null){
            sensorManager.registerListener(this, sensor_accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }

        this.handler.postDelayed(this.runnable, 100);
    }
}