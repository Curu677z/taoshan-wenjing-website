# 陶山文景 × 利平源泥料厂 · 官网全栈 Demo

面向 **宜兴陶山文景文化创意有限公司**（经典紫砂壶、紫砂文创茶宠、茶席商务礼盒）与 **宜兴市丁蜀镇利平源泥料厂**（原矿泥料炼制与样本供应）的一体化官网项目。

## 技术栈
* **前端**：原生 HTML5 + CSS3 + JavaScript（温润素雅新中式宣纸风，PC + 手机双适配；后端全部采用标准 REST JSON，后续可随时平滑替换为 Vue 3 / React）
* **后端**：`Java 17` + `Spring Boot 3.3` + `MyBatis-Plus 3.5` + `MySQL 8`
* **文件存储**：抽象 `FileStorageService` 接口，默认 `LocalFileStorageService` 落盘并经 `Thumbnailator` 自动压缩，后续可零侵入切换阿里云 OSS
* **数据库模型**：纯规范强类型关系表（无 `extra_attrs` JSON 字段），包含 `t_clay`、`t_clay_temp`、`t_vessel`、`t_inquiry`、`t_admin_user`、`t_site_config`

---

## 本地 3 步启动

### 1. 启动本机 MySQL 8 并导入建表与演示数据
```bash
brew services start mysql@8.0
mysql -u root < backend/sql/schema.sql
mysql -u root < backend/sql/data.sql
```
*(若本机 MySQL `root` 设置了密码，执行 `mysql -u root -p` 并在启动后端时传入环境变量 `DB_PASS=你的密码`。)*

### 2. 启动 Spring Boot 3 后端
```bash
cd backend
DB_USER=root DB_PASS=你的密码 mvn spring-boot:run
```

### 3. 打开页面体验完整前后端联动
* **前台官网**：http://127.0.0.1:8080/
* **极简后台 Demo**：http://127.0.0.1:8080/admin.html（默认账号 `admin`，密码 `taoshan2026`，首次启动自动 BCrypt 初始化）

---

## 阿里云 2 核 2 GiB 服务器部署参考
* **MySQL 内存调优**：参考 `deploy/mysqld-2g.cnf`，将 `innodb_buffer_pool_size` 设为 `128M`
* **Nginx 反向代理与图片分发**：参考 `deploy/nginx.conf`
* **JVM 启动参数**：
  ```bash
  java -Xms128m -Xmx256m -XX:MaxMetaspaceSize=128m \
    -DUPLOAD_DIR=/data/taoshan/uploads \
    -DDB_PASS=你的线上密码 \
    -DADMIN_TOKEN_SECRET=你的随机强密钥 \
    -jar taoshan-wenjing-backend-0.1.0-SNAPSHOT.jar
  ```
