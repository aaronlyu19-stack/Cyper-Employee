package cn.caijiajia.payment.service.paychannel.suningpayzl;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.service.paychannel.suningpay.SuNingContractPayImpl;

/**
 * SuNingZLContractPayImpl
 * 苏宁直联协议支付实现
 *
 * @author Chongming Zhou
 */
@Slf4j
@Component
public class SuNingZLContractPayImpl extends SuNingContractPayImpl {


    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.SUNINGPAYZL;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.SUNINGZLCONTRACTPAY;
    }

}
