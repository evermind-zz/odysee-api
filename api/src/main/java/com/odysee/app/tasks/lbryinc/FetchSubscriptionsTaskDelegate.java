package com.odysee.app.tasks.lbryinc;

import com.odysee.app.exceptions.ApiCallException;
import com.odysee.app.model.lbryinc.Subscription;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.tasks.wallet.LoadSharedUserStateTask;
import com.odysee.app.utils.Lbry;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class FetchSubscriptionsTaskDelegate extends TaskDelegate<Void, Void, List<Subscription>> {
    private final FetchSubscriptionsHandler handler;
    private String authToken;
    private Exception error;

    public FetchSubscriptionsTaskDelegate(String authToken, FetchSubscriptionsHandler handler) {
        this.handler = handler;
        this.authToken = authToken;
    }

    public List<Subscription> doInBackground(Void... params) {
        List<Subscription> sharedStateSubs = new ArrayList<>();
        try {
            // obtain subscriptions from the wallet shared object
            JSONObject result = (JSONObject) Lbry.authenticatedGenericApiCall(Lbry.METHOD_PREFERENCE_GET, Lbry.buildSingleParam("key", "shared"), authToken);
            JSONObject shared = result.getJSONObject("shared");
            if (shared.has("type") && "object".equalsIgnoreCase(shared.getString("type")) && shared.has("value")) {
                sharedStateSubs = new ArrayList<>(LoadSharedUserStateTask.loadSubscriptionsFromSharedUserState(shared));
            }

        } catch (ClassCastException | ApiCallException | JSONException | IllegalStateException ex) {
            error = ex;
            return null;
        }

        return sharedStateSubs;
    }

    public void onPostExecute(List<Subscription> subscriptions) {
        if (handler != null) {
            if (subscriptions != null) {
                handler.onSuccess(subscriptions);
            } else {
                handler.onError(error);
            }
        }
    }

    public interface FetchSubscriptionsHandler {
        void onSuccess(List<Subscription> subscriptions);

        void onError(Exception exception);
    }
}
