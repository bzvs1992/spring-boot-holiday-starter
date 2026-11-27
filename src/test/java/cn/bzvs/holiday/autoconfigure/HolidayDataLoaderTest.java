package cn.bzvs.holiday.autoconfigure;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.bzvs.holiday.autoconfigure.properties.HolidayProperties;
import cn.bzvs.holiday.datasource.HolidayDataSource;
import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.repository.HolidayRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** 节假日数据加载生命周期测试 */
class HolidayDataLoaderTest {

  private HolidayProperties properties;

  @BeforeEach
  void setUp() {
    ConstantData.init(List.of());
    properties = new HolidayProperties();
    properties.setType("network");
  }

  /** 构造日历对象 */
  private CalendarVO vo(String date, int status) {
    CalendarVO value = new CalendarVO();
    value.setDate(date);
    value.setStatus(status);
    return value;
  }

  /** 启动优先读取快照且不访问数据源 */
  @Test
  void initializeUsesSnapshotWhenPresent() {
    AtomicInteger sourceCalls = new AtomicInteger();
    HolidayDataSource source =
        years -> {
          sourceCalls.incrementAndGet();
          return List.of(vo("2027-02-01", 3));
        };
    HolidayRepository repository =
        new HolidayRepository() {
          @Override
          public Optional<List<CalendarVO>> load() {
            return Optional.of(List.of(vo("2027-01-01", 3)));
          }

          @Override
          public void saveAll(List<CalendarVO> calendarVOList) {}
        };

    new HolidayDataLoader(properties, source, repository).initialize();

    assertEquals(0, sourceCalls.get());
    assertEquals("2027-01-01", ConstantData.getAllDateMap().keySet().iterator().next());
  }

  /** 快照缺失时从数据源加载并写回 */
  @Test
  void initializeLoadsSourceAndSavesSnapshotWhenMissing() {
    AtomicInteger saves = new AtomicInteger();
    HolidayDataSource source = years -> List.of(vo("2027-01-01", 3));
    HolidayRepository repository =
        new HolidayRepository() {
          @Override
          public Optional<List<CalendarVO>> load() {
            return Optional.empty();
          }

          @Override
          public void saveAll(List<CalendarVO> calendarVOList) {
            saves.incrementAndGet();
          }
        };

    new HolidayDataLoader(properties, source, repository).initialize();

    assertEquals(1, saves.get());
    assertTrue(ConstantData.getAllDateMap().containsKey("2027-01-01"));
  }

  /** 启动写快照失败时仍初始化内存 */
  @Test
  void initializeKeepsMemoryAvailableWhenSaveFails() {
    HolidayDataSource source = years -> List.of(vo("2027-01-01", 3));
    HolidayRepository repository =
        new HolidayRepository() {
          @Override
          public Optional<List<CalendarVO>> load() {
            return Optional.empty();
          }

          @Override
          public void saveAll(List<CalendarVO> calendarVOList) {
            throw new IllegalStateException("storage unavailable");
          }
        };

    assertDoesNotThrow(() -> new HolidayDataLoader(properties, source, repository).initialize());
    assertTrue(ConstantData.getAllDateMap().containsKey("2027-01-01"));
  }

  /** reset 忽略旧快照并强制覆盖 */
  @Test
  void resetForcesSourceReloadAndOverwrite() {
    properties.setYears(Set.of(2027));
    AtomicInteger saves = new AtomicInteger();
    HolidayDataSource source = years -> List.of(vo("2027-02-01", 3));
    HolidayRepository repository =
        new HolidayRepository() {
          @Override
          public Optional<List<CalendarVO>> load() {
            return Optional.of(List.of(vo("2027-01-01", 3)));
          }

          @Override
          public void saveAll(List<CalendarVO> calendarVOList) {
            saves.incrementAndGet();
          }
        };
    HolidayDataLoader loader = new HolidayDataLoader(properties, source, repository);
    ConstantData.init(List.of(vo("2027-01-01", 3)));

    loader.reset();

    assertEquals(1, saves.get());
    assertTrue(ConstantData.getAllDateMap().containsKey("2027-02-01"));
    assertTrue(!ConstantData.getAllDateMap().containsKey("2027-01-01"));
  }

  /** reset 写快照失败时保留旧缓存 */
  @Test
  void resetPreservesOldCacheWhenSaveFails() {
    HolidayDataSource source = years -> List.of(vo("2027-02-01", 3));
    HolidayRepository repository =
        new HolidayRepository() {
          @Override
          public Optional<List<CalendarVO>> load() {
            return Optional.empty();
          }

          @Override
          public void saveAll(List<CalendarVO> calendarVOList) {
            throw new IllegalStateException("storage unavailable");
          }
        };
    ConstantData.init(List.of(vo("2027-01-01", 3)));

    assertThrows(
        IllegalStateException.class,
        () -> new HolidayDataLoader(properties, source, repository).reset());
    assertTrue(ConstantData.getAllDateMap().containsKey("2027-01-01"));
  }

  /** 不可变 years 集合会被复制并补充当前年份 */
  @Test
  void immutableYearsAreCopied() {
    properties.setYears(Set.of(2027));
    HolidayDataSource source =
        years -> {
          assertTrue(years.contains(2027));
          assertTrue(years.contains(LocalDate.now().getYear()));
          return List.of(vo("2027-01-01", 3));
        };
    HolidayRepository repository = new MemoryHolidayRepositoryForTest();

    new HolidayDataLoader(properties, source, repository).reset();
  }

  /** 测试用空仓储 */
  private static class MemoryHolidayRepositoryForTest implements HolidayRepository {
    @Override
    public Optional<List<CalendarVO>> load() {
      return Optional.empty();
    }

    @Override
    public void saveAll(List<CalendarVO> calendarVOList) {}
  }
}
