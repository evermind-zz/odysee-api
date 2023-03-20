package com.odysee.app.utils;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.Closeable;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import com.odysee.app.dialog.ContentFromDialogFragment;
import com.odysee.app.dialog.ContentSortDialogFragment;
import com.odysee.app.model.Claim;
import com.odysee.app.model.Comment;
import com.odysee.app.model.LbryFile;
import com.odysee.app.model.OdyseeCollection;
import com.odysee.app.model.Tag;
import com.odysee.app.model.ViewHistory;

import okhttp3.MediaType;

public final class Helper {
    public static final String UNKNOWN = "Unknown";
    public static final String METHOD_GET = "GET";
    public static final String METHOD_POST = "POST";
    public static final String ISO_DATE_FORMAT_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSS";
    public static final String ISO_DATE_FORMAT_JSON = "yyyy-MM-dd'T'HH:mm:ss'Z'";
    public static final String SDK_AMOUNT_FORMAT = "0.0#######";
    public static final MediaType FORM_MEDIA_TYPE = MediaType.get("application/x-www-form-urlencoded");
    public static final MediaType FORM_DATA_MEDIA_TYPE = MediaType.get("multipart/form-data");
    public static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");
    public static final int CONTENT_PAGE_SIZE = 25;
    public static final double MIN_DEPOSIT = 0.001;
    public static final double MIN_SPEND = 0.0001;
    public static final String PLAIN_CURRENCY_FORMAT_PATTERN = "####.##";
    public static final String LBC_CURRENCY_FORMAT_PATTERN = "#,###.##";
    public static final String FILE_SIZE_FORMAT_PATTERN = "#,###.#";
    public static final DecimalFormat LBC_CURRENCY_FORMAT = new DecimalFormat(LBC_CURRENCY_FORMAT_PATTERN);
    public static final DecimalFormat FULL_LBC_CURRENCY_FORMAT = new DecimalFormat("#,###.########");
    public static final DecimalFormat REDUCED_LBC_CURRENCY_FORMAT = new DecimalFormat("#,###.####");
    public static final DecimalFormat SIMPLE_CURRENCY_FORMAT = new DecimalFormat("#,##0.00");
    public static final SimpleDateFormat FILESTAMP_FORMAT =  new SimpleDateFormat("yyyyMMdd_HHmmss");
    public static final String EXPLORER_TX_PREFIX = "https://explorer.lbry.com/tx";

    public static final int PLAYBACK_SPEEDS_GROUP_ID = 0;
    public static final int QUALITIES_GROUP_ID = 1;

    public static boolean isNull(String value) {
        return value == null;
    }
    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().length() == 0;
    }

    public static String capitalize(String value) {
        StringBuilder sb = new StringBuilder();
        boolean capitalizeNext = true;
        for (char c : value.toCharArray()) {
            if (c == ' ') {
                capitalizeNext = true;
                sb.append(c);
            } else {
                if (capitalizeNext) {
                    sb.append(String.valueOf(c).toUpperCase());
                } else {
                    sb.append(c);
                }
                capitalizeNext = false;
            }
        }
        return sb.toString();
    }

    public static String join(List<String> list, String delimiter) {
        StringBuilder sb = new StringBuilder();
        String delim = "";
        for (String s : list) {
            sb.append(delim).append(s);
            delim = delimiter;
        }
        return sb.toString();
    }

    public static String joinL(List<Long> list, String delimiter) {
        StringBuilder sb = new StringBuilder();
        String delim = "";
        for (Long item : list) {
            sb.append(delim).append(item);
            delim = delimiter;
        }
        return sb.toString();
    }

    public static <T> JSONArray jsonArrayFromList(List<T> values) {
        JSONArray array = new JSONArray();
        for (T value : values) {
            array.put(value);
        }
        return array;
    }

    public static void closeCloseable(Closeable closeable) {
        try {
            if (closeable != null) {
                closeable.close();
            }
        } catch (IOException ex) {
            // pass
        }
    }

    public static int parseInt(Object value, int defaultValue) {
        try {
            return Integer.parseInt(String.valueOf(value), 10);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public static Double parseDouble(Object value, double defaultValue) {
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public static String formatDuration(long duration) {
        long seconds = duration;
        long hours = Double.valueOf(Math.floor(seconds / 3600.0)).longValue();
        seconds = duration - hours * 3600;
        long minutes = Double.valueOf(Math.floor(seconds / 60.0)).longValue();
        seconds = seconds % 60;

        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }
    public static String[] formatBytesParts(long bytes, boolean showTB) {
        DecimalFormat formatter = new DecimalFormat(FILE_SIZE_FORMAT_PATTERN);
        if (bytes < 1048576) {
            // less than 1MB
            return new String[] { formatter.format(bytes / 1024.0), "KB" };
        }
        if (bytes < 1073741824) {
            // less than 1GB
            return new String[] { formatter.format(bytes / (1024.0 * 1024.0)), "MB" };
        }
        if (showTB) {
            if (bytes < (1073741824L * 1024L))  {
                return new String[] { formatter.format(bytes / (1024.0 * 1024.0 * 1024.0)), "GB" };
            }
            return new String[] { formatter.format(bytes / (1024.0 * 1024.0 * 1024.0 * 1024.0)), "TB" };
        }
        return new String[] { formatter.format(bytes / (1024.0 * 1024.0 * 1024.0)), "GB" };
    }

    public static String formatBytes(long bytes, boolean showTB) {
        DecimalFormat formatter = new DecimalFormat(FILE_SIZE_FORMAT_PATTERN);
        if (bytes < 1048576) {
            // less than 1MB
            return String.format("%sKB", formatter.format(bytes / 1024.0));
        }
        if (bytes < 1073741824) {
            // less than 1GB
            return String.format("%sMB", formatter.format(bytes / (1024.0 * 1024.0)));
        }
        if (showTB) {
            if (bytes < (1073741824L * 1024L))  {
                return String.format("%sGB", formatter.format(bytes / (1024.0 * 1024.0 * 1024.0)));
            }
            return String.format("%sTB", formatter.format(bytes / (1024.0 * 1024.0 * 1024.0 * 1024.0)));
        }
        return String.format("%sGB", formatter.format(bytes / (1024.0 * 1024.0 * 1024.0)));
    }

    public static JSONObject getJSONObject(String name, JSONObject object) {
       try {
           return object.has(name) && !object.isNull(name) ? object.getJSONObject(name) : null;
       } catch (JSONException ex) {
           return null;
        }
    }
    public static boolean getJSONBoolean(String name, boolean defaultValue, JSONObject object) {
        try {
            return object.has(name) && !object.isNull(name) ? object.getBoolean(name) : defaultValue;
        } catch (JSONException ex) {
            return defaultValue;
        }
    }

    public static String getJSONString(String name, String defaultValue, JSONObject object) {
       try {
           return object.has(name) && !object.isNull(name) ? object.getString(name) : defaultValue;
       } catch (JSONException ex) {
           return defaultValue;
       }
    }

    public static List<String> getJsonStringArrayAsList(String name, JSONObject object)
    {
        List<String> result = new ArrayList<>();
        try {
            if (object.has(name) && !object.isNull(name)) {
                JSONArray array = object.getJSONArray(name);
                for (int i = 0; i < array.length(); i++) {
                    result.add(array.getString(i));
                }
            }
        } catch (JSONException ex) {
            // pass
        }
        return result;
    }

    public static double getJSONDouble(String name, double defaultValue, JSONObject object) {
        try {
            return object.has(name) && !object.isNull(name) ? object.getDouble(name) : defaultValue;
        } catch (JSONException ex) {
            return defaultValue;
        }
    }


    public static long getJSONLong(String name, long defaultValue, JSONObject object) {
        try {
            return object.has(name) && !object.isNull(name) ? object.getLong(name) : defaultValue;
        } catch (JSONException ex) {
            return defaultValue;
        }
    }
    public static int getJSONInt(String name, int defaultValue, JSONObject object) {
        try {
            return object.has(name) && !object.isNull(name) ? object.getInt(name) : defaultValue;
        } catch (JSONException ex) {
            return defaultValue;
        }
    }
    public static JSONArray getJSONArray(String name, JSONObject object) {
        try {
            return object.has(name) && !object.isNull(name) ? object.getJSONArray(name) : null;
        } catch (JSONException ex) {
            return null;
        }
    }

    public static String shortCurrencyFormat(double value) {
        DecimalFormat format = new DecimalFormat("#,###.#");
        if (value > 1000000000.00) {
            return String.format("%sB", format.format(value / 1000000000.0));
        }
        if (value > 1000000.0) {
            return String.format("%sM",format.format( value / 1000000.0));
        }
        if (value > 1000.0) {
            return String.format("%sK", format.format(value / 1000.0));
        }

        if (value == 0) {
            return "0";
        }

        return format.format(value).equals("0") ? FULL_LBC_CURRENCY_FORMAT.format(value) : format.format(value);
    }

    public static String getValue(CharSequence cs) {
        return cs != null ? cs.toString().trim() : "";
    }

    public static String getValue(CharSequence cs, String defaultValue) {
        return cs != null && !Helper.isNullOrEmpty(cs.toString()) ? cs.toString().trim() : defaultValue;
    }

    public static List<String> buildContentSortOrder(int sortBy) {
        List<String> sortOrder = new ArrayList<>();
        switch (sortBy) {
            case ContentSortDialogFragment.ITEM_SORT_BY_NEW:
                sortOrder = Arrays.asList(Claim.ORDER_BY_RELEASE_TIME); break;
            case ContentSortDialogFragment.ITEM_SORT_BY_TOP:
                sortOrder = Arrays.asList(Claim.ORDER_BY_EFFECTIVE_AMOUNT); break;
            case ContentSortDialogFragment.ITEM_SORT_BY_TRENDING:
                sortOrder = Arrays.asList(Claim.ORDER_BY_TRENDING_GROUP, Claim.ORDER_BY_TRENDING_MIXED); break;
        }

        return sortOrder;
    }

    public static String buildReleaseTime(int contentFrom) {
        if (contentFrom == 0 || contentFrom == ContentFromDialogFragment.ITEM_FROM_ALL_TIME) {
            return null;
        }

        Calendar cal = Calendar.getInstance();
        switch (contentFrom) {
            case ContentFromDialogFragment.ITEM_FROM_PAST_24_HOURS: cal.add(Calendar.HOUR_OF_DAY, -24) ; break;
            case ContentFromDialogFragment.ITEM_FROM_PAST_WEEK: default: cal.add(Calendar.DAY_OF_YEAR, -7); break;
            case ContentFromDialogFragment.ITEM_FROM_PAST_MONTH: cal.add(Calendar.MONTH, -1); break;
            case ContentFromDialogFragment.ITEM_FROM_PAST_YEAR: cal.add(Calendar.YEAR, -1); break;
        }

        return String.format(">%d", Double.valueOf(cal.getTimeInMillis() / 1000.0).longValue());
    }

    public static final Map<String, Integer> randomColorMap = new HashMap<>();

    public static List<Tag> getTagObjectsForTags(List<String> tags) {
        List<Tag> tagObjects = new ArrayList<>(tags.size());
        for (String tag : tags) {
            tagObjects.add(new Tag(tag));
        }
        return tagObjects;
    }
    public static List<String> getTagsForTagObjects(List<Tag> tagObjects) {
        List<String> tags = new ArrayList<>(tagObjects.size());
        for (Tag tagObject : tagObjects) {
            tags.add(tagObject.getLowercaseName());
        }
        return tags;
    }
    public static List<Tag> mergeKnownTags(List<Tag> fetchedTags) {
        List<Tag> allKnownTags = getTagObjectsForTags(Predefined.DEFAULT_KNOWN_TAGS);
        List<Integer> followIndexes = new ArrayList<>();
        for (Tag tag : fetchedTags) {
            if (!allKnownTags.contains(tag)) {
                allKnownTags.add(tag);
            } else if (tag.isFollowed()) {
                followIndexes.add(allKnownTags.indexOf(tag));
            }
        }
        for (int index : followIndexes) {
            allKnownTags.get(index).setFollowed(true);
        }
        return allKnownTags;
    }
    public static List<Tag> filterFollowedTags(List<Tag> tags) {
        List<Tag> followedTags = new ArrayList<>();
        for (Tag tag : tags) {
            if (tag.isFollowed()) {
                followedTags.add(tag);
            }
        }
        return followedTags;
    }
    public static List<Claim> filterDeletedClaims(List<Claim> claims) {
        List<Claim> filtered = new ArrayList<>();
        for (Claim claim : claims) {
            if (!Lbry.abandonedClaimIds.contains(claim.getClaimId())) {
                filtered.add(claim);
            }
        }
        return filtered;
    }

    public static boolean channelExists(String channelName) {
        for (Claim claim : Lbry.ownChannels) {
            if (channelName.equalsIgnoreCase(claim.getName())) {
                return true;
            }
        }
        return false;
    }
    public static boolean claimNameExists(String claimName) {
        for (Claim claim : Lbry.ownClaims) {
            if (claimName.equalsIgnoreCase(claim.getName())) {
                return true;
            }
        }

        for (OdyseeCollection collection : Lbry.ownCollections) {
            if (claimName.equalsIgnoreCase(collection.getClaimName())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns list of claims with currently livestreaming ones on top
     * @param claims Claims to be sorted
     * @return Sorted claims
     */
    public static List<Claim> sortingLivestreamingFirst(List<Claim> claims) {
        Collections.sort(claims, new Comparator<Claim>() {
            @Override
            public int compare(Claim claim, Claim t1) {
                if (claim.isHighlightLive() && !t1.isHighlightLive())
                    return -1;
                else if (!claim.isHighlightLive() && t1.isHighlightLive())
                    return 1;
                else
                    return 0;
            }
        });

        return claims;
    }

    public static List<Claim> filterInvalidClaims(List<Claim> claims) {
        List<Claim> filtered = new ArrayList<>();
        for (Claim claim : claims) {
            if (claim == null || Helper.isNullOrEmpty(claim.getClaimId())) {
                continue;
            }
            filtered.add(claim);
        }
        return filtered;
    }

    public static List<Claim> filterInvalidReposts(List<Claim> claims) {
        List<Claim> filtered = new ArrayList<>();
        for (Claim claim : claims) {
            if (claim != null) {
                if (Claim.TYPE_REPOST.equalsIgnoreCase(claim.getValueType()) && claim.getRepostedClaim() == null) {
                    continue;
                }
                filtered.add(claim);
            }
        }
        return filtered;
    }

    public static List<LbryFile> filterDownloads(List<LbryFile> files) {
        List<LbryFile> filtered = new ArrayList<>();
        for (int i = 0; i < files.size(); i++) {
            LbryFile file = files.get(i);
            // remove own claims as well
            if (Lbry.ownClaims != null && Lbry.ownClaims.size() > 0) {
                boolean hasClaim = false;
                for (Claim own : Lbry.ownClaims) {
                    if (own.getClaimId().equalsIgnoreCase(file.getClaimId())) {
                        hasClaim = true;
                    }
                }
                if (hasClaim) {
                    continue;
                }
            }
            if (!Helper.isNullOrEmpty(file.getDownloadPath())) {
                filtered.add(file);
            }
        }
        return filtered;
    }

    public static List<Claim> claimsFromFiles(List<LbryFile> files) {
        List<Claim> claims = new ArrayList<>();
        for (LbryFile file : files) {
            claims.add(file.getClaim());
        }
        return claims;
    }

    public static List<Claim> claimsFromViewHistory(List<ViewHistory> history) {
        List<Claim> claims = new ArrayList<>();
        for (ViewHistory item : history) {
            claims.add(Claim.fromViewHistory(item));
        }
        return claims;
    }

    public static String normalizeChannelName(String channelName) {
        if (Helper.isNullOrEmpty(channelName)) {
            return "";
        }
        if (!channelName.startsWith("@")) {
            return String.format("@%s", channelName);
        }
        return channelName;
    }

    public static int getScaledValue(int value, float scale) {
        return (int) (value * scale + 0.5f);
    }

    public static String makeid(int length) {
        Random random = new Random();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder id = new StringBuilder();
        for (int i = 0; i < length; i++) {
            id.append(chars.charAt(random.nextInt(chars.length())));
        }
        return id.toString();
    }

    public static List<Claim> filterClaimsByBlockedChannels(List<Claim> claims, List<LbryUri> blockedChannels) {
        List<Claim> filtered = new ArrayList<>();
        List<String> blockedChannelClaimIds = new ArrayList<>();
        for (LbryUri uri : blockedChannels) {
            blockedChannelClaimIds.add(uri.getClaimId());
        }
        for (Claim claim : claims) {
            if (blockedChannelClaimIds.contains(claim.getClaimId()) ||
                    (claim.getSigningChannel() != null && blockedChannelClaimIds.contains(claim.getSigningChannel().getClaimId()))) {
                continue;
            }
            filtered.add(claim);
        }
        return filtered;
    }

    public static List<Comment> filterCommentsByBlockedChannels(List<Comment> comments, List<LbryUri> blockedChannels) {
        List<Comment> filtered = new ArrayList<>();
        List<String> blockedChannelClaimIds = new ArrayList<>();
        for (LbryUri uri : blockedChannels) {
            blockedChannelClaimIds.add(uri.getClaimId());
        }
        for (Comment comment : comments) {
            if (comment.getPoster() == null || blockedChannelClaimIds.contains(comment.getPoster().getClaimId())) {
                continue;
            }
            filtered.add(comment);
        }
        return filtered;
    }

    public static List<Claim> filterClaimsByOutpoint(List<Claim> claims) {
        List<Claim> filtered = new ArrayList<>();
        for (Claim claim : claims) {
            String outpoint = String.format("%s:%d", claim.getTxid(), claim.getNout());
            if (LbryioAndroid.getInstance().getInstance().blockedOutpoints.contains(outpoint) || LbryioAndroid.getInstance().getInstance().filteredOutpoints.contains(outpoint)) {
                continue;
            }

            if (claim.getSigningChannel() != null) {
                Claim signingChannel = claim.getSigningChannel();
                String channelOutpoint = String.format("%s:%d", signingChannel.getTxid(), signingChannel.getNout());
                if (LbryioAndroid.getInstance().getInstance().blockedOutpoints.contains(channelOutpoint) || LbryioAndroid.getInstance().getInstance().filteredOutpoints.contains(channelOutpoint)) {
                    continue;
                }
            }

            filtered.add(claim);
        }

        return filtered;
    }

    public static boolean isClaimBlocked(Claim claim) {
        if (claim.getSigningChannel() != null) {
            Claim signingChannel = claim.getSigningChannel();
            String channelOutpoint = String.format("%s:%d", signingChannel.getTxid(), signingChannel.getNout());
            if (LbryioAndroid.getInstance().getInstance().blockedOutpoints.contains(channelOutpoint)) {
                return true;
            }
        }

        String outpoint = String.format("%s:%d", claim.getTxid(), claim.getNout());
        return LbryioAndroid.getInstance().getInstance().blockedOutpoints.contains(outpoint);
    }

    public static Map<String, Object> buildPublishOptions(Claim claim) {
        Map<String, Object> options = new HashMap<>();

        Claim.StreamMetadata metadata = (Claim.StreamMetadata) claim.getValue();
        DecimalFormat amountFormat = new DecimalFormat(Helper.SDK_AMOUNT_FORMAT, new DecimalFormatSymbols(Locale.US));

        options.put("blocking", true);
        options.put("name", claim.getName());
        options.put("bid", amountFormat.format(new BigDecimal(claim.getAmount()).doubleValue()));
        options.put("title", Helper.isNullOrEmpty(claim.getTitle()) ? "" : claim.getTitle());
        options.put("description", Helper.isNullOrEmpty(claim.getDescription()) ? "" : claim.getDescription());
        options.put("thumbnail_url", Helper.isNullOrEmpty(claim.getThumbnailUrl()) ? "" : claim.getThumbnailUrl());

        if (claim.getTags() != null && claim.getTags().size() > 0) {
            options.put("tags", new ArrayList<>(claim.getTags()));
        }
        if (metadata.getFee() != null) {
            options.put("fee_currency", metadata.getFee().getCurrency());
            options.put("fee_amount", amountFormat.format(new BigDecimal(metadata.getFee().getAmount()).doubleValue()));
        }
        if (claim.getSigningChannel() != null) {
            options.put("channel_id", claim.getSigningChannel().getClaimId());
        }
        if (metadata.getLanguages() != null && metadata.getLanguages().size() > 0) {
            options.put("languages", metadata.getLanguages());
        }
        if (!Helper.isNullOrEmpty(metadata.getLicense())) {
            options.put("license", metadata.getLicense());
        }
        if (!Helper.isNullOrEmpty(metadata.getLicenseUrl())) {
            options.put("license_url", metadata.getLicenseUrl());
        }

        if (metadata.getReleaseTime() > 0) {
            options.put("release_time", metadata.getReleaseTime());
        } else if (claim.getTimestamp() > 0) {
            options.put("release_time", claim.getTimestamp());
        } else {
            options.put("release_time", Double.valueOf(Math.floor(System.currentTimeMillis() / 1000.0)).intValue());
        }

        return options;
    }
}
