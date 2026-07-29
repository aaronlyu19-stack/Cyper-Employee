package cn.caijiajia.hbloandeal.feignclient;

import cn.caijiajia.hbloandeal.cms.LightBanksInfo;
import cn.caijiajia.hbloandeal.cms.SupportPendingRepayInfo;
import cn.caijiajia.hbloandeal.cms.UserLimitStatsInfo;
import cn.caijiajia.hbloandeal.common.req.LendOrderQueryReq;
import cn.caijiajia.hbloandeal.common.resp.LendOrderQueryResp;
import cn.caijiajia.hbloandeal.contants.AssetTypeEnum;
import cn.caijiajia.hbloandeal.contants.ServiceConstant;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface CMSSupportFeignClient {
    @ApiOperation("提供接口“xx天后可重新申请”(小微贷)")
    @GetMapping("/cms/businessLoan/DayAfterReapply")
    String canAgainApply();

    @ApiOperation("用户额度汇总信息")
    @GetMapping(value = "/cms/userLimitStatsInfo")
    UserLimitStatsInfo getUserLimitStatsInfo(AssetTypeEnum assetsType);

    @ApiOperation("轻资产资方卡片列表")
    @GetMapping(value = "/cms/getLightListInfo")
    LightBanksInfo getLightListInfo();

    @ApiOperation("获取近期待还 -- 我的账单里显示")
    @GetMapping(value = "/repay/support/cms/pendingRepayInfo")
    SupportPendingRepayInfo getCmsPendingRepayInfo();

    @ApiOperation("获取借款订单信息")
    @PostMapping(value = "/lend/v2/lendOrder")
    LendOrderQueryResp lendOrderQuery(@RequestBody @Valid LendOrderQueryReq req);
}
