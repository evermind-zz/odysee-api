package com.odysee.app.tasks.localdata;

import com.odysee.app.model.UrlSuggestion;
import com.odysee.app.tasks.TaskDelegate;

import java.util.List;

/**
 * TODO ANDROID-ONLY approved -> relies on android database handling
 * <p>
 * empty body as android only. See FetchRecentUrlHistoryTask
 */
public class FetchRecentUrlHistoryTaskDelegate extends TaskDelegate<Void, Void, List<UrlSuggestion>> {
    @Override
    public List<UrlSuggestion> doInBackground(Void... voids) {
        return null;
    }
}
