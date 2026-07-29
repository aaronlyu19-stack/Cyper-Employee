package cn.caijiajia.paymentengine.feignclient;

import cn.caijiajia.paymentengine.common.request.CreatedContractReq;
import cn.caijiajia.paymentengine.common.request.RealNameCreateCardContract;
import cn.caijiajia.paymentengine.common.response.CreatedContractResp;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * @description: 合同处理
 * @author: wuqingwu
 * @create: 2023/12/05 11:29
 */
@FeignClient(name = "paymentengine", path = "/paymentengine/contract")
public interface ContractFeignClient {

    @ApiOperation("协议生成")
    @RequestMapping(value = "/createdContract", method = RequestMethod.POST)
    CreatedContractResp createdContract(@RequestBody CreatedContractReq createdContractReq);


    /**
     *
     * 绑卡协议生成
     * @param realNameCreateCardContract 请求对象
     * @return 生成结果
     */
    @ApiOperation("绑卡协议生成")
    @RequestMapping(value = "/realNameCreateCardContract", method = RequestMethod.POST)
    BaseResp realNameCreateCardContract(@RequestBody RealNameCreateCardContract realNameCreateCardContract);
}
