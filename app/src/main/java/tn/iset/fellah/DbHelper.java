package tn.iset.fellah;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "fellah.db";
    private static final int DB_VERSION = 2;

    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "password_hash TEXT NOT NULL, " +
                "salt TEXT NOT NULL)");

        db.execSQL("CREATE TABLE parcels (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL DEFAULT 1, " +
                "name TEXT NOT NULL, " +
                "crop INTEGER NOT NULL, " +
                "city INTEGER NOT NULL, " +
                "area REAL NOT NULL, " +
                "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("CREATE TABLE users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "email TEXT UNIQUE NOT NULL, " +
                    "password_hash TEXT NOT NULL, " +
                    "salt TEXT NOT NULL)");
            db.execSQL("ALTER TABLE parcels ADD COLUMN user_id INTEGER NOT NULL DEFAULT 1");
        }
    }

    // --- Gestion des utilisateurs ---

    public boolean isEmailExists(String email) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM users WHERE LOWER(email)=LOWER(?)",
                new String[]{email.trim()});
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }

    public long registerUser(String name, String email, String password) {
        if (isEmailExists(email)) {
            return -1;
        }
        String salt = PasswordUtils.generateSalt();
        String hash = PasswordUtils.hashPassword(password, salt);

        ContentValues v = new ContentValues();
        v.put("name", name.trim());
        v.put("email", email.trim().toLowerCase());
        v.put("password_hash", hash);
        v.put("salt", salt);

        return getWritableDatabase().insert("users", null, v);
    }

    public User authenticateUser(String email, String password) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, email, password_hash, salt FROM users WHERE LOWER(email)=LOWER(?)",
                new String[]{email.trim()});
        User user = null;
        if (c.moveToFirst()) {
            long id = c.getLong(0);
            String name = c.getString(1);
            String userEmail = c.getString(2);
            String storedHash = c.getString(3);
            String salt = c.getString(4);

            String computedHash = PasswordUtils.hashPassword(password, salt);
            if (storedHash.equals(computedHash)) {
                user = new User(id, name, userEmail);
            }
        }
        c.close();
        return user;
    }

    // --- Gestion des parcelles ---

    public long insert(Parcel p, long userId) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("name", p.name);
        v.put("crop", p.crop);
        v.put("city", p.city);
        v.put("area", p.area);
        return getWritableDatabase().insert("parcels", null, v);
    }

    public long insert(Parcel p) {
        return insert(p, p.userId > 0 ? p.userId : 1);
    }

    public void delete(long id, long userId) {
        getWritableDatabase().delete("parcels", "id=? AND user_id=?",
                new String[]{String.valueOf(id), String.valueOf(userId)});
    }

    public void delete(long id) {
        getWritableDatabase().delete("parcels", "id=?", new String[]{String.valueOf(id)});
    }

    public List<Parcel> getAllForUser(long userId) {
        List<Parcel> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, user_id, name, crop, city, area FROM parcels WHERE user_id=? ORDER BY id DESC",
                new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            list.add(new Parcel(
                    c.getLong(0),
                    c.getLong(1),
                    c.getString(2),
                    c.getInt(3),
                    c.getInt(4),
                    c.getDouble(5)
            ));
        }
        c.close();
        return list;
    }

    public List<Parcel> getAll() {
        return getAllForUser(1);
    }

    public Parcel getById(long id, long userId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, user_id, name, crop, city, area FROM parcels WHERE id=? AND user_id=?",
                new String[]{String.valueOf(id), String.valueOf(userId)});
        Parcel p = null;
        if (c.moveToFirst()) {
            p = new Parcel(
                    c.getLong(0),
                    c.getLong(1),
                    c.getString(2),
                    c.getInt(3),
                    c.getInt(4),
                    c.getDouble(5)
            );
        }
        c.close();
        return p;
    }

    public Parcel getById(long id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, user_id, name, crop, city, area FROM parcels WHERE id=?",
                new String[]{String.valueOf(id)});
        Parcel p = null;
        if (c.moveToFirst()) {
            p = new Parcel(
                    c.getLong(0),
                    c.getLong(1),
                    c.getString(2),
                    c.getInt(3),
                    c.getInt(4),
                    c.getDouble(5)
            );
        }
        c.close();
        return p;
    }
}
