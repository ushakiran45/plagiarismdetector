import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
public class WebScraper {
    public static List<String> extractsearchqueries(String text) {
        List<String> queries = new java.util.ArrayList<>();
        String[] sentences = text.split("[.!?\n]");
        java.util.Arrays.sort(sentences, (a, b) -> Integer.compare(b.trim().length(), a.trim().length()));
        for (int i = 0; i < Math.min(3, sentences.length); i++) {
            String s = sentences[i].trim();
            if (s.length() > 20) {
                String[] words = s.split("\\s+");
                StringBuilder q = new StringBuilder();
                for (int j = 0; j < Math.min(15, words.length); j++) {
                    q.append(words[j]).append(" ");
                }
                queries.add(q.toString().trim());
            }
        }
        if (queries.isEmpty() && text.length() > 0) {
            String[] words = text.split("\\s+");
            StringBuilder q = new StringBuilder();
            for (int j = 0; j < Math.min(15, words.length); j++) {
                q.append(words[j]).append(" ");
            }
            queries.add(q.toString().trim());
        }
        return queries;
    }
    public static List<String> performdynamicsearch(String text) {
        Set<String> urls = new java.util.LinkedHashSet<>();
        List<String> queries = extractsearchqueries(text);
        for (String query : queries) {
            if (urls.size() >= 5) break;
            int retries = 2;
            while (retries > 0) {
                try {
                    String encodedquery = URLEncoder.encode(query, StandardCharsets.UTF_8.toString());
                    String searchurl = "https://www.mojeek.com/search?q=" + encodedquery;
                    URI uri = URI.create(searchurl);
                    URL url = uri.toURL();
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
                    conn.setRequestProperty("Accept-Language", "en-US,en;q=0.9");
                    conn.setConnectTimeout(8000);
                    conn.setReadTimeout(8000);
                    int code = conn.getResponseCode();
                    if (code == 200) {
                        StringBuilder sb = new StringBuilder();
                        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                            String line;
                            while ((line = br.readLine()) != null) sb.append(line).append(" ");
                        }
                        String html = sb.toString();
                        boolean found = false;
                        java.util.regex.Pattern p = java.util.regex.Pattern.compile("href=\"(http[^\"]+)\"");
                        java.util.regex.Matcher m = p.matcher(html);
                        while (m.find() && urls.size() < 10) {
                            String foundurl = m.group(1);
                            if (!foundurl.contains("mojeek.com") && !foundurl.contains("w3.org") && !foundurl.contains("schema.org") && !foundurl.contains("mastodon.social")) {
                                urls.add(foundurl);
                                found = true;
                            }
                        }
                        if (found) {
                            break;
                        }
                    }
                    Thread.sleep(1000);
                } catch (Exception e) {
                }
                retries--;
            }
        }
        if (urls.size() < 5) {
            String[] fallbacks = {
                "https://en.wikipedia.org/wiki/Algorithm",
                "https://en.wikipedia.org/wiki/Data_structure",
                "https://en.wikipedia.org/wiki/Plagiarism",
                "https://en.wikipedia.org/wiki/Artificial_intelligence",
                "https://en.wikipedia.org/wiki/Machine_learning"
            };
            for (String fallback : fallbacks) {
                urls.add(fallback);
                if (urls.size() >= 5) break;
            }
        }
        return new java.util.ArrayList<>(urls);
    }
    public static String fetchfromurl(String urlstr) throws Exception {
        if (!urlstr.startsWith("http://") && !urlstr.startsWith("https://")) {
            urlstr = "https://" + urlstr;
        }
        URI uri = URI.create(urlstr);
        URL url = uri.toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(10000);
        conn.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
        int code = conn.getResponseCode();
        if (code != 200)
            throw new Exception("HTTP " + code + " from server.");
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null)
                sb.append(line).append(" ");
        }
        String html = sb.toString();
        html = html.replaceAll("(?i)<(script|style)[^>]*>[\\s\\S]*?</(script|style)>", " ");
        html = html.replaceAll("<[^>]+>", " ");
        html = html.replaceAll("&nbsp;", " ")
                .replaceAll("&amp;", "&")
                .replaceAll("&lt;", "<")
                .replaceAll("&gt;", ">")
                .replaceAll("&[a-z]+;", " ");
        html = html.replaceAll("\\s+", " ").trim();
        return html;
    }
}
