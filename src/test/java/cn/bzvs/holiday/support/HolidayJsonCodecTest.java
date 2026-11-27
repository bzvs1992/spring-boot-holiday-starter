package cn.bzvs.holiday.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.bzvs.holiday.entity.vo.CalendarVO;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 节假日快照编解码测试 */
class HolidayJsonCodecTest {

  /** 构造日历对象 */
  private CalendarVO vo(String date, int status) {
    CalendarVO value = new CalendarVO();
    value.setDate(date);
    value.setStatus(status);
    return value;
  }

  /** 合法快照可序列化并完整还原 */
  @Test
  void roundTripPreservesSnapshot() {
    List<CalendarVO> source = List.of(vo("2027-01-01", 3), vo("2027-01-31", 2));

    String json = HolidayJsonCodec.toJson(source);

    assertEquals(source, HolidayJsonCodec.fromJson(json));
  }

  /** 空数组按空快照处理 */
  @Test
  void emptyArrayReturnsEmptySnapshot() {
    assertTrue(HolidayJsonCodec.fromJson("[]").isEmpty());
  }

  /** 非法日期格式被拒绝 */
  @Test
  void rejectsInvalidDate() {
    assertThrows(
        IllegalArgumentException.class, () -> HolidayJsonCodec.toJson(List.of(vo("2027-1-1", 3))));
  }

  /** 不存在的日期被拒绝 */
  @Test
  void rejectsNonExistingDate() {
    assertThrows(
        IllegalArgumentException.class,
        () -> HolidayJsonCodec.toJson(List.of(vo("2027-02-30", 3))));
  }

  /** 非法状态码被拒绝 */
  @Test
  void rejectsInvalidStatus() {
    assertThrows(
        IllegalArgumentException.class,
        () -> HolidayJsonCodec.toJson(List.of(vo("2027-01-01", 4))));
  }

  /** 重复日期被拒绝 */
  @Test
  void rejectsDuplicateDate() {
    assertThrows(
        IllegalArgumentException.class,
        () -> HolidayJsonCodec.toJson(List.of(vo("2027-01-01", 3), vo("2027-01-01", 2))));
  }
}
