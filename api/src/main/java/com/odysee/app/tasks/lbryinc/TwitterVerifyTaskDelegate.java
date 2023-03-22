package com.odysee.app.tasks.lbryinc;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.odysee.app.model.TwitterOauth;
import com.odysee.app.model.lbryinc.RewardVerified;
import com.odysee.app.tasks.AuthTokenHandler;
import com.odysee.app.tasks.RewardVerifiedHandler;
import com.odysee.app.tasks.TaskDelegateWithAuthTokenHandler;
import com.odysee.app.utils.LbryioJava;

import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class TwitterVerifyTaskDelegate extends TaskDelegateWithAuthTokenHandler<Void, Void, RewardVerified> {
    private final TwitterOauth twitterOauth;
    private final RewardVerifiedHandler handler;
    private Exception error;

    public TwitterVerifyTaskDelegate(TwitterOauth twitterOauth, RewardVerifiedHandler handler, AuthTokenHandler authTokenHandler) {
        super(authTokenHandler);
        this.twitterOauth = twitterOauth;
        this.handler = handler;
    }

    public RewardVerified doInBackground(Void... params) {
        try {
            Map<String, String> options = new HashMap<>();
            options.put("oauth_token", twitterOauth.getOauthToken());
            options.put("oauth_token_secret", twitterOauth.getOauthTokenSecret());

            JSONObject object = (JSONObject) LbryioJava.getInstance().parseResponse(LbryioJava.getInstance().call("verification", "twitter_verify", options, authTokenHandler));
            Type type = new TypeToken<RewardVerified>() {
            }.getType();
            Gson gson = new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create();
            return gson.fromJson(object.toString(), type);
        } catch (Exception ex) {
            error = ex;
            return null;
        }
    }

    public void onPostExecute(RewardVerified result) {
        if (handler != null) {
            if (result != null) {
                handler.onSuccess(result);
            } else {
                handler.onError(error);
            }
        }
    }
}
