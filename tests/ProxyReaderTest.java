package com.zakponeck.retrontab;
public class ProxyReaderTest {
    static void ok(boolean c, String m) { if (!c) throw new RuntimeException("FAIL " + m); }
    public static void main(String[] a) {
        String wiki = "<html><head><title>GitHub - Wikipedia</title><style>x{}</style></head><body>"
            + "<script>var x=1;</script><h1>GitHub</h1><p>GitHub es una plataforma &amp; comunidad.</p>"
            + "<p>Ver <a href=\"/wiki/Git\">Git</a> y <a href=\"https://example.com/a\">externo</a>.</p>"
            + "<ul><li>Uno</li><li>Dos</li></ul></body></html>";
        ProxyReader.Page p = ProxyReader.parse(wiki, "https://es.m.wikipedia.org/wiki/GitHub");
        ok(p.title.contains("GitHub"), "titulo");
        ok(p.text.contains("plataforma & comunidad"), "texto entidad");
        ok(!p.text.contains("var x"), "sin script");
        ok(p.links.size() == 2, "enlaces " + p.links.size());
        ok(p.links.get(0)[1].equals("https://es.m.wikipedia.org/wiki/Git"), "relativo " + p.links.get(0)[1]);

        String ddg = "<html><head><title>github at DuckDuckGo</title></head><body>"
            + "<a class=\"result-link\" href=\"//duckduckgo.com/l/?uddg=https%3A%2F%2Fgithub.com%2F&amp;rut=x\">GitHub</a>"
            + "<td class=\"result-snippet\">Build and ship software.</td></body></html>";
        ProxyReader.Page d = ProxyReader.parse(ddg, "https://lite.duckduckgo.com/lite/?q=github");
        ok(d.links.size() == 1 && d.links.get(0)[1].equals("https://github.com/"), "ddg uddg " + (d.links.isEmpty() ? "vacio" : d.links.get(0)[1]));
        ok(d.text.contains("Build and ship"), "ddg snippet");
        ok(ProxyReader.isProxyHost("https://es.m.wikipedia.org"), "proxy wiki");
        ok(ProxyReader.isProxyHost("https://lite.duckduckgo.com/lite/?q=x"), "proxy ddg");
        ok(!ProxyReader.isProxyHost("https://example.com"), "no proxy generico");
        ok(ProxyReader.isChallenge("Unfortunately, bots use DuckDuckGo too."), "challenge ddg");
        System.out.println("ProxyReaderTest OK");
    }
}
