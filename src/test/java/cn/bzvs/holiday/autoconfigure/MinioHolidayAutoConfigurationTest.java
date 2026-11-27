package cn.bzvs.holiday.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import cn.bzvs.holiday.autoconfigure.properties.HolidayProperties;
import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.repository.MemoryHolidayRepository;
import cn.bzvs.holiday.repository.minio.MinioHolidayRepository;
import io.minio.MinioClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

/** MinIO 快照自动配置测试 */
class MinioHolidayAutoConfigurationTest {

  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(MinioHolidayAutoConfiguration.class))
          .withUserConfiguration(PropertiesConfiguration.class);

  private static final String[] MINIO_PROPERTIES = {
    "holiday.repository.type=minio",
    "holiday.repository.minio.endpoint=http://127.0.0.1:9000",
    "holiday.repository.minio.access-key=test",
    "holiday.repository.minio.secret-key=test",
    "holiday.repository.minio.bucket=holiday"
  };

  /** 测试配置属性绑定 */
  @Configuration(proxyBeanMethods = false)
  @EnableConfigurationProperties(HolidayProperties.class)
  static class PropertiesConfiguration {}

  /** 配置完整时创建客户端和仓储 */
  @Test
  void configuresMinioRepository() {
    runner
        .withPropertyValues(MINIO_PROPERTIES)
        .run(
            context -> {
              assertThat(context).hasSingleBean(MinioClient.class);
              assertThat(context).hasSingleBean(MinioHolidayRepository.class);
            });
  }

  /** 用户客户端 Bean 优先 */
  @Test
  void userClientWins() {
    runner
        .withPropertyValues(MINIO_PROPERTIES)
        .withBean(MinioClient.class, () -> mock(MinioClient.class))
        .run(context -> assertThat(context).hasSingleBean(MinioHolidayRepository.class));
  }

  /** 用户仓储 Bean 优先 */
  @Test
  void userRepositoryWins() {
    runner
        .withPropertyValues(MINIO_PROPERTIES)
        .withBean(HolidayRepository.class, MemoryHolidayRepository::new)
        .run(
            context ->
                assertThat(context.getBean(HolidayRepository.class))
                    .isInstanceOf(MemoryHolidayRepository.class));
  }

  /** 缺少 bucket 时明确失败 */
  @Test
  void failsWhenBucketMissing() {
    runner
        .withPropertyValues(
            "holiday.repository.type=minio",
            "holiday.repository.minio.endpoint=http://127.0.0.1:9000",
            "holiday.repository.minio.access-key=test",
            "holiday.repository.minio.secret-key=test")
        .run(context -> assertThat(context).hasFailed());
  }
}
