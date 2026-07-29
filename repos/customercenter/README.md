## Project Name

客户中心

[客户中心设计文档地址](http://wiki.caijj.net/pages/viewpage.action?pageId=271563886)

用户中心：用户注册登录时的信息及用户操作记录的信息

客户中心：实名（有源通过）后用户的信息会变为客户信息

模块（modular）说明：

-   customercenter-bootstrap: 项目启动包
-   customercenter-api：多主体项目启动包
-   customercenter： 客户模块
    -   customer： 客户模块
    -   card：银行卡模块
-   customercenter-operation：运营管理模块
-   customercenter-base：基础模块(公共 util 和 openapi 服务)
-   customercenter-migration：数据迁移模块

### 特别注意：禁止将生产客户的数据用在测试环境

## Quick Start

### 编译项目

使用以下 Maven 命令编译整个项目：

```bash
# 编译项目（跳过测试）
mvn clean compile -P arch-v2,nexus,jdk17,sit,sit-sub -DskipTests

# 打包项目（跳过测试）
mvn clean package -P arch-v2,nexus,jdk17,sit,sit-sub -DskipTests

# 编译项目（包含测试）
mvn clean compile -P arch-v2,nexus,jdk17,sit,sit-sub

# 打包项目（包含测试）
mvn clean package -P arch-v2,nexus,jdk17,sit,sit-sub
```

**注意**：必须使用指定的 Maven profiles：arch-v2、nexus、jdk17、sit、sit-sub

### 运行单元测试

使用以下 Maven 命令运行单元测试：

```bash
# 运行所有单元测试
mvn clean test -P arch-v2,nexus,jdk17,sit,sit-sub

# 运行指定模块的单元测试（例如customercenter-base模块）
mvn clean test -P arch-v2,nexus,jdk17,sit,sit-sub -pl customercenter-base

# 运行指定测试类
mvn clean test -P arch-v2,nexus,jdk17,sit,sit-sub -Dtest=YourTestClassName

# 运行指定测试方法
mvn clean test -P arch-v2,nexus,jdk17,sit,sit-sub -Dtest=YourTestClassName#testMethodName

# 跳过编译直接运行测试（如果代码已经编译过）
mvn surefire:test -P arch-v2,nexus,jdk17,sit,sit-sub
```

**单测规范**：

-   单测必须继承 `BaseMockTest` 类
-   使用 Mockito 工具进行 mock
-   Mock 数据放在 `resources/mockData` 目录下
-   单测要覆盖类的所有方法，包括异常情况

### 运行项目

1 . add -Dspring.profiles.active=local as boot param

2 . run it

3 . 有的 idea 版本只需要在 active profiles 项添加"local"即可

4 . 本地调试勾选的 profiles: arch-v2、sit、sit-sub、jdk17

## 开发说明及相关规范

1 . 返回值处理工具：ResponseUtil，统一封装返回值，支持 List<T>的范型结构

2 . 本地测试使用 Apifox 统一管理接口用例

3 . Http 请求 Dto 需要继承 AbstractBaseReq，统一封装公共请求参数

4 . 客户中心开发数据结构应尽量简单无冗余，避免过度设计和封装，任何异常抛出都必须明确知道原因，禁止将不明确的错误传递给上游系统

5 . 不允许在 Service 层直接使用 mapper，而应该使用 repository 来操作数据访问

6 . 测试类需要继承 BaseMockTest，已经统一封装了常用的 mock 方法，mock 数据必须使用 json 文件统一管理，禁止在测试类定义魔法 mock

7 . 复杂业务逻辑需要有规范的注释

## 常用组件说明

springboot 应用必备的组件全家桶，含 mvc-starter、feign-starter、registryplus-starter、sysconfig-starter、vault-starter、traceplus-starter 等公共组件

```
        <dependency>
            <groupId>cn.caijiajia</groupId>
            <artifactId>springboot-service-dependencies</artifactId>
            <type>pom</type>
        </dependency>
```

### 消息中间件

-   rabbitmq-starter
-   kafka-starter
