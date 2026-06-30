# 博物馆文物数字化管理系统

> Museum Artifact Digital Management System

前后端分离的博物馆馆藏文物全生命周期管理平台，基于 **Oracle 11g + Spring Boot + Vue3** 构建。

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 数据库 | Oracle 11g XE（表空间、序列、触发器、存储过程、视图） |
| 后端 | Spring Boot 3.4 + MyBatis-Plus 3.5 + Spring Security + JWT |
| 前端 | Vue3 + Vite + Element Plus + ECharts + Pinia + Axios |
| 开发工具 | VS Code、SQL Developer、Maven、Node.js |

---

## 功能模块

- **朝代字典管理**：21 个中国历史朝代（夏→民国），支持筛选
- **展厅状态管理**：多楼层展厅维护，编号根据楼层自动生成
- **文物全信息管理**：文物档案 CRUD，多条件高级搜索，类别自定义
- **借展流转台账**：借出/内部转移登记，逾期/即将到期高亮，一键归还
- **可视化数据看板**：ECharts 饼图 + 柱状图，展厅在展文物统计
- **角色权限控制**：管理员（全权限）/ 普通用户（只读），三层权限隔离

---

## 项目结构

```
museum/
│
├── museum_database_full.sql      # 数据库完整创建脚本（一键部署）
├── museum-backend/               # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/museum/
│       ├── config/               # Security + JWT + CORS 配置
│       ├── controller/           # REST API 控制器
│       ├── service/              # 业务逻辑 + 存储过程调用
│       ├── mapper/               # MyBatis-Plus 数据访问
│       ├── entity/               # 实体类
│       ├── dto/                  # 数据传输对象
│       └── util/                 # JWT 工具类
│
├── museum-frontend/              # Vue3 前端
│   ├── src/
│   │   ├── views/                # 页面组件
│   │   │   ├── Login.vue
│   │   │   ├── admin/            # 管理员工作台
│   │   │   └── reader/           # 普通用户工作台
│   │   ├── layouts/              # 布局组件
│   │   ├── router/               # 路由 + 权限守卫
│   │   ├── stores/               # Pinia 状态管理
│   │   └── utils/                # Axios 请求封装
│   ├── package.json
│   └── vite.config.js
│
├── .gitignore
└── README.md
```

---

## 环境要求

| 软件 | 版本 | 说明 |
|------|------|------|
| Oracle | 11g XE | 数据库服务 |
| JDK | 21+ | 后端运行环境 |
| Maven | 3.9+ | 后端构建工具 |
| Node.js | 20+ | 前端运行环境 |
| npm | 10+ | 前端包管理 |

---

## 快速启动

### 1. 部署数据库

用 SYSTEM 用户登录 SQL Developer，全选执行 `museum_database_full.sql`：

- 创建表空间 `museum_space`
- 创建用户 `museum_admin`（DBA）/ `reader`（只读）
- 创建 5 张核心表 + 5 个触发器 + 1 个视图 + 1 个存储过程
- 插入种子数据（21 朝代 + 5 工作人员 + 3 展厅 + 5 件文物）

### 2. 启动后端

```bash
cd museum-backend
mvn clean package -DskipTests
java -jar target/museum-backend-1.0.0.jar
```

后端运行在 `http://localhost:8088`

### 3. 启动前端

```bash
cd museum-frontend
npm install
npm run dev
```

前端运行在 `http://localhost:5173`

### 4. 登录测试

| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | admin1 | 123456 |
| 普通用户 | reader1 | 123456 |

---

## 数据库设计

### 核心数据表

| 表名 | 说明 | 关键字段 |
|------|------|----------|
| 朝代字典 | 历史朝代基础数据 | 朝代编号(PK)、朝代名称(UK)、起始年份、结束年份 |
| 工作人员 | 系统用户 | 员工工号(PK)、登录账号(UK)、角色 |
| 展厅 | 博物馆展厅信息 | 展厅编号(PK)、所在楼层、负责人工号(FK)、专属朝代(FK) |
| 文物 | 馆藏文物全信息 | 文物编号(PK)、所属朝代(FK)、所在展厅(FK)、当前状态 |
| 借展与流转记录 | 文物流转台账 | 记录流水号(PK)、文物编号(FK)、操作员工号(FK)、流转状态 |

### 核心数据库对象

| 对象 | 名称 | 功能 |
|------|------|------|
| 视图 | VW_MUSEUM_DASHBOARD | 展厅在展文物统计，供仪表盘使用 |
| 存储过程 | SP_BORROW_ARTIFACT | 借展流转事务（插入记录 + 更新状态 + 回滚保护） |
| 触发器 | TRG_RETURN_ARTIFACT | 归还时自动恢复文物状态为"正常" |
| 触发器 | TRG_文物编号_BI | 文物编号自增（ART-00X 格式） |
| 触发器 | TRG_展厅编号_BI | 展厅编号自增（H[楼层][序号] 格式） |

---

## API 接口

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| POST | /api/auth/login | 公开 | 用户登录，返回 JWT Token |
| GET | /api/dashboard | 认证 | 仪表盘综合数据 |
| GET | /api/artifacts | 认证 | 多条件分页查询文物 |
| POST | /api/artifacts | 管理员 | 新增文物 |
| PUT | /api/artifacts/{id} | 管理员 | 更新文物 |
| DELETE | /api/artifacts/{id} | 管理员 | 逻辑删除文物 |
| GET | /api/halls | 认证 | 展厅列表 |
| POST | /api/borrow | 管理员 | 办理借展流转（调用存储过程） |
| PUT | /api/borrow/return/{id} | 管理员 | 一键归还 |
| GET | /api/dynasties | 认证 | 朝代下拉列表 |

---

## 权限控制（三层）

| 层级 | 实现方式 |
|------|----------|
| 数据库层 | reader 用户仅授予 SELECT 权限 |
| 后端层 | Spring Security + JWT 角色拦截（reader 拒绝 POST/PUT/DELETE） |
| 前端层 | 路由守卫 + v-if 隐藏操作按钮 |

---

## 开发者

| 学号 | 姓名 |
|------|------|
| 23101120 | 张天童 |
| 23101203 | 苟佳豪 |
| 23101101 | 边巴顿珠 |

---

> 本项目使用 **Claude Code + DeepSeek-v4-pro** 辅助开发，仅供参考学习。
