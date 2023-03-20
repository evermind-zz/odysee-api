package com.odysee.app.tasks;

import com.odysee.app.utils.Helper;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class ReadTextFileTaskDelegate extends TaskDelegate<Void, Void, String> {
    private final String filePath;
    private final ReadTextFileHandler handler;
    private Exception error;

    public ReadTextFileTaskDelegate(String filePath, ReadTextFileHandler handler) {
        this.filePath = filePath;
        this.handler = handler;
    }

    public String doInBackground(Void... params) {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath)));
            String line = null;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException ex) {
            error = ex;
            return null;
        } finally {
            Helper.closeCloseable(reader);
        }

        return sb.toString();
    }

    public void onPostExecute(String text) {
        if (handler != null) {
            if (!Helper.isNull(text)) {
                handler.onSuccess(text);
            } else {
                handler.onError(error);
            }
        }
    }

    public interface ReadTextFileHandler {
        void onSuccess(String text);

        void onError(Exception error);
    }
}
