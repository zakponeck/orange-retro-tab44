package com.zakponeck.retrontab;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.regex.*;
import java.util.zip.GZIPInputStream;
import javax.net.ssl.SSLSocket;

/**
 * Lector propio: la app descarga la pagina ella misma por un SSLSocket
 * propio (TlsCheck.openSocket: SNI correcto, TLS 1.2, ciphers modernos,
 * raices incluidas, nombre verificado) y la muestra como texto limpio.
 * v1.6.0: ya no depende de HttpsURLConnection (en Android 4.4 perdia el
 * SNI y ofrecia ciphers viejos -> DuckDuckGo cortaba el handshake).
 * Si DuckDuckGo falla (TLS, HTTP o reto anti-bot) se busca en Mojeek, y
 * si Mojeek tambien falla, en Wikipedia. Sin cuentas.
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

    static String queryOf(String url) {
        int qi = url.indexOf("q=");
        if (qi < 0) qi = url.indexOf("search=");
        if (qi < 0) return "";
        String q = url.substring(url.indexOf('=', qi) + 1);
        int amp = q.indexOf('&'); if (amp >= 0) q = q.substring(0, amp);
        return q;
    }

    public static Page fetch(String start) throws Exception {
        try {
            return fetchDirect(start);
        } catch (Exception e) {
            String low = start.toLowerCase(Locale.US);
            String q = queryOf(start);
            // Cadena de respaldo del buscador, sin cuentas.
            if (low.contains("duckduckgo.com") && q.length() > 0) {
                try { return fetchDirect("https://www.mojeek.com/search?q=" + q); }
                catch (Exception e2) {
                    return fetchDirect("https://es.m.wikipedia.org/w/index.php?search=" + q);
                }
            }
            if (low.contains("mojeek.com") && q.length() > 0)
                return fetchDirect("https://es.m.wikipedia.org/w/index.php?search=" + q);
            throw e;
        }
    }

    static Page fetchDirect(String start) throws Exception {
        String url = start;
        for (int hop = 0; hop < 6; hop++) {
            URL u = new URL(url);
            if (!"https".equalsIgnoreCase(u.getProtocol()))
                throw new IOException("Solo https en lector propio");
            String host = u.getHost();
            int port = u.getPort() > 0 ? u.getPort() : 443;
            String path = u.getFile().length() == 0 ? "/" : u.getFile();
            SSLSocket sock = TlsCheck.openSocket(host, port, 15000);
            try {
                OutputStream out = sock.getOutputStream();
                String req = "GET " + path + " HTTP/1.1\r\n"
                    + "Host: " + host + "\r\n"
                    + "User-Agent: Mozilla/5.0 (Linux; Android 4.4; SM-T230NU) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/40.0.2214.89 Mobile Safari/537.36\r\n"
                    + "Accept: text/html,application/xhtml+xml,text/plain;q=0.9,*/*;q=0.5\r\n"
                    + "Accept-Language: es-MX,es;q=0.9,en;q=0.6\r\n"
                    + "Accept-Encoding: gzip\r\n"
                    + "Connection: close\r\n\r\n";
                out.write(req.getBytes("ISO-8859-1"));
                out.flush();
                InputStream in = new BufferedInputStream(sock.getInputStream());
                String status = readLine(in);
                if (status == null) throw new IOException("Sin respuesta de " + host);
                Matcher sm = Pattern.compile("HTTP/\\d\\.\\d\\s+(\\d+)").matcher(status);
                int code = sm.find() ? Integer.parseInt(sm.group(1)) : 0;
                Map<String,String> headers = new HashMap<String,String>();
                String line;
                while ((line = readLine(in)) != null && line.length() > 0) {
                    int colon = line.indexOf(':');
                    if (colon > 0) headers.put(line.substring(0, colon).trim().toLowerCase(Locale.US),
                                               line.substring(colon + 1).trim());
                }
                if (code >= 300 && code < 400) {
                    String loc = headers.get("location");
                    if (loc == null) throw new IOException("Redireccion sin destino");
                    url = new URL(u, loc).toString();
                    continue;
                }
                if (code < 200 || code >= 300) throw new IOException("HTTP " + code + " en " + host);
                String type = headers.get("content-type") == null ? "" : headers.get("content-type").toLowerCase(Locale.US);
                if (type.length() > 0 && !type.contains("html") && !type.contains("text") && !type.contains("xml"))
                    throw new IOException("No es pagina de texto (" + type + ")");
                byte[] body = readBody(in, headers);
                if ("gzip".equalsIgnoreCase(headers.get("content-encoding")))
                    body = gunzip(body);
                String charset = "UTF-8";
                Matcher cm = Pattern.compile("charset=([A-Za-z0-9_-]+)").matcher(type);
                if (cm.find()) charset = cm.group(1);
                String html;
                try { html = new String(body, charset); }
                catch (Exception badCharset) { html = new String(body, "UTF-8"); }
                if (url.contains("duckduckgo.com") && isChallenge(html)) {
                    String q = queryOf(url);
                    if (q.length() > 0) {
                        try { return fetchDirect("https://www.mojeek.com/search?q=" + q); }
                        catch (Exception e2) {
                            return fetchDirect("https://es.m.wikipedia.org/w/index.php?search=" + q);
                        }
                    }
                }
                Page pg = parse(html, url);
                pg.url = url;
                return pg;
            } finally {
                try { sock.close(); } catch (Exception ignored) {}
            }
        }
        throw new IOException("Demasiadas redirecciones");
    }

    static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        int c;
        while ((c = in.read()) >= 0) {
            if (c == '\n') break;
            if (c != '\r') b.write(c);
            if (b.size() > 16384) break;
        }
        if (c < 0 && b.size() == 0) return null;
        return new String(b.toByteArray(), "ISO-8859-1");
    }

    static byte[] readBody(InputStream in, Map<String,String> headers) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        String te = headers.get("transfer-encoding");
        if (te != null && te.toLowerCase(Locale.US).contains("chunked")) {
            while (true) {
                String sizeLine = readLine(in);
                if (sizeLine == null) break;
                int semi = sizeLine.indexOf(';');
                if (semi >= 0) sizeLine = sizeLine.substring(0, semi);
                int size;
                try { size = Integer.parseInt(sizeLine.trim(), 16); }
                catch (Exception e) { break; }
                if (size <= 0) { // trailers hasta linea vacia
                    String t; while ((t = readLine(in)) != null && t.length() > 0) {}
                    break;
                }
                copyN(in, bos, size);
                readLine(in); // CRLF tras el chunk
                if (bos.size() > 2500000) break;
            }
        } else {
            long len = -1;
            try { if (headers.get("content-length") != null) len = Long.parseLong(headers.get("content-length")); }
            catch (Exception ignored) {}
            if (len >= 0) copyN(in, bos, (int) Math.min(len, 2500000L));
            else {
                byte[] buf = new byte[16384]; int r;
                while ((r = in.read(buf)) > 0) {
                    bos.write(buf, 0, r);
                    if (bos.size() > 2500000) break;
                }
            }
        }
        return bos.toByteArray();
    }

    static void copyN(InputStream in, ByteArrayOutputStream bos, int n) throws IOException {
        byte[] buf = new byte[16384];
        int left = n;
        while (left > 0) {
            int r = in.read(buf, 0, Math.min(buf.length, left));
            if (r < 0) break;
            bos.write(buf, 0, r);
            left -= r;
        }
    }

    static byte[] gunzip(byte[] body) throws IOException {
        GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(body));
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[16384]; int r;
        while ((r = gz.read(buf)) > 0) {
            bos.write(buf, 0, r);
            if (bos.size() > 2500000) break;
        }
        gz.close();
        return bos.toByteArray();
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
