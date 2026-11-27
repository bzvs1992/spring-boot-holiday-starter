package cn.bzvs.holiday.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.repository.MemoryHolidayRepository;
import cn.bzvs.holiday.repository.mongodb.MongoHolidayRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.mongodb.core.MongoTemplate;

/** MongoDB 快照自动配置测试 */
class MongoHolidayAutoConfigurationTest {

  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(MongoHolidayAutoConfiguration.class));

  /** 配置 MongoDB 且存在模板时装配 MongoDB 仓储 */
  @Test
  void configuresMongoRepository() {
    runner
        .withPropertyValues("holiday.repository.type=mongodb")
        .withBean(MongoTemplate.class, () -> mock(MongoTemplate.class))
        .run(context -> assertThat(context).hasSingleBean(MongoHolidayRepository.class));
  }

  /** 用户仓储 Bean 优先 */
  @Test
  void userRepositoryWins() {
    runner
        .withPropertyValues("holiday.repository.type=mongodb")
        .withBean(MongoTemplate.class, () -> mock(MongoTemplate.class))
        .withBean(HolidayRepository.class, MemoryHolidayRepository::new)
        .run(
            context ->
                assertThat(context.getBean(HolidayRepository.class))
                    .isInstanceOf(MemoryHolidayRepository.class));
  }
}
