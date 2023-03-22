package com.odysee.app.utils;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.model.Claim;

import java.util.HashMap;
import java.util.Map;

public class VariousApiCalls {

    // taken from FileViewFragment's logFileView() method
    public static void fileViewClaim(String url, long timeToStart, Claim actualClaim, String authToken) throws LbryioRequestException, LbryioResponseException {
        if (actualClaim != null) {
            Map<String, String> options = new HashMap<>();
            options.put("uri", url);
            options.put("claim_id", actualClaim.getClaimId());
            options.put("outpoint", String.format("%s:%d", actualClaim.getTxid(), actualClaim.getNout()));

            if (timeToStart > 0) {
                options.put("time_to_start", String.valueOf(timeToStart));
            }

            if (!Helper.isNullOrEmpty(authToken)) {
                options.put("auth_token", authToken);
            }

            //LbryioAndroid.getInstance().call("file", "view", options, false).close();
        }
    }
}
