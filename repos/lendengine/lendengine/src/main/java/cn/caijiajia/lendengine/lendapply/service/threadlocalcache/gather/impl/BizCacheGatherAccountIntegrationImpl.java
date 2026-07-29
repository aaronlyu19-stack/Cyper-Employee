package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFieldAdapter;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountIntegrationGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 整合账户，用于兼容原逻辑
 *
 * @author liMingLiang
 */
@Service
public class BizCacheGatherAccountIntegrationImpl implements IBizCacheService<UserAccountIntegrationGatherReq, Account> {

    @Autowired
    protected SafetyRpc safetyRpc;

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private BizFieldAdapter bizFieldAdapter;

    @Override
    public Account fetch(UserAccountIntegrationGatherReq req) {
        bizFieldAdapter.fixField(req);
        UserLimitAccount userLimitAccount = fetchUserLimitAccount(req);
        CustomerInfoRes customerInfoRes = lendBizCacheProxyService.safetyCustomerInfoFromPersonas(req.getBizSerial(), req.getUid(), req.getStrategyEnum());
        return safetyRpc.getAccountV2(req.getUid(), req.getProductCd(), userLimitAccount, customerInfoRes, req.getLendSource());
    }

    private UserLimitAccount fetchUserLimitAccount(UserAccountIntegrationGatherReq req) {
        return lendBizCacheProxyService.safetyUserLimitAccount(req.getBizSerial(),
                UserAccountGatherReq.builder()
                        .uid(req.getUid())
                        .accountType(req.getAccountType())
                        .userAccType(req.getUserAccType())
                        .productCd(req.getProductCd())
                        .lendSource(req.getLendSource())
                        .build(), req.getStrategyEnum());

    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.ACCOUNT_INTEGRATION;
    }
}
