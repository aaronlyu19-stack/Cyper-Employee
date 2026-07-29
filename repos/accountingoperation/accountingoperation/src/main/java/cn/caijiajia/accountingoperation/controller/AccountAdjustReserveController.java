package cn.caijiajia.accountingoperation.controller;



import cn.caijiajia.accountingoperation.common.req.AccountAdjustReserveCommitReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAccountAdjustTrialReq;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.ReqTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.OperatorGroupEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.repayreserve.AccountAdjustReserveService;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;


@Api(value = "/accountAdjust",description = "账务调整")
@RestController
@RequestMapping("/accountAdjust")
public class AccountAdjustReserveController {


    @Autowired
    private AccountAdjustReserveService reserveService;
    @Autowired
    private ManualDeductCommonService manualDeductCommonService;


    @ApiOperation("试算接口")
    @RequestMapping(value = "/reserveAccountAdjustTrial", method = RequestMethod.POST)
    public AdjustOrderCalculateResp reserveAccountAdjustTrial(@RequestBody @Valid ReserveAccountAdjustTrialReq reserveReq) {
        return reserveService.reserveAccountAdjustTrial(reserveReq);
    }

    @ApiOperation("提交接口")
    @RequestMapping(value = "/accountAdjustReserveCommit", method = RequestMethod.POST)
    public void accountAdjustReserveCommit(@RequestBody @Valid AccountAdjustReserveCommitReq reserveReq) {
        reserveService.accountAdjustReserveCommit(reserveReq, Constants.OUTTER_INVOKE);
    }

    @ApiOperation("调账部门")
    @RequestMapping(value = "/accountAdjustOrg", method = RequestMethod.GET)
    public String accountAdjustOrg() {
        // 当前操作人所在部门
        String operatorUid = ParameterThreadLocal.getUid();
        return manualDeductCommonService.getUserOrgV2(ReqTypeEnum.REFUND, operatorUid);
    }

}
