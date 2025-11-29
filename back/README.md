# 社交防伪新闻系统 - 后端API

## 技术栈
- Spring Boot 4.0.0
- Spring Data JPA
- MySQL 8.0
- Java 17

## 数据库配置

数据库使用Docker Compose配置：
- MySQL端口：3307
- 数据库名：selabdb
- 用户名：root
- 密码：password

## 启动步骤

1. **启动数据库**
   ```bash
   # 在包含docker-compose.yml的目录下运行
   docker-compose up -d
   ```

2. **配置数据库连接**
   配置文件位于：`src/main/resources/application.properties`
   已配置为连接 `localhost:3307/selabdb`

3. **运行后端服务**
   ```bash
   # 使用Maven
   mvn spring-boot:run
   
   # 或使用IDE直接运行 BackApplication.java
   ```

4. **服务地址**
   - 后端API：http://localhost:8080
   - phpMyAdmin：http://localhost:9000

## API端点

### 用户相关
- `POST /api/users/register` - 用户注册
  ```json
  {
    "username": "testuser",
    "password": "password123"
  }
  ```

- `POST /api/users/login` - 用户登录
  ```json
  {
    "username": "testuser",
    "password": "password123"
  }
  ```

### 新闻相关
- `GET /api/news` - 获取新闻列表（支持筛选和分页）
  - 参数：
    - `filterType`: all/fake/real (默认: all)
    - `category`: 分类名称 (默认: all)
    - `page`: 页码 (默认: 1)
    - `perPage`: 每页数量 (默认: 10)
  - 示例：`/api/news?filterType=fake&category=Technology&page=1&perPage=10`

- `GET /api/news/{id}` - 获取新闻详情

- `GET /api/news/categories` - 获取所有分类

### 评论相关
- `GET /api/comments/news/{newsId}` - 获取某新闻的评论列表
  - 参数：
    - `page`: 页码 (默认: 1)
    - `perPage`: 每页数量 (默认: 5)

- `POST /api/comments` - 添加评论
  ```json
  {
    "newsId": 1,
    "user": "testuser",
    "vote": "fake",
    "comment": "这是假新闻",
    "imageUrl": "https://example.com/image.jpg"
  }
  ```

- `GET /api/comments/news/{newsId}/stats` - 获取投票统计

- `GET /api/comments/user/{username}` - 获取用户评论和统计
  - 参数：
    - `limit`: 最近评论数量 (默认: 5)

## 数据库表结构

### users 表
- id (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- username (VARCHAR(50), UNIQUE, NOT NULL)
- password (VARCHAR(100), NOT NULL)
- created_at (DATETIME)

### news 表
- id (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- topic (VARCHAR(200), NOT NULL)
- short_detail (VARCHAR(500))
- detail (TEXT)
- status (VARCHAR(20), NOT NULL) - fake/real
- reporter (VARCHAR(50))
- time (DATETIME)
- img_url (VARCHAR(500))
- category (VARCHAR(50))
- created_at (DATETIME)

### comments 表
- id (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
- news_id (BIGINT, NOT NULL)
- user (VARCHAR(50), NOT NULL)
- vote (VARCHAR(10), NOT NULL) - real/fake
- comment (TEXT)
- image_url (VARCHAR(500))
- time (DATETIME)
- created_at (DATETIME)

## 数据初始化

系统启动时会自动检查数据库，如果news表为空，会自动插入15条初始新闻数据和3条预设评论。

## CORS配置

已配置允许所有来源的跨域请求，便于前端开发测试。

## 注意事项

1. 密码目前以明文存储，生产环境请使用加密（如BCrypt）
2. 数据库连接配置在 `application.properties` 中
3. JPA会自动创建/更新表结构（`spring.jpa.hibernate.ddl-auto=update`）

