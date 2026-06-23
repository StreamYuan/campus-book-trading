# 校园二手书交易管理系统 - 部署文档

## 1. 环境要求

### 1.1 后端环境

| 软件 | 版本要求 | 说明 |
|------|----------|------|
| JDK | 21 或以上 | Java运行环境 |
| Maven | 3.9 或以上 | 项目构建工具 |
| MySQL | 8.0 或以上 | 关系型数据库 |

### 1.2 前端环境

| 软件 | 版本要求 | 说明 |
|------|----------|------|
| Node.js | 18 或以上 | JavaScript运行环境 |
| npm | 9 或以上 | 包管理工具 |

### 1.3 环境检查

```bash
java -version    # 确认JDK版本 >= 21
mvn -version     # 确认Maven版本 >= 3.9
mysql --version  # 确认MySQL版本 >= 8.0
node -v          # 确认Node.js版本 >= 18
npm -v           # 确认npm版本 >= 9
```

---

## 2. 数据库初始化

### 2.1 创建数据库

执行项目根目录下的 `sql/init.sql` 脚本：

**方式一：MySQL命令行**

```bash
mysql -u root -p < sql/init.sql
```

**方式二：MySQL客户端工具**

使用 Navicat、DBeaver 或 MySQL Workbench 等工具，打开并执行 `sql/init.sql` 文件。

### 2.2 初始化内容

脚本将自动完成以下操作：

- 创建数据库 `campus_book_trading`（字符集 `utf8mb4`）
- 创建所有数据表及索引、外键约束
- 插入 8 个图书分类
- 插入 5 个测试用户
- 插入 23 本预置图书

---

## 3. 后端启动

### 3.1 配置文件修改

修改 `src/main/resources/application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_book_trading?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: 你的数据库密码
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### 3.2 启动命令

在项目根目录下执行：

```bash
mvn spring-boot:run
```

或者先打包再运行：

```bash
mvn clean package -DskipTests
java -jar target/campus-book-trading-1.0.0.jar
```

### 3.3 验证启动

启动成功后，控制台输出类似：

```
Started CampusBookTradingApplication in 5.xxx seconds
```

后端服务运行在：`http://localhost:8080`

---

## 4. 前端启动

### 4.1 安装依赖

进入前端项目目录（如 `frontend/` 或前端独立目录）：

```bash
cd frontend
npm install
```

### 4.2 开发模式启动

```bash
npm run dev
```

### 4.3 生产构建

```bash
npm run build
```

构建产物位于 `dist/` 目录，可部署到 Nginx 等 Web 服务器。

---

## 5. 访问地址

| 服务 | 地址 |
|------|------|
| 前端页面 | http://localhost:3000 |
| 后端API | http://localhost:8080 |
| Swagger文档（如有） | http://localhost:8080/doc.html |

---

## 6. 测试账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | 123456 | 管理员 | 拥有全部后台管理权限 |
| zhangsan | 123456 | 学生 | 普通学生用户 |
| lisi | 123456 | 学生 | 普通学生用户 |
| wangwu | 123456 | 学生 | 普通学生用户 |
| zhaoliu | 123456 | 学生 | 普通学生用户 |

---

## 7. 常见问题

### 7.1 数据库连接失败

- 确认 MySQL 服务已启动
- 确认 `application.yml` 中数据库连接信息正确
- 确认已执行 `sql/init.sql` 初始化脚本

### 7.2 端口被占用

后端默认端口 `8080`，前端默认端口 `3000`。如被占用，可修改配置：

- 后端：修改 `application.yml` 中的 `server.port`
- 前端：修改 `vite.config.js` 中的 `server.port`

### 7.3 npm install 失败

- 尝试切换 npm 镜像源：`npm config set registry https://registry.npmmirror.com`
- 删除 `node_modules` 和 `package-lock.json` 后重新执行 `npm install`