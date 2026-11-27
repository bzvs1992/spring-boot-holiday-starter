package cn.bzvs.holiday.autoconfigure;

import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.repository.redis.RedisHolidayRepository;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

/** Redis 节假日快照自动配置 */
@AutoConfiguration(
    afterName = "org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration")
@ConditionalOnClass(StringRedisTemplate.class)
@ConditionalOnBean(StringRedisTemplate.class)
@ConditionalOnProperty(name = "holiday.repository.type", havingValue = "redis")
public class RedisHolidayAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean(HolidayRepository.class)
  public HolidayRepository redisHolidayRepository(StringRedisTemplate redisTemplate) {
    return new RedisHolidayRepository(redisTemplate);
  }
}
