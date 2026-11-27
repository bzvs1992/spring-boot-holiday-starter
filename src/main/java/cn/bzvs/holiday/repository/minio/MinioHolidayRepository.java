package cn.bzvs.holiday.repository.minio;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.support.HolidayJsonCodec;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.ErrorResponseException;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/** MinIO 完整节假日快照仓储 */
public class MinioHolidayRepository implements HolidayRepository {

  /** 固定对象名 */
  public static final String OBJECT_NAME = "holiday/snapshot.json";

  private final MinioClient minioClient;
  private final String bucket;

  public MinioHolidayRepository(MinioClient minioClient, String bucket) {
    this.minioClient = minioClient;
    this.bucket = bucket;
  }

  @Override
  public Optional<List<CalendarVO>> load() {
    try (InputStream input =
        minioClient.getObject(GetObjectArgs.builder().bucket(bucket).object(OBJECT_NAME).build())) {
      List<CalendarVO> data =
          HolidayJsonCodec.fromJson(new String(input.readAllBytes(), StandardCharsets.UTF_8));
      return data.isEmpty() ? Optional.empty() : Optional.of(data);
    } catch (ErrorResponseException ex) {
      if (ex.errorResponse() != null && "404".equals(ex.errorResponse().code())) {
        return Optional.empty();
      }
      throw new IllegalStateException("读取 MinIO 节假日快照失败", ex);
    } catch (Exception ex) {
      throw new IllegalStateException("读取 MinIO 节假日快照失败", ex);
    }
  }

  @Override
  public void saveAll(List<CalendarVO> calendarVOList) {
    byte[] bytes = HolidayJsonCodec.toJson(calendarVOList).getBytes(StandardCharsets.UTF_8);
    try {
      minioClient.putObject(
          PutObjectArgs.builder().bucket(bucket).object(OBJECT_NAME).stream(
                  new ByteArrayInputStream(bytes), bytes.length, -1)
              .contentType("application/json")
              .build());
    } catch (Exception ex) {
      throw new IllegalStateException("写入 MinIO 节假日快照失败", ex);
    }
  }
}
