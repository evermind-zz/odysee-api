package com.odysee.app.tasks;

import com.odysee.app.model.Tag;

import java.util.List;

/**
 * TODO ANDROID-ONLY approved -> this is android db stuff -> fix it if needed
 * <p>
 * See LoadTagsTask for code as this class will be empty because android only stuff
 */
public class LoadTagsTaskDelegate extends TaskDelegate<Void, Void, List<Tag>> {
    @Override
    public List<Tag> doInBackground(Void... voids) {
        return null;
    }
}
