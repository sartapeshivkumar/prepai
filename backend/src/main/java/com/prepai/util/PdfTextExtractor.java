package com.prepai.util;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.InflaterInputStream;
import java.io.ByteArrayInputStream;

/**
 * Lightweight pure-Java PDF text extractor supporting uncompressed and FlateDecode
 * content streams with literal string (...) and TJ/Tj operators.
 * Gracefully handles plain text / UTF-8 uploads and returns readable output.
 */
public final class PdfTextExtractor {

    private static final Pattern STREAM_PATTERN = Pattern.compile("stream\\r?\\n([\\s\\S]*?)\\r?\\nendstream");
    private static final Pattern LITERAL_STRING_PATTERN = Pattern.compile("\\(([^()\\\\]*(?:\\\\.[^()\\\\]*)*)\\)");

    private PdfTextExtractor() {}

    public static String extractText(byte[] bytes, String fileName) {
        if (bytes == null || bytes.length == 0) {
            return "";
        }

        String lowerName = fileName == null ? "" : fileName.toLowerCase();
        if (lowerName.endsWith(".txt") || lowerName.endsWith(".md")) {
            return cleanWhitespace(new String(bytes, StandardCharsets.UTF_8));
        }

        StringBuilder extracted = new StringBuilder();
        String rawLatin1 = new String(bytes, StandardCharsets.ISO_8859_1);

        if (!rawLatin1.startsWith("%PDF")) {
            return cleanWhitespace(new String(bytes, StandardCharsets.UTF_8));
        }

        // First scan decompressed FlateDecode streams
        int searchFrom = 0;
        while (true) {
            int streamIdx = rawLatin1.indexOf("stream", searchFrom);
            if (streamIdx < 0) break;
            int dataStart = streamIdx + 6;
            if (dataStart < bytes.length && bytes[dataStart] == '\r') dataStart++;
            if (dataStart < bytes.length && bytes[dataStart] == '\n') dataStart++;

            int endIdx = rawLatin1.indexOf("endstream", dataStart);
            if (endIdx < 0) break;

            int dataEnd = endIdx;
            while (dataEnd > dataStart && (bytes[dataEnd - 1] == '\n' || bytes[dataEnd - 1] == '\r')) {
                dataEnd--;
            }

            byte[] chunk = new byte[Math.max(0, dataEnd - dataStart)];
            System.arraycopy(bytes, dataStart, chunk, 0, chunk.length);

            String decoded = tryInflate(chunk);
            if (decoded == null) {
                decoded = new String(chunk, StandardCharsets.ISO_8859_1);
            }
            extractStringsFromPdfBlock(decoded, extracted);
            searchFrom = endIdx + 9;
        }

        // Fallback regex if stream boundaries were non-standard
        if (extracted.length() < 40) {
            Matcher matcher = STREAM_PATTERN.matcher(rawLatin1);
            while (matcher.find()) {
                extractStringsFromPdfBlock(matcher.group(1), extracted);
            }
        }

        // Final fallback: printable ASCII extraction from raw bytes
        String result = cleanWhitespace(extracted.toString());
        if (result.length() < 30) {
            result = extractPrintableFallback(rawLatin1);
        }
        return result;
    }

    private static String tryInflate(byte[] compressed) {
        try (InflaterInputStream iis = new InflaterInputStream(new ByteArrayInputStream(compressed));
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int len;
            int total = 0;
            while ((len = iis.read(buf)) != -1) {
                out.write(buf, 0, len);
                total += len;
                if (total > 2_000_000) break;
            }
            return out.toString(StandardCharsets.ISO_8859_1);
        } catch (Exception e) {
            return null;
        }
    }

    private static void extractStringsFromPdfBlock(String block, StringBuilder out) {
        if (block == null || (!block.contains("Tj") && !block.contains("TJ") && !block.contains("BT"))) {
            return;
        }
        Matcher m = LITERAL_STRING_PATTERN.matcher(block);
        while (m.find()) {
            String token = unescapePdfString(m.group(1));
            if (containsReadableChars(token)) {
                out.append(token).append(' ');
            }
        }
        out.append('\n');
    }

    private static String unescapePdfString(String s) {
        return s.replace("\\n", "\n")
                .replace("\\r", " ")
                .replace("\\t", " ")
                .replace("\\(", "(")
                .replace("\\)", ")")
                .replace("\\\\", "\\");
    }

    private static boolean containsReadableChars(String s) {
        int alphaNum = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetterOrDigit(c)) alphaNum++;
        }
        return alphaNum >= 1;
    }

    private static String extractPrintableFallback(String raw) {
        StringBuilder sb = new StringBuilder();
        String[] tokens = raw.split("[^A-Za-z0-9@._+#/:-]+");
        for (String t : tokens) {
            if (t.length() >= 3 && t.length() <= 40 && !isPdfNoise(t)) {
                sb.append(t).append(' ');
            }
            if (sb.length() > 15000) break;
        }
        return cleanWhitespace(sb.toString());
    }

    private static boolean isPdfNoise(String t) {
        return t.matches("^(obj|endobj|stream|endstream|xref|trailer|startxref|Font|Type|Page|Pages|Catalog|Length|Filter|FlateDecode|Parent|Kids|MediaBox|Resources|ProcSet|ExtGState|Contents)$");
    }

    private static String cleanWhitespace(String input) {
        return input.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", " ")
                .replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
