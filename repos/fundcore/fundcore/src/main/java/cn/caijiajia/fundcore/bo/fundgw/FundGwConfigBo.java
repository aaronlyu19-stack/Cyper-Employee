package cn.caijiajia.fundcore.bo.fundgw;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 网关配置BO
 *
 * @author 黄士民
 * @date 2025/6/7 10:29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FundGwConfigBo {

    /**
     * 网关appId
     */
    private String appId;

    /**
     * 网关interfaceId
     */
    private String interfaceId;

    /**
     * 后续限流使用key
     */
    private String rateLimitKey;
}
