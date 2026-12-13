package com.hostelplate.app.vm;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.hostelplate.app.model.Listing;
import com.hostelplate.app.repo.ListingRepository;

import java.util.List;

public class ListingViewModel extends ViewModel {
    public final ListingRepository repo = new ListingRepository();
    public LiveData<List<Listing>> available() { return repo.available(); }
    public LiveData<List<Listing>> mine(String messId) { return repo.mine(messId); }
    public LiveData<List<Listing>> forAdmin() { return repo.forAdmin(); }
}
