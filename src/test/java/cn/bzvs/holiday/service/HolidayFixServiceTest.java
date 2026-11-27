package cn.bzvs.holiday.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import cn.bzvs.holiday.autoconfigure.HolidayDataLoader;
import cn.bzvs.holiday.autoconfigure.properties.HolidayProperties;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;

/** 节假日修复服务生命周期测试 */
class HolidayFixServiceTest {

  /** 构造时初始化，reset 委托强制刷新 */
  @Test
  void delegatesLifecycleToLoader() {
    HolidayProperties properties = new HolidayProperties();
    HolidayDataLoader loader = mock(HolidayDataLoader.class);

    HolidayFixService service =
        new HolidayFixService(properties, new DefaultResourceLoader(), loader);
    service.reset();

    verify(loader).initialize();
    verify(loader).reset();
  }

  /** fix 只修复内存，不触发 reset 或外部快照写入 */
  @Test
  void fixDoesNotRefreshRepository() {
    HolidayProperties properties = new HolidayProperties();
    HolidayDataLoader loader = mock(HolidayDataLoader.class);
    HolidayFixService service =
        new HolidayFixService(properties, new DefaultResourceLoader(), loader);

    assertTrue(service.fix("[{\"date\":\"2027-01-01\",\"status\":3}]"));

    verify(loader, never()).reset();
  }
}
