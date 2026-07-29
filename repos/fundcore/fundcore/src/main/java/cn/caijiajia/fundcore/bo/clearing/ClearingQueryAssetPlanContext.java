package cn.caijiajia.fundcore.bo.clearing;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 二清 查询资方还款计划上下文
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ClearingQueryAssetPlanContext extends ClearingContext {

    /**
     * 还款订单
     */
    private StageOrder stageOrder;

    private String uid;

    private String bank;

    /**
     * 借据号
     */
    private String loanNo;

    /**
     * token
     */
    private String accessToken;

    /**
     * 本地还款计划
     */
    private List<StagePlan> stagePlanList;

    /**
     * 还款上下文
     */
    private RepayReq repayReq;

}
