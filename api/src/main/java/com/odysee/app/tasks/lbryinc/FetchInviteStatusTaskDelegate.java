package com.odysee.app.tasks.lbryinc;

import com.odysee.app.exceptions.LbryioRequestException;
import com.odysee.app.exceptions.LbryioResponseException;
import com.odysee.app.model.lbryinc.Invitee;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Helper;
import com.odysee.app.utils.LbryioAndroid;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class FetchInviteStatusTaskDelegate extends TaskDelegate<Void, Void, List<Invitee>> {
    private final FetchInviteStatusHandler handler;
    private Exception error;

    public FetchInviteStatusTaskDelegate(FetchInviteStatusHandler handler) {
        this.handler = handler;
    }

    public List<Invitee> doInBackground(Void... params) {
        List<Invitee> invitees = null;
        try {
            JSONObject status = (JSONObject) LbryioAndroid.getInstance().parseResponse(LbryioAndroid.getInstance().call("user", "invite_status", null, false));
            JSONArray inviteesArray = status.getJSONArray("invitees");
            invitees = new ArrayList<>();
            for (int i = 0; i < inviteesArray.length(); i++) {
                JSONObject inviteeObject = inviteesArray.getJSONObject(i);
                Invitee invitee = new Invitee();
                invitee.setEmail(Helper.getJSONString("email", null, inviteeObject));
                invitee.setInviteRewardClaimable(Helper.getJSONBoolean("invite_reward_claimable", false, inviteeObject));
                invitee.setInviteRewardClaimed(Helper.getJSONBoolean("invite_reward_claimed", false, inviteeObject));

                if (!Helper.isNullOrEmpty(invitee.getEmail())) {
                    invitees.add(invitee);
                }
            }
        } catch (ClassCastException | LbryioRequestException | LbryioResponseException |
                 JSONException ex) {
            error = ex;
        }

        return invitees;
    }

    public void onPostExecute(List<Invitee> invitees) {
        if (handler != null) {
            if (invitees != null) {
                handler.onSuccess(invitees);
            } else {
                handler.onError(error);
            }
        }
    }

    public interface FetchInviteStatusHandler {
        void onSuccess(List<Invitee> invitees);

        void onError(Exception error);
    }
}
