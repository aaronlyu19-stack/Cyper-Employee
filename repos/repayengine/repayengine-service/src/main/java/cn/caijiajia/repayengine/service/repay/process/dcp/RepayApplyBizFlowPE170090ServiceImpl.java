package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.client.feign.CouponClientV2;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 优惠券消费
 * @author: wuqingwu
 * @create: 2024/04/12 17:31
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170090)
public class RepayApplyBizFlowPE170090ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private CouponClient couponClient;
    @Autowired
    private CouponClientV2 couponClientV2;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170090;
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
            throw e;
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
