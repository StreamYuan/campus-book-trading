package com.booktrade.controller;

import com.booktrade.mapper.BookMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/book")
@RequiredArgsConstructor
public class BookCoverController {

    private final BookMapper bookMapper;

    private static final List<String> COLORS = List.of(
            "#4A90D9", "#E85D75", "#6C5CE7", "#00B894", "#FDCB6E",
            "#E17055", "#0984E3", "#D63031", "#00CEC9", "#FD79A8",
            "#636E72", "#A29BFE", "#55EFC4", "#74B9FF", "#FAB1A0",
            "#81ECEC", "#DFE6E9", "#FFEAA7", "#B2BEC3", "#F8A5C2"
    );

    @GetMapping("/cover/{id}")
    public ResponseEntity<byte[]> getCover(@PathVariable Long id) {
        var svg = generateCoverSvg(id);
        var headers = new HttpHeaders();
        headers.setContentType(new MediaType("image", "svg+xml"));
        headers.setCacheControl("public, max-age=86400");
        return new ResponseEntity<>(svg.getBytes(StandardCharsets.UTF_8), headers, HttpStatus.OK);
    }

    private String generateCoverSvg(Long id) {
        var bookInfo = getBookInfo(id);
        var title = bookInfo[0];
        var author = bookInfo[1];
        var publisher = bookInfo[2];

        var colorIndex = (int) (Math.abs(id * 7 + title.hashCode()) % COLORS.size());
        var bgColor = COLORS.get(colorIndex);
        var darkerColor = darken(bgColor, 0.15);

        var lines = wrapText(title, 12);
        var titleY = 200 - (lines.size() - 1) * 18;
        var titleLines = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            titleLines.append(String.format(
                    "<text x=\"150\" y=\"%d\" text-anchor=\"middle\" font-family=\"Microsoft YaHei, SimHei, sans-serif\" font-size=\"28\" font-weight=\"bold\" fill=\"white\">%s</text>",
                    titleY + i * 38, escapeXml(lines.get(i))));
        }

        var authorY = titleY + lines.size() * 38 + 20;

        return String.format("""
                <svg xmlns="http://www.w3.org/2000/svg" width="300" height="400" viewBox="0 0 300 400">
                  <defs>
                    <linearGradient id="bg" x1="0%%" y1="0%%" x2="100%%" y2="100%%">
                      <stop offset="0%%" stop-color="%s"/>
                      <stop offset="100%%" stop-color="%s"/>
                    </linearGradient>
                  </defs>
                  <rect width="300" height="400" rx="8" fill="url(#bg)"/>
                  <rect x="20" y="20" width="260" height="360" rx="4" fill="none" stroke="rgba(255,255,255,0.3)" stroke-width="1"/>
                  <rect x="30" y="30" width="240" height="340" rx="2" fill="none" stroke="rgba(255,255,255,0.15)" stroke-width="1"/>
                  <circle cx="150" cy="110" r="40" fill="rgba(255,255,255,0.12)"/>
                  <text x="150" y="118" text-anchor="middle" font-family="serif" font-size="32" fill="rgba(255,255,255,0.6)">📖</text>
                  %s
                  <text x="150" y="%d" text-anchor="middle" font-family="Microsoft YaHei, SimHei, sans-serif" font-size="14" fill="rgba(255,255,255,0.8)">%s</text>
                  <text x="150" y="%d" text-anchor="middle" font-family="Microsoft YaHei, SimHei, sans-serif" font-size="12" fill="rgba(255,255,255,0.55)">%s</text>
                  <line x1="80" y1="%d" x2="220" y2="%d" stroke="rgba(255,255,255,0.2)" stroke-width="1"/>
                  <text x="150" y="%d" text-anchor="middle" font-family="Microsoft YaHei, SimHei, sans-serif" font-size="11" fill="rgba(255,255,255,0.4)">校园二手书交易平台</text>
                </svg>""",
                bgColor, darkerColor,
                titleLines,
                authorY, escapeXml(author),
                authorY + 22, escapeXml(publisher),
                authorY + 40, authorY + 40,
                authorY + 62);
    }

    private String[] getBookInfo(Long id) {
        var book = bookMapper.selectById(id);
        if (book != null) {
            var author = book.getAuthor() != null ? book.getAuthor() : "未知作者";
            var publisher = book.getPublisher() != null ? book.getPublisher() : "未知出版社";
            return new String[]{book.getBookName(), author, publisher};
        }
        return new String[]{"未知图书", "未知作者", "未知出版社"};
    }

    private List<String> wrapText(String text, int maxChars) {
        if (text.length() <= maxChars) return List.of(text);
        var mid = text.length() / 2;
        for (int i = mid; i < text.length(); i++) {
            if (text.charAt(i) == '（' || text.charAt(i) == '(' || text.charAt(i) == ' ') {
                return List.of(text.substring(0, i), text.substring(i));
            }
        }
        return List.of(text.substring(0, maxChars), text.substring(maxChars));
    }

    private String escapeXml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    private String darken(String hex, double factor) {
        int r = Integer.parseInt(hex.substring(1, 3), 16);
        int g = Integer.parseInt(hex.substring(3, 5), 16);
        int b = Integer.parseInt(hex.substring(5, 7), 16);
        r = (int) (r * (1 - factor));
        g = (int) (g * (1 - factor));
        b = (int) (b * (1 - factor));
        return String.format("#%02X%02X%02X", r, g, b);
    }
}
