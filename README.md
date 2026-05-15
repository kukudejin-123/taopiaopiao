# 淘票票 — H5 仿购票小程序

仿淘票票的 H5 端电影购票小程序，基于 Spring Boot + Thymeleaf + MyBatis 构建。

## 技术栈

| 层面 | 技术 |
|------|------|
| 框架 | Spring Boot 4.0.3 |
| 模板 | Thymeleaf |
| ORM | MyBatis 4.0.1（纯注解） |
| 数据库 | MySQL 8.0 |
| 前端 | 内联 HTML/CSS/JS + CDN（Font Awesome） |
| Java | 17 |
| 构建 | Maven |

## 功能模块

| 功能 | 路径 | 说明 |
|------|------|------|
| 首页 | `/` | 热映电影、即将上映、搜索 |
| 搜索 | `/search?keyword=` | 搜索电影和影院 |
| 电影详情 | `/movie/{id}` | 影片信息 + 按影院分组的排片场次 |
| 影院列表 | `/cinemas` | 所有影院 |
| 影院详情 | `/cinema/{id}` | 影院信息 + 按电影分组的排片场次 |
| 选座 | `/schedule/{id}/seats` | 影厅座位图、已售标记、最多选4座 |
| 确认订单 | `/order/confirm` | 订单详情确认 |
| 支付成功 | `/order/success` | 支付结果展示 |
| 我的订单 | `/orders` | 按登录用户查询历史订单 |
| 登录 | `/login` | 手机号 + 验证码(1234) 模拟登录 |

## 购票流程

```
登录 → 首页 → 搜索/浏览电影 → 电影详情 → 选影院场次
    → 选座 → 确认订单 → 支付成功 → 查看订单
```

## 数据库

数据库名：`javaee_movies`（MySQL，端口 3306）

| 表名 | 说明 |
|------|------|
| `user_info` | 用户信息 |
| `movie_info` | 电影信息 |
| `cinema_info` | 影院信息 |
| `hall_info` | 影厅信息 |
| `movie_schedule` | 排片表 |
| `seat_info` | 座位信息 |
| `order_info` | 订单信息 |
| `order_seat` | 订单-座位关联 |

## 快速启动

### 环境要求

- JDK 17+
- MySQL 8.0+
- Maven 3.6+

### 数据库准备

确保本地 MySQL 已创建 `javaee_movies` 数据库并导入数据。

### 启动项目

```bash
cd Taopiaopiao
mvn spring-boot:run
```

浏览器访问 `http://localhost:8081/`

> 端口 8081，可在 `application.properties` 中修改。

### 登录

验证码固定为 `1234`（演示环境）。

## 项目结构

```
Taopiaopiao/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/taopiaopiao/
    │   ├── TaopiaopiaoApplication.java
    │   ├── Config/
    │   │   ├── LoginInterceptor.java      # 登录拦截器
    │   │   └── WebConfig.java             # MVC 配置
    │   ├── Controller/
    │   │   ├── HomeController.java        # 首页/搜索/影院/登录
    │   │   └── OrderController.java       # 选座/下单/订单查询
    │   ├── Entity/                        # 实体类 (8个)
    │   ├── Mapper/                        # MyBatis 接口 (8个)
    │   └── Service/                       # 业务层 (6个)
    └── resources/
        ├── application.properties
        └── templates/                     # Thymeleaf 模板 (8个)
            ├── home.html
            ├── login.html
            ├── search_result.html
            ├── movie_detail.html
            ├── cinema_list.html
            ├── cinema_detail.html
            ├── seat_selection.html
            ├── order_confirm.html
            ├── order_success.html
            └── order_list.html
```
