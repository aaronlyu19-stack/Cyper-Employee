package cn.caijiajia.fundcore.service.fundcore.repay.message.zafr;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@SupportBank(BankEnum.ZAFR)
public class ZafrBatchDeductService {
    public static final String SPLIT_SYMBOL = "-";
    @Autowired
    private Configs configs;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    public void repayNotify(RepayResult result) {
        if (result == null || StringUtils.isBlank(result.getLoanNo())) {
            log.info("还款明细通知结果result:{}", result);
            return;
        }

        StageOrder stageOrder = stageOrderService.getStageOrderByTransSerial(result.getTransSerial());
        if (stageOrder == null) {
            log.info("还款明细查询订单失败stageOrder:{}", result.getLoanNo());
            return;
        }
        //检查是否已推送
        TransLogExample batchDeductExample = new TransLogExample();
        batchDeductExample.createCriteria().andSerialNoEqualTo(result.getRepayNo())
                .andTransTypeEqualTo(TransType.BATCH_DEDUCT.name())
                .andResultEqualTo(StatusEnum.SUCCESS.name())
                .andBankEqualTo(result.getBank());
        List<TransLog> batchDeductList = transLogService.selectTransLogs(batchDeductExample);
        if (CollectionUtils.isNotEmpty(batchDeductList)) {
            log.info("还款明细通知已推送：{}", result.getRepayNo());
            return;
        }
        String bizSerial = UUID.randomUUID().toString();
        //业务流推送
        newPipelineTask(result, bizSerial, stageOrder);
        insertBatchDeductData(result, bizSerial, stageOrder);
    }

    public void newPipelineTask(RepayResult result, String bizSerial, StageOrder stageOrder) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        Map<String, Object> bankMap = configs.getBankProperties().get(bank);
        String bsKey = (String) bankMap.get("batchBskey");
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        RepayTransBo repayTransBo = RepayTransBo.builder().repayApplyNo(result.getRepayNo())
                .repayResult(result).assetId(stageOrder.getAssetId())
                .orderNo(stageOrder.getStageOrderNo())
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .bank(bank)
                .bizSerial(bizSerial)
                .build();
        log.info("创建同步还款业务流{}", JSONObject.toJSONString(repayTransBo));
        bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, repayTransBo);
    }

    /**
     * 更新批扣数据
     */
    public void insertBatchDeductData(RepayResult repayResult, String bizSerial, StageOrder stageOrder) {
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
                transLog.setBeginStage(Collections.min(stageNos));
                transLog.setEndStage(Collections.max(stageNos));
            }
            transLogService.insertTransLog(transLog);
        }
    }

    private String getInstrumentNo(RepayResult result) {
        return new StringBuffer().append(BankEnum.ZAFR.name()).append(SPLIT_SYMBOL).append(result.getRepayNo()).toString();
    }
}
