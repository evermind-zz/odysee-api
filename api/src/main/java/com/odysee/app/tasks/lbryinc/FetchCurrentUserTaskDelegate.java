package com.odysee.app.tasks.lbryinc;

import com.odysee.app.model.lbryinc.User;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.LbryioAndroid;

public class FetchCurrentUserTaskDelegate extends TaskDelegate<Void, Void, User> {
    private final FetchUserTaskHandler handler;
    private Exception error;

    public FetchCurrentUserTaskDelegate(FetchUserTaskHandler handler) {
        this.handler = handler;
    }

    public User doInBackground(Void... params) {
        try {
            return LbryioAndroid.getInstance().fetchCurrentUser();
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
