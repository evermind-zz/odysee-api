package com.odysee.app.tasks.file;

import com.odysee.app.exceptions.ApiCallException;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Lbry;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Just run delete on the specified claim IDs (no need for a handler)
public class BulkDeleteFilesTaskDelegate extends TaskDelegate<Void, Void, Boolean> {
    private final List<String> claimIds;

    public BulkDeleteFilesTaskDelegate(List<String> claimIds) {
        this.claimIds = claimIds;
    }

    public Boolean doInBackground(Void... params) {
        for (String claimId : claimIds) {
            try {
                Map<String, Object> options = new HashMap<>();
                options.put("claim_id", claimId);
                options.put("delete_from_download_dir", true);
                Lbry.genericApiCall(Lbry.METHOD_FILE_DELETE, options);
            } catch (ApiCallException ex) {
                // pass
            }
        }
        return true;
    }
}
