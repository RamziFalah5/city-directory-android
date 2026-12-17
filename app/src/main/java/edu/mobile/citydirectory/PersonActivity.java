package edu.mobile.citydirectory;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class PersonActivity extends Activity {
    private static final String NAME = "person_name";
    private static final String USERNAME = "person_username";
    private static final String CONTACT = "person_contact";
    private static final String LOCATION = "person_location";
    private static final String WORK = "person_work";

    static Intent forPerson(Context context, Person person) {
        return new Intent(context, PersonActivity.class)
                .putExtra(NAME, person.name)
                .putExtra(USERNAME, person.username)
                .putExtra(CONTACT, joinLines(person.email, person.phone, person.website))
                .putExtra(LOCATION, joinLines(
                        person.street, person.suite, joinWords(person.city, person.postcode),
                        joinWords(person.latitude, person.longitude)))
                .putExtra(WORK, joinLines(person.company, person.catchPhrase, person.business));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_person);

        findViewById(R.id.back).setOnClickListener(view -> finish());
        display(R.id.person_name, getIntent().getStringExtra(NAME));
        String username = getIntent().getStringExtra(USERNAME);
        display(R.id.person_handle, username == null || username.isEmpty()
                ? "" : getString(R.string.handle, username));
        display(R.id.person_contact, getIntent().getStringExtra(CONTACT));
        display(R.id.person_location, getIntent().getStringExtra(LOCATION));
        display(R.id.person_work, getIntent().getStringExtra(WORK));
    }

    private void display(int viewId, String value) {
        TextView view = findViewById(viewId);
        view.setText(value == null || value.isEmpty() ? getString(R.string.unavailable) : value);
    }

    private static String joinLines(String... values) {
        return join("\n", values);
    }

    private static String joinWords(String... values) {
        return join("  ", values);
    }

    private static String join(String separator, String... values) {
        List<String> lines = new ArrayList<>();
        for (String value : values) {
            if (!value.isEmpty()) lines.add(value);
        }
        return String.join(separator, lines);
    }
}
