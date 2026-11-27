package cn.bzvs.holiday.datasource;

import cn.bzvs.holiday.autoconfigure.properties.HolidayProperties.OnlineProperties;
import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.parser.GovCnHolidayNoticeParser;
import cn.bzvs.holiday.support.HolidayDataNotFoundException;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.springframework.util.Assert;

/** 中国政府网在线数据源，自动发现并解析年度节假日通知 */
@Slf4j
public class GovCnDataSource implements HolidayDataSource {

  private static final String SEARCH_URL = "https://sousuo.www.gov.cn/search-gov/data";
  private static final List<String> CATALOGS = List.of("gongwen", "bumenfile", "gongbao");
  private static final int MAX_SEARCH_PAGES = 3;

  private final OnlineProperties properties;

  public GovCnDataSource(OnlineProperties properties) {
    this.properties = properties;
  }

  @Override
  public List<CalendarVO> load(Set<Integer> years) {
    if (years == null || years.isEmpty()) {
      return List.of();
    }
    List<CalendarVO> result = new ArrayList<>();
    for (Integer year : new TreeSet<>(years)) {
      String noticeUrl = discoverNoticeUrl(year);
      String html = request(noticeUrl);
      result.addAll(new GovCnHolidayNoticeParser().parse(html, year));
    }
    return result;
  }

  /** 自动搜索并发现指定年度的官方通知 URL */
  private String discoverNoticeUrl(int year) {
    Exception lastError = null;
    for (int page = 1; page <= MAX_SEARCH_PAGES; page++) {
      try {
        return findNoticeUrl(request(searchUrl(year, page)), year);
      } catch (Exception ex) {
        lastError = ex;
        log.warn("搜索 {} 年官方节假日通知失败，第 {} 页", year, page, ex);
      }
    }
    throw new HolidayDataNotFoundException("未找到 " + year + " 年官方节假日通知", lastError);
  }

  /** 构造官方搜索地址 */
  static String searchUrl(int year, int page) {
    String query = "国务院办公厅关于" + year + "年部分节假日安排的通知";
    return SEARCH_URL
        + "?t=zhengcelibrary_gw_bm_gb"
        + "&q="
        + URLEncoder.encode(query, StandardCharsets.UTF_8)
        + "&searchfield=title:content:summary"
        + "&sort=score"
        + "&sortType=1"
        + "&p="
        + page
        + "&n=10"
        + "&timetype=timezd";
  }

  /** 从搜索响应中精确匹配年度标题并选择最新官方正文 */
  static String findNoticeUrl(String searchJson, int year) {
    JSONObject root = JSON.parseObject(searchJson);
    JSONObject searchVo = root.getJSONObject("searchVO");
    JSONObject response = searchVo == null ? root : searchVo;
    JSONObject catMap = response.getJSONObject("catMap");
    Assert.notNull(catMap, "官方搜索响应缺少 catMap");
    String expected = "国务院办公厅关于" + year + "年部分节假日安排的通知";
    String bestUrl = null;
    String bestDate = "";
    for (String catalog : CATALOGS) {
      JSONObject category = catMap.getJSONObject(catalog);
      if (category == null) {
        continue;
      }
      JSONArray items = category.getJSONArray("listVO");
      if (items == null) {
        continue;
      }
      for (int index = 0; index < items.size(); index++) {
        JSONObject item = items.getJSONObject(index);
        String title = Jsoup.parse(item.getString("title")).text().replaceAll("\\s+", "");
        if (!expected.equals(title)) {
          continue;
        }
        String url = item.getString("url");
        if (!isOfficialContentUrl(url)) {
          continue;
        }
        String publishDate = item.getString("pubtimeStr", item.getString("pubtime"));
        if (bestUrl == null || (publishDate != null && publishDate.compareTo(bestDate) > 0)) {
          bestUrl = url;
          bestDate = publishDate == null ? "" : publishDate;
        }
      }
    }
    Assert.hasText(bestUrl, "未找到 " + year + " 年官方节假日通知");
    return bestUrl;
  }

  /** 校验官方正文地址，避免搜索到站外或不相关页面 */
  private static boolean isOfficialContentUrl(String url) {
    if (url == null) {
      return false;
    }
    try {
      URI uri = URI.create(url);
      return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
          && "www.gov.cn".equalsIgnoreCase(uri.getHost())
          && uri.getPath() != null
          && uri.getPath().startsWith("/zhengce/content/");
    } catch (IllegalArgumentException ex) {
      return false;
    }
  }

  /** 执行有超时和响应大小限制的 GET 请求 */
  private String request(String url) {
    HttpResponse response =
        HttpRequest.get(url)
            .setConnectionTimeout(properties.getConnectTimeoutMs())
            .setReadTimeout(properties.getReadTimeoutMs())
            .execute();
    if (response.getStatus() != 200) {
      throw new IllegalStateException("官方接口返回 HTTP " + response.getStatus() + ": " + url);
    }
    byte[] bytes = response.bodyBytes();
    Assert.isTrue(bytes.length <= properties.getMaxResponseBytes(), "官方接口响应超过大小上限");
    return new String(bytes, StandardCharsets.UTF_8);
  }
}
