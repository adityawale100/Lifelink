package com.example.splashscreendemo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class FeatureAdapter extends RecyclerView.Adapter<FeatureAdapter.ViewHolder> {

    Context context;
    int[] images;
    String[] names;

    // Use our own listener
    OnFeatureClickListener listener;


    // Constructor
    public FeatureAdapter(
            Context context,
            int[] images,
            String[] names,
            OnFeatureClickListener listener) {

        this.context = context;
        this.images = images;
        this.names = names;
        this.listener = listener;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.quickfeatures, parent, false);

        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        holder.image.setImageResource(images[position]);

        holder.title.setText(names[position]);


        // Card click
        holder.itemView.setOnClickListener(v -> {

            if (listener != null) {

                listener.onFeatureClick(position);

            }

        });
    }


    @Override
    public int getItemCount() {

        return names.length;
    }


    // Our own interface
    public interface OnFeatureClickListener {

        void onFeatureClick(int position);

    }


    public class ViewHolder
            extends RecyclerView.ViewHolder {

        ImageView image;
        TextView title;


        public ViewHolder(@NonNull View itemView) {

            super(itemView);

            image = itemView.findViewById(R.id.imgIcon);

            title = itemView.findViewById(R.id.txtTitle);
        }
    }
}