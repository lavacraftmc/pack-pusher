package com.agentdid127.packPusher.http;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiUtil {

    public static final HttpClient CLIENT = HttpClient
            .newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .build();

    public static Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    protected static String fetch(String url) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).build();

        HttpResponse<String> res = ApiUtil.CLIENT.send(req, HttpResponse.BodyHandlers.ofString());

        final int status = res.statusCode();
        if (status != 200) throw new IOException("Request failed! Status: " + status);
        return res.body().trim();
    }
}
