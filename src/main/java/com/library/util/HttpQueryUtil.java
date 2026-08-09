package com.library.util;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility for parsing HTTP request URI query strings into key-value parameter maps.
 */
public class HttpQueryUtil {

    public static Map<String, String> parseQueryParams(URI uri) {
        Map<String, String> params = new HashMap<>();
        if (uri == null) return params;
        String query = uri.getRawQuery();
        if (query == null || query.isEmpty()) {
            return params;
        }

        for (String param : query.split("&")) {
            String[] entry = param.split("=", 2);
            if (entry.length == 2) {
                params.put(
                    URLDecoder.decode(entry[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(entry[1], StandardCharsets.UTF_8)
                );
            } else if (entry.length == 1 && !entry[0].isEmpty()) {
                params.put(
                    URLDecoder.decode(entry[0], StandardCharsets.UTF_8),
                    ""
                );
            }
        }
        return params;
    }
}
