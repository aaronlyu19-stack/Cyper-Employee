package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.req.DeductReq;
import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.DeductResp;
import cn.caijiajia.loancore.component.bo.repay.DeductBO;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.service.deduct.DeductService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;


@Api(value = "扣款")
@RestController
public class DeductController {
    @Autowired
    private DeductService deductService;

    /**
     * 扣款记账
     *
     * @param deductReq deductReq
     * @return DeductResp
     */
    @ApiOperation(value = "扣款记账")
    @PostMapping(value = "/deduct/income", produces = "application/json;charset=UTF-8")
    public DeductResp deductIncome(@Valid @RequestBody DeductReq deductReq) {
        DeductBO deductBO = RepayMapper.INSTANCE.convertDeduct(deductReq);
        deductService.deductIncome(deductBO);
        return BaseResp.newSuccessResp(new DeductResp());
    }

}
