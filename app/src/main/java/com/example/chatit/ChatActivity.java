package com.example.chatit;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;

import com.example.chatit.models.Message;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView recyclerMessages;
    private EditText editMessage;
    private ImageButton btnSend;
    private List<Message> messageList;
    private MessagesAdapter adapter;

    private String receiverUid;
    private String myUid;
    private String chatRoom;

    private DatabaseReference messagesDataRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // --- Get intent extras ---
        receiverUid = getIntent().getStringExtra("uid");
        String name = getIntent().getStringExtra("name");
        setTitle(name);

        // --- Initialize Firebase user and chat room ---
        myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Create unique room name (same for both users)
        chatRoom = (myUid.compareTo(receiverUid) < 0)
                ? myUid + "_" + receiverUid
                : receiverUid + "_" + myUid;

        messagesDataRef = FirebaseDatabase.getInstance()
                .getReference("chats")
                .child(chatRoom)
                .child("messages");

        // --- Initialize UI ---
        recyclerMessages = findViewById(R.id.recyclerMessages);
        editMessage = findViewById(R.id.editMessage);
        btnSend = findViewById(R.id.btnSend);

        messageList = new ArrayList<>();
        adapter = new MessagesAdapter(this, messageList, myUid);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // Start list from bottom
        recyclerMessages.setLayoutManager(layoutManager);
        recyclerMessages.setAdapter(adapter);

        // --- Send message on click ---
        btnSend.setOnClickListener(v -> sendMessage());

        // --- Fetch messages in real time ---
        fetchMessages();
    }

    private void sendMessage() {
        String text = editMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        // Generate a unique key for the message
        String id = messagesDataRef.push().getKey();
        long ts = System.currentTimeMillis();

        // ✅ Correct order: senderUid, receiverUid, message, timestamp
        Message message = new Message(myUid, receiverUid, text, ts);

        if (id != null) {
            messagesDataRef.child(id).setValue(message)
                    .addOnSuccessListener(aVoid -> editMessage.setText(""));
        }
    }

    private void fetchMessages() {
        messagesDataRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messageList.clear();

                for (DataSnapshot data : snapshot.getChildren()) {
                    Message m = data.getValue(Message.class);
                    if (m != null) {
                        messageList.add(m);
                    }
                }

                adapter.notifyDataSetChanged();

                // Scroll to latest message
                if (!messageList.isEmpty()) {
                    recyclerMessages.scrollToPosition(messageList.size() - 1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
