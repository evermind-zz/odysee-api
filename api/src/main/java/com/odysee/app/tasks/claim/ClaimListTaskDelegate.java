package com.odysee.app.tasks.claim;

import com.odysee.app.exceptions.ApiCallException;
import com.odysee.app.model.Page;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.Lbry;

import java.util.Map;

public class ClaimListTaskDelegate extends TaskDelegate<Void, Void, Page> {
    private final Map<String, Object> options;
    private final ClaimListResultHandler handler;
    private Exception error;
    private String authToken;

    public ClaimListTaskDelegate(Map<String, Object> options, String authToken, ClaimListResultHandler handler) {
        this(options, handler);
        this.authToken = authToken;
    }

    public ClaimListTaskDelegate(Map<String, Object> options, ClaimListResultHandler handler) {
        this.options = options;
        this.handler = handler;
    }

    @Override
    public Page doInBackground(Void... params) {
        try {
            return Lbry.claimList(options, authToken);
        } catch (ApiCallException ex) {
            error = ex;
            return null;
        }
    }

    @Override
    public void onPostExecute(Page claimsPage) {
        if (handler != null) {
            if (claimsPage != null) {
                // TODO: Add fix for handling invalid reposts in ClaimListAdapter
                handler.onSuccess(Helper.filterInvalidReposts(claimsPage.getClaims()), claimsPage.isLastPage());
            } else {
                handler.onError(error);
            }
        }
    }
}
