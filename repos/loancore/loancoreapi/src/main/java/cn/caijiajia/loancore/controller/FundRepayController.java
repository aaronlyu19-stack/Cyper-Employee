package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.req.*;
import cn.caijiajia.loancore.common.resp.*;
import cn.caijiajia.loancore.common.type.Indicator;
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
 * 资金账-还款相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Api(value = "资金账-还款")
@RestController
public class FundRepayController {

    @Autowired
    private RepayService repayService;
    @Autowired
    private RepayMapperProxy repayMapperProxy;

    /**
     * 资金账-还款申请
     *
     * @param req req
     * @return RepayApplyResp
     */
    @ApiOperation(value = "资金账-还款申请")
    @PostMapping(value = "/fund/repay/apply", produces = "application/json;charset=UTF-8")
    public RepayApplyResp fundRepayApply(@Valid @RequestBody RepayApplyReq req) {
        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(req);
        return repayService.fundRepayApply(repayBO);
    }

    /**
     * 资金账-还款入账-应结
     *
     * @param req req
     * @return RepayIncomeResp
     */
    @ApiOperation(value = "资金账-还款入账-应结")
    @PostMapping(value = "/fund/schd/actual/repay/income", produces = "application/json;charset=UTF-8")
    public RepayIncomeResp fundRepaySchdActualIncome(@Valid @RequestBody RepayIncomeReq req) {
        final RepayBO repayBO = repayMapperProxy.convertRepay(req);
        repayBO.setCompensate(Indicator.N);
        repayBO.getRepayDeductList().forEach(RepayDeductBO::valid);
        return repayService.fundRepaySchdActualIncome(repayBO);
    }

    /**
     * 资金账-还款入账
     *
     * @param req req
     * @return RepayIncomeResp
     */
    @ApiOperation(value = "资金账-还款入账")
    @PostMapping(value = "/fund/repay/income", produces = "application/json;charset=UTF-8")
    public RepayIncomeResp fundRepayIncome(@Valid @RequestBody RepayIncomeReq req) {
        final RepayBO repayBO = repayMapperProxy.convertRepay(req);
        repayBO.getRepayDeductList().forEach(RepayDeductBO::valid);
        return repayService.fundRepayIncome(repayBO);
    }

    /**
     * 资金账-还款解锁
     *
     * @param req req
     * @return RepayClearResp
     */
    @ApiOperation(value = "资金账-还款解锁")
    @PostMapping(value = "/fund/repay/clear", produces = "application/json;charset=UTF-8")
    public RepayClearResp fundRepayClear(@Valid @RequestBody RepayClearReq req) {
        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(req);
        return repayService.fundRepayClear(repayBO);
    }

}
