package com.odysee.app.callable;

import com.odysee.app.exceptions.LbryResponseException;
import com.odysee.app.utils.Comments;
import com.odysee.app.utils.Lbry;

import org.json.JSONObject;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;

public class CommentEnabled implements Callable<Boolean> {
    private static final String TAG = CommentEnabled.class.getSimpleName();
    private static final String METHOD_COMMENT_LIST = "comment.List";

    private final String channelId;
    private final String channelName;

    private final org.slf4j.Logger log = LoggerFactory.getLogger(CommentEnabled.class);

    public CommentEnabled(String channelId, String channelName) {
        this.channelId = channelId;
        this.channelName = channelName;
    }

    @Override
    public Boolean call() {
        Map<String, Object> params = new HashMap<>(3);
        params.put("claim_id", channelId);
        params.put("channel_id", channelId);
        params.put("channel_name", channelName);

        try {
            JSONObject result = (JSONObject) Lbry.parseResponse(Comments.performRequest(Lbry.buildJsonParams(params), METHOD_COMMENT_LIST));
            if (result == null || result.has("error")) {
                return false;
            }
        } catch (LbryResponseException | IOException e) {
            log.error(TAG, "Error while fetching comments", e);
            return false;
        }
        return true;
    }
}