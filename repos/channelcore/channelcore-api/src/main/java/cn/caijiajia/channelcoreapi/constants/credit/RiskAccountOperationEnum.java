package cn.caijiajia.channelcoreapi.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 额度账户操作记录枚举
 *
 * @author wangtaotao
 * @date 2025/2/18 17:15
 */
@Getter
@AllArgsConstructor
public enum RiskAccountOperationEnum {
    /**
     * 授信额度调整
     */
    CREDIT_LIMIT_CHANGE,
    /**
     * 管制码调整
     */
    BLOCK_CODE_CHANGE,
    /**
     * 额度有效期调整
     */
    EXPIRE_CHANGE,
    /**
     * 定价调整
     */
    PRICING_CHANGE,
    /**
     * 额度恢复
     */
    LIMIT_RECOVER,

}
