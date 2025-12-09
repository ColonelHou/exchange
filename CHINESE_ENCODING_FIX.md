# 中文编码问题修复总结

## 问题
首页面中文显示不正确（可能是乱码或问号）

## 根本原因分析
中文显示问题通常是由于以下几个方面的编码不一致导致的：
1. 数据库连接字符集不一致
2. HTTP响应头的字符集配置不正确
3. MyBatis处理中文时的配置不足
4. 前端HTML文件的字符集声明不足

## 应用的修复方案

### 1. **后端 - application.yml 配置更新**

#### a) 添加HTTP编码配置
```yaml
spring:
  http:
    encoding:
      charset: UTF-8
      enabled: true
      force: true
```
这确保了Spring框架在处理HTTP请求和响应时使用UTF-8编码。

#### b) 更新MySQL数据库连接配置
```yaml
datasource:
  url: jdbc:mysql://localhost:3306/exchange?useSSL=false&serverTimezone=UTC&characterEncoding=utf-8&useUnicode=true&allowMultiQueries=true
  hikari:
    connection-init-sql: SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci
```
- `characterEncoding=utf-8`: 指定JDBC驱动使用UTF-8编码
- `useUnicode=true`: 启用Unicode支持
- `connection-init-sql`: 每次连接时初始化字符集为utf8mb4

#### c) 增强MyBatis配置
```yaml
mybatis:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.slf4j.Slf4jImpl
    default-statement-timeout: 30
    cache-enabled: true
    use-generated-keys: true
```

### 2. **后端 - 创建WebConfig配置类**

创建 `/src/main/java/com/exchange/config/WebConfig.java`，明确配置HTTP消息转换器的字符集：
- StringHttpMessageConverter: 处理文本响应，明确指定UTF-8
- MappingJackson2HttpMessageConverter: 处理JSON响应，明确指定UTF-8

### 3. **前端 HTML配置**

前端 `index.html` 已经正确配置：
```html
<meta charset="UTF-8" />
```

## 数据库层配置确认

数据库和所有表都已使用 `utf8mb4` 字符集：
```sql
CREATE DATABASE IF NOT EXISTS exchange DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE TABLE ... DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

## 验证方法

### 1. 后端验证
```bash
# 重新编译并运行项目
mvn clean install
java -jar exchange-backend-1.0.0.jar
```

### 2. 数据库验证
```sql
-- 检查数据库字符集
SHOW CREATE DATABASE exchange;

-- 检查表字符集
SHOW CREATE TABLE users;

-- 测试中文存储和查询
INSERT INTO users (email, nickname) VALUES ('test@example.com', '测试用户');
SELECT * FROM users WHERE nickname = '测试用户';
```

### 3. 前端验证
在浏览器开发者工具中检查：
- Network标签：查看响应头的`Content-Type`和`charset`
- Console标签：查看是否有字符编码相关的错误

## 关键配置文件修改清单

| 文件 | 修改内容 |
|------|--------|
| `application.yml` | 添加HTTP编码配置、更新MySQL连接字符集、增强MyBatis配置 |
| `WebConfig.java` | 新建配置类，明确设置HTTP消息转换器的字符集 |
| `pom.xml` | 已包含MySQL驱动和Spring依赖（无需修改） |
| `index.html` | 已正确配置meta charset（无需修改） |
| SQL脚本 | 已使用utf8mb4字符集（无需修改） |

## 预期效果

修复后，应该能够：
- ✅ 正确显示所有中文文本（用户名、商品名称、交易记录等）
- ✅ 正确存储和检索包含中文的数据
- ✅ 在API响应中正确传输中文数据
- ✅ 前端正确渲染中文内容

## 注意事项

1. **MySQL驱动版本**：项目使用MySQL 8.0 JDBC驱动（com.mysql.cj.jdbc.Driver），这已经很好地支持UTF-8
2. **utf8 vs utf8mb4**：项目使用 `utf8mb4` 是正确选择，它支持完整的UTF-8字符集，包括emoji
3. **连接池**：HikariCP连接池已配置为在初始化连接时设置正确的字符集
4. **Spring版本**：项目使用Spring Boot 2.7.15，其对UTF-8的支持已足够完善

## 故障排除

如果修复后仍有问题，请检查：

1. **数据库字符集**
   ```sql
   SHOW CREATE DATABASE exchange;
   SHOW CREATE TABLE users;
   ```

2. **MySQL连接字符集**
   ```sql
   SHOW VARIABLES LIKE 'character%';
   SHOW VARIABLES LIKE 'collation%';
   ```

3. **应用日志**
   检查应用启动日志中是否有字符编码相关的警告或错误

4. **浏览器设置**
   确保浏览器没有强制使用特定的字符编码

## 参考资源

- [MySQL UTF-8 Support](https://dev.mysql.com/doc/refman/8.0/en/charset.html)
- [Spring Boot HTTP Encoding](https://spring.io/projects/spring-boot)
- [MyBatis Configuration](https://mybatis.org/mybatis-3/configuration.html)
