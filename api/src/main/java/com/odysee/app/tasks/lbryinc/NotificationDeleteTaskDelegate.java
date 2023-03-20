package com.odysee.app.tasks.lbryinc;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.LbryioAndroid;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationDeleteTaskDelegate extends TaskDelegate<Void, Void, Boolean> {
    private final List<Long> ids;

    public NotificationDeleteTaskDelegate(List<Long> ids) {
        this.ids = ids;
    }

    public Boolean doInBackground(Void... params) {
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
