package cn.sunline.cls.own.service.tfc.repay.account.v2;

import cn.sunline.cls.base.facility.manager.StmtManager;
import cn.sunline.cls.base.service.context.repay.ClsRepayContext;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Req;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Resp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * <pre>
 * 账单制还款入账业务逻辑处理
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/10
 */
public class RepayIncomeProcBillFilter extends AbstractProcessFilter<ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp>> {
    @Autowired
    private StmtManager stmtManager;

    @Override
    public ExecuteStatus process(ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp> context) {
        RepayIncomeV2Req req = context.getReqInfo();

        List<ClsStmt> repayStmts = context.getRepayStmts();
        if (CollectionUtils.isNotEmpty(repayStmts)) {
            // 更新账单状态
            stmtManager.updateClsStmtRepayStatus(req.getUid(), repayStmts);
            context.setIncomeStmts(repayStmts);
        }

        return ExecuteStatus.CONTINUE;
    }

}
