package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.lendengine.bo.RepayCardChannelBo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.RepayCardChannelReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author handian
 * @Date 2022/5/10 17:11
 * @Description:
 */
@Service
public class BizCacheGatherPaymentContractNoImpl implements IBizCacheService<RepayCardChannelReq, List<RepayCardChannelBo>> {

    @Autowired
    private SafetyRpc safetyRpc;

    @Override
    public List<RepayCardChannelBo> fetch(RepayCardChannelReq req) {
        return safetyRpc.getRepayCardChannel(req);
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.REPAY_CARD_NO_SUPPORTS_CHANNEL;
    }
}
