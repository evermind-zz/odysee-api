package com.odysee.app.tasks.verification;

import com.odysee.app.exceptions.AuthTokenInvalidatedException;
import com.odysee.app.model.lbryinc.User;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.LbryioAndroid;

public class CheckUserEmailVerifiedTaskDelegate extends TaskDelegate<Void, Void, Boolean> {
    private final CheckUserEmailVerifiedHandler handler;

    public CheckUserEmailVerifiedTaskDelegate(CheckUserEmailVerifiedHandler handler) {
        this.handler = handler;
    }

    public Boolean doInBackground(Void... params) {
        try {
            User user = LbryioAndroid.getInstance().fetchCurrentUser();
            return user != null && user.isHasVerifiedEmail();
        } catch (AuthTokenInvalidatedException ex) {
            return false;
        }
    }

    public void onPostExecute(Boolean result) {
        if (handler != null && result) {
            // we only care if the user has actually verified their email
            handler.onUserEmailVerified();
        }
    }

    public interface CheckUserEmailVerifiedHandler {
        void onUserEmailVerified();
    }
}
