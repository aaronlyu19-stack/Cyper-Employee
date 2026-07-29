package cn.caijiajia.fundcore.controller;

import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.paymentcore.common.req.DepositReq;
import cn.caijiajia.paymentcore.common.resp.DepositResp;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * 银企直连打款Controller
 *
 * @Author chenyeting
 * @Date 2023-01-04 15:08
 * @Version 1.0
 **/
@Slf4j
@RestController
public class DepositController {

    @Autowired
    private FundCoreService fundCoreService;

    @ApiOperation(value = "银企直连打款")
    @RequestMapping(value = "/submitDeposit", method = RequestMethod.POST)
    public DepositResp submitDeposit(@ApiParam(name = "submitDeposit", value = "银企直连打款请求报文", required = true)
                                     @RequestBody DepositReq depositReq) {
        return fundCoreService.submitDeposit(depositReq);
    }
}
