package cn.caijiajia.channelcore.difference.tckj.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tckj.constants.http.LoanStatusEnum;
import cn.caijiajia.channelcore.difference.tckj.entity.vo.TckjRepayPlan;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.loan.LoanStatusNotify;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayPlanNotify;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.ExceedStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/8 10:07
 */
@Slf4j
@Service
public class TckjRepayPlanService {
    @Autowired
    private ConfigsUtil configsUtil;

    @Resource
    private IRepayPlanService repayPlanService;

    @Resource
    private CommonService commonService;

    public void convertRepayPlanAndNotify(LendOrder lendOrder, OrderInfoResp orderInfoResp){
        if(Objects.isNull(orderInfoResp)){
            orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
        }
        List<TckjRepayPlan> tckjRepayPlanList = Lists.newArrayList();
        Integer totalServiceFee = 0;
        Integer penalty = 0;
        Integer totalOverdue = 0;
        Integer totalAmount = 0;
        Integer totalPrincipal = 0;
        Integer totalInterest = 0;
        TckjRepayPlanNotify tckjRepayPlanResponse = new TckjRepayPlanNotify();
        for (OrderPlanResp planResponse : orderInfoResp.getPlans()) {
            TckjRepayPlan tckjRepayPlan = TckjRepayPlan.builder().build();
            Integer serviceFee = 0;
            Integer overdue = 0;
            tckjRepayPlan.setStatus(coverStatus(planResponse, orderInfoResp.getExceedStatus()));
            if (StagePlanStatus.PAY_OFF.name().equals(planResponse.getLendStatus())) {
                //实还
                tckjRepayPlan.setAmount(planResponse.getAmount() - planResponse.getLeftAmount());
                tckjRepayPlan.setPrincipal(planResponse.getPrincipal() - planResponse.getLeftPrincipal());
                tckjRepayPlan.setInterest(planResponse.getFee() - planResponse.getLeftFee());
                serviceFee = 0 < planResponse.getWarrantyFee() ?
                        planResponse.getWarrantyFee() - planResponse.getLeftWarrantyFee() : 0;
                overdue = 0 < planResponse.getInterest() ?
                        planResponse.getInterest() - planResponse.getLeftInterest() : 0;
            } else {
                //应还
                tckjRepayPlan.setAmount(planResponse.getLeftAmount());
                tckjRepayPlan.setPrincipal(planResponse.getLeftPrincipal());
                tckjRepayPlan.setInterest(planResponse.getLeftFee());
                serviceFee = planResponse.getLeftWarrantyFee();
                overdue = planResponse.getLeftInterest();
            }
            tckjRepayPlan.setPaidAmount(planResponse.getAmount() - planResponse.getLeftAmount());
            // 逾期费（罚息）
            tckjRepayPlan.setOverdue(overdue);
            JSONObject overdueFeeDetail = new JSONObject();
            overdueFeeDetail.put("罚息", overdue);
            tckjRepayPlan.setOverdueFeeName("罚息");
            tckjRepayPlan.setOverdueFeeDetail(overdueFeeDetail);
            // 服务费（担保费）
            tckjRepayPlan.setServiceFee(serviceFee);
            JSONObject serviceFeeDetail = new JSONObject();
            serviceFeeDetail.put("担保费", serviceFee);
            tckjRepayPlan.setServiceFeeName("担保费");
            tckjRepayPlan.setServiceFeeDetail(serviceFeeDetail);

            tckjRepayPlan.setRepayDate(planResponse.getRepaymentDate().getTime());
            tckjRepayPlan.setPeriodNo(planResponse.getStageNo());

            tckjRepayPlan.setFinishTime(Objects.nonNull(planResponse.getRepaidAt()) ? planResponse.getRepaidAt().getTime() : null);
            tckjRepayPlan.setCanRepayTime(lendOrder.getUpdatedAt().getTime());
            tckjRepayPlan.setPayType(coverPayType(planResponse.getDeductType()));

            totalServiceFee += planResponse.getLeftWarrantyFee();
            totalOverdue += planResponse.getLeftInterest();
            penalty += planResponse.getLeftPrepaymentFee();
            totalAmount += planResponse.getLeftAmount();
            totalPrincipal += planResponse.getLeftPrincipal();
            totalInterest += planResponse.getLeftFee();

            tckjRepayPlanList.add(tckjRepayPlan);
        }

        tckjRepayPlanResponse.setTotalServiceFeeName("担保费");
        JSONObject totalServiceFeeDetail = new JSONObject();
        totalServiceFeeDetail.put("担保费", totalServiceFee);
        tckjRepayPlanResponse.setTotalServiceFeeDetail(totalServiceFeeDetail);

        tckjRepayPlanResponse.setTotalOverdueFeeName("罚息");
        JSONObject totalOverdueFeeDetail = new JSONObject();
        totalOverdueFeeDetail.put("罚息", totalOverdue);
        tckjRepayPlanResponse.setTotalOverdueFeeDetail(totalOverdueFeeDetail);

        tckjRepayPlanResponse.setCanAdvance(configsUtil.getChannelParam(lendOrder.getChannel()).getInteger("canPrepay"));
        tckjRepayPlanResponse.setRepayPlanList(tckjRepayPlanList);
        tckjRepayPlanResponse.setOrderId(Long.valueOf(lendOrder.getSerial()));

        tckjRepayPlanResponse.setTotalOverdue(totalOverdue);
        tckjRepayPlanResponse.setTotalServiceFee(totalServiceFee);
        tckjRepayPlanResponse.setPenalty(penalty);
        tckjRepayPlanResponse.setTotalAmount(totalAmount);
        tckjRepayPlanResponse.setTotalPrincipal(totalPrincipal);
        tckjRepayPlanResponse.setTotalInterest(totalInterest);



        commonService.egressPostForm(lendOrder.getChannel(), "repayPlanNotify", tckjRepayPlanResponse, null,null);
    }

    private Integer coverStatus(OrderPlanResp planResp, String orderExceedStatus) {
        // 已结清
        if (StagePlanStatus.PAY_OFF.name().equals(planResp.getLendStatus())) {
            return 3;
        }
        // 逾期
        if (!ExceedStatus.M0.name().equalsIgnoreCase(planResp.getExceedStatus())) {
            if (StringUtils.isNotBlank(orderExceedStatus) && orderExceedStatus.equals(planResp.getExceedStatus())) {
                return 2;
            }
            return 4;
        }
        // 当天到期
        if (DateUtil.currentDate().equals(DateUtil.formatDefault(planResp.getRepaymentDate(), null))) {
            return 0;
        }
        // 未到期
        return 1;
    }

    private Integer coverPayType(String payType) {
        if (StringUtils.isBlank(payType)) {
            return null;
        }
        DeductTypeEnum deductTypeEnum = DeductTypeEnum.valueOf(payType);
        switch (deductTypeEnum) {
            case MANUAL_REPAY:
                return 1;
            case AUTO_DEDUCT:
                return 2;
            default:
                return null;
        }
    }

    public void convertLoanStatusNotify(LendOrder lendOrder) {
        LoanStatusNotify loanStatusNotify = LoanStatusNotify.builder()
                .orderId(Long.valueOf(lendOrder.getSerial()))
                .status(LoanStatusEnum.PAY_OFF.getCode())
                .desc(lendOrder.getMessage())
                .updateTime(lendOrder.getUpdatedAt().getTime())
                .build();
        commonService.egressPostForm(lendOrder.getChannel(), "loanStatusNotify", loanStatusNotify, null,null);
    }

    public void convertLoanExceedNotify(LendOrder lendOrder) {
        LoanStatusNotify loanStatusNotify = LoanStatusNotify.builder()
                .orderId(Long.valueOf(lendOrder.getSerial()))
                .status(LoanStatusEnum.EXCEED.getCode())
                .desc(lendOrder.getMessage())
                .updateTime(lendOrder.getUpdatedAt().getTime())
                .build();
        commonService.egressPostForm(lendOrder.getChannel(), "loanStatusNotify", loanStatusNotify, null,null);
    }

    public void convertLoanCloseNotify(LendOrder lendOrder) {
        LoanStatusNotify loanStatusNotify = LoanStatusNotify.builder()
                .orderId(Long.valueOf(lendOrder.getSerial()))
                .status(LoanStatusEnum.CLOSE.getCode())
                .desc(lendOrder.getMessage())
                .updateTime(lendOrder.getUpdatedAt().getTime())
                .build();
        commonService.egressPostForm(lendOrder.getChannel(), "loanStatusNotify", loanStatusNotify, null,null);
    }


}
