package com.example.projecthdv.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.projecthdv.Model.Origin;

import java.util.List;

public class DialogOriginAdapter extends ArrayAdapter<Origin> {
    public DialogOriginAdapter(@NonNull Context context, int resource, @NonNull List<Origin> origins) {
        super(context, resource, origins);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Origin origin = getItem(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        }
        TextView textView = convertView.findViewById(android.R.id.text1);
        textView.setText(origin.getName());
        return convertView;
    }
}
