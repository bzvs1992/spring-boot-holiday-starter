package cn.bzvs.holiday.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;

/** 国务院节假日通知解析测试 */
class GovCnHolidayNoticeParserTest {

  /** 读取测试 HTML */
  private String html() throws Exception {
    try (InputStream input =
        new ClassPathResource("govcn-holiday-notice-2027.html").getInputStream()) {
      return StreamUtils.copyToString(input, StandardCharsets.UTF_8);
    }
  }

  /** 解析 2027 年通知并区分放假与补班 */
  @Test
  void parsesHolidayRangesAndMakeupDays() throws Exception {
    List<CalendarVO> result = new GovCnHolidayNoticeParser().parse(html(), 2027);
    Map<String, Integer> statuses =
        result.stream().collect(Collectors.toMap(CalendarVO::getDate, CalendarVO::getStatus));

    assertEquals(34, statuses.size());
    assertEquals(3, statuses.get("2027-01-01"));
    assertEquals(3, statuses.get("2027-02-13"));
    assertEquals(2, statuses.get("2027-01-31"));
    assertEquals(2, statuses.get("2027-02-14"));
    assertEquals(3, statuses.get("2027-06-09"));
    assertEquals(2, statuses.get("2027-10-09"));
    assertTrue(statuses.keySet().stream().noneMatch(date -> date.startsWith("2026-")));
  }

  /** 正文容器缺失时明确失败 */
  @Test
  void rejectsMissingContentContainer() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new GovCnHolidayNoticeParser().parse("<html><body>no content</body></html>", 2027));
  }

  /** 七类节日不完整时拒绝部分结果 */
  @Test
  void rejectsIncompleteFestivalList() {
    String html = "<html><body><div id='UCAP-CONTENT'><p>元旦：1月1日放假。</p></div></body></html>";
    assertThrows(
        IllegalArgumentException.class, () -> new GovCnHolidayNoticeParser().parse(html, 2027));
  }
}
