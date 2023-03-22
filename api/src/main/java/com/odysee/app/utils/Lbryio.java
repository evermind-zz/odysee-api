package com.odysee.app.utils;

import com.bastiaanjansen.url.URIBuilder;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Type;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.odysee.app.exceptions.AuthTokenInvalidatedException;
import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.model.Claim;
import com.odysee.app.model.WalletSync;
import com.odysee.app.model.lbryinc.Reward;
import com.odysee.app.model.lbryinc.Subscription;
import com.odysee.app.model.lbryinc.User;
import com.odysee.app.tasks.AuthTokenHandler;

import lombok.Data;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

@Data
public class Lbryio {

    public User currentUser;
    public boolean userHasSyncedWallet = false;
    public String lastRemoteHash;
    public WalletSync lastWalletSync;
    public final Object lock = new Object();

    public final static String TAG = "OdyseeUA";
    public final String CONNECTION_STRING = "https://api.lbry.com";
    public final String WS_CONNECTION_BASE_URL = "wss://api.odysee.com/subscribe?auth_token=";
    public final String WS_COMMENT_BASE_URL = "wss://sockety.odysee.tv/ws/commentron?id=";
    public final String AUTH_TOKEN_PARAM = "auth_token";
    public List<Subscription> subscriptions = new ArrayList<>();
    public List<Claim> cacheResolvedSubscriptions = new ArrayList<>();
    public List<String> blockedOutpoints = new ArrayList<>();
    public List<String> filteredOutpoints = new ArrayList<>();
    public List<LbryUri> blockedChannels = new ArrayList<>();
    public List<LbryUri> mutedChannels = new ArrayList<>();
    public double LBCUSDRate = 0;
    public String AUTH_TOKEN;
    private boolean generatingAuthToken = false;

    public final List<Reward> allRewards = new ArrayList<>();
    public final List<Reward> unclaimedRewards = new ArrayList<>();
    public double totalUnclaimedRewardAmount = 0;

    private final org.slf4j.Logger log = LoggerFactory.getLogger(Lbryio.class);

    private static Lbryio instance;

    public static synchronized Lbryio getInstance() {
        if (instance == null) {
            instance = new Lbryio();
        }
        return instance;
    }
    public Response call(String resource, String action, AuthTokenHandler tokenHandler) throws LbryioRequestException, LbryioResponseException {
        return call(resource, action, null, Helper.METHOD_GET, tokenHandler);
    }

    public Response call(String resource, String action, Map<String, String> options, AuthTokenHandler tokenHandler) throws LbryioRequestException, LbryioResponseException {
        return call(resource, action, options, Helper.METHOD_GET, tokenHandler);
    }

    public Response call(String resource, String action, Map<String, String> options, String method, AuthTokenHandler tokenHandler)
            throws LbryioRequestException, LbryioResponseException {
        String authToken = AUTH_TOKEN;

        if (tokenHandler != null) {
            final String authTokenFromAccount = tokenHandler.getAuthTokenFromAccount();
            if (authTokenFromAccount != null) {
                authToken = authTokenFromAccount;
            }
        }

        if (options != null && options.containsKey("auth_token"))
            authToken = options.get("auth_token");
        if (Helper.isNullOrEmpty(authToken) && !generatingAuthToken) {
            // Only call getAuthToken if not calling /user/new
            authToken = getAuthToken();
        }

        /*if (BuildConfig.DEBUG) {
            log.debug(TAG, String.format("Using authToken for request: %s", authToken));
        }*/

        String url = String.format("%s/%s/%s", CONNECTION_STRING, resource, action);
        if (Helper.METHOD_GET.equalsIgnoreCase(method)) {
            //Uri.Builder uriBuilder = Uri.parse(url).buildUpon();
            URIBuilder uriBuilder1 = URIBuilder.parse(url);
            if (!Helper.isNullOrEmpty(authToken)) {
                //uriBuilder.appendQueryParameter(AUTH_TOKEN_PARAM, authToken);
                uriBuilder1.withQueryParameter(AUTH_TOKEN_PARAM, authToken);
            }
            if (options != null) {
                for (Map.Entry<String, String> option : options.entrySet()) {
                    //uriBuilder.appendQueryParameter(option.getKey(), option.getValue());
                    uriBuilder1.withQueryParameter(option.getKey(), option.getValue());
                }
            }
            //url = uriBuilder.build().toString();
            try {
                url = uriBuilder1.build().toString();
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        }

        /*if (BuildConfig.DEBUG) {
            log.debug(TAG, String.format("Request Method: %s, Sending request to URL: %s", method, url));
        }*/

        log.info(getCallTrace(resource, action, options, method, tokenHandler.toString(), authToken, url));
        Request.Builder builder = new Request.Builder().url(url);
        if (Helper.METHOD_POST.equalsIgnoreCase(method)) {
            RequestBody body = RequestBody.create(buildQueryString(authToken, options), Helper.FORM_MEDIA_TYPE);
            builder.post(body);
        }

        Request request = builder.build();
        OkHttpClient client = new OkHttpClient.Builder().
                writeTimeout(120, TimeUnit.SECONDS).
                readTimeout(120, TimeUnit.SECONDS).
                build();
        try {
            return client.newCall(request).execute();
        } catch (IOException ex) {
            throw new LbryioRequestException(String.format("%s request to %s/%s failed", method, resource, action), ex);
        }
    }
    public Response call(String resource, String action, Map<String, String> options, String method, boolean useAccountForAuthToken)
            throws LbryioRequestException, LbryioResponseException {
        String authToken = AUTH_TOKEN;

        if (useAccountForAuthToken) {
            final String authTokenFromAccount = getAuthTokenFromAccount();
            if (authTokenFromAccount != null) {
                authToken = authTokenFromAccount;
            }
        }

        if (options != null && options.containsKey("auth_token"))
            authToken = options.get("auth_token");
        if (Helper.isNullOrEmpty(authToken) && !generatingAuthToken) {
            // Only call getAuthToken if not calling /user/new
            authToken = getAuthToken();
        }

        /*if (BuildConfig.DEBUG) {
            log.debug(TAG, String.format("Using authToken for request: %s", authToken));
        }*/

        String url = String.format("%s/%s/%s", CONNECTION_STRING, resource, action);
        if (Helper.METHOD_GET.equalsIgnoreCase(method)) {
            //Uri.Builder uriBuilder = Uri.parse(url).buildUpon();
            URIBuilder uriBuilder1 = URIBuilder.parse(url);
            if (!Helper.isNullOrEmpty(authToken)) {
                //uriBuilder.appendQueryParameter(AUTH_TOKEN_PARAM, authToken);
                uriBuilder1.withQueryParameter(AUTH_TOKEN_PARAM, authToken);
            }
            if (options != null) {
                for (Map.Entry<String, String> option : options.entrySet()) {
                    //uriBuilder.appendQueryParameter(option.getKey(), option.getValue());
                    uriBuilder1.withQueryParameter(option.getKey(), option.getValue());
                }
            }
            //url = uriBuilder.build().toString();
            try {
                url = uriBuilder1.build().toString();
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        }

        /*if (BuildConfig.DEBUG) {
            log.debug(TAG, String.format("Request Method: %s, Sending request to URL: %s", method, url));
        }*/

        log.info(getCallTrace(resource, action, options, method, useAccountForAuthToken, authToken, url));
        Request.Builder builder = new Request.Builder().url(url);
        if (Helper.METHOD_POST.equalsIgnoreCase(method)) {
            RequestBody body = RequestBody.create(buildQueryString(authToken, options), Helper.FORM_MEDIA_TYPE);
            builder.post(body);
        }

        Request request = builder.build();
        OkHttpClient client = new OkHttpClient.Builder().
                writeTimeout(120, TimeUnit.SECONDS).
                readTimeout(120, TimeUnit.SECONDS).
                build();
        try {
            return client.newCall(request).execute();
        } catch (IOException ex) {
            throw new LbryioRequestException(String.format("%s request to %s/%s failed", method, resource, action), ex);
        }
    }

    /**
     * This needs to be implemented how your platform handles accounts.
     *
     * @return null possible if no account or no 'auth_token_type'
     */
    protected String getAuthTokenFromAccount() { return null;}

    private String buildQueryString(String authToken, Map<String, String> options) {
        StringBuilder qs = new StringBuilder();
        try {
            String delim = "";
            if (!Helper.isNullOrEmpty(authToken)) {
                qs.append(AUTH_TOKEN_PARAM).append("=").append(URLEncoder.encode(authToken, "UTF8"));
                delim = "&";
            }

            if (options != null) {
                for (Map.Entry<String, String> option : options.entrySet()) {
                    qs.append(delim).append(option.getKey()).append("=").append(URLEncoder.encode(Helper.isNull(option.getValue()) ? "" : option.getValue(), "UTF8"));
                    delim = "&";
                }
            }
        } catch (UnsupportedEncodingException ex) {
            // pass
        }

        return qs.toString();
    }

    public String getAuthToken() throws LbryioRequestException, LbryioResponseException {
        // fetch a new auth token
        if (Helper.isNullOrEmpty(Lbry.INSTALLATION_ID)) {
            throw new LbryioRequestException("The LBRY installation ID is not set.");
        }

        generatingAuthToken = true;
        /*if (BuildConfig.DEBUG) {
            log.debug(TAG, "Generating a new auth token");
        }*/

        Map<String, String> options = new HashMap<>();
        options.put("auth_token", "");
        options.put("language", "en");
        options.put("app_id", Lbry.INSTALLATION_ID);
        Response response = call("user", "new", options, "post", true);
        try {
            JSONObject json = (JSONObject) parseResponse(response);
            /*if (BuildConfig.DEBUG) {
                log.debug(TAG, String.format("/user/new response: %s", json.toString(2)));
            }*/
            if (!json.has(AUTH_TOKEN_PARAM)) {
                throw new LbryioResponseException("auth_token was not set in the response");
            }

            AUTH_TOKEN = json.getString(AUTH_TOKEN_PARAM);
            broadcastAuthTokenGenerated();
        } catch (JSONException | ClassCastException ex) {
            // LbryAnalytics.logError(String.format("/user/new failed: %s", ex.getMessage()), ex.getClass().getName());
            throw new LbryioResponseException("auth_token was not set in the response", ex);
        } finally {
            generatingAuthToken = false;
        }

        return AUTH_TOKEN;
    }

    public boolean isValidJSON(String value) {
        try {
            JSONObject json = new JSONObject(value);
            return true;
        } catch (JSONException ex) {
            return false;
        }
    }

    public Object parseResponse(Response response) throws LbryioResponseException {
        String responseString = null;
        try (ResponseBody responseBody = response.body()) {
            if (responseBody != null) {
                responseString = responseBody.string();
                if (!isValidJSON(responseString)) {
                    return responseString;
                }

                JSONObject json = new JSONObject(responseString);
                if (response.code() >= 200 && response.code() < 300) {
                    if (json.isNull("data")) {
                        return null;
                    }
                    return json.get("data");
                }

                if (json.has("error")) {
                    if (json.isNull("error")) {
                        throw new LbryioResponseException("No error message", response.code());
                    }

                    throw new LbryioResponseException(json.getString("error"), response.code());
                } else {
                    throw new LbryioResponseException("Unknown API error signature.", response.code());
                }
            } else {
                return null;
            }
        } catch (JSONException | IOException ex) {
            throw new LbryioResponseException(String.format("Could not parse response: %s", responseString), ex);
        }
    }

    public void populateOutpointList(List<String> outpoints, JSONArray source) throws JSONException {
        outpoints.clear();
        if (source != null) {
            for (int i = 0; i < source.length(); i++) {
                outpoints.add(source.getString(i));
            }
        }
    }

    public User fetchCurrentUser() throws AuthTokenInvalidatedException {
        try {
            Response response = call("user", "me", true);
            JSONObject object = (JSONObject) parseResponse(response);
            Type type = new TypeToken<User>(){}.getType();
            Gson gson = new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create();
            User user = gson.fromJson(object.toString(), type);
            return user;
        } catch (LbryioRequestException | LbryioResponseException | ClassCastException | IllegalStateException ex) {
            // LbryAnalytics.logError(String.format("/user/me failed: %s", ex.getMessage()), ex.getClass().getName());

            if (ex instanceof LbryioResponseException) {
                LbryioResponseException error = (LbryioResponseException) ex;
                if (error.getStatusCode() == 403) {
                    // auth token invalidated
                    AUTH_TOKEN = null;
                    throw new AuthTokenInvalidatedException();
                }
            }

            log.error(TAG, "Could not retrieve the current user", ex);
            return null;
        }
    }

    public String getSignedInEmail() {
        return currentUser != null ? currentUser.getPrimaryEmail() : "";
    }

    public boolean isSignedIn() {
        return currentUser != null && currentUser.isHasVerifiedEmail();
    }

    public void authenticate() throws AuthTokenInvalidatedException {
        User user = fetchCurrentUser();
        if (user != null) {
            currentUser = user;
        }
    }

    public void loadExchangeRate() {
        try {
            JSONObject response = (JSONObject) parseResponse(call("lbc", "exchange_rate", false));
            LBCUSDRate = Helper.getJSONDouble("lbc_usd", 0, response);
        } catch (LbryioResponseException | LbryioRequestException | ClassCastException ex) {
            // pass
        }
    }

    protected void broadcastAuthTokenGenerated() {}

    public Map<String, String> buildSingleParam(String key, String value) {
        Map<String, String> params = new HashMap<>();
        params.put(key, value);
        return params;
    }

    public Map<String, String> buildSingleListParam(String key, List<String> values) {
        Map<String, String> params = new HashMap<>();
        String joined = values.stream().collect(Collectors.joining(","));
        params.put(key, joined);
        return params;
    }

    public void setLastWalletSync(WalletSync walletSync) {
        synchronized (lock) {
            lastWalletSync = walletSync;
        }
    }

    public void setLastRemoteHash(String hash) {
        synchronized (lock) {
            lastRemoteHash = hash;
        }
    }

    public void updateSubscriptionNotificationsDisabled(Subscription subscription) {
        synchronized (lock) {
            int index = subscriptions.indexOf(subscription);
            if (index > -1) {
                subscriptions.get(index).setNotificationsDisabled(subscription.isNotificationsDisabled());
            }
        }
    }

    public void addSubscription(Subscription subscription) {
        synchronized (lock) {
            if (!subscriptions.contains(subscription)) {
                subscriptions.add(subscription);
            }
        }
    }
    public void removeSubscription(Subscription subscription) {
        synchronized (lock) {
            subscriptions.remove(subscription);
        }
    }
    public void addCachedResolvedSubscription(Claim claim) {
        synchronized (lock) {
            if (!cacheResolvedSubscriptions.contains(claim)) {
                cacheResolvedSubscriptions.add(claim);
            }
        }
    }
    public void removeCachedResolvedSubscription(Claim claim) {
        synchronized (lock) {
            cacheResolvedSubscriptions.remove(claim);
        }
    }

    public boolean isFollowing(Subscription subscription) {
        return subscriptions.contains(subscription);
    }
    public boolean isFollowing(Claim claim) {
        return subscriptions.contains(Subscription.fromClaim(claim));
    }
    public boolean isChannelMuted(Claim channel) {
        if (channel != null) {
            String channelClaimId = channel.getClaimId();
            for (LbryUri uri : mutedChannels) {
                if (uri.getClaimId().equalsIgnoreCase(channelClaimId)) {
                    return true;
                }
            }
        }
        return false;
    }
    public boolean isChannelBlocked(Claim channel) {
        if (channel != null) {
            String channelClaimId = channel.getClaimId();
            for (LbryUri uri : blockedChannels) {
                if (uri.getClaimId().equalsIgnoreCase(channelClaimId)) {
                    return true;
                }
            }
        }
        return false;
    }
    public boolean isNotificationsDisabled(Claim claim) {
        Subscription sub = Subscription.fromClaim(claim);
        int index = subscriptions.indexOf(sub);
        if (index > -1) {
            Subscription actual = subscriptions.get(subscriptions.indexOf(sub));
            return actual.isNotificationsDisabled();
        }
        return false;
    }

    public void updateRewardsLists(List<Reward> rewards) {
        synchronized (lock) {
            allRewards.clear();
            unclaimedRewards.clear();
            totalUnclaimedRewardAmount = 0;
            for (int i = 0; i < rewards.size(); i++) {
                Reward reward = rewards.get(i);
                allRewards.add(reward);
                if (!reward.isClaimed()) {
                    unclaimedRewards.add(reward);
                    totalUnclaimedRewardAmount += reward.getRewardAmount();
                }
            }
        }
    }

    public String getCallTrace(String resource, String action, Map<String, String> options,
                               String method, AuthTokenHandler tokenHandler, String authToken, String url) {
        String prefix = "callTracer " + "[PARAMETERS]resource=" + resource
                + "|action=" + action
                + "|options=" + options.toString()
                + "|method=" + method
                + "|tokenHandler=" + tokenHandler.toString()
                + "[GENERATED_PARAMETERS]authToken=" + authToken
                + "|url=" + url +
                "\n";

        StackTraceElement[] eles = Thread.currentThread().getStackTrace();
        String res = "";

        for (StackTraceElement ste : eles) {
            res += ste + "\n\t";
        }
        return prefix + res;
    }
}
