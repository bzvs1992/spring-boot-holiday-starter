<p align="center">
    <img src="https://git.bzvs.cn/logo.png" />
</p>
<h1 align="center" style="margin: 30px 0 30px; font-weight: bold;">Spring-boot-holiday-starter v2.0.0</h1>
<h4 align="center">一个轻量级节假日判断的小工具！</h4>
<p align="center">
<a href="https://github.com/bzvs1992/spring-boot-holiday-starter/actions/workflows/ci.yml"><img src="https://github.com/bzvs1992/spring-boot-holiday-starter/actions/workflows/ci.yml/badge.svg"></a>
<a href="https://gitee.com/bzvs_team/spring-boot-holiday-starter/stargazers"><img src="https://gitee.com/bzvs_team/spring-boot-holiday-starter/badge/star.svg"></a>
	<a href="https://gitee.com/bzvs_team/spring-boot-holiday-starter/members"><img src="https://gitee.com/bzvs_team/spring-boot-holiday-starter/badge/fork.svg"></a>
	<a href="https://github.com/bzvs1992/spring-boot-holiday-starter"><img src="https://img.shields.io/github/stars/bzvs1992/spring-boot-holiday-starter?style=flat-square&logo=GitHub"></a>
	<a href="https://github.com/bzvs1992/spring-boot-holiday-starter/network/members"><img src="https://img.shields.io/github/forks/bzvs1992/spring-boot-holiday-starter?style=flat-square&logo=GitHub"></a>
	<a href="https://github.com/bzvs1992/spring-boot-holiday-starter/watchers"><img src="https://img.shields.io/github/watchers/bzvs1992/spring-boot-holiday-starter?style=flat-square&logo=GitHub"></a>
	<a href="https://github.com/bzvs1992/spring-boot-holiday-starter/issues"><img src="https://img.shields.io/github/issues/bzvs1992/spring-boot-holiday-starter.svg?style=flat-square&logo=GitHub"></a>
	<a href="https://github.com/bzvs1992/spring-boot-holiday-starter/blob/master/LICENSE"><img src="https://img.shields.io/github/license/bzvs1992/spring-boot-holiday-starter.svg?style=flat-square"></a>
</p>

---

## 前言

-  由于项目原因，服务器无网络访问权限，在一些场景下需要判断是否是节假日，所以写了一个工具类，方便使用。
-  开源不易，点个 star 鼓励一下吧！


## 介绍

**Spring-boot-holiday-starter** 一个轻量级节假日判断的小工具，主要解决：获取节假日数据 和 判断是否是节假日。
- 支持说明
  - Spring Boot 3.5.x / 4.x（自 2.0.0 起不再兼容 Spring Boot 2.x）
  - JDK 17+（推荐 Java 21+，可充分适配 Spring Boot 4 虚拟线程运行时）

## 使用
-  yml 配置
```yaml
holiday:
  ## 数据来源：network 在线模式（默认govcn官方通知，失败回退百度）；local 本地JSON文件
  type: network
  ## 在线模式下需要初始化的年份；未配置时自动补充当前年份
  years:
    - 2026
    - 2027
  ## 在线数据源顺序，可选 govcn、baidu
  online:
    sources: [govcn, baidu]
    connect-timeout-ms: 3000
    read-timeout-ms: 10000
    max-response-bytes: 2097152
  ## 完整快照仓储：memory、redis、mysql、minio、mongodb
  repository:
    type: memory
  ## 本地模式数据路径，优先系统路径，其次 classpath 资源
  path: /config/holiday.json
```

- HolidayService 接口（用于 获取日历数据 及 节假日/工作日/补班/周末 判断）
  - getDate 方法： 获取日历数据
  - isHoliday 方法： 是否是节假日
  - isWorkDay 方法： 是否是工作日或补班
  - isWeekend 方法： 是否是周末

- HolidayFixService 接口 （用于修复日历数据及本地模式下更新JSON文件）
  - reset 方法： 强制从数据源刷新，并覆盖外部快照
  - fix 方法：修复内存缓存，不写外部快照
  - updateFile 方法： 本地模式下更新JSON文件

### 完整快照存储

启动时优先读取外部快照；快照不存在时从 `network/local` 数据源加载并写入。`reset()` 强制重新加载并覆盖快照，日期查询始终使用内存缓存。

外部依赖均为 optional，使用时需按后端添加对应依赖：

| repository.type | 需要添加的依赖 | 快照位置 |
| --- | --- | --- |
| `redis` | `org.springframework.boot:spring-boot-starter-data-redis` | Redis Key `holiday:snapshot:v1` |
| `mysql` | `spring-boot-starter-jdbc`、`com.mysql:mysql-connector-j` | 表 `holiday_snapshot` |
| `minio` | `io.minio:minio:8.5.17` | 对象 `holiday/snapshot.json` |
| `mongodb` | `org.springframework.boot:spring-boot-starter-data-mongodb` | 集合 `holiday_snapshot`，文档 `_id=current` |

MySQL 建表脚本位于 Starter 的 `holiday-schema.sql`，可手工执行或配置 `spring.sql.init.schema-locations=classpath:holiday-schema.sql`。MinIO bucket 必须预先创建：

```yaml
holiday:
  repository:
    type: minio
    minio:
      endpoint: http://127.0.0.1:9000
      access-key: your-access-key
      secret-key: your-secret-key
      bucket: holiday
```

注：JSON文件可通过 GenerateHolidayTest 进行生成, 示例可参考 HolidayTest

## 计划
- [x] 自动解析官方《节假日安排的通知》，提供多种在线解析方式
- [x] 支持redis
- [x] 支持mysql
- [x] 支持minio
- [x] 支持mongodb
