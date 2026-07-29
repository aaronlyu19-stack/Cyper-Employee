package cn.caijiajia.paymentengine.service.pay.impl;

import cn.caijiajia.paymentengine.common.enums.ErrorRspCode;
import cn.caijiajia.paymentengine.domain.bo.pay.*;
import cn.caijiajia.paymentengine.feign.IPaymentClient;
import cn.caijiajia.paymentengine.repository.manager.IPayTradeRepository;
import cn.caijiajia.paymentengine.service.manage.PayResolverFactory;
import cn.caijiajia.paymentengine.service.pay.IPayResolver;
import cn.caijiajia.paymentengine.service.pay.IPayService;
import cn.caijiajia.paymentengine.wrapper.payment.CloseTradeRequestWrapper;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author wuxiaoxing
 * @create 2019-02-11 19:04
 */
@Service
public class PayServiceImpl implements IPayService {

    @Autowired
    private IPayTradeRepository payTradeRepository;

    @Autowired
    private PayResolverFactory payResolverFactory;

    @Autowired
    private IPaymentClient paymentClient;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public PayTradeOutput payResult(PayResultInput payResultInput) {
        if (StringUtils.isBlank(payResultInput.getBizSerial()) && StringUtils.isBlank(payResultInput.getSubmitTradeNo())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.ILLEGAL_PARAM_ERROR);
        }
        PayTradeBo payTradeBo = payTradeRepository.getByPayTradeNoOrBizSerial(payResultInput.getBizSerial(), payResultInput.getSubmitTradeNo());
        if (Objects.isNull(payTradeBo)) {
            return null;
        }

        return PayTradeOutput.builder()
                .submitTradeNo(payTradeBo.getPayTradeNo())
                .handleDesc(payTradeBo.getHandleDesc())
                .handleStatus(payTradeBo.getHandleStatus())
                .payDigest(JSONObject.parseObject(payTradeBo.getPayDigest()))
                .resultParams(payTradeBo.getPayDigest()).build();
    }

    @Override
    public PayTradeOutput submit(PayInput payInput) {
        //幂等处理
        PayResultInput payResultInput = new PayResultInput();
        payResultInput.setBizSerial(payInput.getBizSerial());
        PayTradeOutput payTradeResp = this.payResult(payResultInput);
        if (payTradeResp != null && StringUtils.isNotBlank(payTradeResp.getSubmitTradeNo())) {
            return payTradeResp;
        }
        checkAmount(payInput);
        IPayResolver resolver = payResolverFactory.getPayResolver(payInput.getPayBizType().name());
        return resolver.submit(payInput);
    }

    @Override
    public void closeTradeNotify(CloseTradeRequstBo closeTradeRequstBo) {
        CloseTradeRequestWrapper closeTradeRequestWrapper = modelMapper.map(closeTradeRequstBo, CloseTradeRequestWrapper.class);
        paymentClient.closeTrade(closeTradeRequestWrapper);
    }

    private void checkAmount(PayInput payInput) {
        if (payInput.getAmount() == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.PAY_AMOUNT_NOT_FOUND);
        }
    }
}
