package com.example.androidexample.Home.Users;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidexample.R;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    public interface OnUserClickListener {
        void onUserClick(User user);
    }

    private List<User> users;
    private OnUserClickListener listener;

    public UserAdapter(List<User> users, OnUserClickListener listener) {
        this.users = users;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_admin, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);
        holder.usernameText.setText(user.getUsername());

        String status = user.isActive() ? "active" : "offline";
        holder.emailText.setText(status);
        holder.emailText.setTypeface(null, android.graphics.Typeface.ITALIC);


        int resId = holder.itemView.getContext().getResources()
                .getIdentifier(user.getProfileImage(), "drawable", holder.itemView.getContext().getPackageName());

        if (resId == 0) {
            resId = holder.itemView.getContext().getResources()
                    .getIdentifier("pfp_cy", "drawable", holder.itemView.getContext().getPackageName());
            Log.w("UserAdapter", "Missing pfp for: " + user.getProfileImage() + ", using default.");
        }

        holder.pfpImage.setImageResource(resId);

        holder.itemView.setOnClickListener(v -> listener.onUserClick(user));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView usernameText, emailText;
        ImageView pfpImage;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            usernameText = itemView.findViewById(R.id.text_username);
            emailText = itemView.findViewById(R.id.text_email);
            pfpImage = itemView.findViewById(R.id.user_pfp);
        }
    }
}
