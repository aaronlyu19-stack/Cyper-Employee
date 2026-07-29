package cn.caijiajia.paymentengine.feignclient;

import cn.caijiajia.paymentengine.common.request.ComfirmSignContractReq;
import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.common.request.TrySignContractReq;
import cn.caijiajia.paymentengine.common.response.ComfirmSignContractResp;
import cn.caijiajia.paymentengine.common.response.RefreshSignCardResp;
import cn.caijiajia.paymentengine.common.response.TrySignContractResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;

/**
 * 无uid绑卡、完成协议签约
 *
 * @author: wuqingwu
 * @create: 2025/05/19 16:06
 */
@FeignClient(name = "paymentengine", path = "/paymentengine/sign")
public interface SignContractFeignClient {

    /**
     * 发起协议签约
     * @param trySignContractReq 请求参数
     * @return 结果
     */
    @ApiOperation("发起协议签约")
    @RequestMapping(value = "/trySignContract", method = RequestMethod.POST)
    TrySignContractResp trySignContract(@Valid @RequestBody TrySignContractReq trySignContractReq);

    /**
     * 确认协议签约
     * @param comfirmSignContract 请求参数
     * @return 结果
     */
    @ApiOperation("确认协议签约")
    @RequestMapping(value = "/comfirmSignContract", method = RequestMethod.POST)
    ComfirmSignContractResp comfirmSignContract(@Valid @RequestBody ComfirmSignContractReq comfirmSignContract);

    /**
     * 更新签约卡
     * @param refreshSignCardReq 请求参数
     * @return 结果
     */
    @ApiOperation("更新签约卡")
    @RequestMapping(value = "/refreshSignCard", method = RequestMethod.POST)
    RefreshSignCardResp refreshSignCard(@Valid @RequestBody RefreshSignCardReq refreshSignCardReq);



}
