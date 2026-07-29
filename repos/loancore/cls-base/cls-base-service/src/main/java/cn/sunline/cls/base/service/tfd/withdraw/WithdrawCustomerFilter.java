package cn.sunline.cls.base.service.tfd.withdraw;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.common.CustomerProcessFilter;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawReq;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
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
 * 开户放款自定义过滤器
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
public class WithdrawCustomerFilter implements CustomerProcessFilter {

    private static final String LOCK_KEY_PREFIX = "loancore:withdraw:";

    @Autowired(required = false)
    private DistributedLock distributedLock;
    @Autowired
    private UnifiedParameterFacility facility;

    @Override
    public void beforeProcess(Context<ReqInfo, RespInfo> context) {
        TFDWithdrawReq withdrawReq = (TFDWithdrawReq) context.getReqInfo();
        List<String> lockKeys = lockKey(withdrawReq);
        for (String lockKey : lockKeys) {
            LockUtils.tryDistributedLock(distributedLock, lockKey);
        }
        withdrawReq.setLockKeys(lockKeys);
    }

    @Override
    public void afterProcess(Context<ReqInfo, RespInfo> context) {
        TFDWithdrawReq withdrawReq = (TFDWithdrawReq) context.getReqInfo();
        List<String> lockKeys = withdrawReq.getLockKeys();
        if (CollectionUtils.isNotEmpty(lockKeys)) {
            for (String lockKey : lockKeys) {
                LockUtils.releaseDistributedLock(distributedLock, lockKey);
            }
        }
    }

    /**
     * 分布式锁key列表
     *
     * @param tfdWithdrawReq
     * @return
     */
    public List<String> lockKey(TFDWithdrawReq tfdWithdrawReq) {
        List<String> lockKeys = Lists.newArrayList();
        // 锁单流水号
        final WithdrawReq withdrawReq = tfdWithdrawReq.getWithdrawReq();
        if (withdrawReq != null) {
            if (StringUtils.isNotBlank(withdrawReq.getExBizOrderId())) {
                lockKeys.add(LOCK_KEY_PREFIX + withdrawReq.getExBizOrderId());
            }
            // 锁账单
            final String productCd = withdrawReq.getProductCd();
            final String contrNo = tfdWithdrawReq.getContrNo();
            if (StringUtils.isNotBlank(productCd) && StringUtils.isNotBlank(contrNo)) {
                Product product = facility.retrieveParameterObject(productCd, Product.class);
                if (product != null) {
                    final String productGroupCd = product.getProductGroupCd();
                    ProductGroup productGroup = facility.retrieveParameterObject(productGroupCd, ProductGroup.class);
                    if (productGroup != null && ProductGroupType.Z.equals(productGroup.getProductGroupType())) {
                        lockKeys.add(LOCK_KEY_PREFIX + contrNo);
                    }
                }
            }
        }
        return lockKeys.stream().distinct().collect(Collectors.toList());
    }
}
