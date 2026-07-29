package cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2;

import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.sunline.rpc.common.txn.process.RespInfo;
import lombok.Getter;
import lombok.Setter;


/**
 * 还款入账试算响应
 */
@Getter
@Setter
public class RepayIncomeTrial extends RespInfo {
    private static final long serialVersionUID = 1;

    /**
     * 账单试算请求
     */
    private BillRepaymentTrialReq billRepaymentTrialReq;

    /**
     * 订单试算请求
     */
    private RepaymentTrialReqV3 repaymentTrialReqV3;

}
