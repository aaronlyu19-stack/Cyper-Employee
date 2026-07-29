package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.paymentengine.common.request.CreatedContractReq;
import cn.caijiajia.paymentengine.common.request.RealNameCreateCardContract;
import cn.caijiajia.paymentengine.common.response.CreatedContractResp;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.service.contract.IContractService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @description: 合同处理
 * @author: wuqingwu
 * @create: 2023/12/01 18:31
 */
@RequestMapping("/contract")
@RestController
public class ContractController {

    @Autowired
    private IContractService contractService;

    @ApiOperation("协议生成")
    @RequestMapping(value = "/createdContract", method = RequestMethod.POST)
    public CreatedContractResp createdContract(@RequestBody CreatedContractReq createdContractReq){
        return contractService.createdContract(createdContractReq);
    }


    /**
     * 绑卡协议生成
     * @param realNameCreateCardContract 请求对象
     * @return 结果
     */
    @ApiOperation("绑卡协议生成")
    @RequestMapping(value = "/realNameCreateCardContract", method = RequestMethod.POST)
    public BaseResp realNameCreateCardContract(@Valid @RequestBody RealNameCreateCardContract realNameCreateCardContract){
        return contractService.realNameCreateCardContract(realNameCreateCardContract);
    }


}
