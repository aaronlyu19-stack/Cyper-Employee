package cn.caijiajia.fundcore.service.fundcore.repay.check;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;

import java.util.List;

/**
 * 还款校验接口
 *
 * @Author wangjingyuan
 * @Date 2019-06-06 11:11
 * @Version 1.0
 **/
public interface IRepayCheckService {

    /**
     * 还款前置检查
     *
     * @param bank
     * @param plans
     */
    void check(String bank, List<RepayReq.StagePlanBo> plans);

    /**
     * 是否提前结清
     *
     * @param repayTransBo {@link RepayTransBo}
     * @return true:提前结清，false：非提前结清
     */
    boolean isSettleAdvance(RepayTransBo repayTransBo);
}
