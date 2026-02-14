package com.example.sierra.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sierra.data.model.User;

public class UserRepository {
    private static UserRepository instance;

    public static UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    public LiveData<User> getUserProfile() {
        MutableLiveData<User> data = new MutableLiveData<>();
        data.setValue(new User("Alex Rivera", "alex@example.com", "Pro Athlete • Member since 2022"));
        return data;
    }
}
