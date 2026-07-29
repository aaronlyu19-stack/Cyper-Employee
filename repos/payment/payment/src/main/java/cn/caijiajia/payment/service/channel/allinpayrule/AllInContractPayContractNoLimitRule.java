package cn.caijiajia.payment.service.channel.allinpayrule;

import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.service.repository.signcontractnolog.ISignContractNoLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LiLinZhi
 * @date 2018-07-24 下午3:12
 */
@Slf4j
@Component
public class AllInContractPayContractNoLimitRule implements PayLimitRule {

    @Autowired
    private ISignContractNoLogRepository signContractNoLogRepository;

    @Override
    public boolean checkPayRuleV2(UserPayForm payForm) {
        return signContractNoLogRepository.paymentTransSignContractSuccessful(payForm.getUid(), payForm.getCardNo(), ThirdPartyChannel.ALLINPAY);
    }
}
