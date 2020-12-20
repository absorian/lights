package com.ism.lights;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DBHelper extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "lightsState";
    public static final String TABLE_LIGHTS = "lights";
    public static final String TABLE_IP = "ip";
    public static final String TABLE_PRESETS = "presets";

    public static final String KEY_ID = "_id";
    public static final String KEY_R = "R";
    public static final String KEY_G = "G";
    public static final String KEY_B = "B";
    public static final String KEY_BRIGHTNESS = "br";
    public static final String KEY_MODE = "md";
    public static final String KEY_STATE = "isOn";
    public static final String KEY_NAME = "name";
    private static final String CREATE_LIGHTS_TABLE = "CREATE TABLE " + TABLE_LIGHTS + "(" +
            KEY_ID + " INTEGER PRIMARY KEY," +
            KEY_R + " INTEGER," +
            KEY_G + " INTEGER," +
            KEY_B + " INTEGER," +
            KEY_BRIGHTNESS + " INTEGER," +
            KEY_MODE + " INTEGER," +
            KEY_STATE + " INTEGER," +
            KEY_NAME + " TEXT" + ");";
    private static final String CREATE_IP_TABLE = "CREATE TABLE " + TABLE_IP + "(" + KEY_ID + " INTEGER," + KEY_NAME + " TEXT" + ");";
    private static final String CREATE_PRESETS_TABLE = "CREATE TABLE " + TABLE_PRESETS + "(" + KEY_ID + " INTEGER," + KEY_R + " TEXT," + KEY_G + " TEXT," + KEY_B + " TEXT" + ");";

    public DBHelper(@Nullable Context context, @Nullable String name, int version) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_LIGHTS_TABLE);
        db.execSQL(CREATE_IP_TABLE);
        db.execSQL(CREATE_PRESETS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS DATABASE_NAME;");
        onCreate(db);
    }
    public boolean isExists(SQLiteDatabase db, String table, int id)
    {
        String query = "SELECT EXISTS( SELECT * FROM " + table + " WHERE " + KEY_ID + " = " + id + " LIMIT 1);";
        Cursor cursor = db.rawQuery(query, null);
        cursor.moveToFirst();
        int res = cursor.getInt(0);
        cursor.close();
        return (res > 0);
    }
}
