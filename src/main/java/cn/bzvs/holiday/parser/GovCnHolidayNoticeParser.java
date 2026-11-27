package cn.bzvs.holiday.parser;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.support.HolidayJsonCodec;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.util.Assert;

/** 中国政府网节假日通知解析器 */
public class GovCnHolidayNoticeParser implements OfficialNoticeParser {

  private static final List<String> FESTIVALS =
      List.of("元旦", "春节", "清明节", "劳动节", "端午节", "中秋节", "国庆节");
  private static final Pattern DATE = Pattern.compile("(\\d{1,2})月(\\d{1,2})日");
  private static final Pattern RANGE =
      Pattern.compile("(\\d{1,2})月(\\d{1,2})日(?:\\s*[^。；]*?)?至(?:\\s*(\\d{1,2})月)?(\\d{1,2})日");

  @Override
  public List<CalendarVO> parse(String html, int year) {
    Assert.hasText(html, "官方通知正文不能为空");
    Document document = Jsoup.parse(html);
    Element content = document.selectFirst("#UCAP-CONTENT");
    Assert.notNull(content, "未识别到官方通知正文容器 #UCAP-CONTENT");
    String text = content.text().replaceAll("\\s+", " ").trim();
    Map<String, Integer> statuses = new TreeMap<>();
    Set<String> found = new HashSet<>();

    for (String festival : FESTIVALS) {
      String section = findFestivalSection(content, text, festival);
      if (section == null) {
        continue;
      }
      found.add(festival);
      if (section.contains("上班")) {
        addMixedSection(statuses, section, year);
      } else {
        addHolidayText(statuses, section, year);
      }
    }

    Assert.isTrue(found.size() == FESTIVALS.size(), "官方通知未完整包含七类节假日安排");
    List<CalendarVO> result = new ArrayList<>();
    statuses.forEach(
        (date, status) -> {
          CalendarVO value = new CalendarVO();
          value.setDate(date);
          value.setStatus(status);
          result.add(value);
        });
    HolidayJsonCodec.toJson(result);
    return result;
  }

  /** 优先从单个段落提取节日安排，避免跨段落误读 */
  private String findFestivalSection(Element content, String fullText, String festival) {
    for (Element paragraph : content.select("p")) {
      String text = paragraph.text().replaceAll("\\s+", " ").trim();
      Matcher matcher = festivalSection(festival).matcher(text);
      if (matcher.find()) {
        return matcher.group(1);
      }
    }
    Matcher matcher = festivalSection(festival).matcher(fullText);
    return matcher.find() ? matcher.group(1) : null;
  }

  /** 构造单个节日段落匹配表达式 */
  private Pattern festivalSection(String festival) {
    String labels = String.join("|", FESTIVALS);
    return Pattern.compile(
        Pattern.quote(festival)
            + "\\s*[：:]\\s*(.*?)(?=(?:^|\\s)(?:[一二三四五六七八九十]+、)?\\s*(?:"
            + labels
            + ")\\s*[：:]|$)",
        Pattern.DOTALL);
  }

  /** 解析同时包含放假区间和补班日期的节日段落 */
  private void addMixedSection(Map<String, Integer> statuses, String text, int year) {
    Set<LocalDate> holidayDates = addHolidayRanges(statuses, text, year);
    Matcher matcher = DATE.matcher(text);
    while (matcher.find()) {
      LocalDate date =
          LocalDate.of(
              year, Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)));
      if (!holidayDates.contains(date)) {
        putStatus(statuses, date, 2);
      }
    }
  }

  /** 解析放假区间和单日 */
  private void addHolidayText(Map<String, Integer> statuses, String text, int year) {
    Set<LocalDate> holidayDates = addHolidayRanges(statuses, text, year);
    Matcher matcher = DATE.matcher(text);
    while (matcher.find()) {
      LocalDate date =
          LocalDate.of(
              year, Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)));
      if (!holidayDates.contains(date)) {
        putStatus(statuses, date, 3);
      }
    }
  }

  /** 仅解析放假区间并返回区间覆盖日期 */
  private Set<LocalDate> addHolidayRanges(Map<String, Integer> statuses, String text, int year) {
    Set<LocalDate> holidayDates = new HashSet<>();
    Matcher matcher = RANGE.matcher(text);
    while (matcher.find()) {
      int startMonth = Integer.parseInt(matcher.group(1));
      int startDay = Integer.parseInt(matcher.group(2));
      int endMonth = matcher.group(3) == null ? startMonth : Integer.parseInt(matcher.group(3));
      int endDay = Integer.parseInt(matcher.group(4));
      LocalDate start = LocalDate.of(year, startMonth, startDay);
      LocalDate end = LocalDate.of(year, endMonth, endDay);
      Assert.isTrue(!end.isBefore(start), "节假日区间结束日期早于开始日期");
      for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
        holidayDates.add(date);
        putStatus(statuses, date, 3);
      }
    }
    return holidayDates;
  }

  /** 写入状态并拒绝同日冲突 */
  private void putStatus(Map<String, Integer> statuses, LocalDate date, int status) {
    String key = date.toString();
    Integer previous = statuses.putIfAbsent(key, status);
    Assert.isTrue(previous == null || previous == status, "同一日期出现冲突状态: " + key);
  }
}
