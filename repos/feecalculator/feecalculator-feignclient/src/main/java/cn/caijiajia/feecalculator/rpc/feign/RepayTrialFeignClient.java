package cn.caijiajia.feecalculator.rpc.feign;

import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RefundTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.RefundTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepayTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @desc：
 * @date：2019-06-25 16:17
 * @author：lujie
 */
@FeignClient(name = "feecalculator", path = "/feecalculator")
public interface RepayTrialFeignClient {

    /**
     * 还款试算接口
     *
     * @param repayTrialReq
     */
    @Deprecated
    @PostMapping(value = "/repayTrial")
    RepayTrialResp getLendTrial(@RequestBody RepayTrialReq repayTrialReq);

    /**
     * 还款试算接口
     *
     * @param repayTrialReq
     */
    @PostMapping(value = "/repayTrial")
    RepayTrialResp repayTrial(@RequestBody RepayTrialReq repayTrialReq);

    /**
     * 新还款试算，支持优惠券
     *
     * @param repaymentTrialReq
     * @return
     */
    @PostMapping("/repaymentTrial")
    RepaymentTrialResp repaymentTrial(RepaymentTrialReq repaymentTrialReq);

    /**
     * 入账试算
     * @param incomeTrialReq
     * @return
     */
    @PostMapping("/repayIncomeTrial")
    IncomeTrialResp incomeTrial(IncomeTrialReq incomeTrialReq);

    /**
     * IRR36退款试算【废弃】
     * @param refundTrialReq
     * @return
     */
    @Deprecated
    @PostMapping("/refundTrial")
    RefundTrialResp refundTrial(RefundTrialReq refundTrialReq);
}
