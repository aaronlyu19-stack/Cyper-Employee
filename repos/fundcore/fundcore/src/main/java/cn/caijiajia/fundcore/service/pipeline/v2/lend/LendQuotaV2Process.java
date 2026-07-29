package cn.caijiajia.fundcore.service.pipeline.v2.lend;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.QuotaHandleServiceFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 支用接口V2（要求资方接口幂等）
 **/
@Slf4j
@Component
public class LendQuotaV2Process extends AutoNameProcess<LendTransBo> {

    @Autowired
    private StageService stageService;
    @Autowired
    private QuotaHandleServiceFactory quotaHandleServiceFactory;


    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();

        String uid = lendForm.getUid();
        String bank = lendForm.getBank();
        QuotaHandleResult result;
        String applyNo = lendTransBo.getLendProcess().getApplyNo();
        try {

            //保存放款申请号
            stageService.saveTransSerialByBizSerial(lendForm.getBizSerial(), applyNo);

            Date lendApplyTime = new Date();
            lendTransBo.getLendProcess().setLendApplyTime(lendApplyTime);
            QuotaHandleInfoBo quotaHandleInfoBo = QuotaHandleInfoBo.builder()
                    .applyNo(applyNo)
                    .orderNo(lendForm.getStageOrderNo())
                    .useAmt(lendForm.getAmount())
                    .uid(uid)
                    .bank(bank)
                    .dataJson(lendTransBo.getDataJson())
                    .entrustDt(lendTransBo.getLendProcess().getEntrustDt())
                    .creditApplyNo(lendTransBo.getLendProcess().getCreditApplyNo())
                    .transferReq(lendTransBo.getTransferSeq())
                    .applyDt(lendApplyTime)
                    .docTime(lendTransBo.getLendProcess().getDocTime())
                    .maxFundInterestRate(lendTransBo.getMaxFundInterestRate())
                    .build();

            // 额度支用
            result = quotaHandleServiceFactory.getService(bank).handleQuota(lendForm, quotaHandleInfoBo);

            // 支用结果为null时，默认为未明
            if (result == null) {
                processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
            } else if (StatusEnum.SUCCESS.equals(result.getStatus())) {
                processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.SUCCESS);
            } else if (StatusEnum.FAIL.equals(result.getStatus())) {
                processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
            } else {
                processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
            }
        } catch (Exception e) {
            log.warn(String.format("用户%s的放款订单%s额度支用异常，状态未明", uid, lendForm.getStageOrderNo()), e);
            processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }
        lendTransBo.getLendProcess().setLendResult(result);
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
