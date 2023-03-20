package com.odysee.app.tasks.localdata;

import com.odysee.app.model.ViewHistory;
import com.odysee.app.tasks.TaskDelegate;

import java.util.List;

/**
 * TODO ANDROID-ONLY approved that is database code that relies on android
 * <p>
 * No code here as android only. See FetchViewHistoryTask
 */
public class FetchViewHistoryTaskDelegate extends TaskDelegate<Void, Void, List<ViewHistory>> {
    @Override
    public List<ViewHistory> doInBackground(Void... voids) {
        return null;
    }
}
