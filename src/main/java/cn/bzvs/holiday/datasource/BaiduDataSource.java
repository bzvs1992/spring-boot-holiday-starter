package cn.bzvs.holiday.datasource;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.support.HolidayDataNotFoundException;
import cn.bzvs.holiday.util.HolidayUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import lombok.extern.slf4j.Slf4j;

/** 百度日历在线数据源，保留原有 JSONP 解析逻辑 */
@Slf4j
public class BaiduDataSource implements HolidayDataSource {

  @Override
  public List<CalendarVO> load(Set<Integer> years) {
    if (years == null || years.isEmpty()) {
      return List.of();
    }
    List<CalendarVO> result = new ArrayList<>();
    for (Integer year : new TreeSet<>(years)) {
      List<CalendarVO> data = HolidayUtil.getYear(year);
      if (data.isEmpty()) {
        throw new HolidayDataNotFoundException("百度数据源未返回 " + year + " 年完整数据");
      }
      result.addAll(data);
    }
    return result;
  }
}
