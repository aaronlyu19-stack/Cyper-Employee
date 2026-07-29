package cn.caijiajia.fundcore.service.fundcore.repay.message;

import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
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
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@SupportBank(value = BankEnum.ZYXJBANK)
public class FundStandardBatchRepayService {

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

    private static final List<String> QUERY_STATUS = Lists.newArrayList(
            StatusEnum.SUCCESS.toString(), StatusEnum.UNKNOWN.toString(), StatusEnum.PROCESS.toString()
    );

    public void repayNotify(RepayResult result) {
        if (result == null || StringUtils.isBlank(result.getLoanNo())) {
            log.info("还款明细通知结果result:{}", result);
            return;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(result.getLoanNo());
        if (stageOrder == null) {
            log.info("还款明细查询订单失败stageOrder:{}", result.getLoanNo());
            return;
        }
        result.setOrderNo(stageOrder.getStageOrderNo());
        //检查是否已推送
        TransLogExample batchDeductExample = new TransLogExample();
        batchDeductExample.createCriteria().andSerialNoEqualTo(result.getRepayNo())
                .andTransTypeEqualTo(TransType.BATCH_DEDUCT.name())
                .andResultEqualTo(StatusEnum.SUCCESS.name());
        List<TransLog> batchDeductList = transLogService.selectTransLogs(batchDeductExample);
        if (CollectionUtils.isNotEmpty(batchDeductList)) {
            log.info("还款明细通知已推送：{}", result.getRepayNo());
            return;
        }

        boolean isBatchDeduct = true;
        //hkTyp:01 主动还款,02 到期扣款
        String hkTyp = result.getRepayExts().get("hkTyp");
        if (hkTyp.equals("01")) {
            TransLogExample transLogExample = new TransLogExample();
            transLogExample.createCriteria().andStageOrderNoEqualTo(stageOrder.getStageOrderNo()).andTransTypeEqualTo(TranType.REPAY.toString())
                    .andResultIn(QUERY_STATUS);
            List<TransLog> transLogList = transLogService.selectTransLogs(transLogExample);
            //检查是否需要推送（主动还款无需推送,需更新资方扣款流水号）
            if (CollectionUtils.isNotEmpty(transLogList)) {
                for (TransLog log : transLogList) {
                    String hkApplCde = null;
                    if (result.getRepayExts().containsKey("hkApplCde")) {
                        hkApplCde = result.getRepayExts().get("hkApplCde");
                    }

                    if (StringUtils.isNotBlank(hkApplCde) && StringUtils.isNotBlank(log.getSerialNo())) {
                        if (hkApplCde.equals(log.getSerialNo())) {
                            isBatchDeduct = false;
                            //更新资方扣款流水号-主动还款
                            updateTransLog(log.getBizSerial(), result);
                        }
                    }
                }
            }
        }

        if (isBatchDeduct) {
            String bizSerial = UUID.randomUUID().toString();
            //业务流推送
            result.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            newPipelineTask(result, bizSerial);
        } else {
            log.info("还款明细无需更新result:{}", result);
        }
    }

    private void updateTransLog(String bizSerial, RepayResult result) {
        TransLog updateTransLog = new TransLog();
        updateTransLog.setBatchNo(result.getRepayNo());
        transLogService.updateTransLogByBizSerial(updateTransLog, bizSerial);
    }


    public void newPipelineTask(RepayResult result, String bizSerial) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        Map<String, Object> bankMap = configs.getBankProperties().get(bank);
        String bsKey = (String) bankMap.get("batchBskey");
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        String resultStr = JSONObject.toJSONString(result);
        NotifyResultBo notifyResultBo = JSONObject.parseObject(resultStr, NotifyResultBo.class);
        log.info("创建同步还款业务流{},{}", JSONObject.toJSONString(result),JSONObject.toJSONString(notifyResultBo));
        bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, notifyResultBo);
    }
}
