package com.odysee.app.tasks.wallet;

import com.odysee.app.exceptions.ApiCallException;
import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.exceptions.WalletException;
import com.odysee.app.model.WalletSync;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.Lbry;
import com.odysee.app.utils.LbryioAndroid;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class SyncGetTaskDelegate extends TaskDelegate<Void, Void, WalletSync> {

    private final boolean applySyncChanges;
    private final SyncTaskHandler handler;
    private boolean applySyncSuccessful;
    private Exception error;
    private Exception syncApplyError;
    private String password;
    private String syncHash;
    private String syncData;

    public SyncGetTaskDelegate(String password, boolean applySyncChanges, SyncTaskHandler handler) {
        this.password = password;
        this.applySyncChanges = applySyncChanges;
        this.handler = handler;
    }

    public WalletSync doInBackground(Void... params) {
        try {
            password = Helper.isNullOrEmpty(password) ? "" : password;
            JSONObject result = (JSONObject) Lbry.genericApiCall(Lbry.METHOD_WALLET_STATUS, LbryioAndroid.getInstance().AUTH_TOKEN);
            boolean isLocked = Helper.getJSONBoolean("is_locked", false, result);
            boolean unlockSuccessful =
                    !isLocked || (boolean) Lbry.authenticatedGenericApiCall(
                            Lbry.METHOD_WALLET_UNLOCK, Lbry.buildSingleParam("password", password), LbryioAndroid.getInstance().AUTH_TOKEN);
            if (!unlockSuccessful) {
                throw new WalletException("The wallet could not be unlocked with the provided password.");
            }

            String hash = (String) Lbry.authenticatedGenericApiCall(Lbry.METHOD_SYNC_HASH, null, LbryioAndroid.getInstance().AUTH_TOKEN);
            try {
                JSONObject response = (JSONObject) LbryioAndroid.getInstance().parseResponse(
                        LbryioAndroid.getInstance().call("sync", "get", LbryioAndroid.getInstance().buildSingleParam("hash", hash), Helper.METHOD_POST, false));
                WalletSync walletSync = new WalletSync(
                        Helper.getJSONString("hash", null, response),
                        Helper.getJSONString("data", null, response),
                        Helper.getJSONBoolean("changed", false, response)
                );

                if (applySyncChanges && (!hash.equalsIgnoreCase(walletSync.getHash()) || walletSync.isChanged())) {
                    //Lbry.sync_apply({ password, data: response.data, blocking: true });
                    try {
                        Map<String, Object> options = new HashMap<>();
                        options.put("password", Helper.isNullOrEmpty(password) ? "" : password);
                        options.put("data", walletSync.getData());
                        options.put("blocking", true);

                        JSONObject syncApplyResponse = (JSONObject) Lbry.authenticatedGenericApiCall(Lbry.METHOD_SYNC_APPLY, options, LbryioAndroid.getInstance().AUTH_TOKEN);
                        syncHash = Helper.getJSONString("hash", null, syncApplyResponse);
                        syncData = Helper.getJSONString("data", null, syncApplyResponse);
                        applySyncSuccessful = true;
                    } catch (ApiCallException | ClassCastException ex) {
                        // sync_apply failed
                        syncApplyError = ex;
                    }
                }

                if (LbryioAndroid.getInstance().isSignedIn() && !LbryioAndroid.getInstance().userHasSyncedWallet) {
                    // indicate that the user owns a synced wallet (only if the user is signed in)
                    LbryioAndroid.getInstance().userHasSyncedWallet = true;
                }

                return walletSync;
            } catch (LbryioResponseException ex) {
                // wallet sync data doesn't exist
                return null;
            }
        } catch (ApiCallException | WalletException | ClassCastException |
                 LbryioRequestException ex) {
            error = ex;
            return null;
        }
    }

    public void onPostExecute(WalletSync result) {
        if (handler != null) {
            if (result != null) {
                handler.onSyncGetSuccess(result);
            } else if (error != null) {
                handler.onSyncGetError(error);
            } else {
                handler.onSyncGetWalletNotFound();
            }

            if (applySyncChanges) {
                if (applySyncSuccessful) {
                    handler.onSyncApplySuccess(syncHash, syncData);
                } else if (syncApplyError != null) {
                    handler.onSyncApplyError(syncApplyError);
                }
            }
        }
    }
}
