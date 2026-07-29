package cn.caijiajia.payment.service.paychannel.suningpayzl;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.service.paychannel.suningpay.SuNingContractValidationServiceImpl;

/**
 * SuNingZLContractValidationServiceImpl
 * 苏宁直联协议绑卡校验实现
 *
 * @author Chongming Zhou
 */
@Slf4j
@Component
public class SuNingZLContractValidationServiceImpl extends SuNingContractValidationServiceImpl {

    /**
     * 获取逻辑上的枚举渠道
     *
     * @return 渠道编码
     */
    @Override
    public ValidationChannel getChannel() {
        return ValidationChannel.SUNINGPAYZL;
    }

    /**
     * 获取真实枚举渠道
     */
    @Override
    public ValidationChannel getRealChannel() {
        return ValidationChannel.SUNINGZLCONTRACTPAY;
    }

}
