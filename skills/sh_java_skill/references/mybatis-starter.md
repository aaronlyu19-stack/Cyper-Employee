# MyBatis Starter

MyBatis Starter 是一个用于简化 MyBatis 配置的 Spring Boot Starter，支持单数据源、多数据源、动态数据源以及 Vault 集成。

## 快速开始

### 依赖

在 `pom.xml` 中添加以下依赖：

```xml
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>mybatis-starter</artifactId>
</dependency>
```

## 单数据源配置

### 配置

```properties
caijiajia.db.database.dataSource.url=jdbc:mysql://localhost:3306/test?useUnicode=true&characterEncoding=utf8
caijiajia.db.database.dataSource.username=root
caijiajia.db.database.dataSource.password=123456
```

### 说明

配置的默认值均为当前生产线上的值。即如果没有特殊需求，无需修改默认配置。

基于以上配置，starter 会默认注入：
- DataSource
- 事务 TransactionManager
- Mybatis 相关 Bean，包括 SqlSessionTemplate（beanName 为 sqlSession）
- Mybatis 分页插件

## 单数据源集成 VAULT 配置

### 配置

先提工单申请**应用访问 MySQL 权限（Vault）申请**，申请好了需要向运维确认秘钥路径 path。

如果在本地环境运行需要找运维提供 dev 环境 secretId，roleId 路径配置到应用配置里。

```properties
caijiajia.db.database.dataSource.url=jdbc:mysql://localhost:3306/test?useUnicode=true&characterEncoding=utf8
caijiajia.db.database.dataSource.model=VAULT
caijiajia.db.database.dataSource.vault.proName=demoOne
caijiajia.vault.pros.demoOne.path=database/creds/authplus_devarch   # 从vault获取mysql用户名密码的路径，此路径要向DBA确认

## 以下三项由开发向运维申请vault认证秘钥，由运维设置在容器环境变量上。可以不设置。本地调试需要找运维申请dev密钥，然后配置在application-local.properties中
# caijiajia.vault.secretId=密钥
# caijiajia.vault.roleId=应用名
# caijiajia.vault.url=http://vault.ali-bj-dev01.shuheo.net:80
```

### 属性解释

- `caijiajia.db.database.dataSource.model`: 默认值是 `DEFAULT`。`DEFAULT` 就是按照非 vault-starter 集成方案处理。`VAULT` 就是按照与 vault-starter 集成方案处理。
- `caijiajia.db.database.dataSource.vault.proName`: `demoOne` 此值代表的是 vault-starter 配置中对应的 `caijiajia.vault.pros` 的下一层级具体是哪一个。意义是 mysql 用户名密码为 `caijiajia.vault.pros.<proName>.path` 这个路径下的 mysql 用户名密码。

关于 vault-starter 的含义请参看 vault-starter 的相关教程。

**注意**: 此种配置情况下，`caijiajia.db.database.dataSource.username` 和 `caijiajia.db.database.dataSource.password` 属性是无效的。

## 多数据源配置

### 配置

```properties
caijiajia.db.databases[0].dataSource.url=jdbc:mysql://localhost:3306/test?useUnicode=true&characterEncoding=utf8
caijiajia.db.databases[0].dataSource.username=root
caijiajia.db.databases[0].dataSource.password=123456
caijiajia.db.databases[0].mybatis.basePackage=cn.caijiajia.app.mapper1

caijiajia.db.databases[1].dataSource.url=jdbc:mysql://localhost:3306/test?useUnicode=true&characterEncoding=utf8
caijiajia.db.databases[1].dataSource.username=root
caijiajia.db.databases[1].dataSource.password=123456
caijiajia.db.databases[1].mybatis.basePackage=cn.caijiajia.app.mapper2
```

使用多数据源后，需要将单数据源 `caijiajia.db.database` 前缀的配置删除。注意多数据源的前缀为 `caijiajia.db.databases` 带 s。

### 说明

默认多数据源的 bean name 带有序数后缀，例如：
- dataSource0、transactionManager0、sqlSession0 等

用户可以自定义两种 bean 的 name：dataSource，sqlSession。方法参见后续的参数说明。

## 多数据源集成 VAULT 配置

### mybatis-starter 配置

```properties
caijiajia.db.databases[0].dataSource.url=jdbc:mysql://localhost:3306/test?useUnicode=true&characterEncoding=utf8
caijiajia.db.databases[0].dataSource.model=VAULT
caijiajia.db.databases[0].dataSource.vault.proName=demoOne
caijiajia.db.databases[0].mybatis.basePackage=cn.caijiajia.app.mapper1

caijiajia.db.databases[1].dataSource.url=jdbc:mysql://localhost:3306/test?useUnicode=true&characterEncoding=utf8
caijiajia.db.databases[1].dataSource.model=VAULT
caijiajia.db.databases[1].dataSource.vault.proName=demoTwo
caijiajia.db.databases[1].mybatis.basePackage=cn.caijiajia.app.mapper2
```

### vault-path 配置

```properties
caijiajia.vault.pros.demoOne.path=database/creds/appName_devarch
caijiajia.vault.pros.demoTwo.path=database/creds/appName_devarch
```

关于 vault-starter 的含义参看 vault-starter 的相关教程。

### 属性解释

- `caijiajia.db.databases[0].dataSource.model`: 默认值是 `DEFAULT`。`DEFAULT` 就是按照非 vault-starter 集成方案处理。`VAULT` 就是按照与 vault-starter 集成方案处理。
- `caijiajia.db.databases[0].dataSource.vault.proName=abcdefg`: 此配置会去获取 `caijiajia.vault.pros.abcdefg.path` 下配置的密钥。例子中 abcdefg 可以配置成有任何含义的字符串。

**注意**: 此种配置情况下，`caijiajia.db.databases[0].dataSource.username` 和 `caijiajia.db.databases[0].dataSource.password` 属性是无效的。

## 动态数据源

### 配置

```properties
caijiajia.db.databases[0].dataSource.url=jdbc:mysql://localhost:3306/test?useUnicode=true&characterEncoding=utf8
caijiajia.db.databases[0].dataSource.username=root
caijiajia.db.databases[0].dataSource.password=123456
caijiajia.db.databases[0].routing.routingDataSourceBeanName=routing
caijiajia.db.databases[0].routing.key=aaa
caijiajia.db.databases[0].routing.default=true

caijiajia.db.databases[1].dataSource.url=jdbc:mysql://localhost:3306/test?useUnicode=true&characterEncoding=utf8
caijiajia.db.databases[1].dataSource.username=root
caijiajia.db.databases[1].dataSource.password=123456
caijiajia.db.databases[1].routing.routingDataSourceBeanName=routing
caijiajia.db.databases[1].routing.key=bbb
caijiajia.db.databases[1].routing.default=true

caijiajia.db.routing.beanName=routing
caijiajia.db.routing.policyBeanName=testRoutingDataSourcePolicy
caijiajia.db.routing.mybatis.basePackage=cn.caijiajia..*.mapper
caijiajia.db.routing.log.slowSqlThreshold=5000

# 若是需要有选择的初始化数据源，可加上如下配置
# 不配置则所有动态数据源都初始化
# caijiajia.db.routing.initKeys=aaa,bbb
```

VAULT 配置与多数据源配置一致。

### JAVA

实现 `cn.caijiajia.framework.db.routing.RoutingDataSourcePolicy` 接口，并注入 spring。beanName 配置到 `caijiajia.db.routing.policyBeanName`。

### 说明

目前只支持一个动态数据源。未来会支持任意多个动态数据源。

## 参数说明

前缀：`caijiajia.db`

多数据源：将下表的 `database` 替换为 `databases[X]`

数据库连接池的参数说明参考：https://tomcat.apache.org/tomcat-8.5-doc/jdbc-pool.html#Common_Attributes

### 数据库连接池

配置必须加上 `caijiajia.db` 前缀。

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| database.dataSource.beanName | dataSource的bean name | dataSource或dataSourceX |
| database.dataSource.username | 用户名 | - |
| database.dataSource.password | 密码 | - |
| database.dataSource.url | 数据库连接地址 | - |
| database.dataSource.defaultAutoCommit | - | 默认使用jdbc的值 |
| database.dataSource.defaultReadOnly | - | 默认使用jdbc的值 |
| database.dataSource.defaultTransactionIsolation | - | 2 (read_commit) |
| database.dataSource.driverClassName | - | com.mysql.jdbc.Driver |
| database.dataSource.maxActive | - | 20 |
| database.dataSource.maxIdle | - | 默认等于maxActive |
| database.dataSource.initialSize | - | 10 |
| database.dataSource.minIdle | - | 1 |
| database.dataSource.maxWait | - | 60000 |
| database.dataSource.testOnBorrow | - | false |
| database.dataSource.testOnConnect | - | false |
| database.dataSource.testOnReturn | - | false |
| database.dataSource.testWhileIdle | - | true |
| database.dataSource.timeBetweenEvictionRunsMillis | - | 60000 |
| database.dataSource.minEvictableIdleTimeMillis | - | 90000 |
| database.dataSource.removeAbandoned | - | true |
| database.dataSource.removeAbandonedTimeout | - | 600 |

### 事务

配置必须加上 `caijiajia.db` 前缀。

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| database.transaction.enable | 是否启用TransactionManager | 有配置动态数据源时，默认为false（事务会加在动态数据源上）；没有配置动态数据源时，默认为true |
| database.transaction.beanName | 事务管理器的bean name | transactionManager或transactionManagerX |
| database.transaction.primary | 多数据源时设置 | false |

### Mybatis

配置必须加上 `caijiajia.db` 前缀。

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| database.mybatis.basePackage | mybatis扫描的包路径 | cn.caijiajia..*.mapper |
| database.mybatis.typeAliasesPackage | 实体别名扫描路径 | 多个以逗号分隔 |
| database.mybatis.typeHandlersPackage | typeHandler扫描路径 | 多个以逗号分隔 |
| database.mybatis.sqlSessionBeanName | sqlSessionTemplate的bean name | sqlSession或sqlSessionX |
| database.mybatis.page.supportMethodsArguments | 是否支持通过 Mapper 接口参数来传递分页参数（参数名pageNum, pageSize，目前不支持自定义参数名） | true |
| database.mybatis.dialect | 数据库方言（MySQL 或 PostgreSQL） | MySQL |
| database.mybatis.interceptorBeanNames | 插件名称，逗号分隔 | - |

### Mybatis settings 配置属性

配置必须加上 `caijiajia.db` 前缀。

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| database.mybatis.configuration.safeRowBoundsEnabled | 允许在嵌套语句中使用分页（RowBounds）。如果允许使用则设置为false。 | false |
| database.mybatis.configuration.safeResultHandlerEnabled | 允许在嵌套语句中使用分页（ResultHandler）。如果允许使用则设置为false。 | true |
| database.mybatis.configuration.mapUnderscoreToCamelCase | 是否开启自动驼峰命名规则（camel case）映射，即从经典数据库列名 A_COLUMN 到经典 Java 属性名 aColumn 的类似映射。 | false |
| database.mybatis.configuration.aggressiveLazyLoading | 当开启时，任何方法的调用都会加载该对象的所有属性。否则，每个属性会按需加载（参考lazyLoadTriggerMethods). | false |
| database.mybatis.configuration.lazyLoadingEnabled | 延迟加载的全局开关。当开启时，所有关联对象都会延迟加载。 特定关联关系中可通过设置fetchType属性来覆盖该项的开关状态。 | false |
| database.mybatis.configuration.multipleResultSetsEnabled | 是否允许单一语句返回多结果集（需要兼容驱动）。 | true |
| database.mybatis.configuration.useGeneratedKeys | 允许 JDBC 支持自动生成主键，需要驱动兼容。 如果设置为 true 则这个设置强制使用自动生成主键，尽管一些驱动不能兼容但仍可正常工作（比如 Derby）。 | false |
| database.mybatis.configuration.useColumnLabel | 使用列标签代替列名。不同的驱动在这方面会有不同的表现， 具体可参考相关驱动文档或通过测试这两种不同的模式来观察所用驱动的结果。 | true |
| database.mybatis.configuration.cacheEnabled | 全局地开启或关闭配置文件中的所有映射器已经配置的任何缓存。 | true |
| database.mybatis.configuration.callSettersOnNulls | 指定当结果集中值为 null 的时候是否调用映射对象的 setter（map 对象时为 put）方法，这对于有 Map.keySet() 依赖或 null 值初始化的时候是有用的。注意基本类型（int、boolean等）是不能设置成 null 的。 | false |
| database.mybatis.configuration.useActualParamName | 允许使用方法签名中的名称作为语句参数名称。 为了使用该特性，你的工程必须采用Java 8编译，并且加上-parameters选项。（从3.4.1开始） | true |
| database.mybatis.configuration.returnInstanceForEmptyRow | 当返回行的所有列都是空时，MyBatis默认返回null。 当开启这个设置时，MyBatis会返回一个空实例。 请注意，它也适用于嵌套的结果集 (i.e. collectioin and association)。（从3.4.2开始） | false |

### 日志

配置必须加上 `caijiajia.db` 前缀。

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| database.log.slowSqlOn | 是否打印慢sql日志 | true |
| database.log.slowSqlThreshold | 慢Sql的阈值，单位毫秒 | 5000 |
| database.log.logSql | 是否打印sql日志 | false |

### 动态数据源

配置必须加上 `caijiajia.db` 前缀。

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| routing.beanName | 动态数据源的dataSource bean 名字（必填） | - |
| routing.policyBeanName | 动态数据源路由策略的 bean 名字（必填） | - |
| routing.mybatis.basePackage | mybatis扫描的包路径 | cn.caijiajia..*.mapper |
| routing.mybatis.typeAliasesPackage | 实体别名扫描路径 | 多个以逗号分隔 |
| routing.mybatis.sqlSessionBeanName | sqlSessionTemplate的bean name | routeSqlSessionTemplate |
| routing.mybatis.page.supportMethodsArguments | 是否支持通过 Mapper 接口参数来传递分页参数（参数名pageNum, pageSize，目前不支持自定义参数名） | true |
| routing.log.slowSqlOn | 是否打印慢sql日志 | true |
| routing.log.slowSqlThreshold | 慢Sql的阈值，单位毫秒 | 5000 |
| routing.lenientFallback | 参考org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource | true |
| routing.transaction.enable | - | true |
| routing.transaction.beanName | 事务管理器的bean name | transactionManager |
| databases[X].routing.routingDataSourceBeanName | 等于 routing.beanName（必填，未将来支持多个动态数据源） | - |
| databases[X].routing.key | routing 的 key（必填） | - |
| databases[X].routing.default | 是否是默认数据源 | false |
