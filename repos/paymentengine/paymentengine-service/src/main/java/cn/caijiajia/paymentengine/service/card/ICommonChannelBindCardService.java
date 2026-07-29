package cn.caijiajia.paymentengine.service.card;

import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.bo.card.VerifyInfo;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/02 11:19
 */
public interface ICommonChannelBindCardService {

    void tryBindCard(BindCardApplyBo bindCardApplyBo);

    void confirmBindCard(BindCardConfirmBo bindCardConfirmBo);

    void queryBindCardResult(VerifyInfo verifyInfo);
}
