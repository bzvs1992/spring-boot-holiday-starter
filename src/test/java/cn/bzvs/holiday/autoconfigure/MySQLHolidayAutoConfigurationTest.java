package cn.bzvs.holiday.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.repository.MemoryHolidayRepository;
import cn.bzvs.holiday.repository.mysql.MySQLHolidayRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.jdbc.core.JdbcTemplate;

/** MySQL 快照自动配置测试 */
class MySQLHolidayAutoConfigurationTest {

  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(MySQLHolidayAutoConfiguration.class));

  /** 配置 MySQL 且存在 JdbcTemplate 时装配 MySQL 仓储 */
  @Test
  void configuresMysqlRepository() {
    runner
        .withPropertyValues("holiday.repository.type=mysql")
        .withBean(JdbcTemplate.class, () -> mock(JdbcTemplate.class))
        .run(context -> assertThat(context).hasSingleBean(MySQLHolidayRepository.class));
  }

  /** 用户仓储 Bean 优先 */
  @Test
  void userRepositoryWins() {
    runner
        .withPropertyValues("holiday.repository.type=mysql")
        .withBean(JdbcTemplate.class, () -> mock(JdbcTemplate.class))
        .withBean(HolidayRepository.class, MemoryHolidayRepository::new)
        .run(
            context ->
                assertThat(context.getBean(HolidayRepository.class))
                    .isInstanceOf(MemoryHolidayRepository.class));
  }
}
