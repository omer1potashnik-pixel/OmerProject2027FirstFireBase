package com.katza.omerproject2027firstfirebase;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class DisplayActivity extends AppCompatActivity {

    private LinearLayout containerTrainees;
    private Button btnBack;
    private FirestoreDAO fsDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_display);

        containerTrainees = findViewById(R.id.containerTrainees);
        btnBack = findViewById(R.id.btnBack);
        fsDAO = new FirestoreDAO();

        // שליפה מותנית והצגה
        fsDAO.readWHEREDocuments(new IFirestoreCallback() {
            @Override
            public void onDataReceived(ArrayList<Trainee> trainees) {
                containerTrainees.removeAllViews(); // ניקוי תצוגה קודמת

                for (int i = 0; i < trainees.size(); i++) {
                    Trainee trainee = trainees.get(i);

                    // יצירת כרטיסיית לוחם עם רקע אפור-כהה בולט
                    LinearLayout rowLayout = new LinearLayout(DisplayActivity.this);
                    rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                    rowLayout.setPadding(16, 16, 16, 16);
                    rowLayout.setBackgroundColor(android.graphics.Color.parseColor("#2C3E50"));
                    LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    rowParams.setMargins(0, 0, 0, 16);
                    rowLayout.setLayoutParams(rowParams);

                    // 1. תמונת הפרופיל של הלוחם
                    ImageView ivTrainee = new ImageView(DisplayActivity.this);
                    LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(150, 150);
                    imageParams.setMargins(0, 0, 20, 0);
                    ivTrainee.setLayoutParams(imageParams);
                    ivTrainee.setScaleType(ImageView.ScaleType.CENTER_CROP);

                    // המרת Base64 ל-Bitmap והצגה
                    if (trainee.getImageBase64() != null && !trainee.getImageBase64().isEmpty()) {
                        Bitmap bitmap = ImageUtils.convertBase64ToBitmap(trainee.getImageBase64());
                        if (bitmap != null) {
                            ivTrainee.setImageBitmap(bitmap);
                        } else {
                            ivTrainee.setImageResource(R.mipmap.ic_launcher);
                        }
                    } else {
                        ivTrainee.setImageResource(R.mipmap.ic_launcher);
                    }

                    // 2. פרטי הלוחם (טקסט לבן בוהק ובולט עם סמלים קרביים)
                    TextView tvDetails = new TextView(DisplayActivity.this);
                    tvDetails.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    ));

                    String detailsText = "👤 שם לוחם: " + trainee.getFullName() +
                            "\n🆔 מספר אישי: " + trainee.getId() +
                            "\n⚡ ציון כושר: " + trainee.getFitnessScore();

                    tvDetails.setText(detailsText);
                    tvDetails.setTextSize(16);
                    tvDetails.setTextColor(android.graphics.Color.WHITE);
                    tvDetails.setTypeface(null, android.graphics.Typeface.BOLD);

                    // הוספת הרכיבים לשורה, ואת השורה למסך הכללי
                    rowLayout.addView(ivTrainee);
                    rowLayout.addView(tvDetails);

                    containerTrainees.addView(rowLayout);
                }
            }
        });

        // כפתור חזור למסך הראשי
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }
}