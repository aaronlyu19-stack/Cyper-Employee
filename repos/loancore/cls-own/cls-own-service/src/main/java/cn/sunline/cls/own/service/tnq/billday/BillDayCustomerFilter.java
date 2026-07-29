package cn.sunline.cls.own.service.tnq.billday;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.common.CustomerProcessFilter;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillDayReq;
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
 * 账单日查询自定义过滤器
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
public class BillDayCustomerFilter implements CustomerProcessFilter {

    private static final String LOCK_KEY_PREFIX = "loancore:withdraw:";

    @Autowired(required = false)
    private DistributedLock distributedLock;
    @Autowired
    private UnifiedParameterFacility facility;

    @Override
    public void beforeProcess(Context<ReqInfo, RespInfo> context) {
        TNQBillDayReq billDayReq = (TNQBillDayReq) context.getReqInfo();
        List<String> lockKeys = lockKey(billDayReq);
        for (String lockKey : lockKeys) {
            LockUtils.tryDistributedLock(distributedLock, lockKey);
        }
        billDayReq.setLockKeys(lockKeys);
    }

    @Override
    public void afterProcess(Context<ReqInfo, RespInfo> context) {
        TNQBillDayReq billDayReq = (TNQBillDayReq) context.getReqInfo();
        List<String> lockKeys = billDayReq.getLockKeys();
        if (CollectionUtils.isNotEmpty(lockKeys)) {
            for (String lockKey : lockKeys) {
                LockUtils.releaseDistributedLock(distributedLock, lockKey);
            }
        }
    }

    /**
     * 分布式锁key列表
     *
     * @param billDayReq
     * @return
     */
    public List<String> lockKey(TNQBillDayReq billDayReq) {
        List<String> lockKeys = Lists.newArrayList();
        // 锁账单
        final String productGroupCd = billDayReq.getProductGroupCd();
        if (StringUtils.isNotBlank(billDayReq.getUid()) && StringUtils.isNotBlank(productGroupCd)) {
            ProductGroup productGroup = facility.retrieveParameterObject(productGroupCd, ProductGroup.class);
            if (productGroup != null && ProductGroupType.Z.equals(productGroup.getProductGroupType())) {
                lockKeys.add(LOCK_KEY_PREFIX + billDayReq.getUid() + productGroupCd);
            }
        }
        return lockKeys.stream().distinct().collect(Collectors.toList());
    }
}
