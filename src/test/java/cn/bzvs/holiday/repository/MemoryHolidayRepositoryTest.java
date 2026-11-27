package cn.bzvs.holiday.repository;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 内存仓储测试 */
class MemoryHolidayRepositoryTest {

  /** 默认内存仓储不保存快照且写入无副作用 */
  @Test
  void memoryRepositoryIsEmptyAndWriteIsNoop() {
    MemoryHolidayRepository repository = new MemoryHolidayRepository();
    CalendarVO value = new CalendarVO();
    value.setDate("2027-01-01");
    value.setStatus(3);

    assertTrue(repository.load().isEmpty());
    assertDoesNotThrow(() -> repository.saveAll(List.of(value)));
    assertTrue(repository.load().isEmpty());
  }
}
