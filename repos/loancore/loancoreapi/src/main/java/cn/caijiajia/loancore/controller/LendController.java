package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.common.req.LendRateTrialReq;
import cn.caijiajia.loancore.common.req.LendTrialReq;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.common.resp.LendRateTrialResp;
import cn.caijiajia.loancore.common.resp.LendTrialResp;
import cn.caijiajia.loancore.component.service.LendService;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * <pre>
 * 借款相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Api(value = "借款")
@RestController
public class LendController {

    @Autowired
    private LendService lendService;

    private static final String ENJOY_PAY = "ENJOY_PAY";

    /**
     * 借款费率试算
     *
     * @param req req
     * @return LendRateTrialResp
     */
    @ApiOperation(value = "借款费率试算")
    @PostMapping(value = "/lend/rate/trial", produces = "application/json;charset=UTF-8")
    public LendRateTrialResp lendRateTrial(@Valid @RequestBody LendRateTrialReq req) {
        return null;
    }

    /**
     * 借款试算
     *
     * @param req req
     * @return LendTrialResp
     */
    @ApiOperation(value = "借款试算")
    @PostMapping(value = "/lend/trial", produces = "application/json;charset=UTF-8")
    public LendTrialResp lendTrial(@Valid @RequestBody LendTrialReq req) {
        return lendService.lendTrial(req);
    }

    /**
     * 借款入账
     *
     * @param req req
     * @return LendIncomeResp
     */
    @ApiOperation(value = "借款入账")
    @PostMapping(value = "/lend/income", produces = "application/json;charset=UTF-8")
    public LendIncomeResp lendIncome(@Valid @RequestBody LendIncomeReq req) {
        // ~ 2025-02-26 因还享花放款卡单，还享花产品bankCardId可为空
        if (!ENJOY_PAY.equals(req.getWithdraw().getProductCd()) && StringUtils.isEmpty(req.getWithdraw().getBankCardId())) {
            throw ExceptionUtils.newArgumentException("放款卡id【bankCardId】不能为空");
        }
        if (ENJOY_PAY.equals(req.getWithdraw().getProductCd()) && req.getWithdraw().getFirstRepaymentDate() == null) {
            throw ExceptionUtils.newArgumentException("ENJOY_PAY产品首期还款日【firstRepaymentDate】不能为空");
        }
        return lendService.lendIncome(req);
    }
}
