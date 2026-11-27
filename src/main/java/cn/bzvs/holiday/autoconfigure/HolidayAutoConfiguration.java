package cn.bzvs.holiday.autoconfigure;

import cn.bzvs.holiday.autoconfigure.properties.HolidayProperties;
import cn.bzvs.holiday.datasource.BaiduDataSource;
import cn.bzvs.holiday.datasource.CompositeHolidayDataSource;
import cn.bzvs.holiday.datasource.GovCnDataSource;
import cn.bzvs.holiday.datasource.HolidayDataSource;
import cn.bzvs.holiday.datasource.LocalFileDataSource;
import cn.bzvs.holiday.repository.HolidayRepository;
import cn.bzvs.holiday.repository.MemoryHolidayRepository;
import cn.bzvs.holiday.service.HolidayFixService;
import cn.bzvs.holiday.service.HolidayService;
import cn.bzvs.holiday.util.ApplicationContextUtil;
import cn.hutool.core.io.FileUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.Assert;

/**
 * 组件自动配置
 *
 * @author bzvs
 * @date 2024-12-04
 * @since 1.0.0
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(HolidayProperties.class)
public class HolidayAutoConfiguration {

  /** 配置对象 */
  private final HolidayProperties properties;

  /** 资源加载Loader */
  private final ResourceLoader resourceLoader;

  /**
   * 构造函数（local 模式下校验配置文件存在且格式正确）
   *
   * @param properties 配置对象
   * @param resourceLoader 资源加载Loader
   */
  public HolidayAutoConfiguration(HolidayProperties properties, ResourceLoader resourceLoader) {
    this.properties = properties;
    this.resourceLoader = resourceLoader;
    checkLocalConfigFile();
  }

  /**
   * 应用程序上下文工具类
   *
   * @return ApplicationContextUtil
   */
  @Bean
  @ConditionalOnMissingBean
  public ApplicationContextUtil applicationContextUtil() {
    return new ApplicationContextUtil();
  }

  /**
   * 节假日相关的日历服务
   *
   * @return HolidayService
   */
  @Bean
  @ConditionalOnMissingBean
  public HolidayService holidayService() {
    return new HolidayService();
  }

  /**
   * 节假日数据源
   *
   * @return HolidayDataSource
   */
  @Bean
  @ConditionalOnMissingBean
  public HolidayDataSource holidayDataSource() {
    if ("local".equals(properties.getType())) {
      return new LocalFileDataSource(properties, resourceLoader);
    }
    List<HolidayDataSource> sources = new ArrayList<>();
    for (String name : properties.getOnline().getSources()) {
      if ("govcn".equalsIgnoreCase(name)) {
        sources.add(new GovCnDataSource(properties.getOnline()));
      } else if ("baidu".equalsIgnoreCase(name)) {
        sources.add(new BaiduDataSource());
      } else {
        throw new IllegalArgumentException("不支持的在线节假日数据源: " + name);
      }
    }
    if (sources.isEmpty()) {
      throw new IllegalArgumentException("holiday.online.sources 至少需要配置一个数据源");
    }
    return new CompositeHolidayDataSource(sources);
  }

  /**
   * 默认内存快照仓储
   *
   * @return HolidayRepository
   */
  @Bean
  @ConditionalOnMissingBean
  @ConditionalOnProperty(
      name = "holiday.repository.type",
      havingValue = "memory",
      matchIfMissing = true)
  public HolidayRepository holidayRepository() {
    return new MemoryHolidayRepository();
  }

  /**
   * 节假日数据加载器
   *
   * @return HolidayDataLoader
   */
  @Bean
  @ConditionalOnMissingBean
  public HolidayDataLoader holidayDataLoader(
      HolidayDataSource dataSource, HolidayRepository repository) {
    return new HolidayDataLoader(properties, dataSource, repository);
  }

  /**
   * 节假日相关的日历修复服务（构造时触发数据加载）
   *
   * @return HolidayFixService
   */
  @Bean
  @ConditionalOnMissingBean
  public HolidayFixService holidayFixService(HolidayDataLoader dataLoader) {
    return new HolidayFixService(properties, resourceLoader, dataLoader);
  }

  /** local 模式下校验 JSON 配置文件存在且格式正确 */
  private void checkLocalConfigFile() {
    if (!"local".equals(this.properties.getType())) {
      return;
    }
    // 后缀校验需先于存在性判断：hutool FileUtil.exist 对 classpath 资源也会返回 true，
    // 若先判存在会导致非 .json 的 classpath 文件跳过后缀校验
    Resource resource = this.resourceLoader.getResource(this.properties.getPath());
    String filename = resource.getFilename();
    Assert.state(
        filename != null && filename.toLowerCase(Locale.ROOT).endsWith(".json"),
        "The file format is incorrect, location: "
            + resource
            + " (please configure a json file or check your Holiday configuration)");
    // 外部系统路径文件或 classpath 资源文件
    Assert.state(
        FileUtil.exist(this.properties.getPath()) || resource.exists(),
        "Cannot find config location: "
            + resource
            + " (please add config file or check your Holiday configuration)");
  }
}
