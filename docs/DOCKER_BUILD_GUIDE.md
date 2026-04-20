# BabyBoss Docker 镜像打包与推送指南

## 一、构建镜像

```bash
cd baby-boss

# 方式一：通过 docker compose 构建（推荐）
docker compose --profile external-all build app

# 方式二：直接构建
docker build -t babyboss-app:latest .
```

---

## 二、推送到 Docker Hub

### 1. 登录 Docker Hub

```bash
# 使用用户名 + Personal Access Token 登录
# Token 生成：https://app.docker.com/settings → Personal access tokens → Generate new token
docker login -u 你的用户名
```

> 国内服务器访问 Docker Hub 可能超时，可配置代理或使用阿里云镜像仓库。

### 2. 打 Tag 并推送

```bash
# 打 tag（命名空间必须与 Docker Hub 用户名一致）
docker tag babyboss-app:latest 你的用户名/babyboss:1.0.0
docker tag babyboss-app:latest 你的用户名/babyboss:latest

# 推送
docker push 你的用户名/babyboss:1.0.0
docker push 你的用户名/babyboss:latest
```

### 3. 其他服务器拉取

```bash
# 拉取最新版
docker pull 你的用户名/babyboss:latest

# 拉取指定版本
docker pull 你的用户名/babyboss:1.0.0
```

---

## 三、版本管理规范

采用语义化版本号（Semantic Versioning）：

| 版本号 | 含义 | 示例 |
|--------|------|------|
| `主版本.次版本.修订号` | 语义化版本 | `1.0.0` |
| 修订号 +1 | 修复 bug | `1.0.0` → `1.0.1` |
| 次版本 +1 | 新增功能 | `1.0.1` → `1.1.0` |
| 主版本 +1 | 重大更新 | `1.1.0` → `2.0.0` |

每次推送建议同时打两个 tag：
- **版本号 tag**（如 `1.0.1`）：用于回滚和指定版本部署
- **latest tag**：始终指向最新版本

---

## 四、版本更新完整流程

```bash
# 1. 拉取最新代码
cd baby-boss
git pull

# 2. 重新构建
docker compose --profile external-all up -d --build

# 3. 打新版本 tag
docker tag babyboss-app:latest 你的用户名/babyboss:1.0.1
docker tag babyboss-app:latest 你的用户名/babyboss:latest

# 4. 推送
docker push 你的用户名/babyboss:1.0.1
docker push 你的用户名/babyboss:latest
```

---

## 五、使用阿里云镜像仓库（国内推荐）

如果 Docker Hub 访问超时，使用阿里云容器镜像服务：

### 1. 准备工作

1. 打开 https://cr.console.aliyun.com
2. 创建命名空间（如 `amazing981`）
3. 创建镜像仓库（如 `babyboss`）

### 2. 登录与推送

```bash
# 登录阿里云
docker login --username=你的阿里云账号 registry.cn-hangzhou.aliyuncs.com

# 打 tag
docker tag babyboss-app:latest registry.cn-hangzhou.aliyuncs.com/你的命名空间/babyboss:1.0.0

# 推送
docker push registry.cn-hangzhou.aliyuncs.com/你的命名空间/babyboss:1.0.0
```

### 3. 其他服务器拉取

```bash
docker pull registry.cn-hangzhou.aliyuncs.com/你的命名空间/babyboss:latest
```

---

## 六、常见问题

### Q: docker login 报 `unauthorized: incorrect username or password`？

- 确保使用 **Personal Access Token** 而不是密码
- 确保镜像 tag 的命名空间与 Docker Hub 用户名一致

### Q: push 报 `denied: requested access to the resource is denied`？

- 镜像 tag 的命名空间必须与登录用户名一致
- 例如登录用户名是 `amazing981`，tag 必须是 `amazing981/babyboss:xxx`

### Q: 推送超时 `i/o timeout`？

- 国内服务器访问 Docker Hub 受限，使用阿里云镜像仓库替代
- 或配置 HTTP 代理：

```bash
sudo mkdir -p /etc/systemd/system/docker.service.d
sudo tee /etc/systemd/system/docker.service.d/proxy.conf << 'EOF'
[Service]
Environment="HTTP_PROXY=http://代理地址:端口"
Environment="HTTPS_PROXY=http://代理地址:端口"
EOF
sudo systemctl daemon-reload
sudo systemctl restart docker
```

### Q: 构建时拉取基础镜像超时？

- 配置 Docker 镜像加速器 `/etc/docker/daemon.json`：

```json
{
  "registry-mirrors": ["https://你的ID.mirror.aliyuncs.com"]
}
```

- 加速器地址从阿里云控制台获取：容器镜像服务 → 镜像工具 → 镜像加速器
