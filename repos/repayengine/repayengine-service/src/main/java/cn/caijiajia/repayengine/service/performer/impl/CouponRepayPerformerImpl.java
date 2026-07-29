package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.performer.IRepayPerformer;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2018/12/5
 */
@Slf4j
@Service("couponRepayPerformer")
public class CouponRepayPerformerImpl implements IRepayPerformer {

    @Autowired
    private CouponClient couponClient;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private RepayEngineFunctions repayEngineFunctions;


    /**
     * 优惠券支付，优惠券锁定
     */
    @Override
    public RepayQueryResult doRepay(BaseDeductBill deductBill) {
        if (!repayEngineFunctions.dcpV2(deductBill.getDeductBillExtInfo())) {
            // 此处锁券用途不明，暂时不动
            couponClient.lockedCouponByCouponIds(deductBill.getUid(), deductBill.getPayToolItem().getPayInstrumentNo(), deductBill.getIncomeSerialNo());
        }
        return doQuery(deductBill);
    }

    /**
     * 查询优惠券
     */
    @Override
    public RepayQueryResult doQuery(BaseDeductBill baseDeductBill) {

        //重新获取扣款单信息，因为函数参数传见来的有可能是 DeductBill
        BaseDeductBill deductBill = deductBillService.getDeductBillByDeductBillNo(baseDeductBill.getDeductBillNo());


        //默认锁定失败
        PaymentResultResp resp = PaymentResultResp.builder()
                .result(TransResultStatus.FAILED)
                .message(ErrorCode.COUPON_CAN_NOT_BE_USED.getMsg())
                .build();

        CouponWrapper couponWrapper = couponClient.getCouponByCouponId(deductBill.getPayToolItem().getPayInstrumentNo());
        if (couponWrapper != null && CouponStatus.LOCKED.equals(couponWrapper.getStatus())) {
            //锁定成功，就是支付成功
            resp.setResult(TransResultStatus.SUCCESS);
            resp.setMessage(TransResultStatus.SUCCESS.name());
            resp.setChannels(Lists.newArrayList(couponWrapper.getType().name()));
        }
        RepayQueryResult repayResult = new RepayQueryResult();
        repayResult.setResult(getType(resp.getResult()));
        repayResult.fetchExtInfo().setMessage(resp.getMessage());
        if (CollectionUtils.isNotEmpty(resp.getChannels())) {
            repayResult.fetchExtInfo().setRepayChannel(resp.getChannels().get(0));
        }
        repayResult.setSuccessAmount(RepayQueryResult.RepayResult.SUCCESS.equals(repayResult.getResult()) ? deductBill.getDeductAmount() : 0);
        return repayResult;
    }




    private RepayQueryResult.RepayResult getType(TransResultStatus result) {
        if (result == TransResultStatus.SUCCESS) {
            return RepayQueryResult.RepayResult.SUCCESS;
        }
        if (result == TransResultStatus.FAILED) {
            return RepayQueryResult.RepayResult.FAILED;
        }
        return RepayQueryResult.RepayResult.UNKNOWN;
    }
}
