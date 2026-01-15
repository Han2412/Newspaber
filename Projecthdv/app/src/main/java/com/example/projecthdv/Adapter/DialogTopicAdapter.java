package com.example.projecthdv.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.projecthdv.Model.Topic;

import java.util.List;

public class DialogTopicAdapter extends ArrayAdapter<Topic> {

    public DialogTopicAdapter(@NonNull Context context, int resource, @NonNull List<Topic> origins) {
        super(context, resource, origins);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Topic topic = getItem(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        }
        TextView textView = convertView.findViewById(android.R.id.text1);
        textView.setText(topic.getName());
        return convertView;
    }
}
