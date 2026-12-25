# 校园宿舍卫生检查与扣分登记系统（dorm-hygiene）

宁夏大学《全栈综合实训》个人项目。后端 Spring Boot 4.0.8 提供 REST API，前端经典 uni-app（Vue 3 + Options API）打包为 Android App，另有一个 Thymeleaf 数据看板页。业务把宿舍卫生检查的纸质流程搬到线上：检查员逐项打分拍照、服务端算分定级、学生查看明细与申诉、寝室长提交整改、辅导员复核、管理员看板查询。

## 技术栈

| 层 | 选型 |
|---|---|
| 后端 | JDK 17 / Spring Boot 4.0.8 / spring-boot-starter-webmvc / Spring Data JPA / MySQL 8.4 |
| 前端 | 经典 uni-app（非 uni-app x）、Vue 3、Options API、JavaScript、HBuilderX |
| 看板 | Thymeleaf 服务端渲染，只做列表与条件查询 |
| 接口验证 | Apifox |

未使用 Spring Security、MyBatis-Plus、任何第三方前端 UI 库、Composition API、TypeScript、UTS。

## 目录结构

```text
dorm-hygiene/
├── backend/                 Spring Boot 工程（12 张表 / 19 个 REST 接口 / 1 个看板页）
│   ├── src/main/resources/  schema.sql、data.sql、application-example.properties、templates/dashboard.html
│   └── README.md            启动步骤、演示账号、踩坑记录
├── frontend/                uni-app 工程（7 个页面 / 3 个 TabBar / 2 个自定义组件）
│   ├── api/                 8 个业务模块 + config.js（baseURL）+ request.js（请求封装）
│   ├── components/          state-view（三态）、score-item（检查项）
│   └── README.md            运行与联调说明
├── 02-ER图/                 表结构级 E-R 图（含字段类型与主外键）、概念 E-R 图、schema.sql
├── 03-原型/                 原型总览（P01—P08）、页面跳转关系图
├── 04-功能架构图/           系统总体结构、功能模块划分
├── 05-接口清单/              19 条接口明细（含实测响应样例）+ 可导入 Apifox 的集合
├── 07-截图-App/             15 张 App 截图（按功能编号 F 命名）+ 截图清单
├── 08-截图-接口验证/         19 张按 API 编号命名的接口验证截图与验证记录
└── 09-APK与录屏/            Android 安装包（14.31 MB，edu.nxu.dormhygiene，HBuilderX 5.39 云打包）、实装截图、60 秒演示录屏、答辩演示脚本
```

交付物归档时，`06-源代码/backend` 对应本仓库 `backend/`，`06-源代码/app` 对应 `frontend/`。

## 快速启动

1. 建库并执行脚本（库名必须是自己的学号库，本项目为 `train_12024242365`）：

```sql
CREATE DATABASE train_12024242365 DEFAULT CHARACTER SET utf8mb4;
```

2. 用环境变量传数据库密码（仓库里没有真实密码），然后启动：

```powershell
$env:DB_PASSWORD = "你的密码"
mvn -o spring-boot:run
```

启动时 `schema.sql` 建 12 张表（含 12 个外键）、`data.sql` 灌入种子数据，`ddl-auto=validate` 校验实体与表结构逐字段一致。

3. 看板直接访问 `http://localhost:8080/dashboard`；App 用 HBuilderX 打开 `frontend`，跑在 MuMu 模拟器（`10.0.2.2:8080`）或真机（电脑局域网 IP，放行 8080）。

## 演示账号（密码统一 `123456`）

| 账号 | 角色 | 数据范围 |
|---|---|---|
| `admin` | 管理员 | 全校 |
| `inspector1` | 检查员 | 本人 3 个任务 |
| `teacher1` | 辅导员 | 计算机学院 |
| `student1` | 学生（寝室长） | 梅园 3 号楼 102 |
| `student2` | 学生 | 梅园 3 号楼 102 |

## 文档索引

- 需求与设计说明书（交付物 01）：随实训材料提交，含角色、功能清单 F01—F26、业务流程、数据库、接口、界面、异常与安全
- 接口清单：`05-接口清单/接口清单.md`（19 条，含响应样例与错误码）
- 接口验证：`08-截图-接口验证/接口验证记录.md`（60 个用例）
