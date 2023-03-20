package com.odysee.app.tasks.localdata;

import com.odysee.app.tasks.TaskDelegate;

/**
 * TODO ANDROID-ONLY approved relies on android database handling
 * <p>
 * No code here as android only. See SaveUrlHistoryTask for the code
 */
public class SaveUrlHistoryTaskDelegate extends TaskDelegate<Void, Void, Boolean> {
    @Override
    public Boolean doInBackground(Void... voids) {
        return null;
    }
}
