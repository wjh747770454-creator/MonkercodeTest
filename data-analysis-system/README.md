# 数据分析系统 (Data Analysis System)

基于 Spring Boot 的多数据库数据分析系统，支持 MySQL、ClickHouse、Oracle 和 HBase 数据源的 SQL 查询和分析。

## 功能特性

### 登录功能
- 支持用户名、密码和验证码登录
- 默认用户名：admin
- 默认密码：admin123

### 单数据源分析
- 支持多种数据库类型：MySQL、ClickHouse、Oracle、HBase
- 自动连接数据库
- SQL 语法验证（仅允许 SELECT 查询）
- 实时查询进度监控
- 结果表格展示
- 分页功能（支持 50/100/200 条每页）

### 历史查询任务
- 记录所有成功的 SQL 查询
- 显示数据库配置信息
- API 接口生成功能
- 支持通过 API 获取查询结果（JSON 格式）

## 技术栈

- **后端框架**：Spring Boot 2.7.14
- **模板引擎**：Thymeleaf
- **数据库（系统数据）**：H2 Database
- **数据库驱动**：
  - MySQL Connector/J 8.0.33
  - Oracle JDBC 21.11.0.0
  - ClickHouse JDBC 0.4.6
  - Apache HBase 2.5.5
- **SQL 解析**：JSqlParser 4.6
- **连接池**：HikariCP
- **JSON 处理**：FastJSON 2.0.40

## 快速开始

### 环境要求

- JDK 8 或更高版本
- Maven 3.6 或更高版本

### 安装和运行

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd data-analysis-system
   ```

2. **编译项目**
   ```bash
   mvn clean package
   ```

3. **运行应用**
   ```bash
   java -jar target/data-analysis-system-1.0.0.jar
     ```

   或者使用 Maven:
   ```bash
   mvn spring-boot:run
   ```

4. **访问系统**
   
   打开浏览器访问：http://localhost:8080
   
   - 登录页面：http://localhost:8080/login
   - 单数据源分析：http://localhost:8080/analysis
   - 历史查询任务：http://localhost:8080/history
   - H2 控制台：http://localhost:8080/h2-console

## 使用说明

### 1. 登录系统

- 用户名：admin
- 密码：admin123
- 输入正确的验证码后点击登录

### 2. 单数据源分析

#### 配置数据库连接

1. 选择数据库类型（MySQL/ClickHouse/Oracle/HBase）
2. 输入数据库 IP 和端口（端口会自动根据数据库类型填充默认值）
3. 输入数据库名、用户名和密码
4. 点击“测试连接”按钮验证连接

#### 执行 SQL 查询

1. 在 SQL 查询框中输入 SELECT 语句
2. 点击“验证 SQL”按钮检查语法
3. 验证通过后，点击“执行查询”按钮
4. 实时查看查询进度
5. 查询完成后，结果以表格形式展示
6. 使用分页控件浏览数据

### 3. 历史查询任务

- 查看所有历史查询记录
- 每条记录包含：SQL 语句、数据库类型、配置信息、结果行数、执行时间等
- 点击“生成 API”按钮为成功的查询创建 API 接口
- 通过 API 接口可以 JSON 格式获取查询结果

## API 接口说明

### 查询历史数据 API

**URL 格式**：`GET /api/query/{apiToken}`

**请求参数**：
- `page`：页码（默认 1）
- `pageSize`：每页大小（默认 50，支持 50/100/200）

**示例**：
```bash
curl "http://localhost:8080/api/query/api_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx?page=1&pageSize=50"
```

**响应示例**：
```json
{
  "columns": ["id", "name", "age"],
  "data": [
    [1, "张三", 25],
    [2, "李四", 30]
  ],
  "totalCount": 2,
  "currentPage": 1,
  "totalPages": 1,
  "executionTime": 123,
  "status": "SUCCESS"
}
```

## 数据库连接配置参考

### MySQL
- 默认端口：3306
- 驱动：com.mysql.cj.jdbc.Driver
- JDBC URL 格式：jdbc:mysql://host:port/database

### ClickHouse
- 默认端口：8123
- 驱动：com.clickhouse.jdbc.ClickHouseDriver
- JDBC URL 格式：jdbc:clickhouse://host:port/database

### Oracle
- 默认端口：1521
- 驱动：oracle.jdbc.OracleDriver
- JDBC URL 格式：jdbc:oracle:thin:@host:port:sid

### HBase
- 默认端口：2181（Zookeeper 端口）
- 需要 Hadoop 和 HBase 环境
- 通过 Zookeeper 连接

## 安全注意事项

1. **仅允许 SELECT 查询**：系统自动过滤和验证 SQL，禁止 DELETE、UPDATE、INSERT、DROP 等操作
2. **SQL 注入防护**：使用 PreparedStatement 防止 SQL 注入
3. **连接池管理**：使用 HikariCP 管理数据库连接
4. **会话管理**：用户登录后拥有 30 分钟会话有效期

## 系统架构

```
data-analysis-system/
├── src/
│   ├── main/
│   │   ├── java/com/analysis/
│   │   │   ├── config/          # 配置类
│   │   │   ├── controller/      # 控制器
│   │   │   ├── dao/             # 数据访问层
│   │   │   ├── dto/             # 数据传输对象
│   │   │   ├── entity/          # 实体类
│   │   │   ├── executor/        # 查询执行器
│   │   │   ├── service/         # 服务层
│   │   │   ├── util/            # 工具类
│   │   │   └── validator/       # 验证器
│   │   └── resources/
│   │       ├── templates/       # Thymeleaf 模板
│   │       └── application.properties  # 应用配置
└── pom.xml
```

## 常见问题

### Q: 如何修改默认用户密码？
A: 修改 UserServiceImpl 中的默认用户初始化代码，或直接在 H2 控制台中修改 users 表。

### Q: 支持哪些数据库？
A: 目前支持 MySQL、ClickHouse、Oracle 和 HBase。

### Q: 查询结果有大小限制吗？
A: 单次查询结果超过 50,000 行时，结果不会被缓存到数据库，但可以正常显示。

### Q: API 接口可以跨域访问吗？
A: 默认不支持跨域，如需跨域请配置 CORS。

## 开发说明

### 添加新的数据库支持

1. 在 pom.xml 中添加对应数据库的 JDBC 驱动依赖
2. 在 DatabaseConnectionManager 中添加连接方法
3. 在 portDefaults 中添加默认端口配置
4. 根据需要调整 SQL 验证逻辑

### 自定义分页大小

修改 analysis.html 中的 pageSize 选项即可添加或修改分页大小。

## License

MIT License

## 联系方式

如有问题或建议，请提交 Issue。
