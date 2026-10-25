package com.katza.omerproject2027firstfirebase;

public interface IFirestoreImageCallback<T> {
    void onComplete(T result);
    void onFailure(Exception e);
}