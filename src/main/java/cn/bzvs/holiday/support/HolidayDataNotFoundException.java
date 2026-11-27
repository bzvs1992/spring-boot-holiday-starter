package cn.bzvs.holiday.support;

/** 节假日数据源无法提供完整数据时抛出 */
public class HolidayDataNotFoundException extends RuntimeException {

  public HolidayDataNotFoundException(String message) {
    super(message);
  }

  public HolidayDataNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }
}
