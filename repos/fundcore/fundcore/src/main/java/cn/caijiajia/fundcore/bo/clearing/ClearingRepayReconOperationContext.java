package cn.caijiajia.fundcore.bo.clearing;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author MJC
 * @create 2021/12/13
 * @desc 二清还款对账操作指令上下文存储
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ClearingRepayReconOperationContext {

    /**
     * 是否累加
     */
    private boolean ifAccum = false;

    /**
     * 订单
     */
    private StageOrder stageOrder;

    /**
     * 二清还款信息
     */
    private List<RepayPlanItemBo> repayPlanItemBoList;

    /**
     * 资方状态
     */
    private StagePlanStatusEnum fundStatus;

}
