package cn.caijiajia.repayengine.controller;

import cn.caijiajia.repayengine.common.req.LightAssetSyncExpireReq;
import cn.caijiajia.repayengine.common.req.LightAssetSyncVerifyReq;
import cn.caijiajia.repayengine.common.resp.LightAssetSyncExpireResp;
import cn.caijiajia.repayengine.common.resp.LightAssetSyncVerifyResp;
import cn.caijiajia.repayengine.service.repay.lightasset.LightAssetSyncRepayService;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 轻资产同步还款控制器
 * Vl3.2.0 先提交再验码模式
 *
 * @author RepayEngine
 */
@Slf4j
@RestController
@RequestMapping("/repay/lightasset/sync")
@Api("轻资产同步还款相关操作")
public class LightAssetSyncRepayController {

    @Autowired
    private LightAssetSyncRepayService lightAssetSyncRepayService;

    @ApiOperation("轻资产同步还款验码")
    @RequestMapping(value = "/verify", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "repayengine")
    public LightAssetSyncVerifyResp verify(@Valid @RequestBody LightAssetSyncVerifyReq req) {
        log.info("轻资产同步还款验码请求, bizSerial={}, uid={}", req.getBizSerial(), req.getUid());
        return lightAssetSyncRepayService.verify(req);
    }

    @ApiOperation("轻资产同步还款失效")
    @RequestMapping(value = "/expire", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "repayengine")
    public LightAssetSyncExpireResp expire(@Valid @RequestBody LightAssetSyncExpireReq req) {
        log.info("轻资产同步还款失效请求, bizSerial={}, uid={}", req.getBizSerial(), req.getUid());
        return lightAssetSyncRepayService.expire(req);
    }
}