package com.odysee.app.tasks;

import com.odysee.app.exceptions.LbryRequestException;
import com.odysee.app.exceptions.LbryResponseException;
import com.odysee.app.model.UrlSuggestion;
import com.odysee.app.utils.Lighthouse;

import java.util.List;

public class LighthouseAutoCompleteTaskDelegate extends TaskDelegate<Void, Void, List<UrlSuggestion>> {
    private final String text;
    private final AutoCompleteResultHandler handler;
    private Exception error;

    public LighthouseAutoCompleteTaskDelegate(String text, AutoCompleteResultHandler handler) {
        this.text = text;
        this.handler = handler;
    }

    public List<UrlSuggestion> doInBackground(Void... params) {
        try {
            return Lighthouse.autocomplete(text);
        } catch (LbryRequestException | LbryResponseException ex) {
            error = ex;
            return null;
        }
    }

    public void onPostExecute(List<UrlSuggestion> suggestions) {
        if (handler != null) {
            if (suggestions != null) {
                handler.onSuccess(suggestions);
            } else {
                handler.onError(error);
            }
        }
    }

    public interface AutoCompleteResultHandler {
        void onSuccess(List<UrlSuggestion> suggestions);

        void onError(Exception error);
    }
}
