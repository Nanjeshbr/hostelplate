package com.hostelplate.app.vm;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.hostelplate.app.model.User;
import com.hostelplate.app.repo.AuthRepository;
import com.hostelplate.app.util.Callback;

public class AuthViewModel extends ViewModel {
    public final AuthRepository repo = new AuthRepository();
    public final MutableLiveData<User> profile = new MutableLiveData<>();
    public final MutableLiveData<String> error = new MutableLiveData<>();

    public void load() {
        if (!repo.isLoggedIn()) return;
        repo.profile(new Callback<User>() {
            @Override public void onSuccess(User u) { profile.setValue(u); repo.saveToken(u); }
            @Override public void onError(String m) { error.setValue(m); }
        });
    }
}
