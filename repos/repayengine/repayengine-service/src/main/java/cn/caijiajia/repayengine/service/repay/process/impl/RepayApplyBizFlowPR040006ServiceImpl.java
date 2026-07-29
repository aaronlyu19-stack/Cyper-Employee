package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.exception.ResourceLockFailedException;
import cn.sunline.cls.param.enums.DeductType;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * @description: 锁单
 * @author: wuqingwu
 * @create: 2022/06/02 12:23
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040006)
public class RepayApplyBizFlowPR040006ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanCoreRepayService loanCoreRepayService;

    @Autowired
    private IRepayDataService repayDataService;

    private static final RELog RE_LOG = RELog.of(log);
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040006;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayApplyContext) {
        try {
            lockStagePlans(repayApplyContext);
            repayDataService.updateForProcessing(repayApplyContext.getBo().getRepayApplyNo());
        } catch (ResourceLockFailedException e) {
            RE_LOG.warn(e, "客户账锁单PR040006异常,直接置失败处理");
            repayApplyContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
            repayDataService.updateForFailed(repayApplyContext.getBo().getRepayApplyNo(), e.getMessage());
            return createErrorProcessResult(e.getMessage());
        } catch (CjjServerException ce){
            RE_LOG.warn(ce, "客户账锁单「PR040006」异常，解锁并置失败");
            repayDataService.updateForFailed(repayApplyContext.getBo().getRepayApplyNo(), ce.getDeveloperMessage());
            repayApplyContext.setMessage(ce.getDeveloperMessage());
            return createErrorProcessResult(ce.getDeveloperMessage());
        } catch (Exception e) {
            RE_LOG.warn(e, "客户账锁单PR040006异常,解锁并置失败");
            repayApplyContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
            repayDataService.updateForFailed(repayApplyContext.getBo().getRepayApplyNo(), e.getMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void lockStagePlans(RepayApplyContext repayContext) {
        Map<String, List<String>> stagePlanNoByOrderNoMap = Maps.newHashMap();
        repayContext.getBo().getRepaymentBillList().forEach(repaymentBill -> {
            repaymentBill.getStageOrderItemMap().forEach((orderNo,stagePlanItemList) ->{
                stagePlanNoByOrderNoMap.put(orderNo, Lists.newArrayList());
            });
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
