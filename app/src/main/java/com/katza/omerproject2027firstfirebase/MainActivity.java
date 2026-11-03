package com.katza.omerproject2027firstfirebase;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_IMAGE_CAPTURE = 1;

    private EditText etName, etId, etGrade;
    private Button btnInsert, btnSelect, btnUpdate, btnDelete, btnCapture, btnLogout;
    private ImageView ivPhoto;
    private Bitmap capturedBitmap;

    private FirestoreDAO fsDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etId = findViewById(R.id.tz);
        etName = findViewById(R.id.fullname);
        etGrade = findViewById(R.id.grade);
        btnInsert = findViewById(R.id.btnInsert);
        btnSelect = findViewById(R.id.btnSelect);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnCapture = findViewById(R.id.btnCapture);
        ivPhoto = findViewById(R.id.ivPhoto);
        btnLogout = findViewById(R.id.btnLogout);

        fsDAO = new FirestoreDAO();

        // הוספה / שמירה
        btnInsert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String id = etId.getText().toString();
                String name = etName.getText().toString();
                String gradeStr = etGrade.getText().toString();

                if (id.isEmpty() || name.isEmpty() || gradeStr.isEmpty()) return;

                int score = Integer.parseInt(gradeStr);

                Bitmap bitmapToSave = capturedBitmap;
                if (bitmapToSave == null && ivPhoto.getDrawable() != null) {
                    bitmapToSave = ImageUtils.convertImageViewToBitmap(ivPhoto);
                }

                String base64Image = "";
                if (bitmapToSave != null) {
                    base64Image = ImageUtils.convertBitmapToString(bitmapToSave);
                }

                fsDAO.createDocument(name, id, score, base64Image);
            }
        });

        // מעבר לעמוד השני (DisplayActivity)
        btnSelect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, DisplayActivity.class);
                startActivity(intent);
            }
        });

        // עדכון
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String id = etId.getText().toString();
                String gradeStr = etGrade.getText().toString();
                if (!id.isEmpty() && !gradeStr.isEmpty()) {
                    fsDAO.updateDocument(id, Integer.parseInt(gradeStr));
                }
            }
        });

        // מחיקה
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String id = etId.getText().toString();
                if (!id.isEmpty()) {
                    fsDAO.deleteDocument(id);
                }
            }
        });

        // צילום תמונה
        btnCapture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        logout();
                    }
                });
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();

        Intent intent = new Intent(this, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        Toast.makeText(this, "התנתקת בהצלחה",
                Toast.LENGTH_SHORT).show();
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            if (data != null && data.getExtras() != null) {
                capturedBitmap = (Bitmap) data.getExtras().get("data");
                ivPhoto.setImageBitmap(capturedBitmap);
            }
        }
    }
}