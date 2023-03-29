package com.odysee.app.findcontent;

import com.odysee.app.model.Claim;
import com.odysee.app.utils.Helper;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Setter;

public class SearchHelper {
    @Setter
    public String currentQuery;
    public int currentFrom;
    public String currentClaimType;
    public List<String> currentMediaTypes = Arrays.asList(Claim.STREAM_TYPE_VIDEO,
            Claim.STREAM_TYPE_AUDIO, Claim.STREAM_TYPE_IMAGE, Claim.STREAM_TYPE_TEXT);
    public String currentTimeFilter;
    public String currentSortBy;

    /**
     * If the query consists of a single word -characters not separated by spaces-,
     * modify the request so it returns channels on top
     *
     * @param query the new query
     * @return the currentQuery
     */
    public void ifSingleWordMakeChannelsReturnOnTop(String query) {
        if (currentQuery != null) {
            final String[] split = currentQuery.split(" ");
            if (split.length == 1 && !currentQuery.startsWith("@")) {
                currentQuery = "@".concat(query);
            }
        }
    }

    /**
     *
     * @param query
     * @param claimType
     * @param mediaTypes
     * @param timeFilter
     * @param sortBy
     * @return true if new query false if query not changed or query empty
     */
    public boolean checkQuery(String query,
                               @Nullable String claimType,
                               @NonNull List<String> mediaTypes,
                               @Nullable String timeFilter,
                               @Nullable String sortBy) {
        if ((!Helper.isNullOrEmpty(query) && !query.equalsIgnoreCase(currentQuery)) ||
                (!Objects.equals(claimType, currentClaimType)) ||
                (mediaTypes.size() != currentMediaTypes.size() && !mediaTypes.containsAll(currentMediaTypes)) ||
                (!Objects.equals(timeFilter, currentTimeFilter)) ||
                (!Objects.equals(sortBy, currentSortBy))) {
            // new query, reset values
            currentFrom = 0;
            currentQuery = query;
            currentClaimType = claimType;
            currentMediaTypes = mediaTypes;
            currentTimeFilter = timeFilter;
            currentSortBy = sortBy;

            return true;
        }

        return false;
    }
}
