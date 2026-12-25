# 校园宿舍卫生检查与扣分登记系统 —— 后端（Spring Boot）

全栈综合实训项目后端。技术口径按课程统一要求：JDK 17 + Maven 3.9.x + Spring Boot 4.0.8 + MySQL 8.4.x，
Web 依赖用 `spring-boot-starter-webmvc`（不是 `spring-boot-starter-web`），表结构用手写 `schema.sql`、`ddl-auto=validate`。

数据模型、接口、错误码、等级划分全部按 `01-产品需求设计文档`（《校园宿舍卫生检查与扣分登记系统需求分析与设计说明书》）落地：
**12 张表、19 个 REST 接口、A/B/C/D 四档等级、四类角色数据范围**。

## 1. 环境要求

| 项 | 版本 |
|-|-|
| JDK | 17 |
| Maven | 3.9.x（`settings.xml` 配阿里云镜像，mirror id `nxu-course-mirror`，mirrorOf 保持 `central`） |
| MySQL | 8.4.x，端口 3306，字符集 utf8mb4 |
| Spring Boot | 4.0.8 |

## 2. 建库

```sql
CREATE DATABASE train_12024242365 DEFAULT CHARACTER SET utf8mb4;
```

库名按任务书统一为 `train_<学号>`，本机学号 `12024242365`（已写进 `application.properties` 默认值，
换机器改库名或设环境变量 `DB_NAME`）。12 张表与种子数据由 `schema.sql`、`data.sql` 启动时自动执行
（`CREATE TABLE IF NOT EXISTS` + `INSERT IGNORE`，可重复执行，不需要手动建表）。

## 3. 配置

仓库提交 `application-example.properties`，复制成 `application.properties` 再改。数据库密码不进文件，用环境变量：

```powershell
$env:DB_PASSWORD = "你的数据库密码"
```

| 变量 | 默认值 | 说明 |
|-|-|-|
| `DB_HOST` / `DB_PORT` | localhost / 3306 | 数据库地址、端口 |
| `DB_NAME` | train_12024242365 | 库名（train_<学号>） |
| `DB_USERNAME` | root | 账号 |
| `DB_PASSWORD` | 空 | 密码，必须用环境变量 |

IDEA 里配运行配置时只需要三项：主类 `edu.nxu.dorm.DormApplication`、模块 `dorm-hygiene`、
环境变量 `DB_PASSWORD=...`；工作目录用默认的 `$PROJECT_DIR$`（上传目录是相对路径 `./upload`）。

## 4. 启动

```powershell
cd backend
$env:DB_PASSWORD = "你的数据库密码"
mvn spring-boot:run
```

启动成功后：

- 自检接口：<http://localhost:8080/health> → `{"code":0,"message":"ok","data":"ok"}`
- 数据看板：<http://localhost:8080/dashboard>
- 接口基地址：`http://localhost:8080`

> 改过实体/仓储后用 `mvn compile` 即可，但如果**删过类**，一定要先删 `target` 或 `mvn clean`，
> 否则 `target/classes` 里的旧 `.class` 会被一起加载，启动时报 `Schema validation: missing table [...]`。

端口固定 8080。App 端 `baseURL`：模拟器 `http://10.0.2.2:8080`，真机填电脑局域网 IP 并在防火墙放行 8080。

## 5. 演示账号（密码统一 `123456`）

| 账号 | 姓名 | 角色 | 数据范围 |
|-|-|-|-|
| `admin` | 系统管理员 | 4 管理员 | 全校 |
| `inspector1` | 张检查 | 2 检查员 | 本人 3 个任务 |
| `teacher1` | 李辅导 | 3 辅导员 | 计算机学院 |
| `student1` | 王同学（寝室长） | 1 学生 | 梅园 3 号楼 102 |
| `student2` | 赵室友 | 1 学生 | 梅园 3 号楼 102 |

密码在库里是 **PBKDF2WithHmacSHA256 加盐哈希**（格式 `pbkdf2$10000$盐$摘要`，JDK 原生实现，不引第三方），
同一账号连续 5 次密码错误锁定 15 分钟。种子哈希是离线算好后写进 `data.sql` 的。

## 6. 目录结构（四层）

```text
backend/
├── pom.xml
├── README.md
└── src/main/
    ├── java/edu/nxu/dorm/
    │   ├── DormApplication.java
    │   ├── common/       Result / PageResult / BusinessException / GlobalExceptionHandler / ScoreCalculator
    │   ├── config/       TokenStore / AuthInterceptor / WebConfig / PasswordHasher
    │   ├── controller/   Auth / Task / Record / Upload / Statistics / Item / Appeal / Rectification / Building / Room / Health / Dashboard
    │   ├── dto/          LoginRequest / RecordRequest / DetailRequest / AppealRequest / AppealReviewRequest / Rectification*
    │   ├── entity/       SysUser / Building / Room / Student / InspectionTask / CheckItem / InspectionRecord / DeductionDetail / Appeal / Rectification / Notice / SysLog
    │   ├── repository/   12 个 JpaRepository
    │   ├── service/      Auth / Task / Record / Item / Appeal / Rectification / FileStorage / Log
    │   └── vo/           RecordVO
    └── resources/
        ├── schema.sql                    12 张表（与设计文档表 7—表 18 逐字段一致）
        ├── data.sql                      种子数据（5 账号、2 楼栋、6 房间、2 学生、4 任务、10 检查项、5 记录、19 明细、1 整改）
        ├── application.properties        本地配置（不含密码）
        ├── application-example.properties 配置模板
        └── templates/dashboard.html      Thymeleaf 数据看板页
```

## 7. 数据库设计（12 张表）

| 表 | 说明 | 关键字段 | 关联 |
|-|-|-|-|
| `sys_user` | 用户（登录账号） | user_id、username(唯一)、password(哈希)、real_name、role、dept、status | 被任务/学生/日志引用 |
| `building` | 宿舍楼 | building_id、building_name、campus、floor_count、gender、manager_id | 1:N 房间 |
| `room` | 房间 | room_id、building_id、(building_id,room_no) 唯一、floor_no、capacity、last_score | `@ManyToOne` → building |
| `student` | 学生 | student_id、user_id(唯一)、student_no、college、room_id、is_leader | `@ManyToOne` → room |
| `inspection_task` | 检查任务 | task_id、task_name、term、week_no、building_id、inspector_id、plan_date、status | `@ManyToOne` → building |
| `check_item` | 检查项目 | item_id、category、item_name、max_deduct、weight、sort_no、status | 被明细引用 |
| `inspection_record` | 检查记录 | record_id、(task_id,room_id) 唯一、base_score、deduct_total、final_score、grade、status | `@ManyToOne` → task、room |
| `deduction_detail` | 扣分明细 | detail_id、record_id、item_id、item_name(快照)、deduct_score、reason、photo_url | `@ManyToOne` → record |
| `appeal` | 申诉 | appeal_id、record_id、applicant_id、reason、handle_result、cancel_score、status | `@ManyToOne` → record |
| `rectification` | 整改任务 | rect_id、record_id、room_id、require_desc、deadline、submit_*, verify_* | `@ManyToOne` → record、room |
| `notice` | 通知公告 | notice_id、title、content(TEXT)、notice_type、target_type、publish_time | — |
| `sys_log` | 操作日志 | log_id、user_id、module、action、target_id、ip、result | 登录/提交/复核后落一条 |

关联关系共 9 处 `@ManyToOne`（Room→Building、Student→Room、Task→Building、Record→Task、Record→Room、
Detail→Record、Appeal→Record、Rectification→Record、Rectification→Room），与文档表 6 的 9 条联系一一对应。

## 8. 关键实现口径

- **统一响应体**：`{code, message, data}`，`code=0` 成功；错误码 400/401/403/404/500 与文档表 19 一致，HTTP 一律 200。
- **全局异常**：`@RestControllerAdvice(annotations = RestController.class)` 限定只接管 REST 接口，业务异常 / `@Valid` 失败 /
  参数类型错 / 请求体非法 / 上传缺字段 / multipart 格式错 / 兜底 共 7 类。
- **鉴权**：token 存内存 `TokenStore`，**有效期 8 小时**，`Authorization: Bearer <token>`，拦截器只拦 `/api/**`、
  放行 `/api/auth/login`；鉴权失败 HTTP 200 + `code 401`；登出即删除。
- **角色与数据范围**（服务端强制，前端传参无效）：学生=本房间、检查员=本人任务、辅导员=本院系、管理员=全校；
  越权返回 `code 403`。
- **算分**：`ScoreCalculator`——得分 = 基准 100 − Σ明细扣分（最低 0），A≥90 / B≥80 / C≥70 / D<70；
  单项扣分不得超过检查项 `max_deduct`；编辑时先清旧明细再插入，重算后回写 `room.last_score`。
- **状态流转**：记录 1 已提交 →（申诉）3 申诉中 →（复核）2 已发布；只有 1 可编辑/删除，已下达整改的不可删。
  申诉 0 待处理 → 1 已处理；整改 1 待整改 → 2 已提交 → 3 已通过（驳回回 1）。
- **图片上传**：`MultipartFile`，字段名 `file`，落盘 `upload/yyyyMMdd/<uuid>.<ext>`，库里只存 `/upload/...` 相对路径，
  `WebConfig` 把 `app.upload-dir` 映射成 `/upload/**`，上限 5MB，类型按 Content-Type 或扩展名任一合法即收。
- **时间格式**：`LocalDate` → `yyyy-MM-dd`，`LocalDateTime` → `yyyy-MM-dd HH:mm:ss`，实体字段 `@JsonFormat`，时区 `Asia/Shanghai`。
- **查询**：4 个派生查询 + 3 处 `@Query`（组合条件分页 `search`、房间均分排名 `rankByRoom`、房间均分 `avgScoreOfRoom`）
  + 2 处分页（我的任务、记录列表），另有 1 处 `@Modifying` 删除明细。
- **看板**：`/dashboard` 与 API-05 共用同一个 `search` 查询，保证页面数字与接口数字一致。

## 9. 接口清单（19 个）

完整清单（参数、响应、错误码、代码对应关系）见 `../05-接口清单/接口清单.md`，
可导入 Apifox/Postman 的集合见 `../05-接口清单/接口清单-Apifox.json`。摘要：

| 编号 | 方法 | 路径 | 说明 |
|-|-|-|-|
| API-01 | POST | `/api/auth/login` | 登录，返回 token、角色、房间 |
| API-02 | POST | `/api/auth/logout` | 退出，作废 token |
| API-03 | GET | `/api/tasks/my` | 我的检查任务（分页） |
| API-04 | GET | `/api/tasks/{id}/rooms` | 任务下房间（楼层、房间号条件） |
| API-05 | GET | `/api/records` | 记录列表（房间号/等级/日期/楼栋 + 分页） |
| API-06 | GET | `/api/records/{id}` | 记录详情（含明细、申诉、整改） |
| API-07 | POST | `/api/records` | 提交记录（服务端算分算等级） |
| API-08 | PUT | `/api/records/{id}` | 编辑未发布记录并重算 |
| API-09 | DELETE | `/api/records/{id}` | 删除草稿记录 |
| API-10 | POST | `/api/upload` | 上传图片（字段名 file） |
| API-11 | GET | `/api/statistics/rank` | 按楼栋与周次排名 |
| API-12 | GET | `/api/items` | 检查项（按类别） |
| API-13 | POST | `/api/appeals` | 提交申诉 |
| API-14 | PUT | `/api/appeals/{id}/review` | 复核申诉并重算得分 |
| API-15 | POST | `/api/rectifications` | 下达整改 |
| API-16 | POST | `/api/rectifications/{id}/submit` | 提交整改材料 |
| API-17 | PUT | `/api/rectifications/{id}/verify` | 整改复检 |
| API-18 | GET | `/api/buildings` | 楼栋列表 |
| API-19 | GET | `/api/rooms/{id}/students` | 房间成员 |

非 `/api` 两个入口：`GET /health`（自检）、`GET /dashboard`（Thymeleaf 看板，支持楼栋/等级/日期条件查询）。

## 10. 实测踩坑（Spring Boot 4.0.8 + Hibernate 6）

1. `spring.jackson.serialization.write-dates-as-timestamps=false` 在 Boot 4 会**启动失败**
   （`No enum constant tools.jackson.databind.SerializationFeature.write-dates-as-timestamps`），改用字段 `@JsonFormat`。
2. 拦截器里手写 JSON 要用 Jackson 3 的 `tools.jackson.databind.ObjectMapper`，旧包名不存在。
3. `ddl-auto=validate` 对类型很严格：MySQL `TINYINT` 必须映射成 `Byte`（用 `Integer` 会报
   `found tinyint, expecting integer`）；`CHAR(1)` 要用 `@JdbcTypeCode(SqlTypes.CHAR)`；
   `TEXT` 要用 `@JdbcTypeCode(SqlTypes.LONGVARCHAR)`，否则 validate 通不过。
4. 删过实体类后必须 `mvn clean`（或手工删 `target`），否则旧 `.class` 仍在 `target/classes` 里，
   启动报 `Schema validation: missing table [旧表名]`。
5. `@RestControllerAdvice` 不限定范围时会把 Thymeleaf 页面异常也包成 JSON，所以限定 `annotations = RestController.class`。
6. 上传字段名必须是 `file`；部分接口工具把 png 标成 `application/octet-stream`，因此同时按扩展名兜底；
   请求不是 multipart 时会把 `MultipartException` 归到 400，而不是笼统 500。
7. `@Query` 里用 `:param is null` 做可选条件时，参数类型要显式（`Byte` / `Long` / `LocalDateTime` 不能传错类型），
   否则 Hibernate 无法推断参数类型。
8. 分页的 `page` **从 0 开始**，前端第 1 页要传 `page=0`。

## 11. 接口验证

`mvn spring-boot:run` 起服务后执行：

```powershell
cd ..\08-截图-接口验证
pwsh -File 接口自动验证脚本.ps1
```

最近一次结果：**60 个用例全部通过**，记录见 `../08-截图-接口验证/接口验证记录.md`。

## 12. 项目 Git 地址

https://github.com/7Aqua-source/dorm-hygiene

仓库同时包含 `backend`（本工程）与 `frontend`（uni-app App）：克隆后在 IDEA 打开 `backend/pom.xml`，在 HBuilderX 打开 `frontend` 目录即可。
