package com.zakponeck.retrontab;
import java.io.*;
import java.net.*;
import java.security.*;
import java.security.cert.*;
import java.util.*;
import javax.net.ssl.*;

/**
 * Android 4.4 ships an old root store, so the WebView rejects many valid
 * modern sites. Instead of blindly proceeding on SSL errors, we validate the
 * server ourselves: a real TLS handshake checked against a bundled modern
 * root bundle (Mozilla/Debian CA roots, assets/ca-roots.pem) plus hostname
 * verification. Only if that passes may the WebView proceed. A bad, expired
 * or wrong-host certificate still stops the page. No accounts involved.
 */
public class TlsCheck {
    private static SSLSocketFactory factory;
    private static final Map<String,Long> okHosts = new HashMap<String,Long>();
    private static final long CACHE_MS = 10*60*1000L;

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

    /**
     * Opens an HTTPS connection using the bundled modern roots and TLS 1.2
     * (Android 4.4 supports it but does not enable it by default), with SNI.
     * Used for the GitHub update check and APK download, so old system roots
     * do not block them. Hostname verification stays on.
     */
    public static HttpsURLConnection open(String url) throws Exception {
        if (factory == null) throw new IllegalStateException("sin raices");
        HttpsURLConnection c = (HttpsURLConnection) new URL(url).openConnection();
        c.setSSLSocketFactory(new Tls12Factory(factory));
        c.setConnectTimeout(10000);
        c.setReadTimeout(20000);
        c.setInstanceFollowRedirects(false);
        return c;
    }

    private static class Tls12Factory extends SSLSocketFactory {
        private final SSLSocketFactory base;
        Tls12Factory(SSLSocketFactory b) { base = b; }
        private Socket wrap(Socket s, String host) {
            if (s instanceof SSLSocket) {
                SSLSocket ssl = (SSLSocket) s;
                if (host != null) {
                    try { ssl.getClass().getMethod("setHostname", String.class).invoke(ssl, host); } catch (Exception ignored) {}
                }
                String[] want = {"TLSv1.2", "TLSv1.1", "TLSv1"};
                List<String> sup = Arrays.asList(ssl.getSupportedProtocols());
                List<String> use = new ArrayList<String>();
                for (String p : want) if (sup.contains(p)) use.add(p);
                if (!use.isEmpty()) ssl.setEnabledProtocols(use.toArray(new String[use.size()]));
                ssl.setEnabledCipherSuites(ssl.getSupportedCipherSuites());
            }
            return s;
        }
        public String[] getDefaultCipherSuites() { return base.getDefaultCipherSuites(); }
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
            sock = (SSLSocket) factory.createSocket();
            // SNI on old Android via its internal setHostname when present.
            try { sock.getClass().getMethod("setHostname", String.class).invoke(sock, host); } catch (Exception ignored) {}
            String[] want = {"TLSv1.2","TLSv1.1","TLSv1"};
            List<String> sup = Arrays.asList(sock.getSupportedProtocols());
            List<String> use = new ArrayList<String>();
            for (String p : want) if (sup.contains(p)) use.add(p);
            if (!use.isEmpty()) sock.setEnabledProtocols(use.toArray(new String[use.size()]));
            sock.setEnabledCipherSuites(sock.getSupportedCipherSuites());
            sock.connect(new InetSocketAddress(host, 443), 8000);
            sock.setSoTimeout(8000);
            sock.startHandshake();
            SSLSession session = sock.getSession();
            boolean hostOk = HttpsURLConnection.getDefaultHostnameVerifier().verify(host, session);
            if (hostOk) {
                synchronized (okHosts) { okHosts.put(host, Long.valueOf(System.currentTimeMillis())); }
            }
            return hostOk;
        } catch (Exception e) {
            return false;
        } finally {
            if (sock != null) try { sock.close(); } catch (Exception ignored) {}
        }
    }
}
