package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.paymentengine.common.request.ConfirmAndCancelPayReq;
import cn.caijiajia.paymentengine.common.request.TryPayReq;
import cn.caijiajia.paymentengine.common.response.PayResp;
import cn.caijiajia.paymentengine.service.pay.impl.PaymentCoreService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * Date:2018/12/12
 * Time:下午7:45
 *
 * @author:lilongsheng
 */
@RestController
@Api(description = "支付中心支付接口")
@Deprecated
public class PaymentCoreController {
    @Autowired
    private PaymentCoreService paymentCoreService;

    /**
     * 支付之try接口
     *
     * @param tryPayReq
     * @return
     */
    @RequestMapping(value = "tryPay", method = RequestMethod.POST)
    @ApiOperation("支付之try接口")
    @Deprecated
    public PayResp tryPay(@Valid @RequestBody TryPayReq tryPayReq) {
        return paymentCoreService.tryPay(tryPayReq);
    }

    /**
     * 支付之confirm接口
     *
     * @param confirmAndCancelPayReq
     * @return
     */
    @RequestMapping(value = "confirmPay", method = RequestMethod.POST)
    @ApiOperation("支付之confirm接口")
    @Deprecated
    public PayResp confirmPay(@Valid @RequestBody ConfirmAndCancelPayReq confirmAndCancelPayReq) {
        return paymentCoreService.confirmPay(confirmAndCancelPayReq);
    }

    /**
     * 支付之cancel接口
     *
     * @param confirmAndCancelPayReq
     * @return
     */
    @RequestMapping(value = "cancelPay", method = RequestMethod.POST)
    @ApiOperation("支付之cancel接口")
    @Deprecated
    public PayResp cancelPay(@Valid @RequestBody ConfirmAndCancelPayReq confirmAndCancelPayReq) {
        return paymentCoreService.cancelPay(confirmAndCancelPayReq);
    }
}
