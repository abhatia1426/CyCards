package com.example.androidexample.Home.Leaderboard;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidexample.R;

import java.util.List;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {

    private List<LeaderboardItem> leaderboardItems;
    private Context context;


    public LeaderboardAdapter(List<LeaderboardItem> leaderboardItems, Context context) {
        this.leaderboardItems = leaderboardItems;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_leaderboard, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LeaderboardItem item = leaderboardItems.get(position);
        holder.usernameText.setText("@" + item.getUsername());
        holder.winsText.setText("Wins: " + item.getGamesWon());

        // Set the correct rank
        holder.rankTextView.setText(String.valueOf(item.getRank()));


        int resId = context.getResources().getIdentifier(
                item.getProfileImage(), "drawable", context.getPackageName()
        );
        holder.profileImage.setImageResource(resId);
    }

    @Override
    public int getItemCount() {
        return leaderboardItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView profileImage;
        TextView usernameText;
        TextView winsText;
        TextView rankTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.leaderboard_pfp);
            usernameText = itemView.findViewById(R.id.leaderboard_username);
            winsText = itemView.findViewById(R.id.leaderboard_wins);
            rankTextView = itemView.findViewById(R.id.leaderboard_rank);
        }
    }
}
