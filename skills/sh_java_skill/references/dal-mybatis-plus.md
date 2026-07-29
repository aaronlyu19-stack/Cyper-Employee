# DAL JDBC MyBatis Plus - 通用 DAO 使用指南

## 什么是通用 DAO

通用 DAO 旨在让用户写最少代码的情况下，完成大部分常规的 CRUD 操作。但通用 DAO 的初衷并不是覆盖所有使用场景，而是帮助用户完成绝大部分场景的操作，一些特殊的场景仍需要用户自定义 Mapper、SQL 等。

### 核心特性

- **零 SQL 开发**：大部分 CRUD 操作无需编写 SQL
- **类型安全**：支持 Lambda 表达式，编译期类型检查
- **链式调用**：流畅的 API 设计，提高代码可读性
- **条件构造器**：强大的 Condition 支持复杂查询条件
- **JPA 兼容**：支持 JPA 标准注解

---

## 快速开始

### 1. 创建 Mapper 接口

使用自定义接口继承 `BaseMapper<T>` 泛型接口：

```java
package cn.caijiajia.dal.jdbc.mybatis.starter.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.dal.jdbc.mybatis.starter.domain.Project;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProjectMapper extends BaseMapper<Project> {
    // 无需编写任何方法，继承 BaseMapper 即可获得所有 CRUD 方法
}
```

### 2. 定义实体类

泛型参数 `<T>` 使用用户自己的实体，实体定义可参考下述"实体示例"。

### 3. 注入使用

```java
@Autowired
private ProjectMapper projectMapper;

// 查询所有
List<Project> list = projectMapper.findAll();

// 根据主键查询
Project project = projectMapper.findByPrimaryKey(1);

// 保存
projectMapper.save(project);
```

---

## 实体定义

### 支持的 JPA 注解

通用 DAO 支持 JPA 规范定义的标准注解：

- `@Table` - 指定表名
- `@Entity` - 标识实体类
- `@Column` - 指定列名
- `@Id` - 标识主键字段

### 命名转换规则

如果不打标签，框架会根据 **camelCase to underscore** 规则隐式推断表名、字段名等。

**必要字段如主键等，必须显式打上 `@Id` 标签。**

### 实体示例

```java
import lombok.Data;
import lombok.Builder;
import javax.persistence.*;
import java.sql.Timestamp;

@Data
@Builder
@Table(name = "project")
public class Project {

    @Id
    @Column(name = "id")
    private Integer id;

    // 未指定 @Column，自动推断列名为 name
    private String name;

    private String type;

    // 自动推断列名为 group_code
    private String groupCode;

    private Timestamp createdAt;

    private Timestamp updatedAt;

    private String createdBy;

    private String updatedBy;
}
```

---

## 支持的注解

### @Id

标识实体的主键字段，必须显式标注。

```java
@Id
@Column(name = "id")
private Long id;
```

### @Table

指定实体对应的数据库表名。

```java
@Table(name = "project")
public class Project {
    // ...
}
```

### @Column

指定字段对应的数据库列名。

```java
@Column(name = "user_name")
private String userName;
```

### @Ignore

标识该字段不参与数据库映射，查询、插入、更新时都会忽略该字段。

```java
import cn.caijiajia.dal.jdbc.mybatis.plus.annotation.Ignore;

@Ignore
private String transientField;
```

### @DeleteBy

用于方法级别，指定逻辑删除时需要更新的字段。

```java
import cn.caijiajia.dal.jdbc.mybatis.plus.annotation.DeleteBy;

@DeleteBy(updateByColumn = "updated_by")
int deleteByPrimaryKey(Long id);
```

---

## 查询 API

### 1. 查询所有记录

```java
@Test
public void testFindAll() {
    List<Project> list = entityMapper.findAll();
    Assert.assertTrue(list.size() > 0);
}
```

### 2. 根据条件查询

```java
@Test
public void testFindAllByCondition() {
    Condition<Project> condition = new Condition<>(Project.class);
    condition.and().andEqual(Project::getId, 1100);

    List<Project> list = entityMapper.findAllByCondition(condition);
    Assert.assertTrue(list.size() > 0);
}
```

### 3. 统计记录数

```java
@Test
public void testCount() {
    long count = entityMapper.count();
    Assert.assertTrue(count > 0);
}

@Test
public void testCountByCondition() {
    Condition<Project> condition = new Condition<>(Project.class);
    condition.and().andEqual(Project::getId, 1100);

    long count = entityMapper.countByCondition(condition);
    Assert.assertTrue(count > 0);
}
```

### 4. 根据主键查询

```java
@Test
public void testFindByPrimaryKey() {
    Long id = 100L;
    Project result = entityMapper.findByPrimaryKey(id);
    Assert.assertNotNull(result);
}
```

### 5. 查询单条记录

**findOne** - 使用 LIMIT 1，返回第一条记录：

```java
@Test
public void testFindOneByCondition() {
    Condition<Project> condition = new Condition<>(Project.class);
    condition.and().andEqual(Project::getName, "test");

    Project result = entityMapper.findOne(condition);
    Assert.assertNotNull(result);
}
```

**findSingle** - 确保只有一条记录，如果有多条会抛出异常：

```java
@Test
public void testFindSingleByCondition() {
    Condition<Project> condition = new Condition<>(Project.class);
    condition.and().andEqual(Project::getId, 1100);

    Project result = entityMapper.findSingle(condition);
    Assert.assertNotNull(result);
}
```

### 6. 查询指定列

```java
@Test
public void testFindColumnByCondition() {
    Condition<ConfigGroup> condition = new Condition<>(ConfigGroup.class);
    condition.and().andEqual(ConfigGroup::getContext, "application");

    Hints<ConfigGroup> hints = new Hints<>();
    hints.appendSelectPropertyNames(ConfigGroup::getId, ConfigGroup::getName);

    List<ConfigGroup> list = baseMapper.findColumnByCondition(condition, hints);
    Assert.assertTrue(list.size() > 0);
}
```

---

## Condition 条件构造器

### 基本用法

`Condition<T>` 是一个强大的条件构造器，支持链式调用和嵌套条件。

```java
Condition<Project> condition = new Condition<>(Project.class);
```

### 链式调用

```java
Condition<Project> condition = new Condition<>(Project.class);
condition.and()
    .andEqual(Project::getName, "test")
    .andGreaterThan(Project::getId, 100);
```

### 嵌套条件 (AND/OR)

```java
Condition<Project> condition = new Condition<>(Project.class);

// 添加 AND 条件组
condition.and()
    .andEqual(Project::getName, "test")
    .andGreaterThan(Project::getId, 100);

// 添加 OR 条件组
condition.or()
    .andEqual(Project::getId, 100);

// 生成的 SQL: WHERE (name = 'test' AND id > 100) OR (id = 100)
```

### 支持的条件方法

#### 使用字符串属性名

| 方法 | 连接符 | 操作符 | 表达式示例 |
|------|--------|--------|------------|
| `andIsNull(String property)` | AND | IS NULL | `AND name IS NULL` |
| `orIsNull(String property)` | OR | IS NULL | `OR name IS NULL` |
| `andIsNotNull(String property)` | AND | IS NOT NULL | `AND name IS NOT NULL` |
| `orIsNotNull(String property)` | OR | IS NOT NULL | `OR name IS NOT NULL` |
| `andEqual(String property, Object value)` | AND | = | `AND id = 100` |
| `orEqual(String property, Object value)` | OR | = | `OR id = 100` |
| `andNotEqual(String property, Object value)` | AND | <> | `AND id <> 100` |
| `orNotEqual(String property, Object value)` | OR | <> | `OR id <> 100` |
| `andGreaterThan(String property, Object value)` | AND | > | `AND id > 100` |
| `orGreaterThan(String property, Object value)` | OR | > | `OR id > 100` |
| `andGreaterThanEqual(String property, Object value)` | AND | >= | `AND id >= 100` |
| `orGreaterThanEqual(String property, Object value)` | OR | >= | `OR id >= 100` |
| `andLessThan(String property, Object value)` | AND | < | `AND id < 100` |
| `orLessThan(String property, Object value)` | OR | < | `OR id < 100` |
| `andLessThanEqual(String property, Object value)` | AND | <= | `AND id <= 100` |
| `orLessThanEqual(String property, Object value)` | OR | <= | `OR id <= 100` |
| `andBetween(String property, Object value, Object theOtherValue)` | AND | BETWEEN | `AND id BETWEEN 1 AND 100` |
| `orBetween(String property, Object value, Object theOtherValue)` | OR | BETWEEN | `OR id BETWEEN 1 AND 100` |
| `andIn(String property, Object value)` | AND | IN | `AND id IN (100,1000)` |
| `orIn(String property, Object value)` | OR | IN | `OR id IN (100,1000)` |
| `andNotIn(String property, Object value)` | AND | NOT IN | `AND id NOT IN (100,1000)` |
| `andLike(String property, Object value)` | AND | LIKE | `AND name LIKE '%test%'` |
| `orLike(String property, Object value)` | OR | LIKE | `OR name LIKE '%test%'` |

#### 使用 Lambda 表达式（推荐）

所有上述方法都有对应的 Lambda 表达式版本，使用 `SerializableFunction<T>` 参数：

```java
// 字符串方式（容易写错）
condition.and().andEqual("name", "test");

// Lambda 方式（类型安全，推荐）
condition.and().andEqual(Project::getName, "test");
```

### Condition 使用示例

#### 示例 1：等值查询

```java
Condition<Project> condition = new Condition<>(Project.class);
condition.and().andEqual(Project::getId, 1100);
```

#### 示例 2：范围查询

```java
Condition<Project> condition = new Condition<>(Project.class);
condition.and()
    .andGreaterThanEqual(Project::getCreatedAt, startTime)
    .andLessThanEqual(Project::getCreatedAt, endTime);
```

#### 示例 3：IN 查询

```java
List<Integer> ids = Arrays.asList(100, 200, 300);
Condition<Project> condition = new Condition<>(Project.class);
condition.and().andIn(Project::getId, ids);
```

#### 示例 4：BETWEEN 查询

```java
Condition<Project> condition = new Condition<>(Project.class);
condition.and().andBetween(Project::getId, 1, 100);
```

#### 示例 5：LIKE 查询

```java
Condition<Project> condition = new Condition<>(Project.class);
condition.and().andLike(Project::getName, "%test%");
```

#### 示例 6：NULL 判断

```java
Condition<Project> condition = new Condition<>(Project.class);
condition.and()
    .andIsNotNull(Project::getName)
    .andIsNull(Project::getDeletedAt);
```

#### 示例 7：复杂条件组合

```java
Condition<Project> condition = new Condition<>(Project.class);

// (name = 'test' AND id > 100 AND id < 1000)
condition.and()
    .andEqual(Project::getName, "test")
    .andGreaterThan(Project::getId, 100)
    .andLessThan(Project::getId, 1000);

// OR (type = 'A' AND created_by = 'admin')
condition.or()
    .andEqual(Project::getType, "A")
    .andEqual(Project::getCreatedBy, "admin");

// 生成 SQL:
// WHERE (name = 'test' AND id > 100 AND id < 1000)
// OR (type = 'A' AND created_by = 'admin')
```

---

## Hints 高级用法

`Hints` 类提供了额外的查询控制选项，包括：

- 忽略 NULL 值
- 指定查询列
- 排序
- 分页限制

### 1. 忽略 NULL 值

**默认行为**：`ignoreNullValue = true`（忽略 NULL 值）

在插入或更新时，默认会忽略实体中值为 `null` 的字段。

```java
// 默认忽略 null 值
int result = mapper.save(entity);

// 显式设置不忽略 null 值
Hints hints = new Hints().ignoreNullValue(false);
int result = mapper.saveByHints(entity, hints);
```

### 2. 指定查询列

只查询指定的列，而不是 `SELECT *`：

```java
Condition<ConfigGroup> condition = new Condition<>(ConfigGroup.class);
condition.and().andEqual(ConfigGroup::getContext, "application");

Hints<ConfigGroup> hints = new Hints<>();
hints.appendSelectPropertyNames(ConfigGroup::getId, ConfigGroup::getName);

List<ConfigGroup> list = mapper.findColumnByCondition(condition, hints);
```

**单列查询**：

```java
Hints<ConfigGroup> hints = new Hints<>();
hints.setSelectPropertyName("id");
```

**多列查询**：

```java
Hints<ConfigGroup> hints = new Hints<>();
hints.appendSelectPropertyNames(
    ConfigGroup::getId,
    ConfigGroup::getName,
    ConfigGroup::getCreatedAt
);
```

### 3. 排序（Sort）

使用 `addSort()` 方法添加排序规则：

#### 使用 Lambda 表达式（推荐）

```java
Hints<Project> hints = new Hints<>();
hints.addSort(Project::getCreatedAt, Direction.DESC);
hints.addSort(Project::getId, Direction.ASC);

List<Project> list = mapper.findAllHints(hints);
```

#### 使用列名字符串

```java
Hints<Project> hints = new Hints<>();
hints.addSort("created_at", Direction.DESC);
hints.addSort("id", Direction.ASC);
```

#### Direction 枚举

```java
public enum Direction {
    ASC,   // 升序
    DESC   // 降序
}
```

#### 多字段排序示例

```java
Condition<Project> condition = new Condition<>(Project.class);
condition.and().andEqual(Project::getType, "A");

Hints<Project> hints = new Hints<>();
hints.addSort(Project::getCreatedAt, Direction.DESC)  // 先按创建时间降序
     .addSort(Project::getName, Direction.ASC);       // 再按名称升序

List<Project> list = mapper.findAllByConditionHints(condition, hints);
// SQL: SELECT * FROM project WHERE type = 'A' ORDER BY created_at DESC, name ASC
```

### 4. 分页限制（Limit）

使用 `limit()` 方法实现分页：

#### 只指定返回数量

```java
Hints<Project> hints = new Hints<>();
hints.limit(10);  // 返回前 10 条记录

List<Project> list = mapper.findAllHints(hints);
// SQL: SELECT * FROM project LIMIT 10
```

#### 指定偏移量和返回数量

```java
Hints<Project> hints = new Hints<>();
hints.limit(20, 10);  // 从第 20 条开始，返回 10 条记录

List<Project> list = mapper.findAllHints(hints);
// SQL: SELECT * FROM project LIMIT 20, 10
```

#### 分页查询示例

```java
// 第 1 页，每页 10 条
Hints<Project> hints = new Hints<>();
hints.limit(0, 10);

// 第 2 页，每页 10 条
hints.limit(10, 10);

// 第 3 页，每页 10 条
hints.limit(20, 10);
```

### 5. Hints 组合使用

可以同时使用多个 Hints 功能：

```java
Condition<Project> condition = new Condition<>(Project.class);
condition.and().andEqual(Project::getType, "A");

Hints<Project> hints = new Hints<>();
hints.appendSelectPropertyNames(Project::getId, Project::getName)  // 指定查询列
     .addSort(Project::getCreatedAt, Direction.DESC)               // 排序
     .limit(10, 20);                                               // 分页

List<Project> list = mapper.findAllByConditionHints(condition, hints);

// SQL: SELECT id, name FROM project
//      WHERE type = 'A'
//      ORDER BY created_at DESC
//      LIMIT 10, 20
```

---

## 新增 API

### 1. 保存单条记录

```java
@Test
public void testSave() {
    Project p = Project.builder()
        .name("test")
        .type("A")
        .createdBy("admin")
        .build();

    int result = entityMapper.save(p);
    Assert.assertTrue(result > 0);
}
```

### 2. 保存单条记录（使用 Hints）

```java
@Test
public void testSaveByHints() {
    // 不忽略 null 值
    Hints hints = new Hints().ignoreNullValue(false);

    Project p = Project.builder()
        .name("test")
        .type(null)  // null 值也会插入
        .createdBy("admin")
        .build();

    int result = entityMapper.saveByHints(p, hints);
    Assert.assertTrue(result > 0);
}
```

### 3. 批量保存（已废弃）

```java
@Test
@Deprecated
public void testSaveAll() {
    List<Project> list = Arrays.asList(
        Project.builder().name("test1").build(),
        Project.builder().name("test2").build()
    );

    int result = entityMapper.saveAll(list);
    Assert.assertTrue(result > 0);
}
```

**注意**：`saveAll()` 方法只保存数组中第一个对象不为空的字段。如果需要保存所有字段（包括 null），请使用 `saveAllByHints()`。

### 4. 批量保存（使用 Hints）

```java
@Test
public void testSaveAllByHints() {
    Hints hints = new Hints().ignoreNullValue(false);

    List<Project> list = Arrays.asList(
        Project.builder().name("test1").type(null).build(),
        Project.builder().name("test2").type("A").build()
    );

    int result = entityMapper.saveAllByHints(list, hints);
    Assert.assertTrue(result > 0);
}
```

---

## 更新 API

### 1. 根据主键更新

```java
@Test
public void testUpdateByPrimaryKey() {
    Project p = Project.builder()
        .id(13696)
        .name("updateByPrimaryKey")
        .updatedBy("admin")
        .build();

    int result = entityMapper.updateByPrimaryKey(p);
    Assert.assertTrue(result > 0);
}
```

**默认行为**：只更新实体中非 null 的字段。

### 2. 根据主键更新（使用 Hints）

```java
@Test
public void testUpdateByPrimaryKeyHints() {
    Project p = Project.builder()
        .id(13696)
        .name("updateByPrimaryKey")
        .type(null)  // null 值也会更新
        .updatedBy("admin")
        .build();

    // 不忽略 null 值
    Hints hints = new Hints().ignoreNullValue(false);

    int result = entityMapper.updateByPrimaryKeyHints(p, hints);
    Assert.assertTrue(result > 0);
}
```

### 3. 根据条件更新

```java
@Test
public void testUpdate() {
    Project p = Project.builder()
        .name("newName")
        .updatedBy("admin")
        .build();

    Condition<Project> condition = new Condition<>(Project.class);
    condition.and().andEqual(Project::getId, 13696);

    int result = entityMapper.update(p, condition);
    Assert.assertTrue(result > 0);
}
```

### 4. 根据条件更新（使用 Hints）

```java
@Test
public void testUpdateByHints() {
    Project p = Project.builder()
        .name("newName")
        .type(null)
        .updatedBy("admin")
        .build();

    Condition<Project> condition = new Condition<>(Project.class);
    condition.and().andEqual(Project::getId, 13696);

    Hints hints = new Hints().ignoreNullValue(false);

    int result = entityMapper.updateByHints(p, condition, hints);
    Assert.assertTrue(result > 0);
}
```

---

## 删除 API

### 1. 根据主键删除

```java
@Test
public void testDeleteByPrimaryKey() {
    Long id = 13692L;
    int result = entityMapper.deleteByPrimaryKey(id);
    Assert.assertTrue(result > 0);
}
```

### 2. 根据主键批量删除

```java
@Test
public void testDeleteByPrimaryKeys() {
    List<Long> list = Arrays.asList(13694L, 13695L);

    int result = entityMapper.deleteByPrimaryKeys(list);
    Assert.assertTrue(result > 0);
}
```

### 3. 根据条件删除

```java
@Test
public void testDeleteByCondition() {
    Condition<Project> condition = new Condition<>(Project.class);
    condition.and()
        .andEqual(Project::getName, "test")
        .andLessThan(Project::getId, 1000);

    int result = entityMapper.delete(condition);
    Assert.assertTrue(result >= 0);
}
```

---

## 完整 API 列表

### BaseMapper 接口层次

```
BaseMapper<T>
├── SelectMapper<T>
│   ├── SelectCountMapper<T>
│   │   ├── count()
│   │   └── countByCondition(Condition)
│   ├── SelectAllMapper<T>
│   │   ├── findAll()
│   │   ├── findAllHints(Hints)
│   │   ├── findAllByCondition(Condition)
│   │   ├── findAllByConditionHints(Condition, Hints)
│   │   ├── findAllByEntity(T)
│   │   └── findAllByEntityHints(T, Hints)
│   ├── SelectOneMapper<T>
│   │   ├── findByPrimaryKey(K)
│   │   ├── findOne(Condition)
│   │   └── findSingle(Condition)
│   └── SelectColumnMapper<T>
│       ├── findColumn(T, Hints)
│       └── findColumnByCondition(Condition, Hints)
├── InsertMapper<T>
│   ├── save(T)
│   ├── saveByHints(T, Hints)
│   ├── saveAll(Iterable<T>)  [已废弃]
│   └── saveAllByHints(Iterable<T>, Hints)
├── UpdateMapper<T>
│   ├── updateByPrimaryKey(T)
│   ├── updateByPrimaryKeyHints(T, Hints)
│   ├── update(T, Condition)
│   └── updateByHints(T, Condition, Hints)
└── DeleteMapper<T>
    ├── deleteByPrimaryKey(K)
    ├── deleteByPrimaryKeys(Iterable<K>)
    └── delete(Condition)
```

### 查询方法对比

| 方法 | 说明 | 返回值 |
|------|------|--------|
| `findAll()` | 查询所有记录 | `List<T>` |
| `findAllByCondition(Condition)` | 根据条件查询 | `List<T>` |
| `findByPrimaryKey(K)` | 根据主键查询 | `T` |
| `findOne(Condition)` | 查询一条记录（使用 LIMIT 1） | `T` |
| `findSingle(Condition)` | 查询唯一记录（多条抛异常） | `T` |
| `count()` | 统计所有记录数 | `long` |
| `countByCondition(Condition)` | 根据条件统计 | `long` |
| `findColumn(T, Hints)` | 查询指定列 | `List<K>` |
| `findColumnByCondition(Condition, Hints)` | 根据条件查询指定列 | `List<K>` |

### 插入方法对比

| 方法 | 说明 | 返回值 |
|------|------|--------|
| `save(T)` | 插入单条记录（忽略 null） | `int` |
| `saveByHints(T, Hints)` | 插入单条记录（可控制 null） | `int` |
| `saveAll(Iterable<T>)` | 批量插入（已废弃） | `int` |
| `saveAllByHints(Iterable<T>, Hints)` | 批量插入（可控制 null） | `int` |

### 更新方法对比

| 方法 | 说明 | 返回值 |
|------|------|--------|
| `updateByPrimaryKey(T)` | 根据主键更新（忽略 null） | `int` |
| `updateByPrimaryKeyHints(T, Hints)` | 根据主键更新（可控制 null） | `int` |
| `update(T, Condition)` | 根据条件更新（忽略 null） | `int` |
| `updateByHints(T, Condition, Hints)` | 根据条件更新（可控制 null） | `int` |

### 删除方法对比

| 方法 | 说明 | 返回值 |
|------|------|--------|
| `deleteByPrimaryKey(K)` | 根据主键删除 | `int` |
| `deleteByPrimaryKeys(Iterable<K>)` | 根据主键批量删除 | `int` |
| `delete(Condition)` | 根据条件删除 | `int` |

---

## 最佳实践

### 1. 使用 Lambda 表达式避免硬编码

```java
// ❌ 不推荐：字符串硬编码，容易写错
condition.and().andEqual("name", "test");

// ✅ 推荐：Lambda 表达式，类型安全
condition.and().andEqual(Project::getName, "test");
```

### 2. 合理使用 Hints 控制行为

```java
// 插入时明确是否忽略 null 值
Hints hints = new Hints().ignoreNullValue(false);
mapper.saveByHints(entity, hints);

// 只查询需要的列，减少网络传输
Hints hints = new Hints();
hints.appendSelectPropertyNames(Project::getId, Project::getName);
List<Project> list = mapper.findColumnByCondition(condition, hints);
```

### 3. 复杂查询使用 Condition 组合

```java
// 构建复杂查询条件
Condition<Project> condition = new Condition<>(Project.class);

// AND 组：状态为激活且创建时间在范围内
condition.and()
    .andEqual(Project::getStatus, "ACTIVE")
    .andGreaterThanEqual(Project::getCreatedAt, startDate)
    .andLessThanEqual(Project::getCreatedAt, endDate);

// OR 组：或者是管理员创建的
condition.or()
    .andEqual(Project::getCreatedBy, "admin");
```

### 4. 分页查询使用 Hints.limit()

```java
// 分页查询
int page = 1;      // 当前页
int pageSize = 20; // 每页大小
int offset = (page - 1) * pageSize;

Hints<Project> hints = new Hints<>();
hints.addSort(Project::getCreatedAt, Direction.DESC)
     .limit(offset, pageSize);

List<Project> list = mapper.findAllHints(hints);
```

### 5. 区分 findOne 和 findSingle

```java
// findOne：返回第一条，不关心是否有多条
Project first = mapper.findOne(condition);

// findSingle：确保唯一，有多条会抛异常
Project unique = mapper.findSingle(condition);
```

---

## 常见问题

### Q1: 为什么插入/更新时某些字段没有生效？

**A**: 默认情况下，通用 DAO 会忽略值为 `null` 的字段。如果需要插入/更新 `null` 值，请使用 Hints：

```java
Hints hints = new Hints().ignoreNullValue(false);
mapper.saveByHints(entity, hints);
```

### Q2: 如何实现分页查询？

**A**: 使用 `Hints.limit()` 方法：

```java
Hints hints = new Hints();
hints.limit(offset, pageSize);
List<T> list = mapper.findAllHints(hints);
```

### Q3: 如何进行排序？

**A**: 使用 `Hints.addSort()` 方法：

```java
Hints hints = new Hints();
hints.addSort(Project::getCreatedAt, Direction.DESC);
List<T> list = mapper.findAllHints(hints);
```

### Q4: 如何只查询某几个字段？

**A**: 使用 `Hints.appendSelectPropertyNames()` 方法：

```java
Hints hints = new Hints();
hints.appendSelectPropertyNames(Project::getId, Project::getName);
List<T> list = mapper.findColumnByCondition(condition, hints);
```

### Q5: Condition 的 AND 和 OR 如何理解？

**A**:
- `condition.and()` 创建一个 AND 条件组，组内的条件用 AND 连接
- `condition.or()` 创建一个 OR 条件组，多个组之间用 OR 连接

```java
// (a AND b) OR (c AND d)
condition.and().andEqual(A).andEqual(B);
condition.or().andEqual(C).andEqual(D);
```

---

## 总结

通用 DAO 提供了一套完整的 CRUD 解决方案：

✅ **零 SQL 编写** - 大部分场景无需手写 SQL
✅ **类型安全** - Lambda 表达式提供编译期检查
✅ **链式调用** - 流畅的 API 设计
✅ **功能强大** - Condition、Hints 支持复杂场景
✅ **JPA 兼容** - 支持标准 JPA 注解

对于无法覆盖的特殊场景，仍然可以在 Mapper 接口中自定义方法，保持了足够的灵活性。
