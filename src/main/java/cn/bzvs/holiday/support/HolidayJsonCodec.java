package cn.bzvs.holiday.support;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import com.alibaba.fastjson2.JSON;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.util.Assert;

/** 节假日快照 JSON 编解码与校验 */
public final class HolidayJsonCodec {

  private static final Pattern DATE_PATTERN = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

  private HolidayJsonCodec() {}

  /**
   * 序列化完整快照
   *
   * @param calendarVOList 节假日数据
   * @return JSON 数组
   */
  public static String toJson(List<CalendarVO> calendarVOList) {
    Assert.notEmpty(calendarVOList, "节假日快照不能为空");
    validate(calendarVOList);
    return JSON.toJSONString(calendarVOList);
  }

  /**
   * 解析并校验完整快照
   *
   * @param json JSON 数组
   * @return 节假日数据
   */
  public static List<CalendarVO> fromJson(String json) {
    Assert.hasText(json, "节假日快照不能为空");
    List<CalendarVO> calendarVOList;
    try {
      calendarVOList = JSON.parseArray(json, CalendarVO.class);
    } catch (RuntimeException ex) {
      throw new IllegalArgumentException("节假日快照不是合法 JSON", ex);
    }
    Assert.notNull(calendarVOList, "节假日快照必须是 JSON 数组");
    if (calendarVOList.isEmpty()) {
      return List.of();
    }
    validate(calendarVOList);
    return List.copyOf(calendarVOList);
  }

  /** 校验日期、状态和重复项 */
  private static void validate(List<CalendarVO> calendarVOList) {
    Assert.notNull(calendarVOList, "节假日快照不能为空");
    Set<String> dates = new HashSet<>();
    for (CalendarVO value : calendarVOList) {
      Assert.notNull(value, "节假日快照包含空对象");
      String date = value.getDate();
      Assert.isTrue(date != null && DATE_PATTERN.matcher(date).matches(), "日期格式必须为 yyyy-MM-dd");
      try {
        LocalDate.parse(date, DATE_FORMATTER);
      } catch (DateTimeParseException ex) {
        throw new IllegalArgumentException("日期不存在: " + date, ex);
      }
      Assert.isTrue(
          value.getStatus() != null && value.getStatus() >= 0 && value.getStatus() <= 3,
          "日期状态必须在 0..3 之间: " + date);
      Assert.isTrue(dates.add(date), "节假日快照包含重复日期: " + date);
    }
  }
}
