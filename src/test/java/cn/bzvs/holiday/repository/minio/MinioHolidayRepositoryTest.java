package cn.bzvs.holiday.repository.minio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import io.minio.GetObjectResponse;
import io.minio.MinioClient;
import io.minio.errors.ErrorResponseException;
import io.minio.messages.ErrorResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/** MinIO 节假日快照仓储测试 */
class MinioHolidayRepositoryTest {

  private final MinioClient client = mock(MinioClient.class);
  private final MinioHolidayRepository repository = new MinioHolidayRepository(client, "holiday");

  /** 构造日历对象 */
  private CalendarVO vo(String date, int status) {
    CalendarVO value = new CalendarVO();
    value.setDate(date);
    value.setStatus(status);
    return value;
  }

  /** 对象不存在时返回空快照 */
  @Test
  void missingObjectReturnsEmpty() throws Exception {
    ErrorResponseException notFound = mock(ErrorResponseException.class);
    ErrorResponse error = mock(ErrorResponse.class);
    when(notFound.errorResponse()).thenReturn(error);
    when(error.code()).thenReturn("404");
    when(client.getObject(any())).thenThrow(notFound);

    assertTrue(repository.load().isEmpty());
  }

  /** 合法对象完整还原 */
  @Test
  void loadsValidSnapshot() throws Exception {
    GetObjectResponse response = mock(GetObjectResponse.class);
    when(response.readAllBytes())
        .thenReturn("[{\"date\":\"2027-01-01\",\"status\":3}]".getBytes(StandardCharsets.UTF_8));
    when(client.getObject(any())).thenReturn(response);

    List<CalendarVO> result = repository.load().orElseThrow();

    assertEquals(1, result.size());
    assertEquals("2027-01-01", result.get(0).getDate());
  }

  /** 非 404 错误原样传播 */
  @Test
  void propagatesOtherErrors() throws Exception {
    ErrorResponseException failure = mock(ErrorResponseException.class);
    ErrorResponse error = mock(ErrorResponse.class);
    when(failure.errorResponse()).thenReturn(error);
    when(error.code()).thenReturn("500");
    when(client.getObject(any())).thenThrow(failure);

    assertThrows(IllegalStateException.class, repository::load);
  }

  /** 全量保存上传单个 JSON 对象 */
  @Test
  void uploadsCompleteSnapshot() throws Exception {
    repository.saveAll(List.of(vo("2027-01-01", 3)));

    verify(client).putObject(any());
  }
}
