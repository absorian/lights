package com.ism.lights;

import android.content.ContentValues;
import android.content.Context;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;

import static android.graphics.Color.rgb;
import static com.ism.lights.MainActivity.DataBaseLight;
import static com.ism.lights.MainActivity.dbHelper;
import static com.ism.lights.MainActivity.lights;
import static com.ism.lights.MainActivity.preset_ids;
import static com.ism.lights.MainActivity.presets;
import static com.ism.lights.MainActivity.selected;
import static com.ism.lights.MainActivity.sett_mode;

public class EditConfigActivity extends AppCompatActivity {

    private TextView nameOnTop;
    private View mode_tint;
    private ListView mode_list;
    private ImageButton light_toggle;
    private Switch mdSwitch;
    private SeekBar brBar;
    private TextView mdselect;
    private TextView rText;
    private TextView gText;
    private TextView bText;
    private SeekBar rBar;
    private SeekBar gBar;
    private SeekBar bBar;
    private ImageView colorView;
    private light temporary;
    private int lastSelectedMode;
    private boolean[] isSett;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_config);
        if (MainActivity.url.equals(""))
            Toast.makeText(this, "Warning: wrong IP address",
                    Toast.LENGTH_SHORT).show();
        temporary = new light(selected, lights[selected].name, lights[selected].type);
        //temporary = MainActivity.lights[MainActivity.selected];
        temporary.brightness = lights[selected].brightness;
        temporary.R = lights[selected].R;
        temporary.G = lights[selected].G;
        temporary.B = lights[selected].B;
        temporary.mode = lights[selected].mode;
        temporary.isOn = lights[selected].isOn;


        light_toggle = (ImageButton) findViewById(R.id.toggle_single_btn);
        nameOnTop = (TextView) findViewById(R.id.lightName);
        brBar = (SeekBar) findViewById(R.id.brBar);
        mdselect = (TextView) findViewById(R.id.md_text);
        mode_tint = (View) findViewById(R.id.mode_select_tint);
        mode_list = (ListView) findViewById(R.id.mode_selection);
        rBar = (SeekBar) findViewById(R.id.rBar);
        gBar = (SeekBar) findViewById(R.id.gBar);
        bBar = (SeekBar) findViewById(R.id.bBar);
        colorView = (ImageView) findViewById(R.id.colorView);
        mdSwitch = (Switch) findViewById(R.id.md_switch);
        rText = (TextView) findViewById(R.id.r_text);
        gText = (TextView) findViewById(R.id.g_text);
        bText = (TextView) findViewById(R.id.b_text);

        switch (temporary.type) {
            case 0:
                rText.setText(getResources().getString(R.string.temperature_text));
                rBar.setMax(4);
                brBar.setMax(4);
                mdSwitch.setChecked(false);
                switchHandle(false);
                rBar.setProgressTintList(ColorStateList.valueOf(getResources().getColor(R.color.colorPrimary)));
                for (int i = 0; i < 5; i++)
                    findViewById(preset_ids[i]).setVisibility(View.GONE);
                mdSwitch.setVisibility(View.GONE);
                gBar.setVisibility(View.GONE);
                bBar.setVisibility(View.GONE);
                gText.setVisibility(View.GONE);
                bText.setVisibility(View.GONE);
                findViewById(R.id.presets_text).setVisibility(View.GONE);
                findViewById(R.id.mode_counter).setVisibility(View.GONE);
                findViewById(R.id.mode_text).setVisibility(View.GONE);
                findViewById(R.id.mode_selection_btn).setVisibility(View.GONE);
                break;
            case 2:
                mdSwitch.setChecked(false);
                switchHandle(false);
                mdSwitch.setVisibility(View.GONE);
                findViewById(R.id.mode_counter).setVisibility(View.GONE);
                findViewById(R.id.mode_text).setVisibility(View.GONE);
                findViewById(R.id.mode_selection_btn).setVisibility(View.GONE);
                break;
            case 3:
                for (int i = 0; i < 5; i++)
                    findViewById(preset_ids[i]).setVisibility(View.GONE);
                mdSwitch.setVisibility(View.GONE);
                colorView.setVisibility(View.GONE);
                rBar.setVisibility(View.GONE);
                gBar.setVisibility(View.GONE);
                bBar.setVisibility(View.GONE);
                brBar.setVisibility(View.GONE);
                rText.setVisibility(View.GONE);
                gText.setVisibility(View.GONE);
                bText.setVisibility(View.GONE);
                findViewById(R.id.presets_text).setVisibility(View.GONE);
                findViewById(R.id.brightness_text).setVisibility(View.GONE);
                findViewById(R.id.set_btn).setVisibility(View.GONE);
                findViewById(R.id.mode_counter).setVisibility(View.GONE);
                findViewById(R.id.mode_text).setVisibility(View.GONE);
                findViewById(R.id.mode_selection_btn).setVisibility(View.GONE);
                break;

        }
        mode_tint.setVisibility(View.GONE);
        mode_list.setVisibility(View.GONE);
        lastSelectedMode = temporary.mode;
        if (temporary.mode != 47)
            mdselect.setText(MainActivity.modes[MainActivity.findByMode(temporary.mode)]);
        else
            mdselect.setText("custom color");
        toggleLight();
        rBar.setProgress(temporary.R);
        gBar.setProgress(temporary.G);
        bBar.setProgress(temporary.B);
        changeCol(temporary.mode == 47);

        MainActivity.DataBasePresets(null, 0, this);
        isSett = new boolean[]{false, false, false, false, false};
        for (int i = 0; i < 5; i++)
            if (presets[i] != 0)
                findViewById(MainActivity.preset_ids[i]).setBackgroundTintList(ColorStateList.valueOf(presets[i]));
            else
                findViewById(MainActivity.preset_ids[i]).setBackgroundTintList(null);
        //mdBar.setProgress(temporary.mode);
        brBar.setProgress(temporary.brightness);
        nameOnTop.setText(temporary.name);
        mdSwitch.setChecked(!(temporary.mode == 47));
        switchHandle(mdSwitch.isChecked());

        OnChangeCheck();
    }

    public void onStop() {
        super.onStop();
        DataBaseLight(this, "update", selected, null);
    }

    public void switchHandle(boolean state) {
        if (!state) {
            lastSelectedMode = temporary.mode;
            temporary.mode = 47;
            mdselect.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(EditConfigActivity.this, R.color.colorOff)));
            //mdBar.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(EditConfigActivity.this, R.color.colorOff)));
        } else {
            temporary.mode = lastSelectedMode;
            mdselect.setBackgroundTintList(null);
            //mdBar.setProgressTintList(null);
            changeCol(false);
        }
    }


    private void OnChangeCheck() {
        mdSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (!isChecked) {
                    switchHandle(false);
                } else {
                    switchHandle(true);
                }
            }
        });
        brBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                temporary.brightness = seekBar.getProgress();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        rBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                temporary.R = progress;
                changeCol(true);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
        gBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                temporary.G = progress;
                changeCol(true);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
        bBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                temporary.B = progress;
                changeCol(true);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
        for (int i = 0; i < 5; i++) {
            final int finalI = i;
            findViewById(MainActivity.preset_ids[i]).setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    //v.setBackgroundTintList(ColorStateList.valueOf(rgb(255, 0, 0)));
                    Glide.with(EditConfigActivity.this)
                            .load(getResources().getDrawable(R.mipmap.stngs1))
                            .into((ImageView) v);
                    isSett[finalI] = true;
                    return false;
                }
            });
        }
    }

    public void OnButtonClick(View v) {
        switch (v.getId()) {
            case R.id.mode_select_tint:
                mode_list.setVisibility(View.GONE);
                colorView.setVisibility(View.VISIBLE);
                mode_tint.setVisibility(View.GONE);
                break;
            case R.id.md_text:
                if (mdSwitch.isChecked()) {
                    mode_tint.setVisibility(View.VISIBLE);
                    mode_list.setVisibility(View.VISIBLE);
                    colorView.setVisibility(View.INVISIBLE);
                    modesListHandle();
                }
                break;
            case R.id.back_btn:
                temporary = null;
                this.finish();
                break;
            case R.id.toggle_single_btn:
                if (temporary.type == 3) { // legacy
                    if (!lights[selected].State(null))
                        lights[selected].setRGB(1, 1, 1, 1); // On
                    else
                        lights[selected].setRGB(0, 0, 0, 0); // Off
                }
                else lights[selected].State(!lights[selected].State(null));
                toggleLight();
                break;
            case R.id.set_btn:
                if (mdSwitch.isChecked())
                    lights[selected].setMode(temporary.mode, temporary.brightness);
                else {
                    lights[selected].setRGB(temporary.R, temporary.G, temporary.B, temporary.brightness);
                    //mdselect.setText("RGB mode");
                }
                changeCol(!mdSwitch.isChecked());
                toggleLight();
                //MainActivity.DataBaseLight(this, "update", MainActivity.lights[MainActivity.selected].getId(), null);
                break;
            default:
                ImageView selected = (ImageView) findViewById(v.getId());
                int current_id = 0;
                for (int i = 0; i < 5; i++)
                    if (MainActivity.preset_ids[i] == v.getId())
                        current_id = i;
                if (!isSett[current_id]) {
                    int preset_color;
                    if (selected.getBackgroundTintList() != null)
                        preset_color = selected.getBackgroundTintList().getDefaultColor();
                    else preset_color = getColor(R.color.colorPrimary);
                    int R = (preset_color >> 16) & 0xff;
                    int G = (preset_color >> 8) & 0xff;
                    int B = (preset_color) & 0xff;
                    rBar.setProgress(R);
                    gBar.setProgress(G);
                    bBar.setProgress(B);
                    colorView.setBackgroundTintList(ColorStateList.valueOf(preset_color));
                    break;
                } else {
                    MainActivity.DataBasePresets(current_id, rgb(rBar.getProgress(), gBar.getProgress(), bBar.getProgress()), this);
                    selected.setBackgroundTintList(ColorStateList.valueOf(rgb(rBar.getProgress(), gBar.getProgress(), bBar.getProgress())));
                    Glide.with(this)
                            .load((Bitmap) null)
                            .into(selected);
                    isSett[current_id] = false;
                    //MainActivity.presets[current_id] = rgb(rBar.getProgress(), gBar.getProgress(), bBar.getProgress());
                }
        }
    }


    public void modesListHandle() {
//        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
//                R.layout.layout, R.id.listlabel, MainActivity.modes);
        mode_list.setAdapter(new CustomAdapter(this, MainActivity.modes, null));
        mode_list.setSelection(temporary.mode);
        mode_list.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                        temporary.mode = MainActivity.modes_id[position];
                        mdselect.setText(MainActivity.modes[position]);
                        mode_list.setVisibility(View.GONE);
                        colorView.setVisibility(View.VISIBLE);
                        mode_tint.setVisibility(View.GONE);
                    }
                }
        );
    }

    private void changeCol(boolean t) {
        if (t) {
            colorView.setBackground(getDrawable(R.drawable.button_gradient));
            if (temporary.type != 0)
                colorView.setBackgroundTintList(ColorStateList.valueOf(rgb(temporary.R, temporary.G, temporary.B)));
            else {
                colorView.setBackgroundTintList(ColorStateList.valueOf(MainActivity.chandelierCols[temporary.R]));
            }
        } else {
            colorView.setBackground(getDrawable(R.drawable.noimageres));
            colorView.setBackgroundTintList(null);
        }
    }

    public void toggleLight() {
        if (lights[selected].State(null))
            light_toggle.setImageResource(R.mipmap.on);
        else
            light_toggle.setImageResource(R.mipmap.off);
    }
}