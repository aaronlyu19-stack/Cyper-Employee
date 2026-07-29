package cn.caijiajia.fundcore.service.fundcore.repay.check;

import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_TRIAL_AMOUNT_CHECK;

/**
 * @author machi
 */
public interface IRepayTrialCheckService {

    /**
     * 提前结清校验
     *
     * @param repayTransBo   还款流程参数 BO
     * @param repayTrialResp 还款试算结果BO
     * @return true-校验通过，false-校验不通过
     */
    boolean repayTrialCheck(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp);

    /**
     * 设置还款试算检验结果
     *
     * @param repayTrialResp 还款试算结果BO
     * @param retMsg         检验结果需要返回的信息
     */
    default void putRepayTrialCheckResult(RepayTrialResp repayTrialResp, String retMsg) {
        Map<String, Object> extraParam = Optional.ofNullable(repayTrialResp.getExtraParam()).orElse(new HashMap<>(2));
        extraParam.put(FACT_TRIAL_AMOUNT_CHECK, retMsg);
        repayTrialResp.setExtraParam(extraParam);
    }
}
