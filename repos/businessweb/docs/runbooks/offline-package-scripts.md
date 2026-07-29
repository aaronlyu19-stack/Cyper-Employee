# 离线包辅助脚本

本文档说明项目中两个离线包辅助脚本的功能和使用方式。

## 脚本功能

### `script/zipToTarAndGenerateQRCode.js`（打包转换脚本）

- **自动转换**：将 `zip/` 目录下的 `.zip` 压缩包转换为 mPaaS 平台所需的 `.tar` 格式
- **二维码生成**：
  - 生成用于**替换离线包**的二维码（包含 `package.json` 中的 `appId`，供 mPaaS 扫码使用）
  - 生成用于**清除本地所有离线包缓存**的二维码
- **环境清理**：自动处理临时文件

### `script/serveTar.js`（本地服务脚本）

- **HTTP 服务**：启动轻量级 HTTP 服务器，托管 `.tar` 文件
- **IP 自动检测**：获取局域网 IP，生成移动端可访问的下载链接
- **下载二维码**：为每个 `.tar` 文件生成控制台二维码，手机扫码即可下载

## 使用方式

### 一键启动（推荐）

```bash
pnpm serve:tar
# 自动执行：清理 → 构建 SIT 离线包 → zip→tar 转换 → 启动 HTTP 服务
```

### 分步执行

```bash
pnpm tar:sit       # 构建 SIT 离线包（清理 + 构建 + 转换）
pnpm serve          # 启动本地 HTTP 服务
```

### 下载离线包

1. 手机与电脑连接同一 Wi-Fi
2. 服务启动后控制台输出下载链接和二维码
3. 手机扫码直接下载 `.tar` 文件

## 接入新项目

### 步骤 1：复制脚本

将以下文件复制到目标项目的 `script/` 目录：
- `script/zipToTarAndGenerateQRCode.js`
- `script/serveTar.js`

### 步骤 2：安装依赖

```bash
pnpm add -D adm-zip tar qrcode
```

### 步骤 3：配置 `package.json`

确保 `appId` 字段正确（mPaaS 平台注册的应用 ID）：

```json
{
  "appId": "YOUR_MPAAS_APP_ID_HERE"
}
```

添加脚本命令：

```json
{
  "scripts": {
    "cleanCache": "rm -rf ./zip ./dist",
    "convertToTar": "node ./script/zipToTarAndGenerateQRCode.js",
    "tar": "npm run cleanCache && npm run zip && npm run convertToTar",
    "tar:sit": "npm run cleanCache && npm run zip:sit && npm run convertToTar",
    "serve": "node script/serveTar.js",
    "serve:tar": "npm run tar:sit && npm run serve"
  }
}
```

其中 `zip` 和 `zip:sit` 命令需根据目标项目实际的构建配置调整，确保能在 `zip/` 目录下生成 `.zip` 文件。
