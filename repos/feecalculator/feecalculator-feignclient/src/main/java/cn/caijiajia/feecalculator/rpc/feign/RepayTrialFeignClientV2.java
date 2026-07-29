package cn.caijiajia.feecalculator.rpc.feign;

import cn.caijiajia.feecalculator.common.req.repay.RepayReserveReq;
import cn.caijiajia.feecalculator.common.resp.repay.RepayReserveResp;
import cn.caijiajia.feecalculator.common.v2.req.repay.BankIncomeTrialReq;
import cn.caijiajia.feecalculator.common.v2.req.repay.IncomeTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepaymentTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.BankIncomeTrialResp;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeTrialRespV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialRespV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RepaymentTrialRespV2;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * @desc：
 * @date：2019-06-25 16:17
 * @author：lujie
 */
@FeignClient(name = "feecalculator", path = "/feecalculator")
public interface RepayTrialFeignClientV2 {

    /**
     * 还款试算V2，支持优惠券
     *
     * @param repaymentTrialReqV2
     * @return
     */
    @PostMapping(value = "/repaymentTrial/v2")
    RepaymentTrialRespV2 repaymentTrial(RepaymentTrialReqV2 repaymentTrialReqV2);

    /**
     * 入账试算v2
     *
     * @param incomeTrialReqV2
     * @return
     */
    @PostMapping(value = "/repayIncomeTrial/v2")
    IncomeTrialRespV2 incomeTrial(IncomeTrialReqV2 incomeTrialReqV2);


    /**
     * IRR36退款试算v2
     * @param refundTrialReqV2
     * @return
     */
    @PostMapping(value = "/refundTrial/v2")
    RefundTrialRespV2 refundTrial(RefundTrialReqV2 refundTrialReqV2);

    /**
     * 还款冲销试算
     * @param repayReserveReq
     * @return
     */
    @PostMapping("/reserveTrial")
    RepayReserveResp reserveTrial(RepayReserveReq repayReserveReq);

    /**
     * 资方入账试算接口
     * @param bankIncomeTrialReq
     * @return
     */
    @PostMapping(value = "/repayIncomeTrial/bank")
    BankIncomeTrialResp bankIncomeTrial(BankIncomeTrialReq bankIncomeTrialReq);

}
