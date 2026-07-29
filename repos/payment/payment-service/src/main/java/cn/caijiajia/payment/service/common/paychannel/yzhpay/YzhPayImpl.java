package cn.caijiajia.payment.service.common.paychannel.yzhpay;

import java.util.Map;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.domain.bo.merchpay.GetContractInfoInput;
import cn.caijiajia.payment.domain.bo.merchpay.GetContractInfoOutput;
import cn.caijiajia.payment.service.common.paychannel.AbstractThirdAppPay;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 支付宝sdk支付
 *
 * @date 2021-09-14 15:02
 */
@Slf4j
@Service
public class YzhPayImpl extends AbstractThirdAppPay {

    @Autowired
    private IMerchPayService merchPayService;

    @Override
    public Map<String, String> getPayParams(ThirdPayParamsForm paramsForm) {

        GetContractInfoInput getContractInfoInput = GetContractInfoInput.builder()
                .bizCode(paramsForm.getBizCode())
                .payChannelEnum(PayChannelEnum.YZHPAY)
                .build();

        GetContractInfoOutput getContractInfoOutput = merchPayService.getContractInfo(getContractInfoInput);

        Map<String, String> payParamsResp = Maps.newHashMap();
        payParamsResp.put("code", getContractInfoOutput.getCode());
        payParamsResp.put("message", getContractInfoOutput.getMessage());
        payParamsResp.put("transResultStatus", getContractInfoOutput.getTransResultStatus().name());
        payParamsResp.put("url", getContractInfoOutput.getUrl());
        payParamsResp.put("title", getContractInfoOutput.getTitle());
        return payParamsResp;
    }

    @Override
    public String buildOutTradeNoPaymentTrans(ThirdPayParamsForm form) {
        return null;
    }
}
