package cn.caijiajia.channelcore.openapi.service.msxj;

import cn.caijiajia.channelcore.config.service.handle.item.RepayPlanFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjRepayAccountResponse;
import cn.caijiajia.channelcore.openapi.filedhandle.msxj.MsxjRepayPlanFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 混款入账
 *
 * @author wuxiaoxing
 * @date 2024/6/13 15:28
 */
@Service
public class MsxjRepayAccountService {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Autowired
    private ILendBasicService lendBasicService;

    @Autowired
    private ICardBasicService cardBasicService;

    @Autowired
    private MsxjRepayPlanFieldHandleServiceImpl msxjRepayPlanFieldHandleService;

    /**
     * 处理还款账户信息的响应。
     *
     * @param repayQueryResponse 查询还款信息的响应对象。
     * @param repayType          还款类型。
     * @param cardNo             银行卡号。
     * @param cardType           银行卡类型。
     * @return 还款账户信息的响应对象。
     */
    public MsxjRepayAccountResponse repayAccount(RepayQueryResponse repayQueryResponse, String repayType, String cardNo, String cardType) {

        // 根据用户ID查询用户申请信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(repayQueryResponse.getUserId(), SystemConstant.MSXJ_ROUTENAME);
        // 根据第三方订单号查询借贷订单信息
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(repayQueryResponse.getThirdOrderNo(), SystemConstant.MSXJ_ROUTENAME);

        // 根据还款方式转换为系统的还款模式代码
        String repayMode;
        switch (repayQueryResponse.getRepayWay()) {
            case AUTO_DEDUCT:
                repayMode = "002";
                break;
            case MANUAL_DEDUCT:
            case AO_OFFLINE:
                repayMode = "005";
                break;
            case MANUAL_REPAY:
                repayMode = "001";
                break;
            default:
                repayMode = "999";
                break;
        }

        // 筛选出还款详情中包含的期数列表
        List<Integer> stageNoList = repayQueryResponse.getRepayDetailList().stream().map(RepayQueryResponse.RepayDetail::getStage).collect(Collectors.toList());
        // 根据期数筛选出相应的还款计划
        List<OrderPlanResp> repayePlans = repayQueryResponse.getOrderInfoResp().getPlans().stream()
                .filter(plan -> stageNoList.contains(plan.getStageNo())).collect(Collectors.toList());

        // 判断是否有逾期还款
        int isOverduePay = 0;
        for (OrderPlanResp orderPlanResp : repayePlans) {
            if (!"M0".equals(orderPlanResp.getExceedStatus())) {
                isOverduePay = 1;
                break;
            }
        }

        // 筛选出未结清的还款计划
        List<OrderPlanResp> unPayOffList = repayQueryResponse.getOrderInfoResp().getPlans().stream()
                .filter(orderPlanResp -> !StageOrderStatus.PAY_OFF.name().equals(orderPlanResp.getLendStatus()))
                .collect(Collectors.toList());

        // 初始化还款贷款列表和还款期数列表
        List<MsxjRepayAccountResponse.RepayLoan> repayLoanList = Lists.newArrayList();
        List<MsxjRepayAccountResponse.RepayTerm> repayTermList = Lists.newArrayList();
        // 遍历还款详情，构建每期的还款期数信息
        for (RepayQueryResponse.RepayDetail repayDetail : repayQueryResponse.getRepayDetailList()) {
            // 根据期数获取对应的还款计划
            OrderPlanResp currentPlan = repayQueryResponse.getOrderInfoResp().getPlans().stream()
                    .filter(orderPlanResp -> Objects.equals(repayDetail.getStage(), orderPlanResp.getStageNo()))
                    .findFirst()
                    .orElse(new OrderPlanResp());

            // 构建每期的还款期数详情对象
            MsxjRepayAccountResponse.RepayTerm repayTerm = MsxjRepayAccountResponse.RepayTerm.builder()
                    .term(repayDetail.getStage())
                    .repayTermAmt(repayDetail.getRepayAmount())
                    .repayTermCapital(repayDetail.getPrinciple())
                    .repayTermInterest(repayDetail.getFee())
                    .repayTermServiceFee(0)
                    .repayTermCashFee(0)
                    .repayTermSettleFee(repayDetail.getEarlySettleFee())
                    .repayTermInsuranceFee(repayDetail.getWarrantyFee())
                    .repayTermPenaltyInt(repayDetail.getInterest())
                    .repayTermOtherFee(repayDetail.getLateFee())
                    .isFullRepay(Objects.equals(currentPlan.getAmount(), repayDetail.getRepayAmount()) ? 1 : 0)
                    .clearFlag(StagePlanStatus.PAY_OFF.name().equals(currentPlan.getLendStatus()) ? 1 : 0)
                    .overdueFlag("M0".equals(currentPlan.getExceedStatus()) ? 0 : 1)
                    .build();
            repayTermList.add(repayTerm);
        }

        // 构建每期的还款计划详情
        List<MsxjRepayAccountResponse.RepaymentPlan> repayPlan = repayQueryResponse.getOrderInfoResp().getPlans().stream()
                .map(orderPlanResp -> {
                    RepayPlanFieldHandleVo repayPlanFieldHandleVo = new RepayPlanFieldHandleVo();
                    repayPlanFieldHandleVo.setStatus(orderPlanResp.getLendStatus());
                    repayPlanFieldHandleVo.setExceedStatus(orderPlanResp.getExceedStatus());
                    repayPlanFieldHandleVo.setPaidAmount(orderPlanResp.getPaidAmount());
                    return MsxjRepayAccountResponse.RepaymentPlan.builder()
                            .status(msxjRepayPlanFieldHandleService.convertPlanStatus(repayPlanFieldHandleVo))
                            .remainTotalAmt(orderPlanResp.getLeftAmount())
                            .remainCapital(orderPlanResp.getLeftPrincipal())
                            .remainInterest(orderPlanResp.getLeftFee())
                            .remainServiceFee(0)
                            .remainCashFee(0)
                            .remainInsuranceFee(orderPlanResp.getLeftWarrantyFee())
                            .remainOtherFee(orderPlanResp.getLeftLateFee())
                            .remainPenaltyInt(orderPlanResp.getLeftInterest())
                            .settleFee(orderPlanResp.getPrepaymentFee())
                            .repayPenaltyInt(orderPlanResp.getInterest())
                            .remainSettleFee(orderPlanResp.getLeftPrepaymentFee())
                            .term(orderPlanResp.getStageNo())
                            .startDate(DateUtil.formatDate(orderPlanResp.getStartDate(), DateUtil.NYR))
                            .endDate(DateUtil.formatDate(orderPlanResp.getRepaymentDate(), DateUtil.NYR))
                            .payDate(DateUtil.formatDate(orderPlanResp.getRepaymentDate(), DateUtil.NYR))
                            .termTotalAmt(orderPlanResp.getAmount())
                            .termCapital(orderPlanResp.getPrincipal())
                            .termInterest(orderPlanResp.getFee())
                            .termServiceFee(0)
                            .termCashFee(0)
                            .termInsuranceFee(orderPlanResp.getWarrantyFee())
                            .termOtherFee(orderPlanResp.getLateFee())
                            .dpd(orderPlanResp.getOverDueDays())
                            .clearDate(Objects.nonNull(orderPlanResp.getRepaidAt()) ? DateUtil.formatDate(orderPlanResp.getRepaidAt(), DateUtil.NYR) : null)
                            .stmtDate(DateUtil.formatDate(orderPlanResp.getRepaymentDate(), DateUtil.NYR))
                            .graceDate(DateUtil.formatDate(orderPlanResp.getRepaymentDate(), DateUtil.NYR))
                            .build();
                }).collect(Collectors.toList());


        MsxjRepayAccountResponse.RepayLoan repayLoan = MsxjRepayAccountResponse.RepayLoan.builder()
                .loanNo(lendOrder.getSerial())
                .partnerLoanNo(lendOrder.getSerial())
                .repayAmt(repayQueryResponse.getSuccessAmount())
                .loanClearFlag(CollectionUtils.isNotEmpty(unPayOffList) ? 0 : 1)
                .loanCurrTerm(stageNoList.stream().max(Comparator.comparing(Function.identity())).orElse(null))
                .repayTermList(repayTermList)
                .repayPlan(repayPlan)
                .build();

        repayLoanList.add(repayLoan);

        MsxjRepayAccountResponse repayAccountResponse = MsxjRepayAccountResponse.builder()
                .loanNo(repayQueryResponse.getThirdOrderNo())
                .repayMode(repayMode)
                .partnerApplyNo(userApply.getSerial())
                .repayTotalCapital(repayQueryResponse.getPrincipal())
                .repayTotalOtherFee(repayQueryResponse.getLateFee())
                .repayType(repayType)
                .repayNo(repayQueryResponse.getRepaymentId())
                .repayTotalInterest(repayQueryResponse.getFee())
                .entryTimestamp(String.valueOf(repayQueryResponse.getResultTime()))
                .repayTotalSettleFee(repayQueryResponse.getPrepaymentFee())
                .isOverduePay(isOverduePay)
                .repayTotalInsuranceFee(repayQueryResponse.getWarrantyFee())
                .partnerRepayNo(repayQueryResponse.getInnerSerial())
                .repayTotalServiceFee(0)
                .repayTotalPenaltyInt(repayQueryResponse.getInterest())
                .repayTime(DateUtil.convert2Str(new Date(repayQueryResponse.getCreateTime()), DateUtil.STANDARD_DATE_TIME_FORMAT))
                .cardType(cardType)
                .repayMoneyAmt(repayQueryResponse.getSuccessAmount())
                .repayLoanList(repayLoanList)
                .applyNo(userApply.getSerial())
                .uniqueId(userApply.getCuid())
                .repayTotalCashFee(0)
                .deductTotalAmt(0)
                .build();


        if (StringUtils.isNotBlank(cardNo) && "001".equals(cardType)) {
            repayAccountResponse.setCardNo(cardNo);
            BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(lendOrder.getCuid(), lendOrder.getChannel(), cardNo);
            if (Objects.nonNull(bindCard)) {
                repayAccountResponse.setBankName(bindCard.getBankName());
                repayAccountResponse.setBankCode(bindCard.getBankCode());
            }
        }
        return repayAccountResponse;
    }
}
