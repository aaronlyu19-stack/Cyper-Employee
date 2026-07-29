package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;


/**
 * Created by huangshimin on 2019-11-20.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZJRCBANK, supportBanks = {BankEnum.XIANBANK})
public class ZjrcBankRepaySuccessService extends RepayLogService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private FundStandardRepaySuccessServiceImpl fundStandardRepaySuccessService;


    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        boolean matchBank = Objects.equals(repayTransBo.getBank(), BankEnum.ZJRCBANK.name()) || Objects.equals(repayTransBo.getBank(), BankEnum.XIANBANK.name());
        if (matchBank && Objects.equals(repayTransBo.getTransType(), TransType.REPAY.name())) {
            // 紫金&& 西安银行 主动还款使用标准还款流程，走标准还款成功更新流程；
            fundStandardRepaySuccessService.updateStagePlanFundStatus(result, repayTransBo);
            return;
        }
        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        List<Integer> planNos;
        List<StagePlan> stagePlans;
        if (repayTransBo.getSettle() != null && repayTransBo.getSettle()) {
            //防止上下文里的期次有的已经发生了还款，导致实扣金额不正确，重新获取资方状态是lending的订单
            List<StagePlan> plans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
            stagePlans = plans.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus()))
                    .collect(Collectors.toList());
            planNos = Lists.transform(stagePlans, StagePlan::getStageNo);
        } else {
            planNos = repayTransBo.getStageNoList();
            stagePlans = stagePlanService.getStagePlans(orderNo, planNos);
        }
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
        BigDecimal interest = repayTransBo.getRepayTrialResp().getInterest();
        stagePlans.forEach(plan -> {
            StagePlan updatePlan = new StagePlan();
            if (plan.getStageNo().equals(Collections.min(planNos))) {
                updatePlan.setId(plan.getId());
                updatePlan.setActualAmount(plan.getPrincipal() + interest.intValue());
            } else {
                updatePlan.setId(plan.getId());
                updatePlan.setActualAmount(plan.getPrincipal());
            }
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setFundRepaidTime(repayTime);
            Optional.ofNullable(repayTransBo.getIsMargin()).ifPresent(flag -> updatePlan.setIsMargin(flag));
            stagePlanService.updateStagePlanSelective(updatePlan);
        });

        RepayResult repayResult = repayTransBo.getRepayResult();

        if (repayResult != null && repayResult.getStatus() == StatusEnum.SUCCESS) {
            TransLog updateLog = new TransLog();
            Optional.ofNullable(repayTransBo.getRepayTrialResp().getTrialAmount()).ifPresent(amt -> updateLog.setAmount(amt.intValue()));
            transLogService.updateTransLogByBizSerial(updateLog,repayTransBo.getBizSerial());
        }

        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }

//        int totalPrincipal = stagePlans.stream().mapToInt(StagePlan::getPrincipal).sum();
//        CreditAvailableLimitBo creditAvailableLimitBo = new CreditAvailableLimitBo();
//        creditAvailableLimitBo.setUid(repayTransBo.getUid());
//        creditAvailableLimitBo.setCreditOperateType(CreditOperateType.CREDIT_RECOVERY);
//        creditAvailableLimitBo.setAmount(new BigDecimal(String.valueOf(totalPrincipal)));
//        log.info("bank:{},发送可用额度变更事件：{}",repayTransBo.getBank(), JSONObject.toJSONString(creditAvailableLimitBo));
//        applicationContext.publishEvent(new CreditAvailableLimitEvent<>(repayTransBo.getBank(),creditAvailableLimitBo));
    }

    @Override
    public String getBank() {
        return BankEnum.ZJRCBANK.toString();
    }

}
