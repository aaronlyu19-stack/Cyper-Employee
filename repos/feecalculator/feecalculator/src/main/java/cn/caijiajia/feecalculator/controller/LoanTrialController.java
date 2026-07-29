package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialLightReq;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanExtraFeeTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialLightAssetResp;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanExtraFeeTrialResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialLightAssetBo;
import cn.caijiajia.feecalculator.service.v2.loantrial.LoanExtraFeeTrialService;
import cn.caijiajia.feecalculator.service.v2.loantrial.LoanTrialLightAssetService;
import cn.caijiajia.feecalculator.service.v2.loantrial.LoanTrialService;
import io.swagger.annotations.ApiOperation;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author yinjiaqi
 * @Date 2020/5/8 19:16
 */
@RestController
public class LoanTrialController {

    @Autowired
    private LoanTrialService loanTrialService;
    @Autowired
    private LoanTrialLightAssetService loanTrialLightAssetService;
    @Autowired
    private LoanExtraFeeTrialService loanExtraFeeTrialService;

    @ApiOperation("重资产借款试算")
    @PostMapping(value = "/loanTrial")
    public LoanTrialResp getLoanTrial(@Valid @RequestBody LoanTrialReq loanTrialReq) {
        LoanTrialBo loanTrialBo = new LoanTrialBo();
        BeanCopyUtil.copy(loanTrialReq, loanTrialBo);
        loanTrialBo.setCoupon(loanTrialReq.getCoupon());
        loanTrialBo.setAccountConfig(loanTrialReq.getAccountConfig());
        loanTrialBo.setBankStagePlans(loanTrialReq.getBankStagePlans());
        loanTrialBo.setLendDate(new DateTime(loanTrialBo.getLendDate()).withTimeAtStartOfDay().toDate());
        return loanTrialService.loanTrial(loanTrialBo);
    }

    @ApiOperation("轻资产借款试算")
    @PostMapping(value = "/lightLoanTrial")
    public LoanTrialLightAssetResp lightLoanTrial(@Valid @RequestBody LoanTrialLightReq loanTrialLightReq) {
        LoanTrialLightAssetBo loanTrialBo = new LoanTrialLightAssetBo();
        BeanCopyUtil.copy(loanTrialLightReq, loanTrialBo);
        loanTrialBo.setLendDate(new DateTime(loanTrialBo.getLendDate()).withTimeAtStartOfDay().toDate());
        return loanTrialLightAssetService.loanTrial(loanTrialBo);
    }

    @ApiOperation("额外费用借款模拟试算")
    @PostMapping(value = "/loanExtraFeeTrial")
    public LoanExtraFeeTrialResp loanExtraFeeTrial(@Valid @RequestBody LoanExtraFeeTrialReq loanExtraFeeTrialReq) {
        return loanExtraFeeTrialService.loanExtraFeeTrial(loanExtraFeeTrialReq);
    }

}
