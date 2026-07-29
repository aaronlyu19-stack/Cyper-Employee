package cn.sunline.cls.own.service.tfb.accounting;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.common.CustomerProcessFilter;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingApplyReq;
import cn.sunline.rpc.common.txn.process.Context;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 账务锁单自定义过滤器
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
public class AccountingApplyCustomerFilter implements CustomerProcessFilter {

    private static final String LOCK_KEY_PREFIX = "loancore:repayApply:";

    @Autowired(required = false)
    private DistributedLock distributedLock;

    @Override
    public void beforeProcess(Context<ReqInfo, RespInfo> context) {
        AccountingApplyReq applyReq = (AccountingApplyReq) context.getReqInfo();
        List<String> lockKeys = lockKey(applyReq);
        for (String lockKey : lockKeys) {
            LockUtils.tryDistributedLock(distributedLock, lockKey);
        }
        applyReq.setLockKeys(lockKeys);
    }

    @Override
    public void afterProcess(Context<ReqInfo, RespInfo> context) {
        AccountingApplyReq applyReq = (AccountingApplyReq) context.getReqInfo();
        List<String> lockKeys = applyReq.getLockKeys();
        if (CollectionUtils.isNotEmpty(lockKeys)) {
            for (String lockKey : lockKeys) {
                LockUtils.releaseDistributedLock(distributedLock, lockKey);
            }
        }
    }

    /**
     * 分布式锁key列表
     *
     * @param applyReq
     * @return
     */
    public List<String> lockKey(AccountingApplyReq applyReq) {
        List<String> lockKeys = Lists.newArrayList();
        // 锁单流水号
        if (StringUtils.isNotBlank(applyReq.getBizSerial())) {
            lockKeys.add(LOCK_KEY_PREFIX + applyReq.getBizSerial());
        }
        // 锁订单
        final List<String> orderNoList = applyReq.getOrderNoList();
        if (CollectionUtils.isNotEmpty(orderNoList)) {
            for (String orderNo : orderNoList) {
                lockKeys.add(LOCK_KEY_PREFIX + orderNo);
            }
        }
        return lockKeys.stream().distinct().collect(Collectors.toList());
    }
}
