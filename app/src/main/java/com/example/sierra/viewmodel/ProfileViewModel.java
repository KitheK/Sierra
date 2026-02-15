package com.example.sierra.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.sierra.data.model.User;
import com.example.sierra.data.repository.UserRepository;

public class ProfileViewModel extends AndroidViewModel {
    private LiveData<User> userProfile;
    private UserRepository repository;

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        repository = UserRepository.getInstance();
        userProfile = repository.getUserProfile();
    }

    public LiveData<User> getUserProfile() {
        return userProfile;
    }
}
