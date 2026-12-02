package com.agentdid127.packPusher.http;

import java.io.IOException;

import com.agentdid127.packPusher.ModConfig;
import com.agentdid127.packPusher.PackPusher;
import com.google.gson.annotations.SerializedName;

/**
 * Github Releases API handler.
 * Uses the Releases of my Resource Pack Converter.
 */
public class GithubReleaseApi {


    /**
     * A Specific release version.
     */
    public class Release {
        String url;
        String name;
        @SerializedName("tag_name")
        String tagName;
        String body;
        Asset[] assets;
    } // Release

    /**
     * A Specific Asset that can be downloaded.
     */
    public class Asset {
        String url;
        long id;
        String name;
        @SerializedName("content_type")
        String contentType;
        @SerializedName("created_at")
        String createdAt;
        @SerializedName("updated_at")
        String updatedAt;
        @SerializedName("download_count")
        long downloadCount;
        @SerializedName("digest")
        String digest;
        @SerializedName("browser_download_url")
        String browserDownloadUrl;

        public String getBrowserDownloadUrl() {
            return browserDownloadUrl;
        }

        public String getDigest() {
            return digest;
        }
    } // Asset

    private static String ENDPOINT() {
        return "https://api.github.com/repos/"
                + ModConfig.INSTANCE.GithubUser + "/"
                + ModConfig.INSTANCE.GithubRepo + "/releases";
    }

    /**
     * Returns a found Manifest, or an empty optional.
     * @return An optional MCVersionManifest.
     */
    public static Release[] gatherReleases() {
        try {
            String json = ApiUtil.fetch(ENDPOINT());
            Release[] result = ApiUtil.GSON.fromJson(json, Release[].class);
            return result;
        } catch (IllegalArgumentException | IOException | InterruptedException e) {
            return null;
        } // try
    } // buildManifest


    public static Asset getLatest() {
        Release[] releases = gatherReleases();
        assert releases != null;
        return releases.length > 0 ? releases[0].assets[0] : null;
    }

} // GithubReleaseApi