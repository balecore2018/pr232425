package com.example.network.domains.apis;

import android.os.AsyncTask;

import com.example.network.domains.callbacks.MyResponseCallback;

public abstract class MyAsyncTask extends AsyncTask<Void, Void, String> {
    MyResponseCallback callback;

    public MyAsyncTask(MyResponseCallback callback) {
        this.callback = callback;
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        if (result != null && result.startsWith("Error:"))
            callback.onError(result);
        else callback.onCompile(result);
    }
}
