# Baby Naming UI（宝宝取名前端）

基于 Vue 2.x + Element UI 的智能取名系统前端项目。

## 环境要求

| 工具 | 版本要求 |
|------|---------|
| Node.js | 16+（推荐 18 LTS） |
| npm | 8+ |

## 快速开始

### 1. 安装依赖

```bash
npm install
```

> 如果安装后运行报错 `webpack-dev-server 不是内部或外部命令`，执行以下命令清理后重装：
> ```powershell
> # Windows PowerShell
> Remove-Item -Recurse -Force node_modules
> Remove-Item -Force package-lock.json
> npm cache clean --force
> npm install
> ```
>
> 或使用 npx 直接运行：
> ```bash
> npx webpack-dev-server --inline --progress --config build/webpack.dev.conf.js
> ```

### 2. 开发模式

```bash
npm run dev
```

前端开发服务器运行在 http://localhost:8090，自动将 `/api` 请求代理到后端 http://localhost:8091。

**需要先启动后端服务**（端口 8091），否则 API 请求会失败。

### 3. 生产构建

```bash
npm run build
```

构建产物输出到 `dist/` 目录。

### 4. 打包部署到后端

将构建产物复制到后端 Spring Boot 静态资源目录：

```powershell
# Windows PowerShell
Copy-Item dist/index.html ../src/main/resources/templates/index.html -Force
Copy-Item -Recurse dist/static/* ../src/main/resources/static/ -Force
```

```bash
# Linux/Mac
cp dist/index.html ../src/main/resources/templates/index.html
cp -r dist/static/* ../src/main/resources/static/
```

然后启动后端，访问 http://localhost:8091 即可。

## 项目结构

```
baby-naming-ui/
├── build/                    # Webpack 构建配置
│   ├── webpack.base.conf.js  # 基础配置
│   ├── webpack.dev.conf.js   # 开发环境配置
│   └── webpack.prod.conf.js  # 生产环境配置
├── config/
│   ├── index.js              # 项目配置（端口、代理等）
│   ├── dev.env.js            # 开发环境变量
│   └── prod.env.js           # 生产环境变量
├── src/
│   ├── api/                  # API 接口
│   │   ├── api.js            # 接口定义
│   │   └── request.js        # Axios 请求封装（拦截器）
│   ├── router/               # 路由配置
│   │   └── index.js
│   ├── views/                # 页面组件
│   │   ├── Login.vue         # 登录页
│   │   ├── Home.vue          # 首页
│   │   ├── WuxingNaming.vue  # 五行取名
│   │   ├── AiNaming.vue      # AI取名
│   │   ├── SurnameNaming.vue # 姓氏取名
│   │   ├── PopularNaming.vue # 流行字库
│   │   ├── Records.vue       # 取名记录列表
│   │   └── SessionDetail.vue # 记录详情
│   ├── App.vue               # 根组件（底部导航栏）
│   └── main.js               # 入口文件
├── index.html                # HTML 模板
├── package.json              # 依赖配置
└── .env.development          # 开发环境API地址
```

## 功能页面

| 页面 | 路由 | 说明 |
|------|------|------|
| 登录 | `/login` | 用户名登录，自动注册 |
| 首页 | `/home` | 功能入口导航 |
| 五行取名 | `/wuxing` | 八字五行分析取名 |
| AI取名 | `/ai` | 大模型智能取名 |
| 姓氏取名 | `/surname` | 基于姓氏名字库匹配 |
| 流行字库 | `/popular` | 流行用字推荐 |
| 取名记录 | `/records` | 历史记录列表 |
| 记录详情 | `/session/:id` | 某次取名全部结果 |

## 技术栈

- **Vue 2.5.2** - 前端框架
- **Element UI 2.15.8** - UI 组件库
- **Vue Router 3.0.1** - 路由管理
- **Axios** - HTTP 请求
- **Webpack 3.6.0** - 构建工具

## 其他命令

```bash
# 生产构建并查看包分析报告
npm run build --report

# 运行单元测试
npm run unit

# 运行端到端测试
npm run e2e
```
