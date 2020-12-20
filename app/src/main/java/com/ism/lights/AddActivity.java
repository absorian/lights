package com.ism.lights;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

public class AddActivity extends AppCompatActivity {

    private EditText name;
    private EditText id;
    private ImageButton delete_btn;
    private TextView name_of_activity;
    private TextView error_adding;
    private TextView type_btn;
    private ListView type_list;
    private int selected_type = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);
        name_of_activity = (TextView) findViewById(R.id.name_of_activity);
        error_adding = (TextView) findViewById(R.id.error_adding);
        name = (EditText) findViewById(R.id.name_set);
        delete_btn = (ImageButton) findViewById(R.id.delete_btn);
        delete_btn.setVisibility(View.GONE);
        error_adding.setText("");
        id = (EditText) findViewById(R.id.id_set);
        type_btn = (TextView) findViewById(R.id.type_set);
        type_list = (ListView) findViewById(R.id.type_selection);
        type_list.setVisibility(View.GONE);
        findViewById(R.id.mode_select_tint2).setVisibility(View.GONE);

        if (MainActivity.sett_mode && MainActivity.selected >= 0) {
            delete_btn.setVisibility(View.VISIBLE);
            name_of_activity.setText(getResources().getString(R.string.settings_text));
            name.setText(MainActivity.lights[MainActivity.selected].name);
            id.setText(Integer.toString(MainActivity.lights[MainActivity.selected].getId()));
            type_btn.setText(MainActivity.types[MainActivity.lights[MainActivity.selected].type]);
            selected_type = MainActivity.lights[MainActivity.selected].type;
        } else
            name_of_activity.setText(getResources().getString(R.string.create_text));
    }

    public void OnButtonClick(View v) {
        switch (v.getId()) {
            case R.id.delete_btn:
                MainActivity.DataBaseLight(this, "delete", MainActivity.lights[MainActivity.selected].getId(), null);
                this.finish();
                break;
            case R.id.back_btn_add:
                this.finish();
                break;
            case R.id.type_set:
                type_list.setVisibility(View.VISIBLE);
                findViewById(R.id.mode_select_tint2).setVisibility(View.VISIBLE);
                typesListHandle();
                break;
            case R.id.mode_select_tint2:
                type_list.setVisibility(View.GONE);
                findViewById(R.id.mode_select_tint2).setVisibility(View.GONE);
                break;
            case R.id.submit_btn:
                String error;
                if (!(name.getText().toString().equals("") || id.getText().toString().equals("") || selected_type == -1) &&
                        Integer.parseInt(id.getText().toString()) < 200) {
                    if (MainActivity.sett_mode && MainActivity.selected >= 0) {
                        MainActivity.lights[MainActivity.selected].name = name.getText().toString();
                        error = MainActivity.DataBaseLight(this, "update_fixed", MainActivity.selected, id.getText().toString() + selected_type);
                    } else
                        error = MainActivity.DataBaseLight(this, "add", Integer.parseInt(id.getText().toString()), name.getText().toString() + selected_type);
                    if (error.equalsIgnoreCase(""))
                        this.finish();
                    else Toast.makeText(this, error,
                            Toast.LENGTH_SHORT).show();
                } else Toast.makeText(this, "Please don't leave the fields empty",
                        Toast.LENGTH_SHORT).show();
                break;

        }
    }
    public void typesListHandle() {
//        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
//                R.layout.layout, R.id.listlabel, MainActivity.modes);
        type_list.setAdapter(new CustomAdapter(this, MainActivity.types, null));
        type_list.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                        selected_type = position;
                        type_btn.setText(MainActivity.types[position]);
                        type_list.setVisibility(View.GONE);
                        findViewById(R.id.mode_select_tint2).setVisibility(View.GONE);
                    }
                }
        );
    }


}