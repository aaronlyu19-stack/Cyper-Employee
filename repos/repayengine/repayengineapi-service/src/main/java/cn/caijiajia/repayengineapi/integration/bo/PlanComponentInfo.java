package cn.caijiajia.repayengineapi.integration.bo;

import cn.caijiajia.loancore.common.type.TermComponentType;
import lombok.*;

/**
 * 分期成分明细
 * @description: 分期成分明细
 * @author: wuqingwu
 * @create: 2024/09/23 17:02
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanComponentInfo {

    /**
     * 还款成分
     */
    private TermComponentType componentsEnum;

    /**
     * 本次还款金额
     */
    private Integer repayAmount;
    /**
     * 应还金额
     */
    private Integer scheduledAmount;

}
