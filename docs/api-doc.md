# 校园二手书交易管理系统 - API 接口文档

## 1. 通用说明

### 1.1 基础路径

```
http://localhost:8080
```

### 1.2 请求头

除登录和注册接口外，所有接口需在请求头中携带 JWT Token：

```
Authorization: Bearer <token>
```

### 1.3 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

**状态码说明**：

| code | 说明 |
|------|------|
| 200 | 操作成功 |
| 400 | 参数错误 |
| 401 | 未登录或Token过期 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 2. 用户模块

### 2.1 注册

- **请求方式**：`POST`
- **请求路径**：`/api/user/register`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名（4-20字符） |
| password | String | 是 | 密码（6-20字符） |
| phone | String | 否 | 手机号 |

```json
// 请求示例
{
  "username": "testuser",
  "password": "123456",
  "phone": "13800138000"
}

// 响应示例
{
  "code": 200,
  "message": "注册成功",
  "data": null
}
```

### 2.2 登录

- **请求方式**：`POST`
- **请求路径**：`/api/user/login`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

```json
// 请求示例
{
  "username": "zhangsan",
  "password": "123456"
}

// 响应示例
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 2,
      "username": "zhangsan",
      "phone": "13800138001",
      "avatar": null,
      "creditScore": 100,
      "role": 0,
      "status": 0
    }
  }
}
```

### 2.3 获取个人信息

- **请求方式**：`GET`
- **请求路径**：`/api/user/info`
- **请求参数**：无

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 2,
    "username": "zhangsan",
    "phone": "13800138001",
    "avatar": null,
    "creditScore": 100,
    "role": 0,
    "status": 0,
    "createTime": "2024-01-01 12:00:00"
  }
}
```

### 2.4 修改个人信息

- **请求方式**：`PUT`
- **请求路径**：`/api/user/info`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| phone | String | 否 | 手机号 |
| avatar | String | 否 | 头像URL |

```json
// 请求示例
{
  "phone": "13900139000",
  "avatar": "https://example.com/avatar.jpg"
}

// 响应示例
{
  "code": 200,
  "message": "修改成功",
  "data": null
}
```

### 2.5 修改密码

- **请求方式**：`PUT`
- **请求路径**：`/api/user/password`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| oldPassword | String | 是 | 旧密码 |
| newPassword | String | 是 | 新密码（6-20字符） |

```json
// 请求示例
{
  "oldPassword": "123456",
  "newPassword": "654321"
}

// 响应示例
{
  "code": 200,
  "message": "密码修改成功",
  "data": null
}
```

---

## 3. 图书模块

### 3.1 发布图书

- **请求方式**：`POST`
- **请求路径**：`/api/book/publish`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| bookName | String | 是 | 图书名称 |
| author | String | 否 | 作者 |
| isbn | String | 否 | ISBN编号 |
| publisher | String | 否 | 出版社 |
| categoryId | Long | 是 | 分类ID |
| originalPrice | BigDecimal | 是 | 原价 |
| sellPrice | BigDecimal | 是 | 售价 |
| quality | Integer | 是 | 成色：1-5 |
| coverImg | String | 否 | 封面图片URL |
| description | String | 否 | 图书描述 |

```json
// 请求示例
{
  "bookName": "高等数学（上册）",
  "author": "同济大学数学系",
  "isbn": "9787040396638",
  "publisher": "高等教育出版社",
  "categoryId": 1,
  "originalPrice": 46.00,
  "sellPrice": 15.00,
  "quality": 2,
  "coverImg": "https://example.com/cover.jpg",
  "description": "九成新，无笔记"
}

// 响应示例
{
  "code": 200,
  "message": "发布成功，等待审核",
  "data": {
    "id": 1
  }
}
```

### 3.2 图书列表（分页查询）

- **请求方式**：`GET`
- **请求路径**：`/api/book/list`
- **请求参数**（Query String）：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码（默认1） |
| size | Integer | 否 | 每页条数（默认12） |
| keyword | String | 否 | 搜索关键词（书名/作者/ISBN） |
| categoryId | Long | 否 | 分类ID |
| minPrice | BigDecimal | 否 | 最低价格 |
| maxPrice | BigDecimal | 否 | 最高价格 |
| quality | Integer | 否 | 成色筛选 |

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "bookName": "高等数学（上册）",
        "author": "同济大学数学系",
        "isbn": "9787040396638",
        "publisher": "高等教育出版社",
        "categoryId": 1,
        "categoryName": "教材-数学",
        "originalPrice": 46.00,
        "sellPrice": 15.00,
        "quality": 2,
        "coverImg": "https://example.com/cover.jpg",
        "viewCount": 128,
        "createTime": "2024-01-01 12:00:00"
      }
    ],
    "total": 23,
    "page": 1,
    "size": 12
  }
}
```

### 3.3 图书详情

- **请求方式**：`GET`
- **请求路径**：`/api/book/{id}`
- **请求参数**（Path）：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 图书ID |

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "bookName": "高等数学（上册）",
    "author": "同济大学数学系",
    "isbn": "9787040396638",
    "publisher": "高等教育出版社",
    "categoryId": 1,
    "categoryName": "教材-数学",
    "originalPrice": 46.00,
    "sellPrice": 15.00,
    "quality": 2,
    "coverImg": "https://example.com/cover.jpg",
    "description": "九成新，无笔记",
    "status": 1,
    "viewCount": 129,
    "createTime": "2024-01-01 12:00:00",
    "updateTime": "2024-01-02 12:00:00",
    "user": {
      "id": 2,
      "username": "zhangsan",
      "avatar": null,
      "creditScore": 100
    }
  }
}
```

### 3.4 修改图书

- **请求方式**：`PUT`
- **请求路径**：`/api/book/{id}`
- **请求参数**：同3.1发布图书

```json
// 响应示例
{
  "code": 200,
  "message": "修改成功",
  "data": null
}
```

### 3.5 修改图书状态

- **请求方式**：`PUT`
- **请求路径**：`/api/book/{id}/status`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| status | Integer | 是 | 状态：0-待审核/1-上架/3-下架 |

```json
// 请求示例
{
  "status": 3
}

// 响应示例
{
  "code": 200,
  "message": "状态修改成功",
  "data": null
}
```

### 3.6 热门图书

- **请求方式**：`GET`
- **请求路径**：`/api/book/hot`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| limit | Integer | 否 | 返回条数（默认8） |

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "bookName": "高等数学（上册）",
      "author": "同济大学数学系",
      "sellPrice": 15.00,
      "coverImg": "https://example.com/cover.jpg",
      "viewCount": 128
    }
  ]
}
```

### 3.7 我发布的图书

- **请求方式**：`GET`
- **请求路径**：`/api/book/my`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码（默认1） |
| size | Integer | 否 | 每页条数（默认12） |

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [...],
    "total": 5,
    "page": 1,
    "size": 12
  }
}
```

---

## 4. 分类模块

### 4.1 分类列表

- **请求方式**：`GET`
- **请求路径**：`/api/category/list`
- **请求参数**：无

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "教材-数学",
      "sortOrder": 1
    },
    {
      "id": 2,
      "name": "教材-计算机",
      "sortOrder": 2
    }
  ]
}
```

---

## 5. 订单模块

### 5.1 创建订单

- **请求方式**：`POST`
- **请求路径**：`/api/order/create`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| bookId | Long | 是 | 图书ID |
| addressId | Long | 是 | 收货地址ID |

```json
// 请求示例
{
  "bookId": 1,
  "addressId": 1
}

// 响应示例
{
  "code": 200,
  "message": "下单成功",
  "data": {
    "id": 1,
    "orderNo": "202401011200001"
  }
}
```

### 5.2 我的订单

- **请求方式**：`GET`
- **请求路径**：`/api/order/my`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码（默认1） |
| size | Integer | 否 | 每页条数（默认10） |
| type | Integer | 否 | 0-我买的/1-我卖的 |
| status | Integer | 否 | 订单状态筛选 |

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "orderNo": "202401011200001",
        "buyerId": 3,
        "buyerName": "lisi",
        "sellerId": 2,
        "sellerName": "zhangsan",
        "bookId": 1,
        "bookName": "高等数学（上册）",
        "amount": 15.00,
        "status": 0,
        "createTime": "2024-01-01 12:00:00"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 10
  }
}
```

### 5.3 模拟支付

- **请求方式**：`PUT`
- **请求路径**：`/api/order/{id}/pay`
- **请求参数**（Path）：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 订单ID |

```json
// 响应示例
{
  "code": 200,
  "message": "支付成功",
  "data": null
}
```

### 5.4 卖家发货

- **请求方式**：`PUT`
- **请求路径**：`/api/order/{id}/ship`
- **请求参数**（Path）：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 订单ID |

```json
// 响应示例
{
  "code": 200,
  "message": "发货成功",
  "data": null
}
```

### 5.5 确认收货

- **请求方式**：`PUT`
- **请求路径**：`/api/order/{id}/confirm`
- **请求参数**（Path）：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 订单ID |

```json
// 响应示例
{
  "code": 200,
  "message": "确认收货成功",
  "data": null
}
```

### 5.6 取消订单

- **请求方式**：`PUT`
- **请求路径**：`/api/order/{id}/cancel`
- **请求参数**（Path）：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 订单ID |

```json
// 响应示例
{
  "code": 200,
  "message": "订单已取消",
  "data": null
}
```

---

## 6. 收藏模块

### 6.1 添加收藏

- **请求方式**：`POST`
- **请求路径**：`/api/collect/add`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| bookId | Long | 是 | 图书ID |

```json
// 请求示例
{
  "bookId": 1
}

// 响应示例
{
  "code": 200,
  "message": "收藏成功",
  "data": null
}
```

### 6.2 取消收藏

- **请求方式**：`DELETE`
- **请求路径**：`/api/collect/{bookId}`
- **请求参数**（Path）：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| bookId | Long | 是 | 图书ID |

```json
// 响应示例
{
  "code": 200,
  "message": "取消收藏成功",
  "data": null
}
```

### 6.3 我的收藏

- **请求方式**：`GET`
- **请求路径**：`/api/collect/my`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码（默认1） |
| size | Integer | 否 | 每页条数（默认12） |

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "bookId": 1,
        "bookName": "高等数学（上册）",
        "author": "同济大学数学系",
        "sellPrice": 15.00,
        "coverImg": "https://example.com/cover.jpg",
        "createTime": "2024-01-01 12:00:00"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 12
  }
}
```

### 6.4 检查是否已收藏

- **请求方式**：`GET`
- **请求路径**：`/api/collect/check/{bookId}`
- **请求参数**（Path）：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| bookId | Long | 是 | 图书ID |

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": true
}
```

---

## 7. 评论模块

### 7.1 添加评论

- **请求方式**：`POST`
- **请求路径**：`/api/comment/add`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | Long | 是 | 订单ID |
| content | String | 否 | 评价内容 |
| rating | Integer | 是 | 评分（1-5） |

```json
// 请求示例
{
  "orderId": 1,
  "content": "书很新，发货也快，好评！",
  "rating": 5
}

// 响应示例
{
  "code": 200,
  "message": "评价成功",
  "data": null
}
```

### 7.2 图书评论列表

- **请求方式**：`GET`
- **请求路径**：`/api/comment/book/{bookId}`
- **请求参数**（Path）：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| bookId | Long | 是 | 图书ID |

| page | Integer | 否 | 页码（默认1） |
| size | Integer | 否 | 每页条数（默认10） |

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "userName": "lisi",
        "userAvatar": null,
        "content": "书很新，发货也快，好评！",
        "rating": 5,
        "createTime": "2024-01-05 12:00:00"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 10
  }
}
```

---

## 8. 消息模块

### 8.1 发送私信

- **请求方式**：`POST`
- **请求路径**：`/api/message/send`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| toUserId | Long | 是 | 接收者用户ID |
| content | String | 是 | 消息内容 |

```json
// 请求示例
{
  "toUserId": 2,
  "content": "你好，请问这本书还在吗？"
}

// 响应示例
{
  "code": 200,
  "message": "发送成功",
  "data": null
}
```

### 8.2 私信列表

- **请求方式**：`GET`
- **请求路径**：`/api/message/list`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| targetUserId | Long | 是 | 对方用户ID |
| page | Integer | 否 | 页码（默认1） |
| size | Integer | 否 | 每页条数（默认20） |

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "fromUserId": 3,
        "fromUserName": "lisi",
        "toUserId": 2,
        "toUserName": "zhangsan",
        "content": "你好，请问这本书还在吗？",
        "isRead": 0,
        "createTime": "2024-01-01 12:00:00"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 20
  }
}
```

### 8.3 未读消息数

- **请求方式**：`GET`
- **请求路径**：`/api/message/unread-count`
- **请求参数**：无

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": 5
}
```

---

## 9. 管理员模块

> 以下接口需要管理员权限（role=1）

### 9.1 用户列表

- **请求方式**：`GET`
- **请求路径**：`/api/admin/user/list`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码（默认1） |
| size | Integer | 否 | 每页条数（默认10） |
| keyword | String | 否 | 搜索关键词（用户名） |

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 2,
        "username": "zhangsan",
        "phone": "13800138001",
        "avatar": null,
        "creditScore": 100,
        "role": 0,
        "status": 0,
        "createTime": "2024-01-01 12:00:00"
      }
    ],
    "total": 5,
    "page": 1,
    "size": 10
  }
}
```

### 9.2 冻结/解冻用户

- **请求方式**：`PUT`
- **请求路径**：`/api/admin/user/{id}/status`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 用户ID（Path） |
| status | Integer | 是 | 0-正常/1-冻结 |

```json
// 请求示例
{
  "status": 1
}

// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

### 9.3 图书审核列表

- **请求方式**：`GET`
- **请求路径**：`/api/admin/book/list`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码（默认1） |
| size | Integer | 否 | 每页条数（默认10） |
| status | Integer | 否 | 状态筛选（0-待审核等） |

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [...],
    "total": 23,
    "page": 1,
    "size": 10
  }
}
```

### 9.4 审核图书

- **请求方式**：`PUT`
- **请求路径**：`/api/admin/book/{id}/audit`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 图书ID（Path） |
| status | Integer | 是 | 1-通过上架/3-驳回下架 |
| reason | String | 否 | 审核意见 |

```json
// 请求示例
{
  "status": 1,
  "reason": "通过"
}

// 响应示例
{
  "code": 200,
  "message": "审核完成",
  "data": null
}
```

### 9.5 所有订单

- **请求方式**：`GET`
- **请求路径**：`/api/admin/order/list`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码（默认1） |
| size | Integer | 否 | 每页条数（默认10） |
| status | Integer | 否 | 状态筛选 |

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [...],
    "total": 50,
    "page": 1,
    "size": 10
  }
}
```

### 9.6 数据统计

- **请求方式**：`GET`
- **请求路径**：`/api/admin/statistics`
- **请求参数**：无

```json
// 响应示例
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "userCount": 128,
    "bookCount": 256,
    "orderCount": 89,
    "totalAmount": 3560.50,
    "todayOrderCount": 5,
    "todayAmount": 120.00
  }
}
```

### 9.7 添加分类

- **请求方式**：`POST`
- **请求路径**：`/api/admin/category`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| name | String | 是 | 分类名称 |
| sortOrder | Integer | 否 | 排序顺序 |

```json
// 请求示例
{
  "name": "新分类",
  "sortOrder": 10
}

// 响应示例
{
  "code": 200,
  "message": "添加成功",
  "data": null
}
```

### 9.8 修改分类

- **请求方式**：`PUT`
- **请求路径**：`/api/admin/category/{id}`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 分类ID（Path） |
| name | String | 否 | 分类名称 |
| sortOrder | Integer | 否 | 排序顺序 |

```json
// 请求示例
{
  "name": "修改后的分类名",
  "sortOrder": 5
}

// 响应示例
{
  "code": 200,
  "message": "修改成功",
  "data": null
}
```

### 9.9 删除分类

- **请求方式**：`DELETE`
- **请求路径**：`/api/admin/category/{id}`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 分类ID（Path） |

```json
// 响应示例
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```