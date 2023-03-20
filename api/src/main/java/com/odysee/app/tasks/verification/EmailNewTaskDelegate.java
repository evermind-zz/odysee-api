package com.odysee.app.tasks.verification;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.tasks.GenericTaskHandler;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.LbryioAndroid;

import java.util.HashMap;
import java.util.Map;

public class EmailNewTaskDelegate extends TaskDelegate<Void, Void, Boolean> {
    private final String email;
    private final EmailNewHandler handler;
    private Exception error;

    public EmailNewTaskDelegate(String email, EmailNewHandler handler) {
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
            options.put("send_verification_email", "true");
            LbryioAndroid.getInstance().parseResponse(LbryioAndroid.getInstance().call("user_email", "new", options, Helper.METHOD_POST, false));
        } catch (LbryioResponseException ex) {
            if (ex.getStatusCode() == 409) {
                if (handler != null) {
                    handler.onEmailExists();
                }

                // email already exists
                Map<String, String> options = new HashMap<>();
                options.put("email", email);
                options.put("only_if_expired", "true");
                try {
                    LbryioAndroid.getInstance().parseResponse(LbryioAndroid.getInstance().call("user_email", "resend_token", options, Helper.METHOD_POST, false));
                } catch (LbryioRequestException | LbryioResponseException e) {
                    error = e;
                    return false;
                }
            } else {
                error = ex;
                return false;
            }
        } catch (LbryioRequestException ex) {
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

    public interface EmailNewHandler extends GenericTaskHandler {
        void onEmailExists();
    }
}
