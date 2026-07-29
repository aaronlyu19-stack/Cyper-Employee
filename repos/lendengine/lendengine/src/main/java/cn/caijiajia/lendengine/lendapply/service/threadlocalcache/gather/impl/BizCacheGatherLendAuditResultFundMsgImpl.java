package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.LendAuditResultMsgResp;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import org.springframework.stereotype.Service;

/**
 * 借款审核结果
 *
 * @author liMingLiang
 */
@Service
public class BizCacheGatherLendAuditResultFundMsgImpl implements IBizCacheService<String, LendAuditResultMsgResp> {

    @Override
    public LendAuditResultMsgResp fetch(String bizSerial) {
        throw ExceptionUtils.newClientException(ErrorRspCode.LEND_BIZ_INFO_FETCH_BLOCKED, cacheEnum().name() + " - " + cacheEnum().getCaption(), bizSerial);
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.LEND_AUDIT_THIRD_PARTY_RESULT;
    }
}
