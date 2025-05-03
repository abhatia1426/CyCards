package com.example.androidexample.Home.Lobby;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidexample.R;

import java.util.List;
import java.util.Map;

public class PlayerGridAdapter extends RecyclerView.Adapter<PlayerGridAdapter.PlayerViewHolder> {

    private List<String> playerNames;
    private Map<String, String> usernameToPfp;

    public PlayerGridAdapter(List<String> playerNames, Map<String, String> usernameToPfp) {
        this.playerNames = playerNames;
        this.usernameToPfp = usernameToPfp;
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lobby_player_grid, parent, false);
        return new PlayerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        String username = playerNames.get(position);
        holder.playerName.setText("@" + username);

        String imageName = usernameToPfp.getOrDefault(username, "pfp_cy");
        int resId = holder.itemView.getContext().getResources()
                .getIdentifier(imageName, "drawable", holder.itemView.getContext().getPackageName());

        if (resId == 0) {
            resId = R.drawable.pfp_cy;
        }

        holder.playerPfp.setImageResource(resId);
    }

    @Override
    public int getItemCount() {
        return playerNames.size();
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
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
//public class PlayerGridAdapter extends RecyclerView.Adapter<PlayerGridAdapter.PlayerViewHolder> {
//
//    private List<String> playerNames;
//    private Map<String, String> usernameToPfp;
//
//    public PlayerGridAdapter(List<String> playerNames, Map<String, String> usernameToPfp) {
//        this.playerNames = playerNames;
//        this.usernameToPfp = usernameToPfp;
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
//
//        String imageName = usernameToPfp.getOrDefault(username, "pfp_cy");
//        int resId = holder.itemView.getContext().getResources()
//                .getIdentifier(imageName, "drawable", holder.itemView.getContext().getPackageName());
//
//        if (resId == 0) {
//            resId = R.drawable.pfp_cy;
//        }
//
//        holder.playerPfp.setImageResource(resId);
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
