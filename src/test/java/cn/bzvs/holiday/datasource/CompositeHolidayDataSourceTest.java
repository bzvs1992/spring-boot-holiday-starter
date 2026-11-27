package cn.bzvs.holiday.datasource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.support.HolidayDataNotFoundException;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** 复合在线数据源测试 */
class CompositeHolidayDataSourceTest {

  /** 构造日历对象 */
  private CalendarVO vo(String date, int status) {
    CalendarVO value = new CalendarVO();
    value.setDate(date);
    value.setStatus(status);
    return value;
  }

  /** 官方源失败时按年份回退百度 */
  @Test
  void fallsBackPerYear() {
    AtomicInteger fallbackCalls = new AtomicInteger();
    HolidayDataSource failing =
        years -> {
          throw new HolidayDataNotFoundException("官方源不可用");
        };
    HolidayDataSource fallback =
        years -> {
          fallbackCalls.incrementAndGet();
          return List.of(vo("2027-01-01", 3));
        };

    List<CalendarVO> result =
        new CompositeHolidayDataSource(List.of(failing, fallback)).load(Set.of(2027));

    assertEquals(1, result.size());
    assertEquals(1, fallbackCalls.get());
  }

  /** 所有源失败时抛出包含年份的异常 */
  @Test
  void throwsWhenAllSourcesFail() {
    HolidayDataSource empty = years -> List.of();
    HolidayDataNotFoundException exception =
        assertThrows(
            HolidayDataNotFoundException.class,
            () -> new CompositeHolidayDataSource(List.of(empty)).load(Set.of(2027)));
    assertTrue(exception.getMessage().contains("2027"));
  }
}
