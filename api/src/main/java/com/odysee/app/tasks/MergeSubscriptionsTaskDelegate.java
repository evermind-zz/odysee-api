package com.odysee.app.tasks;

import com.odysee.app.model.lbryinc.Subscription;

import java.util.List;

/**
 * TODO ANDROID-ONLY --> approved -- all database stuff
 * See MergeSubscriptionsTask code as this is empty as all is android code
 */
// background task to create a diff of local and remote subscriptions and try to merge
public class MergeSubscriptionsTaskDelegate extends TaskDelegate<Void, Void, List<Subscription>> {
    @Override
    public List<Subscription> doInBackground(Void... voids) {
        return null;
    }
}
