# 构建与部署

## 构建命令

| 环境 | 在线包构建 | 离线包构建 |
|------|-----------|-----------|
| 开发 (dev) | `pnpm build:dev` | `pnpm tar:dev` |
| 测试 (sit) | `pnpm build:sit` | `pnpm tar:sit` |
| 生产 (prod) | `pnpm build` | `pnpm tar` |

## 构建流程

```mermaid
flowchart LR
    A["源码\nsrc/"] --> B["Umi/Webpack\n编译"]
    B --> C["dist/\n在线包"]
    B --> D["zip/\n.zip 文件"]
    D --> E["mpaas zip\n离线包打包"]
    E --> F["convertToTar\nzip→tar"]
    F --> G[".tar 文件\nmPaaS 离线包"]
```

### 环境变量

```bash
# 在线包
UI_RUNTIME_ENV=prod umi build

# 离线包
UI_RUNTIME_ENV=sit UMI_ENV=offline umi build
# → postzip 自动执行 mpaas zip
```

## 部署

### 在线包

通过 BetterCDS 平台部署：
- 地址：`http://moka.dmz.prod.caijj.net/bettercdsmgr/#/devops?application=businessweb`
- 快捷命令：`pnpm deploy`（打开部署页面）

### 离线包

1. **版本号更新**（上线前必做）：
   ```bash
   pnpm patchversion   # patch 版本号 +1
   # 或
   pnpm minorversion   # minor 版本号 +1
   # 或
   pnpm majorversion   # major 版本号 +1
   ```

2. **构建离线包**：
   ```bash
   pnpm tar            # 生产环境
   ```

3. **通过 BetterCDS 上传离线包**

### 版本号规则

- 格式：`major.minor.patch`
- 当前版本见 `package.json` 的 `version` 字段
- 每次上线离线包前必须更新版本号
- 版本号规则详见：`http://wiki.caijj.net/pages/viewpage.action?pageId=116990978`

## 灰度发布

离线包支持灰度发布，通过 mPaaS 平台配置灰度策略。

## 提交规范

- 格式：`<type>(<STORY/REQ编号>): <描述>`
- 详细规范：http://wiki.caijj.net/pages/viewpage.action?pageId=227964574
- 项目配置了 Commitlint，不符合规范的提交将**无法推送至远端 Git 服务器**

## 回滚

- 在线包：通过 BetterCDS 回退到上一个版本
- 离线包：通过 mPaaS 平台回退版本

## Gaps

- 灰度发布的具体配置步骤需要运维团队补充
- 回滚操作的详细 SOP 需要运维团队补充
