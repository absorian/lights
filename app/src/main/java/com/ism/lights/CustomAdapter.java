package com.ism.lights;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

public class CustomAdapter extends ArrayAdapter<String> {
    private final Context context;
    private final String[] names;
    private final Boolean[] states;

    public CustomAdapter(Context context, String[] names, @Nullable Boolean[] states) {
        super(context, R.layout.layout, names);
        this.context = context;
        this.names = names;
        this.states = states;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        View rowView = inflater.inflate(R.layout.layout, parent, false);
        TextView textView = (TextView) rowView.findViewById(R.id.listlabel);
        ImageView imageView = (ImageView) rowView.findViewById(R.id.listicon);
        textView.setText(names[position]);
        if (states != null) {
            if (states[position]) {
                imageView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.colorPrimary)));
            } else
                imageView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.colorOff)));
        } else imageView.setVisibility(View.INVISIBLE);
        return rowView;
    }
}
