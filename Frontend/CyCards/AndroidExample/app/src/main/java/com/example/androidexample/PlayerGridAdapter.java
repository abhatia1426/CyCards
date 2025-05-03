package com.example.androidexample;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PlayerGridAdapter extends RecyclerView.Adapter<PlayerGridAdapter.PlayerViewHolder> {

    private List<String> playerNames;

    public PlayerGridAdapter(List<String> playerNames) {
        this.playerNames = (playerNames != null) ? playerNames : new ArrayList<>();
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_player_grid, parent, false);
        return new PlayerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        String username = playerNames.get(position);
        holder.playerName.setText("@" + username);
        holder.playerPfp.setImageResource(R.drawable.pfp_cy);
    }

    @Override
    public int getItemCount() {
        return playerNames != null ? playerNames.size() : 0;
    }

    static class PlayerViewHolder extends RecyclerView.ViewHolder {
        ImageView playerPfp;
        TextView playerName;

        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            playerPfp = itemView.findViewById(R.id.player_pfp);
            playerName = itemView.findViewById(R.id.player_name);
        }
    }
}



//package com.example.androidexample;
//
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.ImageView;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import java.util.List;
//
//public class PlayerGridAdapter extends RecyclerView.Adapter<PlayerGridAdapter.PlayerViewHolder> {
//
//    private List<String> playerNames;
//
//    public PlayerGridAdapter(List<String> playerNames) {
//        this.playerNames = playerNames;
//    }
//
//    @NonNull
//    @Override
//    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_player_grid, parent, false);
//        return new PlayerViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
//        String username = playerNames.get(position);
//        holder.playerName.setText("@" + username);
//        holder.playerPfp.setImageResource(R.drawable.pfp_cy); // or set different pfp logic if needed
//    }
//
//    @Override
//    public int getItemCount() {
//        return playerNames.size();
//    }
//
//    static class PlayerViewHolder extends RecyclerView.ViewHolder {
//        ImageView playerPfp;
//        TextView playerName;
//
//        public PlayerViewHolder(@NonNull View itemView) {
//            super(itemView);
//            playerPfp = itemView.findViewById(R.id.player_pfp);
//            playerName = itemView.findViewById(R.id.player_name);
//        }
//    }
//}
