package edu.mobile.citydirectory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

final class DirectoryAdapter extends RecyclerView.Adapter<DirectoryAdapter.PersonRow> {
    interface OnPersonSelected {
        void select(Person person);
    }

    private final OnPersonSelected listener;
    private final List<Person> results = new ArrayList<>();

    DirectoryAdapter(OnPersonSelected listener) {
        this.listener = listener;
    }

    void submit(List<Person> people) {
        results.clear();
        results.addAll(people);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PersonRow onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext()).inflate(R.layout.directory_row, parent, false);
        return new PersonRow(row);
    }

    @Override
    public void onBindViewHolder(@NonNull PersonRow holder, int position) {
        Person person = results.get(position);
        holder.name.setText(person.name);
        holder.company.setText(person.company);
        holder.city.setText(person.city);
        holder.company.setVisibility(person.company.isEmpty() ? View.GONE : View.VISIBLE);
        holder.city.setVisibility(person.city.isEmpty() ? View.GONE : View.VISIBLE);
        holder.itemView.setOnClickListener(view -> listener.select(person));
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    static final class PersonRow extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView company;
        final TextView city;

        PersonRow(View row) {
            super(row);
            name = row.findViewById(R.id.row_name);
            company = row.findViewById(R.id.row_company);
            city = row.findViewById(R.id.row_city);
        }
    }
}
