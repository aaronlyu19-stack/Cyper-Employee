package cn.sunline.cls.own.service.tnt.stmtquery;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryResp;
import cn.sunline.cls.own.service.api.tnt.proto.stmt.StmtList;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 账单查询还款状态兼容
 * 出让等其他场景导致账单实际没有剩余待还但状态未结清会被兼容成账单结清
 * 这与查询条件还款状态不一致,不能直接通过数据库底层的状态过滤,要按计算后的状态过滤
 *
 * @author wangtaotao
 */
@Service
public class TNTStmtQueryRepayStatusFilter extends AbstractProcessFilter<ClsTxnContext<TNTStmtQueryReq, TNTStmtQueryResp>> {

    @Override
    public ExecuteStatus process(ClsTxnContext<TNTStmtQueryReq, TNTStmtQueryResp> context) {
        TNTStmtQueryReq req = context.getReqInfo();
        final String repayStatus = req.getRepayStatus();
        if (StringUtils.isNotBlank(repayStatus)) {
            TNTStmtQueryResp resp = context.getRespInfo();
            List<StmtList> stmtList = resp.getStmtList();
            if (CollectionUtils.isNotEmpty(stmtList)) {
                List<StmtList> stmtListNew = stmtList.stream()
                        .filter(stmt -> repayStatus.equals(stmt.getRepayStatus()))
                        .collect(Collectors.toList());
                resp.setStmtList(stmtListNew);
                context.setRespInfo(resp);
            }
        }
        return ExecuteStatus.CONTINUE;
    }

}
