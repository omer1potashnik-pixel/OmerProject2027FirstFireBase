package com.katza.omerproject2027firstfirebase;

import android.util.Log;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FirestoreDAO {
    private static final String COLLECTION_NAME = "trainees";

    // הוספה / שמירה
    public void createDocument(String name, String id, int fitnessScore, String imageBase64) {
        Map<String, Object> traineeRecord = new HashMap<>();
        traineeRecord.put("fullName", name);
        traineeRecord.put("id", id);
        traineeRecord.put("fitnessScore", fitnessScore);
        traineeRecord.put("imageBase64", imageBase64);

        DocumentReference docRef = FirebaseFirestore.getInstance()
                .collection(COLLECTION_NAME)
                .document(id);

        docRef.set(traineeRecord).addOnSuccessListener(unused ->
                Log.d("DAO_FIREBASE", "SUCCESSFUL WRITE!")
        );
    }

    // שליפה מותנית (WHERE)
    public void readWHEREDocuments(IFirestoreCallback iFirestoreCallback) {
        CollectionReference colRef = FirebaseFirestore.getInstance()
                .collection(COLLECTION_NAME);

        colRef.whereGreaterThan("fitnessScore", 45).get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        ArrayList<Trainee> trainees = new ArrayList<>();
                        for (DocumentSnapshot docSS : queryDocumentSnapshots.getDocuments()) {
                            Trainee trainee = docSS.toObject(Trainee.class);
                            trainees.add(trainee);
                        }
                        iFirestoreCallback.onDataReceived(trainees);
                    }
                });
    }

    // עדכון ציון
    public void updateDocument(String documentID, int newFitnessScore) {
        DocumentReference docRef = FirebaseFirestore.getInstance()
                .collection(COLLECTION_NAME)
                .document(documentID);

        docRef.update("fitnessScore", newFitnessScore).addOnSuccessListener(unused ->
                Log.d("DAO_FIREBASE", "SUCCESSFUL UPDATE!")
        );
    }

    // מחיקה
    public void deleteDocument(String documentID) {
        DocumentReference docRef = FirebaseFirestore.getInstance()
                .collection(COLLECTION_NAME)
                .document(documentID);

        docRef.delete().addOnSuccessListener(unused ->
                Log.d("DAO_FIREBASE", "SUCCESSFUL DELETE!")
        );
    }
}