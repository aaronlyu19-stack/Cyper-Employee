package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.resp.RepayResult;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductResultMonitor;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductSubmitMonitor;
import cn.caijiajia.repayengine.service.performer.IRepayPerformer;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @description: 线下还款扣款挡板类
 * @author: wuqingwu
 * @create: 2022/02/11 10:33
 */
@Slf4j
@Service("aoOfflinePaySuccessPerformer")
public class AOOfflinePaySuccessPerformerImpl implements IRepayPerformer {


    @Override
    @DeductSubmitMonitor
    public RepayQueryResult doRepay(BaseDeductBill deductBill) {
        //此处不调用任何外部系统进行处理，直接档板返回
        RepayResult repayResult = RepayResult.builder()
                .result(RepayResult.Result.UNKNOWN)
                .successAmount(0)
                .build();
        return buildRepayQueryResult(deductBill, repayResult);
    }

    @Override
    @DeductResultMonitor
    public RepayQueryResult doQuery(BaseDeductBill deductBill) {
        //此处不调用任何外部系统进行处理，直接档板返回
        RepayResult repayResult = RepayResult.builder()
                .result(RepayResult.Result.SUCCESS)
                .repayChannel(DeductTypeEnum.OFFLINE_REPAY.name())
                .message(PayChannel.AO_OFFLINE.getCaption())
                .successAmount(deductBill.getDeductAmount())
                .build();
        return buildRepayQueryResult(deductBill, repayResult);
    }


    private RepayQueryResult buildRepayQueryResult(BaseDeductBill deductBill, RepayResult repayResult) {
        RepayQueryResult.RepayResult result = RepayQueryResult.RepayResult.UNKNOWN;
        if (RepayResult.Result.SUCCESS == repayResult.getResult()) {
            // 线下还款成功
            result = RepayQueryResult.RepayResult.SUCCESS;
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


}
