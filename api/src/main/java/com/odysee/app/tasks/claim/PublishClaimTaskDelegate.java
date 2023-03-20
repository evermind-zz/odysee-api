package com.odysee.app.tasks.claim;

import com.odysee.app.exceptions.ApiCallException;
import com.odysee.app.model.Claim;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.Lbry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

public class PublishClaimTaskDelegate extends TaskDelegate<Void, Void, Claim> {
    private final Claim claim;
    private final String authToken;
    private final ClaimResultHandler handler;
    private Exception error;

    public PublishClaimTaskDelegate(Claim claim, String authToken, ClaimResultHandler handler) {
        this.claim = claim;
        this.authToken = authToken;
        this.handler = handler;
    }

    @Override
    public void onPreExecute() {
        if (handler != null) {
            handler.beforeStart();
        }
    }

    @Override
    public Claim doInBackground(Void... params) {
        Map<String, Object> options = Helper.buildPublishOptions(claim);
        Claim claimResult = null;

        try {
            JSONObject result = (JSONObject) Lbry.authenticatedGenericApiCall(Lbry.METHOD_PUBLISH, options, authToken);
            if (result.has("outputs")) {
                JSONArray outputs = result.getJSONArray("outputs");
                for (int i = 0; i < outputs.length(); i++) {
                    JSONObject output = outputs.getJSONObject(i);
                    if (output.has("claim_id") && output.has("claim_op")) {
                        claimResult = Claim.claimFromOutput(output);
                        break;
                    }
                }
            }
        } catch (ApiCallException | JSONException ex) {
            error = ex;
        }

        return claimResult;
    }

    @Override
    public void onPostExecute(Claim result) {
        if (handler != null) {
            if (result != null) {
                handler.onSuccess(result);
            } else {
                handler.onError(error);
            }
        }
    }
}
