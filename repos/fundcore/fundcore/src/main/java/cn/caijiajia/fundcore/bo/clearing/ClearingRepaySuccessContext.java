package cn.caijiajia.fundcore.bo.clearing;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 二清 还款成功上下文
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ClearingRepaySuccessContext extends ClearingContext {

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
    private List<RepayPlanItemBo> changeRepayPlanItemList;

    /**
     * 原始的还款计划
     */
    private Map<Integer, RepayPlanItemBo> oriRepayPlanItemBoMap;

    /**
     * 订单表
     */
    private StageOrder stageOrder;

    /** 上下文 的记录 end */

}
