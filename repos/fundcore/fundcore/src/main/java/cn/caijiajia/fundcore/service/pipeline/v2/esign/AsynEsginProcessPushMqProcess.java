package cn.caijiajia.fundcore.service.pipeline.v2.esign;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.FileDownLoadBo;
import cn.caijiajia.fundcore.bo.common.AsynContractBo;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ESignRechargeService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class AsynEsginProcessPushMqProcess extends AutoNameProcess<AsynContractBo> {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ContractSignLogService contractSignLogService;
    @Autowired
    private ESignRechargeService eSignRechargeService;

    @Override
    protected ProcessResult doProcess(ProcessContext<AsynContractBo> processContext, AsynContractBo asynContractBo) {
        StageOrder stageOrder = stageOrderService.fistStageOrderById(processContext.getRequestParam().getLendForm().getUid());
        if (stageOrder.getStageOrderNo().equals(processContext.getRequestParam().getLendForm().getStageOrderNo())) {
            return next();
        } else {
            List<ContractSignLog> fistStageOrderLog = contractSignLogService.selectByStageOrderNo(stageOrder.getStageOrderNo());
            if (hasPaused(fistStageOrderLog)) {
                log.warn("首次订单还未合同还未生产 订单号={}", stageOrder.getStageOrderNo());
                return pause();
            }
            List<ContractSignLog> selfOrderSignLog = contractSignLogService.selectByStageOrderNo(processContext.getRequestParam().getLendForm().getStageOrderNo());
            List<String> transform = Lists.transform(selfOrderSignLog, ContractSignLog::getContractType);
            fistStageOrderLog = fistStageOrderLog.stream().filter(log -> !transform.contains(log.getContractType())).collect(Collectors.toList());
            selfOrderSignLog.addAll(fistStageOrderLog);
            Set<FileDownLoadBo> collect = selfOrderSignLog.stream().map(bo -> {
                String[] split = bo.getContractPath().split("\\|");
                if (split.length == 1) {
                    return null;
                }
                return FileDownLoadBo.builder()
                        .filePath(bo.getContractPath())
                        .contractCode(bo.getContractType())
                        .bizSerial(processContext.getRequestParam().getLendForm().getStageOrderNo())
                        .bucketName(split[0])
                        .filePath(split[1])
                        .build();
            }).filter(bo -> bo != null).collect(Collectors.toSet());
            if (collect.size() != processContext.getRequestParam().getMqSize()) {
                return pause("还没有合同为生成完全");
            }
            processContext.getRequestParam().setFileDownLoadBos(Lists.newArrayList(collect));
            boolean recharge = eSignRechargeService.recharge(processContext.getRequestParam());
            if (!recharge) {
                return pause();
            }
            return next();

        }
    }


    private boolean hasPaused(List<ContractSignLog> contractSignLogs) {
        for (ContractSignLog contractSignLog : contractSignLogs) {
            if (!contractSignLog.getContractStatus().equals(ESignStateEnum.SUCCESS.toString())) {
                return true;
            }
        }
        return false;
    }
}
