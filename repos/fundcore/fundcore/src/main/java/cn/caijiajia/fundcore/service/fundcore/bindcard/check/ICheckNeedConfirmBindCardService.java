package cn.caijiajia.fundcore.service.fundcore.bindcard.check;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.fundcore.bo.common.NeedConfirmBindCardResult;

public interface ICheckNeedConfirmBindCardService {

    /**
     * 校验是否需要确认绑卡
     *
     * @param confirmBindCardReq
     * @return true:需要确认绑卡，false:不需要确认绑卡
     */
    NeedConfirmBindCardResult checkNeedConfirmBindCard(ConfirmBindCardReq confirmBindCardReq);
}
