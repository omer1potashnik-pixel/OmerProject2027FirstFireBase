package com.katza.omerproject2027firstfirebase;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class DisplayActivity extends AppCompatActivity {

    private TextView tvDisplayContent;
    private Button btnBack;
    private FirestoreDAO fsDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_display);

        tvDisplayContent = findViewById(R.id.tvDisplayContent);
        btnBack = findViewById(R.id.btnBack);
        fsDAO = new FirestoreDAO();

        // שליפה מותנית והצגה ב-TextView
        fsDAO.readWHEREDocuments(new IFirestoreCallback() {
            @Override
            public void onDataReceived(ArrayList<Trainee> trainees) {
                tvDisplayContent.setText("");
                for (int i = 0; i < trainees.size(); i++) {
                    tvDisplayContent.append(trainees.get(i).toString());
                }
            }
        });

        // כפתור חזור למסך הראשי
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish(); // סוגר את המסך הנוכחי וחוזר אחורה
            }
        });
    }
}