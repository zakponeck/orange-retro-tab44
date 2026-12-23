package com.zakponeck.retrontab;
import java.util.*;
public class TlsCheckTest {
    static void ok(boolean c, String m) { if (!c) throw new RuntimeException("FAIL " + m); }
    public static void main(String[] a) throws Exception {
        // Lista tipica de Android 4.4 (KitKat), con suites viejas incluidas.
        String[] kitkat = {
            "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256","TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
            "TLS_ECDHE_ECDSA_WITH_AES_128_CBC_SHA","TLS_ECDHE_RSA_WITH_AES_128_CBC_SHA",
            "TLS_ECDHE_ECDSA_WITH_AES_256_CBC_SHA","TLS_ECDHE_RSA_WITH_AES_256_CBC_SHA",
            "TLS_DHE_RSA_WITH_AES_128_CBC_SHA","TLS_DHE_RSA_WITH_AES_256_CBC_SHA",
            "TLS_RSA_WITH_AES_128_CBC_SHA","TLS_RSA_WITH_AES_256_CBC_SHA",
            "TLS_ECDHE_ECDSA_WITH_RC4_128_SHA","TLS_ECDHE_RSA_WITH_RC4_128_SHA",
            "SSL_RSA_WITH_RC4_128_SHA","SSL_RSA_WITH_RC4_128_MD5",
            "SSL_RSA_WITH_DES_CBC_SHA","SSL_RSA_WITH_3DES_EDE_CBC_SHA",
            "SSL_RSA_EXPORT_WITH_RC4_40_MD5","SSL_RSA_WITH_NULL_MD5",
            "TLS_DH_anon_WITH_AES_128_CBC_SHA"
        };
        String[] picked = TlsCheck.pickCiphers(kitkat);
        List<String> p = Arrays.asList(picked);
        ok(p.size() == 10, "solo modernas kitkat: " + p);
        ok(p.get(0).equals("TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256"), "gcm primero");
        ok(p.get(1).equals("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"), "gcm rsa segundo");
        for (String c : picked) {
            String u = c.toUpperCase(Locale.US);
            ok(!u.contains("RC4") && !u.contains("DES") && !u.contains("MD5")
               && !u.contains("EXPORT") && !u.contains("NULL") && !u.contains("ANON"),
               "sin debil " + c);
        }
        ok(TlsCheck.pickCiphers(new String[0]).length == 0, "vacio");
        ok(TlsCheck.pickCiphers(null).length == 0, "null");
        // Respaldo buscador: extraccion de consulta
        ok(ProxyReader.queryOf("https://lite.duckduckgo.com/lite/?q=hola+mundo&kl=es").equals("hola+mundo"), "query ddg");
        ok(ProxyReader.queryOf("https://www.mojeek.com/search?q=gatos").equals("gatos"), "query mojeek");
        ok(ProxyReader.queryOf("https://es.m.wikipedia.org/wiki/Gato").equals(""), "sin query");
        // Chunked decoding
        Map<String,String> h = new HashMap<String,String>();
        h.put("transfer-encoding", "chunked");
        byte[] body = ProxyReader.readBody(
            new java.io.ByteArrayInputStream("5\r\nhello\r\n6\r\n world\r\n0\r\n\r\n".getBytes("ISO-8859-1")), h);
        ok(new String(body, "UTF-8").equals("hello world"), "chunked");
        System.out.println("TlsCheckTest OK");
    }
}
