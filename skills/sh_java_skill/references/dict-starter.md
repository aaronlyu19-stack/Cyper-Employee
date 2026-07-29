# Dict Starter

## 项目简介

Dict Starter 是一个基于 Spring Boot 的字典配置客户端，用于统一管理和获取系统字典数据。该组件提供了简洁的注解驱动方式，支持字典数据的自动注入、动态更新和树形结构管理。

## 主要特性

- **注解驱动**：通过 `@Dict` 和 `@DictConf` 注解简化字典配置的使用
- **自动配置**：基于 Spring Boot 自动配置机制，开箱即用
- **动态更新**：支持字典数据的动态监听和自动更新
- **树形结构**：支持多层级字典数据的树形结构管理
- **历史数据查询**：支持查询已删除或历史版本的字典项
- **线程安全**：内部使用 ConcurrentHashMap 保证并发安全

## 技术栈

- Spring Boot
- Spring AOP
- Feign Client
- FastJSON
- Guava
- Config Starter Core

## 核心组件

### 1. DictClient

字典客户端核心类，提供字典数据的查询和管理功能。

主要方法：
- `listDictByTypeCode(String code)`: 根据字典类型code获取所有字典项（树形结构）
- `getDictItemByCodeLevel(String code, Integer level)`: 根据字典code和层级获取指定层级的字典项
- `getDictItem(String code, String itemCode)`: 根据字典code和字典项code获取单个字典项

### 2. 注解

#### @Dict

用于标注字段，自动注入字典数据。

```java
@Dict(code = "USER_TYPE", itemCode = "ADMIN")
private DictItem userType;

@Dict(code = "DEPT_TYPE", level = 1)
private Map<String, DictItem> deptTypes;
```

属性说明：
- `code`: 字典类型编码（必填）
- `itemCode`: 字典项编码（可选）
- `level`: 字典层级（可选，默认0表示所有层级）

#### @DictConf

用于标注配置类，表明该类使用字典配置。

```java
@DictConf
public class SystemConfig {
    @Dict(code = "SYSTEM_STATUS")
    private Map<String, DictItem> systemStatus;
}
```

### 3. DictItem 实体类

字典项实体类，表示单个字典条目。

```java
public class DictItem {
    private String dictCode;          // 字典编码
    private String dictItemCode;      // 字典项编码
    private String dictItemName;      // 字典项名称
    private String parentItemCode;    // 父级字典项编码
    private Integer level;            // 层级
    private Integer seq;              // 排序序号
    private List<DictItem> children;  // 子字典项列表
}
```

### 4. 自动配置

`DictStarterAutoConfiguration` 提供了自动配置支持，会自动注册以下处理器：

- `DictPostProcessor`: 字典后置处理器
- `DictScanProcessor`: 字典扫描处理器
- `DictAutoConfigProcessor`: 字典自动配置处理器

### 5. 监听器

- `DictAutoUpdateListener`: 字典自动更新监听器
- `DictChangeListener`: 字典变更监听接口
- `DictChangeEvent`: 字典变更事件

## 快速开始

### 1. 添加依赖

在项目的 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>dict-starter</artifactId>
    <version>${project.service.release.version}</version>
</dependency>
```

### 2. 使用示例

#### 基础用法

```java
import cn.caijiajia.dict.starter.DictClient;
import cn.caijiajia.dict.starter.entity.DictItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;

@Service
public class UserService {

    @Autowired
    private DictClient dictClient;

    // 获取用户类型字典的所有项
    public LinkedHashMap<String, DictItem> getUserTypes() {
        return dictClient.listDictByTypeCode("USER_TYPE");
    }

    // 获取指定的字典项
    public DictItem getUserType(String itemCode) {
        return dictClient.getDictItem("USER_TYPE", itemCode);
    }

    // 获取指定层级的字典项
    public LinkedHashMap<String, DictItem> getDeptByLevel(int level) {
        return dictClient.getDictItemByCodeLevel("DEPT_TYPE", level);
    }
}
```

#### 注解方式使用

```java
import cn.caijiajia.dict.starter.annotations.Dict;
import cn.caijiajia.dict.starter.annotations.DictConf;
import cn.caijiajia.dict.starter.entity.DictItem;

import java.util.Map;

@DictConf
public class SystemDictConfig {

    // 获取单个字典项
    @Dict(code = "DEFAULT_USER_TYPE", itemCode = "NORMAL")
    private DictItem defaultUserType;

    // 获取所有字典项
    @Dict(code = "USER_STATUS")
    private Map<String, DictItem> userStatusMap;

    // 获取指定层级的字典项
    @Dict(code = "REGION", level = 1)
    private Map<String, DictItem> provinceMap;

    // Getters...
}
```

## 工作原理

1. **自动配置**：通过 `spring.factories` 自动加载 `DictStarterAutoConfiguration`
2. **字典扫描**：`DictScanProcessor` 扫描带有 `@DictConf` 注解的类和 `@Dict` 注解的字段
3. **数据注入**：`DictPostProcessor` 处理字典数据的自动注入
4. **动态更新**：`DictAutoUpdateListener` 监听字典配置中心的变更，自动更新本地缓存
5. **数据查询**：通过 `DictFeignClient` 从远程配置中心获取字典数据

## 高级特性

### 历史数据查询

当查询的字典项在当前字典中不存在时，会自动尝试从历史数据中查询：

```java
// 如果 itemCode 在当前字典中不存在，会自动查询历史数据
DictItem historicalItem = dictClient.getDictItem("USER_TYPE", "OLD_TYPE");
```

### 树形结构支持

字典支持多层级树形结构，可以通过 `parentItemCode` 建立父子关系：

```java
// 获取完整的树形结构
LinkedHashMap<String, DictItem> tree = dictClient.listDictByTypeCode("REGION");

// 获取指定层级及其子项
LinkedHashMap<String, DictItem> provinces = dictClient.getDictItemByCodeLevel("REGION", 1);
```

### 并发安全

内部使用了多种机制保证并发安全：
- `ConcurrentHashMap` 存储字典数据和历史数据
- 基于 key 的细粒度锁机制，避免不必要的阻塞
- Double-check 模式减少锁竞争

## 注意事项

1. 字典 code 必须在配置中心预先配置
2. 使用 `@Dict` 注解时，字段类型必须是 `DictItem` 或 `Map<String, DictItem>`
3. 历史数据查询会通过 Feign 客户端远程调用，注意网络延迟
4. 字典数据会缓存在内存中，大量字典数据可能占用较多内存

## 依赖项

- `framework-starter`: 框架基础组件
- `config-starter-core`: 配置中心核心组件
