package cn.caijiajia.fundcore.bo.credit;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountInfoResp implements IBaseResult {
    /**
     * 可用额度
     */
    private Integer availAmount;

    /**
     * 盖帽前资方返回的可用授信额度
     */
    private Integer creditAvailableLimitBeforeCap;

    /**
     * 授信额度
     */
    private Integer approveAmount;

    /**
     * 盖帽前资方返回的授信额度
     */
    private Integer creditLimitBeforeCap;

    /**
     * 授信开始日期, yyyyMMdd
     */
    private String creditStartDate;

    /**
     * 授信截止日期, yyyyMMdd
     */
    private String creditEndDate;

    /**
     * 其他信息
     */
    private String respInfo;

    private StatusEnum status;
    private String retCode;
    private String retMsg;

    /**
     * agent 区分新老用户
     */
    private String agent;

    /**
     * 账户状态
     */
    private String accountStatus;
    /**
     * 账户状态 湖北消金/我来数科
     * N：正常
     * P：暂时停用(客户申请)
     * F：冻结
     * E：已过激活期限，已失效
     * C：已注销
     */
    private String acctStatus;

    /**
     * 客户对资年华利率
     */
    private BigDecimal fundInterestRate;

    /**
     * 临时总额度
     */
    private Integer temporaryTotalLimit;

    /**
     * 临时可用额度
     */
    private Integer temporaryAvailableLimit;

    /**
     * 临额到期日yyyy-MM-dd
     */
    private String temporaryDueDate;

}
