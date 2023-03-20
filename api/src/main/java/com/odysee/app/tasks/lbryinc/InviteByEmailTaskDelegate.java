package com.odysee.app.tasks.lbryinc;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.tasks.GenericTaskHandler;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.LbryioAndroid;

import java.util.HashMap;
import java.util.Map;

public class InviteByEmailTaskDelegate extends TaskDelegate<Void, Void, Boolean> {
    private final String email;
    private final GenericTaskHandler handler;
    private Exception error;

    public InviteByEmailTaskDelegate(String email, GenericTaskHandler handler) {
        this.email = email;
        this.handler = handler;
    }

    public void onPreExecute() {
        if (handler != null) {
            handler.beforeStart();
        }
    }

    public Boolean doInBackground(Void... params) {
        try {
            Map<String, String> options = new HashMap<>();
            options.put("email", email);
            LbryioAndroid.getInstance().parseResponse(LbryioAndroid.getInstance().call("user", "invite", options, Helper.METHOD_POST, false));
        } catch (LbryioRequestException | LbryioResponseException ex) {
            error = ex;
            return false;
        }

        return true;
    }

    public void onPostExecute(Boolean result) {
        if (handler != null) {
            if (result) {
                handler.onSuccess();
            } else {
                handler.onError(error);
            }
        }
    }
}
