package com.example.sierra.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import com.example.sierra.data.model.User;
import com.example.sierra.data.repository.UserRepository;

public class ProfileViewModel extends ViewModel {
    private LiveData<User> userProfile;
    private UserRepository repository;

    public ProfileViewModel() {
        repository = UserRepository.getInstance();
        userProfile = repository.getUserProfile();
    }

    public LiveData<User> getUserProfile() {
        return userProfile;
    }
}
