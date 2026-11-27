package cn.bzvs.holiday.datasource;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import java.util.Set;

/** 节假日数据源 */
public interface HolidayDataSource {

  /**
   * 加载指定年份的节假日数据
   *
   * @param years 年份集合
   * @return 完整节假日数据
   */
  java.util.List<CalendarVO> load(Set<Integer> years);
}
