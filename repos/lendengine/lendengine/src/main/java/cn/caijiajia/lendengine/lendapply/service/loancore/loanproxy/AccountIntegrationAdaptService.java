package cn.caijiajia.lendengine.lendapply.service.loancore.loanproxy;

import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountIntegrationGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl.BizCacheGatherAccountIntegrationImpl;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 整合账户，用于兼容原逻辑
 * <p>
 * 与以下方法实现完全一致
 * {@link BizCacheGatherAccountIntegrationImpl}
 *
 * @author liMingLiang
 */
@Service
public class AccountIntegrationAdaptService {

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    public Account fetchRemoteWithoutCache(UserAccountIntegrationGatherReq req) {
        return lendBizCacheProxyService.safetyAccountIntegration(req.getBizSerial(), req, LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE_WITHOUT_CACHE);
    }
}
