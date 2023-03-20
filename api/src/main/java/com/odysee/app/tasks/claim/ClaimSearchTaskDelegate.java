package com.odysee.app.tasks.claim;

import com.odysee.app.exceptions.ApiCallException;
import com.odysee.app.model.Page;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.Lbry;

import java.util.Map;

public class ClaimSearchTaskDelegate extends TaskDelegate<Void, Void, Page> {
    private final Map<String, Object> options;
    private final String connectionString;
    private final ClaimSearchResultHandler handler;
    private ApiCallException error;

    public ClaimSearchTaskDelegate(Map<String, Object> options, String connectionString, ClaimSearchResultHandler handler) {
        this.options = options;
        this.connectionString = connectionString;
        this.handler = handler;
    }

    @Override
    public Page doInBackground(Void... params) {
        try {
            return Lbry.claimSearch(options, connectionString);
        } catch (ApiCallException ex) {
            error = ex;
            return null;
        }
    }

    @Override
    public void onPostExecute(Page claimsPage) {
        if (handler != null) {
            if (claimsPage != null) {
                handler.onSuccess(Helper.filterInvalidReposts(claimsPage.getClaims()), claimsPage.isLastPage());
            } else {
                handler.onError(error);
            }
        }
    }
}
