package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.VerifySession;
import cn.caijiajia.hbloandeal.cms.LightBanksInfo;
import cn.caijiajia.hbloandeal.cms.PendingRepayInfo;
import cn.caijiajia.hbloandeal.cms.UserLimitStatsInfo;
import cn.caijiajia.hbloandeal.contants.AssetTypeEnum;
import cn.caijiajia.hbloandeal.service.cms.CMSCanApplyAgain;
import cn.caijiajia.hbloandeal.service.cms.CMSLightLendService;
import cn.caijiajia.hbloandeal.service.cms.CMSPendingRepayInfoService;
import cn.caijiajia.hbloandeal.service.cms.CMSUserLimitService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 提供给CMS使用的接口
 *
 * @author Terry
 * @date 2019/11/5
 */
@RestController
@RequestMapping("/cms")
@Api("cms 支持接口")
public class CmsSupportController {

    @Autowired
    private CMSPendingRepayInfoService cmsPendingRepayInfoService;

    @Autowired
    private CMSUserLimitService cmsUserLimitService;

    @Autowired
    private CMSCanApplyAgain cmsCanApplyAgain;

    @Autowired
    private CMSLightLendService cmsLightLendService;

    @ApiOperation("获取近期待还 -- 我的账单里显示")
    @VerifySession
    @RequestMapping(value = "/pendingRepayInfo", method = RequestMethod.GET)
    public PendingRepayInfo pendingRepayInfo(@RequestParam(name = "days", required = false) Integer days) {
        String uid = ParameterThreadLocal.getUid();
        return cmsPendingRepayInfoService.getPendingRepayInfo(uid, days);
    }

    @ApiOperation("用户额度汇总信息")
    @VerifySession
    @RequestMapping(value = "/userLimitStatsInfo", method = RequestMethod.GET)
    public UserLimitStatsInfo getUserLimitStatsInfo(AssetTypeEnum assetsType) {
        String uid = ParameterThreadLocal.getUid();
        return cmsUserLimitService.getUserLimitStatsInfo(uid, assetsType);
    }

    @RequestMapping(value = "/businessLoan/DayAfterReapply", method = RequestMethod.GET)
    @ApiOperation("提供接口“xx天后可重新申请”(小微贷)")
    public String canAgainApply() {
        String uid = ParameterThreadLocal.getUid();
        return cmsCanApplyAgain.canAgainApply(uid);
    }

    @RequestMapping(value = "/getLightListInfo", method = RequestMethod.GET)
    @ApiOperation("轻资产资方卡片列表")
    public LightBanksInfo getLightListInfo() {
        String uid = ParameterThreadLocal.getUid();
        return cmsLightLendService.queryLightListInfo(uid);
    }
}