package cn.caijiajia.payment.service.paychannel.lianlianpay.service.contractpay;

import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.service.channel.allinpayrule.PayLimitRule;
import cn.caijiajia.payment.service.repository.signcontractnolog.ISignContractNoLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019-05-30
 */
@Slf4j
@Service
public class LianLianPayContractPayContractNoLimitRule implements PayLimitRule {

    @Autowired
    private ISignContractNoLogRepository signContractNoLogRepository;

    @Override
    public boolean checkPayRuleV2(UserPayForm form) {
        return signContractNoLogRepository.paymentTransSignContractSuccessful(form.getUid(), form.getCardNo(), ThirdPartyChannel.LIANLIANPAY);
    }
}
