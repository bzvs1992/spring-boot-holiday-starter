package cn.bzvs.holiday.parser;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import java.util.List;

/** 官方节假日通知解析器 */
public interface OfficialNoticeParser {

  /**
   * 解析通知正文
   *
   * @param html 通知 HTML
   * @param year 通知年度
   * @return 节假日与补班数据
   */
  List<CalendarVO> parse(String html, int year);
}
