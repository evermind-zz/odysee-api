package com.odysee.app.tasks.file;

import com.odysee.app.exceptions.ApiCallException;
import com.odysee.app.model.LbryFile;
import com.odysee.app.tasks.TaskDelegate;
import com.odysee.app.utils.Lbry;

import java.util.List;

public class FileListTaskDelegate extends TaskDelegate<Void, Void, List<LbryFile>> {
    private final String claimId;
    private final FileListResultHandler handler;
    private boolean downloads;
    private int page;
    private int pageSize;
    private ApiCallException error;

    public FileListTaskDelegate(int page, int pageSize, boolean downloads, FileListResultHandler handler) {
        this(null, handler);
        this.page = page;
        this.pageSize = pageSize;
        this.downloads = downloads;
    }

    public FileListTaskDelegate(String claimId, FileListResultHandler handler) {
        this.claimId = claimId;
        this.handler = handler;
    }

    public List<LbryFile> doInBackground(Void... params) {
        try {
            return Lbry.fileList(claimId, downloads, page, pageSize);
        } catch (ApiCallException ex) {
            error = ex;
            return null;
        }
    }

    public void onPostExecute(List<LbryFile> files) {
        if (handler != null) {
            if (files != null) {
                handler.onSuccess(files, files.size() < pageSize);
            } else {
                handler.onError(error);
            }
        }
    }

    public interface FileListResultHandler {
        void onSuccess(List<LbryFile> files, boolean hasReachedEnd);

        void onError(Exception error);
    }
}
