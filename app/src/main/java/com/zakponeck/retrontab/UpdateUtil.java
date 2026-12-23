package com.zakponeck.retrontab;

/** Pure version comparison for the GitHub Releases update check. */
public class UpdateUtil {
    public static String clean(String v) {
        if (v == null) return "";
        v = v.trim();
        if (v.startsWith("v") || v.startsWith("V")) v = v.substring(1);
        int dash = v.indexOf('-');
        if (dash >= 0) v = v.substring(0, dash);
        return v.trim();
    }

    public static boolean isNewer(String remote, String current) {
        int[] r = parts(remote), c = parts(current);
        int n = Math.max(r.length, c.length);
        for (int i = 0; i < n; i++) {
            int a = i < r.length ? r[i] : 0;
            int b = i < c.length ? c[i] : 0;
            if (a != b) return a > b;
        }
        return false;
    }

    private static int[] parts(String v) {
        String[] s = clean(v).split("\\.");
        int[] out = new int[s.length];
        for (int i = 0; i < s.length; i++) {
            String digits = s[i].replaceAll("[^0-9]", "");
            try { out[i] = digits.length() == 0 ? 0 : Integer.parseInt(digits); }
            catch (Exception e) { out[i] = 0; }
        }
        return out;
    }
}
