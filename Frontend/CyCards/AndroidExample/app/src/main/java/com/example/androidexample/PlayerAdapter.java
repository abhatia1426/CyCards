package com.example.androidexample;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.PlayerViewHolder> {

    private List<Player> players;
    private String currentUsername;
    private OnReadyClickListener readyClickListener;

    public interface OnReadyClickListener {
        void onReadyClicked(Player player);
    }

    public PlayerAdapter(List<Player> players, String currentUsername, OnReadyClickListener listener) {
        this.players = players;
        this.currentUsername = currentUsername;
        this.readyClickListener = listener;
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_player, parent, false);
        return new PlayerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        Player player = players.get(position);
        String displayName = player.username + (player.isHost ? " (Host)" : "");
        holder.usernameTextView.setText(displayName);

        if (player.username.equals(currentUsername)) {
            holder.readyButton.setVisibility(View.VISIBLE);
            holder.readyButton.setText(player.ready ? "Ready ✅" : "Ready ❌");
            holder.readyButton.setOnClickListener(v -> {
                player.ready = !player.ready;
                notifyItemChanged(position);
                readyClickListener.onReadyClicked(player);
            });
        } else {
            holder.readyButton.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return players.size();
    }

    public static class PlayerViewHolder extends RecyclerView.ViewHolder {
        TextView usernameTextView;
        Button readyButton;

        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            usernameTextView = itemView.findViewById(R.id.playerNameText);
            readyButton = itemView.findViewById(R.id.readyButton);
        }
    }
}
