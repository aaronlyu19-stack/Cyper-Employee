package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.impl.event.compensate.handler.StageOrderUnlockCompensateHandler;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.repayengine.util.exception.ResourceLockFailedException;
import cn.sunline.cls.param.enums.DeductType;
import cn.sunline.cls.param.enums.ProductGroupType;
import com.google.common.base.Enums;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @description: 账期制锁分期
 * @author: wuqingwu
 * @create: 2021/08/16 14:47
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPE060010ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private LoanCoreRepayService loanCoreRepayService;

    @Autowired
    private IRepayDataService repayDataService;

    @Autowired
    private StageOrderUnlockCompensateHandler stageOrderUnlockCompensateHandler;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private CouponClient couponClient;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE060010;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            lockStagePlans(repayContext);
            repayApplyService.updateStatus(repayContext.getBo().getRepayApplyNo(), RepayStatus.PROCESSING, RepayStatus.PROCESSING.getCaption(), CommonConst.REPAY_ENGINE);
        } catch (ResourceLockFailedException e) {
            RE_LOG.warn(e, "客户账锁单「PE060010」异常，直接置失败处理");
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), e.getMessage());
            unlockCoupon(repayContext.getBo());
            repayContext.setMessage(e.getMessage());
            repayContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
            return createErrorProcessResult(e.getMessage());
        } catch (CjjServerException ce){
            RE_LOG.warn(ce, "客户账锁单「PE060010」异常，解锁并置失败");
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), ce.getDeveloperMessage());
            unlockCoupon(repayContext.getBo());
            repayContext.setMessage(ce.getDeveloperMessage());
            return createErrorProcessResult(ce.getDeveloperMessage());
        } catch (Exception e) {
            RE_LOG.warn(e, "客户账锁单「PE060010」异常，解锁并置失败");
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), e.getMessage());
            stageOrderUnlockCompensateHandler.unlock(repayContext.getBo().getRepayApplyNo());
            unlockCoupon(repayContext.getBo());
            repayContext.setMessage(e.getMessage());
            repayContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void lockStagePlans(RepayApplyContext repayContext) {
        Map<String,List<String>> stagePlanNoByOrderNoMap = Maps.newHashMap();
        repayContext.getStageOrderWrapperList().forEach(orderWrapper ->{
            List<String> stagePlanNoList = orderWrapper.getStagePlanList().stream().map(StageOrderWrapper.StagePlan::getStagePlanNo).collect(Collectors.toList());
            stagePlanNoByOrderNoMap.put(orderWrapper.getStageOrderNo(),stagePlanNoList);
        });

        List<String> billCycleList = repayContext.getStageOrderWrapperList().stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .map(StageOrderWrapper.StagePlan::getBillCycle)
                .distinct()
                .collect(Collectors.toList());

        DeductType deductType = Enums.getIfPresent(DeductType.class, calcRepayWay(repayContext.getBo().getRepayWay(), repayContext.getBo().getExtInfoMap()))
                .toJavaUtil()
                .orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.ENUM_CAST_EXCEPTION));

        loanCoreRepayService.tryRepayPlansV3(repayContext.getUid(), billCycleList,stagePlanNoByOrderNoMap,
                repayContext.getBo().getRepayApplyNo(), repayContext.getBo().getRepayAmount(),deductType,null);
    }

    /**
     * 由于优惠券业务设计本身的缺陷，导致有可能出现优惠券单边锁，且无法完全避免。此处仅最大可能解锁
     */
    private void unlockCoupon(RepayApplyBo repayApplyBo) {
        Optional<PayToolItem> payToolItemOpt = getCouponItem(repayApplyBo);
        if (!payToolItemOpt.isPresent()) {
            return;
        }
        try {
            couponClient.unLockedCouponByCouponIds(repayApplyBo.getUid(), payToolItemOpt.get().getPayInstrumentNo(), repayApplyBo.getRepayApplyNo());
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("解锁券或消费券发生异常，请确认业务是否异常，已忽略", payToolItemOpt));
        }
    }

    private Optional<PayToolItem> getCouponItem(RepayApplyBo repayApplyBo) {
        List<PayToolItem> payToolItemList = repayApplyBo.getRepaymentBillHandleForDcpList().stream()
                .map(RepaymentBillHandleForDcp::getRepayTrialPlanListComponent)
                .map(RepayTrialPlanListComponent::getPaymentTypeList)
                .flatMap(Collection::stream)
                .filter(payToolItem -> (PayType.isCouponPay(payToolItem.getPayType())) || PayType.isDeductPay(payToolItem.getPayType()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(payToolItemList)) {
            return Optional.empty();
        }
        return Optional.of(payToolItemList.get(0));
    }

    private String calcRepayWay(RepayWay repayWay, Map<String, String> extField) {
        if (repayWay == RepayWay.AUTO_DEDUCT) {
            return DeductTypeEnum.AUTO_DEDUCT.name();
        }
        if (repayWay == RepayWay.MANUAL_DEDUCT && extField != null) {
            if (extField.containsKey(RepayWay.MANUAL_DEDUCT.name())) {
                return extField.get(RepayWay.MANUAL_DEDUCT.name());
            }
        }
        if (repayWay == RepayWay.AO_OFFLINE) {
            return DeductTypeEnum.OFFLINE_REPAY.name();
        }
        return repayWay.name();
    }
}
