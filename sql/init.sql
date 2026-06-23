-- ============================================================
-- 校园二手书交易管理系统 - 数据库初始化脚本
-- 数据库版本：MySQL 8.0
-- 字符集：UTF-8 (utf8mb4)
-- ============================================================

-- 创建数据库
DROP DATABASE IF EXISTS campus_book_trading;
CREATE DATABASE campus_book_trading
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE campus_book_trading;

-- ============================================================
-- 1. 创建表结构
-- ============================================================

-- 1.1 用户表
CREATE TABLE `user` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '用户ID',
    `username`      VARCHAR(50)  NOT NULL                  COMMENT '用户名',
    `password`      VARCHAR(255) NOT NULL                  COMMENT '密码（BCrypt加密）',
    `phone`         VARCHAR(20)  DEFAULT NULL              COMMENT '手机号',
    `avatar`        VARCHAR(255) DEFAULT NULL              COMMENT '头像URL',
    `credit_score`  INT          NOT NULL DEFAULT 100      COMMENT '信用分',
    `role`          TINYINT      NOT NULL DEFAULT 0        COMMENT '角色：0-学生，1-管理员',
    `status`        TINYINT      NOT NULL DEFAULT 0        COMMENT '状态：0-正常，1-冻结',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- 1.2 图书分类表
CREATE TABLE `category` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT  COMMENT '分类ID',
    `name`        VARCHAR(50) NOT NULL                  COMMENT '分类名称',
    `sort_order`  INT         DEFAULT 0                 COMMENT '排序顺序',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='图书分类表';

-- 1.3 图书表
CREATE TABLE `book` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '图书ID',
    `user_id`        BIGINT        NOT NULL                  COMMENT '发布者用户ID',
    `book_name`      VARCHAR(100)  NOT NULL                  COMMENT '图书名称',
    `author`         VARCHAR(50)   DEFAULT NULL              COMMENT '作者',
    `isbn`           VARCHAR(20)   DEFAULT NULL              COMMENT 'ISBN编号',
    `publisher`      VARCHAR(100)  DEFAULT NULL              COMMENT '出版社',
    `category_id`    BIGINT        NOT NULL                  COMMENT '分类ID',
    `original_price` DECIMAL(10,2) NOT NULL                  COMMENT '原价',
    `sell_price`     DECIMAL(10,2) NOT NULL                  COMMENT '售价',
    `quality`        TINYINT       NOT NULL                  COMMENT '成色：1-全新/2-九成新/3-八成新/4-七成新/5-六成新及以下',
    `cover_img`      VARCHAR(500)  DEFAULT NULL              COMMENT '封面图片URL',
    `description`    TEXT          DEFAULT NULL              COMMENT '图书描述',
    `status`         TINYINT       NOT NULL DEFAULT 0        COMMENT '状态：0-待审核/1-上架/2-已售出/3-下架',
    `view_count`     INT           NOT NULL DEFAULT 0        COMMENT '浏览量',
    `create_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_book_name` (`book_name`),
    KEY `idx_status` (`status`),
    KEY `idx_view_count` (`view_count`),
    CONSTRAINT `fk_book_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_book_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='图书表';

-- 1.4 订单表
CREATE TABLE `order` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '订单ID',
    `order_no`    VARCHAR(32)   NOT NULL                  COMMENT '订单编号（唯一）',
    `buyer_id`    BIGINT        NOT NULL                  COMMENT '买家用户ID',
    `seller_id`   BIGINT        NOT NULL                  COMMENT '卖家用户ID',
    `book_id`     BIGINT        NOT NULL                  COMMENT '图书ID',
    `amount`      DECIMAL(10,2) NOT NULL                  COMMENT '订单金额',
    `status`      TINYINT       NOT NULL DEFAULT 0        COMMENT '状态：0-待付款/1-待发货/2-已发货/3-已收货/4-已完成/5-已取消',
    `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_buyer_id` (`buyer_id`),
    KEY `idx_seller_id` (`seller_id`),
    KEY `idx_book_id` (`book_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_order_buyer` FOREIGN KEY (`buyer_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_order_seller` FOREIGN KEY (`seller_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_order_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单表';

-- 1.5 评价表
CREATE TABLE `comment` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '评价ID',
    `order_id`    BIGINT       NOT NULL                  COMMENT '订单ID',
    `user_id`     BIGINT       NOT NULL                  COMMENT '评价用户ID',
    `book_id`     BIGINT       NOT NULL                  COMMENT '图书ID',
    `content`     VARCHAR(500) DEFAULT NULL              COMMENT '评价内容',
    `rating`      TINYINT      NOT NULL                  COMMENT '评分（1-5）',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_id` (`order_id`),
    KEY `idx_book_id` (`book_id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_comment_order` FOREIGN KEY (`order_id`) REFERENCES `order` (`id`),
    CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_comment_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='评价表';

-- 1.6 消息表（私信 + 系统通知）
CREATE TABLE `message` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '消息ID',
    `type`         TINYINT      NOT NULL DEFAULT 0        COMMENT '类型：0-私信，1-系统通知',
    `from_user_id` BIGINT       DEFAULT NULL              COMMENT '发送者用户ID（系统通知时为NULL）',
    `to_user_id`   BIGINT       NOT NULL                  COMMENT '接收者用户ID',
    `title`        VARCHAR(200) DEFAULT NULL              COMMENT '标题（系统通知使用）',
    `content`      TEXT         NOT NULL                  COMMENT '消息内容',
    `related_id`   BIGINT       DEFAULT NULL              COMMENT '关联ID（订单ID等）',
    `is_read`      TINYINT      NOT NULL DEFAULT 0        COMMENT '是否已读：0-未读，1-已读',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_from_user_id` (`from_user_id`),
    KEY `idx_to_user_id` (`to_user_id`),
    KEY `idx_type` (`type`),
    KEY `idx_related_id` (`related_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='消息表（私信+系统通知）';

-- 1.7 收藏表
CREATE TABLE `collect` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT  COMMENT '收藏ID',
    `user_id`     BIGINT   NOT NULL                  COMMENT '用户ID',
    `book_id`     BIGINT   NOT NULL                  COMMENT '图书ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_book` (`user_id`, `book_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_book_id` (`book_id`),
    CONSTRAINT `fk_collect_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_collect_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='收藏表';

-- 1.8 收货地址表
CREATE TABLE `address` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '地址ID',
    `user_id`        BIGINT       NOT NULL                  COMMENT '用户ID',
    `receiver_name`  VARCHAR(50)  NOT NULL                  COMMENT '收件人姓名',
    `receiver_phone` VARCHAR(20)  NOT NULL                  COMMENT '收件人电话',
    `province`       VARCHAR(50)  NOT NULL                  COMMENT '省份',
    `city`           VARCHAR(50)  NOT NULL                  COMMENT '城市',
    `district`       VARCHAR(50)  NOT NULL                  COMMENT '区/县',
    `detail`         VARCHAR(200) NOT NULL                  COMMENT '详细地址',
    `is_default`     TINYINT      NOT NULL DEFAULT 0        COMMENT '是否默认：0-否，1-是',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_address_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='收货地址表';

-- ============================================================
-- 2. 插入初始数据
-- ============================================================

-- 2.1 插入图书分类（8个分类）
INSERT INTO `category` (`id`, `name`, `sort_order`) VALUES
(1, '教材-数学',   1),
(2, '教材-计算机', 2),
(3, '教材-编程',   3),
(4, '教材-英语',   4),
(5, '考研资料',    5),
(6, '课外读物',    6),
(7, '工具书',      7),
(8, '期刊杂志',    8);

-- 2.2 插入测试用户（密码均为 123456，使用 BCrypt 加密）
-- BCrypt($2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi) 对应明文 123456
INSERT INTO `user` (`id`, `username`, `password`, `phone`, `avatar`, `credit_score`, `role`, `status`) VALUES
(1, 'admin',    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '13000000000', NULL, 100, 1, 0),
(2, 'zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '13800138001', NULL, 100, 0, 0),
(3, 'lisi',     '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '13800138002', NULL, 100, 0, 0),
(4, 'wangwu',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '13800138003', NULL, 100, 0, 0),
(5, 'zhaoliu',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '13800138004', NULL, 100, 0, 0);

-- 2.3 插入预置图书（23本，状态均为已上架，分配给不同用户）
-- 图书分配：zhangsan(id=2) 1-6, lisi(id=3) 7-12, wangwu(id=4) 13-17, zhaoliu(id=5) 18-23
INSERT INTO `book` (`id`, `user_id`, `book_name`, `author`, `isbn`, `publisher`, `category_id`, `original_price`, `sell_price`, `quality`, `cover_img`, `description`, `status`, `view_count`) VALUES
-- zhangsan 发布的图书 (1-6)
(1,  2, '高等数学（上册）',              '同济大学数学系',       '9787040396638', '高等教育出版社',         1, 46.00,  15.00, 2, 'https://img2.doubanio.com/view/subject/l/public/s28368843.jpg', '九成新，仅有少量笔记',             1, 128),
(2,  2, '高等数学（下册）',              '同济大学数学系',       '9787040396621', '高等教育出版社',         1, 39.00,  12.00, 3, 'https://img2.doubanio.com/view/subject/l/public/s28368845.jpg', '八成新，有笔记痕迹',               1, 96),
(3,  2, '线性代数',                      '同济大学数学系',       '9787040396614', '高等教育出版社',         1, 33.00,  10.00, 3, 'https://img2.doubanio.com/view/subject/l/public/s28368847.jpg', '八成新，习题册已做部分',           1, 85),
(4,  2, '概率论与数理统计',              '浙江大学',             '9787040604390', '高等教育出版社',         1, 45.00,  15.00, 2, 'https://img2.doubanio.com/view/subject/l/public/s29154873.jpg', '九成新，几乎全新',                 1, 112),
(5,  2, '数据结构（C语言版）',           '严蔚敏',               '9787302147510', '清华大学出版社',         2, 38.00,  12.00, 4, 'https://img2.doubanio.com/view/subject/l/public/s1106934.jpg', '七成新，书脊有磨损',               1, 156),
(6,  2, '计算机网络（第8版）',           '谢希仁',               '9787121411060', '电子工业出版社',         2, 59.00,  20.00, 2, 'https://img2.doubanio.com/view/subject/l/public/s33995575.jpg', '九成新，无笔记无划线',             1, 145),

-- lisi 发布的图书 (7-12)
(7,  3, '计算机组成原理（第3版）',       '唐朔飞',               '9787040621970', '高等教育出版社',         2, 55.00,  18.00, 3, 'https://img2.doubanio.com/view/subject/l/public/s29154874.jpg', '八成新，部分章节有标记',           1, 98),
(8,  3, '操作系统概念（第9版）',         '郑扣根 译',            '9787111604369', '机械工业出版社',         2, 79.00,  25.00, 2, 'https://img2.doubanio.com/view/subject/l/public/s29787080.jpg', '九成新，翻译质量不错',             1, 132),
(9,  3, 'C程序设计（第5版）',            '谭浩强',               '9787302481447', '清华大学出版社',         3, 39.00,  12.00, 4, 'https://img2.doubanio.com/view/subject/l/public/s29460073.jpg', '七成新，有笔记但内容完整',         1, 167),
(10, 3, 'Java程序设计教程（第3版）',      '雍俊海',               '9787302546368', '清华大学出版社',         3, 49.00,  15.00, 3, 'https://img2.doubanio.com/view/subject/l/public/s29154875.jpg', '八成新，封底有折痕',               1, 89),
(11, 3, 'Python语言程序设计',            '梁勇',                 '9787111565478', '机械工业出版社',         3, 79.00,  25.00, 2, 'https://img2.doubanio.com/view/subject/l/public/s29154876.jpg', '九成新，附带光盘',                 1, 178),
(12, 3, '全新版大学进阶英语综合教程1',   '李荫华',               '9787544655507', '上海外语教育出版社',     4, 58.00,  15.00, 3, 'https://img2.doubanio.com/view/subject/l/public/s29154877.jpg', '八成新，部分课后题已做',           1, 67),

-- wangwu 发布的图书 (13-17)
(13, 4, '全新版大学进阶英语综合教程2',   '李荫华',               '9787544655514', '上海外语教育出版社',     4, 58.00,  15.00, 3, 'https://img2.doubanio.com/view/subject/l/public/s29154878.jpg', '八成新，整体保存良好',             1, 72),
(14, 4, '肖秀荣考研政治精讲精练',        '肖秀荣',               '9787515026244', '国家开放大学出版社',     5, 69.80, 20.00, 2, 'https://img2.doubanio.com/view/subject/l/public/s29154879.jpg', '九成新，考研必备',                 1, 234),
(15, 4, '考研英语词汇红宝书',            '考研英语命题研究组',   '9787561270580', '西北工业大学出版社',     5, 59.80, 18.00, 2, 'https://img2.doubanio.com/view/subject/l/public/s29154880.jpg', '九成新，词汇全面',                 1, 198),
(16, 4, '张宇考研数学基础30讲',          '张宇',                 '9787568295242', '北京理工大学出版社',     5, 79.80, 25.00, 2, 'https://img2.doubanio.com/view/subject/l/public/s29154881.jpg', '九成新，讲解通俗易懂',             1, 210),
(17, 4, '王道考研408计算机统考全套',     '王道论坛',             '9787121397424', '电子工业出版社',         5, 198.00, 60.00, 3, 'https://img2.doubanio.com/view/subject/l/public/s29154882.jpg', '八成新，四本书全套出售',           1, 189),

-- zhaoliu 发布的图书 (18-23)
(18, 5, '活着',                          '余华',                 '9787530221532', '北京十月文艺出版社',     6, 45.00,  10.00, 4, 'https://img2.doubanio.com/view/subject/l/public/s33948352.jpg', '七成新，经典文学，值得一读',       1, 345),
(19, 5, '三体',                          '刘慈欣',               '9787536692930', '重庆出版社',             6, 23.00,  8.00,  4, 'https://img2.doubanio.com/view/subject/l/public/s29001750.jpg', '七成新，科幻巨作',                 1, 412),
(20, 5, '平凡的世界（全三册）',          '路遥',                 '9787530217009', '北京十月文艺出版社',     6, 108.00, 30.00, 3, 'https://img2.doubanio.com/view/subject/l/public/s29154883.jpg', '八成新，三册完整',                 1, 267),
(21, 5, '人类简史',                      '尤瓦尔·赫拉利',        '9787508647357', '中信出版社',             6, 68.00,  20.00, 2, 'https://img2.doubanio.com/view/subject/l/public/s27814883.jpg', '九成新，畅销全球的经典',           1, 298),
(22, 5, '牛津高阶英汉双解词典（第9版）', '霍恩比',               '9787100158602', '商务印书馆',             7, 169.00, 50.00, 2, 'https://img2.doubanio.com/view/subject/l/public/s29154884.jpg', '九成新，英语学习必备工具书',       1, 156),
(23, 5, '数学手册',                      '《数学手册》编写组',   '9787040034018', '高等教育出版社',         7, 42.00,  12.00, 3, 'https://img2.doubanio.com/view/subject/l/public/s29154885.jpg', '八成新，数学公式大全',             1, 74);

-- 2.4 插入示例收货地址
INSERT INTO `address` (`id`, `user_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail`, `is_default`) VALUES
(1, 2, '张三',   '13800138001', '北京市', '北京市', '海淀区', '中关村大街59号', 1),
(2, 3, '李四',   '13800138002', '上海市', '上海市', '杨浦区', '邯郸路220号',   1),
(3, 4, '王五',   '13800138003', '广东省', '广州市', '天河区', '五山路381号',   1),
(4, 5, '赵六',   '13800138004', '湖北省', '武汉市', '洪山区', '珞喻路1037号',  1);