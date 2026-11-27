package cn.bzvs.holiday.datasource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;

/** 国务院在线数据源测试 */
class GovCnDataSourceTest {

  /** 读取搜索响应 */
  private String searchJson() throws Exception {
    try (InputStream input = new ClassPathResource("govcn-search-2027.json").getInputStream()) {
      return StreamUtils.copyToString(input, StandardCharsets.UTF_8);
    }
  }

  /** 精确匹配年份和标题并返回官方正文 URL */
  @Test
  void discoversExactYearNoticeUrl() throws Exception {
    assertEquals(
        "https://www.gov.cn/zhengce/content/202611/content_7085101.htm",
        GovCnDataSource.findNoticeUrl(searchJson(), 2027));
  }

  /** 错误年份不会误用其他年度通知 */
  @Test
  void rejectsWrongYear() throws Exception {
    assertThrows(
        IllegalArgumentException.class, () -> GovCnDataSource.findNoticeUrl(searchJson(), 2025));
  }

  /** 搜索地址包含年度关键词和页码 */
  @Test
  void buildsSearchUrl() {
    String url = GovCnDataSource.searchUrl(2027, 2);
    assertTrue(url.contains("q="));
    assertTrue(url.contains("p=2"));
    assertTrue(url.contains("search-gov/data"));
  }
}
