package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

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
public class RepayApplyBizFlowP070061ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private CouponClient couponClient;
    @Autowired
    private DeductService deductService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070061;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        //核销优惠券
        try {
            deductBillList.stream()
                    .filter(deductBill -> PayType.COUPON_PAY.equals(deductBill.getPayType()) || PayType.DEDUCT_PAY.equals(deductBill.getPayType()))
                    .filter(deductBill -> Lists.newArrayList(DeductStatus.RECORD_FAILED, DeductStatus.RECORD_SUCCESS, DeductStatus.ABORTED).contains(deductBill.getDeductStatus()))
                    .forEach(deductBill -> {
                        //不论是否使用，均需要进行解锁优惠券(因为优惠券不支持直接从Locked 状态销券，两阶段销券可能存在风险)
                        couponClient.unLockedCouponByCouponIds(deductBill.getUid(), deductBill.getPayInstrumentNo(), deductBill.getRepayApplyNo());
                        //如果优惠券已经使用，需要销券（只有已使用的优惠券才会销券）
                        unLockedAndWriteOffCoupon(deductBill);
                    });
        } catch (CjjServerException cjje) {
            return createPausedProcessResult(cjje.getMessage());
        }
        return createSuccessProcessResult();
    }


    /**
     * 核销优惠券行为，抽象抽取到对应的服务类并进行事务控制
     *
     * @param deductBill
     * @return
     **/
    public CouponWrapper unLockedAndWriteOffCoupon(DeductBill deductBill) {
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
