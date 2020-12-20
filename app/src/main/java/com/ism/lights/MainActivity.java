package com.ism.lights;

import android.Manifest;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.bumptech.glide.Glide;

import static android.graphics.Color.rgb;

public class MainActivity extends AppCompatActivity {
    private String[] permissions = {android.Manifest.permission.READ_EXTERNAL_STORAGE, android.Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.INTERNET};
    private static final int maxLength = 200;
    public static boolean sett_mode = false;
    public static int actualLength = 0, selected;
    public static int[] chandelierCols = {rgb(255, 169, 87), rgb(255, 196, 137),
            rgb(255, 211, 168), rgb(255, 228, 206), rgb(255, 249, 253)};
    public static String[] types = {"chinese lamp", "address leds", "rgb leds", "legacy"};
    public static String[] modes = {"off", "white", "strip rainbow fade", "rainbow train", "random burst",
            "cylon v1", "cylon v2", "police lights single", "police lights solid", "strip flicker", "pulse brightness",
            "pulse saturation", "vertical something", "cell auto..", "march random color", "march rwb color",
            "radiation symbol", "sin wave brightness", "pop left/right", "quadratic curve", "flame", "vertical rainbow",
            "pacman", "random color pop", "emergency strobe", "rgb propeller", "kitt", "matrix rain", "new rainbow loop",
            "color wipe", "cylon bounce", "fire", "new kitt", "rainbow cycle", "rainbow twinkle", "running lights",
            "sparkle", "snow sparkle", "chase", "rainbow chase", "strobe", "nice fire"};
    public static int[] modes_id = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 49};
    public static int[] presets = new int[5];
    public static int[] preset_ids = new int[5];

    public static int findByMode(int mode) {
        for (int i = 0; i < modes_id.length; i++)
            if (modes_id[i] == mode)
                return i;
        return 0;

    }

    public static EditText ip_text;
    public ListView lv;
    public ImageButton settings_btn;
    public ImageButton light_toggle;
    public int all_state; // 1 - все врублено, 2 - ни то, ни то, 3 - все отрублено
    public boolean allOn;
    public static light[] lights = new light[maxLength];
    public static String url = "";
    public static DBHelper dbHelper;

    public boolean isStoragePermissionGranted(String[] permissions) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            boolean temp = true;
            for (String permission : permissions) {
                ActivityCompat.requestPermissions(this, permissions, 1);
                if (!(checkSelfPermission(permission)
                        == PackageManager.PERMISSION_GRANTED)) {
                    temp = false;
                }
            }
            return temp;
        }
        return true;
    }

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        isStoragePermissionGranted(permissions);
        lv = (ListView) findViewById(R.id.listoflights);
        settings_btn = (ImageButton) findViewById(R.id.stngs_btn);
        light_toggle = (ImageButton) findViewById(R.id.toggle_btn);
        ip_text = (EditText) findViewById(R.id.ip_address);
        url = DataBaseIP(null);
        ip_text.setText(url);
        OnChangeCheck();
        preset_ids = new int[]{
                R.id.preset1, R.id.preset2, R.id.preset3, R.id.preset4, R.id.preset5
        };
        DataBaseLight(this, "read", 0, null);
        LightToggleHandle(null);
        if (lights[0] != null)
            listHandle();
    }

    public void LightToggleHandle(@Nullable Boolean setState) {
        if (setState == null) {
            int count = 0;
            for (int i = 0; i < actualLength; i++)
                if (lights[i].isOn) {
                    count++;
                }
            if (count == actualLength && actualLength != 0) {
                all_state = 1;
                allOn = true;
                light_toggle.setImageDrawable(getResources().getDrawable(R.mipmap.on));
            } else if (count == 0) {
                light_toggle.setImageDrawable(getResources().getDrawable(R.mipmap.off));
                all_state = 3;
                allOn = false;
            } else {
                light_toggle.setImageDrawable(getResources().getDrawable(R.mipmap.mid));
                all_state = 2;
            }
        } else {
            for (int i = 0; i < actualLength; i++) {
                lights[i].State(setState);
            }
            if (setState) {
                all_state = 1;
                light_toggle.setImageDrawable(getResources().getDrawable(R.mipmap.on));
            } else {
                light_toggle.setImageDrawable(getResources().getDrawable(R.mipmap.off));
                all_state = 3;
            }
            allOn = setState;
        }

    }

    public void onStop() {
        super.onStop();
        for (int i = 0; i < actualLength; i++)
            DataBaseLight(this, "update", i, null);
        DataBaseIP(url);
    }

    public void onResume() {
        super.onResume();
        //setContentView(R.layout.activity_main);
        LightToggleHandle(null);
        listHandle();
    }

    private void OnChangeCheck() {
        ip_text.setOnKeyListener(new View.OnKeyListener() {
                                     public boolean onKey(View v, int keyCode, KeyEvent event) {
                                         if (event.getAction() == KeyEvent.ACTION_DOWN &&
                                                 (keyCode == KeyEvent.KEYCODE_ENTER)) {
                                             url = ip_text.getText().toString();
                                             return true;
                                         }
                                         return false;
                                     }
                                 }
        );
    }

    public void listHandle() {
        String[] listOfNames = new String[actualLength];
        Boolean[] listOfStates = new Boolean[actualLength];
        for (int i = 0; i < actualLength; i++) listOfNames[i] = lights[i].name;
        for (int i = 0; i < actualLength; i++) {
            listOfStates[i] = lights[i].isOn;
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                R.layout.layout, R.id.listlabel, listOfNames);
        lv.setAdapter(new CustomAdapter(this, listOfNames, listOfStates));

        lv.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                        selected = position;
                        Intent intent;
                        if (!sett_mode)
                            intent = new Intent(MainActivity.this, EditConfigActivity.class);
                        else
                            intent = new Intent(MainActivity.this, AddActivity.class);
                        startActivity(intent);
//                        String item;
//                        item = (String)lv.getItemAtPosition(position);
//                        Toast.makeText(MainActivity.this, item + " выбран",
//                                Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    public void OnButtonClick(View v) {
        selected = -1; // add && sett_mode  fix
        switch (v.getId()) {
            case R.id.setup_btn:
                Intent intent = new Intent(MainActivity.this, AddActivity.class);
                startActivity(intent);
                break;
            case R.id.stngs_btn:
                if (!sett_mode) {
                    Glide.with(this)
                            .load(getResources().getDrawable(R.mipmap.stngs1))
                            .into(settings_btn);
                    sett_mode = true;
                } else {
                    Glide.with(this)
                            .load(getResources().getDrawable(R.mipmap.stngs))
                            .into(settings_btn);
                    sett_mode = false;
                }
                listHandle();
                break;
            case R.id.toggle_btn:
                LightToggleHandle(!allOn);
                listHandle();
                break;
        }
    }

    private String DataBaseIP(@Nullable String ip) {
        dbHelper = new DBHelper(this, "lights", 1);
        Cursor cur;
        SQLiteDatabase db;
        if (ip != null) {
            ContentValues contentValues = new ContentValues();
            db = dbHelper.getWritableDatabase();
            contentValues.put(DBHelper.KEY_ID, "0");
            contentValues.put(DBHelper.KEY_NAME, ip);
            if (dbHelper.isExists(db, DBHelper.TABLE_IP, 0))
                db.update(DBHelper.TABLE_IP, contentValues, DBHelper.KEY_ID + "= ?", new String[]{"0"});
            else
                db.insert(DBHelper.TABLE_IP, null, contentValues);
            return ip;
        }
        db = dbHelper.getReadableDatabase();
        cur = db.query(DBHelper.TABLE_IP, null, null, null, null, null, null);

        if (cur.moveToFirst()) {
            int ipIndex = cur.getColumnIndex(DBHelper.KEY_NAME);
            do {
                Log.d("mLog", "ID = " + cur.getInt(ipIndex));
                return cur.getString(ipIndex);
            } while (cur.moveToNext());
        } else
            Log.d("mLog", "0 rows");
        cur.close();
        return "";
    }

    public static String DataBaseLight(Context cntx, String action, int id, @Nullable String name) {
        dbHelper = new DBHelper(cntx, "lights", 1);
        ContentValues contentValues = new ContentValues();
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        switch (action) {
            case "add":
                if (dbHelper.isExists(db, DBHelper.TABLE_LIGHTS, id))
                    return "This ID already exists.";
                contentValues.put(DBHelper.KEY_NAME, name);
                contentValues.put(DBHelper.KEY_ID, Integer.toString(id));
                db.insert(DBHelper.TABLE_LIGHTS, null, contentValues);
                assert name != null;
                lights[actualLength] = new light(id, name.substring(0, name.length() - 1), Integer.parseInt(name.substring(name.length() - 1)));
                actualLength++;
                break;
            case "update":
                contentValues.put(DBHelper.KEY_NAME, lights[id].name + lights[id].type);
                contentValues.put(DBHelper.KEY_ID, lights[id].getId());
                contentValues.put(DBHelper.KEY_BRIGHTNESS, lights[id].brightness);
                contentValues.put(DBHelper.KEY_R, lights[id].R);
                contentValues.put(DBHelper.KEY_G, lights[id].G);
                contentValues.put(DBHelper.KEY_B, lights[id].B);
                contentValues.put(DBHelper.KEY_MODE, lights[id].mode);
                contentValues.put(DBHelper.KEY_STATE, lights[id].isOn);
                db.update(DBHelper.TABLE_LIGHTS, contentValues, DBHelper.KEY_ID + "= " + lights[id].getId(), null);
                break;
            case "update_fixed":
                int future_id = Integer.parseInt(name.substring(0, name.length() - 1));
                if (dbHelper.isExists(db, DBHelper.TABLE_LIGHTS, future_id) && future_id != lights[id].getId())
                    return "This ID already exists.";
                contentValues.put(DBHelper.KEY_ID, future_id);
                contentValues.put(DBHelper.KEY_NAME, lights[id].name + name.substring(name.length() - 1));
                contentValues.put(DBHelper.KEY_BRIGHTNESS, lights[id].brightness);
                contentValues.put(DBHelper.KEY_R, lights[id].R);
                contentValues.put(DBHelper.KEY_G, lights[id].G);
                contentValues.put(DBHelper.KEY_B, lights[id].B);
                contentValues.put(DBHelper.KEY_MODE, lights[id].mode);
                contentValues.put(DBHelper.KEY_STATE, lights[id].isOn);
                db.update(DBHelper.TABLE_LIGHTS, contentValues, DBHelper.KEY_ID + "= " + lights[id].getId(), null);
                lights[id].id = future_id;
                lights[id].type = Integer.parseInt(name.substring(name.length() - 1));
                break;
            case "delete":
                db.delete(DBHelper.TABLE_LIGHTS, DBHelper.KEY_ID + "=" + id, null);
                DataBaseLight(cntx, "read", 0, null);
                break;
            case "read":
                db = dbHelper.getReadableDatabase();
                Cursor cur = db.query(DBHelper.TABLE_LIGHTS, null, null, null, null, null, null);
                actualLength = 0;
                if (cur.moveToFirst()) {
                    int nameIndex = cur.getColumnIndex(DBHelper.KEY_NAME);
                    int idIndex = cur.getColumnIndex(DBHelper.KEY_ID);
                    int brIndex = cur.getColumnIndex(DBHelper.KEY_BRIGHTNESS);
                    int rIndex = cur.getColumnIndex(DBHelper.KEY_R);
                    int gIndex = cur.getColumnIndex(DBHelper.KEY_G);
                    int bIndex = cur.getColumnIndex(DBHelper.KEY_B);
                    int modeIndex = cur.getColumnIndex(DBHelper.KEY_MODE);
                    int stateIndex = cur.getColumnIndex(DBHelper.KEY_STATE);
                    do {
                        Log.d("mLog", "ID = " + cur.getInt(idIndex));
                        lights[actualLength] = new light(cur.getInt(idIndex), cur.getString(nameIndex).substring(0, cur.getString(nameIndex).length() - 1),
                                Integer.parseInt(cur.getString(nameIndex).substring(cur.getString(nameIndex).length() - 1)));
                        lights[actualLength].brightness = cur.getInt(brIndex);
                        lights[actualLength].R = cur.getInt(rIndex);
                        lights[actualLength].G = cur.getInt(gIndex);
                        lights[actualLength].B = cur.getInt(bIndex);
                        lights[actualLength].mode = cur.getInt(modeIndex);
                        lights[actualLength].isOn = (cur.getInt(stateIndex) > 0);
                        actualLength++;
                    } while (cur.moveToNext());
                } else
                    Log.d("mLog", "0 rows");
                cur.close();
                break;
        }
        return "";
    }

    public static void DataBasePresets(@Nullable Integer id, int color, Context context) {
        dbHelper = new DBHelper(context, "lights", 1);
        Cursor cur;
        SQLiteDatabase db;
        if (id != null) {
            ContentValues contentValues = new ContentValues();
            db = dbHelper.getWritableDatabase();
            contentValues.put(DBHelper.KEY_ID, id);
            int r = (color >> 16) & 0xff;
            int g = (color >> 8) & 0xff;
            int b = (color) & 0xff;
            contentValues.put(DBHelper.KEY_R, r);
            contentValues.put(DBHelper.KEY_G, g);
            contentValues.put(DBHelper.KEY_B, b);
            if (dbHelper.isExists(db, DBHelper.TABLE_PRESETS, id))
                db.update(DBHelper.TABLE_PRESETS, contentValues, DBHelper.KEY_ID + " = " + id, null);
            else
                db.insert(DBHelper.TABLE_PRESETS, null, contentValues);
            return;
        }
        db = dbHelper.getReadableDatabase();
        cur = db.query(DBHelper.TABLE_PRESETS, null, null, null, null, null, null);

        if (cur.moveToFirst()) {
            int idIndex = cur.getColumnIndex(DBHelper.KEY_ID);
            int rIndex = cur.getColumnIndex(DBHelper.KEY_R);
            int gIndex = cur.getColumnIndex(DBHelper.KEY_G);
            int bIndex = cur.getColumnIndex(DBHelper.KEY_B);
            do {
                Log.d("mLog", "ID = " + cur.getInt(idIndex));
                presets[cur.getInt(idIndex)] = rgb(Integer.parseInt(cur.getString(rIndex)), Integer.parseInt(cur.getString(gIndex)), Integer.parseInt(cur.getString(bIndex)));
            } while (cur.moveToNext());
        } else
            Log.d("mLog", "0 rows");
        cur.close();
    }

}