package cn.sunline.cls.own.service.tfc.withdrawvoid;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.common.CustomerProcessFilter;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto.BillNoList;
import cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto.TFCWithdrawVoidReq;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayDetail;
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
 * 退汇自定义过滤器
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/6/24
 */
@Service("withdrawVoidCustomerFilter")
public class WithdrawVoidCustomerFilter implements CustomerProcessFilter {

    private static final String LOCK_KEY_PREFIX = "loancore:repayApply:";

    @Autowired(required = false)
    private DistributedLock distributedLock;

    @Override
    public void beforeProcess(Context<ReqInfo, RespInfo> context) {
        TFCWithdrawVoidReq withdrawVoidReq = (TFCWithdrawVoidReq) context.getReqInfo();
        List<String> lockKeys = lockKey(withdrawVoidReq);
        for (String lockKey : lockKeys) {
            LockUtils.tryDistributedLock(distributedLock, lockKey);
        }
        withdrawVoidReq.setLockKeys(lockKeys);
    }

    @Override
    public void afterProcess(Context<ReqInfo, RespInfo> context) {
        TFCWithdrawVoidReq withdrawVoidReq = (TFCWithdrawVoidReq) context.getReqInfo();
        List<String> lockKeys = withdrawVoidReq.getLockKeys();
        if (CollectionUtils.isNotEmpty(lockKeys)) {
            for (String lockKey : lockKeys) {
                LockUtils.releaseDistributedLock(distributedLock, lockKey);
            }
        }
    }

    /**
     * 分布式锁key列表
     *
     * @param withdrawVoidReq
     * @return
     */
    private List<String> lockKey(TFCWithdrawVoidReq withdrawVoidReq) {
        List<String> lockKeys = Lists.newArrayList();
        // 锁订单
        if (CollectionUtils.isNotEmpty(withdrawVoidReq.getBillNoList())) {
            for (BillNoList billNoList : withdrawVoidReq.getBillNoList()) {
                lockKeys.add(LOCK_KEY_PREFIX + billNoList.getBillNo());
            }
        }
        return lockKeys.stream().distinct().collect(Collectors.toList());
    }
}
