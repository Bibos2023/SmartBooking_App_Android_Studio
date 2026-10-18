package com.example.smartbookingapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<User> userList;

    // Κατασκευαστής
    public UserAdapter(List<User> userList) {
        this.userList = userList;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);

        holder.txtUserName.setText(user.getFirstName() + " " + user.getLastName());
        holder.txtUserEmail.setText(user.getEmail());

        if (user.getFirstName() != null && !user.getFirstName().isEmpty()) {
            String firstLetter = user.getFirstName().substring(0, 1).toUpperCase();
            holder.txtAvatar.setText(firstLetter);
        }

        holder.itemView.setOnClickListener(view -> {
            android.content.Intent intent = new android.content.Intent(view.getContext(), UserDetailsActivity.class);

            intent.putExtra("FIRST_NAME", user.getFirstName());
            intent.putExtra("LAST_NAME", user.getLastName());
            intent.putExtra("EMAIL", user.getEmail());

            view.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView txtUserName, txtUserEmail, txtAvatar;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            txtAvatar = itemView.findViewById(R.id.txt_user_avatar);
            txtUserName = itemView.findViewById(R.id.txt_user_name);
            txtUserEmail = itemView.findViewById(R.id.txt_user_email);
        }
    }

    public User getUserAt(int position) {
        return userList.get(position);
    }

    public void removeUser(int position) {
        userList.remove(position);
        notifyItemRemoved(position);
    }
}