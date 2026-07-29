package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * 还款日志处理
 *
 * @Author wangjingyuan
 * @Date 2019-06-05 15:35
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayLogV2Process extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    /**
     * 还款transLog处理
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayResult result = repayTransBo.getRepayResult();
            TransLog transLog = new TransLog();
            if (isDebtRepay(processContext, repayTransBo)) {
                transLog.setResult(TransResultStatus.SUCCESS.toString());
                transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());
                return createSuccessProcessResult();
            }
            if (result.getStatus() == StatusEnum.SUCCESS) {
                transLog.setResult(TransResultStatus.SUCCESS.toString());
                transLog.setBeginStage(getBeginStage(repayTransBo));
                transLog.setEndStage(getEndStage(repayTransBo));
                if (BankEnum.HAIERCFC.name().equals(repayTransBo.getBank()) && CollectionUtils.isNotEmpty(result.getPlanNos())) {
                    transLog.setBeginStage(Collections.min(result.getPlanNos()));
                    transLog.setEndStage(Collections.max(result.getPlanNos()));
                }
                if (BankEnum.CREDITFLY.name().equals(repayTransBo.getBank()) || BankEnum.SMYFUND.name().equals(repayTransBo.getBank()) ){
                    // 设置实际还款金额
                    Optional.ofNullable(result.getRepayAmount()).ifPresent(amount -> transLog.setAmount(amount.intValue()));
                }
                Optional.ofNullable(repayTransBo.getRepayReq().getCardNo()).ifPresent(cardNo -> transLog.setCardNo(cardNo));
            } else {
                transLog.setResult(TransResultStatus.FAILED.toString());
                // 还款默认内部拒绝，只有在还款查询接口资方返回失败设置了 还款外部拒绝
                transLog.setRejectPhase(StringUtils.isBlank(repayTransBo.getRejectPhase()) ? RejectPhaseEnum.REPAY_FAILED_IN.name() : repayTransBo.getRejectPhase());
            }
            Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> transLog.setRespCode(result.getRetCode()));
            Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
                transLog.setRespInfo(JSONObject.toJSONString(result));
                transLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
            });
            transLog.setUid(repayTransBo.getUid());
            // 支付流水号
            Optional.ofNullable(result.getRepaymentNo()).ifPresent(repaymentNo -> transLog.setSerialNo(repaymentNo));
            Optional.ofNullable(result.getRepayChannel()).ifPresent(repayChannel -> transLog.setDeductChannel(repayChannel));
            Date merchDate = Optional.ofNullable(result.getRepayTime()).orElse(new Date());
            
            transLog.setMerchDate(merchDate);
            operatorDataBaseFactory.findConcreteService(repayTransBo.getBank()).doAfterRepaySuccess(processContext, transLog);
            transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());
            operatorDataBaseFactory.findConcreteService(repayTransBo.getBank()).doAfterRepayOver(processContext);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("还款结果日志更新失败", e);
            return createPausedProcessResult("还款结果日志更新失败");
        }
    }

    private boolean isDebtRepay(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        return (repayTransBo.getDataJson().containsKey(DecisionInputConstant.FACT_REPAY_CHECK)
                && repayTransBo.getDataJson().get(DecisionInputConstant.FACT_REPAY_CHECK).equals(TransType.DEBT_REPAY.toString()))
                || Optional.ofNullable(processContext.getFacts())
                .map(v -> Objects.equals(v.get(DecisionInputConstant.FACT_DEBT_REPAY), YesNoEnum.YES.name()))
                .orElse(false);
    }

    private Integer getBeginStage(RepayTransBo repayTransBo) {
        int beginStage = repayTransBo.getRepayReq().getStagePlans().get(0).getStage();
        return Optional.ofNullable(repayTransBo.getRepayResult().getPlanNos()).map(planNos -> planNos.stream().min(Integer::compareTo)
                .map(begin -> begin).orElse(beginStage)).orElse(beginStage);
    }

    private Integer getEndStage(RepayTransBo repayTransBo) {
        int size = repayTransBo.getRepayReq().getStagePlans().size();
        int endStage = repayTransBo.getRepayReq().getStagePlans().get(size - 1).getStage();
        return Optional.ofNullable(repayTransBo.getRepayResult().getPlanNos()).map(planNos -> planNos.stream().max(Integer::compareTo)
                .map(end -> end).orElse(endStage)).orElse(endStage);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
