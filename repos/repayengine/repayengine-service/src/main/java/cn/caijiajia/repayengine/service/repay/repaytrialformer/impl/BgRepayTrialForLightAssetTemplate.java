package cn.caijiajia.repayengine.service.repay.repaytrialformer.impl;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.configuration.Configs;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 调用bg轻资产还款试算处理类
 * 轻资产试算模拟类
 */

@Slf4j
@Service
@Deprecated
public class BgRepayTrialForLightAssetTemplate extends RepayTrialTemplate {

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private Configs configs;

    /**
     * 轻资产还款试算 bg实现
     */
    @Override
    public RepayTrialResp doRepayTrial(RepayTrialContext repayTrialContext) {
        RepayTrialBo repayTrialBo = repayTrialContext.getBo();
        List<StageOrderWrapper> stageOrderWrapperList = repayTrialBo.getStageOrderWrapperList();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {

            // 兼容轻资产逻辑，若资方不试算，则返回分期上金额加总
            Integer bankEarlySettleAmount = stageOrderWrapper.getStagePlanList().stream().mapToInt(plan -> ObjectUtils.defaultIfNull(plan.getAmount(), 0)).sum();
            stageOrderWrapper.setBankEarlySettleTotalAmount(bankEarlySettleAmount);

            // 订单资方结清所需金额
            Boolean fundcoreSupportRepayTrial = Boolean.TRUE;
            List<String> notTrialBankNameList = configs.getLightAssetNoFundcoreTrialBank();
            if(CollectionUtils.isNotEmpty(notTrialBankNameList) && notTrialBankNameList.contains(stageOrderWrapper.getBank().name())){
                fundcoreSupportRepayTrial = Boolean.FALSE;
            }
            if(BooleanUtils.isTrue(stageOrderWrapper.getIsEarlySettle()) && fundcoreSupportRepayTrial){
                Integer repayTotalAmount = bankGateWayClient.repayTrial(stageOrderWrapper);
                stageOrderWrapper.setBankEarlySettleTotalAmount(repayTotalAmount);
            }
        });

        return buildRepayTrialResp(stageOrderWrapperList, repayTrialBo);
    }

    private RepayTrialResp buildRepayTrialResp(List<StageOrderWrapper> stageOrderWrapperList, RepayTrialBo repayTrialBo){
        RepayTrialResp resp = new RepayTrialResp();

        List<RepayTrialResp.OrderRepayTrial> orderRepayTrialList = Lists.newArrayList();
        List<RepayTrialResp.StageRepayTrial> planRepayTrialList = Lists.newArrayList();

        stageOrderWrapperList.forEach(stageOrderWrapper -> {

            RepayTrialResp.OrderRepayTrial orderRepayTrial = RepayTrialResp.OrderRepayTrial.builder()
                    .stageOrderNo(stageOrderWrapper.getOrderNo())
                    .bankEarlySettleAmount(stageOrderWrapper.getBankEarlySettleTotalAmount())
                    .build();
            orderRepayTrialList.add(orderRepayTrial);

            stageOrderWrapper.getStagePlanList().forEach(stagePlan -> {
                RepayTrialResp.StageRepayTrial stageRepayTrial = RepayTrialResp.StageRepayTrial.builder()
                        .stageOrderNo(stageOrderWrapper.getOrderNo())
                        .stagePlanNo(stagePlan.getStagePlanNo())
                        .stageNo(stagePlan.getStageNo())
                        .totalAmount(stagePlan.getAmount())
                        .planRepayAmount(stagePlan.getAmount())
                        .principal(stagePlan.getLeftPrincipal())
                        .fee(stagePlan.getLeftFee())
                        .warrantyFee(stagePlan.getLeftWarrantyFee())
                        .interest(stagePlan.getLeftInterest())
                        .lateFee(stagePlan.getLeftLateFee())
                        .earlySettleFee(stagePlan.getEarlySettleFee())
                        .originPrincipal(stagePlan.getPrincipal())
                        .originFee(stagePlan.getFee())
                        .originWarrantyFee(stagePlan.getWarrantyFee())
                        .originLateFee(stagePlan.getLateFee())
                        .originInterest(stagePlan.getInterest())
                        .originEarlySettleFee(stagePlan.getEarlySettleFee())
                        .build();
                planRepayTrialList.add(stageRepayTrial);
            });
        });

        refreshResp(resp, planRepayTrialList);

        resp.setUid(repayTrialBo.getUid());
        resp.setBizSerial(repayTrialBo.getBizSerial());
        resp.setPlanRepayTrialList(planRepayTrialList);
        resp.setOrderRepayTrialList(orderRepayTrialList);
        Integer totalAmount = planRepayTrialList.stream().mapToInt(RepayTrialResp.StageRepayTrial :: getTotalAmount).sum();
        resp.setTotalAmount(totalAmount);
        AtomicReference<Integer> repayAmount = new AtomicReference<>(0);
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            Integer bankEarlySettleTotalAmount = stageOrderWrapper.getBankEarlySettleTotalAmount();
            if(bankEarlySettleTotalAmount != null && bankEarlySettleTotalAmount > 0){
                repayAmount.set(IntegerUtil.add(repayAmount.get(), stageOrderWrapper.getBankEarlySettleTotalAmount()));
            }else{
                Integer planAmount = stageOrderWrapper.getStagePlanList().stream().mapToInt(plan -> ObjectUtils.defaultIfNull(plan.getAmount(),0)).sum();
                repayAmount.set(IntegerUtil.add(repayAmount.get(), planAmount));
            }
        });
        resp.setRepayAmount(repayAmount.get());
        return resp;
    }

    private void refreshResp(RepayTrialResp resp, List<RepayTrialResp.StageRepayTrial> planRepayTrialList) {
        Integer totalPrincipal = planRepayTrialList.stream().mapToInt(item -> IntegerUtil.valueof(item.getOriginPrincipal())).sum();
        Integer totalFee = planRepayTrialList.stream().mapToInt(item -> IntegerUtil.valueof(item.getOriginFee())).sum();
        Integer totalWarrantyFee = planRepayTrialList.stream().mapToInt(item -> IntegerUtil.valueof(item.getOriginWarrantyFee())).sum();
        Integer totalInterest = planRepayTrialList.stream().mapToInt(item -> IntegerUtil.valueof(item.getOriginInterest())).sum();
        Integer totalLateFee = planRepayTrialList.stream().mapToInt(item -> IntegerUtil.valueof(item.getOriginLateFee())).sum();
        Integer totalEarlySettleFee = planRepayTrialList.stream().mapToInt(item -> IntegerUtil.valueof(item.getOriginEarlySettleFee())).sum();


        resp.setOriginTotalPrincipal(totalPrincipal);
        resp.setOriginTotalFee(totalFee);
        resp.setOriginTotalWarrantyFee(totalWarrantyFee);
        resp.setOriginTotalInterest(totalInterest);
        resp.setOriginTotalLateFee(totalLateFee);
        resp.setOriginTotalEarlySettleFee(totalEarlySettleFee);
    }
}
