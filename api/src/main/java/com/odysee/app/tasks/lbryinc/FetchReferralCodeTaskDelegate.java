package com.odysee.app.tasks.lbryinc;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.LbryioAndroid;

import org.json.JSONArray;
import org.json.JSONException;

public class FetchReferralCodeTaskDelegate extends TaskDelegate<Void, Void, String> {
    private final FetchReferralCodeHandler handler;
    private Exception error;

    public FetchReferralCodeTaskDelegate(FetchReferralCodeHandler handler) {
        this.handler = handler;
    }

    public String doInBackground(Void... params) {
        String referralCode = null;
        try {
            JSONArray results = (JSONArray) LbryioAndroid.getInstance().parseResponse(LbryioAndroid.getInstance().call("user_referral_code", "list", null, false));
            if (results.length() > 0) {
                referralCode = results.getString(0);
            }
        } catch (ClassCastException | LbryioRequestException | LbryioResponseException |
                 JSONException ex) {
            error = ex;
        }

        return referralCode;
    }

    public void onPostExecute(String referralCode) {
        if (handler != null) {
            if (!Helper.isNullOrEmpty(referralCode)) {
                handler.onSuccess(referralCode);
            } else {
                handler.onError(error);
            }
        }
    }

    public interface FetchReferralCodeHandler {
        void onSuccess(String referralCode);

        void onError(Exception error);
    }
}
