package me.joel.magnetismapp.adapters;

import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class Adapter_Anomaly extends RecyclerView.Adapter<Adapter_Anomaly.ViewHolder> {

    /* Declaration of objects */
    private ArrayList<String> anomalyList;

    public Adapter_Anomaly(ArrayList<String> anomalyList) {
        this.anomalyList = anomalyList;
    }

    /* A ViewHolder represents a single row in the RecyclerView */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView textView;

        public ViewHolder(TextView textView) {
            super(textView);
            this.textView = textView;
        }

        public TextView getTextView() {
            return textView;
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        /* Create a new TextView and configure it's positioning and size */

        TextView textView = new TextView(parent.getContext());
        textView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        textView.setPadding(20, 20, 20, 20);
        textView.setTextSize(20);
        textView.setGravity(Gravity.CENTER);

        return new ViewHolder(textView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        /* Fill the ViewHolders with the data */
        holder.getTextView().setText(anomalyList.get(position));
    }

    @Override
    public int getItemCount() {
        return anomalyList.size();
    }

    public void updateData(List<String> newData) {
        /* Clear the current anomaly data and add the new data */
        anomalyList.clear();
        anomalyList.addAll(newData);

        /* Notify the adapter that the data has changed */
        notifyDataSetChanged();
    }
}