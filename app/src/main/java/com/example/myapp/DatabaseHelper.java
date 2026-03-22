package com.example.myapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "notes_db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NOTES = "notes";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_CONTENT = "content";
    private static final String COLUMN_CATEGORY = "category";
    private static final String COLUMN_COLOR = "color";
    private static final String COLUMN_TEXT_COLOR = "text_color";
    private static final String COLUMN_IS_PINNED = "is_pinned";
    private static final String COLUMN_IS_LOCKED = "is_locked";
    private static final String COLUMN_TIMESTAMP = "timestamp";
    private static final String COLUMN_PDF_URI = "pdf_uri";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_NOTES_TABLE = "CREATE TABLE " + TABLE_NOTES + "("
                + COLUMN_ID + " TEXT PRIMARY KEY,"
                + COLUMN_TITLE + " TEXT,"
                + COLUMN_CONTENT + " TEXT,"
                + COLUMN_CATEGORY + " TEXT,"
                + COLUMN_COLOR + " INTEGER,"
                + COLUMN_TEXT_COLOR + " INTEGER,"
                + COLUMN_IS_PINNED + " INTEGER,"
                + COLUMN_IS_LOCKED + " INTEGER,"
                + COLUMN_TIMESTAMP + " LONG,"
                + COLUMN_PDF_URI + " TEXT" + ")";
        db.execSQL(CREATE_NOTES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        onCreate(db);
    }

    public void addNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ID, note.getId());
        values.put(COLUMN_TITLE, note.getTitle());
        values.put(COLUMN_CONTENT, note.getContent());
        values.put(COLUMN_CATEGORY, note.getCategory());
        values.put(COLUMN_COLOR, note.getColor());
        values.put(COLUMN_TEXT_COLOR, note.getTextColor());
        values.put(COLUMN_IS_PINNED, note.isPinned() ? 1 : 0);
        values.put(COLUMN_IS_LOCKED, note.isLocked() ? 1 : 0);
        values.put(COLUMN_TIMESTAMP, note.getTimestamp());
        values.put(COLUMN_PDF_URI, note.getPdfUri());

        db.insert(TABLE_NOTES, null, values);
        db.close();
    }

    public void updateNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, note.getTitle());
        values.put(COLUMN_CONTENT, note.getContent());
        values.put(COLUMN_CATEGORY, note.getCategory());
        values.put(COLUMN_COLOR, note.getColor());
        values.put(COLUMN_TEXT_COLOR, note.getTextColor());
        values.put(COLUMN_IS_PINNED, note.isPinned() ? 1 : 0);
        values.put(COLUMN_IS_LOCKED, note.isLocked() ? 1 : 0);
        values.put(COLUMN_TIMESTAMP, note.getTimestamp());
        values.put(COLUMN_PDF_URI, note.getPdfUri());

        db.update(TABLE_NOTES, values, COLUMN_ID + " = ?", new String[]{note.getId()});
        db.close();
    }

    public void deleteNote(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NOTES, COLUMN_ID + " = ?", new String[]{id});
        db.close();
    }

    public List<Note> getAllNotes() {
        List<Note> notes = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_NOTES;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COLOR)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TEXT_COLOR)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_PINNED)) == 1,
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_LOCKED)) == 1,
                        cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PDF_URI))
                );
                notes.add(note);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return notes;
    }
}
