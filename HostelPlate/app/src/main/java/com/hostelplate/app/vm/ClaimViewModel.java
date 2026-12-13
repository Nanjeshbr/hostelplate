package com.hostelplate.app.vm;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.hostelplate.app.model.Claim;
import com.hostelplate.app.repo.ClaimRepository;

import java.util.List;

public class ClaimViewModel extends ViewModel {
    public final ClaimRepository repo = new ClaimRepository();
    public LiveData<List<Claim>> forMess(String id) { return repo.forMess(id); }
    public LiveData<List<Claim>> forNgo(String id) { return repo.forNgo(id); }
}
