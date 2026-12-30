-- =====================================================================
-- 宜兴陶山文景文化创意有限公司 × 宜兴市丁蜀镇利平源泥料厂
-- MySQL 8 纯规范关系型建表脚本（Demo 阶段单文件维护，随时可重建）
-- =====================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS taoshan_wenjing
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE taoshan_wenjing;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS t_vessel;
DROP TABLE IF EXISTS t_clay_temp;
DROP TABLE IF EXISTS t_clay;
DROP TABLE IF EXISTS t_inquiry;
DROP TABLE IF EXISTS t_admin_user;
DROP TABLE IF EXISTS t_site_config;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 1. 利平源原矿泥料主表
-- ---------------------------------------------------------------------
CREATE TABLE t_clay (
  id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  clay_key         VARCHAR(64)     NOT NULL COMMENT '唯一英文标识（如 dicaoqing）',
  code             VARCHAR(32)     NOT NULL COMMENT '泥料厂样本编号（如 LPY-ZN-01）',
  name             VARCHAR(64)     NOT NULL COMMENT '泥料名称',
  series           VARCHAR(32)     NOT NULL COMMENT '泥料大系（紫泥系/段泥系/红泥系/绿泥系/共生矿）',
  tagline          VARCHAR(160)    NULL     COMMENT '一句话核心卖点',
  origin_note      TEXT            NULL     COMMENT '矿源与泥性详细说明',
  mesh_spec        VARCHAR(64)     NULL     COMMENT '常规目数（如 40目/60目）',
  aging_period     VARCHAR(64)     NULL     COMMENT '陈腐周期',
  shrinkage_rate   VARCHAR(32)     NULL     COMMENT '参考收缩率',
  tea_pairing      VARCHAR(128)    NULL     COMMENT '适泡茶类建议',
  swatch_color     VARCHAR(16)     NOT NULL DEFAULT '#6B4C43' COMMENT '代表色值',
  cover_image      VARCHAR(255)    NULL     COMMENT '原矿/泥块实拍封面URL',
  sample_available TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '是否可寄样本：1是 0否',
  min_order_note   VARCHAR(128)    NULL     COMMENT '供货或起订说明',
  sort_order       INT             NOT NULL DEFAULT 0 COMMENT '排序（越小越靠前）',
  status           TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1上架 0下架',
  deleted          TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删 1已删',
  created_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_clay_key (clay_key),
  UNIQUE KEY uk_clay_code (code),
  KEY idx_clay_status_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='利平源原矿泥料档案表';

-- ---------------------------------------------------------------------
-- 2. 利平源泥料窑温试片子表（一泥多窑温发色对照）
-- ---------------------------------------------------------------------
CREATE TABLE t_clay_temp (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  clay_id      BIGINT UNSIGNED NOT NULL COMMENT '关联 t_clay.id',
  temp_label   VARCHAR(32)     NOT NULL COMMENT '窑温标签（如 1185°C 标准窑）',
  swatch_color VARCHAR(16)     NOT NULL COMMENT '烧成示意色值',
  tile_image   VARCHAR(255)    NULL     COMMENT '真实烧成试片实拍图URL（选填）',
  firing_desc  VARCHAR(255)    NOT NULL COMMENT '发色与烧成特征说明',
  sort_order   INT             NOT NULL DEFAULT 0 COMMENT '排序',
  created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_clay_temp_clay_id (clay_id, sort_order),
  CONSTRAINT fk_clay_temp_clay FOREIGN KEY (clay_id) REFERENCES t_clay (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='利平源泥料窑温试片表';

-- ---------------------------------------------------------------------
-- 3. 陶山文景器物产品表（纯强类型标准字段）
-- ---------------------------------------------------------------------
CREATE TABLE t_vessel (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  sku_code        VARCHAR(32)     NULL     COMMENT '款号（如 TSWJ-SP-001）',
  name            VARCHAR(100)    NOT NULL COMMENT '器物名称',
  category        VARCHAR(32)     NOT NULL COMMENT '所属大馆：teapot紫砂壶 / teapet文创茶宠 / giftset茶席礼盒',
  shape_type      VARCHAR(32)     NULL     COMMENT '细分器型或子类（如 石瓢/西施/仿古/萌宠摆件/商务礼盒）',
  clay_id         BIGINT UNSIGNED NULL     COMMENT '关联利平源泥料 t_clay.id（实现泥器双向溯源）',
  capacity        VARCHAR(64)     NULL     COMMENT '容量或规格（如 约 210cc / 一对装）',
  craft_desc      VARCHAR(128)    NULL     COMMENT '工艺与出水说明',
  author_name     VARCHAR(64)     NULL     COMMENT '系列或作者落款（选填）',
  tea_pairing     VARCHAR(128)    NULL     COMMENT '适茶或适用场景建议',
  summary         VARCHAR(255)    NULL     COMMENT '卡片简述',
  details         TEXT            NULL     COMMENT '详情完整描述',
  cover_image     VARCHAR(255)    NOT NULL COMMENT '主封面图URL',
  pour_video_url  VARCHAR(255)    NULL     COMMENT '出水/细节短视频URL（选填）',
  price_text      VARCHAR(64)     NULL     DEFAULT '详询客服' COMMENT '价格展示文案（灵活填面议或参考价）',
  customizable    TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '是否支持刻绘/企业LOGO定制',
  is_featured     TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否首页推荐',
  sort_order      INT             NOT NULL DEFAULT 0 COMMENT '排序（越小越靠前）',
  status          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1上架 0下架 2已结缘',
  deleted         TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删 1已删',
  created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_vessel_sku (sku_code),
  KEY idx_vessel_cat_status (category, status, sort_order),
  KEY idx_vessel_clay_id (clay_id),
  CONSTRAINT fk_vessel_clay FOREIGN KEY (clay_id) REFERENCES t_clay (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='陶山文景器物产品表';

-- ---------------------------------------------------------------------
-- 4. 三通道客户询盘留言表
-- ---------------------------------------------------------------------
CREATE TABLE t_inquiry (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  channel        VARCHAR(20)     NOT NULL COMMENT '通道：retail个人选壶 / custom企业定制 / clay利平源泥料',
  target_entity  VARCHAR(64)     NOT NULL COMMENT '对接企业主体',
  customer_name  VARCHAR(64)     NOT NULL COMMENT '客户称呼',
  contact_info   VARCHAR(64)     NOT NULL COMMENT '微信号或手机号',
  interest       VARCHAR(128)    NULL     COMMENT '意向品类或泥料',
  preference     VARCHAR(128)    NULL     COMMENT '预算/数量/目数偏好',
  source_ref     VARCHAR(128)    NULL     COMMENT '来源器物或泥料名称',
  message        TEXT            NULL     COMMENT '具体需求说明',
  follow_status  VARCHAR(20)     NOT NULL DEFAULT 'pending' COMMENT '跟进状态：pending待联系 / contacted已联系 / quoted已报价寄样 / closed已归档',
  admin_remark   VARCHAR(255)    NULL     COMMENT '内部跟进备注',
  client_ip      VARCHAR(45)     NULL     COMMENT '提交来源IP',
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_inquiry_channel_status (channel, follow_status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客户询盘留言表';

-- ---------------------------------------------------------------------
-- 5. 后台管理员账号表
-- ---------------------------------------------------------------------
CREATE TABLE t_admin_user (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  username      VARCHAR(50)     NOT NULL COMMENT '登录账号',
  password_hash VARCHAR(100)    NOT NULL COMMENT 'BCrypt 密码哈希',
  display_name  VARCHAR(50)     NOT NULL COMMENT '显示称呼',
  status        TINYINT         NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  last_login_at DATETIME        NULL     COMMENT '最后登录时间',
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_admin_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='后台管理员账号表';

-- ---------------------------------------------------------------------
-- 6. 官网动态配置表（二维码、电话、地址、备案号等）
-- ---------------------------------------------------------------------
CREATE TABLE t_site_config (
  config_key   VARCHAR(64)  NOT NULL COMMENT '配置键',
  config_value VARCHAR(500) NOT NULL COMMENT '配置值',
  remark       VARCHAR(128) NULL     COMMENT '说明',
  updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='官网动态配置表';
