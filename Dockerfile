# ============================================
# 阶段1：构建前端
# ============================================
FROM node:18-alpine AS frontend-build

WORKDIR /app/frontend
COPY baby-naming-ui/package.json baby-naming-ui/package-lock.json* ./
RUN npm install --registry=https://registry.npmmirror.com
COPY baby-naming-ui/ ./
RUN npm run build

# ============================================
# 阶段2：构建后端
# ============================================
FROM maven:3.9-eclipse-temurin-21 AS backend-build

WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src/main/resources/db/ src/main/resources/db/
COPY src/main/java/ ./src/main/java/
COPY src/main/resources/ ./src/main/resources/

# 复制前端构建产物
COPY --from=frontend-build /app/frontend/dist/index.html src/main/resources/templates/index.html
COPY --from=frontend-build /app/frontend/dist/static/ src/main/resources/static/

RUN mvn clean package -DskipTests -B
RUN mv target/babyBoss-0.0.1-SNAPSHOT.jar target/app.jar

# ============================================
# 阶段3：运行
# ============================================
FROM eclipse-temurin:21-jre

LABEL maintainer="yonght"
LABEL description="BabyBoss 智能取名系统"

WORKDIR /app

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

COPY --from=backend-build /app/target/app.jar app.jar

EXPOSE 8091

ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar --spring.profiles.active=${SPRING_PROFILES_ACTIVE:-prod}"]
