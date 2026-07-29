package cn.caijiajia.channelcore.service.common.repay.impl;

import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.repay.*;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayTrialService;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RepayTrialPayOffServiceImpl implements IRepayTrialService {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private RepayengineFeignClient repayFeignClient;

    @Override
    public RepayModeEnum repayMode() {
        return RepayModeEnum.PAYOFF;
    }

    //提前还款试算
    @Override
    public RepayTrialTotalResp repayTrial(RepayTrialReq repayTrialReq) {
        List<Integer> stages = repayTrialReq.getStages();
        if (stages.size() == 0) {
            throw new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(), ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg());
        }

        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().serial(repayTrialReq.getThirdOrderNo()).channel(repayTrialReq.getChannel()).build());
        List<OrderPlanResp> orderPlanList = orderInfoResp.getPlans();

        int repayTrailStageSize = stages.size();
        Optional<OrderPlanResp> exceedPlanOption = orderPlanList
                .stream()
                .filter(plan -> ObjectUtils.notEqual("PAY_OFF", plan.getLendStatus())
                        && ObjectUtils.notEqual("M0", plan.getExceedStatus()))
                .findAny();
        if (exceedPlanOption.isPresent()) {
            throw new ServiceException(ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getCode(), ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getMsg());
        }

        List<OrderPlanResp> expectRepayTrailPlans = orderPlanList
                .stream()
                .filter(plan -> ObjectUtils.notEqual("PAY_OFF", plan.getLendStatus()))
                .sorted((o1, o2) -> o1.getStageNo().compareTo(o2.getStageNo()))
                .limit(repayTrailStageSize)
                .collect(Collectors.toList());

        List<String> expectRepayTrailSizeStageNos = expectRepayTrailPlans
                .stream()
                .map(plan -> plan.getStageNo() + "")
                .collect(Collectors.toList());

        List<String> repayTrailSizeStageNos = stages.stream()
                .sorted(Integer::compareTo)
                .map(String::valueOf)
                .collect(Collectors.toList());

        if (ObjectUtils.notEqual(String.join("", repayTrailSizeStageNos), String.join("", expectRepayTrailSizeStageNos))) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getCode(), ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getMsg());
        }

        cn.caijiajia.repayengine.common.req.RepayTrialReq repayTrialReqRe = new cn.caijiajia.repayengine.common.req.RepayTrialReq();
        repayTrialReqRe.setUid(orderInfoResp.getUid());
        repayTrialReqRe.setBizSerial(UUID.randomUUID().toString());
        repayTrialReqRe.setRepayCategory(RepayCategory.STAGE);
        int leftAmount = expectRepayTrailPlans.stream().mapToInt(OrderPlanResp::getLeftAmount).sum();
        repayTrialReqRe.setRepayAmount(leftAmount);
        repayTrialReqRe.setStageRepayTrialList(
                expectRepayTrailPlans.stream()
                        .map(plan -> new cn.caijiajia.repayengine.common.req.RepayTrialReq.StageRepayTrial(orderInfoResp.getOrderNo(), plan.getStagePlanNo(), plan.getStageNo()))
                        .collect(Collectors.toList())
        );
        logger.info("repay_trial/v2.0.0 , {}", JSON.toJSONString(repayTrialReq));
        RepayTrialResp repayTrialResp = repayFeignClient.repayTrial(repayTrialReqRe);
        HttpReqContextLocal.get().getArguments().put("repayTrialData", repayTrialResp);
        //分别计算各项费用的总和
        RepayTrialTotalResp repayTrialTotalResp = JSON.parseObject(JSON.toJSONString(repayTrialResp), RepayTrialTotalResp.class);
        List<RepayTrialResp.StageRepayTrial> planRepayTrialList = repayTrialTotalResp.getPlanRepayTrialList();
        if (planRepayTrialList != null && planRepayTrialList.size() > 0) {
            for (RepayTrialResp.StageRepayTrial planRepayTrial : planRepayTrialList) {
                repayTrialTotalResp.setTotalPrincipal(repayTrialTotalResp.getTotalPrincipal() + formatMoney(planRepayTrial.getPrincipal()));
                repayTrialTotalResp.setTotalFee(repayTrialTotalResp.getTotalFee() + formatMoney(planRepayTrial.getFee()));
                repayTrialTotalResp.setTotalWarrantyFee(repayTrialTotalResp.getTotalWarrantyFee() + formatMoney(planRepayTrial.getWarrantyFee()));
                repayTrialTotalResp.setTotalLateFee(repayTrialTotalResp.getTotalLateFee() + formatMoney(planRepayTrial.getLateFee()));
                repayTrialTotalResp.setTotalInterest(repayTrialTotalResp.getTotalInterest() + formatMoney(planRepayTrial.getInterest()));
                repayTrialTotalResp.setTotalEarlySettleFee(repayTrialTotalResp.getTotalEarlySettleFee() + formatMoney(planRepayTrial.getEarlySettleFee()));
                repayTrialTotalResp.setTotalAmcFee(repayTrialTotalResp.getTotalAmcFee() + formatMoney(planRepayTrial.getAmcFee()));
            }
        }
        return repayTrialTotalResp;
    }


    private Integer formatMoney(Integer amount) {
        if (amount == null) {
            return 0;
        } else {
            return amount;
        }
    }
}
