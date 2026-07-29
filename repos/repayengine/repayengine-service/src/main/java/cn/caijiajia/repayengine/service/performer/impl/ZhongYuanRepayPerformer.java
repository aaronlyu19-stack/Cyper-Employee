package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayResult;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductSubmitMonitor;
import cn.caijiajia.repayengine.service.performer.IRepayPerformer;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @description: 中原批扣挡板类
 * @author: wuqingwu
 * @create: 2021/04/07 13:49
 */
@Slf4j
@Service("zhongYuanRepayPerformer")
public class ZhongYuanRepayPerformer implements IRepayPerformer {

    @Override
    @DeductSubmitMonitor
    public RepayQueryResult doRepay(BaseDeductBill deductBill) {
        //此处不调用任何外部系统进行处理，直接档板返回成功
        RepayResult repayResult = RepayResult.builder()
                .result(RepayResult.Result.UNKNOWN)
                .successAmount(0)
                .thirdPartySerial(deductBill.getIncomeSerialNo())
                .build();
        return buildRepayQueryResult(repayResult);
    }

    @Override
    @DeductSubmitMonitor
    public RepayQueryResult doQuery(BaseDeductBill deductBill) {
        //此处不调用任何外部系统进行处理，直接档板返回
        RepayResult repayResult = RepayResult.builder()
                .result(RepayResult.Result.SUCCESS)
                .repayChannel(deductBill.getAssetBank().name())//
                .message(RepayWay.AUTO_DEDUCT.getCaption())
                .successAmount(deductBill.getDeductAmount())
                .thirdPartySerial(deductBill.getIncomeSerialNo())
                .build();
        return buildRepayQueryResult(repayResult);
    }


    private RepayQueryResult buildRepayQueryResult(RepayResult repayResult) {
        RepayQueryResult.RepayResult result = RepayQueryResult.RepayResult.UNKNOWN;
        if (RepayResult.Result.SUCCESS == repayResult.getResult() || RepayResult.Result.PART_SUCCESS == repayResult.getResult()) {
            // 还款成功
            result = RepayQueryResult.RepayResult.SUCCESS;
        }
        if (RepayResult.Result.FAILED == repayResult.getResult()) {
            // 还款失败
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
}
