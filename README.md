# 大事件 - 博客内容管理系统

基于 Spring Boot 3 + Vue 3 开发的个人博客/文章管理系统，支持用户注册登录、文章分类管理、文章发布管理、个人信息与头像维护等功能。

## 技术栈

### 后端

- **Java 17**
- **Spring Boot 3.1.3**
- **Spring Web** — REST 接口
- **Spring Validation**（Hibernate Validator）— 参数校验，并包含自定义注解 `@State`
- **MyBatis**（`mybatis-spring-boot-starter` 3.0.0）— 持久层框架
- **PageHelper**（`pagehelper-spring-boot-starter` 1.4.6）— 分页插件
- **MySQL**（`mysql-connector-j`）— 数据库驱动
- **Spring Data Redis** — 存储登录 token，用于登录状态校验与注销
- **java-jwt**（Auth0，4.4.0）— JWT 生成与解析
- **阿里云 OSS SDK**（`aliyun-sdk-oss` 3.15.1）— 已引入依赖，当前未启用，文件上传实际走本地磁盘存储
- **Lombok** — 简化实体类代码

### 前端

- **Vue 3**（3.5.x）
- **Vite** — 构建工具
- **Vue Router 4** — 路由管理，含登录态前置守卫
- **Pinia** + **pinia-persistedstate-plugin** — 状态管理与持久化（token、用户信息）
- **Element Plus** — UI 组件库
- **Axios** — HTTP 请求封装
- **Quill** / **@vueup/vue-quill** — 富文本编辑器，用于文章内容编辑
- **Sass** — 样式预处理

## 功能模块

### 用户模块

- 注册 / 登录（密码 MD5 加密，登录成功生成 JWT 并写入 Redis）
- 获取当前登录用户信息
- 编辑基本资料
- 更换头像
- 修改密码（修改后强制重新登录）

### 文章分类模块

- 分类的新增、查询（列表/详情）、修改、删除

### 文章管理模块

- 文章的新增、修改、删除
- 分页查询文章列表，支持按分类、发布状态筛选
- 查看文章详情（仅限当前登录用户本人的文章）
- 文章状态（已发布 / 草稿）通过自定义校验注解 `@State` 控制取值范围

### 文件上传模块

- 图片上传至后端本地 `uploads/` 目录（文件名加 UUID 前缀防重名），返回可访问 URL

### 登录鉴权

- 拦截器统一校验请求头中的 JWT，并与 Redis 中的 token 比对，排除登录 / 注册 / 静态资源等公开路径
- 全局异常处理，统一返回 `Result` 结构（`code` / `message` / `data`）

## 项目结构

### 后端（`src/main/java/com/gaoshang/big_plan_11_17`）

```
anno/          自定义注解（如 @State）
config/        拦截器注册、静态资源映射配置
controller/    REST 接口层（User / Category / Article / FileUpload / Index）
exception/     全局异常处理
interceptors/  JWT 登录拦截器
mapper/        MyBatis Mapper 接口
pojo/          实体类 / 统一响应结果 / 分页结果
service/       业务逻辑接口与实现
utils/         JWT、MD5、ThreadLocal、阿里云 OSS 工具类
validation/    自定义校验器实现
```

### 前端（`big_plan_front/src`）

```
components/    通用组件、接口封装（api/）、请求与会话工具（utils/）
router/        路由配置
stores/        Pinia 状态管理（token、用户信息）
views/         页面组件
  ├─ article/  文章分类管理、文章管理
  └─ user/     个人信息、更换头像、重置密码
```

## 运行方式

### 后端

1. 修改 `src/main/resources/application.yml` 中的数据库和 Redis 连接信息
2. 启动 `BigPlan1117Application`，默认端口 `8084`

### 前端

```bash
cd big_plan_front
npm install
npm run dev
```
