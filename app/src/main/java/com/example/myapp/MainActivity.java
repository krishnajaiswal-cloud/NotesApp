package com.example.myapp;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.search.SearchBar;
import com.google.android.material.search.SearchView;

import java.util.List;
import java.util.UUID;

public class MainActivity extends AppCompatActivity implements NotesAdapter.OnNoteListener {

    private List<Note> notesList;
    private NotesAdapter adapter;
    private RecyclerView recyclerView;
    private LinearLayout emptyState;
    private DatabaseHelper dbHelper;
    private String appPassword = "1234";

    private final int[] PRESET_COLORS = {
            Color.WHITE, Color.parseColor("#FFF9C4"), Color.parseColor("#F8BBD0"),
            Color.parseColor("#C8E6C9"), Color.parseColor("#B3E5FC"), Color.parseColor("#D1C4E9")
    };

    private final int[] PRESET_TEXT_COLORS = {
            Color.BLACK, Color.DKGRAY, Color.parseColor("#1B5E20"), Color.parseColor("#0D47A1")
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        dbHelper = new DatabaseHelper(this);

        View root = findViewById(R.id.main);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        initUI();
        loadNotes();
    }

    private void initUI() {
        recyclerView = findViewById(R.id.notesRecyclerView);
        emptyState = findViewById(R.id.emptyState);
        ExtendedFloatingActionButton fab = findViewById(R.id.fabAddNote);
        SearchBar searchBar = findViewById(R.id.search_bar);
        SearchView searchView = findViewById(R.id.search_view);
        MaterialSwitch themeSwitch = findViewById(R.id.themeSwitch);

        if (fab != null) {
            fab.setOnClickListener(v -> showAddNoteDialog(null));
        }

        if (themeSwitch != null) {
            themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                }
            });
        }

        if (searchView != null) {
            searchView.getEditText().setOnEditorActionListener((v, actionId, event) -> {
                String query = searchView.getText().toString();
                if (adapter != null) {
                    adapter.setSearchQuery(query);
                }
                searchView.hide();
                return false;
            });
        }

        ChipGroup categoryGroup = findViewById(R.id.categoryFilterGroup);
        if (categoryGroup != null) {
            categoryGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (adapter == null || checkedIds.isEmpty()) return;
                int id = checkedIds.get(0);
                if (id == R.id.chipAll) adapter.setCategory("All");
                else if (id == R.id.chipWork) adapter.setCategory("Work");
                else if (id == R.id.chipPersonal) adapter.setCategory("Personal");
            });
        }
    }

    private void loadNotes() {
        notesList = dbHelper.getAllNotes();
        if (notesList.isEmpty()) {
            Note welcomeNote = new Note(UUID.randomUUID().toString(), "Welcome!", "Tap '+' to add a new note. Click to see flashcard format.", "Personal", Color.WHITE, Color.BLACK, true, false, System.currentTimeMillis(), null);
            dbHelper.addNote(welcomeNote);
            notesList.add(welcomeNote);
        }
        
        adapter = new NotesAdapter(notesList, this);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);
        }
        updateEmptyState();
    }

    private void showAddNoteDialog(Note noteToEdit) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_note, null);
        EditText etTitle = dialogView.findViewById(R.id.etNoteTitle);
        EditText etContent = dialogView.findViewById(R.id.etNoteContent);
        ChipGroup categoryGroup = dialogView.findViewById(R.id.dialogCategoryGroup);
        LinearLayout bgColorContainer = dialogView.findViewById(R.id.bgColorContainer);
        LinearLayout textColorContainer = dialogView.findViewById(R.id.textColorContainer);
        View dialogContainer = dialogView.findViewById(R.id.dialogContainer);

        int[] selectedColor = {noteToEdit != null ? noteToEdit.getColor() : Color.WHITE};
        int[] selectedTextColor = {noteToEdit != null ? noteToEdit.getTextColor() : Color.BLACK};

        if (noteToEdit != null) {
            etTitle.setText(noteToEdit.getTitle());
            etContent.setText(noteToEdit.getContent());
            dialogContainer.setBackgroundColor(selectedColor[0]);
        }

        for (int color : PRESET_COLORS) {
            View colorView = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(100, 100);
            params.setMargins(8, 8, 8, 8);
            colorView.setLayoutParams(params);
            colorView.setBackgroundColor(color);
            colorView.setOnClickListener(v -> {
                selectedColor[0] = color;
                dialogContainer.setBackgroundColor(color);
            });
            bgColorContainer.addView(colorView);
        }

        for (int color : PRESET_TEXT_COLORS) {
            View colorView = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(100, 100);
            params.setMargins(8, 8, 8, 8);
            colorView.setLayoutParams(params);
            colorView.setBackgroundColor(color);
            colorView.setOnClickListener(v -> {
                selectedTextColor[0] = color;
                etTitle.setTextColor(color);
                etContent.setTextColor(color);
            });
            textColorContainer.addView(colorView);
        }

        new AlertDialog.Builder(this)
                .setTitle(noteToEdit == null ? "New Note" : "Edit Note")
                .setView(dialogView)
                .setPositiveButton("Save", (d, which) -> {
                    String title = etTitle.getText().toString();
                    String content = etContent.getText().toString();
                    String category = "Personal";
                    if (categoryGroup != null) {
                        int checkedId = categoryGroup.getCheckedChipId();
                        if (checkedId == R.id.chipDialogWork) category = "Work";
                    }

                    if (noteToEdit == null) {
                        Note newNote = new Note(UUID.randomUUID().toString(), title, content, category, selectedColor[0], selectedTextColor[0], false, false, System.currentTimeMillis(), null);
                        dbHelper.addNote(newNote);
                        notesList.add(newNote);
                    } else {
                        noteToEdit.setTitle(title);
                        noteToEdit.setContent(content);
                        noteToEdit.setCategory(category);
                        noteToEdit.setColor(selectedColor[0]);
                        noteToEdit.setTextColor(selectedTextColor[0]);
                        dbHelper.updateNote(noteToEdit);
                    }
                    adapter.updateVisibleNotes();
                    updateEmptyState();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateEmptyState() {
        if (emptyState != null && notesList != null) {
            emptyState.setVisibility(notesList.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onNoteClick(Note note) {
        if (note.isLocked()) {
            promptForPassword(note);
        } else {
            showFlashcard(note);
        }
    }

    private void promptForPassword(Note note) {
        EditText passwordInput = new EditText(this);
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordInput.setHint("Enter Password");

        new AlertDialog.Builder(this)
                .setTitle("Access Restricted")
                .setView(passwordInput)
                .setPositiveButton("Unlock", (dialog, which) -> {
                    String input = passwordInput.getText().toString();
                    if (input.equals(appPassword)) {
                        showFlashcard(note);
                    } else {
                        Toast.makeText(this, "Incorrect Password", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showFlashcard(Note note) {
        View flashcardView = getLayoutInflater().inflate(R.layout.dialog_flashcard, null);
        TextView tvTitle = flashcardView.findViewById(R.id.flashcardTitle);
        TextView tvContent = flashcardView.findViewById(R.id.flashcardContent);
        LinearLayout layout = flashcardView.findViewById(R.id.flashcardContainer);

        tvTitle.setText(note.getTitle());
        tvContent.setText(note.getContent());
        layout.setBackgroundColor(note.getColor());
        tvTitle.setTextColor(note.getTextColor());
        tvContent.setTextColor(note.getTextColor());

        AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_Material_Light_NoActionBar_Fullscreen)
                .setView(flashcardView)
                .create();
        
        flashcardView.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    public void onNoteLongClick(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Options")
                .setItems(new String[]{"Edit", "Pin/Unpin", "Lock/Unlock", "Delete"}, (dialog, which) -> {
                    if (which == 0) showAddNoteDialog(note);
                    else if (which == 1) {
                        note.setPinned(!note.isPinned());
                        dbHelper.updateNote(note);
                        adapter.updateVisibleNotes();
                    } else if (which == 2) {
                        note.setLocked(!note.isLocked());
                        dbHelper.updateNote(note);
                        adapter.updateVisibleNotes();
                    } else if (which == 3) {
                        dbHelper.deleteNote(note.getId());
                        notesList.remove(note);
                        adapter.updateVisibleNotes();
                        updateEmptyState();
                    }
                })
                .show();
    }
}
