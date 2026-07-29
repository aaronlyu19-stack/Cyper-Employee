package cn.sunline.cls.base.service.tfd.setupwithdraw;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.common.CustomerProcessFilter;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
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
public class SetupWithdrawCustomerFilter implements CustomerProcessFilter {

    private static final String LOCK_KEY_PREFIX = "loancore:withdraw:";

    @Autowired(required = false)
    private DistributedLock distributedLock;
    @Autowired
    private UnifiedParameterFacility facility;

    @Override
    public void beforeProcess(Context<ReqInfo, RespInfo> context) {
        TFDSetupWithdrawReq setupWithdrawReq = (TFDSetupWithdrawReq) context.getReqInfo();
        List<String> lockKeys = lockKey(setupWithdrawReq);
        for (String lockKey : lockKeys) {
            LockUtils.tryDistributedLock(distributedLock, lockKey);
        }
        setupWithdrawReq.setLockKeys(lockKeys);
    }

    @Override
    public void afterProcess(Context<ReqInfo, RespInfo> context) {
        TFDSetupWithdrawReq setupWithdrawReq = (TFDSetupWithdrawReq) context.getReqInfo();
        List<String> lockKeys = setupWithdrawReq.getLockKeys();
        if (CollectionUtils.isNotEmpty(lockKeys)) {
            for (String lockKey : lockKeys) {
                LockUtils.releaseDistributedLock(distributedLock, lockKey);
            }
        }
    }

    /**
     * 分布式锁key列表
     *
     * @param setupWithdrawReq
     * @return
     */
    public List<String> lockKey(TFDSetupWithdrawReq setupWithdrawReq) {
        List<String> lockKeys = Lists.newArrayList();
        // 锁单流水号
        if (StringUtils.isNotBlank(setupWithdrawReq.getApplyNo())) {
            lockKeys.add(LOCK_KEY_PREFIX + setupWithdrawReq.getApplyNo());
        }
        // 锁账单
        final String productGroupCd = setupWithdrawReq.getProductGroupCd();
        if (StringUtils.isNotBlank(productGroupCd)) {
            ProductGroup productGroup = facility.retrieveParameterObject(productGroupCd, ProductGroup.class);
            if (productGroup != null && ProductGroupType.Z.equals(productGroup.getProductGroupType())) {
                // 放款场景
                if (StringUtils.isNotBlank(setupWithdrawReq.getContrNo())) {
                    lockKeys.add(LOCK_KEY_PREFIX + setupWithdrawReq.getContrNo());
                }
                // 开户场景
                if (setupWithdrawReq.getCustInfo() != null && StringUtils.isNotBlank(setupWithdrawReq.getCustInfo().getUid())) {
                    lockKeys.add(LOCK_KEY_PREFIX + setupWithdrawReq.getCustInfo().getUid() + productGroupCd);
                }
            }
        }
        return lockKeys.stream().distinct().collect(Collectors.toList());
    }
}
