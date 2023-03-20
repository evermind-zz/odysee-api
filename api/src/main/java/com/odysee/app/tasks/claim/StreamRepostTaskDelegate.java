package com.odysee.app.tasks.claim;

import com.odysee.app.exceptions.ApiCallException;
import com.odysee.app.model.Claim;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.Lbry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class StreamRepostTaskDelegate extends TaskDelegate<Void, Void, Claim> {
    private final String name;
    private final BigDecimal bid;
    private final String claimId;
    private final String channelId;
    private final String authToken;
    private final ClaimResultHandler handler;
    private Exception error;

    public StreamRepostTaskDelegate(String name, BigDecimal bid, String claimId, String channelId, String authToken, ClaimResultHandler handler) {
        this.name = name;
        this.bid = bid;
        this.claimId = claimId;
        this.channelId = channelId;
        this.authToken = authToken;
        this.handler = handler;
    }

    public Claim doInBackground(Void... params) {
        Claim claimResult = null;
        try {
            Map<String, Object> options = new HashMap<>();
            options.put("name", name);
            options.put("bid", new DecimalFormat(Helper.SDK_AMOUNT_FORMAT, new DecimalFormatSymbols(Locale.US)).format(bid.doubleValue()));
            options.put("claim_id", claimId);
            options.put("channel_id", channelId);

            JSONObject result = (JSONObject) Lbry.authenticatedGenericApiCall(Lbry.METHOD_STREAM_REPOST, options, authToken);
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
        } catch (ApiCallException | ClassCastException | JSONException ex) {
            error = ex;
        }

        return claimResult;
    }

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
