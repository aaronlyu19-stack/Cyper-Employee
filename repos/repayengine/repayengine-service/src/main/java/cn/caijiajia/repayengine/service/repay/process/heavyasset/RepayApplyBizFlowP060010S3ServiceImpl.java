package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.impl.event.compensate.handler.StageOrderUnlockCompensateHandler;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.exception.ResourceLockFailedException;
import cn.sunline.cls.param.enums.DeductType;
import com.google.common.base.Enums;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 客户账锁单
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP060010S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private LoanCoreRepayService loanCoreRepayService;

    @Autowired
    private IRepayDataService repayDataService;

    @Autowired
    private StageOrderUnlockCompensateHandler stageOrderUnlockCompensateHandler;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P060010S3;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            lockRepayApply(repayContext.getBo());
            repayDataService.updateForProcessing(repayContext.getBo().getRepayApplyNo());
        } catch (ResourceLockFailedException e) {
            RE_LOG.warn(e, "客户账锁单「P060010S3」异常，直接置失败处理");
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), e.getMessage());
            repayContext.setMessage(e.getMessage());
            repayContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
            return createErrorProcessResult(e.getMessage());
        } catch (Exception e) {
            RE_LOG.warn(e, "客户账锁单「P060010S3」异常，解锁并置失败");
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), e.getMessage());
            stageOrderUnlockCompensateHandler.unlock(repayContext.getBo().getRepayApplyNo());
            repayContext.setMessage(e.getMessage());
            repayContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void lockRepayApply(RepayApplyBo repayApplyBo) {
        List<String> stageOrderNoList = repayApplyBo.getRepaymentBillList().stream()
                .map(BaseRepaymentBill::getStageOrderItemList)
                .flatMap(Collection::stream)
                .map(StageOrderItem::getStageOrderNo)
                .distinct()
                .collect(Collectors.toList());
        List<String> stagePlanNoList = repayApplyBo.getRepaymentBillList().stream()
                .map(BaseRepaymentBill::getStageOrderItemList)
                .flatMap(Collection::stream)
                .map(StageOrderItem::getStagePlanItemList)
                .flatMap(Collection::stream)
                .map(StagePlanItem::getStagePlanNo)
                .distinct()
                .collect(Collectors.toList());
        DeductType deductType = Enums.getIfPresent(DeductType.class, calcRepayWay(repayApplyBo.getRepayWay(), repayApplyBo.getExtInfoMap()))
                .orNull();
        String extRepayType = MapUtils.getString(repayApplyBo.getExtInfoMap(), CommonConst.EXT_REPAY_TYPE);

        loanCoreRepayService.tryRepayPlansForStage(repayApplyBo.getUid(), repayApplyBo.getRepayApplyNo(),
                stageOrderNoList, stagePlanNoList, deductType, extRepayType);
    }

    @SuppressWarnings("DuplicatedCode")
    protected String calcRepayWay(RepayWay repayWay, Map<String, String> extField) {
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
        return "";
    }
}
