package com.odysee.app.utils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.bastiaanjansen.url.URIBuilder;
import com.odysee.app.exceptions.LbryRequestException;
import com.odysee.app.exceptions.LbryResponseException;
import com.odysee.app.exceptions.LbryUriException;
import com.odysee.app.model.Claim;
import com.odysee.app.model.UrlSuggestion;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class Lighthouse {
    public static final String CONNECTION_STRING = "https://lighthouse.odysee.com";
    public static final Map<String, List<UrlSuggestion>> autocompleteCache = new HashMap<>();
    public static final Map<Map<String, Object>, List<String>> searchCache = new HashMap<>();

    private static Map<String, Object> buildSearchOptionsKey(String rawQuery,
                                                             int size,
                                                             int from,
                                                             boolean nsfw,
                                                             String relatedTo,
                                                             String claimType,
                                                             String mediaTypes,
                                                             String timeFilter,
                                                             String sortBy) {
        Map<String, Object> options = new HashMap<>();
        options.put("s", rawQuery);
        options.put("size", size);
        options.put("from", from);
        options.put("nsfw", nsfw);
        if (!Helper.isNullOrEmpty(relatedTo)) {
            options.put("related_to", relatedTo);
        }
        if (!Helper.isNullOrEmpty(claimType)) {
            options.put("claimType", claimType);

            if (claimType.equalsIgnoreCase(Claim.TYPE_STREAM) && !Helper.isNullOrEmpty(mediaTypes)) {
                options.put("mediaType", mediaTypes);
            }
        }
        if (!Helper.isNullOrEmpty(timeFilter)) {
            options.put("time_filter", timeFilter);
        }
        if (!Helper.isNullOrEmpty(sortBy)) {
            options.put("sort_by", sortBy);
        }
        return options;
    }

    public static List<String> search(String rawQuery,
                                      int size,
                                      int from,
                                      boolean nsfw,
                                      String relatedTo,
                                      String claimType,
                                      String mediaTypes,
                                      String timeFilter,
                                      String sortBy) throws LbryRequestException, LbryResponseException {
        URIBuilder uriBuilder = URIBuilder.parse(String.format("%s/search", CONNECTION_STRING)).
                withQueryParameter("s", rawQuery).
                withQueryParameter("size", String.valueOf(size)).
                withQueryParameter("from", String.valueOf(from));
        if (!nsfw) {
            uriBuilder.withQueryParameter("nsfw", String.valueOf(nsfw).toLowerCase());
        }
        if (!Helper.isNullOrEmpty(relatedTo)) {
            uriBuilder.withQueryParameter("related_to", relatedTo);
        }
        if (!Helper.isNullOrEmpty(claimType)) {
            uriBuilder.withQueryParameter("claimType", claimType);

            if (claimType.equalsIgnoreCase(Claim.TYPE_STREAM) && !Helper.isNullOrEmpty(mediaTypes)) {
                uriBuilder.withQueryParameter("mediaType", mediaTypes);
            }
        }
        if (!Helper.isNullOrEmpty(timeFilter)) {
            uriBuilder.withQueryParameter("time_filter", timeFilter);
        }
        if (!Helper.isNullOrEmpty(sortBy)) {
            uriBuilder.withQueryParameter("sort_by", sortBy);
        }

        Map<String, Object> cacheKey = buildSearchOptionsKey(rawQuery, size, from, nsfw, relatedTo, claimType, mediaTypes, timeFilter, sortBy);
        if (searchCache.containsKey(cacheKey)) {
            return new ArrayList<>(searchCache.get(cacheKey));
        }

        List<String> results = new ArrayList<>();
        Request request = null;
        try {
            request = new Request.Builder().url(uriBuilder.build().toString()).build();
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        OkHttpClient client = new OkHttpClient.Builder().readTimeout(30, TimeUnit.SECONDS).build();
        ResponseBody responseBody = null;
        Response response = null;
        try {
            response = client.newCall(request).execute();
            if (response.code() == 200) {
                responseBody = response.body();
                if (responseBody != null) {
                    JSONArray array = new JSONArray(responseBody.string());
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject result = array.getJSONObject(i);
                        results.add(LbryUri.normalize(result.getString("name") + "#" + result.getString("claimId")));
                    }
                }
                searchCache.put(cacheKey, new ArrayList<>(results));
            } else {
                throw new LbryResponseException(response.message());
            }
        } catch (IOException ex) {
            throw new LbryRequestException(String.format("search request for '%s' failed", rawQuery), ex);
        } catch (JSONException ex) {
            throw new LbryResponseException(String.format("the search response for '%s' could not be parsed", rawQuery), ex);
        } catch (LbryUriException ex) {
            throw new LbryResponseException(String.format("could not create search result uri for '%s'", rawQuery), ex);
        } finally {
            if (responseBody != null) {
                response.close();
            }
        }

        return results;
    }

    public static List<UrlSuggestion> autocomplete(String text) throws LbryRequestException, LbryResponseException {
        if (autocompleteCache.containsKey(text)) {
            return autocompleteCache.get(text);
        }

        List<UrlSuggestion> suggestions = new ArrayList<>();
        URIBuilder uriBuilder = URIBuilder.parse(String.format("%s/autocomplete", CONNECTION_STRING)).
                withQueryParameter("s", text);
        Request request = null;
        try {
            request = new Request.Builder().url(uriBuilder.build().toString()).build();
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        OkHttpClient client = new OkHttpClient();
        Response response = null;
        ResponseBody responseBody = null;
        try {
            response = client.newCall(request).execute();
            if (response.code() == 200) {
                responseBody = response.body();
                if (responseBody != null) {
                    JSONArray array = new JSONArray(responseBody.string());
                    for (int i = 0; i < array.length(); i++) {
                        String item = array.getString(i);
                        boolean isChannel = item.startsWith("@");
                        LbryUri uri = new LbryUri();
                        if (isChannel) {
                            uri.setChannelName(item);
                        } else {
                            uri.setStreamName(item);
                        }
                        UrlSuggestion suggestion = new UrlSuggestion(isChannel ? UrlSuggestion.TYPE_CHANNEL : UrlSuggestion.TYPE_FILE, item);
                        suggestion.setUri(uri);
                        suggestions.add(suggestion);
                    }
                }

                autocompleteCache.put(text, suggestions);
            } else {
                throw new LbryResponseException(response.message());
            }
        } catch (IOException ex) {
            throw new LbryRequestException(String.format("autocomplete request for '%s' failed", text), ex);
        } catch (JSONException ex) {
            throw new LbryResponseException(String.format("the autocomplete response for '%s' could not be parsed", text), ex);
        } finally {
            if(responseBody != null) {
                response.close();
            }
        }

        return suggestions;
    }
}
