package com.zakponeck.retrontab;
import java.io.*;
import java.net.*;
import java.security.*;
import java.security.cert.*;
import java.util.*;
import javax.net.ssl.*;

/**
 * Android 4.4 ships an old root store and does not enable TLS 1.2 by default.
 * We validate servers ourselves against a bundled modern root bundle
 * (assets/ca-roots.pem) plus hostname verification. No accounts involved.
 *
 * v1.6.0 fix (DuckDuckGo "sslv3 alert handshake failure" on the tablet):
 * the old code enabled EVERY supported cipher suite (RC4, DES/3DES, MD5,
 * EXPORT, NULL, anon-DH...) and TLSv1/1.1/1.2 together, and the SNI host
 * was lost because HttpsURLConnection creates the socket with the no-host
 * createSocket() overload. Modern servers reject that ClientHello. Now:
 *  - TLSv1.2 only (retry once with TLSv1.1 added only if 1.2 fails),
 *  - a curated modern cipher list (ECDHE/DHE + AES-GCM/CBC-SHA), filtered
 *    to what the device actually supports, weak suites never offered,
 *  - SNI always set explicitly for the real host before connect/handshake,
 *  - the reader opens its own SSLSocket (openSocket) so host, SNI, ciphers
 *    and hostname verification are all under our control on API 19.
 * Conscrypt was not bundled: KitKat already supports TLS 1.2 + ECDHE-GCM,
 * it was just offered badly; a native Conscrypt would add MBs and risk.
 */
public class TlsCheck {
    private static SSLSocketFactory factory;
    private static final Map<String,Long> okHosts = new HashMap<String,Long>();
    private static final long CACHE_MS = 10*60*1000L;

    /** Modern suites, best first. Filtered against device support at runtime. */
    static final String[] MODERN_CIPHERS = {
        "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256",
        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
        "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384",
        "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384",
        "TLS_ECDHE_ECDSA_WITH_CHACHA20_POLY1305_SHA256",
        "TLS_ECDHE_RSA_WITH_CHACHA20_POLY1305_SHA256",
        "TLS_ECDHE_ECDSA_WITH_AES_128_CBC_SHA256",
        "TLS_ECDHE_RSA_WITH_AES_128_CBC_SHA256",
        "TLS_ECDHE_ECDSA_WITH_AES_128_CBC_SHA",
        "TLS_ECDHE_RSA_WITH_AES_128_CBC_SHA",
        "TLS_ECDHE_ECDSA_WITH_AES_256_CBC_SHA",
        "TLS_ECDHE_RSA_WITH_AES_256_CBC_SHA",
        "TLS_DHE_RSA_WITH_AES_128_GCM_SHA256",
        "TLS_DHE_RSA_WITH_AES_256_GCM_SHA384",
        "TLS_DHE_RSA_WITH_AES_128_CBC_SHA",
        "TLS_DHE_RSA_WITH_AES_256_CBC_SHA",
        "TLS_RSA_WITH_AES_128_GCM_SHA256",
        "TLS_RSA_WITH_AES_256_GCM_SHA384",
        "TLS_RSA_WITH_AES_128_CBC_SHA",
        "TLS_RSA_WITH_AES_256_CBC_SHA"
    };

    /** Curated list intersected with supported; never weak suites. */
    public static String[] pickCiphers(String[] supported) {
        Set<String> sup = new HashSet<String>(Arrays.asList(supported == null ? new String[0] : supported));
        List<String> use = new ArrayList<String>();
        for (String c : MODERN_CIPHERS) if (sup.contains(c)) use.add(c);
        if (use.isEmpty() && supported != null) {
            // Last resort: any supported suite that is not obviously weak.
            for (String c : supported) {
                String u = c.toUpperCase(Locale.US);
                if (u.contains("RC4") || u.contains("DES") || u.contains("MD5")
                    || u.contains("EXPORT") || u.contains("NULL") || u.contains("ANON")) continue;
                use.add(c);
            }
        }
        return use.toArray(new String[use.size()]);
    }

    public static synchronized void init(InputStream rootsPem) throws Exception {
        if (factory != null) return;
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        Collection<? extends java.security.cert.Certificate> certs = cf.generateCertificates(rootsPem);
        if (certs == null || certs.isEmpty()) throw new IllegalStateException("sin raices");
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null);
        int i = 0;
        for (java.security.cert.Certificate c : certs) ks.setCertificateEntry("root"+(i++), c);
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(ks);
        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(null, tmf.getTrustManagers(), new SecureRandom());
        factory = ctx.getSocketFactory();
    }

    /** SNI + TLS1.2 + curated ciphers on a not-yet-connected socket. */
    static void configure(SSLSocket ssl, String host, boolean allowTls11) {
        if (host != null && host.length() > 0) {
            // KitKat OpenSSLSocketImpl.setHostname drives SNI.
            try { ssl.getClass().getMethod("setHostname", String.class).invoke(ssl, host); } catch (Exception ignored) {}
            // Newer stacks: SSLParameters server names (reflection, API-safe).
            try {
                Object params = ssl.getClass().getMethod("getSSLParameters").invoke(ssl);
                Class<?> sni = Class.forName("javax.net.ssl.SNIHostName");
                Object name = sni.getConstructor(String.class).newInstance(host);
                params.getClass().getMethod("setServerNames", List.class)
                      .invoke(params, Collections.singletonList(name));
                ssl.getClass().getMethod("setSSLParameters", params.getClass()).invoke(ssl, params);
            } catch (Exception ignored) {}
        }
        List<String> sup = Arrays.asList(ssl.getSupportedProtocols());
        List<String> use = new ArrayList<String>();
        if (sup.contains("TLSv1.2")) use.add("TLSv1.2");
        if (allowTls11 && sup.contains("TLSv1.1")) use.add("TLSv1.1");
        if (use.isEmpty() && sup.contains("TLSv1")) use.add("TLSv1");
        if (!use.isEmpty()) ssl.setEnabledProtocols(use.toArray(new String[use.size()]));
        String[] ciphers = pickCiphers(ssl.getSupportedCipherSuites());
        if (ciphers.length > 0) ssl.setEnabledCipherSuites(ciphers);
    }

    /**
     * Opens a connected, handshaked, hostname-verified SSLSocket to host:port.
     * Retries once allowing TLS 1.1 if the strict TLS 1.2 attempt fails.
     * Caller owns and must close the socket.
     */
    public static SSLSocket openSocket(String host, int port, int timeoutMs) throws Exception {
        if (factory == null) throw new IllegalStateException("sin raices TLS");
        Exception last = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            SSLSocket sock = null;
            try {
                sock = (SSLSocket) factory.createSocket();
                configure(sock, host, attempt == 1);
                sock.connect(new InetSocketAddress(host, port), timeoutMs);
                sock.setSoTimeout(timeoutMs);
                sock.startHandshake();
                if (!HttpsURLConnection.getDefaultHostnameVerifier().verify(host, sock.getSession()))
                    throw new SSLHandshakeException("Certificado no coincide con " + host);
                return sock;
            } catch (Exception e) {
                last = e;
                if (sock != null) try { sock.close(); } catch (Exception ignored) {}
                // Only retry handshake-type failures, not DNS/timeout/cert-host.
                if (!(e instanceof SSLException)) break;
                if (e.getMessage() != null && e.getMessage().startsWith("Certificado no coincide")) break;
            }
        }
        throw last;
    }

    /** HTTPS connection (GitHub update/APK) with host-aware SNI + ciphers. */
    public static HttpsURLConnection open(String url) throws Exception {
        if (factory == null) throw new IllegalStateException("sin raices");
        URL u = new URL(url);
        HttpsURLConnection c = (HttpsURLConnection) u.openConnection();
        c.setSSLSocketFactory(new Tls12Factory(factory, u.getHost()));
        c.setConnectTimeout(10000);
        c.setReadTimeout(20000);
        c.setInstanceFollowRedirects(false);
        return c;
    }

    private static class Tls12Factory extends SSLSocketFactory {
        private final SSLSocketFactory base;
        private final String knownHost; // HttpsURLConnection uses no-host createSocket()
        Tls12Factory(SSLSocketFactory b, String host) { base = b; knownHost = host; }
        private Socket wrap(Socket s, String host) {
            if (s instanceof SSLSocket)
                configure((SSLSocket) s, host != null ? host : knownHost, false);
            return s;
        }
        public String[] getDefaultCipherSuites() { return pickCiphers(base.getDefaultCipherSuites()); }
        public String[] getSupportedCipherSuites() { return base.getSupportedCipherSuites(); }
        public Socket createSocket() throws IOException { return wrap(base.createSocket(), null); }
        public Socket createSocket(String h, int p) throws IOException { return wrap(base.createSocket(h, p), h); }
        public Socket createSocket(String h, int p, InetAddress la, int lp) throws IOException { return wrap(base.createSocket(h, p, la, lp), h); }
        public Socket createSocket(InetAddress a, int p) throws IOException { return wrap(base.createSocket(a, p), null); }
        public Socket createSocket(InetAddress a, int p, InetAddress la, int lp) throws IOException { return wrap(base.createSocket(a, p, la, lp), null); }
        public Socket createSocket(Socket s, String h, int p, boolean ac) throws IOException { return wrap(base.createSocket(s, h, p, ac), h); }
    }

    public static boolean isValid(final String host) {
        if (host == null || host.length() == 0 || factory == null) return false;
        synchronized (okHosts) {
            Long t = okHosts.get(host);
            if (t != null && System.currentTimeMillis() - t.longValue() < CACHE_MS) return true;
        }
        SSLSocket sock = null;
        try {
            sock = openSocket(host, 443, 8000);
            synchronized (okHosts) { okHosts.put(host, Long.valueOf(System.currentTimeMillis())); }
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            if (sock != null) try { sock.close(); } catch (Exception ignored) {}
        }
    }
}
