package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.client.feign.CouponClientV2;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.FunSwitchCode;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 优惠券解锁/消费
 * @author: wuqingwu
 * @create: 2021/08/16 19:57
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPE070050ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private CouponClient couponClient;
    @Autowired
    private CouponClientV2 couponClientV2;

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070050;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        deductBillList = deductBillList.stream()
                .filter(deductBill -> PayType.COUPON_PAY.equals(deductBill.getPayType()) || PayType.DEDUCT_PAY.equals(deductBill.getPayType()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(deductBillList)) {
            return createSuccessProcessResult();
        }
        unLockAndWriteOffCoupon(deductBillList);
        return createSuccessProcessResult();
    }

    public void unLockAndWriteOffCoupon(List<DeductBill> deductBillList) {
        DeductBill deductBill = deductBillList.stream().filter(deductBillItem -> deductBillItem.getDeductStatus() == DeductStatus.RECORD_SUCCESS).findAny().orElse(deductBillList.get(0));
        try {
            doUnLockAndWriteOffCoupon(deductBill);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("解锁券或消费券发生异常，请确认业务是否异常", deductBill.getDeductBillNo()));
            if (!configFunctions.isSwitchOn(FunSwitchCode.WRITE_OFF_COUPON_BLEAR)) {
                throw e;
            }
        }
    }

    /**
     * 不论是否使用，均需要进行解锁优惠券(因为优惠券不支持直接从Locked 状态销券，两阶段销券可能存在风险)
     * 如果优惠券已经使用，需要销券（只有已使用的优惠券才会销券）
     */
    public void doUnLockAndWriteOffCoupon(DeductBill deductBill) {
        String uid = deductBill.getUid();
        String couponId = deductBill.getPayInstrumentNo();
        String orderId = deductBill.getRepayApplyNo();
        if (deductBill.getDeductStatus() != DeductStatus.RECORD_SUCCESS) {
            couponClient.unLockedCouponByCouponIds(uid, couponId, orderId);
            return;
        }
        couponClient.unLockedCouponByCouponIds(uid, couponId, orderId);
        CouponTypeEnum couponType = PayType.isCouponPay(deductBill.getPayType()) ? CouponTypeEnum.REPAY_INTEREST : (PayType.isDeductPay(deductBill.getPayType()) ? CouponTypeEnum.REPAY_INTEREST_DISCOUNT : CouponTypeEnum.NONE);
        couponClientV2.writeOffCouponByCouponId(uid, couponId, couponType, deductBill.getIncomeSerialNo(),deductBill.getRealDeductAmount());
    }
}
