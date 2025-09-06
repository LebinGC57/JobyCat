package com.example.clase3008;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "hobbicat.db";
    private static final int DATABASE_VERSION = 1;

    // Tabla hobbies
    private static final String TABLE_HOBBIES = "hobbies";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NOMBRE = "nombre";
    private static final String COLUMN_DIFICULTAD = "dificultad";

    // SQL para crear la tabla
    private static final String CREATE_TABLE_HOBBIES = "CREATE TABLE " + TABLE_HOBBIES + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_NOMBRE + " TEXT NOT NULL,"
            + COLUMN_DIFICULTAD + " TEXT NOT NULL" + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_HOBBIES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOBBIES);
        onCreate(db);
    }

    // Insertar hobby
    public long insertarHobby(Hobby hobby) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_NOMBRE, hobby.getNombre());
        values.put(COLUMN_DIFICULTAD, hobby.getDificultad());

        long id = db.insert(TABLE_HOBBIES, null, values);
        db.close();
        return id;
    }

    // Obtener todos los hobbies
    public List<Hobby> obtenerTodosLosHobbies() {
        List<Hobby> hobbies = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_HOBBIES + " ORDER BY " + COLUMN_NOMBRE;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Hobby hobby = new Hobby();
                hobby.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                hobby.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE)));
                hobby.setDificultad(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFICULTAD)));
                hobbies.add(hobby);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return hobbies;
    }

    // Obtener hobby por ID
    public Hobby obtenerHobbyPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_HOBBIES,
                new String[]{COLUMN_ID, COLUMN_NOMBRE, COLUMN_DIFICULTAD},
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Hobby hobby = new Hobby(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFICULTAD))
            );
            cursor.close();
            db.close();
            return hobby;
        }

        if (cursor != null) cursor.close();
        db.close();
        return null;
    }

    // Actualizar hobby
    public int actualizarHobby(Hobby hobby) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_NOMBRE, hobby.getNombre());
        values.put(COLUMN_DIFICULTAD, hobby.getDificultad());

        int rowsAffected = db.update(TABLE_HOBBIES, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(hobby.getId())});
        db.close();
        return rowsAffected;
    }

    // Eliminar hobby
    public void eliminarHobby(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HOBBIES, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Verificar si existe un hobby con el mismo nombre
    public boolean existeHobby(String nombre) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_HOBBIES + " WHERE " + COLUMN_NOMBRE + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{nombre});

        boolean existe = false;
        if (cursor.moveToFirst()) {
            existe = cursor.getInt(0) > 0;
        }

        cursor.close();
        db.close();
        return existe;
    }
}
