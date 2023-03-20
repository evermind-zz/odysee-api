package com.odysee.app.tasks.claim;

import com.odysee.app.exceptions.ApiCallException;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Lbry;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AbandonChannelTaskDelegate extends TaskDelegate<Void, Void, Boolean> {
    private final List<String> claimIds;
    private final AbandonHandler handler;
    private List<String> successfulClaimIds;
    private List<String> failedClaimIds;
    private List<Exception> failedExceptions;
    private String authToken;

    public AbandonChannelTaskDelegate(List<String> claimIds, String authToken, AbandonHandler handler) {
        this.claimIds = claimIds;
        this.authToken = authToken;
        this.handler = handler;
    }

    public Boolean doInBackground(Void... params) {
        successfulClaimIds = new ArrayList<>();
        failedClaimIds = new ArrayList<>();
        failedExceptions = new ArrayList<>();

        for (String claimId : claimIds) {
            try {
                Map<String, Object> options = new HashMap<>();
                options.put("claim_id", claimId);
                options.put("blocking", true);
                JSONObject result = (JSONObject) Lbry.authenticatedGenericApiCall(Lbry.METHOD_CHANNEL_ABANDON, options, authToken);
                successfulClaimIds.add(claimId);
            } catch (ApiCallException ex) {
                failedClaimIds.add(claimId);
                failedExceptions.add(ex);
            }
        }

        return true;
    }

    public void onPostExecute(Boolean result) {
        if (handler != null) {
            handler.onComplete(successfulClaimIds, failedClaimIds, failedExceptions);
        }
    }
}
