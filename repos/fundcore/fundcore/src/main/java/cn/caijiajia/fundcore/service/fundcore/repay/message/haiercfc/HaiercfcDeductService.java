package cn.caijiajia.fundcore.service.fundcore.repay.message.haiercfc;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Created by huangshimin on 2021-07-30.
 */
@Slf4j
@Service
public class HaiercfcDeductService {

    private static final String HARERCFC_DEDUCT_BIZ_KEY = "fundcore_haiercfc_batch_deduct_v1";

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    /**
     * 处理海尔批扣回调内容
     *
     * @param result
     */
    public void deductHandle(RepayResult result) {

        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(result.getLoanNo());

        if (order == null || result.getStatus() == null) {
            log.warn("{}海尔批扣数据异常:{}", result.getLoanNo(), JSONObject.toJSONString(result));
            return;
        }

        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria().andTransTypeEqualTo(TransType.BATCH_DEDUCT.name())
                .andTransSerialEqualTo(result.getRepayNo());
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(order.getFund());
        }
        transLogExample.setOrderByClause("created_at desc limit 1");
        List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample);
        // 如果一天内已经存在该笔订单的批扣通知，就不会再次走后面的逻辑
        if (CollectionUtils.isNotEmpty(transLogs)) {
            log.info("海尔当天已存在{}该笔批扣回调，忽略", order.getStageOrderNo());
            return;
        }

        // insert deduct log
        insertHaierBatchDeductData(order, result);

        bizFlowFactory.createBizFlow(HARERCFC_DEDUCT_BIZ_KEY, result.getRepayNo(), Maps.newHashMap(), result);


    }

    private void insertHaierBatchDeductData(StageOrder stageOrder, RepayResult repayResult) {
        // 还款类型，FS：结清，NM、NF：单期还款
        String repayType = repayResult.getRepayExts().get("repayType");
        // 消息类型，05：客户扣款，
        String msgTyp = repayResult.getRepayExts().get("msgTyp");

        TransLog transLog = new TransLog();
        transLog.setTransSerial(repayResult.getRepayNo());
        transLog.setBizSerial(BankEnum.HAIERCFC.name() + "_" + repayResult.getRepayNo());
        transLog.setUid(stageOrder.getUid());
        transLog.setTransType(TransType.BATCH_DEDUCT.name());
        transLog.setSubTransType(repayType);
        transLog.setResult(StatusEnum.INIT.name());
        String message = repayResult.getRetMsg();
        if (StringUtils.isNotBlank(message) && message.length() >= 45) {
            message = message.substring(0, 45);
        }
        Optional.ofNullable(message).ifPresent(msg -> transLog.setMessage(msg));
        transLog.setMerchDate(new Date());
        transLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        transLog.setRespInfo(JSONObject.toJSONString(repayResult));
        transLog.setDeductChannel(DbKeyThreadlocalStore.getBankThreadLocal());
        transLog.setStageOrderNo(stageOrder.getStageOrderNo());
        // 记录资方还款流水号
        transLog.setSerialNo(repayResult.getRepayNo());
        // 记录扣款类型，批扣还是客服还款
        transLog.setTryNo(msgTyp);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(repayResult.getRepayStagePlanList())) {
            List<Integer> stageNos = Lists.transform(repayResult.getRepayStagePlanList(), RepayResult.RepayStagePlan::getStageNo);
            transLog.setBeginStage(Collections.min(stageNos));
            transLog.setEndStage(Collections.max(stageNos));
        }
        transLogService.insertTransLog(transLog);
    }
}
