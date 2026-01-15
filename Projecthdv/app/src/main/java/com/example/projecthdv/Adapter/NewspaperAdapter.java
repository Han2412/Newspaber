package com.example.projecthdv.Adapter;

import static com.example.projecthdv.Constant.IMAGE;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.projecthdv.Model.Newspaper;
import com.example.projecthdv.Model.Paragraph;
import com.example.projecthdv.R;
import com.example.projecthdv.UI.DetailPaperActivity;
import com.google.gson.Gson;
import com.squareup.picasso.Picasso;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class NewspaperAdapter extends ArrayAdapter<Newspaper> {

    public NewspaperAdapter(Context context, List<Newspaper> newspapers) {
        super(context, 0, newspapers);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View listItemView = convertView;
        if (listItemView == null) {
            listItemView = LayoutInflater.from(getContext()).inflate(
                    R.layout.item_paper, parent, false);
        }

        Newspaper currentNewspaper = getItem(position);

        TextView titleTextView = listItemView.findViewById(R.id.textTitle);
        titleTextView.setText(currentNewspaper.getName());

        ImageView ImageView = listItemView.findViewById(R.id.imageView);


        List<Paragraph> paragraphs = currentNewspaper.getParagraphs();

        if (paragraphs != null && !paragraphs.isEmpty()) {
            for (Paragraph paragraph : paragraphs) {
                String thumbnailUrl = paragraph.getThumbnail();
                if (thumbnailUrl != null && !thumbnailUrl.isEmpty()) {
                    Picasso.get().load(IMAGE + thumbnailUrl).into(ImageView);
                    // Thêm break nếu bạn chỉ muốn load ảnh từ đoạn văn bản đầu tiên có thumbnail
                    break;
                }
            }
        }


        TextView originTextView = listItemView.findViewById(R.id.text_origin);
        originTextView .setText(currentNewspaper.getOrigin());

//        TextView datetimeTextView = listItemView.findViewById(R.id.text_date);
//        datetimeTextView.setText(currentNewspaper.getDatetime());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd' 'HH:mm:ss");



            // Giả sử currentNewspaper.getDatetime() trả về một chuỗi ngày giờ
            String datetimeString = currentNewspaper.getDatetime();
            OffsetDateTime dateTime = OffsetDateTime.parse(datetimeString);

            // Định dạng lại chuỗi ngày giờ thành định dạng mong muốn
            String formattedDateTime = dateTime.format(formatter);

            // Hiển thị chuỗi định dạng trong TextView
           TextView datetimeTextView = listItemView.findViewById(R.id.text_date);
            datetimeTextView.setText(formattedDateTime);
        //Thêm các TextView khác tùy ý

        Button selectButton = listItemView.findViewById(R.id.btnSelect);
        selectButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Chuyển đối tượng Newspaper thành chuỗi JSON
                String newspaperJson = new Gson().toJson(currentNewspaper);

                Intent intent = new Intent(getContext(), DetailPaperActivity.class);
                intent.putExtra("newspaperJson", newspaperJson);
                getContext().startActivity(intent);
            }
        });



        return listItemView;
    }
}
