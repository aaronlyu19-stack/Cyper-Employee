package cn.sunline.cls.own.service.tfm.negotiate.confirm;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.common.CustomerProcessFilter;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentConfirmReq;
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
@Service("negotiateRepayConfirmCustomerFilter")
public class NegotiateRepayConfirmCustomerFilter implements CustomerProcessFilter {

    private static final String LOCK_KEY_PREFIX = "loancore:repayApply:";

    @Autowired(required = false)
    private DistributedLock distributedLock;

    @Override
    public void beforeProcess(Context<ReqInfo, RespInfo> context) {
        NegotiateRepaymentConfirmReq req = (NegotiateRepaymentConfirmReq) context.getReqInfo();
        List<String> lockKeys = lockKey(req);
        for (String lockKey : lockKeys) {
            LockUtils.tryDistributedLock(distributedLock, lockKey);
        }
        req.setLockKeys(lockKeys);
    }

    @Override
    public void afterProcess(Context<ReqInfo, RespInfo> context) {
        NegotiateRepaymentConfirmReq req = (NegotiateRepaymentConfirmReq) context.getReqInfo();
        List<String> lockKeys = req.getLockKeys();
        if (CollectionUtils.isNotEmpty(lockKeys)) {
            for (String lockKey : lockKeys) {
                LockUtils.releaseDistributedLock(distributedLock, lockKey);
            }
        }
    }

    /**
     * 分布式锁key列表
     *
     * @param req
     * @return
     */
    public List<String> lockKey(NegotiateRepaymentConfirmReq req) {
        List<String> lockKeys = Lists.newArrayList();
        // 锁单流水号
        if (StringUtils.isNotBlank(req.getBizSerial())) {
            lockKeys.add(LOCK_KEY_PREFIX + req.getBizSerial());
        }

        return lockKeys.stream().distinct().collect(Collectors.toList());
    }
}
