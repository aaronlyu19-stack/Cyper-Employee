package cn.caijiajia.fundcore.service.pipeline.v2.repay.zyxfbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ZyxfbankBatchEntranceProcess extends AutoNameProcess<RepayResult> {
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private DistributedLock distributedLock;

    public static final String SPLIT_SYMBOL = "-";

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayResult> processContext, RepayResult result) {
        String lockKey = String.format("zyxfbank-batch-deduct-%s", result.getRepayNo());
        try {
            distributedLock.lock(lockKey);
            //检查是否已经推送成功
            TransLogExample transLogExample = new TransLogExample();
            transLogExample.createCriteria().andSerialNoEqualTo(result.getRepayNo())
                    .andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                    .andTransTypeEqualTo(TransType.BATCH_DEDUCT.name());
            transLogExample.setOrderByClause("id desc");
            List<TransLog> transLogList = transLogService.selectTransLogs(transLogExample);
            if (CollectionUtils.isNotEmpty(transLogList)) {
                log.info("{},已推送还款消息，无需再推", result.getRepayNo());
                processContext.addFact(DecisionInputConstant.FACT_NEED_REPAY_NOTIFY, YesNoEnum.NO);
                return createSuccessProcessResult();
            }
            //记录批扣信息
            insertBatchDeductData(result, processContext.getBizSerial());
            processContext.addFact(DecisionInputConstant.FACT_NEED_REPAY_NOTIFY, YesNoEnum.YES);
        } catch (Exception e) {
            log.warn(String.format("批扣信息%s记录异常", result.getRepayNo()), e);
            return createPausedProcessResult("批扣信息记录异常");
        } finally {
            distributedLock.unlock(lockKey);
        }
        return createSuccessProcessResult();
    }


    /**
     * 更新批扣数据
     */
    public void insertBatchDeductData(RepayResult repayResult, String bizSerial) {
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(repayResult.getLoanNo());
        if (stageOrder == null) {
            log.info("还款明细查询订单失败stageOrder:{}", repayResult.getLoanNo());
            return;
        }

        if (CollectionUtils.isEmpty(repayResult.getRepayStagePlanList())) {
            log.info("还款明细空 repayStagePlanList is null：{}", JSONObject.toJSONString(repayResult));
        } else {
            TransLog transLog = new TransLog();
            transLog.setUid(stageOrder.getUid());
            transLog.setTransType(TransType.BATCH_DEDUCT.name());
            transLog.setSubTransType(TransType.BATCH_DEDUCT.name());
            List<BigDecimal> repayTotalAmts = repayResult.getRepayStagePlanList().stream().map(RepayResult.RepayStagePlan::getRepaidTotalAmt).collect(Collectors.toList());
            Integer totalAmt = 0;
            Date merchDate = repayResult.getRepayTime();
            if (merchDate == null) {
                merchDate = new Date();
            }
            for (BigDecimal repayTotalAmt : repayTotalAmts) {
                totalAmt += repayTotalAmt.intValue();
            }
            Integer relTotalAmt = repayResult.getRepayStagePlanList().stream().mapToInt(RepayResult.RepayStagePlan::getStageRepayAmount).sum();
            log.info("还款明细应还总额：{}，实还总额：{}", totalAmt, relTotalAmt);
            if (relTotalAmt < totalAmt) {
                transLog.setSubTransType(DbKeyThreadlocalStore.getBankThreadLocal() + "_" + TransType.PART_REPAY.name());
            }
            transLog.setResult(StatusEnum.INIT.name());
            String message = repayResult.getRetMsg();
            if (StringUtils.isNotBlank(message) && message.length() >= 45) {
                message = message.substring(0, 45);
            }
            Optional.ofNullable(message).ifPresent(msg -> transLog.setMessage(msg));
            transLog.setMerchDate(merchDate);
            transLog.setCreatedAt(merchDate);
            transLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            transLog.setRespInfo(JSONObject.toJSONString(repayResult));
            transLog.setDeductChannel(DbKeyThreadlocalStore.getBankThreadLocal());
            transLog.setStageOrderNo(stageOrder.getStageOrderNo());
            transLog.setAmount(repayResult.getRepayAmount().intValue());
            transLog.setBizSerial(getInstrumentNo(repayResult));
            transLog.setBatchNo(repayResult.getRepayNo());
            transLog.setTransSerial(bizSerial);
            transLog.setSerialNo(repayResult.getRepayNo());
            if (CollectionUtils.isNotEmpty(repayResult.getPlanNos())) {
                List<Integer> stageNos = repayResult.getPlanNos();
                stageNos.sort(Integer::compareTo);
                String loanSts = repayResult.getRepayExts().get("loanSts") == null ? "" : repayResult.getRepayExts().get("loanSts");
                transLog.setBeginStage(stageNos.get(0));
                if (loanSts.equals("SETL")) {
                    transLog.setEndStage(stageOrder.getTotalStage());
                } else {
                    transLog.setEndStage(stageNos.get(stageNos.size() - 1));
                }
            }
            transLogService.insertTransLog(transLog);
        }
    }

    private String getInstrumentNo(RepayResult result) {
        return new StringBuffer().append(result.getBank()).append(SPLIT_SYMBOL).append(result.getRepayNo()).toString();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
