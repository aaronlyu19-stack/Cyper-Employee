package cn.sunline.cls.own.service.tnq.snapshot;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanSnapshotItem;
import cn.sunline.cls.base.service.api.tnq.proto.TnqLoanSnapshotReq;
import cn.sunline.cls.base.service.api.tnq.proto.TnqLoanSnapshotResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.facility.query.TnqSnapshotQueryService;
import cn.sunline.cls.base.service.comm.respcode.TnqRespCode;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


/**
 * <pre>
 * 订单快照查询
 * Part1 校验数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
public class TnqLoanSnapshotBizFilter extends AbstractProcessFilter<ClsTxnContext<TnqLoanSnapshotReq, TnqLoanSnapshotResp>> {
    public Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 订单快照数据查询
     */
    private final static String TNQ_LOAN_SNAPSHOT = "tnqLoanSnapshot";

    @Autowired
    private TnqSnapshotQueryService tnqSnapshotQueryService;


    @Override
    public ExecuteStatus process(ClsTxnContext<TnqLoanSnapshotReq, TnqLoanSnapshotResp> context) {
        TnqLoanSnapshotReq req = context.getReqInfo();
        TnqLoanSnapshotResp respInfo = context.getRespInfo();
        List<LoanSnapshotItem> loanSnapshotItems = tnqSnapshotQueryService.tnqLoanSnapshotQuery(req);
        TnqRespCode.TQLS_000.putResp(respInfo);
        respInfo.setLoanSnapshotItems(loanSnapshotItems);
        return ExecuteStatus.CONTINUE;
    }

}
