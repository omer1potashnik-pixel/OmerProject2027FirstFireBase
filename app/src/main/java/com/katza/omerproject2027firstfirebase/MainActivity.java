package com.katza.omerproject2027firstfirebase;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_IMAGE_CAPTURE = 1;

    private EditText etName, etId, etGrade;
    private Button btnInsert, btnSelect, btnUpdate, btnDelete, btnCapture, btnSaveImage;
    private TextView tvContent;
    private ImageView ivPhoto; // תצוגת התמונה במסך
    private Bitmap capturedBitmap; // משתנה לשמירת ה-Bitmap של התמונה שצולמה

    private FirestoreDAO fsDAO;
    private ImageDAO imageDAO;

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
        btnCapture = findViewById(R.id.btnCapture);       // כפתור צילום תמונה
        btnSaveImage = findViewById(R.id.btnSaveImage); // כפתור שמירת תמונה
        tvContent = findViewById(R.id.tvcontent);
        ivPhoto = findViewById(R.id.ivPhoto);           // ImageView להצגת התמונה

        fsDAO = new FirestoreDAO();
        imageDAO = new ImageDAO();

        btnInsert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fsDAO.createDocument(
                        etName.getText().toString(),
                        etId.getText().toString(),
                        Integer.parseInt(etGrade.getText().toString())
                );
            }
        });

        btnSelect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tvContent.setText("");
                fsDAO.readWHEREDocuments(new IFirestoreCallback() {
                    @Override
                    public void onDataReceived(ArrayList<Student> students) {
                        for (int i = 0; i < students.size(); i++) {
                            tvContent.setText(tvContent.getText().toString() + students.get(i).toString());
                        }
                    }
                });
            }
        });

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fsDAO.updateDocument(
                        etId.getText().toString(),
                        Integer.parseInt(etGrade.getText().toString())
                );
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fsDAO.deleteDocument(
                        etId.getText().toString()
                );
            }
        });

        // כפתור 1: צילום תמונה (פותח את המצלמה)
        btnCapture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
                    startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
                }
            }
        });

        // כפתור 2: שמירת התמונה שצולמה ל-Firebase
        btnSaveImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (capturedBitmap == null) {
                    Log.d("DAO_FIREBASE", "No image captured yet!");
                    return;
                }

                String imageName = etId.getText().toString(); // שימוש ב-ID כשם המסמך
                String imageType = "jpeg";
                // המרת ה-Bitmap למחרוזת Base64 בעזרת ImageUtils
                String imageData = ImageUtils.convertBitmapToString(capturedBitmap);

                imageDAO.saveToFirestore(imageName, imageType, imageData, new IFirestoreImageCallback<Void>() {
                    @Override
                    public void onComplete(Void result) {
                        Log.d("DAO_FIREBASE", "IMAGE SAVED SUCCESSFULLY!");
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Log.d("DAO_FIREBASE", "FAILED TO SAVE IMAGE: " + e.getMessage());
                    }
                });
            }
        });
    }

    // קבלת התמונה שצולמה והצגתה במסך
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK && data != null) {
            Bundle extras = data.getExtras();
            capturedBitmap = (Bitmap) extras.get("data");
            if (ivPhoto != null && capturedBitmap != null) {
                ivPhoto.setImageBitmap(capturedBitmap); // הצגת התמונה ב-ImageView
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        fsDAO.listenToAllDocumentsChange();
    }

    @Override
    protected void onStop() {
        super.onStop();
        fsDAO.stopListening();
    }
}