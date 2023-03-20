package com.odysee.app.tasks.wallet;

import com.odysee.app.tasks.TaskDelegate;

/*
  version: '0.1',
  value: {
    subscriptions?: Array<string>,
    tags?: Array<string>,
    blocked?: Array<string>,
    settings?: any,
    app_welcome_version?: number,
    sharing_3P?: boolean,
  },
 */

/**
 * TODO ANDROID-ONLY -> approved this class is not useable as it has context referenece and database mixed stuff -> fix if needed
 * <p>
 * Body will be empty as code not usable outside android. See LoadSharedUserStateTask
 */
public class LoadSharedUserStateTaskDelegate extends TaskDelegate<Void, Void, Boolean> {
    @Override
    public Boolean doInBackground(Void... voids) {
        return null;
    }
}
