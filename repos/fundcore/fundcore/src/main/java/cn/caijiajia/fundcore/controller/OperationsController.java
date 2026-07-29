package cn.caijiajia.fundcore.controller;

import cn.caijiajia.bankgateway.common.req.operations.QueryCreditInfoReq;
import cn.caijiajia.bankgateway.common.req.operations.QueryOrderInfoReq;
import cn.caijiajia.bankgateway.common.req.operations.QueryReconInfoReq;
import cn.caijiajia.bankgateway.common.req.operations.QueryTransInfoReq;
import cn.caijiajia.bankgateway.common.resp.operations.CreditInfoResp;
import cn.caijiajia.bankgateway.common.resp.operations.OrderInfoResp;
import cn.caijiajia.bankgateway.common.resp.operations.ReconInfoResp;
import cn.caijiajia.bankgateway.common.resp.operations.TransInfoResp;
import cn.caijiajia.fundcore.service.operations.OperationsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by huangshimin on 2023-04-12.
 */
@RestController
@Slf4j
public class OperationsController {

    @Autowired
    private OperationsService operationsService;


    @PostMapping(value = "/queryOrderData")
    public OrderInfoResp queryOrderData(@RequestBody QueryOrderInfoReq req) {
        return operationsService.queryOrderInfo(req);
    }

    @PostMapping(value = "/queryCreditData")
    public CreditInfoResp queryCreditInfo(@RequestBody QueryCreditInfoReq req) {
        return operationsService.queryCreditInfo(req);
    }

    @PostMapping(value = "/queryTransData")
    public TransInfoResp queryTransInfo(@RequestBody QueryTransInfoReq req) {
        return operationsService.queryTransInfo(req);
    }

    @PostMapping(value = "/queryReconData")
    public ReconInfoResp queryReconInfo(@RequestBody QueryReconInfoReq req) {
        return operationsService.queryReconInfo(req);
    }
}
