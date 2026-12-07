CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    code VARCHAR(64) NOT NULL UNIQUE,
    data_scope TINYINT NOT NULL DEFAULT 4 COMMENT '1 全部数据 4 仅本人数据',
    perms TEXT COMMENT '空格分隔的权限编码',
    status TINYINT NOT NULL DEFAULT 1,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '角色';

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL UNIQUE,
    password VARCHAR(128) NOT NULL,
    nickname VARCHAR(64) NOT NULL,
    role_id BIGINT NOT NULL,
    phone VARCHAR(32) DEFAULT NULL,
    email VARCHAR(128) DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 正常 0 停用',
    remark VARCHAR(255) DEFAULT NULL,
    last_login_time DATETIME DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    KEY idx_user_role (role_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '用户';

CREATE TABLE IF NOT EXISTS crm_customer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    industry VARCHAR(64) DEFAULT NULL,
    level CHAR(1) NOT NULL DEFAULT 'B' COMMENT 'A/B/C',
    source VARCHAR(64) DEFAULT NULL,
    phone VARCHAR(32) DEFAULT NULL,
    website VARCHAR(128) DEFAULT NULL,
    region VARCHAR(32) DEFAULT NULL,
    address VARCHAR(255) DEFAULT NULL,
    owner_id BIGINT NOT NULL,
    tags VARCHAR(255) DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 合作中 2 已流失',
    last_follow_time DATETIME DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_customer_owner (owner_id),
    KEY idx_customer_name (name),
    KEY idx_customer_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '客户';

CREATE TABLE IF NOT EXISTS crm_contact (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    name VARCHAR(64) NOT NULL,
    title VARCHAR(64) DEFAULT NULL,
    phone VARCHAR(32) DEFAULT NULL,
    email VARCHAR(128) DEFAULT NULL,
    wechat VARCHAR(64) DEFAULT NULL,
    is_primary TINYINT NOT NULL DEFAULT 0,
    owner_id BIGINT NOT NULL,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_contact_customer (customer_id),
    KEY idx_contact_owner (owner_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '联系人';

CREATE TABLE IF NOT EXISTS crm_lead (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL COMMENT '线索联系人',
    company VARCHAR(128) DEFAULT NULL,
    phone VARCHAR(32) DEFAULT NULL,
    email VARCHAR(128) DEFAULT NULL,
    source VARCHAR(64) DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 新建 2 跟进中 3 已转化 4 已丢弃',
    owner_id BIGINT NOT NULL,
    converted_customer_id BIGINT DEFAULT NULL,
    last_follow_time DATETIME DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_lead_owner (owner_id),
    KEY idx_lead_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '线索';

CREATE TABLE IF NOT EXISTS crm_opportunity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    customer_id BIGINT NOT NULL,
    amount DECIMAL(14, 2) NOT NULL DEFAULT 0,
    stage TINYINT NOT NULL DEFAULT 1 COMMENT '1 初步接洽 2 需求确认 3 方案报价 4 商务谈判 5 赢单 6 输单',
    probability INT NOT NULL DEFAULT 20,
    expected_close_date DATE DEFAULT NULL,
    close_date DATE DEFAULT NULL,
    owner_id BIGINT NOT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_opp_customer (customer_id),
    KEY idx_opp_owner (owner_id),
    KEY idx_opp_stage (stage)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '商机';

CREATE TABLE IF NOT EXISTS crm_followup (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT DEFAULT NULL,
    lead_id BIGINT DEFAULT NULL,
    opportunity_id BIGINT DEFAULT NULL,
    type TINYINT NOT NULL DEFAULT 1 COMMENT '1 电话 2 拜访 3 微信 4 邮件 5 会议',
    content VARCHAR(1000) NOT NULL,
    next_time DATETIME DEFAULT NULL,
    owner_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_follow_customer (customer_id),
    KEY idx_follow_owner (owner_id),
    KEY idx_follow_next (next_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '跟进记录';

CREATE TABLE IF NOT EXISTS crm_contract (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    contract_no VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    customer_id BIGINT NOT NULL,
    opportunity_id BIGINT DEFAULT NULL,
    amount DECIMAL(14, 2) NOT NULL DEFAULT 0,
    sign_date DATE DEFAULT NULL,
    start_date DATE DEFAULT NULL,
    end_date DATE DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 草稿 2 待签署 3 执行中 4 已完成 5 已作废',
    owner_id BIGINT NOT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_contract_customer (customer_id),
    KEY idx_contract_owner (owner_id),
    KEY idx_contract_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '合同';

CREATE TABLE IF NOT EXISTS crm_payment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    contract_id BIGINT NOT NULL,
    plan_date DATE NOT NULL,
    amount DECIMAL(14, 2) NOT NULL DEFAULT 0,
    pay_date DATE DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 待回款 2 已回款',
    method TINYINT DEFAULT NULL COMMENT '1 银行转账 2 支票 3 现金 4 其他',
    owner_id BIGINT NOT NULL,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_payment_contract (contract_id),
    KEY idx_payment_owner (owner_id),
    KEY idx_payment_plan (plan_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '回款计划';