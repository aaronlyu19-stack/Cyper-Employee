package cn.sunline.cls.own.service.tfc.repay.reserve;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.common.CustomerProcessFilter;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveDetailReq;
import cn.sunline.rpc.common.txn.process.Context;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 预约线下还款自定义过滤器
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/7/2
 */
@Service("offlineReserveDetailCustomerFilter")
public class OfflineReserveDetailCustomerFilter implements CustomerProcessFilter {

    private static final String LOCK_KEY_PREFIX = "loancore:offlineReserveDetail:";

    @Autowired(required = false)
    private DistributedLock distributedLock;

    @Override
    public void beforeProcess(Context<ReqInfo, RespInfo> context) {
        OfflineReserveDetailReq req = (OfflineReserveDetailReq) context.getReqInfo();
        String lockKey = lockKey(req);
        req.setLockKey(LockUtils.tryDistributedLock(distributedLock, lockKey));
    }

    @Override
    public void afterProcess(Context<ReqInfo, RespInfo> context) {
        OfflineReserveDetailReq req = (OfflineReserveDetailReq) context.getReqInfo();
        LockUtils.releaseDistributedLock(distributedLock, req.getLockKey());
    }

    /**
     * 分布式锁key列表
     *
     * @param req
     * @return
     */
    public String lockKey(OfflineReserveDetailReq req) {
        // 更新时加分布式锁
        if (StringUtils.isNotBlank(req.getReserveNo())) {
            return LOCK_KEY_PREFIX + req.getReserveNo();
        }

        return null;
    }
}
