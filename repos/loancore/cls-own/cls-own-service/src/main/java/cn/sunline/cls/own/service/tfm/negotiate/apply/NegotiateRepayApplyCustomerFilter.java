package cn.sunline.cls.own.service.tfm.negotiate.apply;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.common.CustomerProcessFilter;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentApplyReq;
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
@Service("negotiateRepayApplyCustomerFilter")
public class NegotiateRepayApplyCustomerFilter implements CustomerProcessFilter {

    private static final String LOCK_KEY_PREFIX = "loancore:repayApply:";

    @Autowired(required = false)
    private DistributedLock distributedLock;

    @Override
    public void beforeProcess(Context<ReqInfo, RespInfo> context) {
        NegotiateRepaymentApplyReq repayApplyReq = (NegotiateRepaymentApplyReq) context.getReqInfo();
        List<String> lockKeys = lockKey(repayApplyReq);
        for (String lockKey : lockKeys) {
            LockUtils.tryDistributedLock(distributedLock, lockKey);
        }
        repayApplyReq.setLockKeys(lockKeys);
    }

    @Override
    public void afterProcess(Context<ReqInfo, RespInfo> context) {
        NegotiateRepaymentApplyReq repayApplyReq = (NegotiateRepaymentApplyReq) context.getReqInfo();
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
    public List<String> lockKey(NegotiateRepaymentApplyReq repayApplyReq) {
        List<String> lockKeys = Lists.newArrayList();
        // 锁单流水号
        if (StringUtils.isNotBlank(repayApplyReq.getBizSerial())) {
            lockKeys.add(LOCK_KEY_PREFIX + repayApplyReq.getBizSerial());
        }

        // 锁订单
        if (StringUtils.isNotBlank(repayApplyReq.getOrderNo())) {
            lockKeys.add(LOCK_KEY_PREFIX + repayApplyReq.getOrderNo());
        }
        return lockKeys.stream().distinct().collect(Collectors.toList());
    }
}
