package com.odysee.app.tasks.claim;

import com.odysee.app.exceptions.ApiCallException;
import com.odysee.app.model.Claim;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.Lbry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PurchaseListTaskDelegate extends TaskDelegate<Void, Void, List<Claim>> {
    private final ClaimSearchResultHandler handler;
    private String claimId;
    private int page;
    private int pageSize;
    private Exception error;

    public PurchaseListTaskDelegate(String claimId, ClaimSearchResultHandler handler) {
        this.claimId = claimId;
        this.handler = handler;
    }

    public PurchaseListTaskDelegate(int page, int pageSize, ClaimSearchResultHandler handler) {
        this.page = page;
        this.pageSize = pageSize;
        this.handler = handler;
    }

    public List<Claim> doInBackground(Void... params) {
        List<Claim> claims = null;
        try {
            Map<String, Object> options = new HashMap<>();
            if (!Helper.isNullOrEmpty(claimId)) {
                options.put("claim_id", claimId);
            }
            if (page > 0) {
                options.put("page", page);
            }
            if (pageSize > 0) {
                options.put("page_size", pageSize);
            }
            options.put("resolve", true);

            JSONObject result = (JSONObject) Lbry.genericApiCall(Lbry.METHOD_PURCHASE_LIST, options);
            JSONArray items = result.getJSONArray("items");
            claims = new ArrayList<>();
            for (int i = 0; i < items.length(); i++) {
                Claim claim = Claim.fromJSONObject(items.getJSONObject(i).getJSONObject("claim"));
                if (!Helper.isNullOrEmpty(claim.getClaimId())) {
                    claims.add(claim);
                    Lbry.addClaimToCache(claim);
                }
            }
        } catch (ApiCallException | JSONException | ClassCastException ex) {
            error = ex;
        }

        return claims;
    }

    public void onPostExecute(List<Claim> claims) {
        if (handler != null) {
            if (claims != null) {
                handler.onSuccess(claims, claims.size() < pageSize);
            } else {
                handler.onError(error);
            }
        }
    }
}
