package com.example.sierra;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.adapter.GroupAdapter;
import com.example.sierra.data.entity.GroupEntity;
import com.example.sierra.data.repository.GroupRepository;
import com.example.sierra.model.Group;

import java.util.ArrayList;
import java.util.List;

public class AllGroupsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_groups);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        RecyclerView recyclerView = findViewById(R.id.rv_all_groups);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setNestedScrollingEnabled(false);

        GroupAdapter adapter = new GroupAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        GroupRepository repository = new GroupRepository(getApplication());
        repository.getAll().observe(this, groups -> {
            List<Group> uiItems = new ArrayList<>();
            if (groups != null) {
                for (GroupEntity entity : groups) {
                    uiItems.add(new Group(entity.name + " (" + entity.memberCount + ")", entity.memberCount, R.drawable.ic_people));
                }
            }
            adapter.submitList(uiItems);
        });
    }
}
