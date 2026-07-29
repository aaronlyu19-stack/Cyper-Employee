package cn.sunline.cls.own.service.tfc.repay.account.v2;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.common.CustomerProcessFilter;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.IncomeDetail;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Req;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayLoanInfo;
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
 * 还款入账自定义过滤器
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
@Service("repayIncomeCustomerFilter")
public class RepayIncomeCustomerFilter implements CustomerProcessFilter {

    private static final String LOCK_KEY_PREFIX = "loancore:repayIncome:";

    @Autowired(required = false)
    private DistributedLock distributedLock;

    @Override
    public void beforeProcess(Context<ReqInfo, RespInfo> context) {
        RepayIncomeV2Req repayIncomeV2Req = (RepayIncomeV2Req) context.getReqInfo();
        List<String> lockKeys = lockKey(repayIncomeV2Req);
        for (String lockKey : lockKeys) {
            LockUtils.tryDistributedLock(distributedLock, lockKey);
        }
        repayIncomeV2Req.setLockKeys(lockKeys);
    }

    @Override
    public void afterProcess(Context<ReqInfo, RespInfo> context) {
        RepayIncomeV2Req repayIncomeV2Req = (RepayIncomeV2Req) context.getReqInfo();
        List<String> lockKeys = repayIncomeV2Req.getLockKeys();
        if (CollectionUtils.isNotEmpty(lockKeys)) {
            for (String lockKey : lockKeys) {
                LockUtils.releaseDistributedLock(distributedLock, lockKey);
            }
        }
    }

    /**
     * 分布式锁key列表
     *
     * @param repayIncomeV2Req
     * @return
     */
    public List<String> lockKey(RepayIncomeV2Req repayIncomeV2Req) {
        List<String> lockKeys = Lists.newArrayList();
        // 锁单流水号
        if (StringUtils.isNotBlank(repayIncomeV2Req.getOrigExtBizOrderId())) {
            lockKeys.add(LOCK_KEY_PREFIX + repayIncomeV2Req.getOrigExtBizOrderId());
        }

        // 入账流水号
        List<IncomeDetail> incomeDetails = repayIncomeV2Req.getIncomeDetails();
        if (CollectionUtils.isNotEmpty(incomeDetails)) {
            for (IncomeDetail incomeDetail : incomeDetails) {
                lockKeys.add(LOCK_KEY_PREFIX + incomeDetail.getExtBizOrderId());
            }
        }

        // 锁账期
        List<String> repayStmts = repayIncomeV2Req.getRepayStmts();
        if (CollectionUtils.isNotEmpty(repayStmts)) {
            for (String repayStmt : repayStmts) {
                lockKeys.add(LOCK_KEY_PREFIX + repayIncomeV2Req.getUid() + repayStmt);
            }
        }
        // 锁订单
        List<RepayLoanInfo> repayLoanInfos = repayIncomeV2Req.getRepayLoanInfos();
        if (CollectionUtils.isNotEmpty(repayLoanInfos)) {
            for (RepayLoanInfo repayLoanInfo : repayLoanInfos) {
                lockKeys.add(LOCK_KEY_PREFIX + repayLoanInfo.getBillNo());
            }
        }
        return lockKeys.stream().distinct().collect(Collectors.toList());
    }
}
