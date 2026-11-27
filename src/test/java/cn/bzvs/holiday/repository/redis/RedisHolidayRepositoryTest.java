package cn.bzvs.holiday.repository.redis;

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
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

/** Redis 节假日快照仓储测试 */
class RedisHolidayRepositoryTest {

  private final StringRedisTemplate redis = mock(StringRedisTemplate.class);
  private final ValueOperations<String, String> values = mock(ValueOperations.class);
  private final RedisHolidayRepository repository = new RedisHolidayRepository(redis);

  /** 构造日历对象 */
  private CalendarVO vo(String date, int status) {
    CalendarVO value = new CalendarVO();
    value.setDate(date);
    value.setStatus(status);
    return value;
  }

  /** 缺失 Key 返回空快照 */
  @Test
  void missingKeyReturnsEmpty() {
    when(redis.opsForValue()).thenReturn(values);
    when(values.get(RedisHolidayRepository.SNAPSHOT_KEY)).thenReturn(null);

    assertTrue(repository.load().isEmpty());
  }

  /** 合法 JSON 快照完整还原 */
  @Test
  void loadsValidSnapshot() {
    when(redis.opsForValue()).thenReturn(values);
    when(values.get(RedisHolidayRepository.SNAPSHOT_KEY))
        .thenReturn("[{\"date\":\"2027-01-01\",\"status\":3}]");

    Optional<List<CalendarVO>> result = repository.load();

    assertEquals(1, result.orElseThrow().size());
    assertEquals("2027-01-01", result.orElseThrow().get(0).getDate());
  }

  /** 非法快照明确失败 */
  @Test
  void rejectsInvalidSnapshot() {
    when(redis.opsForValue()).thenReturn(values);
    when(values.get(RedisHolidayRepository.SNAPSHOT_KEY)).thenReturn("not-json");

    assertThrows(IllegalArgumentException.class, repository::load);
  }

  /** 全量保存使用固定 Key 和统一 JSON 格式 */
  @Test
  void savesCompleteSnapshot() {
    when(redis.opsForValue()).thenReturn(values);
    List<CalendarVO> data = List.of(vo("2027-01-01", 3));

    repository.saveAll(data);

    verify(values).set(eq(RedisHolidayRepository.SNAPSHOT_KEY), eq(HolidayJsonCodec.toJson(data)));
  }
}
