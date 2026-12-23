package com.zakponeck.retrontab;
import java.util.*;
/** Bloqueador por dominio, sin red: lista local editable en código. */
public class AdBlock{
 static final String[] DOMAINS={"doubleclick.net","googlesyndication.com","googleadservices.com","google-analytics.com","googletagmanager.com","facebook.net","connect.facebook.net","amazon-adsystem.com","adnxs.com","adsrvr.org","criteo.com","criteo.net","taboola.com","outbrain.com","scorecardresearch.com","quantserve.com","moatads.com","adsafeprotected.com","adform.net","pubmatic.com","rubiconproject.com","openx.net","smartadserver.com","adcolony.com","applovin.com","unityads.unity3d.com","vungle.com","inmobi.com","mopub.com","chartbeat.com","hotjar.com","mixpanel.com","segment.io","amplitude.com","fullstory.com","clarity.ms","yandex.ru/metrika","mc.yandex.ru","ads.twitter.com","analytics.twitter.com","bat.bing.com","snap.licdn.com","ads.linkedin.com","pinterest.com/v3","ct.pinterest.com","tiktok.com/i18n","analytics.tiktok.com","mgid.com","revcontent.com","zergnet.com","popads.net","popcash.net","propellerads.com","exoclick.com","juicyads.com","trafficjunky.net","adcash.com","hilltopads.net","onclickads.net","adsterra.com","highperformanceformat.com","effectivecpmgate.com","profitablecpmrate.com","googlesyndication","pagead2","adservice","adsystem","adserver","bannerads"};
 public static String host(String url){try{String u=url.toLowerCase(Locale.US);int i=u.indexOf("://");if(i>=0)u=u.substring(i+3);int j=u.indexOf('/');String h=j>=0?u.substring(0,j):u;int c=h.indexOf(':');if(c>=0)h=h.substring(0,c);int a=h.indexOf('@');if(a>=0)h=h.substring(a+1);return h;}catch(Exception e){return "";}}
 public static boolean isAd(String url){if(url==null)return false;String h=host(url);String u=url.toLowerCase(Locale.US);
  for(String d:DOMAINS){if(h.equals(d)||h.endsWith("."+d))return true;}
  if(u.contains("/ads/")||u.contains("/adserver")||u.contains("adsbygoogle")||u.contains("/pagead/"))return true;
  return false;}
}
