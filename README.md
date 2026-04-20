# BabyBoss 项目

一个基于 Spring Boot 3.2.0 + Vue 2.x 的智能取名全栈 Web 应用，支持五行取名、AI取名、姓氏取名、流行字库等多种取名方式。

## 项目结构

```
baby-boss/
├── baby-naming-ui/                  # 前端项目（Vue 2.x）
│   ├── src/
│   │   ├── api/                     # API 接口
│   │   ├── router/                  # 路由配置
│   │   ├── views/                   # 页面组件
│   │   │   ├── Login.vue            # 登录页
│   │   │   ├── Home.vue             # 首页
│   │   │   ├── WuxingNaming.vue     # 五行取名
│   │   │   ├── AiNaming.vue         # AI取名
│   │   │   ├── SurnameNaming.vue    # 姓氏取名
│   │   │   ├── PopularNaming.vue    # 流行字库
│   │   │   ├── Records.vue          # 取名记录
│   │   │   └── SessionDetail.vue    # 记录详情
│   │   ├── App.vue                  # 根组件
│   │   └── main.js                  # 入口文件
│   ├── build/                       # Webpack 构建配置
│   ├── config/                      # 项目配置
│   └── package.json                 # 前端依赖
│
├── src/main/                        # 后端项目（Spring Boot 3.2.0）
│   ├── java/com/name/babyBoss/
│   │   ├── ctrl/                    # 控制器层
│   │   ├── service/                 # 业务逻辑层
│   │   ├── dao/                     # 数据访问层
│   │   ├── model/                   # 数据模型
│   │   │   ├── dto/                 # 请求参数
│   │   │   ├── entity/              # 数据库实体
│   │   │   └── vo/                  # 视图对象
│   │   ├── config/                  # 配置类
│   │   │   ├── NamingConfig         # 取名配置
│   │   │   ├── RedisConfig          # Redis缓存配置
│   │   │   ├── OpenAiConfig         # AI接口配置
│   │   │   └── CorsConfig           # 跨域配置
│   │   ├── common/                  # 公共工具
│   │   └── util/                    # 工具类
│   └── resources/
│       ├── application.yml          # 主配置文件
│       ├── application-dev.yml      # 开发环境配置
│       ├── db/                      # 数据库脚本
│       └── mapper/                  # MyBatis Mapper XML
│
├── pom.xml                          # Maven 配置
└── README.md
```

## 技术栈

### 后端
- **Java 21** - JDK 版本
- **Spring Boot 3.2.0** - 核心框架
- **MyBatis-Plus 3.5.1** - ORM 框架
- **MySQL 8.0** - 数据库
- **Redis** - 缓存（Token管理 + 数据缓存）
- **Druid** - 数据库连接池
- **OkHttp** - HTTP客户端（AI接口调用）

### 前端
- **Vue 2.5.2** - 前端框架
- **Element UI 2.15.8** - UI 组件库
- **Vue Router 3.0.1** - 路由管理
- **Webpack 3.6.0** - 构建工具
- **Axios** - HTTP 请求

## 环境要求

| 工具 | 版本要求 |
|------|---------|
| JDK | 21+ |
| Node.js | 16+ (推荐 18 LTS) |
| npm | 8+ |
| Maven | 3.6+ |
| MySQL | 8.0+ |
| Redis | 6.0+ (推荐) |

---

## 快速开始

### 1. 数据库初始化

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE baby_boss DEFAULT CHARSET utf8mb4"

# 执行初始化脚本（按顺序）
mysql -u root -p baby_boss < src/main/resources/db/init.sql
mysql -u root -p baby_boss < src/main/resources/db/init_data.sql
mysql -u root -p baby_boss < src/main/resources/db/surname_name_extend.sql
mysql -u root -p baby_boss < src/main/resources/db/surname_origin_extend.sql
```

### 2. 启动 Redis

```bash
redis-server
```

### 3. 后端配置

修改 `src/main/resources/application-dev.yml` 中的数据库和 Redis 连接信息。

### 4. 启动后端

```bash
# 设置 JDK 21
export JAVA_HOME=/path/to/jdk21
export PATH=$JAVA_HOME/bin:$PATH

# 启动
mvn spring-boot:run
```

后端服务运行在 http://localhost:8091

### 5. 启动前端

```bash
cd baby-naming-ui
npm install
npm run dev
```

前端开发服务器运行在 http://localhost:8080

---

## 前端构建与部署

### 方式一：开发模式（前后端分离）

前端独立运行，通过代理转发 API 请求到后端。

```bash
# 1. 启动后端（端口 8091）
mvn spring-boot:run

# 2. 启动前端（端口 8090）
cd baby-naming-ui
npm install
npm run dev
```

访问 http://localhost:8090 即可，前端会自动将 `/api` 请求代理到后端 `http://localhost:8091`。

### 方式二：打包集成到后端（生产部署）

将前端打包后放入后端静态资源目录，由 Spring Boot 统一提供服务。

#### 步骤 1：构建前端

```bash
cd baby-naming-ui
npm install
npm run build
```

构建完成后，产物输出到 `baby-naming-ui/dist/` 目录：

```
baby-naming-ui/dist/
├── index.html
└── static/
    ├── css/
    │   └── app.xxx.css
    └── js/
        ├── app.xxx.js
        ├── manifest.xxx.js
        └── vendor.xxx.js
```

#### 步骤 2：复制到后端目录

将 `dist/` 中的内容分别复制到后端对应目录：

```bash
# 复制 index.html 到 templates 目录
cp baby-naming-ui/dist/index.html src/main/resources/templates/index.html

# 复制 static 目录到后端 static 目录
cp -r baby-naming-ui/dist/static/* src/main/resources/static/
```

**Windows PowerShell：**
```powershell
Copy-Item baby-naming-ui/dist/index.html src/main/resources/templates/index.html -Force
Copy-Item -Recurse baby-naming-ui/dist/static/* src/main/resources/static/ -Force
```

#### 步骤 3：配置后端首页路由

确保 `application.yml` 中有以下配置（已默认配置）：

```yaml
spring:
  mvc:
    static-path-pattern: /static/**
  thymeleaf:
    prefix: classpath:/templates/
    cache: false
```

#### 步骤 4：启动后端并访问

```bash
mvn spring-boot:run
```

访问地址：**http://localhost:8091**

- 首页（index.html）：http://localhost:8091
- 静态资源（JS/CSS）：http://localhost:8091/static/js/xxx.js
- API 接口：http://localhost:8091/api/xxx

#### 一键构建部署脚本

**Linux/Mac：**
```bash
#!/bin/bash
# build-and-deploy.sh

echo "===== 1. 构建前端 ====="
cd baby-naming-ui
npm install
npm run build

echo "===== 2. 复制到后端目录 ====="
cp dist/index.html ../src/main/resources/templates/index.html
cp -r dist/static/* ../src/main/resources/static/

echo "===== 3. 返回后端目录 ====="
cd ..

echo "===== 4. 打包后端 ====="
mvn clean package -DskipTests

echo "===== 部署完成！====="
echo "运行: java -jar target/babyBoss-0.0.1-SNAPSHOT.jar"
echo "访问: http://localhost:8091"
```

**Windows PowerShell：**
```powershell
# build-and-deploy.ps1

Write-Host "===== 1. 构建前端 =====" -ForegroundColor Green
cd baby-naming-ui
npm install
npm run build

Write-Host "===== 2. 复制到后端目录 =====" -ForegroundColor Green
Copy-Item dist/index.html ../src/main/resources/templates/index.html -Force
Copy-Item -Recurse dist/static/* ../src/main/resources/static/ -Force

Write-Host "===== 3. 返回后端目录 =====" -ForegroundColor Green
cd ..

Write-Host "===== 4. 打包后端 =====" -ForegroundColor Green
mvn clean package -DskipTests

Write-Host "===== 部署完成！=====" -ForegroundColor Green
Write-Host "运行: java -jar target/babyBoss-0.0.1-SNAPSHOT.jar"
Write-Host "访问: http://localhost:8091"
```

### 目录对照表

| 前端构建产物 | 后端目标位置 | 说明 |
|---|---|---|
| `dist/index.html` | `src/main/resources/templates/index.html` | 首页模板 |
| `dist/static/css/*` | `src/main/resources/static/css/` | 样式文件 |
| `dist/static/js/*` | `src/main/resources/static/js/` | 脚本文件 |
| `dist/static/fonts/*` | `src/main/resources/static/fonts/` | 字体文件（如有） |

---

## 功能模块

### 五行取名
- 根据出生日期计算八字四柱
- 分析五行缺失，智能补益
- 支持农历/公历切换

### AI取名
- 接入大语言模型（Gemma 3 27B）
- 支持自定义风格（文雅/大气/灵动/内涵/独特）
- AI分析名字功能

### 姓氏取名
- 基于姓氏名字库智能匹配
- 展示姓氏历史来历
- 支持多字名（2-4字）

### 流行字库
- 基于流行用字数据推荐
- 按性别/五行筛选

### 取名记录
- 自动保存生成记录
- 收藏功能
- 24小时登录态（Redis Token管理）

---

## 配置说明

### 取名配置（application-dev.yml）

```yaml
naming:
  record-expire-months: 3      # 记录过期月数
  default-count: 50            # 姓氏取名/流行字默认数量
  ai-default-count: 5          # AI取名默认数量
  wuxing-default-count: 50     # 五行取名默认数量
```

### Redis 缓存策略

| 缓存 | 数据 | 过期时间 |
|------|------|---------|
| `user:token:*` | 用户登录Token | 24小时（自动续期） |
| `surname_wuxing` | 姓氏五行 | 24小时 |
| `surname_name` | 姓氏名字库 | 24小时 |
| `surname_origin` | 姓氏来历 | 24小时 |
| `wuxing_char` | 五行词库 | 24小时 |
| `popular_char` | 流行字 | 24小时 |

---

## Docker 部署（推荐）

使用 Docker Compose 一键部署全部服务（MySQL + Redis + 应用），无需手动安装 JDK、Node.js、MySQL、Redis。

### 前置条件

服务器上安装 Docker 和 Docker Compose：

```bash
# Ubuntu/Debian
curl -fsSL https://get.docker.com | sh

# CentOS
yum install -y docker
systemctl start docker
systemctl enable docker

# 验证安装
docker --version
docker compose version
```

### 首次部署

```bash
# 1. 拉取代码
git clone https://github.com/AmazingYHT/baby-boss.git
cd baby-boss

# 2. （可选）创建自定义配置
# 不创建则使用默认配置（密码158518，端口8091）
# 如需修改，创建 .env 文件：
cat > .env << 'EOF'
MYSQL_PASSWORD=your_password
OPENAI_API_KEY=your_api_key
EOF

# 3. 一键构建并启动（首次会自动初始化数据库）
docker compose up -d --build

# 4. 查看日志确认启动成功
docker compose logs -f app
```

启动完成后访问：**http://服务器IP:8091**

### 后续更新

```bash
cd baby-boss
git pull
docker compose up -d --build
```

### 查看状态与日志

```bash
# 查看服务状态
docker compose ps

# 查看应用日志
docker compose logs -f app

# 查看所有服务日志
docker compose logs -f
```

启动完成后访问：**http://localhost:8091**（服务器部署则访问 **http://服务器IP:8091**）

### 服务说明

| 服务 | 容器名 | 端口 | 说明 |
|------|--------|------|------|
| MySQL | babyboss-mysql | 3306 | 数据库，自动初始化表结构和数据 |
| Redis | babyboss-redis | 6379 | 缓存 + Token 管理 |
| App | babyboss-app | 8091 | Spring Boot 应用（含前端） |

### 自定义配置

复制 `.env.example` 为 `.env`，修改配置值：

```bash
cp .env.example .env
```

### 部署场景

一个 `docker-compose.yml` 文件适配所有场景，通过 `--profile` 参数控制：

#### 场景一：全新部署（MySQL + Redis + App）

```bash
cp .env.example .env
# 按需修改 .env 中的密码、API Key 等
docker compose up -d --build
```

#### 场景二：已有 MySQL，只启动 Redis + App

```bash
cp .env.example .env
# 修改 .env 中的 MYSQL_HOST 为外部 MySQL 地址
# 例如: MYSQL_HOST=192.168.1.100
docker compose --profile external-mysql up -d --build
```

#### 场景三：已有 Redis，只启动 MySQL + App

```bash
cp .env.example .env
# 修改 .env 中的 REDIS_HOST 为外部 Redis 地址
# 例如: REDIS_HOST=192.168.1.100
docker compose --profile external-redis up -d --build
```

#### 场景四：已有 MySQL + Redis，只启动 App

```bash
cp .env.example .env
# 修改 .env 中的 MYSQL_HOST 和 REDIS_HOST 为外部地址
# 例如: MYSQL_HOST=192.168.1.100  REDIS_HOST=192.168.1.100
docker compose --profile external-all up -d --build
```

| 启动命令 | 启动的服务 |
|----------|-----------|
| `docker compose up -d --build` | MySQL + Redis + App |
| `docker compose --profile external-mysql up -d --build` | Redis + App |
| `docker compose --profile external-redis up -d --build` | MySQL + App |
| `docker compose --profile external-all up -d --build` | 仅 App |

### 常用命令

```bash
# 停止所有服务
docker compose down

# 停止并删除数据卷（⚠️ 会清空数据库）
docker compose down -v

# 重启应用（不重新构建）
docker compose restart app

# 重新构建并启动
docker compose up -d --build

# 查看应用日志
docker compose logs -f app

# 进入 MySQL 命令行
docker compose exec mysql mysql -uroot -p158518 baby_boss

# 进入 Redis 命令行
docker compose exec redis redis-cli
```

### 仅构建应用镜像（不启动）

```bash
docker build -t babyboss:latest .
```

运行镜像（需要外部 MySQL 和 Redis）：
```bash
docker run -d \
  -p 8091:8091 \
  -e MYSQL_HOST=your_mysql_host \
  -e MYSQL_PASSWORD=your_password \
  -e REDIS_HOST=your_redis_host \
  --name babyboss \
  babyboss:latest
```

### 数据备份与恢复

```bash
# 备份数据库
docker compose exec mysql mysqldump -uroot -p158518 baby_boss > backup.sql

# 恢复数据库
docker compose exec -T mysql mysql -uroot -p158518 baby_boss < backup.sql
```

> 📖 镜像打包、版本管理、推送到 Docker Hub/阿里云的详细指南请查看 [Docker 打包指南](docs/DOCKER_BUILD_GUIDE.md)

### 使用预构建镜像部署（最快）

如果已有 MySQL 和 Redis，可以直接拉取预构建镜像运行，无需本地构建：

```bash
# 1. 拉取镜像
docker pull amazing981/babyboss:latest

# 2. 配置环境变量
cp .env.example .env
vi .env
# 修改 .env 中的 MYSQL_HOST、MYSQL_PASSWORD、REDIS_HOST、REDIS_PASSWORD、OPENAI_API_KEY 等

# 3. 运行容器（使用 --env-file 读取配置）
docker run -d \
  --name babyboss-app \
  --restart unless-stopped \
  -p 8091:8091 \
  --env-file .env \
  -e SPRING_PROFILES_ACTIVE=prod \
  amazing981/babyboss:latest

# 4. 查看日志
docker logs -f babyboss-app
```

> 也可以不用 `.env` 文件，直接在命令行传参：
> ```bash
> docker run -d \
>   --name babyboss-app \
>   --restart unless-stopped \
>   -p 8091:8091 \
>   -e SPRING_PROFILES_ACTIVE=prod \
>   -e MYSQL_HOST=你的MySQL地址 \
>   -e MYSQL_PORT=3306 \
>   -e MYSQL_DATABASE=baby_boss \
>   -e MYSQL_USERNAME=root \
>   -e MYSQL_PASSWORD=你的MySQL密码 \
>   -e REDIS_HOST=你的Redis地址 \
>   -e REDIS_PORT=6379 \
>   -e REDIS_PASSWORD=你的Redis密码 \
>   -e OPENAI_API_KEY=你的API_Key \
>   amazing981/babyboss:latest
> ```

更新版本：

```bash
docker pull amazing981/babyboss:latest
docker stop babyboss-app && docker rm babyboss-app
# 重新执行上面的 docker run 命令
```

> 更多版本号请查看 [Docker Hub](https://hub.docker.com/r/amazing981/babyboss/tags)

---

## 常见问题

### Q: 前端页面无法访问？
确保前端已构建并复制到 `src/main/resources/static/` 目录。

### Q: 数据库连接失败？
检查 `application-dev.yml` 中的数据库配置，确保 MySQL 服务已启动。

### Q: Redis 连接失败？
确保 Redis 已启动。如暂不使用 Redis，注释掉 `application-dev.yml` 中的 `spring.data.redis` 配置。

### Q: 重启后端后需要重新登录？
已接入 Redis Token 管理，重启后登录态保留 24 小时。如未配置 Redis，则需重新登录。

---

## 开发团队

- Author: yonght

## License

MIT License
