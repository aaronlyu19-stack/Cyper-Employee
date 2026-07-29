package cn.caijiajia.payment.controller.biz;

import cn.caijiajia.payment.common.constant.BizLogMonitorConstant;
import cn.caijiajia.payment.common.req.creditcard.CreditCardPreSignCardReq;
import cn.caijiajia.payment.common.req.creditcard.CreditCardRepayQueryV2Req;
import cn.caijiajia.payment.common.req.creditcard.CreditCardRepayV2Req;
import cn.caijiajia.payment.common.req.creditcard.CreditCardResumeSignCardReq;
import cn.caijiajia.payment.common.req.creditcard.CreditCardSignCardInfoReq;
import cn.caijiajia.payment.common.resp.creditcard.CreditCardPreSignCardResp;
import cn.caijiajia.payment.common.resp.creditcard.CreditCardRepayV2Resp;
import cn.caijiajia.payment.common.resp.creditcard.CreditCardResumeSignCardResp;
import cn.caijiajia.payment.common.resp.creditcard.CreditCardSignCardInfoResp;
import cn.caijiajia.payment.service.creditcardrepay.ICreditCardRepayService;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInfoInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardRepayInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardResumeSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardPreSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardRepayOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardResumeSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardSignCardInfoOutput;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author chencheng
 * @date 2017/10/26
 */
@Api(description = "信用卡还款业务")
@RestController
@Slf4j
public class CreditCardRepayController {

    @Autowired
    private ICreditCardRepayService creditCardRepayService;

    @Autowired
    private ModelMapper modelMapper;

    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @PostMapping(value = "/signCardInfo")
    @ApiOperation("查询信用卡还款交易签约结果")
    public CreditCardSignCardInfoResp signCardInfo(@Valid @RequestBody CreditCardSignCardInfoReq req) {
        CreditCardPreSignCardInfoInput input = modelMapper.map(req, CreditCardPreSignCardInfoInput.class);

        CreditCardSignCardInfoOutput output = creditCardRepayService.signCardInfoV2(input);
        return modelMapper.map(output, CreditCardSignCardInfoResp.class);
    }

    @PostMapping(value = "/preSignCard")
    @ApiOperation("信用卡还款交易预签约")
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    public CreditCardPreSignCardResp preSignCard(@Valid @RequestBody CreditCardPreSignCardReq req) {
        CreditCardPreSignCardInput input = modelMapper.map(req, CreditCardPreSignCardInput.class);

        CreditCardPreSignCardOutput output = creditCardRepayService.preSignCardV2(input);
        return modelMapper.map(output, CreditCardPreSignCardResp.class);
    }

    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @PostMapping(value = "/resumeSignCard")
    @ApiOperation("信用卡还款交易确认签约")
    public CreditCardResumeSignCardResp resumeSignCard(@Valid @RequestBody CreditCardResumeSignCardReq req) {
        CreditCardResumeSignCardInput input = modelMapper.map(req, CreditCardResumeSignCardInput.class);

        CreditCardResumeSignCardOutput output = creditCardRepayService.resumeSignCardV2(input);
        return modelMapper.map(output, CreditCardResumeSignCardResp.class);
    }

    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @PostMapping(value = "/creditCardRepaymentV2")
    @ApiOperation("信用卡还款交易提交")
    public CreditCardRepayV2Resp creditCardRepaySubmit(@Valid @RequestBody CreditCardRepayV2Req req) {
        CreditCardRepayInput input = modelMapper.map(req, CreditCardRepayInput.class);
        CreditCardRepayOutput output = creditCardRepayService.creditCardRepaySubmitV2(input);

        return modelMapper.map(output, CreditCardRepayV2Resp.class);
    }

    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @PostMapping(value = "/queryCreditCardRepaymentV2")
    @ApiOperation("信用卡还款交易结果查询")
    public CreditCardRepayV2Resp creditCardRepayResult(@Valid @RequestBody CreditCardRepayQueryV2Req req) {
        CreditCardRepayOutput output = creditCardRepayService.creditCardRepayResultV2(req.getBizSerial());
        return modelMapper.map(output, CreditCardRepayV2Resp.class);
    }
}
