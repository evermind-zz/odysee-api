package com.odysee.app.callable;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.tasks.AuthTokenHandler;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.Lbryio;

import org.json.JSONObject;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;

import okhttp3.Response;
import okhttp3.ResponseBody;

public class UserExistsWithPassword implements Callable<Boolean> {
    private final String email;

    private final org.slf4j.Logger log = LoggerFactory.getLogger(UserExistsWithPassword.class);
    private final AuthTokenHandler authTokenHandler;

    public UserExistsWithPassword(String email, AuthTokenHandler authTokenHandler) {
        this.email = email;
        this.authTokenHandler = authTokenHandler;
    }

    @Override
    public Boolean call() throws Exception {
        Map<String, String> options = new HashMap<>();
        options.put("email", email);

        try {
            Response response = Lbryio.getInstance().call("user", "exists", options, Helper.METHOD_POST, authTokenHandler);

            if (response.isSuccessful()) {
                ResponseBody responseBody = response.body();
                if (responseBody != null) {
                    String responseString = responseBody.string();
                    response.close();
                    JSONObject jsonData = new JSONObject(responseString);

                    if (jsonData.has("data"))
                        return (jsonData.getJSONObject("data").getBoolean("has_password"));
                } else {
                    response.close();
                }
            }
            return false;
        } catch (LbryioRequestException | LbryioResponseException e) {
            log.error(Lbryio.TAG, e.toString());
            return false;
        }
    }
}
