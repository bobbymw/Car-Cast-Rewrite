package com.weinmann.ccr.itunes;

import com.google.gson.annotations.SerializedName;
import java.util.List;

@SuppressWarnings("unused")
public class ITunesSearchResponse {

    @SerializedName("results")
    public List<ITunesPodcastResult> results;

    @SuppressWarnings("unused")
    public static class ITunesPodcastResult {
        @SerializedName("collectionName")
        public String title;

        @SerializedName("feedUrl")
        public String feedUrl;
    }
}
