package com.example.androidexample;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;



public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
    private List<User> userList;
    private Context context;

    public UserAdapter(Context context, List<User> userList) {
        this.context = context;
        this.userList = userList;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.usernameTextView.setText(user.getUsername());

        // Alternating background color
        if (position % 2 == 0) {
            holder.usernameTextView.setBackgroundColor(0xFFE0E0E0); // Light grey
        } else {
            holder.usernameTextView.setBackgroundColor(0xFFFFFFFF); // White
        }

        // Handle click event to open the edit screen
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditUserDetailsActivity.class);
            intent.putExtra("id", user.getId());
            intent.putExtra("username", user.getUsername());
            intent.putExtra("email", user.getEmail());
            intent.putExtra("password", user.getPassword());
            intent.putExtra("active", user.isActive());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView usernameTextView;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            usernameTextView = itemView.findViewById(R.id.username_text);
        }
    }
}










//package com.example.androidexample;
//
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import java.util.List;
//
//public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
//    private List<User> userList;
//
//    public UserAdapter(List<User> userList) {
//        this.userList = userList;
//    }
//
//    @NonNull
//    @Override
//    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(parent.getContext())
//                .inflate(R.layout.item_user, parent, false);
//        return new UserViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
//        User user = userList.get(position);
//        holder.usernameTextView.setText(user.getUsername()); // Ensure usernames are set correctly
//    }
//
//    @Override
//    public int getItemCount() {
//        return userList.size(); // Ensure it returns the correct number of users
//    }
//
//    static class UserViewHolder extends RecyclerView.ViewHolder {
//        TextView usernameTextView;
//
//        public UserViewHolder(@NonNull View itemView) {
//            super(itemView);
//            usernameTextView = itemView.findViewById(R.id.username_text);
//        }
//    }
//
//    // Update data in RecyclerView
//    public void updateUserList(List<User> newList) {
//        userList.clear();
//        userList.addAll(newList);
//        notifyDataSetChanged(); // Refresh RecyclerView
//    }
//}
//
