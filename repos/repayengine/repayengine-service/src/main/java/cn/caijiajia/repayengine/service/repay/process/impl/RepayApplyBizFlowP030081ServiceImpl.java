package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.performer.impl.CouponRepayPerformerImpl;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * todo 注：本节点可能存在单边锁券问题，此问题已知，暂时不进行修复
 *
 * @desc：还享花-还款优惠券锁定优惠券节点
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030081ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private CouponRepayPerformerImpl couponRepayPerformer;
    @Autowired
    private DeductService deductService;
    @Autowired
    private CouponClient couponClient;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030081;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<String> lockedFailedCouponIds = Lists.newArrayList();
        repayContext.getBo().getPayToolItemList()
                .stream()
                .filter(payToolItem -> (PayType.isCouponPay(payToolItem.getPayType())) || PayType.isDeductPay(payToolItem.getPayType()))
                .forEach(payToolItem -> {
                            boolean couponLockedResult = couponClient.lockedCouponByCouponIds(payToolItem.getUid(), payToolItem.getPayInstrumentNo(), repayContext.getBo().getRepayApplyNo());
                            if (!couponLockedResult) {
                                lockedFailedCouponIds.add(payToolItem.getPayInstrumentNo());
                            }
                        }
                );
        if (CollectionUtils.isNotEmpty(lockedFailedCouponIds)) {
            return createErrorProcessResult("优惠券锁定失败=" + lockedFailedCouponIds.get(0));
        }
        return createSuccessProcessResult();
    }
}
