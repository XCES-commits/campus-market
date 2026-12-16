# campus-market

校园二手交易平台 —— 我的第一个完整后端项目。

## 技术栈

- JDK 21
- Spring Boot 3.3.5
- MyBatis-Plus 3.5.7
- MySQL 8
- JWT（jjwt 0.12.6）

## 怎么跑起来

1. 建库建表：

```bash
mysql -u root -p < sql/schema.sql
```

2. 复制配置模板并填入数据库密码：

```bash
cp src/main/resources/application.yml.example src/main/resources/application.yml
```

3. 启动：

```bash
mvn spring-boot:run
```

4. 访问 <http://localhost:8080/api/ping>

## 开发进度

- [x] 项目骨架
- [ ] 用户注册 / 登录
- [ ] 商品发布 / 列表 / 详情
- [ ] 图片上传
- [ ] 收藏
- [ ] 部署上线
