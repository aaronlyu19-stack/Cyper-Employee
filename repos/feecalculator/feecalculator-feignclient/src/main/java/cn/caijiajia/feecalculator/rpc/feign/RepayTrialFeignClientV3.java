package cn.caijiajia.feecalculator.rpc.feign;

import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialVirtuallyReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialVirtuallyRespV3;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * @desc：
 * @date：2020-12-08 16:17
 * @author：zx
 */
@FeignClient(name = "feecalculator", path = "/feecalculator")
public interface RepayTrialFeignClientV3 {


    /**
     * 还款试算V3
     *
     * @param repaymentTrialReqV3
     * @return
     */
    @PostMapping(value = "/repaymentTrial/v3")
    RepaymentTrialRespV3 repayTrial(RepaymentTrialReqV3 repaymentTrialReqV3);

    /**
     * 账期制还款试算接口
     *
     * @param billRepaymentTrialReq
     * @return
     */
    @PostMapping(value = "/repaymentTrial/bill/v3")
    BillRepaymentTrialResp billRepayTrial(BillRepaymentTrialReq billRepaymentTrialReq);

    /**
     * 虚拟试算接口
     * @param virtuallyReqV3
     * @return
     */
    @PostMapping(value = "/repaymentTrial/virtually/v3")
    @ApiOperation(value = "订单制虚拟还款试算")
    RepaymentTrialVirtuallyRespV3 virtuallyRepayTrial(@Valid @RequestBody RepaymentTrialVirtuallyReqV3 virtuallyReqV3);

}
