package cn.bzvs.holiday.datasource;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

/** 百度在线数据源测试 */
class BaiduDataSourceTest {

  /** 空年份集合不发起网络请求 */
  @Test
  void emptyYearsReturnEmpty() {
    assertTrue(new BaiduDataSource().load(Set.of()).isEmpty());
  }
}
