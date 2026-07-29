package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.InvoiceCheckReq;
import cn.caijiajia.accountingoperation.common.req.InvoiceQueryReq;
import cn.caijiajia.accountingoperation.common.resp.InvoiceCheckResp;
import cn.caijiajia.accountingoperation.common.resp.InvoiceQueryResp;
import cn.caijiajia.accountingoperation.common.resp.InvoiceResultResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;

@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface InvoiceFeignClient {

    @RequestMapping(value = "/invoice/check", method = RequestMethod.POST)
    InvoiceCheckResp check(@RequestBody @Valid InvoiceCheckReq req);

    @RequestMapping(value = "/invoice/check/result/{bizSerial}", method = RequestMethod.GET)
    InvoiceCheckResp checkResult(@PathVariable("bizSerial") String bizSerial);

    @RequestMapping(value = "/invoice/submit", method = RequestMethod.POST)
    InvoiceQueryResp submit(@RequestBody @Valid InvoiceQueryReq req);

    @RequestMapping(value = "/invoice/result/{bizSerial}", method = RequestMethod.GET)
    InvoiceResultResp queryResult(@PathVariable("bizSerial") String bizSerial);
}
