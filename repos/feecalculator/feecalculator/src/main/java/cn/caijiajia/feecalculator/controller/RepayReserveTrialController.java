package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.common.req.repay.RepayReserveReq;
import cn.caijiajia.feecalculator.common.resp.repay.RepayReserveResp;
import cn.caijiajia.feecalculator.service.repaytrial.RepayReserveTrialService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author zhangxin
 * @date 2020-06-08 13:49
 */
@RestController
@Api(value = "还款冲销试算接口")
public class RepayReserveTrialController {

    @Autowired
    private RepayReserveTrialService repayReserveTrialService;


    @ApiOperation(value = "还款冲销试算")
    @PostMapping("/reserveTrial")
    public RepayReserveResp reserveTrial(@Valid @RequestBody RepayReserveReq repayReserveReq){
        return repayReserveTrialService.reserveTrial(repayReserveReq);
    }


}
