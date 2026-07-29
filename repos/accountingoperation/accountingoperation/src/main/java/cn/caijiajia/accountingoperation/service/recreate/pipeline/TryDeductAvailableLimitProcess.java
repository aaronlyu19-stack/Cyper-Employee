package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.accountbalance.common.constant.LimitDeductTypeEnum;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateOrderSnapshotExtBo;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.recreate.RecreateCommonService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.riskaccountengine.common.constant.AccountOperationTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.BalanceResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TryDeductAvailableLimitProcess extends RecreatePipelineProcess {

    @Autowired
    private RecreateCommonService recreateCommonService;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private LoanConfirmOrderProcess loanConfirmOrderProcess;

    @Override
    protected ProcessResult doProcess(ProcessParameter processParameter, RecreateTicket recreateTicket,
                                      RecreateOrderSnapshot snapshot) {
        log.info("recreateOrder TryDeductAvailableLimitProcess start:recreateNo:{}", recreateTicket.getRecreateNo());
        RecreateOrderSnapshotExtBo extBo = recreateCommonService.getRecreateOrderSnapshotExtBo(snapshot.getExtData());
        String creationSerial = extBo.getCreationSerial();
        UpdateAvailableLimitReq limitReq = buildTryDeductLimitReq(snapshot, creationSerial, extBo);
        BalanceResp balanceResp = creditAccountFeignClient.tryDeductAvailableLimit(limitReq);
        Checker.checkAndThrowException(balanceResp == null,"新重建工单try扣减额度返回异常!");
        return nextProcess(loanConfirmOrderProcess, snapshot.getOrderSnapshotNo());
    }

    @Override
    protected ProcessResult handleException(ProcessParameter processParameter, RecreateTicket recreateTicket,
                                            RecreateOrderSnapshot snapshot, Exception ex) {
        log.warn("recreateOrder TryDeductAvailableLimitProcess异常:", ex);
        RecreateOrderSnapshotExtBo extBo = recreateCommonService.getRecreateOrderSnapshotExtBo(snapshot.getExtData());
        //cancle额度扣减
        creditAccountFeignClient.cancelDeductAvailableLimit(extBo.getCreationSerial());
        return pauseCurrent(processParameter);
    }


    private UpdateAvailableLimitReq buildTryDeductLimitReq(RecreateOrderSnapshot snapshot, String creationSerial, RecreateOrderSnapshotExtBo extBo) {
        String businessType = snapshot.getBusinessType();
        if (StringUtils.equals(businessType, BusinessTypeEnum.API_ASSET.name())) {
            businessType = StringUtils.join(businessType, "_", extBo.getChannel());
        }
        return UpdateAvailableLimitReq.builder()
                .uid(snapshot.getUid())
                .businessType(businessType)
                .amount(snapshot.getDockingTotalPrinciple())
                .transSerial(creationSerial)
                .event(AccountOperationTypeEnum.LEND)
                .limitDeductType(LimitDeductTypeEnum.NORMAL)
                .limitLockedId(snapshot.getLoanNewOrderNo())
                .build();
    }
}