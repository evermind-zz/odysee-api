package com.odysee.app.ui.publish;

import com.arthenica.mobileffmpeg.Config;
import com.arthenica.mobileffmpeg.FFmpeg;
import com.arthenica.mobileffmpeg.FFprobe;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.odysee.app.tasks.TaskDelegate;

public class PublishFormFragmentDelegate {

    public static class VideoProbeTaskDelegate extends TaskDelegate<Void, Void, PublishFormFragment.VideoInformation> {
        private final String filePath;
        private final VideoProbeHandler handler;
        public VideoProbeTaskDelegate(String filePath, VideoProbeHandler handler) {
            this.filePath = filePath;
            this.handler = handler;
        }
        public PublishFormFragment.VideoInformation doInBackground(Void... params) {
            try {
                int code = FFprobe.execute(String.format("-v quiet -show_streams -select_streams v -print_format json -i \"%s\"", filePath));
                if (code == Config.RETURN_CODE_SUCCESS) {
                    String json = Config.getLastCommandOutput();
                    JSONObject result = new JSONObject(json);
                    if (result.has("streams")) {
                        JSONArray streams = result.getJSONArray("streams");
                        if (streams.length() > 0) {
                            JSONObject stream = streams.getJSONObject(0);
                            PublishFormFragment.VideoInformation videoInformation = PublishFormFragment.VideoInformation.fromJSONObject(stream);
                            return videoInformation;
                        }
                    }
                }
            } catch (JSONException ex) {
                // pass
            }
            return null;
        }
        public void onPostExecute(PublishFormFragment.VideoInformation result) {
            if (handler != null) {
                handler.onVideoProbed(result);
            }
        }

        public interface VideoProbeHandler {
            void onVideoProbed(PublishFormFragment.VideoInformation result);
        }
    }

    public static class VideoTranscodeTaskDelegate extends TaskDelegate<Void, Integer, Boolean> {

        private final String filePath;
        private final String scaleFlag;
        private final String outputFilePath;
        private final boolean transcodeRequired;
        private final VideoTranscodeHandler handler;

        public VideoTranscodeTaskDelegate(String filePath, String outputFilePath, String scaleFlag, boolean transcodeRequired, VideoTranscodeHandler handler) {
            this.handler = handler;
            this.filePath = filePath;
            this.outputFilePath = outputFilePath;
            this.scaleFlag = scaleFlag;
            this.transcodeRequired = transcodeRequired;
        }

        @Override
        public void onPreExecute() {

        }

        public Boolean doInBackground(Void... params) {
            String movFlagsCommand = String.format("-i \"%s\" -movflags +faststart \"%s\"", filePath, outputFilePath);
            String command = transcodeRequired ? String.format(
                    "-i \"%s\" " +
                    "-c:v libx264 " +
                    "-c:a aac -b:a 128k " +
                    "%s " +
                    "-crf 27 -preset ultrafast " +
                    "-pix_fmt yuv420p " +
                    "-maxrate 5000K -bufsize 5000K " +
                    "-movflags +faststart \"%s\"", filePath, scaleFlag, outputFilePath) : movFlagsCommand;

            int code = FFmpeg.execute(command);
            return code == Config.RETURN_CODE_SUCCESS;
        }

        public void onProgressUpdate(Integer... times) {
            if (handler != null) {
                for (Integer time : times) {
                    handler.onProgress(time);
                }
            }
        }

        public void onPostExecute(Boolean result) {
            if (handler != null) {
                if (result) {
                    handler.onSuccess(outputFilePath);
                } else {
                    handler.onErrorOrCancelled();
                }
            }
        }

        public interface VideoTranscodeHandler {
            void onProgress(int time);
            void onSuccess(String outputFilePath);
            void onErrorOrCancelled();
        }
    }
}
