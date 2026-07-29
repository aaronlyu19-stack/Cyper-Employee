package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.impl.event.compensate.handler.StageOrderUnlockCompensateHandler;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.exception.ResourceLockFailedException;
import cn.sunline.cls.param.enums.DeductType;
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
import java.util.stream.Collectors;

/**
 * @description: 分期制重资产锁单
 * @author: wuqingwu
 * @create: 2021/08/27 14:19
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPH060010ServiceImpl extends AbstractRepayBizFlowServiceImpl {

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
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH060010;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            lockStagePlans(repayContext);
            repayDataService.updateForProcessing(repayContext.getBo().getRepayApplyNo());
        } catch (ResourceLockFailedException e) {
            RE_LOG.warn(e, "客户账锁单「PH060010」异常，直接置失败处理");
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), e.getMessage());
            repayContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
            return createErrorProcessResult(e.getMessage());
        } catch (CjjServerException ce){
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), ce.getDeveloperMessage());
            repayContext.setMessage(ce.getDeveloperMessage());
            return createErrorProcessResult(ce.getDeveloperMessage());
        } catch (Exception e) {
            RE_LOG.warn(e, "客户账锁单「PH060010」异常，解锁并置失败");
            repayContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), e.getMessage());
            stageOrderUnlockCompensateHandler.unlock(repayContext.getBo().getRepayApplyNo());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void lockStagePlans(RepayApplyContext repayContext) {
        Map<String, List<String>> stagePlanNoByOrderNoMap = Maps.newHashMap();
        List<StagePlanItem> stagePlanItemList = repayContext.getBo().getStagePlanItemList();
        if(CollectionUtils.isEmpty(stagePlanItemList)){
            stagePlanItemList = repayContext.getBo().getRepaymentBillList().stream().map(BaseRepaymentBill::getStageOrderItemList)
                    .flatMap(Collection::stream)
                    .map(StageOrderItem::getStagePlanItemList)
                    .flatMap(Collection::stream).collect(Collectors.toList());
        }
        Map<String, List<StagePlanItem>> stagePlanByOrderNoMap = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        stagePlanByOrderNoMap.forEach((orderNo, kStagePlanItemList) ->{
            List<String> stagePlanNoList = kStagePlanItemList.stream().map(StagePlanItem::getStagePlanNo).collect(Collectors.toList());
            stagePlanNoByOrderNoMap.put(orderNo,stagePlanNoList);
        });

        DeductType deductType = Enums.getIfPresent(DeductType.class, calcRepayWay(repayContext.getBo().getRepayWay(), repayContext.getBo().getExtInfoMap()))
                .toJavaUtil()
                .orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.ENUM_CAST_EXCEPTION));
        String extRepayType = MapUtils.getString(repayContext.getBo().getExtInfoMap(), CommonConst.EXT_REPAY_TYPE);
        loanCoreRepayService.tryRepayPlansV3(repayContext.getUid(), null,stagePlanNoByOrderNoMap,
                repayContext.getBo().getRepayApplyNo(), repayContext.getBo().getRepayAmount(),deductType,extRepayType);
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
