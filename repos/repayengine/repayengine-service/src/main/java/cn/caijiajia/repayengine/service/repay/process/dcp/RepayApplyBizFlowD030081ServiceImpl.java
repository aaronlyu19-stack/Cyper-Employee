package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * todo 注：本节点可能存在单边锁券问题，此问题已知，暂时不进行修复
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowD030081ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private CouponClient couponClient;

    @Autowired
    private IRepayDataService repayDataService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D030081;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<PayToolItem> payToolItemList = repayContext.getBo().getRepaymentBillHandleForDcpList()
                .stream()
                .map(RepaymentBillHandleForDcp::getRepayTrialPlanListComponent)
                .map(RepayTrialPlanListComponent::getPaymentTypeList)
                .flatMap(Collection::stream)
                .filter(payToolItem -> (PayType.isCouponPay(payToolItem.getPayType())) || PayType.isDeductPay(payToolItem.getPayType()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(payToolItemList)) {
            return createSuccessProcessResult();
        }
        if (payToolItemList.stream().map(PayToolItem::getPayInstrumentNo).distinct().count() > 1) {
            RE_LOG.warn(null, LogPayLoad.of("优惠券数量有误，请排查", payToolItemList));
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), "优惠券数量有误");
            return createErrorProcessResult("优惠券数量有误，请排查");
        }
        PayToolItem payToolItem = payToolItemList.get(0);
        boolean couponLockedResult = couponClient.lockedCouponByCouponIds(payToolItem.getUid(), payToolItem.getPayInstrumentNo(), repayContext.getBo().getRepayApplyNo());
        if (!couponLockedResult) {
            RE_LOG.warn(null, LogPayLoad.of("优惠券锁定失败", payToolItem));
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), "优惠券锁定失败");
            return createErrorProcessResult("优惠券锁定失败");
        }
        return createSuccessProcessResult();
    }
}
