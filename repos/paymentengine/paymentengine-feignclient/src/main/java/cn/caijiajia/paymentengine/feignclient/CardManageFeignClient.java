package cn.caijiajia.paymentengine.feignclient;

import cn.caijiajia.paymentengine.common.request.ContractChannelReq;
import cn.caijiajia.paymentengine.common.response.ContractChannelResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 卡管理
 * @description: 卡管理
 * @author: wuqingwu
 * @create: 2024/10/11 16:55
 */
@FeignClient(name = "paymentengine", path = "/paymentengine/card/manage")
public interface CardManageFeignClient {

    /**
     * 卡管理
     * @param contractChannelReq 请求对象
     * @return 渠道列表
     */
    @ApiOperation("卡签约渠道查询")
    @PostMapping("/queryContractChannel")
    ContractChannelResp queryContractChannel(@Valid @RequestBody ContractChannelReq contractChannelReq);
}
