package cn.caijiajia.fundcore.service.standard.notify.batch.service;


import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.constant.RepayNotifyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @desc ：分润批扣业务处理类
 * @auth ：majc
 * @date ：2023/5/26
 **/
@Slf4j
@Service
public class BenefitBatchNotifyService {


    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private TransLogService transLogService;
    @Autowired
    protected DistributedLock distributedLock;


    public boolean checkNotFailedBatchNotify(String repayNo, StageOrder stageOrder) {
        //检查是否已推送
        TransLogExample batchDeductExample = new TransLogExample();
        batchDeductExample.createCriteria().andSerialNoEqualTo(repayNo)
                .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andTransTypeEqualTo(TransType.BATCH_DEDUCT.name())
                .andResultNotEqualTo(StatusEnum.FAILED.name());

        List<TransLog> batchDeductList = transLogService.selectTransLogs(batchDeductExample);
        return CollectionUtils.isNotEmpty(batchDeductList);
    }

    /**
     * 更新批扣数据
     */
    public boolean recordBatchNotify(NotifyResultBo repayResult, String bizSerial) {
        String lockKey = "";
        try {
            repayResult.setTransLogBizSerial(bizSerial);

            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(repayResult.getLoanNo());
            if (CollectionUtils.isEmpty(repayResult.getRepayStagePlanList())) {
                log.info("还款明细空 repayStagePlanList is null：{}", JSONObject.toJSONString(repayResult));
                throw new RuntimeException("还款明细空 repayStagePlanList ");
            }
            lockKey = getLockKey(repayResult.getRepayNo(), stageOrder.getFund(), stageOrder.getStageOrderNo());
            distributedLock.lock(lockKey);
            if (checkNotFailedBatchNotify(repayResult.getRepayNo(),stageOrder)) {
                return false;
            }
            String hkTyp = "02";
            if (repayResult.getRepayExts() != null) {
                hkTyp = repayResult.getRepayExts().get("hkTyp");
            }
            TransLog transLog = new TransLog();
            transLog.setUid(stageOrder.getUid());
            transLog.setTransType(TransType.BATCH_DEDUCT.name());
            if ("01".equals(hkTyp)) {
                transLog.setSubTransType(TransType.BATCH_USER_PAY.name());
            } else {
                transLog.setSubTransType(TransType.BATCH_DEDUCT.name());
            }
            transLog.setResult(StatusEnum.UNKNOWN.name());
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
            if (relTotalAmt < totalAmt) {
                transLog.setSubTransType(DbKeyThreadlocalStore.getBankThreadLocal() + "_" + TransType.PART_REPAY.name());
            }
            String message = repayResult.getRetMsg();
            if (StringUtils.isNotBlank(message) && message.length() >= 45) {
                message = message.substring(0, 45);
            }
            Optional.ofNullable(message).ifPresent(msg -> transLog.setMessage(msg));
            transLog.setMerchDate(merchDate);
            transLog.setCreatedAt(new Date());
            transLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            transLog.setRespInfo(JSONObject.toJSONString(repayResult));
            transLog.setDeductChannel(DbKeyThreadlocalStore.getBankThreadLocal());
            transLog.setStageOrderNo(stageOrder.getStageOrderNo());
            transLog.setAmount(repayResult.getRepayAmount().intValue());
            transLog.setBizSerial(bizSerial);
            transLog.setBatchNo(repayResult.getRepayNo());
            transLog.setTransSerial(bizSerial);
            transLog.setSerialNo(repayResult.getRepayNo());
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(repayResult.getPlanNos())) {
                List<Integer> stageNos = repayResult.getPlanNos();
                stageNos.sort(Integer::compareTo);
                String loanSts = repayResult.getRepayExts().get(RepayNotifyConstant.NOTIFY_ORDER_STATUS) == null ? "" : repayResult.getRepayExts().get(RepayNotifyConstant.NOTIFY_ORDER_STATUS);
                transLog.setBeginStage(stageNos.get(0));
                if (loanSts.equals(RepayNotifyConstant.NOTIFY_ORDER_SETTLED)) {
                    transLog.setEndStage(stageOrder.getTotalStage());
                } else {
                    transLog.setEndStage(stageNos.get(stageNos.size() - 1));
                }
            }
            transLogService.insertTransLog(transLog);
            return true;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }


    private static final String REPAY_APPLY_NO = "hkApplCde";
    private static final List<String> QUERY_STATUS = Lists.newArrayList(
            StatusEnum.SUCCESS.toString(), StatusEnum.UNKNOWN.toString(), StatusEnum.PROCESS.toString()
    );


    public boolean recordRepayNotify(StageOrder stageOrder, RepayResult result) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(stageOrder.getStageOrderNo()).andTransTypeEqualTo(TranType.REPAY.toString())
                .andResultIn(QUERY_STATUS);
        List<TransLog> transLogList = transLogService.selectTransLogs(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogList)) {
            for (TransLog log : transLogList) {
                String hkApplCde = null;
                if (result.getRepayExts().containsKey(REPAY_APPLY_NO)) {
                    hkApplCde = result.getRepayExts().get(REPAY_APPLY_NO);
                }
                // 检查是否需要推送（主动还款无需推送,需更新资方扣款流水号）
                if (StringUtils.isNotBlank(hkApplCde) && StringUtils.isNotBlank(log.getSerialNo())) {
                    if (hkApplCde.equals(log.getSerialNo())) {
                        // 更新资方扣款流水号-主动还款
                        updateTransLog(log.getBizSerial(), result);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void updateTransLog(String bizSerial, RepayResult result) {
        TransLog updateTransLog = new TransLog();
        updateTransLog.setBatchNo(result.getRepayNo());
        transLogService.updateTransLogByBizSerial(updateTransLog, bizSerial);
    }

    private static final String LOCK_KEY = "STAND_BATCH_NOTIFY:%s:%s:%s";
    private String getLockKey(String serialNo, String bank, String orderNo) {
        return String.format(LOCK_KEY, serialNo, bank, orderNo);
    }


}
