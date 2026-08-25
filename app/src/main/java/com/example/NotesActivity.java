package com.example;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

public class NotesActivity extends AppCompatActivity {

    public static class Note {
        String id;
        String title;
        String content;
        String category;
        String date;

        public Note(String id, String title, String content, String category, String date) {
            this.id = id;
            this.title = title;
            this.content = content;
            this.category = category;
            this.date = date;
        }
    }

    private RecyclerView rvNotes;
    private NotesAdapter adapter;
    private List<Note> allNotes = new ArrayList<>();
    private List<Note> filteredNotes = new ArrayList<>();
    private TextView tvNotesCount;
    private LinearLayout llEmptyNotes;
    private EditText etSearchNotes;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        prefs = getSharedPreferences("mini_notes_prefs", Context.MODE_PRIVATE);

        ImageView btnBack = findViewById(R.id.btnBackNotes);
        btnBack.setOnClickListener(v -> finish());

        tvNotesCount = findViewById(R.id.tvNotesCount);
        llEmptyNotes = findViewById(R.id.llEmptyNotes);
        etSearchNotes = findViewById(R.id.etSearchNotes);
        rvNotes = findViewById(R.id.rvNotes);
        rvNotes.setLayoutManager(new LinearLayoutManager(this));

        adapter = new NotesAdapter();
        rvNotes.setAdapter(adapter);

        FloatingActionButton fabAddNote = findViewById(R.id.fabAddNote);
        fabAddNote.setOnClickListener(v -> showEditNoteDialog(null));

        etSearchNotes.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterNotes(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadNotes();
    }

    private void loadNotes() {
        allNotes.clear();
        String json = prefs.getString("saved_notes", null);
        if (json == null) {
            // Add default sample notes
            allNotes.add(new Note("1", "Shopping List", "• Milk & Almonds\n• Fresh Green Apples\n• Coffee beans & Oat milk", "Personal", "Today, 10:15 AM"));
            allNotes.add(new Note("2", "Project Ideas", "Build a lightweight mock app store with playable Android games in pure Java!", "Ideas", "Yesterday, 3:40 PM"));
            allNotes.add(new Note("3", "Workout Routine", "30 mins cardio, 3x12 push-ups, 3x15 core planks.", "Fitness", "Aug 22, 2026"));
            saveNotesToPrefs();
        } else {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    allNotes.add(new Note(
                        obj.getString("id"),
                        obj.getString("title"),
                        obj.getString("content"),
                        obj.optString("category", "General"),
                        obj.getString("date")
                    ));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        filterNotes(etSearchNotes.getText().toString());
    }

    private void saveNotesToPrefs() {
        try {
            JSONArray arr = new JSONArray();
            for (Note n : allNotes) {
                JSONObject obj = new JSONObject();
                obj.put("id", n.id);
                obj.put("title", n.title);
                obj.put("content", n.content);
                obj.put("category", n.category);
                obj.put("date", n.date);
                arr.put(obj);
            }
            prefs.edit().putString("saved_notes", arr.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void filterNotes(String query) {
        filteredNotes.clear();
        if (query == null || query.trim().isEmpty()) {
            filteredNotes.addAll(allNotes);
        } else {
            String q = query.toLowerCase(Locale.getDefault());
            for (Note n : allNotes) {
                if (n.title.toLowerCase().contains(q) || n.content.toLowerCase().contains(q) || n.category.toLowerCase().contains(q)) {
                    filteredNotes.add(n);
                }
            }
        }
        adapter.notifyDataSetChanged();
        tvNotesCount.setText(filteredNotes.size() + " note" + (filteredNotes.size() == 1 ? "" : "s"));
        llEmptyNotes.setVisibility(filteredNotes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showEditNoteDialog(Note noteToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_note, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextView tvDialogTitle = view.findViewById(R.id.tvDialogTitle);
        EditText etTitle = view.findViewById(R.id.etDialogNoteTitle);
        EditText etCat = view.findViewById(R.id.etDialogNoteCategory);
        EditText etContent = view.findViewById(R.id.etDialogNoteContent);
        Button btnCancel = view.findViewById(R.id.btnCancelNote);
        Button btnSave = view.findViewById(R.id.btnSaveNote);

        if (noteToEdit != null) {
            tvDialogTitle.setText("Edit Note");
            etTitle.setText(noteToEdit.title);
            etCat.setText(noteToEdit.category);
            etContent.setText(noteToEdit.content);
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String cat = etCat.getText().toString().trim();
            String content = etContent.getText().toString().trim();

            if (title.isEmpty()) {
                etTitle.setError("Title required");
                return;
            }
            if (cat.isEmpty()) cat = "General";

            String currentDate = new SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault()).format(new Date());

            if (noteToEdit != null) {
                noteToEdit.title = title;
                noteToEdit.category = cat;
                noteToEdit.content = content;
                noteToEdit.date = currentDate;
                Toast.makeText(this, "Note updated", Toast.LENGTH_SHORT).show();
            } else {
                Note newNote = new Note(String.valueOf(System.currentTimeMillis()), title, content, cat, currentDate);
                allNotes.add(0, newNote);
                Toast.makeText(this, "Note saved", Toast.LENGTH_SHORT).show();
            }

            saveNotesToPrefs();
            filterNotes(etSearchNotes.getText().toString());
            dialog.dismiss();
        });

        dialog.show();
    }

    private class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {
        @NonNull
        @Override
        public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
            return new NoteViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
            Note note = filteredNotes.get(position);
            holder.tvTitle.setText(note.title);
            holder.tvCategory.setText(note.category);
            holder.tvContent.setText(note.content);
            holder.tvDate.setText(note.date);

            holder.itemView.setOnClickListener(v -> showEditNoteDialog(note));

            holder.btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(NotesActivity.this)
                    .setTitle("Delete Note")
                    .setMessage("Are you sure you want to delete \"" + note.title + "\"?")
                    .setPositiveButton("Delete", (d, w) -> {
                        allNotes.remove(note);
                        saveNotesToPrefs();
                        filterNotes(etSearchNotes.getText().toString());
                        Toast.makeText(NotesActivity.this, "Note deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            });
        }

        @Override
        public int getItemCount() {
            return filteredNotes.size();
        }

        class NoteViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvCategory, tvContent, tvDate;
            ImageView btnDelete;

            NoteViewHolder(View v) {
                super(v);
                tvTitle = v.findViewById(R.id.tvNoteTitle);
                tvCategory = v.findViewById(R.id.tvNoteCategory);
                tvContent = v.findViewById(R.id.tvNoteContent);
                tvDate = v.findViewById(R.id.tvNoteDate);
                btnDelete = v.findViewById(R.id.btnDeleteNote);
            }
        }
    }
}
