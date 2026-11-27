package cn.bzvs.holiday.autoconfigure.properties;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** 节假日配置 */
@Data
@ConfigurationProperties(prefix = "holiday")
public class HolidayProperties {

  /** 类型：在线模式：network, 本地模式：local */
  private String type = "network";

  /** 配置 在线获取 模式下，数据获取的年份 */
  private Set<Integer> years;

  /** 配置 本地获取 模式下，数据路径 */
  private String path = "/config/holiday.json";

  /** 在线数据源配置 */
  private OnlineProperties online = new OnlineProperties();

  /** 快照仓储配置 */
  private RepositoryProperties repository = new RepositoryProperties();

  /** 在线数据源配置 */
  @Data
  public static class OnlineProperties {

    /** 按顺序尝试的数据源，可选 govcn、baidu */
    private List<String> sources = new ArrayList<>(List.of("govcn", "baidu"));

    /** 连接超时时间（毫秒） */
    private int connectTimeoutMs = 3000;

    /** 读取超时时间（毫秒） */
    private int readTimeoutMs = 10000;

    /** 单个 HTTP 响应最大字节数 */
    private int maxResponseBytes = 2 * 1024 * 1024;
  }

  /** 快照仓储配置 */
  @Data
  public static class RepositoryProperties {

    /** 仓储类型：memory、redis、mysql、minio、mongodb */
    private String type = "memory";

    /** MinIO 配置 */
    private MinioProperties minio = new MinioProperties();
  }

  /** MinIO 快照配置 */
  @Data
  public static class MinioProperties {

    /** MinIO 服务地址 */
    private String endpoint;

    /** 访问密钥 */
    private String accessKey;

    /** 秘密密钥 */
    private String secretKey;

    /** 预先创建的 bucket */
    private String bucket;
  }
}
