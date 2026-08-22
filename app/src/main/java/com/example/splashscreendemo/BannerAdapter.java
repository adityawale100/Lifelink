package com.example.splashscreendemo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;




public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.MyViewHolder>{

    int banner[];

    public BannerAdapter(int[] banner) {
        this.banner = banner;
    }

    @NonNull
    @Override
    public BannerAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.banner_item, parent, false);

        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerAdapter.MyViewHolder holder, int position) {
        holder.imageView.setImageResource(banner[position]);
    }

    @Override
    public int getItemCount() {
        return banner.length;
    }
    class MyViewHolder extends RecyclerView.ViewHolder{
        ImageView imageView;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView=itemView.findViewById(R.id.imageBanner);
        }
    }
}
