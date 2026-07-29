package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
@Slf4j
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_PREPARE)
public class SignalStageOrderPausedProcess  extends AutoNameProcess<LendTransBo>{
    @Autowired
    private StageOrderService stageOrderService;
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        StageOrder stageOrderByStageOrderNo = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getLendForm().getStageOrderNo());
        boolean b = stageOrderService.existLendingOrder(lendTransBo.getLendForm().getUid(),stageOrderByStageOrderNo,stageOrderByStageOrderNo.getCreatedAt());
        if(b){
            log.warn("订单暂停中存在还在处理中的订单 stageOrder={}",lendTransBo.getLendForm());
            return pause();
        }else {
            return next();
        }
    }
}
