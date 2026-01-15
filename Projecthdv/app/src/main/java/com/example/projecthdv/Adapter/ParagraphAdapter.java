package com.example.projecthdv.Adapter;

import static com.example.projecthdv.Constant.IMAGE;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.projecthdv.Model.Paragraph;
import com.example.projecthdv.R;
import com.squareup.picasso.Picasso;

import java.util.List;

public class ParagraphAdapter extends ArrayAdapter<Paragraph> {

    public ParagraphAdapter(Context context, List<Paragraph> paragraphs) {
        super(context, 0, paragraphs);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View listItemView = convertView;

        if (listItemView == null) {
            listItemView = LayoutInflater.from(getContext()).inflate(
                    R.layout.item_detail_paper, parent, false);
        }

        Paragraph currentParagraph = getItem(position);

        TextView contentTextView= listItemView.findViewById(R.id.text_detail_paper);
        contentTextView.setText(currentParagraph.getContent());

        ImageView thumbnailImageView = listItemView.findViewById(R.id.imageView2);


        String thumbnailUrl = currentParagraph.getThumbnail();
        if (thumbnailUrl != null && !thumbnailUrl.isEmpty()) {
            thumbnailImageView.setVisibility(View.VISIBLE);
            Picasso.get().load(IMAGE + thumbnailUrl)
                    .into(thumbnailImageView);
        } else {
            thumbnailImageView.setVisibility(View.GONE); // Hide the ImageView if no thumbnail
        }


        return listItemView;

    }

}
