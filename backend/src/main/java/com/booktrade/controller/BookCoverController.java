package com.booktrade.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.OutputStream;
import javax.imageio.ImageIO;

@RestController
@RequestMapping("/api/book/cover")
public class BookCoverController {

    private static final String[] COLORS = {
        "#FF6B9D", "#C084FC", "#6EE7B7", "#FBBF24",
        "#60A5FA", "#F472B6", "#34D399", "#A78BFA",
        "#FB923C", "#38BDF8", "#A3E635", "#F87171"
    };

    @GetMapping("/{id}")
    public void getCover(@PathVariable Long id,
                         @RequestParam(required = false) String title,
                         HttpServletResponse response) {
        try {
            String text = (title != null && !title.isEmpty()) ? title : "Book #" + id;
            int colorIdx = (int) ((id - 1) % COLORS.length);
            Color bgColor = Color.decode(COLORS[colorIdx]);

            int w = 300, h = 400;
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();

            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g.setColor(bgColor);
            g.fillRoundRect(0, 0, w, h, 20, 20);

            g.setColor(new Color(255, 255, 255, 40));
            g.setFont(new Font("SansSerif", Font.BOLD, 120));
            FontMetrics fm = g.getFontMetrics();
            String emoji = getEmoji(id);
            int emojiW = fm.stringWidth(emoji);
            g.drawString(emoji, (w - emojiW) / 2, h / 2 - 20);

            g.setColor(Color.WHITE);
            Font titleFont = new Font("Microsoft YaHei", Font.BOLD, 22);
            g.setFont(titleFont);
            fm = g.getFontMetrics();

            String[] lines = wrapText(text, fm, w - 40);
            int y = h / 2 + 50;
            for (String line : lines) {
                int lineW = fm.stringWidth(line);
                g.drawString(line, (w - lineW) / 2, y);
                y += 30;
            }

            g.setColor(new Color(255, 255, 255, 60));
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g.drawString("Campus Book Trading", 20, h - 20);

            g.dispose();

            response.setContentType("image/png");
            response.setHeader("Cache-Control", "public, max-age=86400");
            try (OutputStream out = response.getOutputStream()) {
                ImageIO.write(img, "png", out);
            }
        } catch (Exception e) {
            response.setStatus(500);
        }
    }

    private String getEmoji(long id) {
        String[] emojis = {"📐", "📊", "💻", "📡", "🔧", "📖", "📘", "📙", "📕", "📗", "📓", "📔"};
        return emojis[(int) ((id - 1) % emojis.length)];
    }

    private String[] wrapText(String text, FontMetrics fm, int maxWidth) {
        if (fm.stringWidth(text) <= maxWidth) return new String[]{text};
        StringBuilder line = new StringBuilder();
        java.util.List<String> lines = new java.util.ArrayList<>();
        for (char c : text.toCharArray()) {
            if (fm.stringWidth(line.toString() + c) > maxWidth) {
                lines.add(line.toString());
                line = new StringBuilder();
            }
            line.append(c);
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines.toArray(new String[0]);
    }
}
