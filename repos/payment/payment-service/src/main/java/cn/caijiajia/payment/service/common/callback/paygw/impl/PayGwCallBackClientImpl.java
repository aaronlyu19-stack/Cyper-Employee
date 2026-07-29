package cn.caijiajia.payment.service.common.callback.paygw.impl;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.SignContractConfig;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.callback.paygw.PayGwCallBackRequest;
import cn.caijiajia.payment.domain.bo.common.callback.paygw.PayGwCallBackResponse;
import cn.caijiajia.payment.domain.bo.common.card.BindCardCallBackRequest;
import cn.caijiajia.payment.domain.bo.common.card.BindCardCallBackResponse;
import cn.caijiajia.payment.domain.bo.merchpay.callback.MerchPayCallBackReponse;
import cn.caijiajia.payment.domain.bo.merchpay.callback.MerchPayCallBackRequest;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractResultCallBackInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractResultCallBackOutput;
import cn.caijiajia.payment.domain.bo.userpay.UserPayCallBackReponse;
import cn.caijiajia.payment.domain.bo.userpay.UserPayCallBackRequest;
import cn.caijiajia.payment.service.common.callback.paygw.IPayGwCallBackClient;
import cn.caijiajia.payment.service.common.card.BindCardFacadeService;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 报文网关回调
 *
 * @date 2021-09-29 10:38
 */
@Slf4j
@Service
public class PayGwCallBackClientImpl implements IPayGwCallBackClient {

    /**
     * 代扣处理服务
     */
    @Autowired
    private IUserPayService userPayServiceImpl;

    @Autowired
    private IMerchPayService merchPayServiceImpl;

    /**
     * 绑卡处理服务
     */
    @Autowired
    private BindCardFacadeService bindCardFacadeService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ISignContractService signContractService;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Override
    public PayGwCallBackResponse payGwCallBack(PayGwCallBackRequest payGwCallBackRequest) {

        TransType transType = payGwCallBackRequest.getMessageBody().getTransType();
        switch (transType) {
            case USER_PAY:
                // 代扣回调
                UserPayCallBackRequest userPayCallBackRequest = new UserPayCallBackRequest();
                BeanUtils.copyProperties(payGwCallBackRequest.getMessageBody(), userPayCallBackRequest);

                UserPayCallBackReponse userPayCallBackReponse = userPayServiceImpl.resultCallBack(userPayCallBackRequest);

                return modelMapper.map(userPayCallBackReponse, PayGwCallBackResponse.class);

            case MERCH_PAY:
                // 代付回调
                MerchPayCallBackRequest merchPayCallBackRequest = new MerchPayCallBackRequest();
                BeanUtils.copyProperties(payGwCallBackRequest.getMessageBody(), merchPayCallBackRequest);

                MerchPayCallBackReponse merchPayCallBackReponse = merchPayServiceImpl.merchPayResultCallBack(merchPayCallBackRequest);

                return modelMapper.map(merchPayCallBackReponse, PayGwCallBackResponse.class);

            case SIGN_CONTRACT:

                ThirdPartyChannel thirdPartyChannel = payGwCallBackRequest.getMessageBody().getThirdPartyChannel();

                SignContractConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getSignContractConfig().getThirdPartyChannelConfig(thirdPartyChannel);
                if (!Objects.isNull(thirdPartyChannelConfig)
                        && thirdPartyChannelConfig.isResultCallBackV2()) {
                    // 协议签约结果回调处理v2
                    SignContractResultCallBackInput signContractResultCallBackInput = new SignContractResultCallBackInput();
                    BeanUtils.copyProperties(payGwCallBackRequest.getMessageBody(), signContractResultCallBackInput);
                    SignContractResultCallBackOutput signContractResultCallBackOutput = signContractService.resultCallBack(signContractResultCallBackInput);
                    return modelMapper.map(signContractResultCallBackOutput, PayGwCallBackResponse.class);
                }

                BindCardCallBackRequest bindCardCallBackRequest = new BindCardCallBackRequest();
                BeanUtils.copyProperties(payGwCallBackRequest.getMessageBody(),bindCardCallBackRequest);

                BindCardCallBackResponse bindCardCallBackResponse = bindCardFacadeService.bindCardCallBack(bindCardCallBackRequest);

                return modelMapper.map(bindCardCallBackResponse,PayGwCallBackResponse.class);
            default:
                log.warn("PayGwCallBackClientImpl payGwCallBack unsupported operation payGwCallBackRequest={}", payGwCallBackRequest);
                throw new UnsupportedOperationException("PayGwCallBackClientImpl payGwCallBack 暂不支持此操作");
        }

    }

}
