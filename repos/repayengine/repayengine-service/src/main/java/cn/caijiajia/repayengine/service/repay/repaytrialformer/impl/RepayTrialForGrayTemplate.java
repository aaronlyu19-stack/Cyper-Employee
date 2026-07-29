package cn.caijiajia.repayengine.service.repay.repaytrialformer.impl;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 不进灰度试算直接封装返回结果
 */

@Slf4j
@Service
@Deprecated
public class RepayTrialForGrayTemplate extends RepayTrialTemplate {

    @Override
    public RepayTrialResp doRepayTrial(RepayTrialContext repayTrialContext) {
        RepayTrialBo repayTrialBo = repayTrialContext.getBo();
        List<StageOrderWrapper> stageOrderWrapperList = repayTrialBo.getStageOrderWrapperList();
        return buildRepayTrialResp(stageOrderWrapperList, repayTrialBo);
    }


    private RepayTrialResp buildRepayTrialResp(List<StageOrderWrapper> stageOrderWrapperList, RepayTrialBo repayTrialBo){
        RepayTrialResp resp = new RepayTrialResp();

        List<RepayTrialResp.OrderRepayTrial> orderRepayTrialList = Lists.newArrayList();
        List<RepayTrialResp.StageRepayTrial> planRepayTrialList = Lists.newArrayList();

        stageOrderWrapperList.forEach(stageOrderWrapper -> {

            RepayTrialResp.OrderRepayTrial orderRepayTrial = RepayTrialResp.OrderRepayTrial.builder()
                    .totalStage(stageOrderWrapper.getTotalStage())
                    .orderExceedStatus(stageOrderWrapper.getOrderExceedStatus())
                    .earlySettle(stageOrderWrapper.getIsEarlySettle())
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
                        .planRepayAmount(stagePlan.getLeftAmount())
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

        resp.setUid(repayTrialBo.getUid());
        resp.setBizSerial(repayTrialBo.getBizSerial());
        resp.setPlanRepayTrialList(planRepayTrialList);
        resp.setOrderRepayTrialList(orderRepayTrialList);

        Integer repayAmount = planRepayTrialList.stream().mapToInt(RepayTrialResp.StageRepayTrial :: getPlanRepayAmount).sum();
        resp.setRepayAmount(repayAmount);
        resp.setTotalAmount(repayAmount);

        refreshResp(resp, planRepayTrialList);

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
