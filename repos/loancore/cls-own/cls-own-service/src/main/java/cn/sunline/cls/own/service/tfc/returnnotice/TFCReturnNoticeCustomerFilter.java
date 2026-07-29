package cn.sunline.cls.own.service.tfc.returnnotice;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.common.CustomerProcessFilter;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeReq;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.rpc.common.txn.process.Context;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * <pre>
 * 退货处理自定义过滤器
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/3/3
 */
@Service("tFCReturnNoticeCustomerFilter")
public class TFCReturnNoticeCustomerFilter implements CustomerProcessFilter {

    private static final String LOCK_KEY_PREFIX = "loancore:returnNotice:";
    private static final String REPAY_LOCK_KEY_PREFIX = "loancore:repayApply:";

    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired(required = false)
    private DistributedLock distributedLock;
    @Autowired
    private UnifiedParameterFacility facility;

    @Override
    public void beforeProcess(Context<ReqInfo, RespInfo> context) {
        TFCReturnNoticeReq returnNoticeReq = (TFCReturnNoticeReq) context.getReqInfo();
        List<String> lockKeys = lockKey(returnNoticeReq);
        for (String lockKey : lockKeys) {
            LockUtils.tryDistributedLock(distributedLock, lockKey);
        }
        returnNoticeReq.setLockKeys(lockKeys);
    }

    @Override
    public void afterProcess(Context<ReqInfo, RespInfo> context) {
        TFCReturnNoticeReq returnNoticeReq = (TFCReturnNoticeReq) context.getReqInfo();
        List<String> lockKeys = returnNoticeReq.getLockKeys();
        if (CollectionUtils.isNotEmpty(lockKeys)) {
            for (String lockKey : lockKeys) {
                LockUtils.releaseDistributedLock(distributedLock, lockKey);
            }
        }
    }

    /**
     * 分布式锁key列表
     *
     * @param returnNoticeReq
     * @return
     */
    public List<String> lockKey(TFCReturnNoticeReq returnNoticeReq) {
        List<String> lockKeys = Lists.newArrayList();
        ClsLoan clsLoan = loanInquirer.findLoanByBillNo(returnNoticeReq.getBillNo());
        if (clsLoan != null) {
            ProductGroup productGroup = facility.retrieveParameterObject(clsLoan.getProductGroupCd(), ProductGroup.class);
            if (productGroup != null && ProductGroupType.Z.equals(productGroup.getProductGroupType())) {
                lockKeys.add(LOCK_KEY_PREFIX + clsLoan.getLoanAcctNo());
            }
            // 还款并发控制
            lockKeys.add(REPAY_LOCK_KEY_PREFIX + clsLoan.getBillNo());
        }
        return lockKeys.stream().distinct().collect(Collectors.toList());
    }

}
