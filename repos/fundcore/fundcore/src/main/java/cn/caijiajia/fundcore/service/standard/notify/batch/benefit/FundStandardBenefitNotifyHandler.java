package cn.caijiajia.fundcore.service.standard.notify.batch.benefit;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.RepayNotifyType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.service.standard.notify.batch.service.BenefitBatchNotifyService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

import static cn.caijiajia.fundcore.constant.RepayNotifyConstant.REPAY_NOTIFY_TYPE;

@Slf4j
@Component
public class FundStandardBenefitNotifyHandler {


    @Autowired
    private Configs configs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BenefitBatchNotifyService benefitBatchNotifyService;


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

        if (benefitBatchNotifyService.checkNotFailedBatchNotify(result.getRepayNo(), stageOrder)) {
            log.info("还款明细通知已推送：{}", result.getRepayNo());
            return;
        }

        //hkTyp:01 主动还款,02 到期扣款
        String notifyType = result.getRepayExts().get(REPAY_NOTIFY_TYPE);
        Boolean checkRepay = false;
        if (notifyType.equals(RepayNotifyType.REPAY.getCode())) {
            checkRepay = benefitBatchNotifyService.recordRepayNotify(stageOrder, result);
        }
        if (!checkRepay) {
            //业务流推送
            result.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            createNotifyFlow(result);
        }
    }

    private static final String BENEFIT_NOTIFY = "benefit_notify";
    private static final String BS_KEY = "bs_key";

    public void createNotifyFlow(RepayResult result) {

        String bizSerial = UUID.randomUUID().toString();
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        Map<String, Object> bankMap = configs.getBankProperties().get(BENEFIT_NOTIFY);
        String bsKey = (String) bankMap.get(BS_KEY);
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        String resultStr = JSONObject.toJSONString(result);
        NotifyResultBo notifyResultBo = JSONObject.parseObject(resultStr, NotifyResultBo.class);
        log.info("创建同步还款业务流{},{}", bizSerial, JSONObject.toJSONString(notifyResultBo));
        if (benefitBatchNotifyService.recordBatchNotify(notifyResultBo, bizSerial)) {
            bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, notifyResultBo);
        }
    }

}
