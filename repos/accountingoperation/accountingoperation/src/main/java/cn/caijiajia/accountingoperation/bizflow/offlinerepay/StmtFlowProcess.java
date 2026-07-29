package cn.caijiajia.accountingoperation.bizflow.offlinerepay;

import cn.caijiajia.accountingoperation.bizflow.BaseMyBizFlowProcess;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @description: 是否账单制-分流
 * @author: xiajiyun
 * @createDate: 2021-12-24 5:46 下午
 */
@Service("stmtFlowProcess")
@Slf4j
public class StmtFlowProcess extends BaseMyBizFlowProcess<OfflineRepayReserveContext> {

    private static final String KEY = "isStmt";

    @Override
    protected ProcessResult process(ProcessContext<OfflineRepayReserveContext> processContext, OfflineRepayReserveContext offlineRepayReserveContext) {
        log.info("stmtFlowProcess reserveNo = {}", offlineRepayReserveContext.getReserveNo());

        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = offlineRepayReserveContext.getRepayDetail().getOfflineRepayReserveInfoItem();
        // 账单制
        if (TradeTypeEnum.STMT.name().equals(offlineRepayReserveInfoItem.getTradeType())) {
            return successWithTrueFlag(processContext, KEY);
        }
        return successWithFalseFlag(processContext, KEY);
    }

    @Override
    public String getName() {
        return "是否账单制-分流";
    }
}
