package com.odysee.app.tasks.wallet;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.LbryioAndroid;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class SyncSetTaskDelegate extends TaskDelegate<Void, Void, String> {
    private final String oldHash;
    private final String newHash;
    private final String data;
    private final SyncTaskHandler handler;
    private Exception error;

    public SyncSetTaskDelegate(String oldHash, String newHash, String data, SyncTaskHandler handler) {
        this.oldHash = oldHash;
        this.newHash = newHash;
        this.data = data;
        this.handler = handler;
    }

    public String doInBackground(Void... params) {
        try {
            Map<String, String> options = new HashMap<>();
            options.put("old_hash", oldHash);
            options.put("new_hash", newHash);
            options.put("data", data);
            JSONObject response = (JSONObject) LbryioAndroid.getInstance().parseResponse(
                    LbryioAndroid.getInstance().call("sync", "set", options, Helper.METHOD_POST, false));
            String hash = Helper.getJSONString("hash", null, response);
            return hash;
        } catch (LbryioRequestException | LbryioResponseException | ClassCastException ex) {
            error = ex;
            return null;
        }
    }

    public void onPostExecute(String hash) {
        if (handler != null) {
            if (!Helper.isNullOrEmpty(hash)) {
                handler.onSyncSetSuccess(hash);
            } else {
                handler.onSyncSetError(error);
            }
        }
    }
}
