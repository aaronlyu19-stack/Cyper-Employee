package cn.caijiajia.fundcore.service.fundcore.repay.message.xyxj;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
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
@SupportBank(value = BankEnum.XYXJ)
public class XyxjBatchRepayService {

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
    private StagePlanService stagePlanService;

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
        if (CollectionUtils.isEmpty(result.getRepayStagePlanList())) {
            result.setRepayStagePlanList(splitStagePlan(result));
        }
        if (CollectionUtils.isEmpty(result.getPlanNos())) {
            result.setPlanNos(result.getRepayStagePlanList().stream().map(RepayResult.RepayStagePlan::getStageNo).collect(Collectors.toList()));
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
        log.info("创建同步还款业务流{},{}", JSONObject.toJSONString(result), JSONObject.toJSONString(notifyResultBo));
        bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, notifyResultBo);
    }

    private List<RepayResult.RepayStagePlan> splitStagePlan(RepayResult repayResult) {
        Map<String, String> repayExts = repayResult.getRepayExts();
        Integer settleBeginStage = Integer.valueOf(repayExts.get("settleBeginStage"));
        BigDecimal interest = getMoney(repayExts.get("totalInterest"));
        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(repayResult.getOrderNo());
        stagePlanList = stagePlanList.stream()
                .sorted(Comparator.comparing(StagePlan::getStageNo))
                .filter(v -> v.getStageNo() >= settleBeginStage)
                .collect(Collectors.toList());
        List<RepayResult.RepayStagePlan> repayStagePlanList = new ArrayList<>();
        for (int i = 0; i < stagePlanList.size(); i++) {
            StagePlan stagePlan = stagePlanList.get(i);
            RepayResult.RepayStagePlan repayStagePlan = RepayResult.RepayStagePlan.builder()
                    .stageNo(stagePlan.getStageNo())
                    .repaidTime(repayResult.getRepayTime())
                    .repaidPrinciple(new BigDecimal(stagePlan.getPrincipal()))
                    .repaidPenalty(BigDecimal.ZERO)
                    .stageRepayPrinciple(stagePlan.getPrincipal())
                    .stageRepayPenalty(0)
                    .stageRepayFee(0)
                    .stageStatus("").build();
            // 处理缩期，利息放于首期
            if (i == 0) {
                BigDecimal totalAmount = new BigDecimal(stagePlan.getPrincipal()).add(interest);
                repayStagePlan.setRepaidTotalAmt(totalAmount);
                repayStagePlan.setRepaidInterest(interest);
                repayStagePlan.setStageRepayAmount(totalAmount.intValue());
                repayStagePlan.setStageRepayInterest(interest.intValue());
            } else {
                repayStagePlan.setRepaidTotalAmt(new BigDecimal(stagePlan.getPrincipal()));
                repayStagePlan.setRepaidInterest(BigDecimal.ZERO);
                repayStagePlan.setStageRepayAmount(stagePlan.getPrincipal());
                repayStagePlan.setStageRepayInterest(0);
            }
            repayStagePlanList.add(repayStagePlan);
        }
        return repayStagePlanList;
    }

    private BigDecimal getMoney(String money) {
        if (StringUtils.isBlank(money)) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(money);
    }
}
