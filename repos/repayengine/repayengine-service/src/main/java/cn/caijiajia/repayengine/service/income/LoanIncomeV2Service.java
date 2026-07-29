package cn.caijiajia.repayengine.service.income;

import cn.caijiajia.feecalculator.common.v2.bo.DiscountCoupon;
import cn.caijiajia.feecalculator.common.v2.req.repay.IncomeTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeTrialRespV2;
import cn.caijiajia.loan.common.req.repay.RepayIncomeReq;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.repayengine.common.vo.CouponDeductVo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;

import java.util.List;
import java.util.Map;

public interface LoanIncomeV2Service {


    /**
     * 构建 feecalculator 入账试算v2.0 请求参数
     *
     * @param repayContext   - 本次还款请求相关信息
     * @param deductBillList - 本次入账扣款单列表
     * @param discountCoupon - 本次入账优惠券，如有，没有传null
     * @return 入账试算结果
     */
    IncomeTrialReqV2 buildIncomeTrialReqV2(RepayApplyContext repayContext, List<BaseDeductBill> deductBillList, DiscountCoupon discountCoupon);


    /**
     * feecalculator 入账试算v2.0
     *
     * @param repayContext   - 本次还款请求相关信息
     * @param deductBillList - 本次入账扣款单列表
     * @param discountCoupon - 本次入账优惠券，如有，没有传null
     * @return 入账试算结果
     */
    IncomeTrialRespV2 incomeTrialV2(RepayApplyContext repayContext, List<BaseDeductBill> deductBillList, DiscountCoupon discountCoupon);

    /**
     * 构建 loan 还款入账基于入账试算新接口v2.0 请求参数
     *
     * @param repayContext    - 本次还款请求相关信息
     * @param deductBillList  - 本次入账扣款单列表
     * @param incomeTrialResp -feecalculator 入账试算结果
     * @param discountCoupon  -本次入账优惠券，如有，没有传null
     * @return 还款入账结果
     */
    RepayIncomeReq buildRepayIncomeReqV2(RepayApplyContext repayContext, List<BaseDeductBill> deductBillList, IncomeTrialRespV2 incomeTrialResp, CouponDeductVo discountCoupon, Map<String, BaseDeductBill> deductBillMap);


    /**
     * loan 还款入账新接口v2.0
     *
     * @param repayContext    - 本次还款请求相关信息
     * @param deductBillList  - 本次入账扣款单列表
     * @param incomeTrialResp -feecalculator 入账试算结果
     * @param discountCoupon  -本次入账优惠券，如有，没有传null
     * @return 还款入账结果
     */
    RepayIncomeResp repayIncomeV2(RepayApplyContext repayContext, List<BaseDeductBill> deductBillList, IncomeTrialRespV2 incomeTrialResp, CouponDeductVo discountCoupon);
}
