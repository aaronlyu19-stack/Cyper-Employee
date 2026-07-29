package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.lendengine.client.delegator.RaiseCreditDelegator;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import cn.caijiajia.riskbizcore.feignclient.AuditStatusFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户审核状态
 *
 * @author liMingLiang
 */
@Service
public class BizCacheGatherUserAuditStatusImpl implements IBizCacheService<String, AuditStatusResp> {

    @Autowired
    private RaiseCreditDelegator raiseCreditDelegator;

    @Autowired
    private AuditStatusFeignClient auditStatusFeignClient;

    @Autowired
    private Configs configs;

    @Override
    public AuditStatusResp fetch(String uid) {
        return auditStatusFeignClient.getAuditStatus(uid);
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.USER_AUDIT_STATUS;
    }
}
