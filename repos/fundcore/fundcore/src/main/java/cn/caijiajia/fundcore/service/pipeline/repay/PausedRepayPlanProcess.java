package cn.caijiajia.fundcore.service.pipeline.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
@Slf4j
public class PausedRepayPlanProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private BizFlowEngineService bizFlowEngineService;
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        List <StagePlan> stagePlanByStageOrderNo = stagePlanService.getStagePlanByStageOrderNo(processContext.getRequestParam().getLendForm().getStageOrderNo());
        if(CollectionUtils.isEmpty(stagePlanByStageOrderNo)){
            //如果分期为空
            BfProcessInfo bizFlowLastProcess = bizFlowEngineService.findBizFlowLastProcess(processContext.getBizSerial());
            if(new DateTime(bizFlowLastProcess.getCreatedAt()).plusDays(processContext.getRequestParam().getWarnTime()).isBeforeNow()){
                log.warn("放款接口还未批量同步 订单号={}",processContext.getRequestParam().getLendForm().getStageOrderNo());
            }
            return pause();
        }
        return next();
    }
}
