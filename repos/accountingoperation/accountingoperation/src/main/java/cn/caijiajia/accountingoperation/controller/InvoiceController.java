package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.InvoiceCheckReq;
import cn.caijiajia.accountingoperation.common.req.InvoiceQueryReq;
import cn.caijiajia.accountingoperation.common.resp.InvoiceCheckResp;
import cn.caijiajia.accountingoperation.common.resp.InvoiceQueryResp;
import cn.caijiajia.accountingoperation.common.resp.InvoiceResultResp;
import cn.caijiajia.accountingoperation.service.invoice.InvoiceCheckService;
import cn.caijiajia.accountingoperation.service.invoice.InvoiceQueryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 开票信息查询
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Api(description = "开票信息查询")
@RestController
@RequestMapping(value = "/invoice")
public class InvoiceController {

    @Autowired
    private InvoiceCheckService invoiceCheckService;

    @Autowired
    private InvoiceQueryService invoiceQueryService;

    @ApiOperation("校验申请")
    @PostMapping(value = "/check")
    public InvoiceCheckResp check(@RequestBody @Valid InvoiceCheckReq req) {
        return invoiceCheckService.check(req);
    }

    @ApiOperation("校验结果查询")
    @GetMapping(value = "/check/result/{bizSerial}")
    public InvoiceCheckResp checkResult(@PathVariable String bizSerial) {
        return invoiceCheckService.queryCheckResult(bizSerial);
    }

    @ApiOperation("开票查询提交")
    @PostMapping(value = "/submit")
    public InvoiceQueryResp submit(@RequestBody @Valid InvoiceQueryReq req) {
        return invoiceQueryService.submit(req);
    }

    @ApiOperation("开票结果查询")
    @GetMapping(value = "/result/{bizSerial}")
    public InvoiceResultResp queryResult(@PathVariable String bizSerial) {
        return invoiceQueryService.queryResult(bizSerial);
    }
}
