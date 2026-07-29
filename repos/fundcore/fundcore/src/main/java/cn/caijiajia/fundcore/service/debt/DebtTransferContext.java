package cn.caijiajia.fundcore.service.debt;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 债务转让上下文，用于承载债务转让过程中所需的各类信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DebtTransferContext {

    /**
     * 当前资方支持债转的资金包
     */
    private String assetId;

    /**
     * 待过滤订单
     */
    private StageOrder stageOrder;

    /**
     * 待过滤的还款计划
     */
    private List<RepayPlanItemBo> originRepayPlanItemBoList;

    /**
     * 资金配置中心还款环节配置
     */
    FundConfigFundRepayRule fundConfigFundRepayRule;

    /**
     * 债转总本金
     */
    private Integer debtTotalPrincipal;

    /**
     * 债转总利息
     */
    private Integer debtTotalInterest;

    /**
     * 债转总金额
     */
    private Integer debtTotalAmount;

    /**
     * 债转还款计划
     */
    private List<RepayPlanItemBo> debtRepayPlanItemBoList;

}
