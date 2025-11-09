package com.example.chatit;

import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chatit.models.Message;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private RecyclerView recyclerView;
    private EditText editMessage;
    private ImageButton btnSend;
    private Button btnClearAll;
    private List<Message>messageList = new ArrayList<>();
    private OldChatAdapter adapter;
    private String  friendUid="FRIEND_UID";
    private FirebaseAuth auth;
    private DatabaseReference messagesRef;
    private String myUid;

    // Use a single global room for demo; later you can use dynamic chat rooms
    private static final String ROOM_ID = "global_chat";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        recyclerView = findViewById(R.id.recyclerMessages);
        editMessage = findViewById(R.id.editMessage);
        btnSend = findViewById(R.id.btnSend);
        btnClearAll= findViewById(R.id.btnClearAll);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OldChatAdapter(messageList, ""); // uid set after sign-in
        recyclerView.setAdapter(adapter);

        auth = FirebaseAuth.getInstance();
        signInAnonymouslyAndStart();

        btnSend.setOnClickListener(v -> sendMessage());
        btnClearAll.setOnClickListener(v-> clearAllMessage());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }


        final View rootView = findViewById(R.id.main);
        rootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                rootView.getWindowVisibleDisplayFrame(r);

                LinearLayout bottomBar = findViewById(R.id.bottomBar);
                RecyclerView recyclerMessages = findViewById(R.id.recyclerMessages);
                int[] location = new int[2];
                bottomBar.getLocationOnScreen(location);
                int bottomBarY = location[1] + bottomBar.getHeight();
                int offset = bottomBarY - r.bottom; // only move up if overlapping
                if (offset > 0) {
                    bottomBar.setTranslationY(-offset);
                    if (recyclerMessages.getAdapter() != null) {
                        recyclerMessages.scrollToPosition(recyclerMessages.getAdapter().getItemCount() - 1);
                    }
                } else {
                    bottomBar.setTranslationY(0);
                }
            }
        });
    }

    private void signInAnonymouslyAndStart() {
        auth.signInAnonymously().addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = auth.getCurrentUser();
                if (user != null) {
                    myUid = user.getUid();
                    adapter = new OldChatAdapter(messageList, myUid);
                    recyclerView.setAdapter(adapter);
                    friendUid = "ENTER_OTHER_USER_UID_HERE";
                    startListeningMessages();
                }
            } else {
                Log.e(TAG, "Anonymous sign-in failed", task.getException());
                Toast.makeText(this, "Auth failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startListeningMessages() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        messagesRef = database.getReference("chats").child(ROOM_ID).child("messages");
        String chatRoomId= getChatRoomId(myUid, friendUid);
        messagesRef = FirebaseDatabase.getInstance()
                .getReference("chats")
                .child(chatRoomId)
                .child("messages");
        messagesRef.addChildEventListener(new ChildEventListener() {
            @Override public void onChildAdded(@NonNull DataSnapshot snapshot, String previousChildName) {
                Message m = snapshot.getValue(Message.class);
                if (m != null) {
                    messageList.add(m);
                    adapter.notifyItemInserted(messageList.size()-1);
                    recyclerView.scrollToPosition(messageList.size()-1);

                    // 🔔 Show notification only if it's NOT your own message
                    if (!m.getSenderUid().equals(myUid)) {
                        showNotification("New Message", m.getMessage());
                    }
                }

            }
            @Override public void onChildChanged(@NonNull DataSnapshot snapshot, String previousChildName) {}
            @Override public void onChildRemoved(@NonNull DataSnapshot snapshot) {}
            @Override public void onChildMoved(@NonNull DataSnapshot snapshot, String previousChildName) {}
            @Override public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "DB error: " + error.getMessage());
            }
        });
    }

    private String getChatRoomId(String myUid, String friendUid) {
        if(myUid.compareTo(friendUid)<0)
        {
            return myUid + "_" + friendUid;
        }
        else{
            return friendUid +"_" + myUid;
        }
    }

    private void sendMessage() {
        String text = editMessage.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;
        String receiverUid = getIntent().getStringExtra("uid");
        String id = messagesRef.push().getKey();
        long ts = System.currentTimeMillis();
        Message m = new Message(id,receiverUid,text,ts);
        if (id != null) {
            messagesRef.child(id).setValue(m)
                    .addOnSuccessListener(aVoid -> {
                        editMessage.setText("");
                        // UI updated by ChildEventListener
                    })
                    .addOnFailureListener(e -> Toast.makeText(MainActivity.this, "Send failed", Toast.LENGTH_SHORT).show());
        }
    }
    private void showNotification(String title, String message) {
        // Create notification channel (for Android 8+)
        String channelId = "chatit_channel";
        String channelName = "ChatIt Notifications";

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, channelName, NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        // Build notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_email)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        // Show it
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    //Button btnClearAll = findViewById(R.id.btnClearAll);
    private void clearAllMessage()
    {
        new AlertDialog.Builder(MainActivity.this)
                .setTitle("Clear All Message Chat")
                .setMessage("Are u sure You want to delete all Messages")
                .setPositiveButton("Yes", (dialog, which) ->
                {
                    DatabaseReference messagesRef = FirebaseDatabase.getInstance()
                            .getReference("chats")
                            .child(ROOM_ID)
                            .child("messages");

                    messagesRef.removeValue()
                            .addOnCompleteListener(task ->
                            {
                                if (task.isSuccessful())
                                {
                                    messageList.clear();
                                    adapter.notifyDataSetChanged();
                                    Toast.makeText(MainActivity.this, "All Message Cleared", Toast.LENGTH_SHORT).show();
                                }
                                else
                                {
                                    Toast.makeText(MainActivity.this, " Message not Cleared", Toast.LENGTH_SHORT).show();
                                }
                            });
                }).setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                  .show(); // ✅ must show dialog
    }
}
