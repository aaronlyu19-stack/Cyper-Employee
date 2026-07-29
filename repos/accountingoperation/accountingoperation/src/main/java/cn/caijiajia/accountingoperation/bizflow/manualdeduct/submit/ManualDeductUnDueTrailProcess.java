package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductTrailService;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description: 非逾期试算
 * @author: moruihai
 * @create: 2021-08-10 12:02
 **/

@Service("manualDeductUnDueTrailProcess")
@Slf4j
public class ManualDeductUnDueTrailProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {
    @Autowired
    private ManualDeductTrailService manualDeductTrailService;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        List<TrailOrderInfo> trailOrderInfos = manualDeductContext.getUnDueOrderInfoList();
        List<TrailPlanInfoBo> trailPlanInfoBos = manualDeductTrailService.callFeecalculatorTrail(manualDeductCommonService.convertTrailCommonReq(manualDeductContext),trailOrderInfos, null);
        manualDeductContext.setTrailPlanInfoBos(trailPlanInfoBos);
        manualDeductContext.setIsSettlePlan(true);
        return createSuccessProcessResult();
    }


    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductUnDueTrailProcess;
    }
}
