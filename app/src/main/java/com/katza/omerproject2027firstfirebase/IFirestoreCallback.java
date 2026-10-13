package com.katza.omerproject2027firstfirebase;

import java.util.ArrayList;

public interface IFirestoreCallback {
    void onDataReceived(ArrayList<Student> students);
}