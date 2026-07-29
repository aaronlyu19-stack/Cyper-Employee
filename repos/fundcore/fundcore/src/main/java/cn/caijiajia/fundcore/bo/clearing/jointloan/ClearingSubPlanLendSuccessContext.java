package cn.caijiajia.fundcore.bo.clearing.jointloan;

import cn.caijiajia.fundcore.bo.clearing.ClearingContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanReceiptBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 放款成功后同步子分期还款计划内容
 *
 * @author 黄士民
 * @date 2025/5/13 20:22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClearingSubPlanLendSuccessContext extends ClearingContext {

    /**
     * 子借据信息包含还款计划
     */
    private List<SubLoanReceiptBo> subLoanReceiptBoList;

    /**
     * 资方
     */
    private String bank;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 订单
     */
    private StageOrder stageOrder;

    /**
     * 分期计划来自repayPlan表
     */
    private List<RepayPlanItemBo> repayPlans;

    /**
     * 上游流水号
     */
    private String loanLifeToken;

    /**
     * 场景
     */
    private ClearingChangeSceneEnum sceneEnum;

    /**
     * 业务发生时间
     */
    private Date changeSceneTime;

    /**
     * 放款成功结果
     */
    private QuotaHandleResult lendResult;
}
