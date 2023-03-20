package com.odysee.app.tasks.lbryinc;

import java.util.HashMap;
import java.util.Map;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.model.Claim;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.LbryioAndroid;

public class LogPublishTaskDelegate extends TaskDelegate<Void, Void, Void> {
    private final Claim claimResult;
    public LogPublishTaskDelegate(Claim claimResult) {
        this.claimResult = claimResult;
    }
    public Void doInBackground(Void... params) {
        try {
            Map<String, String> options = new HashMap<>();
            options.put("uri", claimResult.getPermanentUrl());
            options.put("claim_id", claimResult.getClaimId());
            options.put("outpoint", String.format("%s:%d", claimResult.getTxid(), claimResult.getNout()));
            if (claimResult.getSigningChannel() != null) {
                options.put("channel_claim_id", claimResult.getSigningChannel().getClaimId());
            }
            LbryioAndroid.getInstance().call("event", "publish", options,  false).close();
        } catch (LbryioRequestException | LbryioResponseException ex) {
            // pass
        }
        return null;
    }
}
