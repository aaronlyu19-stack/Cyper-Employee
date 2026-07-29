package cn.caijiajia.channelcore.service.common.card;

import cn.caijiajia.channelcore.service.bo.card.UnBindCardInBo;

/**
 * 解绑卡Service
 */
public interface IUnbindCardService {
    /**
     * 解绑银行卡
     * @param inBo 解绑卡信息
     * @return 是否解绑成功
     */
    boolean unbindCard(UnBindCardInBo inBo);
}
