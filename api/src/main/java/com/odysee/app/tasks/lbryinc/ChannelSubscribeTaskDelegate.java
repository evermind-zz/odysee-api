package com.odysee.app.tasks.lbryinc;

import com.odysee.app.model.lbryinc.Subscription;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.LbryioJava;

public class ChannelSubscribeTaskDelegate extends TaskDelegate<Void, Void, Boolean> {
    private final Subscription subscription;
    private final boolean isUnsubscribing;

    public ChannelSubscribeTaskDelegate(Subscription subscription, boolean isUnsubscribing) {
        this.subscription = subscription;
        this.isUnsubscribing = isUnsubscribing;
    }

    public Boolean doInBackground(Void... params) {
        if (!isUnsubscribing) {
            LbryioJava.getInstance().addSubscription(subscription);
        } else {
            LbryioJava.getInstance().removeSubscription(subscription);
        }

        return true;
    }
}
