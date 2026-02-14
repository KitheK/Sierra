package com.example.sierra.ui.create;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.sierra.R;
import com.example.sierra.viewmodel.CreateRouteViewModel;

public class CreateRouteFragment extends Fragment {
    private CreateRouteViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(CreateRouteViewModel.class);
        return inflater.inflate(R.layout.activity_create_route, container, false);
    }
}
