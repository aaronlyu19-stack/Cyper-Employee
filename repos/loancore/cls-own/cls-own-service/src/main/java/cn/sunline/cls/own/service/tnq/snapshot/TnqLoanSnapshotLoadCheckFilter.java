package cn.sunline.cls.own.service.tnq.snapshot;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.TnqConfig.TnqCommonConfig;
import cn.sunline.cls.base.service.api.tnq.proto.TnqLoanSnapshotReq;
import cn.sunline.cls.base.service.api.tnq.proto.TnqLoanSnapshotResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.base.service.comm.respcode.TnqRespCode;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * <pre>
 * 订单快照查询
 * Part1 校验数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
public class TnqLoanSnapshotLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TnqLoanSnapshotReq, TnqLoanSnapshotResp>> {
    public Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 订单快照数据查询
     */
    private final static String TNQ_LOAN_SNAPSHOT = "tnqLoanSnapshot";

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    @Override
    public ExecuteStatus process(ClsTxnContext<TnqLoanSnapshotReq, TnqLoanSnapshotResp> context) {
        TnqLoanSnapshotReq req = context.getReqInfo();
        TnqLoanSnapshotResp respInfo = context.getRespInfo();
        // 参数校验
        if (StringUtils.isBlank(req.getUid())) {
            TnqRespCode.TQLS_001.putResp(respInfo);
            return ExecuteStatus.STOP;
        }
        if (CollectionUtils.isEmpty(req.getBillNos())) {
            TnqRespCode.TQLS_002.putResp(respInfo);
            return ExecuteStatus.STOP;
        }
        if (StringUtils.isBlank(req.getSnapshotType())) {
            TnqRespCode.TQLS_003.putResp(respInfo);
            return ExecuteStatus.STOP;
        }
        TnqCommonConfig tnqCommonConfig = loanCoreAppConfig.getTnqConfig().get(TNQ_LOAN_SNAPSHOT);
        if (req.getBillNos().size() > tnqCommonConfig.getMaxQueryNum()) {
            TnqRespCode.TQLS_004.putResp(respInfo);
            return ExecuteStatus.STOP;
        }
        return ExecuteStatus.CONTINUE;
    }

}
