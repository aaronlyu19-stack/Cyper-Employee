package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.repayengine.client.feign.AccountingOperationClient;
import cn.caijiajia.repayengine.common.req.QueryRepayResultReq;
import cn.caijiajia.repayengine.common.req.RepayReq;
import cn.caijiajia.repayengine.common.resp.RepayResult;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductResultMonitor;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductSubmitMonitor;
import cn.caijiajia.repayengine.service.performer.IRepayPerformer;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 线下还款调用AO扣款及扣款结果查询执行类
 */
@Slf4j
@Service("aoOfflinePayRepayPerformer")
@Deprecated
public class AoOfflinePayRepayPerformerImpl implements IRepayPerformer {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private AccountingOperationClient accountingOperationClient;

    private RepayQueryResult buildRepayQueryResult(BaseDeductBill deductBill, RepayResult repayResult) {
        RepayQueryResult.RepayResult result = RepayQueryResult.RepayResult.UNKNOWN;
        if (RepayResult.Result.SUCCESS == repayResult.getResult() || RepayResult.Result.PART_SUCCESS == repayResult.getResult()) {
            // 线下还款成功
            result = RepayQueryResult.RepayResult.SUCCESS;
        }
        if (RepayResult.Result.FAILED == repayResult.getResult()) {
            // 线下还款失败
            result = RepayQueryResult.RepayResult.FAILED;
        }
        return buildRepayQueryResult(deductBill, result, repayResult);
    }

    private RepayQueryResult buildRepayQueryResult(BaseDeductBill deductBill, RepayQueryResult.RepayResult result, RepayResult repayResult) {
        RepayQueryResult repayQueryResult = new RepayQueryResult();
        repayQueryResult.setResult(result);
        repayQueryResult.setSuccessAmount(getSuccessAmount(deductBill, result));
        repayQueryResult.fetchExtInfo().setRepayChannel(repayResult.getRepayChannel());
        repayQueryResult.fetchExtInfo().setMessage(repayResult.getMessage());
        return repayQueryResult;
    }


    private int getSuccessAmount(BaseDeductBill deductBill, RepayQueryResult.RepayResult result) {
        if (result == RepayQueryResult.RepayResult.SUCCESS) {
            return deductBill.getDeductAmount();
        }
        return 0;
    }

    @Override
    @DeductSubmitMonitor
    public RepayQueryResult doRepay(BaseDeductBill deductBill) {
        RepayReq repayReq = RepayReq.builder()
                .uid(deductBill.getUid())
                .bizSerial(deductBill.getIncomeSerialNo())
                .transSerial(deductBill.getRepayApplyNo())
                .repayAmount(deductBill.getDeductAmount())
                .build();
        RepayResult repayResult = accountingOperationClient.repay(repayReq);
        return buildRepayQueryResult(deductBill, repayResult);
    }

    @Override
    @DeductResultMonitor
    public RepayQueryResult doQuery(BaseDeductBill deductBill) {
        QueryRepayResultReq queryRepayResultReq = QueryRepayResultReq.builder()
                .uid(deductBill.getUid())
                .bizSerial(deductBill.getIncomeSerialNo())
                .transSerial(deductBill.getRepayApplyNo())
                .build();
        RepayResult repayResult = accountingOperationClient.queryRepayReault(queryRepayResultReq);
        return buildRepayQueryResult(deductBill, repayResult);
    }
}
