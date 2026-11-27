package cn.bzvs.holiday.repository.mongodb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import java.util.List;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

/** MongoDB 节假日快照仓储测试 */
class MongoHolidayRepositoryTest {

  private final MongoTemplate mongoTemplate = mock(MongoTemplate.class);
  private final MongoHolidayRepository repository = new MongoHolidayRepository(mongoTemplate);

  /** 构造日历对象 */
  private CalendarVO vo(String date, int status) {
    CalendarVO value = new CalendarVO();
    value.setDate(date);
    value.setStatus(status);
    return value;
  }

  /** 文档不存在时返回空快照 */
  @Test
  void missingDocumentReturnsEmpty() {
    when(mongoTemplate.findOne(
            any(Query.class), eq(Document.class), eq(MongoHolidayRepository.COLLECTION)))
        .thenReturn(null);

    assertTrue(repository.load().isEmpty());
  }

  /** 合法快照完整还原 */
  @Test
  void loadsValidSnapshot() {
    Document document = new Document("data", "[{\"date\":\"2027-01-01\",\"status\":3}]");
    when(mongoTemplate.findOne(
            any(Query.class), eq(Document.class), eq(MongoHolidayRepository.COLLECTION)))
        .thenReturn(document);

    List<CalendarVO> result = repository.load().orElseThrow();

    assertEquals(1, result.size());
    assertEquals("2027-01-01", result.get(0).getDate());
  }

  /** 非法快照明确失败 */
  @Test
  void rejectsInvalidSnapshot() {
    Document document = new Document("data", "not-json");
    when(mongoTemplate.findOne(
            any(Query.class), eq(Document.class), eq(MongoHolidayRepository.COLLECTION)))
        .thenReturn(document);

    assertThrows(IllegalArgumentException.class, repository::load);
  }

  /** 使用单文档 upsert 全量覆盖 */
  @Test
  void upsertsCompleteSnapshot() {
    repository.saveAll(List.of(vo("2027-01-01", 3)));

    verify(mongoTemplate).upsert(any(Query.class), any(), eq(MongoHolidayRepository.COLLECTION));
  }
}
