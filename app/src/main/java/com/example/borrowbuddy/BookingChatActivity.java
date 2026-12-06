package com.example.borrowbuddy;

import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.util.LruCache;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.borrowbuddy.marketplace.BookingRepository;
import com.example.borrowbuddy.marketplace.ChatAttachment;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.Blob;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class BookingChatActivity extends AppCompatActivity {
    private static final int PAGE_SIZE = 25;

    public static class ChatState extends ViewModel {
        final ExecutorService files = Executors.newSingleThreadExecutor();
        ChatAttachment draft;
        Task<ChatAttachment> preparing;
        Task<Void> sending;
        String sentText;
        Blob export;
        int historyLimit = PAGE_SIZE;

        @Override
        protected void onCleared() {
            files.shutdown();
        }
    }

    private ChatState state;
    private String uid;
    private String otherName;
    private DocumentReference bookingRef;
    private CollectionReference messages;
    private ListenerRegistration historyListener;
    private RecyclerView history;
    private LinearLayoutManager layout;
    private MessageAdapter adapter;
    private TextView status;
    private Button earlier;
    private Button send;
    private View attach;
    private View draftPanel;
    private View remove;
    private TextView draftLabel;
    private EditText input;
    private boolean active;

    private final ActivityResultLauncher<String> imagePicker = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> prepareFile(uri, true));
    private final ActivityResultLauncher<String> pdfPicker = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> prepareFile(uri, false));
    private final ActivityResultLauncher<String> savePdf = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/pdf"), this::exportPdf);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String bookingId = getIntent().getStringExtra("bookingId");
        uid = FirebaseAuth.getInstance().getUid();
        if (uid == null || bookingId == null || bookingId.isEmpty()) {
            finish();
            return;
        }
        bookingRef = BookingRepository.booking(bookingId);
        state = new ViewModelProvider(this).get(ChatState.class);
        setContentView(R.layout.activity_booking_chat);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.chatPage), (view, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });
        findViewById(R.id.chatBack).setOnClickListener(view -> finish());
        status = findViewById(R.id.chatStatus);
        earlier = findViewById(R.id.chatLoadEarlier);
        input = findViewById(R.id.chatMessage);
        send = findViewById(R.id.chatSend);
        attach = findViewById(R.id.chatAttach);
        draftPanel = findViewById(R.id.chatDraft);
        draftLabel = findViewById(R.id.chatDraftLabel);
        remove = findViewById(R.id.chatRemoveAttachment);
        history = findViewById(R.id.chatHistory);
        layout = new LinearLayoutManager(this);
        layout.setStackFromEnd(true);
        history.setLayoutManager(layout);
        adapter = new MessageAdapter();
        history.setAdapter(adapter);
        send.setOnClickListener(view -> sendMessage());
        attach.setOnClickListener(view -> chooseAttachment());
        remove.setOnClickListener(view -> {
            state.draft = null;
            refreshComposer();
        });
        earlier.setOnClickListener(view -> {
            state.historyLimit += PAGE_SIZE;
            earlier.setEnabled(false);
            loadHistory(true);
        });
        refreshComposer();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (bookingRef == null) return;
        active = true;
        if (messages == null) loadBooking();
        else loadHistory(false);
        watchPreparation();
        watchSend();
    }

    @Override
    protected void onStop() {
        active = false;
        if (historyListener != null) {
            historyListener.remove();
            historyListener = null;
        }
        super.onStop();
    }

    private void loadBooking() {
        showStatus("Loading chat…", null);
        bookingRef.get().addOnCompleteListener(this, task -> {
            if (!task.isSuccessful() || !task.getResult().exists()) {
                showStatus(firebaseFailure("Could not open this booking.", task.getException()), this::loadBooking);
                return;
            }
            DocumentSnapshot booking = task.getResult();
            boolean owner = uid.equals(booking.getString("ownerId"));
            if (!owner && !uid.equals(booking.getString("renterId"))) {
                showStatus("This chat is available to the booking participants.", null);
                return;
            }
            otherName = BookingRepository.value(booking, owner ? "renterName" : "ownerName",
                    owner ? "Renter" : "Item owner");
            TextView title = findViewById(R.id.chatParticipants);
            TextView item = findViewById(R.id.chatItem);
            title.setText(otherName);
            item.setText(BookingActivity.itemName(booking));
            messages = bookingRef.collection("messages");
            refreshComposer();
            loadHistory(false);
        });
    }

    private void loadHistory(boolean preservePosition) {
        if (historyListener != null) historyListener.remove();
        int limit = state.historyLimit;
        AtomicBoolean keepAnchor = new AtomicBoolean(preservePosition);
        historyListener = messages.orderBy("sentAt", Query.Direction.DESCENDING)
                .limit(limit + 1L).addSnapshotListener((snapshot, error) -> {
                    if (!active) return;
                    if (error != null || snapshot == null) {
                        showStatus(firebaseFailure("Could not load messages.", error),
                                () -> loadHistory(preservePosition));
                        return;
                    }
                    List<DocumentSnapshot> list = new ArrayList<>(snapshot.getDocuments());
                    boolean older = list.size() > limit;
                    if (older) list.remove(list.size() - 1);
                    Collections.reverse(list);
                    earlier.setEnabled(true);
                    earlier.setVisibility(older ? View.VISIBLE : View.GONE);
                    showStatus(list.isEmpty() ? "No messages yet." : null, null);
                    updateHistory(list, keepAnchor.getAndSet(false));
                });
    }

    private void updateHistory(List<DocumentSnapshot> list, boolean preservePosition) {
        List<DocumentSnapshot> previous = adapter.getCurrentList();
        int first = layout.findFirstVisibleItemPosition();
        int last = layout.findLastVisibleItemPosition();
        boolean nearEnd = previous.isEmpty() || last >= previous.size() - 2;
        String anchor = first >= 0 && first < previous.size() ? previous.get(first).getId() : null;
        View anchorView = layout.findViewByPosition(first);
        int offset = anchorView == null ? 0 : anchorView.getTop() - history.getPaddingTop();
        adapter.submitList(list, () -> {
            if (list.isEmpty()) return;
            if (nearEnd && !preservePosition) {
                history.scrollToPosition(list.size() - 1);
            } else if (anchor != null) {
                for (int i = 0; i < list.size(); i++) {
                    if (anchor.equals(list.get(i).getId())) {
                        layout.scrollToPositionWithOffset(i, offset);
                        break;
                    }
                }
            }
        });
    }

    private void showStatus(String message, Runnable retry) {
        status.setVisibility(message == null ? View.GONE : View.VISIBLE);
        status.setText(retry == null ? message : message + " Tap to retry.");
        status.setOnClickListener(retry == null ? null : view -> retry.run());
    }

    private void chooseAttachment() {
        new AlertDialog.Builder(this).setTitle("Add attachment")
                .setItems(new String[]{"Photo", "PDF document"}, (dialog, index) -> {
                    if (index == 0) imagePicker.launch("image/*");
                    else pdfPicker.launch("application/pdf");
                }).show();
    }

    private void prepareFile(Uri uri, boolean photo) {
        if (uri == null || state == null) return;
        ContentResolver resolver = getApplicationContext().getContentResolver();
        state.preparing = Tasks.call(state.files, () -> photo
                ? ChatAttachment.image(resolver, uri) : ChatAttachment.pdf(resolver, uri));
        refreshComposer();
        if (active) watchPreparation();
    }

    private void watchPreparation() {
        if (state.preparing == null) return;
        state.preparing.addOnCompleteListener(this, task -> {
            if (state.preparing != task) return;
            state.preparing = null;
            if (task.isSuccessful()) {
                state.draft = task.getResult();
            } else {
                Exception error = task.getException();
                notice(error instanceof IOException ? error.getMessage() : "Could not read this attachment.");
            }
            refreshComposer();
        });
    }

    private void refreshComposer() {
        boolean busy = state.preparing != null || state.sending != null;
        attach.setEnabled(!busy && messages != null);
        send.setEnabled(!busy && messages != null);
        remove.setEnabled(!busy);
        draftPanel.setVisibility(state.draft != null || state.preparing != null ? View.VISIBLE : View.GONE);
        remove.setVisibility(state.draft == null ? View.GONE : View.VISIBLE);
        if (state.preparing != null) draftLabel.setText("Preparing attachment…");
        else if (state.draft != null) draftLabel.setText(state.draft.label());
        send.setText(state.sending == null ? "Send" : "Sending…");
    }

    private void sendMessage() {
        if (messages == null || state.sending != null) return;
        String text = input.getText().toString().trim();
        ChatAttachment attachment = state.draft;
        if (text.isEmpty() && attachment == null) return;
        Map<String, Object> data = new HashMap<>();
        data.put("senderId", uid);
        data.put("text", text);
        data.put("sentAt", FieldValue.serverTimestamp());
        if (attachment != null) {
            data.put("type", attachment.type);
            data.put("payload", attachment.payload);
            if (attachment.filename != null) data.put("filename", attachment.filename);
        }
        state.sentText = text;
        state.sending = messages.document().set(data);
        refreshComposer();
        watchSend();
    }

    private void watchSend() {
        if (state.sending == null) return;
        state.sending.addOnCompleteListener(this, task -> {
            if (state.sending != task) return;
            state.sending = null;
            if (task.isSuccessful()) {
                if (input.getText().toString().trim().equals(state.sentText)) input.setText("");
                state.draft = null;
                if (adapter.getItemCount() > 0) history.scrollToPosition(adapter.getItemCount() - 1);
            } else {
                notice(firebaseFailure("Could not send your message.", task.getException()));
            }
            refreshComposer();
        });
    }

    private void showImage(Blob blob) {
        byte[] bytes = blob.toBytes();
        Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        if (bitmap == null) {
            notice("Could not open this image.");
            return;
        }
        ImageView preview = (ImageView) getLayoutInflater().inflate(R.layout.dialog_chat_image, null);
        preview.setImageBitmap(bitmap);
        new AlertDialog.Builder(this).setView(preview).setPositiveButton("Close", null).show();
    }

    private void openLocation(GeoPoint location) {
        String coordinates = location.getLatitude() + "," + location.getLongitude();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + coordinates)));
        } catch (ActivityNotFoundException noMaps) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(
                        "https://www.google.com/maps/search/?api=1&query=" + coordinates)));
            } catch (ActivityNotFoundException noBrowser) {
                notice("No maps app or browser is available.");
            }
        }
    }

    private void requestExport(String filename, Blob blob) {
        state.export = blob;
        savePdf.launch(ChatAttachment.pdfName(filename));
    }

    private void exportPdf(Uri uri) {
        if (state == null) return;
        Blob blob = state.export;
        state.export = null;
        if (uri == null || blob == null) return;
        ContentResolver resolver = getApplicationContext().getContentResolver();
        Tasks.call(state.files, () -> {
            try (OutputStream output = resolver.openOutputStream(uri, "w")) {
                if (output == null) throw new IOException("Could not open the selected destination.");
                output.write(blob.toBytes());
            }
            return null;
        }).addOnCompleteListener(task -> {
            if (!isDestroyed()) notice(task.isSuccessful() ? "PDF saved." : "Could not save this PDF.");
        });
    }

    private String firebaseFailure(String message, Exception error) {
        if (error instanceof FirebaseFirestoreException
                && ((FirebaseFirestoreException) error).getCode() == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            return message + " Firebase denied access. Check the updated Firestore rules.";
        }
        return message;
    }

    private void notice(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private final class MessageAdapter extends ListAdapter<DocumentSnapshot, MessageRow> {
        private final LruCache<String, Bitmap> thumbnails = new LruCache<>(12);

        MessageAdapter() {
            super(new DiffUtil.ItemCallback<DocumentSnapshot>() {
                @Override
                public boolean areItemsTheSame(@NonNull DocumentSnapshot first, @NonNull DocumentSnapshot second) {
                    return first.getId().equals(second.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull DocumentSnapshot first, @NonNull DocumentSnapshot second) {
                    return first.equals(second);
                }
            });
        }

        @NonNull
        @Override
        public MessageRow onCreateViewHolder(@NonNull ViewGroup parent, int type) {
            return new MessageRow(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_booking_message, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull MessageRow row, int position) {
            DocumentSnapshot message = getItem(position);
            boolean outgoing = uid.equals(message.getString("senderId"));
            Date sent = message.getDate("sentAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE);
            String time = message.getMetadata().hasPendingWrites() ? " · Sending…" : sent == null ? ""
                    : " · " + DateUtils.getRelativeTimeSpanString(sent.getTime(), System.currentTimeMillis(),
                            DateUtils.MINUTE_IN_MILLIS);
            row.author.setText((outgoing ? "You" : otherName) + time);
            String text = message.getString("text");
            row.content.setText(text);
            row.content.setVisibility(text == null || text.isEmpty() ? View.GONE : View.VISIBLE);

            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) row.bubble.getLayoutParams();
            params.gravity = outgoing ? Gravity.END : Gravity.START;
            int gutter = Math.round(36 * getResources().getDisplayMetrics().density);
            params.setMarginStart(outgoing ? gutter : 0);
            params.setMarginEnd(outgoing ? 0 : gutter);
            row.bubble.setLayoutParams(params);
            row.bubble.setBackgroundResource(outgoing ? R.drawable.bg_rental_tint : R.drawable.bg_rental_card);
            bindAttachment(row, message);
        }

        private void bindAttachment(MessageRow row, DocumentSnapshot message) {
            row.image.setVisibility(View.GONE);
            row.image.setImageDrawable(null);
            row.image.setOnClickListener(null);
            row.action.setVisibility(View.GONE);
            row.action.setOnClickListener(null);

            String type = message.getString("type");
            if (ChatAttachment.IMAGE.equals(type)) {
                Blob blob = message.getBlob("payload");
                if (blob == null) return;
                Bitmap thumbnail = thumbnails.get(message.getId());
                if (thumbnail == null) {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inSampleSize = 2;
                    byte[] bytes = blob.toBytes();
                    thumbnail = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
                    if (thumbnail != null) thumbnails.put(message.getId(), thumbnail);
                }
                if (thumbnail != null) {
                    row.image.setVisibility(View.VISIBLE);
                    row.image.setImageBitmap(thumbnail);
                    row.image.setOnClickListener(view -> showImage(blob));
                } else {
                    row.action.setVisibility(View.VISIBLE);
                    row.action.setText("Image unavailable");
                }
            } else if (ChatAttachment.LOCATION.equals(type)) {
                GeoPoint location = message.getGeoPoint("payload");
                if (location == null) return;
                row.action.setVisibility(View.VISIBLE);
                row.action.setText("Open shared location");
                row.action.setOnClickListener(view -> openLocation(location));
            } else if (ChatAttachment.PDF.equals(type)) {
                Blob blob = message.getBlob("payload");
                if (blob == null) return;
                String name = ChatAttachment.pdfName(message.getString("filename"));
                row.action.setVisibility(View.VISIBLE);
                row.action.setText("Save " + name);
                row.action.setOnClickListener(view -> requestExport(name, blob));
            }
        }
    }

    private static final class MessageRow extends RecyclerView.ViewHolder {
        final View bubble;
        final TextView author;
        final TextView content;
        final ImageView image;
        final Button action;

        MessageRow(View view) {
            super(view);
            bubble = view.findViewById(R.id.messageBubble);
            author = view.findViewById(R.id.messageAuthor);
            content = view.findViewById(R.id.messageContent);
            image = view.findViewById(R.id.messageImage);
            action = view.findViewById(R.id.messageAttachmentAction);
        }
    }
}
