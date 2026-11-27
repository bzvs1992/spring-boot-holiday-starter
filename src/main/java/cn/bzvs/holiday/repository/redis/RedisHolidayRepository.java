package cn.bzvs.holiday.repository.redis;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.support.HolidayJsonCodec;
import java.util.List;
import java.util.Optional;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;

/** Redis 完整节假日快照仓储 */
public class RedisHolidayRepository implements HolidayRepository {

  /** 固定快照 Key，便于多实例共享同一版本数据 */
  public static final String SNAPSHOT_KEY = "holiday:snapshot:v1";

  private final StringRedisTemplate redisTemplate;

  public RedisHolidayRepository(StringRedisTemplate redisTemplate) {
    this.redisTemplate = redisTemplate;
  }

  @Override
  public Optional<List<CalendarVO>> load() {
    String json = redisTemplate.opsForValue().get(SNAPSHOT_KEY);
    if (!StringUtils.hasText(json)) {
      return Optional.empty();
    }
    List<CalendarVO> data = HolidayJsonCodec.fromJson(json);
    return data.isEmpty() ? Optional.empty() : Optional.of(data);
  }

  @Override
  public void saveAll(List<CalendarVO> calendarVOList) {
    redisTemplate.opsForValue().set(SNAPSHOT_KEY, HolidayJsonCodec.toJson(calendarVOList));
  }
}
