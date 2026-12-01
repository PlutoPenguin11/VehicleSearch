package com.example.vehiclesearch.data;

import android.os.Handler;
import android.os.Looper;

import com.example.vehiclesearch.model.Vehicle;
import com.example.vehiclesearch.viewmodel.VehicleViewModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VehicleRepository {
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<Vehicle> vehicles = Arrays.asList(
            new Vehicle("Toyota", "Camry", 2024),
            new Vehicle("Toyota", "Corolla", 2023),
            new Vehicle("Toyota", "Highlander", 2021),
            new Vehicle("Toyota", "Prius", 2017),
            new Vehicle("Noble", "M400", 2008),
            new Vehicle("Noble", "M600", 2010),
            new Vehicle("Honda", "Accord", 2020),
            new Vehicle("Honda", "CR-V", 2023),
            new Vehicle("Ford", "F-150", 2022),
            new Vehicle("Ford", "Focus", 2012),
            new Vehicle("Chevrolet", "Malibu", 2018),
            new Vehicle("Chevrolet", "Camaro", 1969),
            new Vehicle("Tesla", "Model S", 2020),
            new Vehicle("Tesla", "Model X", 2019),
            new Vehicle("Porsche", "Cayenne", 2011),
            new Vehicle("Porsche", "Boxster", 1999),
            new Vehicle("Hudson", "Hornet", 1953),
            new Vehicle("Hudson", "Commodore", 1949),
            new Vehicle("Hudson", "Wasp", 1952)
    );

    public void searchAsync(String query, SearchCallback callback) {
        executor.execute(() -> {
            try {
                long delay = "Toyota".equalsIgnoreCase(query.trim()) ? 5000 : 700;
                Thread.sleep(delay);
                List<Vehicle> result = searchByMake(query);
                mainHandler.post(() ->  callback.onSuccess(result));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                mainHandler.post(() -> callback.onError("Search interrupted"));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Search failed"));
            }
        });
    }

    public List<Vehicle> searchByMake(String query) {
        String search = query == null ? "" :
                query.trim().toLowerCase(Locale.ROOT);
        List<Vehicle> matches = new ArrayList<>();
        for (Vehicle vehicle : vehicles) {
            if (search.isEmpty() ||
                vehicle.getMake().toLowerCase(Locale.ROOT)
                        .contains(search)) {
                matches.add(vehicle);
            }
        }
        return matches;
    }

    public interface SearchCallback {
        void onSuccess(List<Vehicle> vehicles);
        void onError(String message);
    }

    public void shutdown() {
        executor.shutdownNow();
    }

}
