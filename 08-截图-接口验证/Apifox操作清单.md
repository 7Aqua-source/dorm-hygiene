# Apifox 接口验证操作清单（交付物 08）

任务书交付物 08 要求：**Apifox 或 Postman 二选一**，每个接口一张截图，必须同时包含
**请求方法与路径、HTTP 状态码、响应 JSON**，按接口编号命名。本项目的接口共 **19 个**，即 19 张截图。

## 一、准备工作

| 项 | 值 |
|---|---|
| 后端地址 | `http://localhost:8080`（先确认 `/health` 返回 `{"code":0,...}`） |
| 导入文件 | `05-接口清单/接口清单-Apifox.json`（Postman v2.1 格式，8 个分组 19 个请求） |
| 演示账号 | `admin` / `inspector1` / `teacher1` / `student1` / `student2`，密码统一 `123456` |
| 截图存放 | `08-截图-接口验证/`，文件名 `API-01.png` … `API-19.png` |

## 二、导入步骤（Apifox 桌面端）

1. 打开 Apifox → 新建项目，名称填 `校园宿舍卫生检查与扣分登记系统`。
2. 左侧「接口」→ 顶部工具栏 `+` 旁的 **导入** → 选 **Postman** → 选 `接口清单-Apifox.json` → 导入。
3. 导入后应看到 8 个目录：认证、检查任务、检查记录、上传、统计与基础数据、申诉、整改、房间。
4. 打开右上角 **环境管理**，新建环境「本地」，添加变量：
   - `baseUrl` = `http://localhost:8080`
   - `token` = 留空（登录请求会自动写入）
5. 集合（或项目）级别的 **Auth** 选 `Bearer Token`，值填 `{{token}}`；
   登录、健康检查两个请求的 Auth 设为「继承父级」以外的方式（登录不需要 token）。
6. 先跑一次 **API-01 登录**（请求体 `{"username":"admin","password":"123456"}`），
   响应里的 `data.token` 会被请求脚本写入集合变量 `token`，之后所有请求直接点发送即可。

> 如果导入的请求没带上 `Authorization: Bearer {{token}}`，在该请求的 Headers 里加一行
> `Authorization` = `Bearer {{token}}`，或把集合 Auth 设成 Bearer `{{token}}` 统一生效。

## 三、19 个接口的截图顺序与填参（照此逐条点「发送」并截图）

截图顺序按下面编号走，**先登录再跑其余**；带「依赖」的接口要先完成前一步，否则数据对不上。

| 编号 | 方法 | 路径 | 关键参数 / 请求体 | 期望响应 |
|---|---|---|---|---|
| API-01 | POST | `/api/auth/login` | `{"username":"admin","password":"123456"}` | code 0，data 含 token、role=4 |
| API-02 | POST | `/api/auth/logout` | 无（带 token） | code 0 |
| API-03 | GET | `/api/tasks/my` | `page=0&size=10`（用 inspector1 的 token） | code 0，total=3 |
| API-04 | GET | `/api/tasks/1/rooms` | `floor=1&roomNo=10`（可空） | code 0，total=2 |
| API-05 | GET | `/api/records` | `page=0&size=10&grade=D`（可空） | code 0，含 list 与 total |
| API-06 | GET | `/api/records/1` | 无 | code 0，record.details 2 条 |
| API-07 | POST | `/api/records` | `{"taskId":2,"roomId":2,"remark":"复查","details":[{"itemId":5,"deductScore":3.0,"reason":"桌面杂物"}]}` | code 0，finalScore 97，grade A |
| API-08 | PUT | `/api/records/{新记录id}` | 同上，扣分改 `1.0` | code 0，finalScore 99 |
| API-09 | DELETE | `/api/records/{新记录id}` | 无 | code 0 |
| API-10 | POST | `/api/upload` | Body 选 `form-data`，字段名 `file`，选一张 png | code 0，data.url 形如 `/upload/20261224/xxx.png` |
| API-11 | GET | `/api/statistics/rank` | `buildingId=1`（可加 `weekNo=12`） | code 0，4 间房按均分降序 |
| API-12 | GET | `/api/items` | `category=卫生间`（可空） | code 0，共 10 条 |
| API-13 | POST | `/api/appeals` | `{"recordId":2,"reason":"检查时已清空垃圾桶","evidenceUrl":"/upload/demo.jpg"}`（student1） | code 0 |
| API-14 | PUT | `/api/appeals/{id}/review` | `{"handleResult":2,"cancelScore":3.0,"reply":"经复核调整"}`（teacher1） | code 0，记录 2 重算为 81/B |
| API-15 | POST | `/api/rectifications` | `{"recordId":2,"requireDesc":"清理地面垃圾","deadline":"2026-12-31"}`（inspector1） | code 0，status=1 |
| API-16 | POST | `/api/rectifications/{id}/submit` | `{"submitPhoto":"/upload/rect.jpg"}`（student1） | code 0，status=2 |
| API-17 | PUT | `/api/rectifications/{id}/verify` | `{"pass":true,"verifyRemark":"已清理，通过"}`（inspector1） | code 0，status=3 |
| API-18 | GET | `/api/buildings` | 无 | code 0，2 条 |
| API-19 | GET | `/api/rooms/2/students` | 无 | code 0，total=2，含 isLeader |

依赖关系：API-08/09 要用 API-07 返回的 `recordId`；API-14 要用 API-13 返回的 `appealId`；
API-16/17 要用 API-15 返回的 `rectId`。把响应里的 id 复制到下一个请求即可。

## 四、截图规范（评委按这个判分）

1. 每条接口截图前先点「发送」，等右侧 **响应体** 出现完整 JSON。
2. 截图范围要在一个画面里同时看到：**方法 + 路径**（URL 栏）、**状态码 200**、**响应 JSON**。
   用 `Alt + PrintScreen` 截当前窗口，或 `Win + Shift + S` 框选整个 Apifox 窗口。
3. 另存为 `API-01.png`、`API-02.png` … `API-19.png`，统一放 `08-截图-接口验证/`。
4. 建议追加两张辅助截图（不占 19 张名额）：`EXTRA-health.png`（`GET /health`）、
   `EXTRA-dashboard.png`（浏览器打开 `http://localhost:8080/dashboard`），答辩时能证明看板页可用。

## 五、答辩必演动作（任务书原文要求）

- 用 Apifox **写入**一条记录 → App 重新进入列表页能看到（本项目当前只做后端，此步待 App 端完成后执行）。
- App 提交一条数据 → 用 Apifox 的 `GET /api/records` 按房间号能查到。

## 六、和自动验证脚本的关系

`接口自动验证脚本.ps1` 已经跑过 60 个用例（60 通过），它是**过程证据**；
交付物 08 要的是**界面截图**，两者不冲突：脚本记录写进 `接口验证记录.md`，
19 张 Apifox 截图单独归档，答辩时一套说流程、一套说界面。
