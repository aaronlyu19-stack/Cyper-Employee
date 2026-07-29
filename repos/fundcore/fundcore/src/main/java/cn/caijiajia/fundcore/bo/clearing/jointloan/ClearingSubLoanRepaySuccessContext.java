package cn.caijiajia.fundcore.bo.clearing.jointloan;

import cn.caijiajia.fundcore.bo.clearing.ClearingContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 联合贷还款成功后二清上下文
 *
 * @author 黄士民
 * @date 2025/5/13 20:23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClearingSubLoanRepaySuccessContext extends ClearingContext {

    /**
     * 入参 start
     */
    /**
     * 还款交易BO
     */
    private RepayTransBo repayTransBo;

    /**
     * 入参 end
     */


    /** 上下文 的记录 start */

    /**
     * 变更的还款计划集合
     */
    private List<SubRepayPlanItemBo> changeRepayPlanItemList;

    /**
     * 原始的还款计划
     */
    private Map<Integer, SubRepayPlanItemBo> oriRepayPlanItemBoMap;

    /**
     * 订单表
     */
    private StageOrder stageOrder;
}
