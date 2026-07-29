# 安全规范

## XSS 防护

- 禁止使用 `dangerouslySetInnerHTML`，除非内容经过严格过滤
- 使用 `@/utils/richText` 的 `formatRichText` 处理富文本内容
- URL 参数通过 `composeParams()` 统一解析，避免手动拼接

## 敏感数据

- 银行卡号展示时必须脱敏（仅显示后 4 位）
- 手机号展示时中间 4 位用 `*` 替代
- 金额字段统一使用「分」作为内部单位，展示时转换为元

## 依赖审计

- 使用 pnpm 的 lockfile 机制确保依赖一致性
- 禁止安装来源不明的第三方包
- 定期检查 `pnpm audit` 报告

## 代码审查清单

- [ ] 新增的 URL 跳转是否使用了 `ShuheAPI.openUrl()` 而非直接 `window.location`
- [ ] 接口请求是否使用了 `@/utils/repaymentRequest`
- [ ] 设备检测是否使用了 `@shuhejs/device` 而非自行解析 UA
- [ ] 是否存在硬编码的 API 地址或密钥
- [ ] 用户输入是否经过校验
