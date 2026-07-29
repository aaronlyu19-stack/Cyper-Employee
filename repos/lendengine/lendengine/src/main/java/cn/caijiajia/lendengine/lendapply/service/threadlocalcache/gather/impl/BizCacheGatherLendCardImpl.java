package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.loanutil.bo.CardBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 借款卡
 *
 * @author liMingLiang
 */
@Service
public class BizCacheGatherLendCardImpl implements IBizCacheService<String, CardBo> {

    @Autowired
    protected SafetyRpc safetyRpc;

    @Override
    public CardBo fetch(String cardId) {
        return safetyRpc.getCardByCardId(cardId);
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.LEND_CARD;
    }
}
