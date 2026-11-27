package cn.bzvs.holiday.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.repository.MemoryHolidayRepository;
import cn.bzvs.holiday.repository.redis.RedisHolidayRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.redis.core.StringRedisTemplate;

/** Redis 快照自动配置测试 */
class RedisHolidayAutoConfigurationTest {

  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(RedisHolidayAutoConfiguration.class));

  /** 配置 Redis 且存在模板时装配 Redis 仓储 */
  @Test
  void configuresRedisRepository() {
    runner
        .withPropertyValues("holiday.repository.type=redis")
        .withBean(StringRedisTemplate.class, () -> mock(StringRedisTemplate.class))
        .run(context -> assertThat(context).hasSingleBean(RedisHolidayRepository.class));
  }

  /** 未配置 Redis 时不装配 */
  @Test
  void doesNotConfigureByDefault() {
    runner.run(context -> assertThat(context).doesNotHaveBean(HolidayRepository.class));
  }

  /** 用户仓储 Bean 优先 */
  @Test
  void userRepositoryWins() {
    runner
        .withPropertyValues("holiday.repository.type=redis")
        .withBean(StringRedisTemplate.class, () -> mock(StringRedisTemplate.class))
        .withBean(HolidayRepository.class, MemoryHolidayRepository::new)
        .run(
            context -> {
              assertThat(context).hasSingleBean(HolidayRepository.class);
              assertThat(context.getBean(HolidayRepository.class))
                  .isInstanceOf(MemoryHolidayRepository.class);
            });
  }
}
