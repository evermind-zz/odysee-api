package com.odysee.app.tasks.verification;

import android.os.AsyncTask;
import android.view.View;

import java.util.HashMap;
import java.util.Map;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.tasks.GenericTaskHandler;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.LbryioAndroid;

public class EmailResendTaskDelegate extends AsyncTask<Void, Void, Boolean> {
    private final String email;
    private final View progressView;
    private final GenericTaskHandler handler;
    private Exception error;

    public EmailResendTaskDelegate(String email, View progressView, GenericTaskHandler handler) {
        this.email = email;
        this.progressView = progressView;
        this.handler = handler;
    }
    protected void onPreExecute() {
        Helper.setViewVisibility(progressView, View.VISIBLE);
        if (handler != null) {
            handler.beforeStart();
        }
    }
    protected Boolean doInBackground(Void... params) {
        try {
            Map<String, String> options = new HashMap<>();
            options.put("email", email);
            LbryioAndroid.getInstance().parseResponse(LbryioAndroid.getInstance().call("user_email", "resend_token", options, Helper.METHOD_POST, false));
        } catch (LbryioRequestException | LbryioResponseException ex) {
            error = ex;
            return false;
        }

        return true;
    }
    protected void onPostExecute(Boolean result) {
        Helper.setViewVisibility(progressView, View.GONE);
        if (handler != null) {
            if (result) {
                handler.onSuccess();
            } else {
                handler.onError(error);
            }
        }
    }
}
