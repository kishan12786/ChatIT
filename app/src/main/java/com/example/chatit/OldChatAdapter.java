package com.example.chatit;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chatit.models.Message;

import java.util.List;

public class OldChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_SENT = 1;
    private static final int TYPE_RECEIVED = 2;
    Context context;
    private List<Message> messages;
    private String myUid;
    TextView timeDisplay;
    public OldChatAdapter(List<Message> messages, String myUid) {
        this.messages = messages;
        this.myUid = myUid;
    }

    @Override
    public int getItemViewType(int position) {
        Message m = messages.get(position);
        if (m.getSenderUid() != null && m.getSenderUid().equals(myUid)) return TYPE_SENT;
        else return TYPE_RECEIVED;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == TYPE_SENT) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_message_sent, parent, false);
            return new SentHolder(v);
        } else {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_message_received, parent, false);
            return new ReceivedHolder(v);
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        Message m = messages.get(position);
        if (holder instanceof SentHolder) {
            ((SentHolder) holder).text.setText(m.getMessage());
        } else {
            ((ReceivedHolder) holder).text.setText(m.getMessage());
        }

    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class SentHolder extends RecyclerView.ViewHolder {
        TextView text;
        SentHolder(View v) {
            super(v);
            text = v.findViewById(R.id.textMessageSent);
        }
    }

    static class ReceivedHolder extends RecyclerView.ViewHolder {
        TextView text;
        ReceivedHolder(View v) {
            super(v);
            text = v.findViewById(R.id.textMessageReceived);
        }
    }
}
