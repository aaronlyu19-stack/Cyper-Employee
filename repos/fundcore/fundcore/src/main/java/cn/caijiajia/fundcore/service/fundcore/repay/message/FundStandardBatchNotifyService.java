package cn.caijiajia.fundcore.service.fundcore.repay.message;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.service.standard.notify.batch.service.BenefitBatchNotifyService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class FundStandardBatchNotifyService {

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
    @Autowired
    private BenefitBatchNotifyService benefitBatchNotifyService;

    private static final List<String> QUERY_STATUS = Lists.newArrayList(
            StatusEnum.SUCCESS.toString(), StatusEnum.UNKNOWN.toString(), StatusEnum.PROCESS.toString()
    );

    public void repayNotify(RepayResult result) {
        if (result == null || StringUtils.isBlank(result.getLoanNo())) {
            log.info("还款明细通知结果result:{}", result);
            return;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(result.getLoanNo());
        stageOrder = stageOrder == null ? stageOrderService.getStageOrderByTransSerial(result.getLoanNo()) : stageOrder;
        if (stageOrder == null) {
            log.info("还款明细查询订单失败stageOrder:{}", result.getLoanNo());
            return;
        }
        result.setLoanNo(stageOrder.getLoanReceiptNo());
        result.setOrderNo(stageOrder.getStageOrderNo());

        if (benefitBatchNotifyService.checkNotFailedBatchNotify(result.getRepayNo(), stageOrder)) {
            log.info("还款明细通知已推送：{}", result.getRepayNo());
            return;
        }
        //hkTyp:01 主动还款, 其他为资方批扣
        String hkTyp = result.getRepayExts().get("hkTyp");
        if (hkTyp.equals("01")) {
            return;
        }
        String bizSerial = UUID.randomUUID().toString();
        //业务流推送
        result.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        newPipelineTask(result, bizSerial);
    }


    public void newPipelineTask(RepayResult result, String bizSerial) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        Map<String, Object> bankMap = configs.getBankProperties().get(bank);
        String bsKey = (String) bankMap.get("batchBskey");
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        String resultStr = JSONObject.toJSONString(result);

        NotifyResultBo notifyResultBo = JSONObject.parseObject(resultStr, NotifyResultBo.class);
        log.info("创建同步还款业务流{},{}", bizSerial, JSONObject.toJSONString(notifyResultBo));
        if (benefitBatchNotifyService.recordBatchNotify(notifyResultBo, bizSerial)) {
            bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, notifyResultBo);
        }
    }
}
