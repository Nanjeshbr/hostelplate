package com.hostelplate.app.vm;

import androidx.lifecycle.ViewModel;

import com.hostelplate.app.repo.PledgeRepository;

public class PledgeViewModel extends ViewModel {
    public final PledgeRepository repo = new PledgeRepository();
}
