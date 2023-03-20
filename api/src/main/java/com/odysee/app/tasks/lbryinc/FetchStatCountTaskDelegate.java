package com.odysee.app.tasks.lbryinc;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.LbryioAndroid;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FetchStatCountTaskDelegate extends TaskDelegate<Void, Void, List<Integer>> {
    public static final int STAT_VIEW_COUNT = 1;
    public static final int STAT_SUB_COUNT = 2;
    private final List<String> claimIds;
    private final int stat;
    private final FetchStatCountHandler handler;
    private Exception error;

    public FetchStatCountTaskDelegate(int stat, String claimId, FetchStatCountHandler handler) {
        this(stat, Collections.singletonList(claimId), handler);
    }

    public FetchStatCountTaskDelegate(int stat, List<String> claimIds, FetchStatCountHandler handler) {
        this.stat = stat;
        this.claimIds = claimIds;
        this.handler = handler;
    }


    public List<Integer> doInBackground(Void... params) {
        List<Integer> counts = new ArrayList<>();
        try {
            if (stat != STAT_VIEW_COUNT && stat != STAT_SUB_COUNT) {
                throw new LbryioRequestException("Invalid stat count specified.");
            }

            JSONArray results = (JSONArray)
                    LbryioAndroid.getInstance().parseResponse(LbryioAndroid.getInstance().call(
                            stat == STAT_VIEW_COUNT ? "file" : "subscription",
                            stat == STAT_VIEW_COUNT ? "view_count" : "sub_count",
                            LbryioAndroid.getInstance().buildSingleListParam("claim_id", claimIds),
                            Helper.METHOD_GET, false));
            if (results != null) {
                for (int i = 0; i < results.length(); i++) {
                    counts.add(results.getInt(i));
                }
            } else {
                throw new LbryioResponseException("Could not get stat count results");
            }
        } catch (ClassCastException | LbryioRequestException | LbryioResponseException |
                 JSONException ex) {
            error = ex;
        }

        return counts;
    }

    public void onPostExecute(List<Integer> counts) {
        if (handler != null) {
            if (counts.size() > 0) {
                handler.onSuccess(counts);
            } else {
                handler.onError(error);
            }
        }
    }

    public interface FetchStatCountHandler {
        void onSuccess(List<Integer> counts);

        void onError(Exception error);
    }
}
