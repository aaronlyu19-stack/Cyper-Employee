package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.hbloandeal.common.req.OverPaymentWithdrawReq;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.OverPaymentWithdrawResp;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.OverPaymentWithdrawTransLogResp;
import cn.caijiajia.hbloandeal.service.CcpBaseService;
import cn.caijiajia.hbloandeal.service.EnjoyPayOverPaymentService;
import cn.caijiajia.loanproduct.common.Resp.enjoypay.OverPaymentCashResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/enjoyPay")
public class EnjoyPayOverPaymentController {

    @Autowired
    private CcpBaseService ccpBaseService;

    @Autowired
    private EnjoyPayOverPaymentService enjoyPayOverPaymentService;

    /**
     * 溢缴款提现主页
     */
    @RequestMapping(value = "/getOverPaymentInfo", method = RequestMethod.GET)
    public OverPaymentCashResp getOverPaymentCash(){
        ccpBaseService.verifySession();
        return enjoyPayOverPaymentService.getOverPaymentCash();
    }

    /**
     * 溢缴款提现接口
     */
    @RequestMapping(value = "/overPaymentWithdraw", method = RequestMethod.POST)
    public OverPaymentWithdrawResp overPaymentWithdraw(@RequestBody OverPaymentWithdrawReq withdrawReq){
        ccpBaseService.verifySession();
        return enjoyPayOverPaymentService.overPaymentWithdraw(withdrawReq);
    }

    /**
     * 溢缴款提现交易记录
     */
    @RequestMapping(value = "/getOverPaymentWithdrawTransLog", method = RequestMethod.GET)
    public OverPaymentWithdrawTransLogResp getOverPaymentWithdrawTransLog(){
        ccpBaseService.verifySession();
        return enjoyPayOverPaymentService.getOverPaymentWithdrawTransLog();
    }
}

