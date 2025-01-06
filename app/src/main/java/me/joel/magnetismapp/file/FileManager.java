package me.joel.magnetismapp.file;

import android.os.Environment;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;

import me.joel.magnetismapp.MainActivity;

public class FileManager {

    /* Declaration and initialization of the file names and variables for the time periods */
    public static final String FILE_X = "x_values.txt";
    public static final String FILE_Y = "y_values.txt";
    public static final String FILE_Z = "z_values.txt";
    public static final String FILE_TOTAL = "total_values.txt";

    public static final int TIME_HOUR = 0;
    public static final int TIME_DAY = 1;
    public static final int TIME_WEEK = 2;
    public static final int TIME_MONTH = 3;

    private MainActivity mainActivity;

    public FileManager(MainActivity mainActivity){
        this.mainActivity = mainActivity;
    }

    public void addData(LocalDateTime time, float data, String file_name){
        /* Add a new data entry to the specified file */
        LinkedHashMap<LocalDateTime, Float> data_map = getData(file_name);
        data_map.put(time, data);
        saveData(data_map, file_name);
    }

    public void saveData(LinkedHashMap<LocalDateTime, Float> data, String file_name){
        File file = new File(this.mainActivity.getFilesDir(), file_name);

        /* If the file already exists, delete it */
        if(file.exists()){
            file.delete();
        }

        try {
            /* Write the new data to the file */
            BufferedWriter writer = new BufferedWriter(new FileWriter(file));

            for(LocalDateTime time : data.keySet()){
                writer.write(time.toString() + ";" + data.get(time) + "\n");
            }

            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public LinkedHashMap<LocalDateTime, Float> getData(String file_name){
        LinkedHashMap<LocalDateTime, Float> data = new LinkedHashMap<>();

        File file = new File(this.mainActivity.getFilesDir(), file_name);

        if(file.exists()){ // Only execute if the file has been found, so it exists
            try {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String currentLine = null;

                /* Read out the data from the file and save it into a HashMap */
                while((currentLine = reader.readLine()) != null){
                    if(currentLine.contains(";")){
                        String[] entry_values = currentLine.split(";");

                        if(entry_values.length >= 2){
                            LocalDateTime time = LocalDateTime.parse(entry_values[0]);
                            float value = Float.parseFloat(entry_values[1]);

                            data.put(time, value);
                        }
                    }
                }

                reader.close();

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        return data;
    }

    public LinkedHashMap<LocalDateTime, Float> getTimedData(int time, String file_name){
        LinkedHashMap<LocalDateTime, Float> data = getData(file_name); // Receive all data from the current file
        LinkedHashMap<LocalDateTime, Float> timed_data = new LinkedHashMap<>();

        LocalDateTime time_now = LocalDateTime.now();
        LocalDateTime time_before = null;

        /* Calculate the earliest time that has to be considered */
        if(time == TIME_HOUR){
            time_before = time_now.minusHours(1);
        } else if(time == TIME_DAY){
            time_before = time_now.minusDays(1);
        } else if(time == TIME_WEEK){
            time_before = time_now.minusWeeks(1);
        } else if(time == TIME_MONTH){
            time_before = time_now.minusMonths(1);
        }

        /* Iterate through the entire data and only save the data that is after the time_before into the timed_data HashMap */
        for(LocalDateTime time_value : data.keySet()){
            if(time_value.isAfter(time_before)){
                timed_data.put(time_value, data.get(time_value));
            }
        }

        return timed_data;
    }

    public LinkedHashMap<LocalDateTime, Float> getAverageTimedData(int time, String file_name){
        LinkedHashMap<LocalDateTime, Float> data = getTimedData(time, file_name);
        LinkedHashMap<LocalDateTime, Float> average_data = new LinkedHashMap<>();

        if(time == TIME_DAY){ // If time day has been selected
            LocalDateTime[] time_values = data.keySet().toArray(new LocalDateTime[0]);

            for(int i = 0; i < data.keySet().size(); i++){ // For all the data within the last 24 hours
                LocalDateTime time_value = time_values[i];

                if(i == data.keySet().size()-1 || time_values[i+1].getHour() > time_value.getHour()){ // If the next data point is within a new hour or the current data point is the last one
                    if(i == 0){ // If the current data point is the first one
                        /* Save the current data point into the average_data, since the next point already is a new hour */
                        average_data.put(time_value, data.get(time_value));
                    } else {
                        /* Time-Object for the current hour */
                        LocalDateTime time_hour = time_value.minusMinutes(time_value.getMinute());

                        /* Variables for calculating the average value within the hour */
                        int average_value = 0;
                        int count = 0;

                        /* Iterate through all previous time points, check if they was in between the hour currently being checked, and add their corresponding values to the average_value */
                        for(int j = 0; j < i; j++){
                            LocalDateTime time_value_pre = time_values[j];

                            if(time_value_pre.isAfter(time_hour) && time_value_pre.isBefore(time_value)){
                                average_value += data.get(time_value_pre);
                                count++;
                            }
                        }

                        /* Add the current data point into the average_data */
                        average_value += data.get(time_value);
                        count++;

                        if(count > 0){
                            /* Add the calculated average hour field strength to the average_data ArrayList */
                            average_data.put(time_hour, (float) average_value/count);
                        }
                    }
                }
            }
        } else if(time == TIME_WEEK || time == TIME_MONTH){
            /* The concept of the method to calculate the average data for the time being chosen as TIME_WEEK or TIME_MONTH is the same as for TIME_DAY */

            LocalDateTime[] time_values = data.keySet().toArray(new LocalDateTime[0]);

            for(int i = 0; i < data.keySet().size(); i++){
                LocalDateTime time_value = time_values[i];

                if(i == data.keySet().size()-1 || time_values[i+1].getDayOfMonth() > time_value.getDayOfMonth()){
                    if(i == 0){
                        average_data.put(time_value, data.get(time_value));
                    } else {
                        LocalDateTime time_day = time_value.minusHours(time_value.getHour()).minusMinutes(time_value.getMinute());

                        int average_value = 0;
                        int count = 0;

                        for(int j = 0; j < i; j++){
                            LocalDateTime time_value_pre = time_values[j];

                            if(time_value_pre.isAfter(time_day) && time_value_pre.isBefore(time_value)){
                                average_value += data.get(time_value_pre);
                                count++;
                            }
                        }

                        if(count > 0){
                            average_data.put(time_day, (float) average_value/count);
                        }
                    }
                }
            }
        }

        return average_data;
    }

    public void downloadData(){
        File file_x = new File(this.mainActivity.getFilesDir(), FILE_X);
        File file_y = new File(this.mainActivity.getFilesDir(), FILE_Y);
        File file_z = new File(this.mainActivity.getFilesDir(), FILE_Z);
        File file_total = new File(this.mainActivity.getFilesDir(), FILE_TOTAL);

        File download_folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);

        if(!download_folder.exists()){
            download_folder.mkdirs();
        }

        try {
            /* Copy the Files containing the long-term measurement data into the downloads folder */
            copyFile(file_x, new File(download_folder, "magnetismApp_" + FILE_X));
            copyFile(file_y, new File(download_folder, "magnetismApp_" + FILE_Y));
            copyFile(file_z, new File(download_folder, "magnetismApp_" + FILE_Z));
            copyFile(file_total, new File(download_folder, "magnetismApp_" + FILE_TOTAL));
        } catch (IOException e){
            throw new RuntimeException(e);
        }

    }

    private void copyFile(File src, File dest) throws IOException {
        if (src.exists()) {
            /* Copy the content of the  src-File into a new dest-File */
            FileChannel srcChannel = new FileInputStream(src).getChannel();
            FileChannel destChannel = new FileOutputStream(dest).getChannel();
            destChannel.transferFrom(srcChannel, 0, srcChannel.size());
            srcChannel.close();
            destChannel.close();
        }
    }

    public long getDataSize(){
        File file_x = new File(this.mainActivity.getFilesDir(), FILE_X);
        File file_y = new File(this.mainActivity.getFilesDir(), FILE_Y);
        File file_z = new File(this.mainActivity.getFilesDir(), FILE_Z);
        File file_total = new File(this.mainActivity.getFilesDir(), FILE_TOTAL);

        /* Calculate and return the total data length (in Bytes) of all files */
        return file_x.length() + file_y.length() + file_z.length() + file_total.length();
    }

    public void clearData(){
        File file_x = new File(this.mainActivity.getFilesDir(), FILE_X);
        File file_y = new File(this.mainActivity.getFilesDir(), FILE_Y);
        File file_z = new File(this.mainActivity.getFilesDir(), FILE_Z);
        File file_total = new File(this.mainActivity.getFilesDir(), FILE_TOTAL);

        /* As long as a file of the long-term measurement data exists, delete it */
        if(file_x.exists()){
            file_x.delete();
        }

        if(file_y.exists()){
            file_y.delete();
        }

        if(file_z.exists()){
            file_z.delete();
        }

        if(file_total.exists()){
            file_total.delete();
        }
    }

}
