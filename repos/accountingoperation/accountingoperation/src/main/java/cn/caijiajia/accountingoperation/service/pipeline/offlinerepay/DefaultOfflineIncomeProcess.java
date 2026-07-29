package cn.caijiajia.accountingoperation.service.pipeline.offlinerepay;

import cn.caijiajia.accountingoperation.bo.OfflineRepayWorkOrderExtendBo;
import cn.caijiajia.accountingoperation.common.dto.RecoveryLimitSwitchDto;
import cn.caijiajia.accountingoperation.constant.offlinerepay.ReQueryEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrderWithBLOBs;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/*
 * 原先的线下还款通知资方，入账pipeline除了增加TCC，其他不变。
 * 入账结束后需要加上销账的pipeline
 * */
/**
 * @author LiLinZhi
 * @date 2018-02-11 下午12:08
 */
@Component
@Slf4j
public class DefaultOfflineIncomeProcess extends AbstractPipelineProcess {
    @Autowired
    private OfflineRepayService offlineRepayService;
    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    private ChargeOffProcess chargeOffProcess;
    @Autowired
    private OfflineIncomeRecoveryLimitProcess offlineIncomeRecoveryLimitProcess;

    @Override
    public ProcessResult process(ProcessParameter parameterMap) {
        String workOrderNo = parameterMap.getPipelineTask().getSerial();
        log.info("DefaultOfflineIncomeProcess process {}",workOrderNo);
        OfflineRepayWorkOrderWithBLOBs workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(workOrderNo);
        boolean grayFlag = offlineRepayService.getNewMatchChargeUpLogSwitch(workOrderNo);
        if (grayFlag) {
            // 只有RE查询了AO才能去查询RE，或者主动查询RE结果已经还款成功
            ReQueryEnum reQueryEnum = offlineRepayService.queryDeductBillBySuccess(workOrder, true);
            if(!ReQueryEnum.SUCCESS.matches(reQueryEnum)) {
                log.info("IncomeProcess invoke new logic retry {}  ",workOrderNo);
                //没有入账成功则重试
                return ProcessResult.builder()
                        .processExecStatus(PipelineExecStatus.PAUSED)
                        .build();
            }
        }

        if(offlineRepayWorkOrderService.isCallREWorkOrder(workOrder)){
            log.info("IncomeProcess invoke new logic {}.",workOrderNo);
            if(!offlineRepayService.newRepayOfflineRepayWorkOrderPlans(workOrder, grayFlag)){
                log.info("IncomeProcess invoke new logic retry {}  ",workOrderNo);
                //没有入账成功则重试
                return ProcessResult.builder()
                        .processExecStatus(PipelineExecStatus.PAUSED)
                        .build();
            }
        }else{
            RecoveryLimitSwitchDto recoveryLimitSwitchDto = offlineRepayService.repayOfflineRepayWorkOrderPlans(workOrder);
            return ProcessResult.builder()
                    .processExecStatus(PipelineExecStatus.DONE)
                    .nextProcess(offlineIncomeRecoveryLimitProcess).resultParam(recoveryLimitSwitchDto)
                   .build();

        }
        return ProcessResult.builder()
                .processExecStatus(PipelineExecStatus.DONE)
                .nextProcess(chargeOffProcess)
                .build();
    }

    @Override
    public String getName() {
        return "DefaultOfflineIncomeProcess";
    }
}
