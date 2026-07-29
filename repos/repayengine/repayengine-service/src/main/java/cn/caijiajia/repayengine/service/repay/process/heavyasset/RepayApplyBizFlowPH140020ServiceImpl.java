package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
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

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 核心锁单
 * @author: wuqingwu
 * @create: 2023/09/04 14:40
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140020)
public class RepayApplyBizFlowPH140020ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private LoanCoreRepayService loanCoreRepayService;

    @Autowired
    private IRepayDataService repayDataService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140020;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayApplyContext) {
        try {
            lockStagePlans(repayApplyContext);
            repayDataService.updateForProcessing(repayApplyContext.getBo().getRepayApplyNo());
        } catch (ResourceLockFailedException e) {
            RE_LOG.warn(e, "客户账锁单PH140020异常,直接置失败处理");
            repayApplyContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
            repayDataService.updateForFailed(repayApplyContext.getBo().getRepayApplyNo(), e.getMessage());
            return createErrorProcessResult(e.getMessage());
        } catch (CjjServerException ce){
            RE_LOG.warn(ce, "客户账锁单「PH140020」异常，解锁并置失败");
            repayDataService.updateForFailed(repayApplyContext.getBo().getRepayApplyNo(), ce.getDeveloperMessage());
            repayApplyContext.setMessage(ce.getDeveloperMessage());
            return createErrorProcessResult(ce.getDeveloperMessage());
        } catch (Exception e) {
            RE_LOG.warn(e, "客户账锁单PH140020异常,解锁并置失败");
            repayApplyContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
            repayDataService.updateForFailed(repayApplyContext.getBo().getRepayApplyNo(), e.getMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }


    private void lockStagePlans(RepayApplyContext repayContext) {
        Map<String, List<String>> stagePlanNoByOrderNoMap = Maps.newHashMap();

        List<StagePlanItem> stagePlanItemList = repayContext.getBo().getRepaymentBillList().stream()
                .map(BaseRepaymentBill::getStageOrderItemList)
                .flatMap(Collection::stream)
                .map(StageOrderItem::getStagePlanItemList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());

        Map<String, List<StagePlanItem>> stagePlanByOrderNoMap = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        stagePlanByOrderNoMap.forEach((orderNo, kStagePlanItemList) ->{
            List<String> stagePlanNoList = kStagePlanItemList.stream().map(StagePlanItem::getStagePlanNo).collect(Collectors.toList());
            stagePlanNoByOrderNoMap.put(orderNo,checkFreeRepay(repayContext.getBo().getExtInfoMap()) ? Lists.newArrayList() : stagePlanNoList);
        });

        DeductType deductType = Enums.getIfPresent(DeductType.class, calcRepayWay(repayContext.getBo().getRepayWay(), repayContext.getBo().getExtInfoMap()))
                .toJavaUtil()
                .orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.ENUM_CAST_EXCEPTION));
        String extRepayType = MapUtils.getString(repayContext.getBo().getExtInfoMap(), CommonConst.EXT_REPAY_TYPE);
        loanCoreRepayService.tryRepayPlansV3(repayContext.getUid(), null,stagePlanNoByOrderNoMap,
                repayContext.getBo().getRepayApplyNo(), repayContext.getBo().getRepayAmount(),deductType,extRepayType);
    }

    private boolean checkFreeRepay(Map<String, String> extInfoMap) {
        if(MapUtils.isNotEmpty(extInfoMap) && CommonConst.FLAG_Y.equals(extInfoMap.get(CommonConst.FREE_REPAY))){
            return true;
        }
        return false;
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
