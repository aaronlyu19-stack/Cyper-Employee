package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.AopSlice;
import cn.caijiajia.hbloandeal.annotation.InitBaseParams;
import cn.caijiajia.hbloandeal.annotation.PreLoanAopSlice;
import cn.caijiajia.hbloandeal.annotation.VerifySession;
import cn.caijiajia.hbloandeal.aspect.PreLoanSliceType;
import cn.caijiajia.hbloandeal.aspect.SliceType;
import cn.caijiajia.hbloandeal.common.req.RepaymentWithoutWorryReq;
import cn.caijiajia.hbloandeal.common.resp.RepaymentWithoutWorryResp;
import cn.caijiajia.hbloandeal.lend.req.TryLendReq;
import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import cn.caijiajia.hbloandeal.lend.v3.SecurityLendReq;
import cn.caijiajia.hbloandeal.lend.v3.SecurityLendResp;
import cn.caijiajia.hbloandeal.lend.v3.SecurityPreLendReq;
import cn.caijiajia.hbloandeal.service.HbEasyService;
import cn.caijiajia.hbloandeal.service.lend.TryLendService;
import cn.caijiajia.hbloandeal.service.lendv3.confirmLend.ConfirmLendV3Service;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;
import java.util.UUID;

/**
 * 借款 -- 老版本客户端
 *
 * @author wangtingting
 */
@RestController
@RequestMapping("/lend")
@Api(description = "借款")
public class LendController {

    @Autowired
    private TryLendService tryLendService;

    @Autowired
    private HbEasyService hbEasyService;

    @Autowired
    private ConfirmLendV3Service confirmLendV3Service;

    @Autowired
    private ModelMapper modelMapper;


    @ApiOperation("借款")
    @AopSlice(sliceType = {SliceType.INTERVAL})
    @VerifySession
    @RequestMapping(value = "/tryLend", method = RequestMethod.GET)
    public TryLendResp tryLend(TryLendReq tryLendReq) {
        tryLendReq.setUid(ParameterThreadLocal.getUid());
        if (null == tryLendReq.getLoanLifeToken()) {
            String loanLifeToken = UUID.randomUUID().toString();
            tryLendReq.setLoanLifeToken(loanLifeToken);
        }
        TryLendResp tryLendResp = tryLendService.tryLend(tryLendReq);
        tryLendResp.setLoanLifeToken(tryLendReq.getLoanLifeToken());
        return tryLendResp;
    }

    @ApiOperation("借款(post)")
    @AopSlice(sliceType = {SliceType.INTERVAL})
    @VerifySession
    @RequestMapping(value = "/post/tryLend", method = RequestMethod.POST)
    public TryLendResp postTryLend(@RequestBody TryLendReq tryLendReq) {
        tryLendReq.setUid(ParameterThreadLocal.getUid());

        if (null == tryLendReq.getLoanLifeToken()) {
            String loanLifeToken = UUID.randomUUID().toString();
            tryLendReq.setLoanLifeToken(loanLifeToken);
        }
        TryLendResp tryLendResp = tryLendService.tryLend(tryLendReq);
        tryLendResp.setLoanLifeToken(tryLendReq.getLoanLifeToken());
        return tryLendResp;
    }


    @ApiOperation("还呗无忧")
    @RequestMapping(value = "/repaymentWithoutWorry", method = RequestMethod.POST)
    public RepaymentWithoutWorryResp getRepaymentWithoutWorryInfo(@Valid @RequestBody RepaymentWithoutWorryReq req) {
        return hbEasyService.getRepaymentWithoutWorryInfo(req);
    }

    /**
     * 获取费率
     */
    @RequestMapping(value = "/lend/feeRate", method = RequestMethod.GET)
    public String getFeeRate(@RequestParam Map<String, String> params) {
        return hbEasyService.getFeeRate(params);
    }

    @ApiOperation("借款安全验证-预借款")
    @RequestMapping(value = "/preLend/securityLend", method = RequestMethod.POST)
    @PreLoanAopSlice(preLoanSliceType = PreLoanSliceType.INTERVAL)
    @VerifySession
    @InitBaseParams
    public SecurityLendResp securityLend(@RequestBody SecurityPreLendReq req) {
        req.setUid(ParameterThreadLocal.getUid());
        SecurityLendReq securityLendReq = modelMapper.map(req, SecurityLendReq.class);
        return confirmLendV3Service.preLoanSecurityLend(securityLendReq);
    }

}
