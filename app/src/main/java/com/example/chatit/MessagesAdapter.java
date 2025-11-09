package com.example.chatit;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chatit.models.Message;

import java.util.List;

public class MessagesAdapter extends RecyclerView.Adapter<MessagesAdapter.MessageViewHolder> {

    public static final int MSG_TYPE_LEFT = 0;
    public static final int MSG_TYPE_RIGHT = 1;

    private Context context;
    private List<Message> messagesList;
    private String currentUserUid;

    public MessagesAdapter(Context context, List<Message> messagesList, String currentUserUid) {
        this.context = context;
        this.messagesList = messagesList;
        this.currentUserUid = currentUserUid;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if (viewType == MSG_TYPE_RIGHT) {
            view = LayoutInflater.from(context).inflate(R.layout.item_chat_right, parent, false);
        } else {
            view = LayoutInflater.from(context).inflate(R.layout.item_chat_left, parent, false);
        }
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messagesList.get(position);

        if (message != null) {
            // Set message text
            holder.textMessage.setText(message.getMessage());

            // Format and show time
            if (message.getTimestamp() > 0) {
                String formattedTime = android.text.format.DateFormat.format("hh:mm a", message.getTimestamp()).toString();
                holder.textTime.setText(formattedTime);
            }
        }
    }

    @Override
    public int getItemCount() {
        return (messagesList != null) ? messagesList.size() : 0;
    }

    @Override
    public int getItemViewType(int position) {
        Message message = messagesList.get(position);
        if (message != null && message.getSenderUid().equals(currentUserUid)) {
            return MSG_TYPE_RIGHT;
        } else {
            return MSG_TYPE_LEFT;
        }
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView textMessage, textTime;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            textMessage = itemView.findViewById(R.id.textMessage);
            textTime = itemView.findViewById(R.id.textTime);
        }
    }
}
