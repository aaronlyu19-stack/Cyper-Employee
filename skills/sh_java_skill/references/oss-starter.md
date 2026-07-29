# Aliyun Service - OSS 服务使用文档

## 项目简介

Aliyun Service 是一个基于阿里云 OSS 的 Spring Boot Starter 项目，提供了便捷的 OSS 对象存储服务封装，支持文件上传、下载、删除、对象存储映射等功能。

## 项目模块

- **aliyun-service-core**: 核心模块，提供基础接口和认证功能
- **aliyun-service-oss**: OSS 服务实现模块
- **aliyun-service-oss-starter**: OSS Spring Boot Starter
- **aliyun-service-s3-adapter**: S3 适配器模块
- **aliyun-service-vault-starter**: Vault 认证模块

---

## 一、快速开始

### 1.1 Maven 依赖

在项目的 `pom.xml` 中添加以下依赖：

```xml
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>aliyun-service-oss-starter</artifactId>
    <version>${project.release.version}</version>
</dependency>
```

### 1.2 配置方式

#### 方式一：传统配置（暂不推荐）

```properties
caijiajia.aliyun.accessKeyID=xxx
caijiajia.aliyun.accessKeySecret=xxx
```

#### 方式二：Vault 配置（推荐）

1. 在 BPM 上申请《应用访问云资源（Vault）申请单》，获取应用对桶的权限
2. 在配置文件中添加：

```properties
# 启用 Vault 模式
caijiajia.aliyun.model=VAULT

# 以下三项由开发向运维申请 vault 认证秘钥，由运维设置在机器环境变量上
# 本地运行需要设置在 application-local.properties 中
#caijiajia.vault.secretId=1ac140d5-7490-1a08-50fd-06de3c7ae302
#caijiajia.vault.roleId=gatewayconf
#caijiajia.vault.url=http://vault.ali-bj-dev01.shuheo.net:80
```

### 1.3 默认连接配置（可选）

```properties
# 最大重试次数
caijiajia.aliyun.oss.config.maxErrorRetry=3
# 连接超时时间（毫秒）
caijiajia.aliyun.oss.config.connectionTimeout=50000
# 读取超时时间（毫秒）
caijiajia.aliyun.oss.config.socketTimeout=50000
# 请求超时时间（毫秒）
caijiajia.aliyun.oss.config.requestTimeout=300000
# 最大连接数
caijiajia.aliyun.oss.config.maxConnections=1024
# 内网域名（外网使用 EXTERNAL）
caijiajia.aliyun.oss.accessType=INTERNAL
```

---

## 二、OssService 核心功能使用

### 2.1 注入 OssService

```java
@Autowired
private OssService ossService;
```

### 2.2 文件存在性检查

#### 2.2.1 检查文件是否存在（完整路径）

```java
boolean exists = ossService.doesObjectExist("bucketName", "path/to/file.txt");
```

#### 2.2.2 检查文件是否存在（文件夹+文件名）

```java
boolean exists = ossService.doesObjectExist("bucketName", "folderName", "fileName.txt");
```

**源码位置**: `AliOssService.java:112`, `AliOssService.java:130`

---

### 2.3 文件上传

#### 2.3.1 上传 File 对象

```java
// 上传文件，返回 boolean 表示是否成功
boolean success = ossService.uploadFile("bucketName", "folderName", file);
```

**源码位置**: `AliOssService.java:473`

#### 2.3.2 上传 File 对象并返回访问地址

```java
// 上传文件并返回访问 URL（有效期默认 24 小时）
String url = ossService.uploadFileWithReturnAddress("bucketName", "folderName", file);
```

**源码位置**: `AliOssService.java:100`

#### 2.3.3 通过 InputStream 上传（带文件夹）

```java
// 上传文件流
boolean success = ossService.uploadFile(
    "bucketName",
    "folderName",
    "fileName.txt",
    inputStream,
    "text/plain"
);
```

**源码位置**: `AliOssService.java:512`

#### 2.3.4 通过 InputStream 上传并指定 ContentLength

```java
boolean success = ossService.uploadFile(
    "bucketName",
    "folderName",
    "fileName.txt",
    inputStream,
    "application/json",
    contentLength  // Long 类型
);
```

**源码位置**: `AliOssService.java:547`

#### 2.3.5 通过 InputStream 上传并指定读取上限

```java
boolean success = ossService.uploadFile(
    "bucketName",
    "folderName",
    "fileName.txt",
    inputStream,
    "application/json",
    readLimit  // Integer 类型，文件读取上限
);
```

**源码位置**: `AliOssService.java:530`

#### 2.3.6 通过 InputStream 上传到根目录

```java
// 直接上传到桶的根目录
boolean success = ossService.uploadFile(
    "bucketName",
    "fileName.txt",
    inputStream,
    "application/json"
);
```

**源码位置**: `AliOssService.java:603`

#### 2.3.7 通过 InputStream 上传并返回访问地址

```java
String url = ossService.uploadFileWithReturnAddress(
    "bucketName",
    "folderName",
    "fileName.txt",
    inputStream,
    "image/jpeg"
);
```

**源码位置**: `AliOssService.java:491`

#### 2.3.8 带 ACL 权限的上传

```java
// 上传文件并设置访问控制权限
boolean success = ossService.uploadFileWithAcl(
    "bucketName",
    "folderName",
    "fileName.txt",
    inputStream,
    "application/json",
    contentLength,
    CannedAccessControlList.PublicRead  // 设置为公开读
);
```

**源码位置**: `AliOssService.java:564`

#### 2.3.9 根目录带 ACL 权限的上传

```java
boolean success = ossService.uploadFileWithAcl(
    "bucketName",
    "fileName.txt",
    inputStream,
    "application/json",
    CannedAccessControlList.PublicRead
);
```

**源码位置**: `AliOssService.java:620`

---

### 2.4 文件下载

#### 2.4.1 下载文件（返回 InputStream）

```java
// 下载文件，用完请立即关闭 InputStream
InputStream inputStream = ossService.downloadFile("bucketName", "path/to/file.txt");
try {
    // 处理文件流
} finally {
    if (inputStream != null) {
        inputStream.close();
    }
}
```

**源码位置**: `AliOssService.java:703`

#### 2.4.2 下载文件（指定文件夹和文件名）

```java
InputStream inputStream = ossService.downloadFile("bucketName", "folderName", "fileName.txt");
```

**源码位置**: `AliOssService.java:731`

#### 2.4.3 分段下载文件（自动切分）

```java
// 下载大文件时自动切分为多个 InputStream（每段 5MB）
// 用完请立即全部关闭
List<InputStream> inputStreams = ossService.downloadCheckCursorFile("bucketName", "largeFile.zip");
try {
    for (InputStream is : inputStreams) {
        // 处理每个分段
    }
} finally {
    for (InputStream is : inputStreams) {
        if (is != null) is.close();
    }
}
```

**源码位置**: `AliOssService.java:744`

#### 2.4.4 分段下载文件（指定文件夹）

```java
List<InputStream> inputStreams = ossService.downloadCheckCursorFile(
    "bucketName",
    "folderName",
    "fileName.txt"
);
```

**源码位置**: `AliOssService.java:789`

#### 2.4.5 按范围下载文件（指定光标位置）

```java
// 下载文件的指定字节范围
InputStream inputStream = ossService.downloadCursorFile(
    "bucketName",
    "fileName.txt",
    0L,        // 起始位置
    1024000L   // 结束位置
);
```

**源码位置**: `AliOssService.java:805`

#### 2.4.6 按范围下载文件（带文件夹）

```java
InputStream inputStream = ossService.downloadCursorFile(
    "bucketName",
    "folderName",
    "fileName.txt",
    startCursor,  // Long: 起始光标
    endCursor     // Long: 结束光标
);
```

**源码位置**: `AliOssService.java:849`

#### 2.4.7 下载图片（带缩放处理）

```java
// 下载图片，如果图片大小超过 maxSize，会自动进行等比缩放
InputStream inputStream = ossService.downloadImageByScaling(
    "bucketName",
    "images/photo.jpg",
    500000L  // 最大尺寸：500KB（单位：字节）
);
```

**源码位置**: `AliOssService.java:1076`

---

### 2.5 文件删除

#### 2.5.1 删除单个文件

```java
// 删除指定文件（会先备份到回收站）
ossService.delete("bucketName", "path/to/file.txt");
```

**源码位置**: `AliOssService.java:151`

#### 2.5.2 批量删除文件

```java
// 批量删除文件，返回成功删除的文件列表
List<String> keys = Arrays.asList("file1.txt", "file2.txt", "file3.txt");
List<String> deletedKeys = ossService.deleteObjects("bucketName", keys);
```

**源码位置**: `AliOssService.java:180`

---

### 2.6 URL 生成

#### 2.6.1 生成临时访问 URL

```java
// 生成带签名的临时访问 URL
Date expiration = new Date();
expiration.setTime(expiration.getTime() + 3600 * 1000); // 1 小时后过期

String url = ossService.generateUrl("bucketName", "path/to/file.txt", expiration);
```

**源码位置**: `AliOssService.java:221`

---

### 2.7 追加上传

```java
// 追加上传（适用于日志文件等场景）
AppendObjectResult result = ossService.appendObject(
    "bucketName",
    "log.txt",
    inputStream,
    0L  // 追加位置（首次为 0，后续使用返回的 nextPosition）
);

// 下次追加时使用返回的位置
Long nextPosition = result.getNextPosition();
```

**源码位置**: `AliOssService.java:240`

---

### 2.8 文件拷贝

```java
// 拷贝文件到新位置
boolean success = ossService.copyObject(
    "sourceBucket",      // 源桶名
    "source/path.txt",   // 源文件路径
    "destBucket",        // 目标桶名
    "dest/path.txt"      // 目标文件路径
);
```

**源码位置**: `AliOssService.java:862`

---

### 2.9 分段上传（大文件）

#### 2.9.1 初始化分段上传

```java
// 1. 初始化分段上传，获取 uploadId
String uploadId = ossService.initiateMultipartUpload("bucketName", "largeFile.zip");
```

**源码位置**: `AliOssService.java:885`

#### 2.9.2 上传分段

```java
// 2. 上传每个分段
List<PartETag> partETags = new ArrayList<>();
for (int i = 0; i < partCount; i++) {
    PartETag partETag = ossService.uploadPart(
        uploadId,
        "bucketName",
        "largeFile.zip",
        partInputStream,
        i + 1,           // 分段号（从 1 开始）
        partSize         // 分段大小
    );
    partETags.add(partETag);
}
```

**源码位置**: `AliOssService.java:909`

#### 2.9.3 完成分段上传

```java
// 3. 完成分段上传
boolean success = ossService.completeMultipartUpload(
    "bucketName",
    "largeFile.zip",
    uploadId,
    partETags
);
```

**源码位置**: `AliOssService.java:942`

---

### 2.10 列出对象

#### 2.10.1 列出桶中的对象（简单模式）

```java
// 列出桶中指定前缀的对象
ObjectListing listing = ossService.listObjects("bucketName", "folder/");
List<OSSObjectSummary> summaries = listing.getObjectSummaries();
for (OSSObjectSummary summary : summaries) {
    System.out.println("Key: " + summary.getKey());
    System.out.println("Size: " + summary.getSize());
}
```

**源码位置**: `AliOssService.java:958`

#### 2.10.2 列出对象（高级模式）

```java
ObjectListing listing = ossService.listObjects(
    "bucketName",
    "prefix/",       // 前缀
    "marker",        // 起始标记（用于分页）
    "/",             // 分隔符
    1000             // 最大返回数量（默认 100）
);
```

**源码位置**: `AliOssService.java:972`

#### 2.10.3 列出对象（使用 Request 对象）

```java
ListObjectsRequest request = new ListObjectsRequest(
    "bucketName",
    "prefix/",
    "marker",
    "/",
    1000
);
ObjectListing listing = ossService.listObjects(request);
```

**源码位置**: `AliOssService.java:982`

#### 2.10.4 列出所有桶

```java
// 获取所有的桶名称列表
List<String> buckets = ossService.listBuckets();
for (String bucket : buckets) {
    System.out.println("Bucket: " + bucket);
}
```

**源码位置**: `AliOssService.java:1010`

---

### 2.11 获取对象元数据

```java
// 获取文件的元数据信息
ObjectMetadata metadata = ossService.getObjectMetadata("bucketName", "file.txt");
System.out.println("Content-Type: " + metadata.getContentType());
System.out.println("Content-Length: " + metadata.getContentLength());
System.out.println("ETag: " + metadata.getETag());
System.out.println("Last-Modified: " + metadata.getLastModified());
```

**源码位置**: `AliOssService.java:1020`

---

### 2.12 桶生命周期管理

#### 2.12.1 获取桶的生命周期规则

```java
// 获取桶的所有生命周期规则
List<OssLifecycleRule> rules = ossService.getBucketLifecycle("bucketName");
for (OssLifecycleRule rule : rules) {
    System.out.println("Rule ID: " + rule.getId());
    System.out.println("Prefix: " + rule.getPrefix());
    System.out.println("Expiration Days: " + rule.getExpirationDays());
}
```

**源码位置**: `AliOssService.java:259`

#### 2.12.2 根据前缀获取生命周期规则

```java
OssLifecycleRule rule = ossService.getBucketLifecycleByPrefix("bucketName", "logs/");
```

**源码位置**: `AliOssService.java:285`

#### 2.12.3 设置桶的生命周期规则

```java
// 设置生命周期规则（会保留原有的其他规则）
OssLifecycleRule rule = new OssLifecycleRule();
rule.setId("delete-old-logs");
rule.setPrefix("logs/");
rule.setExpirationDays(30);  // 30 天后删除

List<OssLifecycleRule> rules = Arrays.asList(rule);
ossService.setBucketLifecycle("bucketName", rules);
```

**源码位置**: `AliOssService.java:296`

#### 2.12.4 删除桶的所有生命周期规则

```java
ossService.deleteBucketLifecycle("bucketName");
```

**源码位置**: `AliOssService.java:318`

#### 2.12.5 根据前缀删除生命周期规则

```java
// 删除指定前缀的生命周期规则
List<String> prefixes = Arrays.asList("logs/", "temp/");
ossService.deleteBucketLifecycleByPrefix("bucketName", prefixes);
```

**源码位置**: `AliOssService.java:331`

---

## 三、OssStoreMapper 使用（对象存储映射）

### 3.1 功能说明

`OssStoreMapper` 用于将 Java 对象（BO）直接存储到 OSS 文件系统中，支持对象的序列化存储和反序列化读取。

### 3.2 配置

```properties
# 业务系统使用的桶
caijiajia.aliyun.oss.objStore.bucketName=qwertyqw
# 数仓增量桶，用于 OSS->Hive 数据抽取
caijiajia.aliyun.oss.objStore.bucketNameInc=qwertyqw1

# 是否追加模式（可选，默认 false）
caijiajia.aliyun.oss.objStore.append=false
# 是否添加增量数据（可选，默认 true）
caijiajia.aliyun.oss.objStore.addInc=true
```

### 3.3 定义 BO 对象

使用 `@OssStore` 注解标识存储的 key，最终 OSS 的文件名以该 key 的实际值生成。

```java
import cn.caijiajia.cloud.service.oss.api.annotation.OssStore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@OssStore(keys = "uid")  // 指定 uid 字段作为 OSS 文件名的一部分
public class User {
    private String uid;
    private String name;
    private String email;
}
```

**说明**：例如 uid 为 "234"，则 OSS 中的文件名为 `234_User`。

### 3.4 使用示例

```java
@Autowired
private OssStoreMapper ossStoreMapper;

@Test
public void testOssStoreMapper() {
    String uid = "234";

    // 存储对象列表
    ossStoreMapper.insertList(
        Lists.newArrayList(
            User.builder()
                .uid(uid)
                .name("test")
                .email("test@example.com")
                .build()
        ),
        true,   // 是否覆盖已存在的文件
        false   // 是否添加到增量桶
    );

    // 读取对象列表
    List<User> users = ossStoreMapper.getList(User.class, uid);
    System.out.println(users);
}
```

---

## 四、OssJsonStoreMapper 使用（JSON 存储映射）

### 4.1 功能说明

`OssJsonStoreMapper` 用于将 JSON 对象直接存储到 OSS 文件系统中。

### 4.2 配置

配置与 OssStoreMapper 相同（见 3.2）。

### 4.3 使用示例

```java
@Autowired
private OssJsonStoreMapper ossJsonStoreMapper;

@Test
public void testOssJsonStoreMapper() {
    // 创建 JSON 对象
    JSONObject userJson = new JSONObject();
    userJson.put("uid", "123");
    userJson.put("name", "Test");
    userJson.put("email", "test@example.com");

    // 存储 JSON 对象
    ossJsonStoreMapper.insert(
        userJson,     // JSON 对象
        "User",       // 表名（作为文件名前缀）
        "uid"         // key 字段名
    );

    // 读取 JSON 对象
    JSONObject user = ossJsonStoreMapper.getJson("User", "123");
    System.out.println(user);
}
```

**说明**：例如表名为 "User"，uid 为 "123"，则 OSS 中的文件名为 `123_User`。

---

## 五、多账号访问配置

### 5.1 使用场景

当应用需要同时访问不同阿里云账号下的桶时（例如还呗桶、大数据桶、智禾桶），需要配置多个 STS 账号路径。

### 5.2 配置多账号路径

```properties
# 大数据权限（大数据应用不用配置）
caijiajia.aliyun.vault.paths.bigdata.path=alicloud/creds/应用名-bigdata

# 还呗权限（还呗应用不用配置）
caijiajia.aliyun.vault.paths.huanbei.path=alicloud/creds/应用名-huanbei

# 智禾权限（智禾应用不用配置）
caijiajia.aliyun.vault.paths.zhihe.path=alicloud/creds/应用名-zhihe
```

**配置说明**：
- `xxx` 可以由研发自定义命名（如 bigdata、huanbei、zhihe）
- 密钥路径由运维命名，程序可以从这个路径中获取相应权限的密钥

### 5.3 代码中切换账号

使用 `AliyunVaultContext.setAccount()` 进行账号切换。

#### 5.3.1 访问大数据桶

```java
try {
    AliyunVaultContext.setAccount("bigdata");
    ossService.uploadFile("lattebank-bigdata-datax-sit", folder, file);
} finally {
    AliyunVaultContext.removeAccount();  // 必须清除
}
```

#### 5.3.2 访问智禾桶

```java
try {
    AliyunVaultContext.setAccount("zhihe");
    ossService.uploadFile("jixiandai-cncredit-prod-incr", folder, file);
} finally {
    AliyunVaultContext.removeAccount();  // 必须清除
}
```

**重要提示**：
- `setAccount()` 中的参数必须和配置中 `paths` 后的字符一致
- 方法执行结束前**必须**在 `finally` 块中调用 `AliyunVaultContext.removeAccount()` 清除账号设置

---

## 六、完整示例代码

### 6.1 基础文件操作

```java
import cn.caijiajia.cloud.service.oss.api.OssService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.util.Date;

@Service
public class FileStorageService {

    @Autowired
    private OssService ossService;

    private String bucketName = "my-bucket";

    /**
     * 上传文件并获取访问 URL
     */
    public String uploadAndGetUrl(File file, String folder) {
        String url = ossService.uploadFileWithReturnAddress(bucketName, folder, file);
        return url;
    }

    /**
     * 检查文件是否存在
     */
    public boolean fileExists(String folder, String fileName) {
        return ossService.doesObjectExist(bucketName, folder, fileName);
    }

    /**
     * 下载文件
     */
    public InputStream downloadFile(String folder, String fileName) {
        return ossService.downloadFile(bucketName, folder, fileName);
    }

    /**
     * 删除文件
     */
    public void deleteFile(String filePath) {
        ossService.delete(bucketName, filePath);
    }

    /**
     * 生成临时访问 URL（1 小时有效）
     */
    public String generateTempUrl(String filePath) {
        Date expiration = new Date();
        expiration.setTime(expiration.getTime() + 3600 * 1000);
        return ossService.generateUrl(bucketName, filePath, expiration);
    }
}
```

### 6.2 大文件分段上传

```java
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.PartETag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class LargeFileUploadService {

    @Autowired
    private OssService ossService;

    private String bucketName = "my-bucket";
    private static final long PART_SIZE = 5 * 1024 * 1024; // 5MB

    /**
     * 分段上传大文件
     */
    public boolean uploadLargeFile(File file, String key) throws Exception {
        // 1. 初始化分段上传
        String uploadId = ossService.initiateMultipartUpload(bucketName, key);

        List<PartETag> partETags = new ArrayList<>();
        long fileLength = file.length();
        int partCount = (int) (fileLength / PART_SIZE);
        if (fileLength % PART_SIZE != 0) {
            partCount++;
        }

        // 2. 上传每个分段
        try (FileInputStream fis = new FileInputStream(file)) {
            for (int i = 0; i < partCount; i++) {
                long startPos = i * PART_SIZE;
                long curPartSize = Math.min(PART_SIZE, fileLength - startPos);

                // 跳到当前分段的起始位置
                fis.skip(startPos);

                PartETag partETag = ossService.uploadPart(
                    uploadId,
                    bucketName,
                    key,
                    fis,
                    i + 1,
                    curPartSize
                );
                partETags.add(partETag);
            }

            // 3. 完成分段上传
            return ossService.completeMultipartUpload(bucketName, key, uploadId, partETags);
        }
    }
}
```

### 6.3 对象存储映射示例

```java
import cn.caijiajia.cloud.service.oss.api.annotation.OssStore;
import cn.caijiajia.cloud.service.oss.api.impl.OssStoreMapper;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserStorageService {

    @Autowired
    private OssStoreMapper ossStoreMapper;

    /**
     * 保存用户对象到 OSS
     */
    public void saveUser(User user) {
        ossStoreMapper.insertList(
            Lists.newArrayList(user),
            true,   // 覆盖已存在的文件
            false   // 不添加到增量桶
        );
    }

    /**
     * 从 OSS 读取用户对象
     */
    public List<User> getUser(String uid) {
        return ossStoreMapper.getList(User.class, uid);
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @OssStore(keys = "uid")
    public static class User {
        private String uid;
        private String name;
        private String email;
    }
}
```

---

## 七、注意事项

1. **InputStream 资源管理**
    - 所有 `downloadFile` 相关方法返回的 `InputStream` 用完后必须立即关闭
    - 建议使用 try-with-resources 或 finally 块确保资源释放

2. **多账号访问**
    - 使用 `AliyunVaultContext.setAccount()` 后必须在 finally 块中调用 `removeAccount()`
    - 账号名称必须与配置文件中的路径名称一致

3. **文件删除**
    - 删除操作会先尝试将文件备份到回收站（如果配置了 `deleteToRecycleBinFeignClient`）
    - 删除失败会记录警告日志但不会中断操作

4. **URL 有效期**
    - `generateUrl` 生成的临时访问 URL 默认有效期为 24 小时
    - 可以通过 `setLiveHour()` 方法修改默认有效期

5. **分段上传**
    - 适用于大文件上传（建议 > 100MB）
    - 每个分段建议 5MB ~ 5GB
    - 上传失败可以重试单个分段，不需要重新上传整个文件

6. **生命周期规则**
    - 设置生命周期规则时会保留原有的其他规则
    - 删除规则时如果是最后一个规则，会删除整个生命周期配置

7. **图片缩放下载**
    - 仅支持图片格式（JPG、PNG、BMP、GIF、WebP、TIFF）
    - 缩放基于阿里云 OSS 的图片处理功能
    - 如果图片已经小于指定大小，不会进行缩放

---

## 八、常见问题

### Q1: 如何设置文件的访问权限？

使用 `uploadFileWithAcl` 方法上传文件时可以设置 ACL 权限：

```java
ossService.uploadFileWithAcl(
    "bucketName",
    "fileName.txt",
    inputStream,
    "text/plain",
    CannedAccessControlList.PublicRead  // 公开读
);
```

### Q2: 如何获取文件的元数据信息？

使用 `getObjectMetadata` 方法：

```java
ObjectMetadata metadata = ossService.getObjectMetadata("bucketName", "file.txt");
System.out.println("Size: " + metadata.getContentLength());
System.out.println("Type: " + metadata.getContentType());
```

### Q3: 如何列出指定文件夹下的所有文件？

使用 `listObjects` 方法：

```java
ObjectListing listing = ossService.listObjects("bucketName", "folder/");
for (OSSObjectSummary summary : listing.getObjectSummaries()) {
    System.out.println(summary.getKey());
}
```

### Q4: 如何处理大文件下载？

使用分段下载方法 `downloadCheckCursorFile`，自动将大文件切分为多个 5MB 的分段：

```java
List<InputStream> streams = ossService.downloadCheckCursorFile("bucketName", "largeFile.zip");
try {
    for (InputStream is : streams) {
        // 处理每个分段
    }
} finally {
    for (InputStream is : streams) {
        if (is != null) is.close();
    }
}
```

---

## 九、API 方法速查表

| 功能分类 | 方法名 | 说明 |
|---------|-------|------|
| **文件检查** | `doesObjectExist(bucket, key)` | 检查文件是否存在 |
| **文件上传** | `uploadFile(bucket, folder, file)` | 上传 File 对象 |
|  | `uploadFileWithReturnAddress(bucket, folder, file)` | 上传并返回 URL |
|  | `uploadFile(bucket, folder, key, stream, type)` | 上传流 |
|  | `uploadFileWithAcl(...)` | 带 ACL 权限上传 |
| **文件下载** | `downloadFile(bucket, key)` | 下载文件 |
|  | `downloadCheckCursorFile(bucket, key)` | 分段下载 |
|  | `downloadCursorFile(bucket, key, start, end)` | 按范围下载 |
|  | `downloadImageByScaling(bucket, key, maxSize)` | 下载图片（带缩放） |
| **文件删除** | `delete(bucket, key)` | 删除单个文件 |
|  | `deleteObjects(bucket, keys)` | 批量删除 |
| **URL 生成** | `generateUrl(bucket, path, expiration)` | 生成临时访问 URL |
| **文件拷贝** | `copyObject(srcBucket, srcKey, dstBucket, dstKey)` | 拷贝文件 |
| **追加上传** | `appendObject(bucket, key, stream, position)` | 追加内容到文件 |
| **分段上传** | `initiateMultipartUpload(bucket, key)` | 初始化分段上传 |
|  | `uploadPart(uploadId, bucket, key, stream, partNum, size)` | 上传分段 |
|  | `completeMultipartUpload(bucket, key, uploadId, tags)` | 完成分段上传 |
| **列出对象** | `listObjects(bucket, prefix)` | 列出对象 |
|  | `listBuckets()` | 列出所有桶 |
| **元数据** | `getObjectMetadata(bucket, key)` | 获取元数据 |
| **生命周期** | `getBucketLifecycle(bucket)` | 获取生命周期规则 |
|  | `setBucketLifecycle(bucket, rules)` | 设置生命周期规则 |
|  | `deleteBucketLifecycle(bucket)` | 删除生命周期规则 |

---