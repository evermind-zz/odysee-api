package com.odysee.app.utils;

import com.google.common.collect.Ordering;
import com.odysee.app.exceptions.LbryUriException;
import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.model.Claim;
import com.odysee.app.model.Reactions;
import com.odysee.app.tasks.AuthTokenHandler;
import com.odysee.app.tasks.lbryinc.FetchStatCountTaskDelegate;

import androidx.annotation.Nullable;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import androidx.annotation.NonNull;

public class VariousHelpers {

    public static void sanitizeClaims(List<Claim> results) {
        List<Claim> sanitizedClaims = results.stream().filter(item -> !item.getValueType().equalsIgnoreCase(Claim.TYPE_REPOST))
                .collect(Collectors.toList());
    }

    public static void sortAndNormalizeClaims(List<String> urls, List<Claim> results) {
        if (!urls.contains("")) {
            urls.add(""); // Explicit empty string as catch-all for LbryUri.normalize errors
        }
        Collections.sort(results, Ordering.explicit(urls).onResultOf(claim -> {
            try {
                return LbryUri.normalize(claim.getPermanentUrl());
            } catch (LbryUriException ex) {
                ex.printStackTrace();
            }
            return "";
        }));
    }

    // Date from FileViewFragment line 822

    /**
     *
     * @param metadata
     * @param claim
     * @return in millis
     */
    public static long getStreamPublishTime(@Nullable Claim.StreamMetadata metadata, @Nullable Claim claim) {
        long publishTime = 0;
        if (metadata != null && claim != null) {
            publishTime = metadata.getReleaseTime() > 0 ? metadata.getReleaseTime() * 1000 : claim.getTimestamp() * 1000;
            //} else if (claim == null && livestreamStartingMillis != 0){
            //    publishTime = livestreamStartingMillis;
        } else {
            return -1; // no metadata and no claim
        }
        return publishTime;
    }

    public static long fetchViewCount(@NonNull Claim claim) {
       FetchStatCountTaskDelegate delegate = new FetchStatCountTaskDelegate(
                    FetchStatCountTaskDelegate.STAT_VIEW_COUNT, claim.getClaimId(), null);
        List<Integer> counters = delegate.doInBackground();

        if (counters != null) {
            return counters.get(0);
        } else {
            return -1;
        }
    }

    /**
     *
     * @param claim
     * @param reactions
     * @param authTokenHandler
     * @param updateHandler
     * @return if reactions was null a newly created {@link Reactions} object otherwise the same
     */
    public static Reactions loadReactions(Claim claim, @Nullable Reactions reactions, @Nullable AuthTokenHandler authTokenHandler, @Nullable ReactionUpdateHandler updateHandler) {
        if (reactions == null) {
            reactions = new Reactions();
        }
        Map<String, String> options = new HashMap<>();
        options.put("claim_ids", claim.getClaimId());

        JSONObject data;
        try {
            data = (JSONObject) Lbryio.getInstance().parseResponse(Lbryio.getInstance().call("reaction", "list", options, Helper.METHOD_POST, authTokenHandler));

            if (data != null && data.has("others_reactions")) {
                JSONObject othersReactions = (JSONObject) data.get("others_reactions");
                if (othersReactions.has(claim.getClaimId())) {
                    int likesFromOthers = ((JSONObject) othersReactions.get(claim.getClaimId())).getInt("like");
                    int dislikesFromOthers = ((JSONObject) othersReactions.get(claim.getClaimId())).getInt("dislike");
                    reactions.setOthersLikes(likesFromOthers);
                    reactions.setOthersDislikes(dislikesFromOthers);
                }
            }
            if (data != null && data.has("my_reactions")) {
                JSONObject myReactions = (JSONObject) data.get("my_reactions");
                if (myReactions.has(claim.getClaimId())) {
                    int likes = ((JSONObject) myReactions.get(claim.getClaimId())).getInt("like");
                    reactions.setLiked(likes > 0);
                    claim.setLiked(likes > 0);
                    int dislikes = ((JSONObject) myReactions.get(claim.getClaimId())).getInt("dislike");
                    reactions.setDisliked(dislikes > 0);
                    claim.setDisliked(dislikes > 0);
                }

                Calendar cal = Calendar.getInstance();
                cal.setTime(new Date());
                reactions.setLastUpdateTimestamp(cal.getTimeInMillis());

                if (updateHandler != null) {
                    updateHandler.updateReactions(reactions);
                }
            }
        } catch (LbryioRequestException | LbryioResponseException | JSONException e) {
            e.printStackTrace();
        }

        return reactions;
    }
    public interface ReactionUpdateHandler {
        void updateReactions(@NonNull Reactions reactions);
    }
}
