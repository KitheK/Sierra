package com.example.sierra;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.adapter.EventAdapter;
import com.example.sierra.data.repository.SampleEventsRepository;

public class UpcomingEventsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upcoming_events);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rv_events);
        TextView tvEmpty = findViewById(R.id.tv_empty_events);
        rv.setLayoutManager(new LinearLayoutManager(this));
        EventAdapter adapter = new EventAdapter(SampleEventsRepository.getUpcomingEvents());
        rv.setAdapter(adapter);
        boolean hasItems = !SampleEventsRepository.getUpcomingEvents().isEmpty();
        rv.setVisibility(hasItems ? View.VISIBLE : View.GONE);
        tvEmpty.setVisibility(hasItems ? View.GONE : View.VISIBLE);
    }
}
