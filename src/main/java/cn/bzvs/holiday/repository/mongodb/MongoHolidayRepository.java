package cn.bzvs.holiday.repository.mongodb;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.support.HolidayJsonCodec;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

/** MongoDB 完整节假日快照仓储 */
public class MongoHolidayRepository implements HolidayRepository {

  /** 固定集合名 */
  public static final String COLLECTION = "holiday_snapshot";

  private static final String DOCUMENT_ID = "current";

  private final MongoTemplate mongoTemplate;

  public MongoHolidayRepository(MongoTemplate mongoTemplate) {
    this.mongoTemplate = mongoTemplate;
  }

  @Override
  public Optional<List<CalendarVO>> load() {
    Document document = mongoTemplate.findOne(currentQuery(), Document.class, COLLECTION);
    if (document == null) {
      return Optional.empty();
    }
    List<CalendarVO> data = HolidayJsonCodec.fromJson(document.getString("data"));
    return data.isEmpty() ? Optional.empty() : Optional.of(data);
  }

  @Override
  public void saveAll(List<CalendarVO> calendarVOList) {
    Update update =
        new Update()
            .set("data", HolidayJsonCodec.toJson(calendarVOList))
            .set("updatedAt", Instant.now());
    mongoTemplate.upsert(currentQuery(), update, COLLECTION);
  }

  /** 当前快照文档查询条件 */
  private Query currentQuery() {
    return Query.query(Criteria.where("_id").is(DOCUMENT_ID));
  }
}
