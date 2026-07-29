package cn.caijiajia.channelcore.difference.aqy.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.aqy.constants.loan.LoanStatusEnum;
import cn.caijiajia.channelcore.difference.aqy.entity.notify.AqyLoanStatusNotify;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.RepayInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanItemVo;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * @author wuxiaoxing
 * @date 2022/11/8 10:07
 */
@Slf4j
@Service
public class AqyRepayPlanService {

    @Autowired
    private IRepayPlanService repayPlanService;


    public void convertLoanExceedNotify(LendOrder lendOrder) {
        AqyLoanStatusNotify loanStatusNotify = AqyLoanStatusNotify.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(lendOrder.getSerial())
                .orderStatus(LoanStatusEnum.EXCEED.name())
                .build();
//        aqyNotifyService.notify("lendOrderNotify", loanStatusNotify, null, ActiveCode.LOAN_STATUS_NOTIFY.getCode());
    }

    public void convertLoanStatusNotify(LendOrder lendOrder) {
        AqyLoanStatusNotify loanStatusNotify = AqyLoanStatusNotify.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(lendOrder.getSerial())
                .orderStatus(LoanStatusEnum.PAY_OFF.name())
                .build();
//        aqyNotifyService.notify("lendOrderNotify", loanStatusNotify, null, ActiveCode.LOAN_STATUS_NOTIFY.getCode());
    }


    public RepayInfo buildRepayInfo(RepayApplyResultResp repayApplyResultResp, OrderInfoResp orderInfoResp) {
        if (Objects.isNull(repayApplyResultResp)) {
            return null;
        }
        List<StagePlanVo> stagePlanVoList = repayApplyResultResp.getRepayDetailList().stream()
                .filter(e -> e.getOrderNo().equals(orderInfoResp.getOrderNo())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(stagePlanVoList)) {
            return null;
        }
        List<RepayInfo.RepayDetail> repayDetailList = Lists.newArrayList();
        Map<String, OrderPlanResp> orderPlanRespMap = Maps.newHashMap();
        orderInfoResp.getPlans().forEach(e -> orderPlanRespMap.put(e.getStagePlanNo(), e));
        Map<String, StagePlanItemVo> stagePlanItemVoMap = Maps.newHashMap();
        repayApplyResultResp.getStagePlanItemList().forEach(e -> stagePlanItemVoMap.put(e.getStagePlanNo(), e));
        int repayAmount = 0;
        int successAmount = 0;
        for (StagePlanVo e : stagePlanVoList) {
            repayAmount += stagePlanItemVoMap.get(e.getStagePlanNo()).getAmount();
            successAmount += e.getRepayAmount();
            RepayInfo.RepayDetail repayDetail = RepayInfo.RepayDetail.builder()
                    .stageNo(orderPlanRespMap.get(e.getStagePlanNo()).getStageNo())
                    .repayAmount(stagePlanItemVoMap.get(e.getStagePlanNo()).getAmount())
                    .principal(e.getPrinciple())
                    .fee(e.getFee())
                    .lateFee(e.getLateFee())
                    .interest(e.getInterest())
                    .warrantyFee(e.getWarrantyFee())
                    .earlySettleFee(e.getEarlySettleFee())
                    .build();
            repayDetailList.add(repayDetail);
        }
        return RepayInfo.builder()
                .repayAmount(repayAmount)
                .repayStatus(repayAmount > successAmount ? RepayStatus.PART_SUCCESS.name() : RepayStatus.SUCCESS.name())
                .successAmount(successAmount)
                .failureAmount(repayAmount - successAmount)
                .repayDetailList(repayDetailList)
                .build();
    }

    public Integer convertRepayType(RepayOrder repayOrder, OrderInfoResp orderInfoResp) {
        OrderPlanResp orderPlanResp = orderInfoResp.getPlans().stream()
                .sorted(Comparator.comparing(OrderPlanResp::getStagePlanNo).reversed())
                .collect(Collectors.toList()).get(0);
        if (repayOrder.getStages().contains(orderPlanResp.getStageNo().toString())
                && orderPlanResp.getRepaymentDate().after(repayOrder.getCreatedAt())) {
            return 2;
        }
        return 1;
    }
}
