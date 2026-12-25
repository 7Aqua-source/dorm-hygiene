# 宿舍卫生检查 App 端（uni-app）

校园宿舍卫生检查与扣分登记系统的移动端，经典 uni-app（Vue 3 + Options API + JavaScript，HBuilderX 工程），对接 `backend` 的 19 个 REST 接口。
页面划分按设计文档《需求分析与设计说明书》第 1.4 节的表 3（7 个页面、3 个 TabBar 页），目录组织按 2.3 节，请求封装按 4.3 节。

## 一、目录结构

```
frontend/
├── pages.json                 路由与 TabBar（任务 / 记录 / 我的）
├── manifest.json              应用配置（相机、相册、网络权限）
├── main.js / App.vue / uni.scss
├── api/                       接口层：一个函数对应接口清单里的一个编号
│   ├── config.js              baseURL 集中配置（唯一需要改地址的文件）
│   ├── request.js             uni.request 封装：注入 token、10s 超时、code 分支
│   ├── auth.js                API-01 登录、API-02 退出
│   ├── task.js                API-03 我的任务、API-04 任务房间
│   ├── record.js              API-05 列表、06 详情、07 新增、08 编辑、09 删除
│   ├── item.js                API-12 检查项
│   ├── stat.js                API-11 排名、API-18 楼栋
│   ├── appeal.js              API-13 申诉、API-14 复核
│   ├── rectification.js       API-15 下达整改、16 提交材料、17 复检
│   └── room.js                API-19 房间成员
├── utils/
│   ├── storage.js             token / 用户 / 最近检查的读写（键名 token 与全班统一）
│   ├── date.js                日期格式与整改期限默认值
│   └── upload.js              chooseImage + uploadFile 封装（API-10）
├── components/
│   ├── state-view/            三态组件：loading / empty / error + 重试
│   └── score-item/            检查项组件：不合格开关、扣分、理由、拍照
└── pages/
    ├── login/login            登录（演示账号可一键填入）
    ├── tasks/tasks            任务列表 → 任务下房间列表（两级视图）
    ├── records/records        记录列表：条件筛选 + 分页 + 三态
    ├── mine/mine              个人信息、最近检查、统计入口、退出登录
    ├── record-detail/         详情：明细、申诉、整改、成员与按角色的操作按钮
    ├── check-edit/            打分页：实时合计与等级预估，新增/编辑共用
    └── stats/stats            排名统计：按楼栋与周次
```

## 二、运行

1. HBuilderX → 文件 → 打开目录 → 选择本 `frontend` 目录。
2. 打开 `api/config.js`，按运行环境改 `BASE_URL`：
   - Android 模拟器：`http://10.0.2.2:8080`（默认值）
   - 真机（同一 WiFi）：`http://电脑局域网IP:8080`，例如 `http://192.168.1.20:8080`
   - H5 预览：`http://localhost:8080`
3. 先启动后端（见 `backend/README.md`，需要环境变量 `DB_PASSWORD`），确认 `http://localhost:8080/health` 返回 `{"code":0,...}`。
4. 运行 → 运行到浏览器 / 运行到手机或模拟器 → App 基座。

演示账号（密码均为 `123456`）：`inspector1` 检查员、`student1` 学生（寝室长）、`teacher1` 辅导员、`admin` 管理员。

## 三、页面与接口对应

| 页面 | 主要接口 | 说明 |
|-|-|-|
| login | API-01 | 登录成功后写 token 与用户信息，按角色进任务页或记录页 |
| tasks | API-03、API-04 | 任务分页；进入任务后按楼层与房间号筛选房间，已打分的房间显示得分并直接进编辑 |
| records | API-05、API-18 | 房间号 / 等级 / 日期区间 / 楼栋筛选，分页，`onShow` 刷新 |
| record-detail | API-06、API-13～17、API-19 | 明细与照片预览；按角色显示申诉、复核、下达整改、提交材料、复检、编辑、删除 |
| check-edit | API-12、API-07、API-08、API-09、API-10 | 打分、实时合计与等级预估、拍照上传、新增或编辑、删除 |
| mine | API-02 | 个人信息、最近检查、统计入口、退出登录 |
| stats | API-11、API-18 | 按楼栋与周次看房间平均分排名 |

## 四、几个实现约定

- **请求只走 `api/request.js`**：页面不写 `uni.request`，换服务器只改 `api/config.js` 一处。
- **错误口径与后端一致**：`code=0` 取 `data`；`code=401` 清 token 回登录页；其余 `code` 直接 toast `message`，页面只处理成功分支。
- **数据范围以服务端为准**：前端不按角色拼查询条件，学生只看到本房间、辅导员只看到本院，由后端强制。
- **三态统一由 `state-view` 渲染**：列表页 loading / empty / error 一套组件，弱网时能区分“没网”和“没数据”。
- **图片**：库里只存 `/upload/yyyyMMdd/xxx.png`，展示时用 `fileUrl()` 拼 `BASE_URL`；打分页每个不合格项可拍照，上传失败会提示重试，不会把空路径写进明细。
- **得分口径**：100 − Σ扣分（不低于 0），A≥90 / B≥80 / C≥70 / D<70；打分页的得分只是本地预估，落库值以接口返回为准。

## 五、已做的静态与契约自检

- 24 个 JS / Vue 脚本通过 `node --check` 语法检查，`pages.json`、`manifest.json` 为合法 JSON。
- 按 `api/*.js` 的路径与参数规则对后端跑了 16 项契约检查（登录、任务、房间筛选、记录分页与条件查询、详情三块、检查项、排名、楼栋、房间成员、学生数据范围、学生越权 403、辅导员范围），全部通过。
