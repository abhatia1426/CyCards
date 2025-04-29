package com.example.androidexample;


import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;



public class LobbyAdapter extends RecyclerView.Adapter<LobbyAdapter.ViewHolder> {
    private final List<String> users;

    public LobbyAdapter(List<String> users) {
        this.users = users;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.userName.setText(users.get(position));
        holder.userName.setTextColor(Color.WHITE); // Directly set to white
    }


//    @Override
//    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
//        holder.userName.setText(users.get(position));
//        holder.userName.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.white));
//    }


    @Override
    public int getItemCount() {
        return users.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView userName;

        public ViewHolder(View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.textViewUser);
        }
    }
}
