package cn.caijiajia.fundcore.service.fundcore.riskcontrol;

import cn.caijiajia.bankgateway.common.form.ApplyCreditPortraitForm;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.CreditPortraitStatusEnum;

public interface ICreditPortraitService {

    Object creditPortrait(ApplyCreditPortraitForm params);

    UserRegisterResult userCreditPortraitQuery(LendTransBo lendTransBo);

    /**
     * 同步用户在还呗的审核状态
     *
     * @param uid
     */
    void syncHBAuditStatus(String uid, String bank);

    default CreditPortraitStatusEnum queryPortraitStatus(String uid) {
        return null;
    }
}
