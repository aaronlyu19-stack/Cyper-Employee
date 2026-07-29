package cn.caijiajia.fundcore.service.fundcore.riskcontrol;

import cn.caijiajia.bankgateway.common.form.ApplyCreditPortraitForm;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;

public interface ICreditPortraitStrategy {
    Object successCreditPortraitStrategy(ApplyCreditPortraitForm params, CreditPortraitWithBLOBs creditPortrait);

    Object failCreditPortraitStrategy(ApplyCreditPortraitForm params, CreditPortraitWithBLOBs creditPortrait);

    Object unexistCreditPortraitStrategy(ApplyCreditPortraitForm params, CreditPortraitWithBLOBs creditPortrait);

    Object defaultCreditPortraitStrategy(ApplyCreditPortraitForm params, CreditPortraitWithBLOBs creditPortrait);
}
