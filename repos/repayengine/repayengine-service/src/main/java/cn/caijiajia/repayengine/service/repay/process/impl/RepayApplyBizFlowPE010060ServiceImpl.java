package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.sunline.cls.param.enums.DeductType;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * @description: 锁单前置节点
 * @author: wuqingwu
 * @create: 2022/02/17 18:35
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPE010060ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private LoanCoreRepayService loanCoreRepayService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE010060;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            lockStagePlans(repayContext);
        } catch (CjjServerException ce){
            repayContext.setMessage(ce.getDeveloperMessage());
            return createErrorProcessResult(ce.getDeveloperMessage());
        }  catch (Exception e) {
            RE_LOG.warn(e, "客户账锁单「PE010060」异常，解锁并置失败");
            repayContext.setMessage(e.getMessage());
            repayContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void lockStagePlans(RepayApplyContext repayContext) {
        Map<String, List<String>> stagePlanNoByOrderNoMap = Maps.newHashMap();
        if(CollectionUtils.isNotEmpty(repayContext.getReq().getStageRepayApplyList())) {
            for (RepayApplyReq.StageRepayApply stageRepayApply : repayContext.getReq().getStageRepayApplyList()) {
                stagePlanNoByOrderNoMap.putIfAbsent(stageRepayApply.getStageOrderNo(), Lists.newArrayList());
                stagePlanNoByOrderNoMap.get(stageRepayApply.getStageOrderNo()).add(stageRepayApply.getStagePlanNo());
            }
        }
        List<String> billCycleList = repayContext.getReq().getBillNoList();
        DeductType deductType = Enums.getIfPresent(DeductType.class, calcRepayWay(repayContext.getBo().getRepayWay(), repayContext.getBo().getExtInfoMap()))
                .toJavaUtil()
                .orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.ENUM_CAST_EXCEPTION));

        loanCoreRepayService.tryRepayPlansV3(repayContext.getUid(), billCycleList,stagePlanNoByOrderNoMap,
                repayContext.getBo().getRepayApplyNo(), repayContext.getBo().getRepayAmount(),deductType,null);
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


