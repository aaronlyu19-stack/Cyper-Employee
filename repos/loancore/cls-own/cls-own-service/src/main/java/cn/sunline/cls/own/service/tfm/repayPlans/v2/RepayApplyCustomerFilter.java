package cn.sunline.cls.own.service.tfm.repayPlans.v2;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.common.CustomerProcessFilter;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayDetail;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyReq;
import cn.sunline.rpc.common.txn.process.Context;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款锁分期自定义过滤器
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
@Service("repayApplyCustomerFilter")
public class RepayApplyCustomerFilter implements CustomerProcessFilter {

    private static final String LOCK_KEY_PREFIX = "loancore:repayApply:";

    @Autowired(required = false)
    private DistributedLock distributedLock;

    @Override
    public void beforeProcess(Context<ReqInfo, RespInfo> context) {
        RepayApplyReq repayApplyReq = (RepayApplyReq) context.getReqInfo();
        List<String> lockKeys = lockKey(repayApplyReq);
        for (String lockKey : lockKeys) {
            LockUtils.tryDistributedLock(distributedLock, lockKey);
        }
        repayApplyReq.setLockKeys(lockKeys);
    }

    @Override
    public void afterProcess(Context<ReqInfo, RespInfo> context) {
        RepayApplyReq repayApplyReq = (RepayApplyReq) context.getReqInfo();
        List<String> lockKeys = repayApplyReq.getLockKeys();
        if (CollectionUtils.isNotEmpty(lockKeys)) {
            for (String lockKey : lockKeys) {
                LockUtils.releaseDistributedLock(distributedLock, lockKey);
            }
        }
    }

    /**
     * 分布式锁key列表
     *
     * @param repayApplyReq
     * @return
     */
    public List<String> lockKey(RepayApplyReq repayApplyReq) {
        List<String> lockKeys = Lists.newArrayList();
        // 锁单流水号
        if (StringUtils.isNotBlank(repayApplyReq.getOrigExtBizOrderId())) {
            lockKeys.add(LOCK_KEY_PREFIX + repayApplyReq.getOrigExtBizOrderId());
        }
        // 锁账期
        if (CollectionUtils.isNotEmpty(repayApplyReq.getLockStmts())) {
            for (String stmtNo : repayApplyReq.getLockStmts()) {
                lockKeys.add(LOCK_KEY_PREFIX + repayApplyReq.getUid() + stmtNo);
            }
        }
        // 锁订单
        if (CollectionUtils.isNotEmpty(repayApplyReq.getLockLoanList())) {
            for (RepayDetail repayDetail : repayApplyReq.getLockLoanList()) {
                lockKeys.add(LOCK_KEY_PREFIX + repayDetail.getBillNo());
            }
        }
        return lockKeys.stream().distinct().collect(Collectors.toList());
    }
}
