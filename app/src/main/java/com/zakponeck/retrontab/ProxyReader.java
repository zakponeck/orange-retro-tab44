package com.zakponeck.retrontab;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.regex.*;
import java.util.zip.GZIPInputStream;
import javax.net.ssl.HttpsURLConnection;

/**
 * Lector propio ("proxy lector"): la app descarga la pagina ella misma con
 * TLS moderno (raices incluidas, TlsCheck) y la muestra como texto limpio
 * con enlaces tocables. Asi Wikipedia y DuckDuckGo abren en Android 4.4
 * aunque el motor WebView viejo los deje en blanco. Sin cuentas.
 */
public class ProxyReader {
    public static class Page {
        public String url = "", title = "", text = "";
        public List<String[]> links = new ArrayList<String[]>(); // {texto, url}
    }

    public static boolean isProxyHost(String u) {
        if (u == null) return false;
        String s = u.toLowerCase(Locale.US);
        return s.contains("wikipedia.org") || s.contains("wiktionary.org")
            || s.contains("duckduckgo.com") || s.contains("gutenberg.org")
            || s.contains("mojeek.com") || s.contains("bbc.com") || s.contains("bbc.co.uk");
    }

    public static Page fetch(String start) throws Exception {
        String url = start;
        for (int hop = 0; hop < 6; hop++) {
            HttpsURLConnection c;
            if (url.toLowerCase(Locale.US).startsWith("https://")) {
                c = TlsCheck.open(url);
            } else {
                throw new IOException("Solo https en lector propio");
            }
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 4.4; SM-T230NU) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/40.0.2214.89 Mobile Safari/537.36");
            c.setRequestProperty("Accept", "text/html,application/xhtml+xml,text/plain;q=0.9,*/*;q=0.5");
            c.setRequestProperty("Accept-Language", "es-MX,es;q=0.9,en;q=0.6");
            c.setRequestProperty("Accept-Encoding", "gzip");
            int code = c.getResponseCode();
            if (code >= 300 && code < 400) {
                String loc = c.getHeaderField("Location");
                c.disconnect();
                if (loc == null) throw new IOException("Redireccion sin destino");
                url = new URL(new URL(url), loc).toString();
                continue;
            }
            if (code < 200 || code >= 300) { c.disconnect(); throw new IOException("HTTP " + code); }
            String type = c.getContentType() == null ? "" : c.getContentType().toLowerCase(Locale.US);
            if (type.length() > 0 && !type.contains("html") && !type.contains("text") && !type.contains("xml")) {
                c.disconnect(); throw new IOException("No es pagina de texto (" + type + ")");
            }
            InputStream in = c.getInputStream();
            if ("gzip".equalsIgnoreCase(c.getContentEncoding())) in = new GZIPInputStream(in);
            String charset = "UTF-8";
            Matcher cm = Pattern.compile("charset=([A-Za-z0-9_-]+)").matcher(type);
            if (cm.find()) charset = cm.group(1);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[16384]; int r; int total = 0;
            while ((r = in.read(buf)) > 0) {
                total += r;
                if (total > 2500000) break; // tableta ligera: no bajar paginas enormes
                bos.write(buf, 0, r);
            }
            in.close(); c.disconnect();
            String html = new String(bos.toByteArray(), charset);
            if (url.contains("duckduckgo.com") && isChallenge(html)) {
                String q = "";
                int qi = url.indexOf("q=");
                if (qi >= 0) { q = url.substring(qi + 2); int amp = q.indexOf('&'); if (amp >= 0) q = q.substring(0, amp); }
                return fetch("https://www.mojeek.com/search?q=" + q);
            }
            Page p = parse(html, url);
            p.url = url;
            return p;
        }
        throw new IOException("Demasiadas redirecciones");
    }

    public static boolean isChallenge(String html) {
        String s = html == null ? "" : html.toLowerCase(Locale.US);
        return s.contains("bots use duckduckgo") || s.contains("confirm this search was made by a human");
    }

    public static Page parse(String html, String base) {
        Page p = new Page(); p.url = base;
        String s = html == null ? "" : html;
        Matcher tm = Pattern.compile("(?is)<title[^>]*>(.*?)</title>").matcher(s);
        if (tm.find()) p.title = clean(decode(stripTags(tm.group(1))));
        // Quitar bloques que no son contenido.
        s = s.replaceAll("(?is)<script.*?</script>", " ");
        s = s.replaceAll("(?is)<style.*?</style>", " ");
        s = s.replaceAll("(?is)<noscript.*?</noscript>", " ");
        s = s.replaceAll("(?is)<svg.*?</svg>", " ");
        s = s.replaceAll("(?is)<!--.*?-->", " ");
        // Enlaces (antes de quitar etiquetas).
        Matcher lm = Pattern.compile("(?is)<a\\s[^>]*href\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)')[^>]*>(.*?)</a>").matcher(s);
        Set<String> seen = new HashSet<String>();
        while (lm.find() && p.links.size() < 80) {
            String href = lm.group(1) != null ? lm.group(1) : lm.group(2);
            String txt = clean(decode(stripTags(lm.group(3))));
            if (href == null || txt.length() < 2 || txt.length() > 140) continue;
            String abs = resolve(base, decode(href.trim()));
            if (abs == null || !abs.toLowerCase(Locale.US).startsWith("https://")) continue;
            if (abs.contains("#") && abs.substring(0, abs.indexOf('#')).equals(base)) continue;
            String key = txt + "|" + abs;
            if (seen.add(key)) p.links.add(new String[]{txt, abs});
        }
        // Texto: bloques a saltos de linea.
        String t = s;
        t = t.replaceAll("(?i)<br\\s*/?>", "\n");
        t = t.replaceAll("(?i)</(p|div|li|tr|h[1-6]|section|article|header|footer|blockquote|pre|table|ul|ol)>", "\n");
        t = t.replaceAll("(?i)<li[^>]*>", "\n• ");
        t = t.replaceAll("(?i)<h[1-6][^>]*>", "\n\n## ");
        t = stripTags(t);
        t = decode(t);
        t = t.replace('\u00A0', ' ');
        StringBuilder out = new StringBuilder();
        for (String line : t.split("\n")) {
            String ln = line.replaceAll("[ \\t]+", " ").trim();
            if (ln.length() == 0) {
                if (out.length() > 0 && !out.toString().endsWith("\n\n")) out.append("\n");
                continue;
            }
            out.append(ln).append("\n");
            if (out.length() > 80000) break;
        }
        p.text = out.toString().trim();
        if (p.title.length() == 0 && p.text.length() > 0) {
            String first = p.text.split("\n")[0];
            p.title = first.length() > 90 ? first.substring(0, 90) : first;
        }
        return p;
    }

    static String resolve(String base, String href) {
        try {
            if (href.startsWith("#") || href.toLowerCase(Locale.US).startsWith("javascript:")
                || href.toLowerCase(Locale.US).startsWith("mailto:") || href.toLowerCase(Locale.US).startsWith("tel:")) return null;
            String abs = new URL(new URL(base), href).toString();
            // DuckDuckGo envuelve resultados en //duckduckgo.com/l/?uddg=<url>
            int i = abs.indexOf("uddg=");
            if (i >= 0) {
                String enc = abs.substring(i + 5);
                int amp = enc.indexOf('&'); if (amp >= 0) enc = enc.substring(0, amp);
                abs = URLDecoder.decode(enc, "UTF-8");
            }
            return abs;
        } catch (Exception e) { return null; }
    }

    static String stripTags(String s) { return s.replaceAll("(?s)<[^>]+>", " "); }
    static String clean(String s) { return s.replaceAll("\\s+", " ").trim(); }

    static String decode(String s) {
        if (s == null) return "";
        String r = s.replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<")
            .replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'")
            .replace("&#39;", "'").replace("&iexcl;", "¡").replace("&iquest;", "¿")
            .replace("&aacute;", "á").replace("&eacute;", "é").replace("&iacute;", "í")
            .replace("&oacute;", "ó").replace("&uacute;", "ú").replace("&ntilde;", "ñ")
            .replace("&Aacute;", "Á").replace("&Eacute;", "É").replace("&Iacute;", "Í")
            .replace("&Oacute;", "Ó").replace("&Uacute;", "Ú").replace("&Ntilde;", "Ñ")
            .replace("&uuml;", "ü").replace("&hellip;", "…").replace("&mdash;", "—")
            .replace("&ndash;", "–").replace("&laquo;", "«").replace("&raquo;", "»");
        Matcher m = Pattern.compile("&#(x[0-9a-fA-F]+|[0-9]+);").matcher(r);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            try {
                String g = m.group(1);
                int cp = g.startsWith("x") ? Integer.parseInt(g.substring(1), 16) : Integer.parseInt(g);
                m.appendReplacement(sb, Matcher.quoteReplacement(String.valueOf((char) cp)));
            } catch (Exception e) { m.appendReplacement(sb, " "); }
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
