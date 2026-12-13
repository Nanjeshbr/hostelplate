package com.hostelplate.app.util;

public interface Callback<T> {
    void onSuccess(T result);
    void onError(String message);
}
