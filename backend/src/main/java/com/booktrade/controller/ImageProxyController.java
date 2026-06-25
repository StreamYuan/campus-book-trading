package com.booktrade.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;

@RestController
@RequestMapping("/api/image")
public class ImageProxyController {

    @GetMapping("/proxy")
    public void proxy(@RequestParam String url, HttpServletResponse response) {
        try {
            URI uri = URI.create(url);
            HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Referer", "https://book.douban.com/");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            String contentType = conn.getContentType();
            if (contentType != null) {
                response.setContentType(contentType);
            }
            response.setHeader("Cache-Control", "public, max-age=86400");

            try (InputStream in = conn.getInputStream()) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    response.getOutputStream().write(buf, 0, n);
                }
            }
        } catch (Exception e) {
            response.setStatus(404);
        }
    }
}
