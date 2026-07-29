package cn.caijiajia.fundcore.service.pipeline.creditportrait;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.HBAuditStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.raisecredit.RaisecreditFeignclient;
import cn.caijiajia.fundcore.feign.raisecredit.req.AuditStatusResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 人行授信检查 process
 **/
@Slf4j
@Component
public class PortraitCheckProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private RaisecreditFeignclient raisecreditFeignclient;
    @Autowired
    private CreditInfoService creditInfoService;
    /**
     * 处理中状态
     */
    private static final List<String> CREDIT_PROCESSING_STATUS = Lists.newArrayList();

    static {
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.CREATED.name());
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.PROCESSING.name());
    }

    /**
     * 授信申请
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            String uid = lendTransBo.getLendForm().getUid();
            CreditPortrait creditPortrait = creditPortraitService.queryCreditPortraitByUid(uid);
            //放款流程检查
            if (lendTransBo.getBizSupport().equals(BizSupportEnum.LEND)) {
                if (lendTransBo.getLendForm().getBank().equals(BankEnum.ZYBANK.name())) {
                    if (creditPortrait != null && creditPortrait.getStatus().equals(StatusEnum.FAIL.name())) {
                        // 人行失败则处理放款结果为失败
                        QuotaHandleResult quotaHandleResult = QuotaHandleResult.builder()
                                .status(StatusEnum.FAIL).orderNo(lendTransBo.getLendForm().getStageOrderNo())
                                .retCode("1007")
                                .retMsg("人行征信失败")
                                .build();
                        lendTransBo.getLendProcess().setLendResult(quotaHandleResult);
                        context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL);
                    } else if (creditPortrait != null && "UNKNOWN".equalsIgnoreCase(creditPortrait.getStatus())) {
                        log.warn("uid={}存在非终态人行记录,status={}", uid, creditPortrait.getStatus());
                        context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.PROCESS);
                        return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
                    } else {
                        context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.SUCCESS);
                    }
                    return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
                } else {
                    CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
                    if (creditInfo != null && CREDIT_PROCESSING_STATUS.contains(creditInfo.getCreditStatus())) {
                        log.warn("uid={}存在非终态授信记录,status={}", uid, creditInfo.getCreditStatus());
                        context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.PROCESS);
                        return ProcessResult.builder().
                                processExecStatus(BizFlowStatus.PAUSED).
                                build();
                    }
                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL);
                    return ProcessResult.builder().
                            processExecStatus(BizFlowStatus.SUCCESS).
                            build();
                }
            }
            if (creditPortrait != null) {
                if (creditPortrait.getApplyNo() != null) {
                    lendTransBo.getLendProcess().setCreditApplyNo(creditPortrait.getApplyNo());
                } else {
                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.PROCESS);
                    return ProcessResult.builder().
                            processExecStatus(BizFlowStatus.PAUSED).
                            build();
                }
                AuditStatusResp auditStatusResp = raisecreditFeignclient.selectAuditStatus(uid);
                if (auditStatusResp == null) {
                    log.warn("auditStatusResp = null, bank = {}, uid = {}", lendTransBo.getBank(), uid);
                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.PROCESS);
                    return ProcessResult.builder().
                            processExecStatus(BizFlowStatus.PAUSED).
                            build();
                }
                String hbAuditStatus = auditStatusResp.getHeavyAuditStatus();
                CreditPortraitWithBLOBs creditPortraitWithBLOBs = new CreditPortraitWithBLOBs();
                creditPortraitWithBLOBs.setHandledTimes(creditPortrait.getHandledTimes() + 1);
                if (HBAuditStatusEnum.ACCEPTED.name().equals(hbAuditStatus)
                        || HBAuditStatusEnum.DENIED.name().equals(hbAuditStatus)) {

                    creditPortraitWithBLOBs.setHbAuditStatus(hbAuditStatus);
                } else {
                    log.info("uid={}风控未审核通过,status={}", uid, hbAuditStatus);
                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.PROCESS);
                    return ProcessResult.builder().
                            processExecStatus(BizFlowStatus.PAUSED).
                            build();
                }
                creditPortraitService.updateSelectPortrait(uid, creditPortraitWithBLOBs);

                if (HBAuditStatusEnum.ACCEPTED.name().equals(hbAuditStatus)) {
                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.SUCCESS);
                    return ProcessResult.builder().
                            processExecStatus(BizFlowStatus.SUCCESS).
                            build();
                } else {
                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL);
                    return ProcessResult.builder().
                            processExecStatus(BizFlowStatus.SUCCESS).
                            build();
                }
            } else {
                context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.SUCCESS);
                return ProcessResult.builder().
                        processExecStatus(BizFlowStatus.SUCCESS).
                        build();
            }
        } catch (Exception e) {
            log.warn("调用{}异常{}", getName(), e);
            return ProcessResult.builder().
                    processExecStatus(BizFlowStatus.PAUSED).
                    build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
