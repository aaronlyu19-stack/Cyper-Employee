package cn.caijiajia.fundcore.service.fundcore.repay.result;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.infrustracture.mq.info.RepayResultMsgBo;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.CreditChangeService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.service.standard.benefit.FundStandardBenefitRepayRecordHandler;
import cn.caijiajia.fundcore.service.standard.repay.FundDeductionRecordService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @author 黄士民
 * @date 2025/6/7 17:26
 */
@Slf4j
public abstract class AbstractRepayResultService implements IRepayResultService {

    @Autowired
    protected CreditLimitService creditLimitService;

    @Autowired
    protected CreditChangeService creditChangeService;

    @Autowired
    protected OperatorDataBaseFactory operatorDataBaseFactory;

    @Autowired
    protected FundStandardBenefitRepayRecordHandler fundStandardBenefitRepayRecordHandler;

    @Autowired
    protected FundDeductionRecordService fundDeductionRecordService;

    @Autowired
    protected TransLogService transLogService;

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    protected BankDockingProducer bankDockingProducer;

    @Autowired
    protected ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Override
    public void recordRepayLog(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayResult result = repayTransBo.getRepayResult();
        TransLog transLog = new TransLog();
        // 只有result是状态才更新，避免非中间态也更新
        if (!Objects.equals(result.getStatus(), StatusEnum.SUCCESS)
                && !Objects.equals(result.getStatus(), StatusEnum.FAIL)) {
            throw new CjjServerException(10000, "result status is not success or fail");
        }

        if (result.getStatus() == StatusEnum.SUCCESS) {
            transLog.setResult(TransResultStatus.SUCCESS.toString());
        } else {
            transLog.setResult(TransResultStatus.FAILED.toString());
            // 还款默认内部拒绝，只有在还款查询接口资方返回失败设置了 还款外部拒绝
            transLog.setRejectPhase(StringUtils.isBlank(repayTransBo.getRejectPhase()) ? RejectPhaseEnum.REPAY_FAILED_IN.name() : repayTransBo.getRejectPhase());
        }
        result.setSyncContractNoApplyNo(repayTransBo.getSyncContractNoApplyNo());
        result.setRepayWay(repayTransBo.getRepayWay());
        //数禾兜底扣款的时候上游传的第三方支付流水号保存入库
        result.setThidPartSerial(repayTransBo.getThidPartSerial());
        //数禾兜底扣款的时候上游传的清算交易编号入库
        result.setSettlementSerial(repayTransBo.getSettlementSerial());
        // 数禾代运营扣款流水号
        result.setMerchTransSerial(repayTransBo.getMerchTransSerial());
        transLog.setRespInfo(JSON.toJSONString(result));
        transLog.setUid(repayTransBo.getUid());
        Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> transLog.setRespCode(result.getRetCode()));
        Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
            transLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
        });
        // 支付流水号
        Optional.ofNullable(result.getRepaymentNo()).ifPresent(transLog::setSerialNo);
        Optional.ofNullable(result.getRepayChannel()).ifPresent(transLog::setDeductChannel);
        Date merchDate = Optional.ofNullable(result.getRepayTime()).orElse(new Date());
        transLog.setMerchDate(merchDate);
        //如果repayTransBo的amount经过前置逻辑处理结果为0的情况下,更新为上游请求结果
        if (Optional.ofNullable(repayTransBo.getAmount()).filter(i -> i == 0).isPresent() && repayTransBo.getRepayReq() != null) {
            repayTransBo.setAmount(repayTransBo.getRepayReq().getRepayTotal());
        }
        // todo === 重要 ===
        //  还款金额,优先拿还款结果里面的金额，资方没有返回或者返回金额为0就拿还款申请的金额
        Integer repayAmount = (result.getRepayAmount() != null && result.getRepayAmount() != 0L) ? Integer.valueOf(result.getRepayAmount().intValue()) : repayTransBo.getAmount();
        Optional.ofNullable(repayAmount).ifPresent(transLog::setAmount);

        operatorDataBaseFactory.findConcreteService(repayTransBo.getBank()).doAfterRepaySuccess(processContext, transLog);
        transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());
        operatorDataBaseFactory.findConcreteService(repayTransBo.getBank()).doAfterRepayOver(processContext);

        fundStandardBenefitRepayRecordHandler.repaySuccessAfter(repayTransBo);

        // 发送还款结果消息
        sendRepayResultMqMsg(repayTransBo.getBizSerial(), repayTransBo);

        // 更新扣款记录
        fundDeductionRecordService.updateFundDeductionRecord(repayTransBo);
    }

    protected void sendRepayResultMqMsg(String bizSerial, RepayTransBo repayTransBo) {
        try {
            TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(transLog.getStageOrderNo(), repayTransBo.getStageNoList());

            RepayResultMsgBo repayResultMsgBo = RepayResultMsgBo.builder()
                    .uid(transLog.getUid())
                    .stageOrderNo(transLog.getStageOrderNo())
                    .repayMode(transLog.getSubTransType())
                    .bank(transLog.getBank())
                    .assetId(Strings.isNullOrEmpty(transLog.getAssetId()) ? repayTransBo.getAssetId() : transLog.getAssetId())
                    .result(transLog.getResult())
                    .stagePlans(stagePlans)
                    .settleFlag(handleSettleFlag(repayTransBo))
                    .build();

            bankDockingProducer.sendRepayResultMsg(repayResultMsgBo);
        } catch (Exception e) {
            log.warn("send repay result error", e);
        }

    }

    private boolean handleSettleFlag(RepayTransBo repayTransBo) {
        Map<String, Integer> resultMap = repayTransBo.getResultMap();
        Integer settle = repayTransBo.getResultMap() != null ? resultMap.get(RepayCheckEnum.SETTLE_ADVANCE.name()) : null;
        return Objects.nonNull(settle) && settle == 1;

    }

    /**
     * 授信额度通过事件刷新
     *
     * @param bank
     * @param uid
     * @param eventSource
     */
    protected void updateCreditLimitByEventListener(String bank, String uid, String eventSource, String assetId) {
        creditLimitService.updateCreditLimitByEventListener(bank, uid, eventSource, assetId);
    }

    /**
     * 还款环节 同步授信额度
     *
     * @param uid
     * @param bank
     */
    protected void syncCreditLimitByRepay(String uid, String bank, String assetId) {
        creditChangeService.syncCreditLimitByRepay(uid, bank, assetId);
    }

    protected void updateRepayPlanFundItem(RepayTransBo repayTransBo) {
        try {
            clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS).handle(ClearingRepaySuccessContext.builder().repayTransBo(repayTransBo).build());
        } catch (Exception e) {
            throw e;
        }
    }

}
