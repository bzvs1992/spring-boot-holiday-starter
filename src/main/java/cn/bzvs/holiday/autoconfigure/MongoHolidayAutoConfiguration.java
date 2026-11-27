package cn.bzvs.holiday.autoconfigure;

import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.repository.mongodb.MongoHolidayRepository;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.core.MongoTemplate;

/** MongoDB 节假日快照自动配置 */
@AutoConfiguration(
    afterName = "org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration")
@ConditionalOnClass(MongoTemplate.class)
@ConditionalOnBean(MongoTemplate.class)
@ConditionalOnProperty(name = "holiday.repository.type", havingValue = "mongodb")
public class MongoHolidayAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean(HolidayRepository.class)
  public HolidayRepository mongoHolidayRepository(MongoTemplate mongoTemplate) {
    return new MongoHolidayRepository(mongoTemplate);
  }
}
