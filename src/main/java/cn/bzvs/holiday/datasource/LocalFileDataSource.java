package cn.bzvs.holiday.datasource;

import cn.bzvs.holiday.autoconfigure.properties.HolidayProperties;
import cn.bzvs.holiday.entity.vo.CalendarVO;
import cn.bzvs.holiday.util.HolidayUtil;
import java.util.List;
import java.util.Set;
import org.springframework.core.io.ResourceLoader;

/** 本地 JSON 文件数据源 */
public class LocalFileDataSource implements HolidayDataSource {

  private final HolidayProperties properties;
  private final ResourceLoader resourceLoader;

  public LocalFileDataSource(HolidayProperties properties, ResourceLoader resourceLoader) {
    this.properties = properties;
    this.resourceLoader = resourceLoader;
  }

  @Override
  public List<CalendarVO> load(Set<Integer> years) {
    try {
      return HolidayUtil.loadLocal(properties, resourceLoader);
    } catch (Exception ex) {
      throw new IllegalStateException("本地节假日数据加载失败", ex);
    }
  }
}
