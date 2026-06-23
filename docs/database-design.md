# 校园二手书交易管理系统 - 数据库设计文档

## 1. 数据库概述

- **数据库名称**：`campus_book_trading`
- **数据库版本**：MySQL 8.0
- **字符集**：UTF-8（`utf8mb4`）
- **排序规则**：`utf8mb4_general_ci`

---

## 2. ER 图

```
┌──────────────┐       ┌──────────────┐       ┌──────────────┐
│    user      │       │    book      │       │   category   │
├──────────────┤       ├──────────────┤       ├──────────────┤
│ id (PK)      │──┐    │ id (PK)      │    ┌──│ id (PK)      │
│ username     │  │    │ user_id (FK) │◄───┘  │ name         │
│ password     │  │    │ book_name    │       │ sort_order   │
│ phone        │  │    │ author       │       │ create_time  │
│ avatar       │  │    │ isbn         │       └──────────────┘
│ credit_score │  │    │ publisher    │
│ role         │  │    │ category_id  │◄──┐
│ status       │  │    │ original_price│   │
│ create_time  │  │    │ sell_price   │   │
│ update_time  │  │    │ quality      │   │
└──────────────┘  │    │ cover_img    │   │
      │           │    │ description  │   │
      │           │    │ status       │   │
      │           │    │ view_count   │   │
      │           │    │ create_time  │   │
      │           │    │ update_time  │   │
      │           │    └──────────────┘   │
      │           │           │           │
      │           │           │           │
      ▼           │           ▼           │
┌──────────────┐  │    ┌──────────────┐   │
│   address    │  │    │    order     │   │
├──────────────┤  │    ├──────────────┤   │
│ id (PK)      │  │    │ id (PK)      │   │
│ user_id (FK) │◄─┘    │ order_no     │   │
│ receiver_name│       │ buyer_id(FK) │◄──┘
│ receiver_phone│      │ seller_id(FK)│◄──┘
│ province     │       │ book_id (FK) │◄──┘
│ city         │       │ amount       │
│ district     │       │ status       │
│ detail       │       │ create_time  │
│ is_default   │       │ update_time  │
│ create_time  │       └──────────────┘
└──────────────┘              │
                              │
              ┌───────────────┼───────────────┐
              │               │               │
              ▼               ▼               ▼
     ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
     │   comment    │ │   message    │ │   collect    │
     ├──────────────┤ ├──────────────┤ ├──────────────┤
     │ id (PK)      │ │ id (PK)      │ │ id (PK)      │
     │ order_id(FK) │ │ from_user_id │ │ user_id (FK) │
     │ user_id (FK) │ │ to_user_id   │ │ book_id (FK) │
     │ book_id (FK) │ │ content      │ │ create_time  │
     │ content      │ │ is_read      │ └──────────────┘
     │ rating       │ │ create_time  │
     │ create_time  │ └──────────────┘
     └──────────────┘
```

### 关系说明

| 关系 | 描述 |
|------|------|
| user 1:N book | 一个用户可发布多本图书 |
| user 1:N address | 一个用户可有多个收货地址 |
| user 1:N order (buyer) | 一个用户可创建多个购买订单 |
| user 1:N order (seller) | 一个用户可卖出多个订单 |
| user 1:N comment | 一个用户可发表多条评论 |
| user 1:N collect | 一个用户可收藏多本图书 |
| user 1:N message | 一个用户可收发多条私信 |
| category 1:N book | 一个分类下有多本图书 |
| book 1:N order | 一本图书可产生多个订单（不同时间被不同买家购买） |
| book 1:N comment | 一本图书可有多条评论 |
| book 1:N collect | 一本图书可被多人收藏 |
| order 1:1 comment | 一个订单对应一条评论 |

---

## 3. 表结构详细设计

### 3.1 user 用户表

| 字段名 | 类型 | 长度 | 说明 | 约束 |
|--------|------|------|------|------|
| id | BIGINT | 20 | 用户ID，主键 | PRIMARY KEY, AUTO_INCREMENT |
| username | VARCHAR | 50 | 用户名 | NOT NULL, UNIQUE |
| password | VARCHAR | 255 | 密码（BCrypt加密） | NOT NULL |
| phone | VARCHAR | 20 | 手机号 | DEFAULT NULL |
| avatar | VARCHAR | 255 | 头像URL | DEFAULT NULL |
| credit_score | INT | - | 信用分（默认100） | NOT NULL, DEFAULT 100 |
| role | TINYINT | - | 角色：0-学生，1-管理员 | NOT NULL, DEFAULT 0 |
| status | TINYINT | - | 状态：0-正常，1-冻结 | NOT NULL, DEFAULT 0 |
| create_time | DATETIME | - | 创建时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP |
| update_time | DATETIME | - | 更新时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP |

**索引**：
- `uk_username`：UNIQUE KEY (`username`)

---

### 3.2 category 图书分类表

| 字段名 | 类型 | 长度 | 说明 | 约束 |
|--------|------|------|------|------|
| id | BIGINT | 20 | 分类ID，主键 | PRIMARY KEY, AUTO_INCREMENT |
| name | VARCHAR | 50 | 分类名称 | NOT NULL, UNIQUE |
| sort_order | INT | - | 排序顺序 | DEFAULT 0 |
| create_time | DATETIME | - | 创建时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

**索引**：
- `uk_name`：UNIQUE KEY (`name`)

---

### 3.3 book 图书表

| 字段名 | 类型 | 长度 | 说明 | 约束 |
|--------|------|------|------|------|
| id | BIGINT | 20 | 图书ID，主键 | PRIMARY KEY, AUTO_INCREMENT |
| user_id | BIGINT | 20 | 发布者用户ID | NOT NULL, FOREIGN KEY → user(id) |
| book_name | VARCHAR | 100 | 图书名称 | NOT NULL |
| author | VARCHAR | 50 | 作者 | DEFAULT NULL |
| isbn | VARCHAR | 20 | ISBN编号 | DEFAULT NULL |
| publisher | VARCHAR | 100 | 出版社 | DEFAULT NULL |
| category_id | BIGINT | 20 | 分类ID | NOT NULL, FOREIGN KEY → category(id) |
| original_price | DECIMAL | (10,2) | 原价 | NOT NULL |
| sell_price | DECIMAL | (10,2) | 售价 | NOT NULL |
| quality | TINYINT | - | 成色：1-全新/2-九成新/3-八成新/4-七成新/5-六成新及以下 | NOT NULL |
| cover_img | VARCHAR | 500 | 封面图片URL | DEFAULT NULL |
| description | TEXT | - | 图书描述 | DEFAULT NULL |
| status | TINYINT | - | 状态：0-待审核/1-上架/2-已售出/3-下架 | NOT NULL, DEFAULT 0 |
| view_count | INT | - | 浏览量 | NOT NULL, DEFAULT 0 |
| create_time | DATETIME | - | 创建时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP |
| update_time | DATETIME | - | 更新时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP |

**索引**：
- `idx_user_id`：KEY (`user_id`)
- `idx_category_id`：KEY (`category_id`)
- `idx_book_name`：KEY (`book_name`)
- `idx_status`：KEY (`status`)
- `idx_view_count`：KEY (`view_count`)

---

### 3.4 order 订单表

| 字段名 | 类型 | 长度 | 说明 | 约束 |
|--------|------|------|------|------|
| id | BIGINT | 20 | 订单ID，主键 | PRIMARY KEY, AUTO_INCREMENT |
| order_no | VARCHAR | 32 | 订单编号（唯一） | NOT NULL, UNIQUE |
| buyer_id | BIGINT | 20 | 买家用户ID | NOT NULL, FOREIGN KEY → user(id) |
| seller_id | BIGINT | 20 | 卖家用户ID | NOT NULL, FOREIGN KEY → user(id) |
| book_id | BIGINT | 20 | 图书ID | NOT NULL, FOREIGN KEY → book(id) |
| amount | DECIMAL | (10,2) | 订单金额 | NOT NULL |
| status | TINYINT | - | 状态：0-待付款/1-待发货/2-已发货/3-已收货/4-已完成/5-已取消 | NOT NULL, DEFAULT 0 |
| create_time | DATETIME | - | 创建时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP |
| update_time | DATETIME | - | 更新时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP |

**索引**：
- `uk_order_no`：UNIQUE KEY (`order_no`)
- `idx_buyer_id`：KEY (`buyer_id`)
- `idx_seller_id`：KEY (`seller_id`)
- `idx_book_id`：KEY (`book_id`)
- `idx_status`：KEY (`status`)

---

### 3.5 comment 评价表

| 字段名 | 类型 | 长度 | 说明 | 约束 |
|--------|------|------|------|------|
| id | BIGINT | 20 | 评价ID，主键 | PRIMARY KEY, AUTO_INCREMENT |
| order_id | BIGINT | 20 | 订单ID | NOT NULL, UNIQUE, FOREIGN KEY → order(id) |
| user_id | BIGINT | 20 | 评价用户ID | NOT NULL, FOREIGN KEY → user(id) |
| book_id | BIGINT | 20 | 图书ID | NOT NULL, FOREIGN KEY → book(id) |
| content | VARCHAR | 500 | 评价内容 | DEFAULT NULL |
| rating | TINYINT | - | 评分（1-5） | NOT NULL |
| create_time | DATETIME | - | 创建时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

**索引**：
- `uk_order_id`：UNIQUE KEY (`order_id`)
- `idx_book_id`：KEY (`book_id`)
- `idx_user_id`：KEY (`user_id`)

---

### 3.6 message 私信表

| 字段名 | 类型 | 长度 | 说明 | 约束 |
|--------|------|------|------|------|
| id | BIGINT | 20 | 消息ID，主键 | PRIMARY KEY, AUTO_INCREMENT |
| from_user_id | BIGINT | 20 | 发送者用户ID | NOT NULL, FOREIGN KEY → user(id) |
| to_user_id | BIGINT | 20 | 接收者用户ID | NOT NULL, FOREIGN KEY → user(id) |
| content | TEXT | - | 消息内容 | NOT NULL |
| is_read | TINYINT | - | 是否已读：0-未读/1-已读 | NOT NULL, DEFAULT 0 |
| create_time | DATETIME | - | 创建时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

**索引**：
- `idx_from_user_id`：KEY (`from_user_id`)
- `idx_to_user_id`：KEY (`to_user_id`)

---

### 3.7 collect 收藏表

| 字段名 | 类型 | 长度 | 说明 | 约束 |
|--------|------|------|------|------|
| id | BIGINT | 20 | 收藏ID，主键 | PRIMARY KEY, AUTO_INCREMENT |
| user_id | BIGINT | 20 | 用户ID | NOT NULL, FOREIGN KEY → user(id) |
| book_id | BIGINT | 20 | 图书ID | NOT NULL, FOREIGN KEY → book(id) |
| create_time | DATETIME | - | 创建时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

**索引**：
- `uk_user_book`：UNIQUE KEY (`user_id`, `book_id`)
- `idx_user_id`：KEY (`user_id`)
- `idx_book_id`：KEY (`book_id`)

---

### 3.8 address 收货地址表

| 字段名 | 类型 | 长度 | 说明 | 约束 |
|--------|------|------|------|------|
| id | BIGINT | 20 | 地址ID，主键 | PRIMARY KEY, AUTO_INCREMENT |
| user_id | BIGINT | 20 | 用户ID | NOT NULL, FOREIGN KEY → user(id) |
| receiver_name | VARCHAR | 50 | 收件人姓名 | NOT NULL |
| receiver_phone | VARCHAR | 20 | 收件人电话 | NOT NULL |
| province | VARCHAR | 50 | 省份 | NOT NULL |
| city | VARCHAR | 50 | 城市 | NOT NULL |
| district | VARCHAR | 50 | 区/县 | NOT NULL |
| detail | VARCHAR | 200 | 详细地址 | NOT NULL |
| is_default | TINYINT | - | 是否默认：0-否/1-是 | NOT NULL, DEFAULT 0 |
| create_time | DATETIME | - | 创建时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

**索引**：
- `idx_user_id`：KEY (`user_id`)