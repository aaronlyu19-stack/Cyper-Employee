package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.QueryRepayResultReq;
import cn.caijiajia.repayengine.common.req.RepayReq;
import cn.caijiajia.repayengine.common.resp.RepayResult;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.performer.IRepayPerformer;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 资方档板类
 */
@Slf4j
@Service("bankGateWayBafflePerformer")
public class BankGateWayBafflePerformerImpl implements IRepayPerformer {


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
        return buildRepayQueryResult(result, repayResult);
    }

    private RepayQueryResult buildRepayQueryResult(RepayQueryResult.RepayResult result, RepayResult repayResult) {
        RepayQueryResult repayQueryResult = new RepayQueryResult();
        repayQueryResult.setResult(result);
        repayQueryResult.setSuccessAmount(repayResult.getSuccessAmount());
        repayQueryResult.fetchExtInfo().setRepayChannel(repayResult.getRepayChannel());
        repayQueryResult.fetchExtInfo().setMessage(repayResult.getMessage());
        return repayQueryResult;
    }


    @Override
    public RepayQueryResult doRepay(BaseDeductBill deductBill) {
        RepayReq repayReq = RepayReq.builder()
                .uid(deductBill.getUid())
                .bizSerial(deductBill.getIncomeSerialNo())
                .transSerial(deductBill.getRepayApplyNo())
                .repayAmount(deductBill.getDeductAmount())
                .build();
        //此处不调用任何外部系统进行处理，直接档板返回处理中
        RepayResult repayResult = RepayResult.builder()
                .result(RepayResult.Result.UNKNOWN)
                .repayChannel(PayChannel.DOCKING_OFFLINE.name())
                .message(PayChannel.DOCKING_OFFLINE.getCaption())
                .successAmount(0)
                .thirdPartySerial(repayReq.getBizSerial())
                .build();
        return buildRepayQueryResult(deductBill, repayResult);
    }

    /**
     * 轻资产仅入账和同步额度还款流程扣款结果档板
     * 该接口仅运行轻资产 OUTER_OFFLINE 还款方式调用
     */
    @Override
    public RepayQueryResult doQuery(BaseDeductBill deductBill) {
        QueryRepayResultReq queryRepayResultReq = QueryRepayResultReq.builder()
                .uid(deductBill.getUid())
                .bizSerial(deductBill.getIncomeSerialNo())
                .transSerial(deductBill.getRepayApplyNo())
                .build();
        //此处不调用任何外部系统进行处理，直接档板返回
        RepayResult repayResult = RepayResult.builder()
                .result(RepayResult.Result.UNKNOWN)
                .repayChannel(PayChannel.DOCKING_OFFLINE.name())
                .message(PayChannel.DOCKING_OFFLINE.getCaption())
                .successAmount(deductBill.getDeductAmount())
                .thirdPartySerial(deductBill.getIncomeSerialNo())
                .build();
        if (PayChannel.DOCKING_OFFLINE.equals(deductBill.getPayChannel()) || PayType.BGW_OFFLINE_PAY.equals(deductBill.getPayType())) {
            repayResult.setResult(RepayResult.Result.SUCCESS);
        }
        return buildRepayQueryResult(deductBill, repayResult);
    }

}
