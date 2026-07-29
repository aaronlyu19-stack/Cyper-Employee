package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070060ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private CouponClient couponClient;
    @Autowired
    private DeductService deductService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070060;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        //核销优惠券
        try {
            writeOffCoupons(deductBillList);
        } catch (CjjServerException cjje) {
            return createPausedProcessResult(cjje.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void writeOffCoupons(List<DeductBill> deductBillList) {
        deductBillList.stream()
                .filter(deductBill -> PayType.COUPON_PAY.equals(deductBill.getPayType()) || PayType.DEDUCT_PAY.equals(deductBill.getPayType()))
                .filter(deductBill -> DeductStatus.RECORD_SUCCESS.equals(deductBill.getDeductStatus())
                        || DeductStatus.RECORD_FAILED.equals(deductBill.getDeductStatus()))
                .forEach(deductBill -> {
                    //核销优惠券
                    CouponWrapper coupon = unLockedAndWriteOffCoupon(deductBill);
                    if (CouponStatus.USED.equals(coupon.getStatus())) {
                        deductBillService.updateStatusAndExtInfo(deductBill.getDeductBillNo()
                                , DeductStatus.RECORD_SUCCESS, deductBill.getExtInfo(),
                                CommonConst.REPAY_ENGINE);
                    } else {
                        log.warn("coupon unlocked failed,the deduct bill has been RECORD_SUCCESS, couponId={} ,deductBillNo={}", deductBill.getPayInstrumentNo(), deductBill.getDeductBillNo());
                    }
                });
    }

    /**
     * 核销优惠券行为，抽象抽取到对应的服务类并进行事务控制
     *
     * @param deductBill
     * @return
     **/
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public CouponWrapper unLockedAndWriteOffCoupon(DeductBill deductBill) {
        //不论是否使用，均需要进行解锁优惠券
        couponClient.unLockedCouponByCouponIds(deductBill.getUid(), deductBill.getPayInstrumentNo(), deductBill.getIncomeSerialNo());
        CouponTypeEnum couponType = PayType.isCouponPay(deductBill.getPayType()) ? CouponTypeEnum.REPAY_INTEREST
                : (PayType.isDeductPay(deductBill.getPayType()) ?
                CouponTypeEnum.REPAY_INTEREST_DISCOUNT : CouponTypeEnum.NONE);
        //只有被使用的优惠券才需要被注销
        if (DeductStatus.RECORD_SUCCESS.equals(deductBill.getDeductStatus()) && deductBill.getRealDeductAmount() > 0) {
            return couponClient.writeOffCouponByCouponId(deductBill.getUid(),
                    deductBill.getPayInstrumentNo(),
                    couponType,
                    deductBill.getIncomeSerialNo());
        }
        return CouponWrapper.builder()
                .uid(deductBill.getUid())
                .couponId(deductBill.getPayInstrumentNo())
                .status(CouponStatus.ACTIVATED)
                .type(couponType)
                .build();

    }
}
