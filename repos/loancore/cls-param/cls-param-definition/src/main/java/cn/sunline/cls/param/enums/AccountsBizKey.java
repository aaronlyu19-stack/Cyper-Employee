package cn.sunline.cls.param.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 账户平台业务数据key
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/9
 */
@Getter
@AllArgsConstructor
public enum AccountsBizKey {

    /**
     * 累计未结清的本金
     */
    TOTAL_UN_SETTLE_PRINCIPLE("totalPrinciple"),
    /**
     * 借款期数
     */
    LOAN_TERM("term"),
    /**
     * 借款定价
     */
    LOAN_RISK_PRICE("riskPrice");
    final private String code;
}
