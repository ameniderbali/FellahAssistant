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
    private static final int DB_VERSION = 1;

    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE parcels (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "crop INTEGER NOT NULL, " +
                "city INTEGER NOT NULL, " +
                "area REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS parcels");
        onCreate(db);
    }

    public long insert(Parcel p) {
        ContentValues v = new ContentValues();
        v.put("name", p.name);
        v.put("crop", p.crop);
        v.put("city", p.city);
        v.put("area", p.area);
        return getWritableDatabase().insert("parcels", null, v);
    }

    public void delete(long id) {
        getWritableDatabase().delete("parcels", "id=?", new String[]{String.valueOf(id)});
    }

    public List<Parcel> getAll() {
        List<Parcel> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, crop, city, area FROM parcels ORDER BY id DESC", null);
        while (c.moveToNext()) {
            list.add(new Parcel(c.getLong(0), c.getString(1), c.getInt(2), c.getInt(3), c.getDouble(4)));
        }
        c.close();
        return list;
    }

    public Parcel getById(long id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, crop, city, area FROM parcels WHERE id=?",
                new String[]{String.valueOf(id)});
        Parcel p = null;
        if (c.moveToFirst()) {
            p = new Parcel(c.getLong(0), c.getString(1), c.getInt(2), c.getInt(3), c.getDouble(4));
        }
        c.close();
        return p;
    }
}
