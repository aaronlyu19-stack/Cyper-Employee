package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.creditpay.common.constant.OrderStatusEnum;
import cn.caijiajia.creditpay.common.req.CreditOrderQueryReq;
import cn.caijiajia.creditpay.common.resp.CreditOrderQueryResp;
import cn.caijiajia.creditpay.feignclient.CreditOrderFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constant.LoanApplyAuditStatusEnum;
import cn.caijiajia.hbloandeal.common.enums.TransType;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.form.RepaymentInfoForZaimiResp;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.translog.TransLogShiftService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.req.GetLendResultReq;
import cn.caijiajia.lendengine.common.resp.GetLendResultResp;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.GetStageOrdersReq;
import cn.caijiajia.loan.common.req.order.GetStageOrdersResp;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.domain.TransLog;
import cn.caijiajia.loanproduct.domain.TransLogExample;
import cn.caijiajia.loanproduct.mapper.TransLogMapper;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.realrisk.common.req.QueryLoanAuditDto;
import cn.caijiajia.realrisk.common.resp.QueryLoanAuditResp;
import cn.caijiajia.realrisk.feignclient.LoanAuditFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ZaimiRepaymentService - 再米还款信息
 *
 * @author: huang_jiangling
 * @date: 2020/1/3
 **/
@Slf4j
@Service
public class ZaimiRepaymentService {

    private static final DecimalFormat df = new DecimalFormat("0.00");


    @Autowired
    private LoanFeignClientProxy loanStageOrderDelegator;

    @Autowired
    private CreditOrderFeignClient creditOrderFeignClient;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private TransLogShiftService transLogShiftService;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private LoanAuditFeignClient loanAuditFeignClient;

    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerFeignClient;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private ThirdPayService thirdPayService;

    @Autowired
    private LendRepayService lendRepayService;

    @Autowired
    private Configs configs;

    @Resource
    private CustomerSdkSupportService customerSdk;


    /**
     * 判断是否是新商城的数据；
     * /creditpay/creditOrder/query 接口查询不到数据时，表明是老商城的库存数据
     * 反则反之，为新商城的数据；
     */
    public boolean zaimiNewFlag(String orderNo) {
        // 开关判断；
        if (configs.getZaimiRepaymentSwitch() != 1) {
            return false;
        }
        // 去creditpay 查看是否为新商城订单数据；
        try {
            return StringUtils.isNotBlank(orderNo) && requestCreditPay(orderNo) != null;
        } catch (Exception e) {
            log.debug("调用接口（）报错：{/creditpay/creditOrder/query}", e);
        }
        return false;
    }

    /**
     * 获取再米借款详情数据；
     */
    public RepaymentInfoForZaimiResp getRepaymentInfo(String orderId) {
        return obtainResp(orderId);
    }

    private RepaymentInfoForZaimiResp obtainResp(String orderId) {
        // 接口（/orders）的orderNo参数可以传orderId；
        OrderInfo orderInfo = requestOrders(orderId);
        String orderNo = orderInfo.getOrderNo();
        List<RepaymentInfoForZaimiResp.StagePlan> stagePlans = orderInfo2StagePlanList(orderInfo);

        CreditOrderQueryResp creditOrderQueryResp = requestCreditPay(orderInfo.getOrderNo());
        InfoTemp infoTemp = obtainInfoList(orderInfo, creditOrderQueryResp);

        OrderTemp orderTemp = obtainOrderTemp(orderNo);
        List<String> availableThirdPay;
        if (thirdPayService.graySupportWeChatPay(orderInfo.getBank())) {
            availableThirdPay = lendRepayService.getPayChannels(orderInfo.getUid(), orderInfo.getOrderNo(), orderInfo.getBank());
        } else {
            availableThirdPay = getAvailableThirdPay(orderInfo.getBank());
        }

        StatusTemp statusTemp = getStatusTemp(orderInfo, creditOrderQueryResp);

        PromptTemp promptTemp = obtainPromptTemp(statusTemp, creditOrderQueryResp, orderInfo);

        return RepaymentInfoForZaimiResp.builder()
                .orderNo(orderInfo.getCusOrderNo())
                .stageTotal(orderInfo.getStage())
                .title("借还详情")
                .partnerOrderDesp(orderTemp.getOrderDesc())
                .partnerOrderUrl(orderTemp.getOrderUrl())
                .statusTitle("白条状态")
                .status(statusTemp.getStatus())
                .statusDesp(statusTemp.getStatusDesp())
                .lendingInstitute(getLendingInstitute(orderInfo))
                .repaidStage(getRepaidStage(orderInfo.getPlanInfoList()))
                .stagePlanList(stagePlans)
                .info(infoTemp.getInfoList())
                .merchant("ZM")
                .availableThirdPay(availableThirdPay)
                .promptTitle(promptTemp.getPromptTitle())
                .prompt(promptTemp.getPrompt())
                .subheading(infoTemp.getSubheading())
                .build();
    }

    private Integer getOverdueAmount(OrderInfo orderInfo) {
        ImmutableList<String> of = ImmutableList.of("LENDING", "THIRD_PAYING");

        return Optional.ofNullable(orderInfo).map(OrderInfo::getPlanInfoList).orElse(new ArrayList<>())
                .stream().filter(e -> !"M0".equals(e.getExceedStatus()) && of.contains(e.getLendStatus()))
                .mapToInt(OrderInfo.PlanInfo::getLeftAmount).sum();
    }

    private String getLendingInstitute(OrderInfo orderInfo) {
        String bank = orderInfo.getBank();
        if (bank != null) {
            for (BankEnum bankEnum : BankEnum.values()) {
                if (bankEnum.name().equals(bank)) {
                    return "放款机构：" + bankEnum.getBankName();
                }
            }
        }
        return null;
    }

    private Integer getRepaidStage(List<OrderInfo.PlanInfo> planInfoList) {
        return (int) planInfoList.stream()
                .filter(e -> "PAY_OFF".equals(e.getLendStatus()) && e.getDeductType() != null && !"REFUND".equals(e.getDeductType()))
                .count();
    }

    /**
     * 判断再米订单
     * 从le获取bizSerial；
     * 从creditpay获取商城订单数据；：/creditpay/creditOrder/query
     *
     * @param orderNo
     * @return
     */
    private CreditOrderQueryResp requestCreditPay(String orderNo) {
        // 从le获取bizSerial；
        GetLendResultResp lendResult = lendEngineFeignClient.getLendResult(GetLendResultReq.builder().orderNo(orderNo).build());

        // 从creditpay获取商城订单数据；
        if (lendResult != null && lendResult.isSuccess()) {
            CreditOrderQueryReq creditOrderQueryReq = CreditOrderQueryReq.builder()
                    .uid(ParameterThreadLocal.getUid())
                    .transId(lendResult.getBizSerial())
                    .build();
            return creditOrderFeignClient.query(creditOrderQueryReq);
        }
        return null;
    }

    private OrderInfo requestOrders(String orderId) {
        GetStageOrdersReq getStageOrdersReq = GetStageOrdersReq.builder()
                .uid(ParameterThreadLocal.getUid())
                .orderNo(orderId)
                .includePlan(true)
                .build();
        GetStageOrdersResp getStageOrdersResp = JSONObject.parseObject(JSONObject.toJSONString(loanStageOrderDelegator.getStageOrders(
                getStageOrdersReq.getUid(),
                getStageOrdersReq.getOrderNo(),
                null,
                getStageOrdersReq.getCreationSerial(),
                getStageOrdersReq.getIncludePlan(),
                getStageOrdersReq.getAccountNo(),
                getStageOrdersReq.getStatuses(),
                getStageOrdersReq.getIncludeCardNo(),
                getStageOrdersReq.getChannel())), GetStageOrdersResp.class);
        log.debug("接口（/loan/orders）响应数据：{}", JSON.toJSONString(getStageOrdersResp));
        OrderInfo orderInfo = Optional.ofNullable(getStageOrdersResp)
                .map(GetStageOrdersResp::getOrderInfoList)
                .filter(CollectionUtils::isNotEmpty)
                .map(infos -> infos.get(0))
                .orElse(null);
        if (orderInfo == null) {
            throw new CjjClientException(9401, "商城订单不存在");
        }
        return orderInfo;
    }


    /**
     * OrderInfo -> List<StagePlan>
     */
    private List<RepaymentInfoForZaimiResp.StagePlan> orderInfo2StagePlanList(OrderInfo orderInfo) {
        List<OrderInfo.PlanInfo> planInfoList = Optional.ofNullable(orderInfo).map(OrderInfo::getPlanInfoList).orElse(Lists.newArrayList());
        return planInfoList.stream().map(this::planInfo2StagePlan).collect(Collectors.toList());
    }

    /**
     * OrderInfo.PlanInfo -> RepaymentInfoForZaimiResp.StagePlan
     */
    private RepaymentInfoForZaimiResp.StagePlan planInfo2StagePlan(OrderInfo.PlanInfo planInfo) {
        String exceedStatus = planInfo.getExceedStatus();
        String lendStatus = planInfo.getLendStatus();
        Integer principal = planInfo.getPrincipal();
        Integer fee = planInfo.getFee();
        Integer lateFee = planInfo.getLateFee();
        Integer interest = planInfo.getInterest();
        Integer leftFee = planInfo.getLeftFee();
        Integer leftLateFee = planInfo.getLeftLateFee();
        Integer leftPrincipal = planInfo.getLeftPrincipal();
        Integer leftInterest = planInfo.getLeftInterest();
        Date repaidAt = planInfo.getRepaidAt();
        Date repaymentDate = planInfo.getRepaymentDate();
        Integer stageNo = planInfo.getStageNo();
        String stagePlanNo = planInfo.getStagePlanNo();
        Integer leftAmount = planInfo.getLeftAmount();
        Integer amount = planInfo.getAmount();

        // isPayOff;
        boolean isPayOff = "PAY_OFF".equals(lendStatus);

        // isExpired;
        boolean isExpired = (!"M0".equals(exceedStatus)) && (!"CREATED".equals(exceedStatus));

        // isLock;
        boolean isLock = "THIRD_PAYING".equals(lendStatus) || "CREATED".equals(lendStatus);

        // fine;
        String fine = isExpired ? format(null2Zero(lateFee)) : null;

        // principal;
        int principal2;
        if ("PAY_OFF".equals(lendStatus)) {
            principal2 = principal + null2Zero(fee) + null2Zero(lateFee) + null2Zero(interest);
        } else {
            principal2 = leftPrincipal + null2Zero(leftLateFee) + null2Zero(leftFee) + null2Zero(leftInterest);
        }

        // repaymentDate;
        String repaymentDate2 = isPayOff ? new DateTime(repaidAt).toString("yyyy.MM.dd") : new DateTime(repaymentDate).toString("yyyy.MM.dd");

        // stage
        String stage = String.valueOf(stageNo > 9 ? stageNo : "0" + stageNo);
        String stageStr = stage + "期";

        // subheadings;
        List<RepaymentInfoForZaimiResp.Info> subheadings = Lists.newArrayList();
        if (fine != null) {
            subheadings.add(RepaymentInfoForZaimiResp.Info.builder().title("违约金").value(fine).build());
        }
        String interest2 = isExpired ? format(null2Zero(interest)) : null;
        if (interest2 != null) {
            subheadings.add(RepaymentInfoForZaimiResp.Info.builder().title("罚息").value(interest2).build());
        }
        boolean b = leftAmount != null && amount != null && leftAmount < amount && !"PAY_OFF".equals(lendStatus);
        String paid = b ? format(amount - leftAmount) : null;
        if (paid != null) {
            subheadings.add(RepaymentInfoForZaimiResp.Info.builder().title("已还").value(paid).build());
        }

        return RepaymentInfoForZaimiResp.StagePlan.builder()
                .amount(format(principal2))
                .fine(fine)
                .interest(String.valueOf(interest))
                .isExpired(isExpired)
                .isPayOff(isPayOff)
                .lock(isLock)
                .principal(format(principal2))
                .repaymentDate(repaymentDate2)
                .stage(stage)
                .stageStr(stageStr)
                .stagePlanNo(stagePlanNo)
                .subheadings(subheadings)
                .build();
    }


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    private static class InfoTemp {
        private List<RepaymentInfoForZaimiResp.Info> infoList;
        private String subheading;
    }

    private InfoTemp obtainInfoList(OrderInfo orderInfo, CreditOrderQueryResp creditOrderQueryResp) {

        // subheading;
        String subheading = null;
        Integer refundAmount = Optional.ofNullable(creditOrderQueryResp).map(CreditOrderQueryResp::getRefundAmount).orElse(null);
        if (refundAmount != null) {
            subheading = "已扣除退货部分￥" + format(refundAmount);
        }

        // infoList;
        List<RepaymentInfoForZaimiResp.Info> infoList = new ArrayList<>(4);
        Integer overdueAmount = getOverdueAmount(orderInfo);
        Integer principal = orderInfo.getPrincipal();
        Integer baitiaoAmount = refundAmount == null ? principal : principal - refundAmount;
        if (overdueAmount != 0) {
            infoList.add(RepaymentInfoForZaimiResp.Info.builder().title("逾期应还").value(format(overdueAmount)).build());
        }
        infoList.add(RepaymentInfoForZaimiResp.Info.builder().title("白条金额").value(format(baitiaoAmount)).build());
        infoList.add(RepaymentInfoForZaimiResp.Info.builder().title("借款时间").value(format(orderInfo.getCreatedAt())).build());

        return InfoTemp.builder().infoList(infoList).subheading(subheading).build();
    }


    private String format(Integer fen) {
        return df.format(fen / 100D);
    }

    private Integer null2Zero(Integer origin) {
        return Optional.ofNullable(origin).orElse(0);
    }

    private String format(Date date) {
        return Optional.ofNullable(date).map(new SimpleDateFormat("yyyy.MM.dd")::format).orElse(null);
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    private static class OrderTemp {
        private String orderDesc;
        private String orderUrl;
    }

    /**
     * 获取商品信息；
     */
    private OrderTemp obtainOrderTemp(String orderNo) {
        return OrderTemp.builder()
                .orderDesc(Optional.ofNullable(transLogShiftService.getZaiMiOrderDesc(orderNo)).orElse(null))
                .orderUrl(Optional.ofNullable(transLogShiftService.getZaiMiOrderUrl(orderNo)).orElse(null))
                .build();
    }

    /**
     * 获取 TransLog；
     */
    private TransLog queryTransLog(String uid, String orderNo, TransType transType) {
        TransLogExample example = new TransLogExample();
        example.createCriteria().andUidEqualTo(uid).andOrderNoEqualTo(orderNo).andTransTypeEqualTo(transType.name());

        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;
    }

    private List<String> getAvailableThirdPay(String bank) {
        boolean isMatch = true;
        if (!isSupportBankOfThirdPay(bank) || !isSupportOsAndVersionOfThirdPay()) {
            isMatch = false;
        }
        List<String> thirdPays = Lists.newArrayList();
        if (isMatch) {
            thirdPays = getPayChannels();
        }
        return thirdPays;
    }

    private boolean isSupportBankOfThirdPay(String bank) {
        List<String> banks = configs.getSupportBankOfThirdPay();
        if (org.springframework.util.CollectionUtils.isEmpty(banks)) {
            return false;
        }
        return banks.contains(bank);
    }

    private boolean isSupportOsAndVersionOfThirdPay() {
        String os = ParameterThreadLocal.getOs();
        Integer iv = ParameterThreadLocal.getIv();
        Map<String, Integer> supportOsAndVersion = configs.getSupportOSAndVersionOfThirdPay();
        if (org.springframework.util.CollectionUtils.isEmpty(supportOsAndVersion)) {
            return false;
        }
        return supportOsAndVersion.get(os) != null && supportOsAndVersion.get(os) <= iv;
    }

    private List<String> getPayChannels() {
        List<String> payChannels = Lists.newArrayList();
        Map<String, Boolean> switcher = configs.getThirdPaySwitcher();
        Set<Map.Entry<String, Boolean>> channels = switcher.entrySet();
        for (Map.Entry<String, Boolean> channel : channels) {
            if (channel.getValue()) {
                payChannels.add(channel.getKey());
            }
        }
        return payChannels;
    }

    private StatusTemp getStatusTemp(CreditOrderQueryResp creditOrderQueryResp) {
        return Optional.ofNullable(creditOrderQueryResp).map(CreditOrderQueryResp::getStatus)
                .filter(StringUtils::isNotBlank)
                .map(OrderStatusEnum::valueOf)
                .map(e -> StatusTemp.builder().status(e.name()).statusDesp(e.getDesc()).build())
                .orElse(null);
    }

    private StatusTemp getStatusTemp(OrderInfo orderInfo, CreditOrderQueryResp creditOrderQueryResp) {
        String orderStatus = "PROCESSING";
        String statusDesp = "处理中";
        StageOrderStatus status = StageOrderStatus.valueOf(orderInfo.getLendStatus());

        switch (status) {
            case EXCEED:
                orderStatus = "EXCEED";
                statusDesp = "已逾期";
                break;
            case LEND_FAIL:
                orderStatus = "LOAN_FAIL";
                statusDesp = "借款失败";
                break;
            case LOAN_DENIED:
                orderStatus = "LOAN_DENIED";
                statusDesp = "借款失败";
                break;
            case CANCELLED:
                orderStatus = "CANCELED";
                statusDesp = "已取消";
                break;
            case PAY_OFF:
                statusDesp = "已还清";
                orderStatus = "PAY_OFF";
                log.debug("获取creditPay订单状态：{}", JSON.toJSONString(creditOrderQueryResp));
                StatusTemp statusTemp = getStatusTemp(creditOrderQueryResp);
                if (Objects.nonNull(statusTemp)) {
                    return statusTemp;
                }
                break;
            case LENDING:
                orderStatus = "LENDING";
                statusDesp = "还款中";
                break;
            case THIRD_PAYING:
                // 放款中 查看loanApplyAudit的状态
                String loanApplyAuditStatus = orderInfo.getLoanApplyAuditStatus() != null ? orderInfo.getLoanApplyAuditStatus() : getLoanApplyAuditStatus(orderInfo.getOrderNo());
                if (StringUtils.isNotEmpty(loanApplyAuditStatus)) {
                    if (LoanApplyAuditStatusEnum.AUDITING.toString().equals(loanApplyAuditStatus)) {
                        orderStatus = "AUDITING";
                        statusDesp = "审核中";
                    } else if (LoanApplyAuditStatusEnum.LOANING.toString().equals(loanApplyAuditStatus)) {
                        orderStatus = "LOANING";
                        statusDesp = "放款中";
                    } else if (LoanApplyAuditStatusEnum.REFUSE.toString().equals(loanApplyAuditStatus)) {
                        orderStatus = "LOAN_DENIED";
                        statusDesp = "借款失败";
                    } else if (LoanApplyAuditStatusEnum.LOAN_FAIL.toString().equals(loanApplyAuditStatus)) {
                        orderStatus = "LOAN_FAIL";
                        statusDesp = "借款失败";
                    } else {
                        orderStatus = "LOANING";
                        statusDesp = "放款中";
                    }
                }
                break;
            default:
                break;
        }

        // 逾期天数；
        if ("EXCEED".equals(orderStatus)) {
            statusDesp += orderInfo.getExceedDay() + "天";
        }

        return StatusTemp.builder().status(orderStatus).statusDesp(statusDesp).build();
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    private static class StatusTemp {
        private String status;
        private String statusDesp;
    }

    private String getLoanApplyAuditStatus(String orderNo) {
        List<String> orderNos = new ArrayList<>();
        orderNos.add(orderNo);
        QueryLoanAuditDto queryLoanAuditDto = new QueryLoanAuditDto();
        queryLoanAuditDto.setOrderNos(orderNos);
        QueryLoanAuditResp queryLoanAuditResp = loanAuditFeignClient.queryLoanAudit(queryLoanAuditDto);
        String applyStatus;
        if (queryLoanAuditResp != null && queryLoanAuditResp.getStatusMap() != null && StringUtils.isNotEmpty(queryLoanAuditResp.getStatusMap().get(orderNo))) {
            applyStatus = queryLoanAuditResp.getStatusMap().get(orderNo);
            if (LoanAuditStatusEnum.AUDIT.toString().equals(applyStatus) || LoanAuditStatusEnum.PROCESSING.toString().equals(applyStatus)) {
                applyStatus = LoanApplyAuditStatusEnum.AUDITING.toString();
            } else if (LoanAuditStatusEnum.PASS.toString().equals(applyStatus) || LoanAuditStatusEnum.SUCC.toString().equals(applyStatus)) {
                applyStatus = LoanApplyAuditStatusEnum.LOANING.toString();
            } else if (LoanAuditStatusEnum.REJECT.toString().equals(applyStatus)) {
                applyStatus = LoanApplyAuditStatusEnum.REFUSE.toString();
            } else if (LoanAuditStatusEnum.CANCEL.toString().equals(applyStatus) || LoanAuditStatusEnum.FAIL.toString().equals(applyStatus)) {
                applyStatus = LoanApplyAuditStatusEnum.LOAN_FAIL.toString();
            } else {
                applyStatus = LoanApplyAuditStatusEnum.AUDITING.toString();
            }
        } else {
            applyStatus = LoanApplyAuditStatusEnum.AUDITING.toString();
        }
        return applyStatus;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    private static class PromptTemp {
        private String promptTitle;
        private String prompt;
    }

    private PromptTemp obtainPromptTemp(StatusTemp statusTemp, CreditOrderQueryResp creditOrderQueryResp, OrderInfo orderInfo) {

        List<String> failStatusList = ImmutableList.of("LOAN_FAIL", "LOAN_DENIED");
        if (failStatusList.contains(statusTemp.getStatus())) {
            return PromptTemp.builder()
                    .promptTitle("借款失败原因")
                    .prompt("LOAN_FAIL".equals(statusTemp.getStatus()) ? "由于银行系统原因借款失败，请重新提交" : "综合评分不足，审核失败")
                    .build();
        }

        if (Objects.isNull(creditOrderQueryResp)) {
            log.debug("obtainPromptTemp：获取订单状态为空；");
            return PromptTemp.builder().build();
        }

        String status = creditOrderQueryResp.getStatus();
        String shortCardNo = obtainShortCardNo();

        // 全部退货；
        if (OrderStatusEnum.REFUND_SUCCESS.name().equals(status)) {
            // 已还款；
            if (repaied(orderInfo)) {
                return PromptTemp.builder().promptTitle("订单变更信息")
                        .prompt("由于您已退货，本订单已取消，您已经还款的金额（共计￥" + format(calcAmount(creditOrderQueryResp, orderInfo)) + "）将于退款信息确认后的三个工作日内返回至您尾号为" + shortCardNo + "的" + "" + "银行卡。")
                        .build();
            }
            // 未还款；
            else {
                return PromptTemp.builder().promptTitle("订单变更信息").prompt("订单已取消，无需还款.").build();
            }
        }
        // 部分退货；
        else if (OrderStatusEnum.REBATE_REFUND.name().equals(status)) {
            Integer a = calcAmount(creditOrderQueryResp, orderInfo);
            // 已还款；
            if (repaied(orderInfo)) {
                // 退货退款小于未还金额；
                if (a < 0) {
                    return PromptTemp.builder().promptTitle("订单变更信息").prompt("由于您已退货，本订单的金额已经更改，剩余金额请于下一个还款计划及时还款。").build();
                }
                // 退货退款等于未还金额；
                else if (a == 0) {
                    return PromptTemp.builder().promptTitle("订单变更信息").prompt("由于您已退货，本订单的金额已经更改。").build();
                }
                // 退货退款大于未还金额；
                else {
                    return PromptTemp.builder().promptTitle("订单变更信息")
                            .prompt("由于您已退货，本订单已取消，您已经还款的金额（共计￥" + format(a) + "）将于退款信息确认后的三个工作日内返回至您尾号为" + shortCardNo + "的" + "" + "银行卡。")
                            .build();
                }
            }
            // 未还款；
            else {
                return PromptTemp.builder().promptTitle("订单变更信息").prompt("由于您已退货，本订单的金额已经更改，剩余金额请于下一个还款计划及时还款。").build();
            }
        }

        // 其他情况；
        return PromptTemp.builder().build();
    }

    private String obtainShortCardNo() {
        // 根据uid获取cardId；
        CustomerResp customer = loanCustomerFeignClient.getCustomerByUid(ParameterThreadLocal.getUid());
        if (customer == null) {
            throw new cn.caijiajia.mvc.exceptions.CjjClientException(ErrorResponseConstants.CUSTOMER_MISS_CODE, ErrorResponseConstants.CUSTOMER_MISS_MSG);
        }

        // 根据cardId获取cardNo；
        String cardId = customer.getDefaultDebitCard();
        // 客户中心sdk迁移
        CardWrapper cardWrapper = customerSdk.getCard(ParameterThreadLocal.getUid(), cardId);
        String cardNo;
        if (cardWrapper == null || cardWrapper.getCard() == null) {
            CardBo cardsByCardNo = cardDelegator.getCardsByCardNo(cardId);
            cardNo = cardsByCardNo.getCardNo();
        } else {
            cardNo = cardWrapper.getCard().getCardNo();
        }

        return StringUtil.getCardTailNumber(cardNo, 4);
    }

    /**
     * 是否还款；
     */
    private boolean repaied(OrderInfo orderInfo) {
        return Optional.ofNullable(orderInfo).map(OrderInfo::getPlanInfoList).orElse(new ArrayList<>())
                .stream()
                .anyMatch(e -> "PAY_OFF".equals(e.getLendStatus()) && !DeductTypeEnum.REFUND.name().equals(e.getDeductType()));
    }

    private Integer calcAmount(CreditOrderQueryResp creditOrderQueryResp, OrderInfo orderInfo) {
        Integer returnAmount = creditOrderQueryResp.getRefundAmount();
        Integer repayedAmount = Optional.of(orderInfo).map(OrderInfo::getPlanInfoList).orElse(new ArrayList<>())
                .stream().filter(e -> "PAY_OFF".equals(e.getLendStatus()) && !DeductTypeEnum.REFUND.name().equals(e.getDeductType()))
                .mapToInt(OrderInfo.PlanInfo::getPrincipal).sum();
        Integer principal = orderInfo.getPrincipal();
        return returnAmount + repayedAmount - principal;
    }
}
