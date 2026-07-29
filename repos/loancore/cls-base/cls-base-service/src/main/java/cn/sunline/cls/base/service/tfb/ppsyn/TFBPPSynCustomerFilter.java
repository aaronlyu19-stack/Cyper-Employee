package cn.sunline.cls.base.service.tfb.ppsyn;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.common.CustomerProcessFilter;
import cn.sunline.cls.base.facility.manager.StmtManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.own.service.api.tfb.proto.TFBPPSynReq;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.DateUtils;
import cn.sunline.common.StringUtils;
import cn.sunline.rpc.common.txn.process.Context;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <pre>
 * 放款支持回调自定义过滤器
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/3/18
 */
@Service("tFBPPSynCustomerFilter")
public class TFBPPSynCustomerFilter implements CustomerProcessFilter {

    private static final String LOCK_KEY_PREFIX = "loancore:tfbPPSyn:";

    @Autowired
    private StmtManager stmtManager;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private UnifiedParameterFacility facility;
    @Autowired(required = false)
    private DistributedLock distributedLock;

    @Override
    public void beforeProcess(Context<ReqInfo, RespInfo> context) {
        TFBPPSynReq tfbppSynReq = (TFBPPSynReq) context.getReqInfo();
        String lockKey = lockKey(tfbppSynReq);
        tfbppSynReq.setLockKey(LockUtils.tryDistributedLock(distributedLock, lockKey));
    }

    @Override
    public void afterProcess(Context<ReqInfo, RespInfo> context) {
        TFBPPSynReq tfbppSynReq = (TFBPPSynReq) context.getReqInfo();
        LockUtils.releaseDistributedLock(distributedLock, tfbppSynReq.getLockKey());
    }

    /**
     * 分布式锁key列表
     *
     * @param pushReq
     * @return
     */
    public String lockKey(PushReq pushReq) {
        // 入账失败不处理
        if (RespCode.isFailure(pushReq.getRespCode())) {
            return null;
        }
        // 非账单制不处理
        String exBizOrderId = pushReq.getExBizOrderId();
        ClsLoanReg loanReg = loanInquirer.findLoanRegByExBizOrderId(exBizOrderId);
        if (loanReg == null) {
            return null;
        }
        ProductGroup productGroup = facility.retrieveParameterObject(loanReg.getProductGroupCd(), ProductGroup.class);
        if (productGroup != null && ProductGroupType.Z.equals(productGroup.getProductGroupType())) {
            return LOCK_KEY_PREFIX + loanReg.getLoanAcctNo();
        }

        return null;
    }
}
