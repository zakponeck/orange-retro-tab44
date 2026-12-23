package com.zakponeck.retrontab;
public class AdBlockTest{public static void main(String[] a){int n=0;
 String[][] t={{"https://pagead2.googlesyndication.com/x","1"},{"https://es.m.wikipedia.org/wiki/X","0"},{"https://www.google-analytics.com/a.js","1"},{"https://example.com/ads/banner.js","1"},{"https://example.com/articulo","0"},{"https://connect.facebook.net/es.js","1"}};
 for(String[] c:t){boolean got=AdBlock.isAd(c[0]);boolean exp=c[1].equals("1");if(got!=exp)throw new RuntimeException(c[0]+" got "+got);n++;}
 if(!AdBlock.host("https://User@Example.COM:8080/x").equals("example.com"))throw new RuntimeException("host");
 System.out.println("AdBlockTest OK "+(n+1)+"/"+(n+1));}}
