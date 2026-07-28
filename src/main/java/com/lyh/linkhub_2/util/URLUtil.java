package com.lyh.linkhub_2.util;

import com.lyh.linkhub_2.pojo.LinkRecord;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Component;

@Component
public class URLUtil {
    public LinkRecord getURLMetadata(String url) {
        LinkRecord record = new LinkRecord();
        record.setUrl(url);

        try {
            URL targetUrl = new URL(url);
            HttpURLConnection connection = (HttpURLConnection) targetUrl.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                String line;
                StringBuilder content = new StringBuilder();
                while ((line = reader.readLine()) != null) {
                    content.append(line);
                }
                reader.close();

                String title = extractTitle(content.toString());
                record.setTitle(title);
            }
        } catch (Exception e) {
            record.setTitle(url);
        }

        return record;
    }

    private String extractTitle(String html) {
        if (html == null || html.isEmpty()) {
            return null;
        }

        int titleStart = html.toLowerCase().indexOf("<title>");
        if (titleStart == -1) {
            return null;
        }

        titleStart += 7;
        int titleEnd = html.toLowerCase().indexOf("</title>", titleStart);
        if (titleEnd == -1) {
            return null;
        }

        String title = html.substring(titleStart, titleEnd).trim();
        if (title.isEmpty()) {
            return null;
        }

        try {
            title = java.net.URLDecoder.decode(title, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            title = java.net.URLDecoder.decode(title);
        }

        return title;
    }
}
