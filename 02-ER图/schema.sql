-- ============================================================
-- 校园宿舍卫生检查与扣分登记系统 · 建表脚本
-- 与《需求分析与设计说明书》表 8—表 19 的 12 张表逐字段一致
-- 字符集 utf8mb4；可重复执行（IF NOT EXISTS）
-- ============================================================

-- 表 8 系统用户表
CREATE TABLE IF NOT EXISTS sys_user (
    user_id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号，学生为学号，教师为工号',
    password    VARCHAR(100) NOT NULL COMMENT '加盐哈希后的密码，不存明文',
    real_name   VARCHAR(30)  NOT NULL COMMENT '真实姓名',
    role        TINYINT      NOT NULL DEFAULT 1 COMMENT '1 学生，2 检查员，3 辅导员，4 管理员',
    phone       VARCHAR(20)  NULL COMMENT '手机号',
    push_token  VARCHAR(64)  NULL COMMENT '客户端推送标识',
    dept        VARCHAR(50)  NULL COMMENT '所属院系或部门',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 正常，0 停用',
    create_time DATETIME     NOT NULL COMMENT '创建时间',
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '系统用户表';

-- 表 9 宿舍楼表
CREATE TABLE IF NOT EXISTS building (
    building_id   INT          NOT NULL AUTO_INCREMENT COMMENT '楼栋标识',
    building_name VARCHAR(30)  NOT NULL COMMENT '楼栋名称',
    campus        VARCHAR(30)  NOT NULL COMMENT '所属校区',
    floor_count   TINYINT      NOT NULL COMMENT '楼层数',
    gender        TINYINT      NOT NULL COMMENT '1 男生楼，2 女生楼',
    manager_id    BIGINT       NULL COMMENT '楼栋负责人，关联 sys_user',
    remark        VARCHAR(200) NULL COMMENT '备注',
    PRIMARY KEY (building_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '宿舍楼表';

-- 表 10 房间表
CREATE TABLE IF NOT EXISTS room (
    room_id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '房间标识',
    building_id INT          NOT NULL COMMENT '所属楼栋',
    room_no     VARCHAR(10)  NOT NULL COMMENT '房间号，与楼栋联合唯一',
    floor_no    TINYINT      NOT NULL COMMENT '所在楼层',
    capacity    TINYINT      NOT NULL DEFAULT 6 COMMENT '床位容量',
    room_status TINYINT      NOT NULL DEFAULT 1 COMMENT '1 正常，2 空置，3 维修',
    last_score  DECIMAL(5, 2) NULL COMMENT '最近一次检查得分',
    PRIMARY KEY (room_id),
    UNIQUE KEY uk_building_room (building_id, room_no),
    KEY idx_building (building_id),
    CONSTRAINT fk_room_building FOREIGN KEY (building_id) REFERENCES building (building_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '房间表';

-- 表 11 学生表
CREATE TABLE IF NOT EXISTS student (
    student_id BIGINT      NOT NULL AUTO_INCREMENT COMMENT '学生标识',
    user_id    BIGINT      NOT NULL COMMENT '关联 sys_user',
    student_no VARCHAR(20) NOT NULL COMMENT '学号',
    name       VARCHAR(30) NOT NULL COMMENT '姓名',
    gender     TINYINT     NOT NULL COMMENT '1 男，2 女',
    grade      VARCHAR(10) NULL COMMENT '年级',
    class_name VARCHAR(50) NULL COMMENT '班级',
    college    VARCHAR(50) NOT NULL COMMENT '院系',
    room_id    BIGINT      NOT NULL COMMENT '所在房间',
    bed_no     TINYINT     NULL COMMENT '床位号',
    is_leader  TINYINT     NOT NULL DEFAULT 0 COMMENT '1 寝室长，0 普通成员',
    PRIMARY KEY (student_id),
    UNIQUE KEY uk_user (user_id),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_room (room_id),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES sys_user (user_id),
    CONSTRAINT fk_student_room FOREIGN KEY (room_id) REFERENCES room (room_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '学生表';

-- 表 12 检查任务表
CREATE TABLE IF NOT EXISTS inspection_task (
    task_id      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '任务标识',
    task_name    VARCHAR(50) NOT NULL COMMENT '任务名称',
    term         VARCHAR(20) NOT NULL COMMENT '学期',
    week_no      TINYINT     NULL COMMENT '教学周次',
    building_id  INT         NOT NULL COMMENT '受检楼栋',
    inspector_id BIGINT      NOT NULL COMMENT '负责检查员',
    plan_date    DATE        NOT NULL COMMENT '计划检查日期',
    task_type    TINYINT     NOT NULL DEFAULT 1 COMMENT '1 常规，2 抽查，3 复检',
    status       TINYINT     NOT NULL DEFAULT 0 COMMENT '0 未开始，1 进行中，2 已完成',
    create_time  DATETIME    NOT NULL COMMENT '创建时间',
    PRIMARY KEY (task_id),
    KEY idx_building (building_id),
    KEY idx_inspector (inspector_id),
    CONSTRAINT fk_task_building FOREIGN KEY (building_id) REFERENCES building (building_id),
    CONSTRAINT fk_task_inspector FOREIGN KEY (inspector_id) REFERENCES sys_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '检查任务表';

-- 表 13 检查项目表
CREATE TABLE IF NOT EXISTS check_item (
    item_id       INT         NOT NULL AUTO_INCREMENT COMMENT '检查项标识',
    category      VARCHAR(20) NOT NULL COMMENT '类别：床铺、地面、桌面、卫生间、安全隐患',
    item_name     VARCHAR(50) NOT NULL COMMENT '项目名称',
    standard_desc VARCHAR(200) NOT NULL COMMENT '评分说明',
    max_deduct    DECIMAL(4, 1) NOT NULL COMMENT '该项最高扣分',
    weight        DECIMAL(3, 2) NOT NULL DEFAULT 1.00 COMMENT '权重',
    sort_no       INT         NOT NULL COMMENT '显示顺序',
    status        TINYINT     NOT NULL DEFAULT 1 COMMENT '1 启用，0 停用',
    PRIMARY KEY (item_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '检查项目表';

-- 表 14 检查记录表
CREATE TABLE IF NOT EXISTS inspection_record (
    record_id    BIGINT        NOT NULL AUTO_INCREMENT COMMENT '记录标识',
    task_id      BIGINT        NOT NULL COMMENT '所属任务',
    room_id      BIGINT        NOT NULL COMMENT '受检房间',
    inspector_id BIGINT        NOT NULL COMMENT '执行检查的检查员',
    check_time   DATETIME      NOT NULL COMMENT '检查时间',
    base_score   DECIMAL(5, 2) NOT NULL DEFAULT 100 COMMENT '基准分',
    deduct_total DECIMAL(5, 2) NOT NULL DEFAULT 0 COMMENT '扣分合计',
    final_score  DECIMAL(5, 2) NOT NULL COMMENT '最终得分',
    grade        CHAR(1)       NOT NULL COMMENT 'A、B、C、D',
    remark       VARCHAR(300)  NULL COMMENT '检查员备注',
    room_photo   VARCHAR(200)  NULL COMMENT '房间整体照片相对路径',
    status       TINYINT       NOT NULL DEFAULT 1 COMMENT '1 已提交，2 已发布，3 申诉中，4 已归档（预留）',
    PRIMARY KEY (record_id),
    UNIQUE KEY uk_task_room (task_id, room_id),
    KEY idx_room (room_id),
    KEY idx_check_time (check_time),
    CONSTRAINT fk_record_task FOREIGN KEY (task_id) REFERENCES inspection_task (task_id),
    CONSTRAINT fk_record_room FOREIGN KEY (room_id) REFERENCES room (room_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '检查记录表';

-- 表 15 扣分明细表
CREATE TABLE IF NOT EXISTS deduction_detail (
    detail_id    BIGINT        NOT NULL AUTO_INCREMENT COMMENT '明细标识',
    record_id    BIGINT        NOT NULL COMMENT '所属记录',
    item_id      INT           NOT NULL COMMENT '对应检查项',
    item_name    VARCHAR(50)   NOT NULL COMMENT '检查项名称快照',
    deduct_score DECIMAL(4, 1) NOT NULL COMMENT '实际扣分，用于汇总扣分合计',
    reason       VARCHAR(200)  NOT NULL COMMENT '扣分理由',
    photo_url    VARCHAR(200)  NULL COMMENT '取证照片相对路径，多张以逗号分隔',
    create_time  DATETIME      NOT NULL COMMENT '创建时间',
    PRIMARY KEY (detail_id),
    KEY idx_record (record_id),
    KEY idx_item (item_id),
    CONSTRAINT fk_detail_record FOREIGN KEY (record_id) REFERENCES inspection_record (record_id),
    CONSTRAINT fk_detail_item FOREIGN KEY (item_id) REFERENCES check_item (item_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '扣分明细表';

-- 表 16 申诉表
CREATE TABLE IF NOT EXISTS appeal (
    appeal_id    BIGINT        NOT NULL AUTO_INCREMENT COMMENT '申诉标识',
    record_id    BIGINT        NOT NULL COMMENT '关联检查记录',
    applicant_id BIGINT        NOT NULL COMMENT '申诉人',
    reason       VARCHAR(500)  NOT NULL COMMENT '申诉理由',
    evidence_url VARCHAR(300)  NULL COMMENT '佐证照片',
    apply_time   DATETIME      NOT NULL COMMENT '申请时间',
    handler_id   BIGINT        NULL COMMENT '复核人',
    handle_time  DATETIME      NULL COMMENT '复核时间',
    handle_result TINYINT      NULL COMMENT '1 通过，2 部分通过，3 驳回',
    cancel_score DECIMAL(4, 1) NULL COMMENT '撤销的扣分分值',
    reply        VARCHAR(300)  NULL COMMENT '复核答复',
    status       TINYINT       NOT NULL DEFAULT 0 COMMENT '0 待处理，1 已处理',
    PRIMARY KEY (appeal_id),
    KEY idx_record (record_id),
    CONSTRAINT fk_appeal_record FOREIGN KEY (record_id) REFERENCES inspection_record (record_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '申诉表';

-- 表 17 整改任务表
CREATE TABLE IF NOT EXISTS rectification (
    rect_id      BIGINT       NOT NULL AUTO_INCREMENT COMMENT '整改任务标识',
    record_id    BIGINT       NOT NULL COMMENT '来源检查记录',
    room_id      BIGINT       NOT NULL COMMENT '整改房间',
    require_desc VARCHAR(300) NOT NULL COMMENT '整改要求',
    deadline     DATE         NOT NULL COMMENT '整改期限',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1 待整改，2 已提交，3 已通过，4 逾期',
    submit_time  DATETIME     NULL COMMENT '整改提交时间',
    submit_photo VARCHAR(200) NULL COMMENT '整改后照片相对路径',
    verify_id    BIGINT       NULL COMMENT '复检人',
    verify_time  DATETIME     NULL COMMENT '复检时间',
    verify_remark VARCHAR(200) NULL COMMENT '复检意见',
    PRIMARY KEY (rect_id),
    KEY idx_record (record_id),
    KEY idx_room (room_id),
    CONSTRAINT fk_rect_record FOREIGN KEY (record_id) REFERENCES inspection_record (record_id),
    CONSTRAINT fk_rect_room FOREIGN KEY (room_id) REFERENCES room (room_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '整改任务表';

-- 表 18 通知公告表
CREATE TABLE IF NOT EXISTS notice (
    notice_id    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '通知标识',
    title        VARCHAR(100) NOT NULL COMMENT '通知标题',
    content      TEXT         NOT NULL COMMENT '通知正文',
    notice_type  TINYINT      NOT NULL COMMENT '1 系统通知，2 检查结果，3 整改提醒',
    publisher_id BIGINT       NOT NULL COMMENT '发布人',
    target_type  TINYINT      NOT NULL COMMENT '1 全校，2 楼栋，3 房间',
    target_id    VARCHAR(50)  NULL COMMENT '目标标识',
    publish_time DATETIME     NOT NULL COMMENT '发布时间',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1 已发布，0 已撤回',
    PRIMARY KEY (notice_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '通知公告表';

-- 表 19 操作日志表
CREATE TABLE IF NOT EXISTS sys_log (
    log_id      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '日志标识',
    user_id     BIGINT      NOT NULL COMMENT '操作人',
    module      VARCHAR(30) NOT NULL COMMENT '模块',
    action      VARCHAR(50) NOT NULL COMMENT '动作',
    target_id   VARCHAR(50) NULL COMMENT '操作对象标识',
    ip          VARCHAR(40) NULL COMMENT '客户端 IP',
    result      TINYINT     NOT NULL DEFAULT 1 COMMENT '1 成功，0 失败',
    create_time DATETIME    NOT NULL COMMENT '操作时间',
    PRIMARY KEY (log_id),
    KEY idx_create_time (create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '操作日志表';

