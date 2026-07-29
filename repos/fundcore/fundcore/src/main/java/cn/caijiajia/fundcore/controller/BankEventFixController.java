package cn.caijiajia.fundcore.controller;

import cn.caijiajia.bankgateway.common.req.HistoryCertFixReq;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.AdjustAccountsReq;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.ReIncomeAccountsReq;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.WriteOffAccountsReq;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.WriteOffRepayReconReq;
import cn.caijiajia.bankgateway.common.resp.accountsfix.BaseAccountsFixResp;
import cn.caijiajia.fundcore.service.accountsfix.AccountsFixService;
import cn.caijiajia.fundcore.service.certdeal.fix.HistoryCertService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@Api(description = "资方事件修复接口")
@RestController
@Slf4j
@RequestMapping("/event/fix")
public class BankEventFixController {


    @Autowired
    private AccountsFixService accountsFixService;

    @Autowired
    private HistoryCertService historyCertService;

    @RequestMapping(value = "/adjustAccounts", method = RequestMethod.POST)
    @ApiOperation(value = "调账（线下转线上）")
    public BaseAccountsFixResp adjustAccounts(@RequestBody AdjustAccountsReq adjustAccountsReq) {
        return accountsFixService.adjustAccounts(adjustAccountsReq);
    }


    @RequestMapping(value = "/writeOffAccounts", method = RequestMethod.POST)
    @ApiOperation(value = "冲销")
    public BaseAccountsFixResp writeOffAccounts(@RequestBody WriteOffAccountsReq writeOffAccountsReq) {
        return accountsFixService.writeOffAccounts(writeOffAccountsReq);
    }


    @RequestMapping(value = "/writeOffRepayRecon", method = RequestMethod.POST)
    @ApiOperation(value = "冲销结算")
    public BaseAccountsFixResp writeOffRepayRecon(@RequestBody WriteOffRepayReconReq writeOffAccountsReq) {
        return accountsFixService.writeOffRepayRecon(writeOffAccountsReq);
    }


    @RequestMapping(value = "/reIncomeAccounts", method = RequestMethod.POST)
    @ApiOperation(value = "重入账")
    public BaseAccountsFixResp reIncomeAccounts(@RequestBody ReIncomeAccountsReq req) {
        return accountsFixService.reIncomeAccounts(req);
    }

    @RequestMapping(value = "/historyCertFix", method = RequestMethod.POST)
    @ApiOperation(value = "历史凭证修复")
    public void historyCertFix(@RequestBody HistoryCertFixReq req) {
        historyCertService.historyCertFix(req);
    }


}
