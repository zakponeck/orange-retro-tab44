package com.zakponeck.retrontab;
public class UpdateUtilTest {
    static void check(boolean cond, String name) {
        if (!cond) throw new AssertionError("FALLO: " + name);
        System.out.println("OK " + name);
    }
    public static void main(String[] args) {
        check(UpdateUtil.isNewer("v1.5.0", "1.4.0"), "1.5 > 1.4");
        check(UpdateUtil.isNewer("v1.4.1", "1.4.0"), "1.4.1 > 1.4.0");
        check(UpdateUtil.isNewer("v2.0", "1.9.9"), "2.0 > 1.9.9");
        check(!UpdateUtil.isNewer("v1.4.0", "1.4.0"), "igual no es nueva");
        check(!UpdateUtil.isNewer("v1.3.0", "1.4.0"), "vieja no es nueva");
        check(!UpdateUtil.isNewer("", "1.4.0"), "vacia no es nueva");
        check(UpdateUtil.clean("v1.5.0").equals("1.5.0"), "clean quita v");
        System.out.println("UpdateUtilTest 7/7");
    }
}
