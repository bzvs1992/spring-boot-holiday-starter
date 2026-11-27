package cn.bzvs.holiday.autoconfigure;

import cn.bzvs.holiday.autoconfigure.properties.HolidayProperties;
import cn.bzvs.holiday.datasource.HolidayDataSource;
import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.support.HolidayJsonCodec;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import lombok.extern.slf4j.Slf4j;

/** 节假日快照加载、刷新与内存缓存生命周期 */
@Slf4j
public class HolidayDataLoader {

  private final HolidayProperties properties;
  private final HolidayDataSource dataSource;
  private final HolidayRepository repository;

  public HolidayDataLoader(
      HolidayProperties properties, HolidayDataSource dataSource, HolidayRepository repository) {
    this.properties = properties;
    this.dataSource = dataSource;
    this.repository = repository;
  }

  /** 启动时优先读取快照，缺失则回源并尝试写入 */
  public void initialize() {
    Optional<List<CalendarVO>> snapshot = Optional.empty();
    try {
      snapshot = repository.load();
    } catch (Exception ex) {
      log.warn("读取节假日快照失败，将回退到配置数据源", ex);
    }
    if (snapshot.isPresent() && !snapshot.get().isEmpty()) {
      try {
        List<CalendarVO> validated =
            HolidayJsonCodec.fromJson(HolidayJsonCodec.toJson(snapshot.get()));
        ConstantData.init(validated);
        return;
      } catch (Exception ex) {
        log.warn("节假日快照校验失败，将回退到配置数据源", ex);
      }
    }

    List<CalendarVO> data = loadFromSource();
    try {
      repository.saveAll(data);
    } catch (Exception ex) {
      log.error("写入节假日快照失败，仍使用已加载的数据初始化内存", ex);
    }
    ConstantData.init(data);
  }

  /** 强制从配置数据源刷新，并先写快照再切换内存缓存 */
  public void reset() {
    List<CalendarVO> data = loadFromSource();
    repository.saveAll(data);
    ConstantData.init(data);
  }

  /** 复制年份配置并加载完整数据 */
  private List<CalendarVO> loadFromSource() {
    Set<Integer> years = new TreeSet<>();
    if (properties.getYears() != null) {
      years.addAll(properties.getYears());
    }
    if ("network".equals(properties.getType())) {
      years.add(LocalDate.now().getYear());
    }
    List<CalendarVO> data = dataSource.load(years);
    HolidayJsonCodec.toJson(data);
    return List.copyOf(data);
  }
}
