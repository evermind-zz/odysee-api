package com.odysee.app.tasks.verification;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.tasks.GenericTaskHandler;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.LbryioAndroid;

import java.util.HashMap;
import java.util.Map;

public class PhoneNewVerifyTaskDelegate extends TaskDelegate<Void, Void, Boolean> {
    private final String countryCode;
    private final String phoneNumber;
    private final String verificationCode;
    private final GenericTaskHandler handler;
    private Exception error;

    public PhoneNewVerifyTaskDelegate(String countryCode, String phoneNumber, String verificationCode, GenericTaskHandler handler) {
        this.countryCode = countryCode;
        this.phoneNumber = phoneNumber;
        this.verificationCode = verificationCode;
        this.handler = handler;
    }

    public void onPreExecute() {
        if (handler != null) {
            handler.beforeStart();
        }
    }

    public Boolean doInBackground(Void... params) {
        try {
            boolean isVerify = !Helper.isNullOrEmpty(verificationCode);
            Map<String, String> options = new HashMap<>();
            options.put("country_code", countryCode);
            options.put("phone_number", phoneNumber.replace(" ", "").replace("-", ""));
            if (isVerify) {
                options.put("verification_code", verificationCode);
            }

            String action = isVerify ? "phone_number_confirm" : "phone_number_new";
            LbryioAndroid.getInstance().parseResponse(LbryioAndroid.getInstance().call("user", action, options, Helper.METHOD_POST, false));
        } catch (LbryioResponseException | LbryioRequestException ex) {
            error = ex;
            return false;
        }

        return true;
    }

    public void onPostExecute(Boolean result) {
        if (handler != null) {
            if (result) {
                handler.onSuccess();
            } else {
                handler.onError(error);
            }
        }
    }
}
