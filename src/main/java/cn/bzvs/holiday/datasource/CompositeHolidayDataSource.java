package cn.bzvs.holiday.datasource;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.support.HolidayDataNotFoundException;
import cn.bzvs.holiday.support.HolidayJsonCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import lombok.extern.slf4j.Slf4j;

/** 按配置顺序组合多个在线数据源，并以年份为原子回退 */
@Slf4j
public class CompositeHolidayDataSource implements HolidayDataSource {

  private final List<HolidayDataSource> sources;

  public CompositeHolidayDataSource(List<HolidayDataSource> sources) {
    this.sources = List.copyOf(sources);
  }

  @Override
  public List<CalendarVO> load(Set<Integer> years) {
    if (years == null || years.isEmpty()) {
      return List.of();
    }
    List<CalendarVO> result = new ArrayList<>();
    for (Integer year : new TreeSet<>(years)) {
      boolean loaded = false;
      Exception lastError = null;
      for (HolidayDataSource source : sources) {
        try {
          List<CalendarVO> data = source.load(Set.of(year));
          if (data != null && !data.isEmpty()) {
            result.addAll(data);
            loaded = true;
            break;
          }
        } catch (Exception ex) {
          lastError = ex;
          log.warn("{} 年数据源 {} 加载失败", year, source.getClass().getSimpleName(), ex);
        }
      }
      if (!loaded) {
        throw new HolidayDataNotFoundException("所有在线数据源均未返回 " + year + " 年完整数据", lastError);
      }
    }
    HolidayJsonCodec.toJson(result);
    return result;
  }
}
