# 四川高考志愿填报指导系统 (v2)

本科毕业设计重构重写版。原系统为 Spring Boot + Vue 2 旧栈，本版本**彻底重写**为现代技术栈，功能对等，UI 遵循 Apple 人机界面指南（HIG）风格。

> 数据说明：已导入**四川本科院校真实数据**（18 所院校、41 个专业组、2025 一分一段表），
> 专业组与选科要求为真实结构；分数/位次为公开数据整理，供参考演示，填报请以省考试院为准。

## 技术栈

| 模块 | 技术 |
| --- | --- |
| 后端 | **Spring Boot 3.3.5**, Java 21, MyBatis-Plus, MySQL, Redis, JWT, Spring Security |
| 前端 | **Vue 3**, Vite, Pinia, Vue Router, Element Plus, Apple HIG 风格 UI |
| RAG 服务 | FastAPI, scikit-learn TF-IDF, 可选 DeepSeek 增强 |
| 工程化 | Maven, npm, git, Docker 兼容 |

## 功能

- **院校查询** `/api/v1/schools`：按名称/省份/层次/985/211 筛选，分页
- **专业查询** `/api/v1/majors`：按名称/门类筛选
- **历年分数线** `/api/v1/scores`：按院校/年份/省份/科类查询
- **冲稳保推荐** `/api/v1/recommendations`：分差规则 `[-30,0)` 冲、`[0,20]` 稳、`>20` 保
- **政策问答** `/api/v1/policy-qa`：TF-IDF 检索 + DeepSeek 增强
- **认证**：注册/登录，JWT + BCrypt

## 快速启动

### 1. 数据库

```bash
mysql -u root -p < database/schema.sql
# 默认密码: 123456（可在 backend application.yml 用 MYSQL_PASSWORD 覆盖）
```

### 2. 后端（JDK 21+）

```bash
cd backend
export JAVA_HOME=/opt/homebrew/opt/openjdk   # 本机 JDK 26
mvn package -DskipTests
MYSQL_PASSWORD=xxx java \
  --add-opens java.base/java.lang=ALL-UNNAMED \
  --add-opens java.base/java.nio=ALL-UNNAMED \
  --add-opens java.base/sun.nio.ch=ALL-UNNAMED \
  --enable-native-access=ALL-UNNAMED \
  -jar target/gaokao-backend-1.0.0.jar
# 服务: http://localhost:5050  Swagger: /swagger-ui.html
```

### 3. 前端

```bash
cd frontend
npm install
npm run dev
# 页面: http://localhost:5173
```

### 4. RAG 服务

```bash
cd rag-service
python3 -m venv .venv && .venv/bin/pip install -r requirements.txt
.venv/bin/uvicorn app.main:app --port 5051
# 设置 DEEPSEEK_API_KEY 启用增强回答，否则纯检索模式
```

## 项目结构

```text
├── backend/          # Spring Boot 3 后端
├── frontend/         # Vue 3 + Apple 风格前端
├── rag-service/      # FastAPI 政策问答
├── database/         # schema.sql
└── docs/             # 文档
```

## 设计说明（Apple HIG）

- 语义色系统（--accent/--success/--danger），支持明暗模式自动适配
- 毛玻璃侧边栏（backdrop-filter blur + 半透明）
- Apple 典型大标题层级、胶囊按钮、柔和圆角
- 无障碍：文本对比度 ≥ 4.5:1，触控目标 ≥ 44px

## git 历史

- `39f42d8` 后端核心模块
- `7d63540` 前端 Vue 3
- `e01849b` RAG 服务
