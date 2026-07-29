package cn.caijiajia.fundcore.service.standard.repay.bank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.FundStandardRepaySuccessPersonalizedServiceFactory;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum.PAY_OFF;
import static java.util.stream.Collectors.toList;


/**
 * 南京银行提前结清
 */
@Service
public class NJBankEarlySettleRepaySuccessServiceImpl {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private FundStandardRepaySuccessPersonalizedServiceFactory personalizedServiceFactory;

    private Logger logger = LoggerFactory.getLogger(NJBankEarlySettleRepaySuccessServiceImpl.class);

    public void updateSettleRepay(RepayTransBo repayTransBo, String stageOrderNo, Date hbRepayTime, Date fundRepayTime, StagePlanStatusEnum stagePlanStatusEnum) {

        List<StagePlan> plans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        List<StagePlan> toHandlePlans = plans.stream()
                .filter(plan -> StagePlanStatusEnum.LENDING.name().equals(plan.getFundStatus()))
                .sorted(Comparator.comparing(StagePlan::getStageNo, Comparator.reverseOrder()))
                .collect(toList());

        List<StagePlan> plansToUpdate = Lists.newArrayList();
        logger.info("update njbank settle origin plans is {}, bizSerial {}", JSON.toJSONString(toHandlePlans), repayTransBo.getBizSerial());
        for (StagePlan plan : toHandlePlans) {
            // 本金、利息、罚息、总金额  以资方实际入账金额 + 历史累计
            StagePlan updatePlan = new StagePlan();
            updatePlan.setId(plan.getId());
            updatePlan.setStageNo(plan.getStageNo());
            updatePlan.setFundStatus(PAY_OFF.name());
            updatePlan.setFundRepaidTime(fundRepayTime);

            // 设置应还金额成份
            updatePlan.setExtraParam(personalizedServiceFactory
                    .assembleExtraParam(repayTransBo.getBizSerial(), plan,
                            null, new BigDecimal("0"),
                            stagePlanStatusEnum, repayTransBo));


            // 根据应还，更新还款计划
            RepayPlanStoreResult.RepayPlan repayComponent = JSON.parseObject(updatePlan.getExtraParam(), RepayPlanStoreResult.RepayPlan.class);
            List<BankStagePlanBo.BalanceItem> balanceItemList = repayComponent.getComponents();
            balanceItemList.stream().forEach(balanceItem -> {
                if (ComponentsEnum.PRINCIPAL.name().equals(balanceItem.getType())) {
                    updatePlan.setPrincipal(balanceItem.getAmount());
                }
                if (ComponentsEnum.FEE.name().equals(balanceItem.getType())) {
                    updatePlan.setInterest(balanceItem.getAmount());
                }
                if (ComponentsEnum.INTEREST.name().equals(balanceItem.getType())) {
                    updatePlan.setDamageFee(balanceItem.getAmount());
                }
                if (ComponentsEnum.AMOUNT.name().equals(balanceItem.getType())) {
                    updatePlan.setTotalAmount(balanceItem.getAmount());
                    updatePlan.setActualAmount(balanceItem.getAmount());
                }
            });

            updatePlan.setFundRepaidTime(fundRepayTime);
            plansToUpdate.add(updatePlan);
        }

        logger.info("update njbank settle plans is {}, bizSerial {}", JSON.toJSONString(plansToUpdate), repayTransBo.getBizSerial());
        plansToUpdate.forEach(v -> stagePlanService.updateStagePlanSelective(v));
    }


}
