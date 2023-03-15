package com.odysee.app.tasks.lbryinc;

import android.os.AsyncTask;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.LbryioAndroid;

public class NotificationDeleteTaskDelegate extends AsyncTask<Void, Void, Boolean> {
    private final List<Long> ids;

    public NotificationDeleteTaskDelegate(List<Long> ids) {
        this.ids = ids;
    }

    protected Boolean doInBackground(Void... params) {
        Map<String, String> options = new HashMap<>();
        options.put("notification_ids", Helper.joinL(ids, ","));

        try {
            Object result = LbryioAndroid.getInstance().parseResponse(LbryioAndroid.getInstance().call("notification", "delete", options, false));
            return "ok".equalsIgnoreCase(result.toString());
        } catch (LbryioResponseException | LbryioRequestException ex) {
            // pass
        }
        return false;
    }
}
