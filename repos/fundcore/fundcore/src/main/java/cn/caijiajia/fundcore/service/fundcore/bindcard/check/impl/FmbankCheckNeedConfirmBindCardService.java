package cn.caijiajia.fundcore.service.fundcore.bindcard.check.impl;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.NeedConfirmBindCardResult;
import cn.caijiajia.fundcore.service.fundcore.bindcard.check.ICheckNeedConfirmBindCardService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 检验是否需要确认绑卡
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.FMBANK,supportBanks = {BankEnum.FMFR})
public class FmbankCheckNeedConfirmBindCardService implements ICheckNeedConfirmBindCardService {
    @Override
    public NeedConfirmBindCardResult checkNeedConfirmBindCard(ConfirmBindCardReq confirmBindCardReq) {
        if (confirmBindCardReq != null) {
            if (StringUtils.isNotBlank(confirmBindCardReq.getVcode()) && confirmBindCardReq.getVcode().length() != 6) {
                return NeedConfirmBindCardResult.builder().needConfirmBindCard(false).retMsg("【内部】短信验证码位数不为6位").build();
            }
        }
        return NeedConfirmBindCardResult.builder().needConfirmBindCard(true).build();
    }
}
