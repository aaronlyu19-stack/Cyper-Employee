package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.LightAssetGuideResp;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.LoanRiskResultsReq;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.LoanRiskResultsResp;
import cn.caijiajia.hbloandeal.service.lendv2.confirmlend.LightAssetGuideService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/light")
@Api(description = "轻资产引流接口")
public class LightGuideController {
    @Autowired
    private LightAssetGuideService lightAssetGuideService;

    @ApiOperation("获取风控审核引导结果页")
    @RequestMapping(value = "/loanRiskResult", method = RequestMethod.POST)
    public LoanRiskResultsResp getLoanRiskResultReq(@RequestBody LoanRiskResultsReq loanRiskResultsReq) {
        loanRiskResultsReq.setUid(ParameterThreadLocal.getUid());
        return lightAssetGuideService.getLoanRiskResultsResp(loanRiskResultsReq);
    }

    @ApiOperation("H5轻资产引流页")
    @RequestMapping(value = "/guideLightAsset", method = RequestMethod.POST)
    public LightAssetGuideResp getLightAssetGuideResp() {
        String uid = ParameterThreadLocal.getUid();
        return lightAssetGuideService.getLightAssetGuideResp(uid);
    }
}
