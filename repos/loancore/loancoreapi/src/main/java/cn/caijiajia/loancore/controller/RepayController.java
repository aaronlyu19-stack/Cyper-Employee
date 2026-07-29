package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.req.*;
import cn.caijiajia.loancore.common.resp.*;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayDeductBO;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * <pre>
 * 还款相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Api(value = "还款")
@RestController
public class RepayController {

    @Autowired
    private RepayService repayService;
    @Autowired
    private RepayMapperProxy repayMapperProxy;

    /**
     * 还款试算
     *
     * @param req req
     * @return RepayTrialResp
     */
    @ApiOperation(value = "还款试算")
    @PostMapping(value = "/repay/trial", produces = "application/json;charset=UTF-8")
    public RepayTrialResp repayTrial(@Valid @RequestBody RepayTrialReq req) {
        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(req);
        return repayService.repayTrial(repayBO);
    }

    /**
     * 还款申请
     *
     * @param req req
     * @return RepayApplyResp
     */
    @ApiOperation(value = "还款申请")
    @PostMapping(value = "/repay/apply", produces = "application/json;charset=UTF-8")
    public RepayApplyResp repayApply(@Valid @RequestBody RepayApplyReq req) {
        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(req);
        return repayService.repayApply(repayBO);
    }

    /**
     * 还款入账
     *
     * @param req req
     * @return RepayIncomeResp
     */
    @ApiOperation(value = "还款入账")
    @PostMapping(value = "/repay/income", produces = "application/json;charset=UTF-8")
    public RepayIncomeResp repayIncome(@Valid @RequestBody RepayIncomeReq req) {
        final RepayBO repayBO = repayMapperProxy.convertRepay(req);
        repayBO.getRepayDeductList().forEach(RepayDeductBO::valid);
        return repayService.repayIncome(repayBO);
    }

    /**
     * 还款解锁
     *
     * @param req req
     * @return RepayClearResp
     */
    @ApiOperation(value = "还款解锁")
    @PostMapping(value = "/repay/clear", produces = "application/json;charset=UTF-8")
    public RepayClearResp repayClear(@Valid @RequestBody RepayClearReq req) {
        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(req);
        return repayService.repayClear(repayBO);
    }

    /**
     * 还款入账明细查询
     *
     * @param req req
     * @return RepayIncomeQueryResp
     */
    @ApiOperation(value = "还款入账明细查询")
    @PostMapping(value = "/repay/incomeQuery", produces = "application/json;charset=UTF-8")
    public RepayIncomeQueryResp repayIncomeQuery(@Valid @RequestBody RepayIncomeQueryReq req) {
        return repayService.repayIncomeQuery(req);
    }
}
