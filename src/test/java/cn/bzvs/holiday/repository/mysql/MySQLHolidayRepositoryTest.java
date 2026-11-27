package cn.bzvs.holiday.repository.mysql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.support.HolidayJsonCodec;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** MySQL 节假日快照仓储测试 */
class MySQLHolidayRepositoryTest {

  private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
  private final MySQLHolidayRepository repository = new MySQLHolidayRepository(jdbcTemplate);

  /** 构造日历对象 */
  private CalendarVO vo(String date, int status) {
    CalendarVO value = new CalendarVO();
    value.setDate(date);
    value.setStatus(status);
    return value;
  }

  /** 空表返回空快照 */
  @Test
  void emptyTableReturnsEmpty() {
    when(jdbcTemplate.queryForList(MySQLHolidayRepository.SELECT_SQL, String.class))
        .thenReturn(List.of());

    assertTrue(repository.load().isEmpty());
  }

  /** 合法快照完整还原 */
  @Test
  void loadsValidSnapshot() {
    when(jdbcTemplate.queryForList(MySQLHolidayRepository.SELECT_SQL, String.class))
        .thenReturn(List.of("[{\"date\":\"2027-01-01\",\"status\":3}]"));

    List<CalendarVO> result = repository.load().orElseThrow();

    assertEquals(1, result.size());
    assertEquals("2027-01-01", result.get(0).getDate());
  }

  /** 非法快照明确失败 */
  @Test
  void rejectsInvalidSnapshot() {
    when(jdbcTemplate.queryForList(MySQLHolidayRepository.SELECT_SQL, String.class))
        .thenReturn(List.of("not-json"));

    assertThrows(IllegalArgumentException.class, repository::load);
  }

  /** 使用单语句 upsert 全量覆盖 */
  @Test
  void upsertsCompleteSnapshot() {
    List<CalendarVO> data = List.of(vo("2027-01-01", 3));

    repository.saveAll(data);

    verify(jdbcTemplate)
        .update(eq(MySQLHolidayRepository.UPSERT_SQL), eq(HolidayJsonCodec.toJson(data)));
  }
}
