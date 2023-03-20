package com.odysee.app.tasks;

import com.odysee.app.utils.Helper;
import com.odysee.app.utils.Lbry;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;

public class CheckInstallIdTaskDelegate extends TaskDelegate<Void, Void, Boolean> {
    // root dir where the lbrynet dir is located
    private final File[] dirs;
    private final InstallIdHandler handler;

    public CheckInstallIdTaskDelegate(File[] dirs, InstallIdHandler handler) {
        this.dirs = dirs;
        this.handler = handler;
    }

    public Boolean doInBackground(Void... params) {
        // Load the installation id from the file system
        String lbrynetDir = dirs[0].getAbsolutePath().concat("/lbrynet");

        File dir = new File(lbrynetDir);
        boolean dirExists = dir.isDirectory();
        if (!dirExists) {
            dirExists = dir.mkdirs();
        }

        if (!dirExists) {
            return false;
        }

        String installIdPath = String.format("%s/install_id", lbrynetDir);
        File file = new File(installIdPath);
        String installId = null;
        if (!file.exists()) {
            // generate the install_id
            installId = Lbry.generateId();
            BufferedWriter writer = null;
            try {
                writer = new BufferedWriter(new FileWriter(file));
                writer.write(installId);
            } catch (IOException ex) {
                return false;
            } finally {
                Helper.closeCloseable(writer);
            }
        } else {
            // read the installation id from the file
            BufferedReader reader = null;
            try {
                reader = new BufferedReader(new InputStreamReader(new FileInputStream(installIdPath)));
                installId = reader.readLine();
            } catch (IOException ex) {
                return false;
            } finally {
                Helper.closeCloseable(reader);
            }
        }

        if (!Helper.isNullOrEmpty(installId)) {
            Lbry.INSTALLATION_ID = installId;
        }
        return !Helper.isNullOrEmpty(installId);
    }

    public void onPostExecute(Boolean result) {
        if (handler != null) {
            handler.onInstallIdChecked(result);
        }
    }

    public interface InstallIdHandler {
        void onInstallIdChecked(boolean result);
    }
}
