package cn.caijiajia.channelcore.difference.vivo.entity.mqdto.bo;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 借款规则
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/22
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoLoanStrategy implements Serializable {
    private static final long serialVersionUID = -3767363583047623348L;
    /**
     * 借款期限限制
     **/
    private VivoPeriodRestriction periodRestriction;
    /**
     * 借款金额限制
     **/
    private VivoAmountRestriction amountRestriction;
    /**
     * 计息方式限制
     **/
    private VivoInterestTypeRestriction interestTypeRestriction;
    /**
     * 借款逾期限制
     **/
    private VivoOverdueRestriction overdueRestriction;
    /**
     * 还款方式限制
     **/
    private VivoRepaymentWayRestriction repaymentWayRestriction;
}