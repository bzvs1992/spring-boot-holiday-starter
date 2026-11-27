package cn.bzvs.holiday.repository;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import java.util.List;
import java.util.Optional;

/** 默认内存仓储，不持久化快照 */
public class MemoryHolidayRepository implements HolidayRepository {

  @Override
  public Optional<List<CalendarVO>> load() {
    return Optional.empty();
  }

  @Override
  public void saveAll(List<CalendarVO> calendarVOList) {
    // 默认模式仅使用进程内缓存，无需持久化。
  }
}
