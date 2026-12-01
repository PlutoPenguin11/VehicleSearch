package com.example.vehiclesearch.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.vehiclesearch.data.VehicleRepository;
import com.example.vehiclesearch.model.Vehicle;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class VehicleViewModel extends ViewModel {
    private final VehicleRepository repository;
    private final MutableLiveData<List<Vehicle>> vehicles =
            new MutableLiveData<>();
    private final MutableLiveData<String> status =
            new MutableLiveData<>("Enter a make and tap Search");
    private final AtomicInteger latestRequestId = new AtomicInteger(0);

    public VehicleViewModel(VehicleRepository repository) {
        this.repository = repository;
    }
    public LiveData<List<Vehicle>> getVehicles() {
        return vehicles;
    }
    public LiveData<String> getStatus() {
        return status;
    }
    public void searchVehicles(String make) {
        final int requestId = latestRequestId.incrementAndGet();
        status.setValue("Searching for " + make + "...");
        repository.searchAsync(make,
                new VehicleRepository.SearchCallback() {
                    @Override
                    public void onSuccess(List<Vehicle> result) {
                        if (requestId != latestRequestId.get()) {
                            Log.d("VehicleSearch", "Ignore stale result: " + make);
                            return;
                        }
                        vehicles.setValue(result);
                        status.setValue(make + ": " +
                                result.size() + " vehicle(s) found");
                    }
                    @Override
                    public void onError(String message) {
                        if (requestId != latestRequestId.get()) {
                            return;
                        }
                        status.setValue(message);
                    }
                });
    }
    @Override
    protected void onCleared() {
        repository.shutdown();
    }
}

