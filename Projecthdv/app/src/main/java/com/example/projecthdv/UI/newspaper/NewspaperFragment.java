package com.example.projecthdv.UI.newspaper;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.projecthdv.Adapter.DialogOriginAdapter;
import com.example.projecthdv.Adapter.DialogTopicAdapter;
import com.example.projecthdv.Adapter.NewspaperAdapter;
import com.example.projecthdv.ApiClient.RetrofitClient;
import com.example.projecthdv.Model.Newspaper;
import com.example.projecthdv.Model.NewspaperResponse;
import com.example.projecthdv.Model.Origin;
import com.example.projecthdv.Model.OriginResponse;
import com.example.projecthdv.Model.Topic;
import com.example.projecthdv.Model.TopicResponse;
import com.example.projecthdv.R;
import com.example.projecthdv.Service.NewPaperService;
import com.example.projecthdv.Service.OriginService;
import com.example.projecthdv.Service.TopicService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewspaperFragment extends Fragment {

    private ListView listView;
    private NewspaperAdapter adapter;
    private List<Newspaper> allNewspapers = new ArrayList<>();
    private Button showSourcesButton;
    private Button showTopicButton;
    private EditText editTextSearch;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_newspaper, container, false);

        listView = view.findViewById(R.id.list_view_paper);
        adapter = new NewspaperAdapter(getActivity(), new ArrayList<>());
        listView.setAdapter(adapter);

        showSourcesButton = view.findViewById(R.id.OriginBtn);
        showSourcesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fetchDataOriginFromApi();
            }
        });

        showTopicButton = view.findViewById(R.id.TopicBtn);
        showTopicButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fetchDataTopicFromApi();
            }
        });

        fetchDataFromApi();

        EditText editTextSearch = view.findViewById(R.id.searchEditText);
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // Nothing to do here
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // Filter newspapers based on search query
                String query = charSequence.toString().toLowerCase(Locale.getDefault());
                filterNewspapersBySearchQuery(query);
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Nothing to do here
            }
        });
        return view;
    }

    private void fetchDataFromApi() {
        NewPaperService apiService = RetrofitClient.getRetrofitInstance().create(NewPaperService.class);
        Call<NewspaperResponse> call = apiService.getNewspaperResponse();

        call.enqueue(new Callback<NewspaperResponse>() {
            @Override
            public void onResponse(Call<NewspaperResponse> call, Response<NewspaperResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allNewspapers = response.body().getData().getContent();
                    adapter.addAll(allNewspapers);
                } else {
                    Toast.makeText(getActivity(), "No data available", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<NewspaperResponse> call, Throwable t) {
                Toast.makeText(getActivity(), "Failed to fetch data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterNewspapersBySearchQuery(String query) {
        List<Newspaper> filteredNewspapers = new ArrayList<>();

        for (Newspaper newspaper : allNewspapers) {
            if (newspaper.getName().toLowerCase(Locale.getDefault()).contains(query)) {
                filteredNewspapers.add(newspaper);
            }
        }

        adapter.clear();
        adapter.addAll(filteredNewspapers);
    }


    private void fetchDataOriginFromApi() {
        OriginService originService = RetrofitClient.getRetrofitInstance().create(OriginService.class);
        Call<OriginResponse> call = originService.getOrigins();

        call.enqueue(new Callback<OriginResponse>() {
            @Override
            public void onResponse(Call<OriginResponse> call, Response<OriginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    OriginResponse originResponse = response.body();
                    List<Origin> origins = originResponse.getData();
                    showOriginDialog(origins);
                } else {
                    Toast.makeText(getActivity(), "No data available", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<OriginResponse> call, Throwable t) {
                Toast.makeText(getActivity(), "Failed to fetch data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchDataTopicFromApi() {
        TopicService topicService = RetrofitClient.getRetrofitInstance().create(TopicService.class);
        Call<TopicResponse> call = topicService.getTopics();

        call.enqueue(new Callback<TopicResponse>() {
            @Override
            public void onResponse(Call<TopicResponse> call, Response<TopicResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TopicResponse topicResponse = response.body();
                    List<Topic> topics = topicResponse.getData();
                    showTopicDialog(topics);
                } else {
                    Toast.makeText(getActivity(), "No data available", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TopicResponse> call, Throwable t) {
                Toast.makeText(getActivity(), "Failed to fetch data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showOriginDialog(List<Origin> origins) {
        List<Origin> originsWithAll = new ArrayList<>(origins);

        Origin allOrigin = new Origin();
        allOrigin.setName("All");
        allOrigin.setId("all");

        originsWithAll.add(0, allOrigin);

        DialogOriginAdapter adapter = new DialogOriginAdapter(getActivity(), android.R.layout.simple_list_item_1, originsWithAll);

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Choose Origin");
        builder.setAdapter(adapter, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int position) {
                Origin selectedOrigin = originsWithAll.get(position);

                if (!selectedOrigin.getName().equals("ALl")) {
                    showSourcesButton.setText(selectedOrigin.getName());
                    filterNewspapersByOrigin(selectedOrigin.getName());
                } else {
                    showSourcesButton.setText("All");
                    filterNewspapersByOrigin("All");
                }

                Toast.makeText(getActivity(), "Selected Origin: " + selectedOrigin.getName(), Toast.LENGTH_SHORT).show();
                dialogInterface.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void showTopicDialog(List<Topic> topics) {
        List<Topic> topicsWithAll = new ArrayList<>(topics);

        Topic allTopic = new Topic();
        allTopic.setName("All");
        allTopic.setId("all");

        topicsWithAll.add(0, allTopic);

        DialogTopicAdapter adapter = new DialogTopicAdapter(getActivity(), android.R.layout.simple_list_item_1, topicsWithAll);

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Choose Topic");
        builder.setAdapter(adapter, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int position) {
                Topic selectedTopic = topicsWithAll.get(position);

                if (!selectedTopic.getId().equals("all")) {
                    showTopicButton.setText(selectedTopic.getName());
                    filterNewspapersByTopic(selectedTopic.getName());
                } else {
                    showTopicButton.setText("All");
                    filterNewspapersByTopic("All");
                }

                Toast.makeText(getActivity(), "Selected Topic: " + selectedTopic.getName(), Toast.LENGTH_SHORT).show();
                dialogInterface.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private List<Newspaper> filteredByOrigin = new ArrayList<>();
    private List<Newspaper> filteredByTopic = new ArrayList<>();

    private void filterNewspapersByOrigin(String NameOrigin) {
        filteredByOrigin.clear();
        for (Newspaper newspaper : allNewspapers) {
            if (newspaper.getOrigin().equals(NameOrigin) ||NameOrigin.equals("All")) {
                filteredByOrigin.add(newspaper);
            }
        }
        applyCombinedFilter();
    }

    private void filterNewspapersByTopic(String topicId) {
        filteredByTopic.clear();
        for (Newspaper newspaper : allNewspapers) {
            if (newspaper.getTopic().equals(topicId) || topicId.equals("All")) {
                filteredByTopic.add(newspaper);
            }
        }
        applyCombinedFilter();
    }

    private void applyCombinedFilter() {
        List<Newspaper> combinedFiltered = new ArrayList<>();

        if (!filteredByOrigin.isEmpty() && !filteredByTopic.isEmpty()) {
            combinedFiltered.addAll(filteredByOrigin);
            combinedFiltered.retainAll(filteredByTopic);
        } else if (!filteredByOrigin.isEmpty()) {
            combinedFiltered.addAll(filteredByOrigin);
        } else if (!filteredByTopic.isEmpty()) {
            combinedFiltered.addAll(filteredByTopic);
        } else {
            combinedFiltered.addAll(allNewspapers);
        }

        adapter.clear();
        for (Newspaper newspaper : combinedFiltered) {
            adapter.add(newspaper);
        }
    }

    public void filterNewspapers(String originId, String topicId) {
        filterNewspapersByOrigin(originId);
        filterNewspapersByTopic(topicId);
    }
}
