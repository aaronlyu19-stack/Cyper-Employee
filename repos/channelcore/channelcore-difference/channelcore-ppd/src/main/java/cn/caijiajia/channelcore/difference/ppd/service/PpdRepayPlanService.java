package cn.caijiajia.channelcore.difference.ppd.service;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.entity.mqdto.PPdRepayPlanNotifyBo;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.enums.PlanStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.httpclient.HttpStatus;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * <pre>
 * PPD还款计划回调相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/4/12
 */
@Slf4j
@Service
public class PpdRepayPlanService {

    @Autowired
    private CreditQueryServiceImpl creditQueryServiceImpl;
    @Autowired
    private CommonService commonService;

    /**
     * 推送还款计划
     *
     * @param lendOrder
     * @param orderInfoResp
     */
    public void notifyRepayPlan(LendOrder lendOrder, OrderInfoResp orderInfoResp) {
        final String channel = lendOrder.getChannel();
        List<OrderPlanResp> orderPlans = orderInfoResp.getPlans();
        List<PPdRepayPlanNotifyBo.PlanInfo> notifyPlan = new ArrayList<>();
        for (OrderPlanResp orderPlanResp : orderPlans) {
            PPdRepayPlanNotifyBo.PlanInfo planInfo = convertDtoInfoPlan(orderPlanResp);
            notifyPlan.add(planInfo);
        }
        UserApply credit = creditQueryServiceImpl.getUserApply(lendOrder.getUid(), channel);
        PPdRepayPlanNotifyBo notify = PPdRepayPlanNotifyBo.builder()
                .orderNo(credit.getSerial())
                .loanNo(lendOrder.getSerial())
                .bankCard(lendOrder.getBankCardNo())
                .openBank(lendOrder.getBankName())
                .canPrepay(1)
                .repaymentPlan(notifyPlan)
                //阳关消金T+2,其他资方T+1
                .canPrepayTime("YGXJCFC".equals(orderInfoResp.getBank()) ? DateUtils.addDays(lendOrder.getLendDate(), 2).getTime() / 1000 : DateUtils.addDays(lendOrder.getLendDate(), 1).getTime() / 1000)
                .build();
        //单计提动账通知第三方
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, channel);
        PPdNotifOutDTO outDto = commonService.egressPost(channel, "loanCalcChangeNotify", notify, PPdNotifOutDTO.class);
        if (outDto.getCode() > HttpStatus.SC_OK) {
            log.warn("单计提动账通知返回结果非成功! code:" + outDto.getCode() + ";mgs:" + outDto.getMsg());
            throw new ServiceException(new RuntimeException(outDto.getMsg()));
        }
    }

    private PPdRepayPlanNotifyBo.PlanInfo convertDtoInfoPlan(OrderPlanResp orderPlan) {
        PPdRepayPlanNotifyBo.PlanInfo.PlanInfoBuilder planBuilder = PPdRepayPlanNotifyBo.PlanInfo.builder();
        planBuilder.periodNo(orderPlan.getStageNo());
        planBuilder.dueTime(orderPlan.getRepaymentDate().getTime() / 1000);
        planBuilder.amount(orderPlan.getAmount());
        planBuilder.principalAmount(orderPlan.getPrincipal());
        planBuilder.interestFee(orderPlan.getFee());
        /// 滞纳金 + 罚息
        planBuilder.overdueFee(orderPlan.getLateFee() + orderPlan.getInterest());
        /// 提前结清违约金 + 应还担保费
        planBuilder.otherFee(orderPlan.getPrepaymentFee() + orderPlan.getWarrantyFee());
        /// 总金额 - 未还款金额
        planBuilder.paidAmount(orderPlan.getAmount() - orderPlan.getLeftAmount());
        /// 本金 - 未还本金
        planBuilder.paidPrincipalAmount(orderPlan.getPrincipal() - orderPlan.getLeftPrincipal());
        /// 息费 - 未还手续费
        planBuilder.paidInterestFee(orderPlan.getFee() - orderPlan.getLeftFee());
        /// 滞纳金 + 罚息 - 未还滞纳金 - 未还罚息
        planBuilder.paidOverdueFee(orderPlan.getLateFee() + orderPlan.getInterest() - orderPlan.getLeftLateFee() - orderPlan.getLeftInterest());
        /// 提前结清违约金 + 应还担保费  - 未还提前结清违约金 - 未还应还担保费
        planBuilder.paidOtherFee(orderPlan.getPrepaymentFee() + orderPlan.getWarrantyFee() - orderPlan.getLeftPrepaymentFee() - orderPlan.getLeftWarrantyFee());
        /// 减免费
        planBuilder.waiverFee(0);
        planBuilder.payType(5);
        planBuilder.billStatus(PlanStatusEnum.from(orderPlan.getLendStatus(), orderPlan.getExceedStatus()));
        planBuilder.settleType(3);
        planBuilder.canRepayTime(orderPlan.getRepaymentDate().getTime() / 1000);
        planBuilder.successTime(orderPlan.getRepaidAt() != null ?
                orderPlan.getRepaidAt().getTime() / 1000 : null);
        planBuilder.remark(String.format("含本金%s元，利息&手续费%s元，担保费%s元，逾期费%s元",
                formatAmount(orderPlan.getPrincipal()), formatAmount(orderPlan.getFee()),
                formatAmount(orderPlan.getWarrantyFee()), formatAmount(orderPlan.getLateFee() + orderPlan.getInterest())));
        return planBuilder.build();
    }

    private String formatAmount(Integer intValue) {
        double doubleValue = BigDecimal.valueOf(intValue).divide(BigDecimal.valueOf(100))
                .doubleValue();
        DecimalFormat percentFormat = new DecimalFormat("0.00");
        return percentFormat.format(doubleValue);
    }
}
