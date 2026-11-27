package cn.bzvs.holiday.autoconfigure;

import cn.bzvs.holiday.autoconfigure.properties.HolidayProperties;
import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.repository.minio.MinioHolidayRepository;
import io.minio.MinioClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.util.Assert;

/** MinIO 节假日快照自动配置 */
@AutoConfiguration
@ConditionalOnClass(MinioClient.class)
@ConditionalOnProperty(name = "holiday.repository.type", havingValue = "minio")
public class MinioHolidayAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  public MinioClient holidayMinioClient(HolidayProperties properties) {
    HolidayProperties.MinioProperties minio = properties.getRepository().getMinio();
    Assert.hasText(minio.getEndpoint(), "holiday.repository.minio.endpoint 不能为空");
    Assert.hasText(minio.getAccessKey(), "holiday.repository.minio.access-key 不能为空");
    Assert.hasText(minio.getSecretKey(), "holiday.repository.minio.secret-key 不能为空");
    Assert.hasText(minio.getBucket(), "holiday.repository.minio.bucket 不能为空");
    return MinioClient.builder()
        .endpoint(minio.getEndpoint())
        .credentials(minio.getAccessKey(), minio.getSecretKey())
        .build();
  }

  @Bean
  @ConditionalOnMissingBean(HolidayRepository.class)
  public HolidayRepository minioHolidayRepository(
      MinioClient minioClient, HolidayProperties properties) {
    return new MinioHolidayRepository(
        minioClient, properties.getRepository().getMinio().getBucket());
  }
}
