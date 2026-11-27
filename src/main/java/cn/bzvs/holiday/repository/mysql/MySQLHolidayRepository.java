package cn.bzvs.holiday.repository.mysql;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.support.HolidayJsonCodec;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;

/** MySQL 完整节假日快照仓储 */
public class MySQLHolidayRepository implements HolidayRepository {

  static final String SELECT_SQL = "SELECT data FROM holiday_snapshot WHERE id = 1";
  static final String UPSERT_SQL =
      "INSERT INTO holiday_snapshot (id, data, updated_at) VALUES (1, ?, CURRENT_TIMESTAMP) "
          + "ON DUPLICATE KEY UPDATE data = VALUES(data), updated_at = CURRENT_TIMESTAMP";

  private final JdbcTemplate jdbcTemplate;

  public MySQLHolidayRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @Override
  public Optional<List<CalendarVO>> load() {
    List<String> rows = jdbcTemplate.queryForList(SELECT_SQL, String.class);
    if (rows.isEmpty()) {
      return Optional.empty();
    }
    List<CalendarVO> data = HolidayJsonCodec.fromJson(rows.get(0));
    return data.isEmpty() ? Optional.empty() : Optional.of(data);
  }

  @Override
  public void saveAll(List<CalendarVO> calendarVOList) {
    jdbcTemplate.update(UPSERT_SQL, HolidayJsonCodec.toJson(calendarVOList));
  }
}
