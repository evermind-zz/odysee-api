package com.odysee.app.tasks.claim;

import com.odysee.app.exceptions.ApiCallException;
import com.odysee.app.model.Claim;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.Lbry;

import java.util.Arrays;
import java.util.List;

public class ResolveTaskDelegate extends TaskDelegate<Void, Void, List<Claim>> {
    private final List<String> urls;
    private final String connectionString;
    private final ResolveResultHandler handler;
    private ApiCallException error;

    public ResolveTaskDelegate(String url, String connectionString, ResolveResultHandler handler) {
        this(Arrays.asList(url), connectionString, handler);
    }

    public ResolveTaskDelegate(List<String> urls, String connectionString, ResolveResultHandler handler) {
        this.urls = urls;
        this.connectionString = connectionString;
        this.handler = handler;
    }

    public List<Claim> doInBackground(Void... params) {
        try {
            return Helper.filterInvalidReposts(Helper.filterInvalidClaims(Lbry.resolve(urls, connectionString)));
        } catch (ApiCallException ex) {
            error = ex;
            return null;
        }
    }

    public void onPostExecute(List<Claim> claims) {
        if (handler != null) {
            if (claims != null) {
                handler.onSuccess(claims);
            } else {
                handler.onError(error);
            }
        }
    }
}
