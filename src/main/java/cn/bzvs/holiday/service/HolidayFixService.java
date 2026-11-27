package cn.bzvs.holiday.service;

import cn.bzvs.holiday.autoconfigure.HolidayDataLoader;
import cn.bzvs.holiday.autoconfigure.properties.HolidayProperties;
import cn.bzvs.holiday.datasource.BaiduDataSource;
import cn.bzvs.holiday.datasource.HolidayDataSource;
import cn.bzvs.holiday.datasource.LocalFileDataSource;
import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.repository.MemoryHolidayRepository;
import cn.bzvs.holiday.util.HolidayFix;
import java.io.File;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;

/**
 * 节假日相关的日历修复服务
 *
 * @author bzvs
 * @date 2024-12-06
 * @since 1.0.0
 */
@Slf4j
public class HolidayFixService {

  /** 配置对象 */
  private final HolidayProperties properties;

  /** 资源加载器 */
  private final ResourceLoader resourceLoader;

  /** 数据加载与快照生命周期 */
  private final HolidayDataLoader dataLoader;

  /**
   * 兼容构造器，直接实例化时使用本地源或百度源与 memory 仓储
   *
   * @param properties 配置
   * @param resourceLoader 资源加载Loader
   */
  public HolidayFixService(HolidayProperties properties, ResourceLoader resourceLoader) {
    this(properties, resourceLoader, createDefaultLoader(properties, resourceLoader));
  }

  /** 创建直接实例化时使用的默认数据加载器 */
  private static HolidayDataLoader createDefaultLoader(
      HolidayProperties properties, ResourceLoader resourceLoader) {
    HolidayDataSource source =
        "local".equals(properties.getType())
            ? new LocalFileDataSource(properties, resourceLoader)
            : new BaiduDataSource();
    return new HolidayDataLoader(properties, source, new MemoryHolidayRepository());
  }

  /**
   * Spring 自动配置构造器
   *
   * @param properties 配置
   * @param resourceLoader 资源加载Loader
   * @param dataLoader 数据加载器
   */
  @Autowired
  public HolidayFixService(
      HolidayProperties properties, ResourceLoader resourceLoader, HolidayDataLoader dataLoader) {
    this.properties = properties;
    this.resourceLoader = resourceLoader;
    this.dataLoader = dataLoader;
    try {
      dataLoader.initialize();
    } catch (Exception e) {
      log.error("数据初始化失败", e);
    }
  }

  /** 数据重置并刷新 */
  public void reset() {
    try {
      dataLoader.reset();
    } catch (Exception e) {
      log.error("数据重置失败", e);
    }
  }

  /**
   * 修复缓存数据
   *
   * @param file JSON文件
   * @return 是否修复成功
   */
  public boolean fix(File file) {
    return HolidayFix.fix(file, false, properties);
  }

  /**
   * 修复缓存数据
   *
   * @param json JSON数据
   * @return 是否修复成功
   */
  public boolean fix(String json) {
    return HolidayFix.fix(json, false, properties);
  }

  /**
   * 修复缓存数据
   *
   * @param calendarVOList 对象列表
   * @return 是否修复成功
   */
  public boolean fix(List<CalendarVO> calendarVOList) {
    return HolidayFix.fix(calendarVOList, false, properties);
  }

  /**
   * 修复缓存数据并更新本地JSON文件
   *
   * @param file JSON文件
   * @param updateFile 是否更新文件
   * @return 是否修复成功
   */
  public boolean fix(File file, boolean updateFile) {
    return HolidayFix.fix(file, updateFile, properties);
  }

  /**
   * 修复缓存数据并更新本地JSON文件
   *
   * @param json JSON数据
   * @param updateFile 是否更新文件
   * @return 是否修复成功
   */
  public boolean fix(String json, boolean updateFile) {
    return HolidayFix.fix(json, updateFile, properties);
  }

  /**
   * 修复缓存数据并更新本地JSON文件
   *
   * @param calendarVOList 对象列表
   * @param updateFile 是否更新文件
   * @return 是否修复成功
   */
  public boolean fix(List<CalendarVO> calendarVOList, boolean updateFile) {
    return HolidayFix.fix(calendarVOList, updateFile, properties);
  }

  /**
   * 更新 JSON 文件数据
   *
   * @return 是否更新成功
   */
  public boolean updateFile() {
    return HolidayFix.updateFile(properties);
  }
}
