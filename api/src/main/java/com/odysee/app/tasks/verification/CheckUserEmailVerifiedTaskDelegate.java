package com.odysee.app.tasks.verification;

import com.odysee.app.exceptions.AuthTokenInvalidatedException;
import com.odysee.app.model.lbryinc.User;
import com.odysee.app.tasks.AuthTokenHandler;
import com.odysee.app.tasks.TaskDelegateWithAuthTokenHandler;
import com.odysee.app.utils.LbryioJava;

public class CheckUserEmailVerifiedTaskDelegate extends TaskDelegateWithAuthTokenHandler<Void, Void, Boolean> {
    private final CheckUserEmailVerifiedHandler handler;

    public CheckUserEmailVerifiedTaskDelegate(CheckUserEmailVerifiedHandler handler, AuthTokenHandler authTokenHandler) {
        super(authTokenHandler);
        this.handler = handler;
    }

    public Boolean doInBackground(Void... params) {
        try {
            User user = LbryioJava.getInstance().fetchCurrentUser(authTokenHandler);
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
