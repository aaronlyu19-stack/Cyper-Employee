package cn.caijiajia.repayengine.service.performer;

import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;

/**
 * @author liMingLiang
 * @date 2018/12/13
 */
public interface IRepayPerformer {
    /**
     * 进行还款操作
     */
    RepayQueryResult doRepay(BaseDeductBill deductBill);

    /**
     * 查询还款结果
     */
    RepayQueryResult doQuery(BaseDeductBill deductBill);

}
