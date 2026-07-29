package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.paymentengine.common.request.PayReq;
import cn.caijiajia.paymentengine.common.request.PayResultReq;
import cn.caijiajia.paymentengine.common.response.PayTradeResp;
import cn.caijiajia.paymentengine.domain.bo.pay.PayInput;
import cn.caijiajia.paymentengine.domain.bo.pay.PayResultInput;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeOutput;
import cn.caijiajia.paymentengine.service.pay.IPayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @create 2019-01-30 14:42
 */
@RestController
@Api(description = "支付中心支付接口")
@RequestMapping("pay")
public class PayController {

    @Autowired
    private IPayService payService;

    /**
     * 支付接口
     */
    @RequestMapping(value = "submit", method = RequestMethod.POST)
    @ApiOperation("支付接口")
    public PayTradeResp submit(@Valid @RequestBody PayReq payReq) {
        PayInput payInput = new PayInput();
        BeanUtils.copyProperties(payReq, payInput);
        payInput.setAmount(payReq.getLargeAmount() == null ? payReq.getAmount().longValue() : payReq.getLargeAmount());
        PayTradeOutput payTradeOutput = payService.submit(payInput);
        return convertOutputToResp(payTradeOutput);
    }

    /**
     * 支付结果接口
     */
    @RequestMapping(value = "result", method = RequestMethod.POST)
    @ApiOperation("支付结果接口")
    public PayTradeResp payResult(@RequestBody PayResultReq payResultReq) {
        PayResultInput payResultInput = new PayResultInput();
        BeanUtils.copyProperties(payResultReq, payResultInput);
        PayTradeOutput payTradeOutput = payService.payResult(payResultInput);
        if (Objects.isNull(payTradeOutput)) {
            return null;
        }

        return convertOutputToResp(payTradeOutput);
    }

    private PayTradeResp convertOutputToResp(PayTradeOutput payTradeOutput) {
        return PayTradeResp.builder()
                .submitTradeNo(payTradeOutput.getSubmitTradeNo())
                .payDigest(payTradeOutput.getPayDigest())
                .handleDesc(payTradeOutput.getHandleDesc())
                .resultParams(payTradeOutput.getResultParams())
                .handleStatus(payTradeOutput.getHandleStatus()).build();
    }

}
