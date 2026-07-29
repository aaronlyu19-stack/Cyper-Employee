package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 资方H5跳转配置（按资方维度，REQ-34771）
 *
 * <p>作为 {@code fundH5RedirectBankConfig} Map 的 value，
 * key 为资方编码（如 "CITICCFC"），不在 map 中的资方视为不支持。
 *
 * <p>配置示例（JSON）：
 * <pre>
 * {
 *   "CITICCFC": {
 *     "enabled": true,
 *     "callbackUrl": "https://xxx/callback",
 *     "timeoutMs": 2000,
 *     "rateCap": "0.24"
 *   }
 * }
 * </pre>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FundH5RedirectBankConf {

    /** 是否启用H5跳转 */
    private Boolean enabled;

    /** 回调URL模板 */
    private String callbackUrl;

    /** 调用下游超时时间(ms) */
    private Integer timeoutMs;
}
