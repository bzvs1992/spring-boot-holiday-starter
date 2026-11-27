package cn.bzvs.holiday.autoconfigure;

import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.repository.mysql.MySQLHolidayRepository;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

/** MySQL 节假日快照自动配置 */
@AutoConfiguration(
    afterName = "org.springframework.boot.autoconfigure.jdbc.JdbcTemplateAutoConfiguration")
@ConditionalOnClass(JdbcTemplate.class)
@ConditionalOnBean(JdbcTemplate.class)
@ConditionalOnProperty(name = "holiday.repository.type", havingValue = "mysql")
public class MySQLHolidayAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean(HolidayRepository.class)
  public HolidayRepository mysqlHolidayRepository(JdbcTemplate jdbcTemplate) {
    return new MySQLHolidayRepository(jdbcTemplate);
  }
}
