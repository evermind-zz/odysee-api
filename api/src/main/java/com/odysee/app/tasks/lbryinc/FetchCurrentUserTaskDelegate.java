package com.odysee.app.tasks.lbryinc;

import com.odysee.app.model.lbryinc.User;
import com.odysee.app.tasks.AuthTokenHandler;
import com.odysee.app.tasks.TaskDelegateWithAuthTokenHandler;
import com.odysee.app.utils.Lbryio;

public class FetchCurrentUserTaskDelegate extends TaskDelegateWithAuthTokenHandler<Void, Void, User> {
    private final FetchUserTaskHandler handler;
    private Exception error;

    public FetchCurrentUserTaskDelegate(FetchUserTaskHandler handler, AuthTokenHandler authTokenHandler) {
        super(authTokenHandler);
        this.handler = handler;
    }

    public User doInBackground(Void... params) {
        try {
            return Lbryio.getInstance().fetchCurrentUser(authTokenHandler);
        } catch (Exception ex) {
            error = ex;
            return null;
        }
    }

    public void onPostExecute(User result) {
        if (handler != null) {
            if (result != null) {
                handler.onSuccess(result);
            } else {
                handler.onError(error);
            }
        }
    }

    public interface FetchUserTaskHandler {
        void onSuccess(User user);

        void onError(Exception error);
    }
}
