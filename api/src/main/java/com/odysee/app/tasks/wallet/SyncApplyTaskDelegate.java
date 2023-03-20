package com.odysee.app.tasks.wallet;

import com.odysee.app.exceptions.ApiCallException;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.Lbry;
import com.odysee.app.utils.LbryioAndroid;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class SyncApplyTaskDelegate extends TaskDelegate<Void, Void, Boolean> {
    private final String password;
    private final SyncTaskHandler handler;
    // flag to indicate if this sync_apply is to fetch wallet data or apply data
    private boolean fetch;
    private Exception error;
    private String data;
    private String syncHash;
    private String syncData;

    public SyncApplyTaskDelegate(boolean fetch, String password, SyncTaskHandler handler) {
        this.fetch = fetch;
        this.password = password;
        this.handler = handler;
    }

    public SyncApplyTaskDelegate(String password, String data, SyncTaskHandler handler) {
        this.password = password;
        this.data = data;
        this.handler = handler;
    }

    public Boolean doInBackground(Void... params) {
        Map<String, Object> options = new HashMap<>();
        options.put("password", Helper.isNullOrEmpty(password) ? "" : password);
        if (!fetch) {
            options.put("data", data);
            options.put("blocking", true);
        }

        try {
            JSONObject response = (JSONObject) Lbry.authenticatedGenericApiCall(Lbry.METHOD_SYNC_APPLY, options, LbryioAndroid.getInstance().AUTH_TOKEN);
            syncHash = Helper.getJSONString("hash", null, response);
            syncData = Helper.getJSONString("data", null, response);
        } catch (ApiCallException ex) {
            error = ex;
            return false;
        }

        return true;
    }

    public void onPostExecute(Boolean result) {
        if (handler != null) {
            if (result) {
                handler.onSyncApplySuccess(syncHash, syncData);
            } else {
                handler.onSyncApplyError(error);
            }
        }
    }
}
