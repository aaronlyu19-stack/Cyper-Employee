package cn.caijiajia.accountingoperation.service.pipeline.offlinerepay;

import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.suning.RepayResultEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayChargeRelation;
import cn.caijiajia.accountingoperation.repository.OfflineRepayChargeRelationRepository;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Date 2019/2/19
 * @Time 下午1:40
 * @Author LiLongsheng
 */

@Component
@Slf4j
public class ChargeOffProcess extends AbstractPipelineProcess {
    @Autowired
    private ChargeOffService chargeOffService;

    @Autowired
    private OfflineRepayService offlineRepayService;

    @Override
    public ProcessResult process(ProcessParameter processParameter) {
        String workOrderNo = processParameter.getPipelineTask().getSerial();
        boolean flag = offlineRepayService.getNewMatchChargeUpLogSwitch(workOrderNo);
        chargeOffService.chargeOffBySystem(workOrderNo, ChargeSubTypeEnum.OFFLINE_REPAY_WORK, flag);
        return ProcessResult.builder()
                .processExecStatus(PipelineExecStatus.DONE)
                .nextProcess(terminalProcess)
                .build();
    }



    @Override
    public String getName() {
        return "ChargeOffProcess";
    }
}
