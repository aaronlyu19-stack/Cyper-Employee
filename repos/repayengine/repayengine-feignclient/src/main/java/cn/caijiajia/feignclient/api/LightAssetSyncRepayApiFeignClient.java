package cn.caijiajia.feignclient.api;

import cn.caijiajia.repayengine.common.api.constant.ServiceConstant;
import cn.caijiajia.repayengine.common.req.LightAssetSyncExpireReq;
import cn.caijiajia.repayengine.common.req.LightAssetSyncVerifyReq;
import cn.caijiajia.repayengine.common.resp.LightAssetSyncExpireResp;
import cn.caijiajia.repayengine.common.resp.LightAssetSyncVerifyResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 轻资产同步还款 FeignClient
 * Vl3.2.0 先提交再验码模式
 *
 * 指向 repayengine 主应用
 *
 * @author RepayEngine
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface LightAssetSyncRepayApiFeignClient {

    /**
     * 轻资产同步还款验码
     *
     * @param req 验码请求
     * @return 验码结果
     */
    @ApiOperation("轻资产同步还款验码")
    @PostMapping(value = "/repay/lightasset/sync/verify")
    LightAssetSyncVerifyResp verify(@Valid @RequestBody LightAssetSyncVerifyReq req);

    /**
     * 轻资产同步还款失效
     *
     * @param req 失效请求
     * @return 失效结果
     */
    @ApiOperation("轻资产同步还款失效")
    @PostMapping(value = "/repay/lightasset/sync/expire")
    LightAssetSyncExpireResp expire(@Valid @RequestBody LightAssetSyncExpireReq req);
}