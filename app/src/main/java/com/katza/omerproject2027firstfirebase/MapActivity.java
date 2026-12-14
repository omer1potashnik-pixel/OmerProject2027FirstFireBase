package com.katza.omerproject2027firstfirebase;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.graphics.Color;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MapActivity extends AppCompatActivity {

    private static final String TAG = "PlacesAPI";

    private EditText etCity;
    private Spinner spPlaceType;
    private Button btnSearchPlaces;
    private Button btnBack;
    private TextView tvStatus;
    private ProgressBar progressBar;
    private LinearLayout containerPlaces;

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

        etCity = findViewById(R.id.etCity);
        spPlaceType = findViewById(R.id.spPlaceType);
        btnSearchPlaces = findViewById(R.id.btnSearchPlaces);
        btnBack = findViewById(R.id.btnBack);
        tvStatus = findViewById(R.id.tvStatus);
        progressBar = findViewById(R.id.progressBar);
        containerPlaces = findViewById(R.id.containerPlaces);

        String[] placeTypes = {
                "חדרי כושר",
                "גני כושר ציבוריים",
                "מסלולי ריצה",
                "פארקים",
                "דיונות"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<String>(
                        this,
                        android.R.layout.simple_spinner_item,
                        placeTypes);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spPlaceType.setAdapter(adapter);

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

        String city = etCity.getText().toString().trim();

        if (city.isEmpty()) {
            etCity.setError("יש להזין שם עיר");
            return;
        }

        if (BuildConfig.PLACES_API_KEY.isEmpty()) {
            showError("לא הוגדר מפתח API");
            return;
        }

        String placeType =
                spPlaceType.getSelectedItem().toString();

        String searchQuery =
                placeType + " ב" + city + ", ישראל";

        btnSearchPlaces.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        tvStatus.setText("מחפש מקומות אימון...");
        containerPlaces.removeAllViews();

        try {

            JSONObject jsonObject = new JSONObject();

            jsonObject.put("textQuery", searchQuery);
            jsonObject.put("languageCode", "he");
            jsonObject.put("regionCode", "IL");

            RequestBody body = RequestBody.create(
                    jsonObject.toString(),
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                    .url("https://places.googleapis.com/v1/places:searchText")
                    .addHeader("X-Goog-Api-Key",
                            BuildConfig.PLACES_API_KEY)
                    .addHeader("X-Goog-FieldMask",
                            "places.id,places.displayName," +
                                    "places.formattedAddress,places.location")
                    .post(body)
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

                        if (res.body() == null) {
                            showError("לא התקבלה תשובה");
                            return;
                        }

                        String jsonResponse = res.body().string();

                        Log.d(TAG, "JSON Response: " + jsonResponse);

                        if (!res.isSuccessful()) {

                            showError("שגיאה מהשרת: " + res.code());
                            return;
                        }

                        Gson gson = new Gson();

                        PlacesResponse placesResponse =
                                gson.fromJson(
                                        jsonResponse,
                                        PlacesResponse.class);

                        if (placesResponse == null) {

                            showError("לא התקבל מידע תקין");
                            return;
                        }

                        ArrayList<TrainingPlace> places;

                        if (placesResponse.getPlaces() == null) {

                            places = new ArrayList<>();

                        } else {

                            places = placesResponse.getPlaces();
                        }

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

                    } catch (Exception e) {

                        Log.e(TAG, "Response error", e);

                        showError("שגיאה בקריאת הנתונים");
                    }
                }
            });

        } catch (Exception e) {

            Log.e(TAG, "Request error", e);

            showError("שגיאה ביצירת הבקשה");
        }
    }

    private void displayPlaces(ArrayList<TrainingPlace> places) {

        containerPlaces.removeAllViews();

        tvStatus.setText(
                "נמצאו " + places.size() + " מקומות אימון");

        if (places.isEmpty()) {

            tvStatus.setText("לא נמצאו מקומות מתאימים");
            return;
        }

        for (int i = 0; i < places.size(); i++) {

            TrainingPlace place = places.get(i);

            LinearLayout placeLayout = new LinearLayout(this);

            placeLayout.setOrientation(LinearLayout.VERTICAL);
            placeLayout.setPadding(20, 20, 20, 20);
            placeLayout.setBackgroundColor(
                    Color.parseColor("#2C3E50"));

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);

            params.setMargins(0, 0, 0, 20);

            placeLayout.setLayoutParams(params);

            String name = "מקום ללא שם";

            if (place.getDisplayName() != null &&
                    place.getDisplayName().getText() != null) {

                name = place.getDisplayName().getText();
            }

            TextView tvName = new TextView(this);

            tvName.setText((i + 1) + ". " + name);
            tvName.setTextColor(Color.WHITE);
            tvName.setTextSize(20);
            tvName.setTypeface(
                    null,
                    android.graphics.Typeface.BOLD);

            placeLayout.addView(tvName);

            TextView tvAddress = new TextView(this);

            if (place.getFormattedAddress() != null) {

                tvAddress.setText(
                        place.getFormattedAddress());

            } else {

                tvAddress.setText("כתובת לא זמינה");
            }

            tvAddress.setTextColor(Color.WHITE);
            tvAddress.setTextSize(16);

            placeLayout.addView(tvAddress);

            if (place.getLocation() != null) {

                double latitude =
                        place.getLocation().getLatitude();

                double longitude =
                        place.getLocation().getLongitude();

                TextView tvLocation = new TextView(this);

                tvLocation.setText(
                        "קו רוחב: " + latitude +
                                "\nקו אורך: " + longitude);

                tvLocation.setTextColor(Color.LTGRAY);
                tvLocation.setTextSize(14);

                placeLayout.addView(tvLocation);

                Button btnOpenMap = new Button(this);

                btnOpenMap.setText("פתיחה ב-Google Maps");

                btnOpenMap.setOnClickListener(
                        new View.OnClickListener() {

                            @Override
                            public void onClick(View v) {

                                openInGoogleMaps(place);
                            }
                        });

                placeLayout.addView(btnOpenMap);
            }

            containerPlaces.addView(placeLayout);
        }
    }

    private void openInGoogleMaps(TrainingPlace place) {

        if (place.getLocation() == null) {
            return;
        }

        double latitude =
                place.getLocation().getLatitude();

        double longitude =
                place.getLocation().getLongitude();

        Uri.Builder uriBuilder = Uri.parse(
                        "https://www.google.com/maps/search/")
                .buildUpon()
                .appendQueryParameter("api", "1")
                .appendQueryParameter("query",
                        latitude + "," + longitude);

        if (place.getId() != null) {

            uriBuilder.appendQueryParameter(
                    "query_place_id", place.getId());
        }

        Intent intent = new Intent(
                Intent.ACTION_VIEW,
                uriBuilder.build());

        try {

            startActivity(intent);

        } catch (Exception e) {

            showError("לא ניתן לפתוח את המפה");
        }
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