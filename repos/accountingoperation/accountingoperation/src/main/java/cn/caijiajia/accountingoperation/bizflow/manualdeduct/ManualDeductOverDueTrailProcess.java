package cn.caijiajia.accountingoperation.bizflow.manualdeduct;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @program: accountingoperation-parent
 * @description: 逾期试算
 * @author: moruihai
 * @create: 2021-08-03 11:09
 **/

@Service("manualDeductOverDueTrailProcess")
@Slf4j
public class ManualDeductOverDueTrailProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {
    @Autowired
    private ManualDeductTrailService manualDeductTrailService;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        List<TrailOrderInfo> trailOrderInfos = manualDeductContext.getRequestOrderInfoList();
        List<TrailOrderInfo> trailOrderInfosNew= filterPayOffOrderInfo(manualDeductContext, trailOrderInfos);
        List<TrailPlanInfoBo> trailPlanInfoBos = manualDeductTrailService.callFeecalculatorTrail(manualDeductCommonService.convertTrailCommonReq(manualDeductContext),trailOrderInfosNew, manualDeductContext.getSubmitReq().getDeductAmount());
        manualDeductContext.setTrailPlanInfoBos(trailPlanInfoBos);
        manualDeductContext.setAcutalOrderInfoList(trailOrderInfosNew);

        return createSuccessProcessResult();
    }


    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductOverDueTrailProcess;
    }
}
