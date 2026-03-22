package com.example.myapp;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    private List<Note> allNotes;
    private List<Note> visibleNotes;
    private OnNoteListener onNoteListener;
    private String currentCategory = "All";
    private String searchQuery = "";

    public interface OnNoteListener {
        void onNoteClick(Note note);
        void onNoteLongClick(Note note);
    }

    public NotesAdapter(List<Note> allNotes, OnNoteListener onNoteListener) {
        this.allNotes = allNotes;
        this.onNoteListener = onNoteListener;
        updateVisibleNotes();
    }

    public void setCategory(String category) {
        this.currentCategory = category;
        updateVisibleNotes();
    }

    public void setSearchQuery(String query) {
        this.searchQuery = query.toLowerCase();
        updateVisibleNotes();
    }

    public void updateVisibleNotes() {
        visibleNotes = allNotes.stream()
                .filter(note -> currentCategory.equals("All") || note.getCategory().equals(currentCategory))
                .filter(note -> note.getTitle().toLowerCase().contains(searchQuery) || 
                                note.getContent().toLowerCase().contains(searchQuery))
                .sorted((n1, n2) -> {
                    if (n1.isPinned() != n2.isPinned()) return n1.isPinned() ? -1 : 1;
                    return Long.compare(n2.getTimestamp(), n1.getTimestamp());
                })
                .collect(Collectors.toList());
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.note_item, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = visibleNotes.get(position);
        holder.bind(note, onNoteListener);
    }

    @Override
    public int getItemCount() {
        return visibleNotes.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView title, content, date;
        Chip category;
        ImageView pin, lock;
        LinearLayout background;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.noteTitle);
            content = itemView.findViewById(R.id.noteContent);
            date = itemView.findViewById(R.id.noteDate);
            category = itemView.findViewById(R.id.categoryChip);
            pin = itemView.findViewById(R.id.pinIcon);
            lock = itemView.findViewById(R.id.lockIcon);
            background = itemView.findViewById(R.id.cardBackground);
        }

        public void bind(Note note, OnNoteListener listener) {
            // Updated to NOT display "Locked Note" or "********"
            // It will just show the normal title and content preview
            title.setText(note.getTitle());
            content.setText(note.getContent());
            
            // Hide the lock icon in the list as requested
            lock.setVisibility(View.GONE);
            
            category.setText(note.getCategory());
            
            int textColor = note.getTextColor();
            title.setTextColor(textColor);
            content.setTextColor(textColor);
            date.setTextColor(textColor);
            
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
            date.setText(sdf.format(new Date(note.getTimestamp())));

            pin.setVisibility(note.isPinned() ? View.VISIBLE : View.GONE);
            
            if (note.getColor() != 0) {
                background.setBackgroundColor(note.getColor());
            } else {
                background.setBackgroundColor(Color.TRANSPARENT);
            }

            itemView.setOnClickListener(v -> listener.onNoteClick(note));
            itemView.setOnLongClickListener(v -> {
                listener.onNoteLongClick(note);
                return true;
            });
        }
    }
}
