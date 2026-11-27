package cn.bzvs.holiday.repository;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import java.util.List;
import java.util.Optional;

/** 节假日快照仓储 */
public interface HolidayRepository {

  /**
   * 读取完整快照
   *
   * @return 快照；不存在时返回空
   */
  Optional<List<CalendarVO>> load();

  /**
   * 全量覆盖快照
   *
   * @param calendarVOList 完整节假日数据
   */
  void saveAll(List<CalendarVO> calendarVOList);
}
