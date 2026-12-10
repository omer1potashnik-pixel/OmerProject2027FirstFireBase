package com.katza.omerproject2027firstfirebase;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.HttpUrl;

public class MapActivity extends AppCompatActivity {

    private static final String TAG = "PlacesAPI";

    private Button btnSearchPlaces;
    private Button btnBack;
    private TextView tvResults;
    private TextView tvStatus;
    private ProgressBar progressBar;

    private final OkHttpClient client =
            new OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .build();

    private Call currentCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_map);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnSearchPlaces = findViewById(R.id.btnSearchPlaces);
        btnBack = findViewById(R.id.btnBack);
        tvResults = findViewById(R.id.tvResults);
        tvStatus = findViewById(R.id.tvStatus);
        progressBar = findViewById(R.id.progressBar);

        btnSearchPlaces.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        fetchTrainingPlaces();
                    }
                });

        btnBack.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        finish();
                    }
                });
    }

    private void fetchTrainingPlaces() {

        btnSearchPlaces.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        tvStatus.setText("מחפש מקומות אימון...");
        tvResults.setText("");

        String query =
                "[out:json][timeout:25];" +
                        "(" +
                        "nwr[\"leisure\"=\"fitness_centre\"]" +
                        "(around:5000,32.175,34.907);" +
                        "nwr[\"leisure\"=\"fitness_station\"]" +
                        "(around:5000,32.175,34.907);" +
                        ");" +
                        "out center;";

        HttpUrl url = new HttpUrl.Builder()
                .scheme("https")
                .host("overpass.private.coffee")
                .addPathSegment("api")
                .addPathSegment("interpreter")
                .addQueryParameter("data", query)
                .build();

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        currentCall = client.newCall(request);

        currentCall.enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {

                if (call.isCanceled()) {
                    return;
                }

                Log.e(TAG, "Network error", e);

                showError("שגיאת תקשורת עם השרת");
            }

            @Override
            public void onResponse(Call call, Response response) {

                try (Response res = response) {

                    if (res.isSuccessful() && res.body() != null) {

                        String jsonResponse = res.body().string();

                        Log.d(TAG, "JSON Response: " + jsonResponse);

                        Gson gson = new Gson();

                        PlacesResponse placesResponse =
                                gson.fromJson(jsonResponse,
                                        PlacesResponse.class);

                        if (placesResponse != null &&
                                placesResponse.getElements() != null) {

                            ArrayList<TrainingPlace> places =
                                    placesResponse.getElements();

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {

                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    displayPlaces(places);

                                    progressBar.setVisibility(View.GONE);
                                    btnSearchPlaces.setEnabled(true);
                                }
                            });

                        } else {
                            showError("לא התקבל מידע תקין");
                        }

                    } else {
                        showError("שגיאה מהשרת: " + res.code());
                    }

                } catch (Exception e) {

                    Log.e(TAG, "Response error", e);

                    showError("שגיאה בקריאת הנתונים");
                }
            }
        });
    }

    private void displayPlaces(ArrayList<TrainingPlace> places) {

        tvStatus.setText(
                "נמצאו " + places.size() + " מקומות אימון");

        if (places.isEmpty()) {
            tvResults.setText("לא נמצאו מקומות באזור");
            return;
        }

        StringBuilder results = new StringBuilder();

        for (int i = 0; i < places.size(); i++) {

            TrainingPlace place = places.get(i);

            String name = "מקום ללא שם";
            String type = "לא ידוע";

            if (place.getTags() != null) {

                if (place.getTags().getName() != null) {
                    name = place.getTags().getName();
                }

                String leisure = place.getTags().getLeisure();

                if ("fitness_centre".equals(leisure)) {
                    type = "חדר כושר";
                } else if ("fitness_station".equals(leisure)) {
                    type = "מתקן כושר ציבורי";
                }
            }

            results.append(i + 1)
                    .append(". ")
                    .append(name)
                    .append("\n");

            results.append("סוג: ")
                    .append(type)
                    .append("\n");

            if (place.getLat() != null &&
                    place.getLon() != null) {

                results.append("קו רוחב: ")
                        .append(place.getLat())
                        .append("\n");

                results.append("קו אורך: ")
                        .append(place.getLon())
                        .append("\n");
            }

            results.append("\n");
            results.append("-------------------------\n\n");
        }

        tvResults.setText(results.toString());
    }

    private void showError(String message) {

        runOnUiThread(new Runnable() {
            @Override
            public void run() {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                tvStatus.setText(message);
                progressBar.setVisibility(View.GONE);
                btnSearchPlaces.setEnabled(true);
            }
        });
    }

    @Override
    protected void onDestroy() {

        if (currentCall != null) {
            currentCall.cancel();
        }

        super.onDestroy();
    }
}