package cn.caijiajia.fundcore.service.fundcore.repay.check;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;

import java.util.List;
import java.util.Map;

/**
 * Created by zhanghao on 2019/6/14.
 */
public interface IRepayCheckServiceV2 {
    /**
     * 还款前置检查
     *
     * @param bank
     * @param plans
     */
    Map<String, Integer> check(String bank, List<RepayReq.StagePlanBo> plans);

    /**
     * 还款前置检查
     *
     * @param bank
     * @param plans
     */
    Map<String, Integer> check(String bank, List<RepayReq.StagePlanBo> plans, Integer repayTotalAmount);

    /**
     * 还款检查
     *
     * @param repayTransBo 还款流程参数
     * @return 检查结果map(key : 检查项 ， value : 检查结果)
     */
    Map<String, Integer> check(RepayTransBo repayTransBo);
}
