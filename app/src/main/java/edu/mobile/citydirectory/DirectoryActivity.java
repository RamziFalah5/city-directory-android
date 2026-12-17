package edu.mobile.citydirectory;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class DirectoryActivity extends Activity {
    private static final String DIRECTORY_URL = "https://jsonplaceholder.typicode.com/users";

    private final List<Person> people = new ArrayList<>();
    private RequestQueue requests;
    private DirectoryAdapter adapter;
    private EditText search;
    private TextView status;
    private TextView count;
    private ProgressBar progress;
    private Button retry;
    private boolean loaded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_directory);

        search = findViewById(R.id.search);
        status = findViewById(R.id.status);
        count = findViewById(R.id.result_count);
        progress = findViewById(R.id.progress);
        retry = findViewById(R.id.try_again);

        RecyclerView list = findViewById(R.id.directory_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DirectoryAdapter(person -> {
            Intent intent = PersonActivity.forPerson(this, person);
            startActivity(intent);
        });
        list.setAdapter(adapter);

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                if (loaded) filterResults();
            }
            @Override public void afterTextChanged(Editable text) {}
        });
        retry.setOnClickListener(view -> loadDirectory());

        requests = Volley.newRequestQueue(getApplicationContext());
        loadDirectory();
    }

    private void loadDirectory() {
        loaded = false;
        progress.setVisibility(View.VISIBLE);
        retry.setVisibility(View.GONE);
        count.setVisibility(View.GONE);
        search.setEnabled(false);
        showStatus(R.string.loading);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, DIRECTORY_URL, null,
                this::receiveDirectory, error -> showError(R.string.network_error));
        request.setTag(this);
        requests.add(request);
    }

    private void receiveDirectory(JSONArray response) {
        people.clear();
        for (int i = 0; i < response.length(); i++) {
            JSONObject entry = response.optJSONObject(i);
            if (entry != null) {
                Person person = new Person(entry);
                if (!person.name.isEmpty()) people.add(person);
            }
        }

        if (people.isEmpty() && response.length() > 0) {
            showError(R.string.invalid_response);
            return;
        }

        people.sort(Comparator.comparing(person -> person.name, String.CASE_INSENSITIVE_ORDER));
        progress.setVisibility(View.GONE);
        search.setEnabled(!people.isEmpty());
        count.setVisibility(View.VISIBLE);
        loaded = true;
        filterResults();
    }

    private void filterResults() {
        String query = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<Person> results = new ArrayList<>();
        for (Person person : people) {
            if (person.matches(query)) results.add(person);
        }
        adapter.submit(results);
        count.setText(getResources().getQuantityString(R.plurals.people_count, results.size(), results.size()));

        if (results.isEmpty()) {
            showStatus(people.isEmpty() ? R.string.empty_directory : R.string.empty_search);
        } else {
            status.setVisibility(View.GONE);
        }
    }

    private void showError(int message) {
        progress.setVisibility(View.GONE);
        showStatus(message);
        retry.setVisibility(View.VISIBLE);
    }

    private void showStatus(int message) {
        status.setText(message);
        status.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        requests.cancelAll(this);
        requests.stop();
        super.onDestroy();
    }
}
