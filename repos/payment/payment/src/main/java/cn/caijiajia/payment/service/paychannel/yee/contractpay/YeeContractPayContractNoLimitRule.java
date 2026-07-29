package cn.caijiajia.payment.service.paychannel.yee.contractpay;

import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.service.channel.allinpayrule.PayLimitRule;
import cn.caijiajia.payment.service.repository.signcontractnolog.ISignContractNoLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author GengZhuozhuo
 * @date 2021-05-10
 */
@Slf4j
@Service
public class YeeContractPayContractNoLimitRule implements PayLimitRule {

    @Autowired
    private ISignContractNoLogRepository signContractNoLogRepository;

    @Override
    public boolean checkPayRuleV2(UserPayForm form) {
        return signContractNoLogRepository.paymentTransSignContractSuccessful(form.getUid(), form.getCardNo(), ThirdPartyChannel.YEEPAY);
    }
}
