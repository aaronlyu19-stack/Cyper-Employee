package cn.caijiajia.hbloandeal.service.impl;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardBinVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.*;
import cn.caijiajia.hbloandeal.bo.repay.RepayAnyAmountDetailBo;
import cn.caijiajia.hbloandeal.bo.repay.RepayOrderBo;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.common.bo.ButtonVo;
import cn.caijiajia.hbloandeal.common.bo.PoundageInfo;
import cn.caijiajia.hbloandeal.common.bo.RepayAmountComponent;
import cn.caijiajia.hbloandeal.common.bo.TagVo;
import cn.caijiajia.hbloandeal.common.constant.*;
import cn.caijiajia.hbloandeal.common.req.CheckRepaymentReq;
import cn.caijiajia.hbloandeal.common.req.RepaySubmitReq;
import cn.caijiajia.hbloandeal.common.resp.PendingRepayResp;
import cn.caijiajia.hbloandeal.common.resp.RepayDetailResp;
import cn.caijiajia.hbloandeal.common.resp.RepaySubmitResp;
import cn.caijiajia.hbloandeal.common.resp.RepaymentCheckResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.BankConstants;
import cn.caijiajia.hbloandeal.contants.RepaymentSceneCode;
import cn.caijiajia.hbloandeal.delegator.*;
import cn.caijiajia.hbloandeal.service.*;
import cn.caijiajia.hbloandeal.service.card.signcard.ISignCardService;
import cn.caijiajia.hbloandeal.service.helper.RepaymentHelper;
import cn.caijiajia.hbloandeal.service.repayment.CommonRepayService;
import cn.caijiajia.hbloandeal.service.repayment.RepayCheckService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.bill.BillStatusEnum;
import cn.caijiajia.loan.common.dto.GetStageOrderDto;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.req.order.GetStageOrdersResp;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.req.repay.RepayTrialReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loan.common.resp.order.StageOrderInfoResp;
import cn.caijiajia.loan.common.resp.repay.RepayTrialResp;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.Resp.OrderInfoResp;
import cn.caijiajia.loanproduct.common.Resp.bo.TransLogBo;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.loanproduct.common.constant.RepayTypeEnum;
import cn.caijiajia.loanproduct.common.constant.TransStatusType;
import cn.caijiajia.loanproduct.common.constant.ZabExceptionLevelEnum;
import cn.caijiajia.loanutil.bo.BankConfigBo;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productbase.common.constant.SignCardSceneEnum;
import cn.caijiajia.productbase.common.req.ValidVCodeReq;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.stagestore.common.req.GoodsOrderReq;
import cn.caijiajia.stagestore.common.resp.GoodsResp;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.net.SocketTimeoutException;
import java.text.DecimalFormat;
import java.util.*;

/**
 * 还款实现
 *
 * @author wangtingting
 */
@Service
@Slf4j
public class LoandealRepayServiceImpl implements ILoandealRepayService {

    @Autowired
    private Configs configs;

    @Autowired
    private CommonService commonService;

    @Autowired
    private LoanBillFeignClientProxy loanBillDelegator;

    @Autowired
    private PendingRepaymentService pendingRepaymentService;

    @Autowired
    private RepaymentHelper repaymentHelperService;

    @Autowired
    private UserApplyInfoDelegator userApplyInfoDelegator;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClient;

    @Autowired
    private CommonRepayService commonRepayService;

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private LoanFeignClientProxy loanRepayDelegator;

    @Autowired
    private RepayCheckService repayCheckService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private ISignCardService signCardService;

    @Autowired
    private VCodeService vCodeService;

    @Autowired
    private RepayengineFeignClient repayengineDelegator;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private StagestoreFeignClient stagestoreDelegator;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Resource
    private CustomerSdkSupportService customerSdk;

    private DecimalFormat df = new DecimalFormat(",##0.00");

    //在这个日期之后的恒丰订单，只有过了宽限期的才能批扣
    private static final DateTime hfNewOrderDate = new DateTime(2017, 8, 1, 0, 0);

    private static final String SEAMLESS_ORDER_KEY = "SEAMLESS";

    private static final String SYSTEM = "hbloandeal";


    /**
     * 我的待还列表查询
     */
    @Override
    public PendingRepayResp getPendingRepay() {
        String uid = ParameterThreadLocal.getUid();
        PendingRepayResp pendingRepayResp = null;
        List<String> businessTypeList = Lists.newArrayList();
        businessTypeList.add(BusinessTypeEnum.BALANCE_TRANSFER.name());
        businessTypeList.add(BusinessTypeEnum.CASH.name());
        businessTypeList.add(BusinessTypeEnum.TT_CASH.name());
        businessTypeList.add(BusinessTypeEnum.TRAFFIC_TRANSFER.name());
        businessTypeList.add(BusinessTypeEnum.HUGE_LOAN.name());
        businessTypeList.add(BusinessTypeEnum.HUGE_LOAN_OFFLINE.name());
        businessTypeList.add(BusinessTypeEnum.CREDIT_TRANSACTION.name());
        GetStageOrdersResp getStageOrdersResp = JSONObject.parseObject(JSONObject.toJSONString(loanRepayDelegator.getStageOrders(
                uid,
                null,
                businessTypeList,
                null,
                true,
                StageOrderStatusEnum.LENDING.name() + "," + StageOrderStatusEnum.EXCEED.name(),
                null,
                null,
                null
        )), GetStageOrdersResp.class);
        pendingRepayResp = buildPendingRepayResp(getStageOrdersResp, uid);
        return pendingRepayResp;
    }

    /**
     * 借还详情
     */
    @Override
    public RepayDetailResp getRepayDetail(String orderNo) {
        String uid = ParameterThreadLocal.getUid();
        RepayDetailResp repayDetailResp = null;
        GetStageOrdersResp getStageOrdersResp = JSONObject.parseObject(JSONObject.toJSONString(loanRepayDelegator.getStageOrders(
                uid,
                orderNo,
                null,
                null,
                true,
                null,
                null,
                null,
                null
        )), GetStageOrdersResp.class);

        if (getStageOrdersResp != null && CollectionUtils.isNotEmpty(getStageOrdersResp.getOrderInfoList())) {
            repayDetailResp = buildRepayDetailResp(getStageOrdersResp.getOrderInfoList().get(0));
        }
        return repayDetailResp;
    }

    /**
     * 还款校验
     */
    @Override
    public RepaymentCheckResp checkRepayment(CheckRepaymentReq repayCheckReq) {
        RepaymentCheckResp resp = RepaymentCheckResp.builder().build();
        String uid = ParameterThreadLocal.getUid();
        List<String> stagePlanNoList = repayCheckReq.getStagePlanNoList();
        checkRepay(stagePlanNoList, PendingRepaymentTypeEnum.THIRTY_DAY);
        UserApplyInfo user = userApplyInfoDelegator.getUserApplyInfo(uid);
        List<StagePlanResp> stagePlanList = null;
        String orderNo = null;
        try {
            //检查是否在停机维护
            checkAvailableRepayment();
            Integer repayAmount = getRepayAmount(stagePlanNoList, uid);
            orderNo = getOrderNo(stagePlanNoList, uid);
            GetStageOrderDto getStageOrderDto = GetStageOrderDto.builder().orderNo(orderNo).uid(uid).build();
            StageOrderInfoResp stageOrderDto = loanOrderFeignClient.getStageOrder(getStageOrderDto.getOrderNo(), getStageOrderDto.getUid());
            Preconditions.checkNotNull(stagePlanNoList);
            Preconditions.checkNotNull(user);
            Preconditions.checkNotNull(stageOrderDto);
            RepayBo repayBo = RepayBo.builder()
                    .user(user)
                    .stagePlanNoList(stagePlanNoList)
                    .operator("system")
                    .deductTypeEnum(DeductTypeEnum.MANUAL_REPAY)
                    .totalRepayAmount(repayAmount)
                    .stageOrder(stageOrderDto).build();
            //校验能否还款
            stagePlanList = loanOrderFeignClient.getPlanInfo(
                    QueryPlanListReq.builder().
                            planNoList(repayBo.getStagePlanNoList()).
                            uid(uid).build()
            );
            //检查还款是否按照顺序
            checkStagePlanNo(repayBo, stageOrderDto, stagePlanList);
            resp.setStatus(BaseEnum.SUCCESS.toString());
            setAmount(resp, repayBo);
            setPopInfo(resp, stageOrderDto);
            RepayAnyAmountDetailBo repayAnyAmountDetailBo = getRepayAnyAmountDetailBo(stagePlanNoList, null);
            if (repayAnyAmountDetailBo != null && repayAnyAmountDetailBo.getAmount() > 0) {
                resp.setRepayAmountComponent(getRepayAmountComponent(repayAnyAmountDetailBo));
                resp.setRepayAmount(repayAnyAmountDetailBo.getAmount());
                resp.setRepayAmountStr(TradeUtils.decimalFormatFromFen(repayAnyAmountDetailBo.getAmount()));
                resp.setActualRepayAmount(repayAnyAmountDetailBo.getAmount());
                resp.setActualRepayAmountStr(TradeUtils.decimalFormatFromFen(repayAnyAmountDetailBo.getAmount()));
            }
        } catch (CjjClientException e) {
            log.warn("uid: " + uid, e);
            resp.setStatus(BaseEnum.FAILED.toString());
            resp.setMessage(e.getMessage());
            List<String> canPaymentPlans = null;
            if (stagePlanList == null || stagePlanList.size() == 1) {
                canPaymentPlans = com.google.common.collect.Lists.newArrayList();
            } else {
                canPaymentPlans = canPaymentAllPlans(orderNo, stagePlanList);
            }
            resp.setStagePlanNoList(canPaymentPlans);
        } catch (Exception e) {
            log.warn("uid: " + uid, e);
            resp.setStatus(BaseEnum.FAILED.toString());
            resp.setMessage(e.getMessage());
        }

        return resp;
    }


    private PendingRepayResp buildPendingRepayResp(GetStageOrdersResp getStageOrdersResp, String uid) {
        List<PendingRepayResp.PendingRepayOrder> pendingRepayOrderList = Lists.newArrayList();
        if (getStageOrdersResp!=null&&CollectionUtils.isNotEmpty(getStageOrdersResp.getOrderInfoList())) {
            Map<String, Boolean> repayAnyMap = getRepayAnyMap(uid);
            for (OrderInfo orderInfo : getStageOrdersResp.getOrderInfoList()) {
                if (BusinessTypeEnum.CREDIT_TRANSACTION.name().equals(orderInfo.getBusinessType())) {
                    PendingRepayResp.PendingRepayOrder c_tOrderInfo = getC_TOrderInfo(orderInfo);
                    buildRemindInfoAndStatus(orderInfo.getPlanInfoList(), c_tOrderInfo);
                    pendingRepayOrderList.add(c_tOrderInfo);
                } else {
                    PendingRepayResp.PendingRepayOrder pendingRepayOrder = PendingRepayResp.PendingRepayOrder.builder()
                            .orderNo(orderInfo.getOrderNo())
                            .orderStatus(orderInfo.getLendStatus())
                            .businessDesc(getBusinessDesc(orderInfo.getBank(), orderInfo.getBusinessType()))
                            .businessType(orderInfo.getBusinessType   ())
                            .buttonVo(ButtonVo.builder()
                                    .buttonDesc("立即还款")
                                    .buttonUrl(orderInfo.getOrderNo())
                                    .build())
                            .build();
                    List<TransLogBo> transLogBOList = transLogService.getLendOrderInfo(orderInfo.getUid());
                    for (TransLogBo transLogBos : transLogBOList) {
                        if (orderInfo.getOrderNo().equals(transLogBos.getOrderNo())) {
                            orderInfo.setLendTime(transLogBos.getTransTime());
                            break;
                        }
                    }
                    if (repayAnyMap.containsKey(orderInfo.getOrderNo())) {
                        pendingRepayOrder.setTransDate(LoandealUtils.convert2Str(orderInfo.getLendTime(), LoandealUtils.YYMMDD));
                        pendingRepayOrder.setTagVo(TagVo.builder()
                                .content("随借随还")
                                .build());
                    } else {
                        String transDate = LoandealUtils.convert2Str(orderInfo.getLendTime(), LoandealUtils.YYMMDD) + " " + LoandealUtils.dateToWeek(orderInfo.getLendTime()) + " " + LoandealUtils.getTimeShort(orderInfo.getLendTime());
                        pendingRepayOrder.setTransDate(transDate);
                    }
                    if (commonService.isSeamless(orderInfo.getBank())) {
                        try {
                            LendInfoBo lendInfoBo = getBankCardInfo(orderInfo.getLendCardId());
                            BankStageOrderBo bankStageOrderBo = getStageOrderFromBankGateway(orderInfo.getBank(), orderInfo.getOrderNo());
                            pendingRepayOrder.setOrderDesp("借款至" + lendInfoBo.getCardNoDesc() + " " + LoandealUtils.decimalFormatFromFen(bankStageOrderBo.getPrincipal()) + "元");
                            pendingRepayOrder.setAmountStr(LoandealUtils.decimalFormatFromFen(bankStageOrderBo.getPrincipal()));
                        } catch (Exception e) {
                            log.warn("从bg获取订单详情失败，进入降级逻辑", e);
                            pendingRepayOrder.setOrderDesp("借款至" + "--元");
                            pendingRepayOrder.setRemindInfo("外部系统异常，请稍后尝试。");
                        }
                    } else {
                        LendInfoBo lendInfoBo = getBankCardInfo(orderInfo.getLendCardId());
                        pendingRepayOrder.setOrderDesp("借款至 " + lendInfoBo.getCardNoDesc() + " " + LoandealUtils.decimalFormatFromFen(orderInfo.getPrincipal()) + "元");
                        pendingRepayOrder.setAmountStr(LoandealUtils.decimalFormatFromFen(orderInfo.getPrincipal()));
                    }
                    buildRemindInfoAndStatus(orderInfo.getPlanInfoList(), pendingRepayOrder);
                    pendingRepayOrderList.add(pendingRepayOrder);
                }
            }
        }
        pendingRepayOrderList.addAll(getEnjoyPayBill(uid));

        Collections.sort(pendingRepayOrderList, new Comparator<PendingRepayResp.PendingRepayOrder>() {
            @Override
            public int compare(PendingRepayResp.PendingRepayOrder o1, PendingRepayResp.PendingRepayOrder o2) {
                Integer int1 = o1.getDays();
                Integer int2 = o2.getDays();
                return int1.compareTo(int2);
            }
        });

        return PendingRepayResp.builder().pendingRepayOrderList(pendingRepayOrderList).build();
    }

    private void buildRemindInfoAndStatus(List<OrderInfo.PlanInfo> planInfoList, PendingRepayResp.PendingRepayOrder pendingRepayOrder) {
        String remindInfo = "";
        String orderStatus = "";
        Integer days = 0;
        for (OrderInfo.PlanInfo planInfo : planInfoList) {
            if (StagePlanStatusEnum.LENDING.name().equals(planInfo.getLendStatus())) {
                days = LoandealUtils.getDiffDays(new Date(), planInfo.getRepaymentDate());
                if (days >= 0) {
                    remindInfo = "还剩" + days + "天还款";
                    orderStatus = "进行中";
                } else {
                    orderStatus = "已逾期";
                    remindInfo = "已逾期" + (-days) + "天";
                }
                break;
            }

            if (StagePlanStatusEnum.THIRD_PAYING.name().equals(planInfo.getLendStatus())) {
                days = LoandealUtils.getDiffDays(new Date(), planInfo.getRepaymentDate());
                remindInfo = "还款处理中";
                orderStatus = "进行中";
                break;
            }
        }
        pendingRepayOrder.setRemindInfo(remindInfo);
        pendingRepayOrder.setOrderStatus(orderStatus);
        pendingRepayOrder.setDays(days);
    }

    /**
     * 获取业务描述
     */
    private RepayDetailResp buildRepayDetailResp(OrderInfo orderInfo) {

        List<RepayDetailResp.StagePlanDetail> stagePlanDetailList = Lists.newArrayList();
        if (commonService.isSeamless(orderInfo.getBank())) {
            buildSeamlessPlans(orderInfo);
        }
        Integer exceedAmount = 0;
        Boolean isThirdPaying = false;
        for (OrderInfo.PlanInfo planInfo : orderInfo.getPlanInfoList()) {
            String stageNoDesc = "";
            stageNoDesc = planInfo.getStageNo() + "期";
            RepayDetailResp.Status status = buildStatusExtContent(planInfo);
            RepayDetailResp.StagePlanDetail stagePlanDetail = RepayDetailResp.StagePlanDetail.builder()
                    .repayAmount(planInfo.getLeftAmount())
                    .repayAmountStr("￥" + LoandealUtils.fenInteger2YuanBigDecimal(planInfo.getLeftAmount()).toString())
                    .stageStr(stageNoDesc)
                    .stagePlanNo(planInfo.getStagePlanNo())
                    .planDetail(buildPlanDetail(planInfo, orderInfo.getBank()))
                    .stageNo(planInfo.getStageNo())
                    .statusExtContent(status.getStatusExtContent())
                    .stagesStatus(status.getStagesStatus())
                    .repaymentDate(LoandealUtils.convert2Str(planInfo.getRepaymentDate(), LoandealUtils.YYMMDD))
                    .gray(false)
                    .exceedStatus(false)
                    .build();
            Integer days = LoandealUtils.getDiffDays(new Date(), planInfo.getRepaymentDate());
            if (days < 0 && (StagePlanStatusEnum.LENDING.name().equals(planInfo.getLendStatus()) || StagePlanStatusEnum.THIRD_PAYING.name().equals(planInfo.getLendStatus()))) {
                exceedAmount += planInfo.getLeftAmount();
                stagePlanDetail.setExceedStatus(true);
            }
            if (StagePlanStatusEnum.PAY_OFF.name().equals(planInfo.getLendStatus())) {
                stagePlanDetail.setRepayAmountStr("￥" + LoandealUtils.fenInteger2YuanBigDecimal(planInfo.getAmount()).toString());
                stagePlanDetail.setRepayAmount(planInfo.getAmount());
                stagePlanDetail.setGray(true);
            }
            if (StagePlanStatusEnum.THIRD_PAYING.name().equals(planInfo.getLendStatus())) {
                stagePlanDetail.setGray(true);
                isThirdPaying = true;
            }

            stagePlanDetailList.add(stagePlanDetail);
        }

        LendInfoBo lendInfoBo = getBankCardInfo(orderInfo.getLendCardId());

        return RepayDetailResp.builder()
                .isThirdPaying(isThirdPaying)
                .orderId(orderInfo.getCusOrderNo())
                .assetId(transLogService.getAssetIdByOrderNo(orderInfo.getOrderNo()))
                .bank(orderInfo.getBank())
                .bankDesc(etLendingInstitute(orderInfo.getBank()))
                .cardTypeTitle(lendInfoBo.getCardTypeTitle())
                .cardImageUrl(lendInfoBo.getBankImageUrl())
                .cardDesc(lendInfoBo.getCardNoDesc())
                .stageTotal(orderInfo.getStage())
                .orderStatus("还款中")
                .amountStr(LoandealUtils.decimalFormatFromFen(orderInfo.getPrincipal()))
                .exceedAmount(LoandealUtils.decimalFormatFromFen(exceedAmount))
                .transDate(LoandealUtils.convert2Str(orderInfo.getLendTime(), LoandealUtils.YYMMDD))
                .stagePlanDetailList(stagePlanDetailList)
                .build();
    }

    private void buildSeamlessPlans(OrderInfo orderInfo) {
        List<OrderInfo.PlanInfo> loanPlan = LoandealUtils.copyList(orderInfo.getPlanInfoList(), OrderInfo.PlanInfo.class);
        Integer totalStage = orderInfo.getStage();
        Integer stageNum = 0;
        Integer repaidStage = getRepaidStage(orderInfo.getPlanInfoList());
        try {
            BankStageOrderBo bankStageOrderBo = getStageOrderFromBankGateway(orderInfo.getBank(), orderInfo.getOrderNo());
            List<BankStagePlanBo> bgStages = bankStageOrderBo.getStagePlans();
            boolean stageOrderIsPayOff = StageOrderStatusEnum.PAY_OFF.name().equals(bankStageOrderBo.getHbStatus());

            for (OrderInfo.PlanInfo plan : orderInfo.getPlanInfoList()) {
                for (BankStagePlanBo bgStage : bgStages) {
                    if (plan.getStageNo().equals(bgStage.getStageNo())) {
                        plan.setAmount(bgStage.getTotalAmount());
                        plan.setLeftAmount(bgStage.getTotalAmount());
                        plan.setInterest(bgStage.getInterest());
                        plan.setLateFee(bgStage.getDamageFee() != null ? bgStage.getDamageFee() : 0);
                        //还款日以loan为准
                        boolean isPayOff = stageOrderIsPayOff || StagePlanStatusEnum.PAY_OFF.name().equals(bgStage.getHbStatus());
                        if (isPayOff) {
                            plan.setLendStatus(StagePlanStatusEnum.PAY_OFF.name());
                        }
                        stageNum++;
                        break;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("从bg获取订单详情失败，降级逻辑", e);
        }

        if (!Objects.equals(stageNum, totalStage) && Objects.equals(totalStage, repaidStage)) {
            orderInfo.setPlanInfoList(loanPlan);
        }
    }

    /**
     * 获取已还分期
     *
     * @return
     */
    private int getRepaidStage(List<OrderInfo.PlanInfo> planInfoList) {
        int repaidStage = 0;
        if (!org.springframework.util.CollectionUtils.isEmpty(planInfoList)) {
            for (OrderInfo.PlanInfo planInfo : planInfoList) {
                if (StagePlanStatus.PAY_OFF.name().equals(planInfo.getLendStatus())) {
                    repaidStage += 1;
                }
            }
        }
        return repaidStage;
    }

    /**
     * 获取业务描述
     */
    private String getBusinessDesc(String bank, String bizType) {
        String businessDesc = "";
        Map<String, JSONObject> transLogBusinessDescConfig = configs.getPendingRepayBusinessDescConfig();
        JSONObject config = transLogBusinessDescConfig.get(bizType);
        if (config != null) {
            if (config.containsKey(bank)) {
                businessDesc = config.getString(bank);
            } else {
                businessDesc = config.getString("default");
            }
        }
        return businessDesc;
    }

    /**
     * docking获取订单数据
     */
    private BankStageOrderBo getStageOrderFromBankGateway(String bank, String orderNo) {
        try {
            GetStageOrderReq stageOrderReq = GetStageOrderReq.builder()
                    .bank(bank)
                    .orderNo(orderNo)
                    .uid(ParameterThreadLocal.getUid()).build();
            return bankGatewayProxyService.getStageOrder(stageOrderReq);
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_CODE, ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_MSG, e);
        }
    }

    /**
     * 获取还享花数据
     */
    private List<PendingRepayResp.PendingRepayOrder> getEnjoyPayBill(String uid) {

        List<PendingRepayResp.PendingRepayOrder> enjoyPayBillList = Lists.newArrayList();
        BillQueryReq billQueryReq = new BillQueryReq();
        billQueryReq.setUid(uid);
        billQueryReq.setExcludePayOff(true);
        try {
            BillQueryResp billQueryResp = loanBillDelegator.billQuery(billQueryReq);
            List<BillDetailBo> list = billQueryResp.getBills();
            Integer payingAmount = (billQueryResp.getPayingAmount() > 0 ? billQueryResp.getPayingAmount() : 0);
            boolean isGray = false;
            String repayingAmountDesc = null;
            if (payingAmount > 0) {
                isGray = true;
                repayingAmountDesc = "还款处理中-" + TradeUtils.decimalFormatFromFen(payingAmount);
            }
            Collections.sort(list, new Comparator<BillDetailBo>() {
                @Override
                public int compare(BillDetailBo o1, BillDetailBo o2) {
                    Integer int1 = Integer.parseInt(o1.getBillCycle());
                    Integer int2 = Integer.parseInt(o2.getBillCycle());
                    return int1.compareTo(int2);
                }
            });

            String remindInfo = null;
            String transDate = "";
            String orderStatus = "进行中";
            Integer days = 0;
            for (BillDetailBo billDetailBo : list) {
                days = LoandealUtils.getDiffDays(new Date(), billDetailBo.getRepayDate());
                if (days >= 0) {
                    remindInfo = "还剩 " + days + " 天还款";
                }
                if (BillStatusEnum.EXCEED.equals(billDetailBo.getStatus())) {
                    remindInfo = "已逾期 " + LoandealUtils.getDiffDays(billDetailBo.getRepayDate(), new Date()) + " 天";
                    orderStatus = "已逾期";
                } else if (BillStatusEnum.OUT_ACCOUNT.equals(billDetailBo.getStatus())) {
                    remindInfo = "已出账";
                } else if (BillStatusEnum.NOT_OUT_ACCOUNT.equals(billDetailBo.getStatus())) {
                    remindInfo = "未出账";
                }
                transDate = "账单周期 " + LoandealUtils.convert2Str(billDetailBo.getBillCycleStartDate(), LoandealUtils.MMDD) + "-" + LoandealUtils.convert2Str(billDetailBo.getOutAccountDate(), LoandealUtils.MMDD);
                enjoyPayBillList.add(PendingRepayResp.PendingRepayOrder.builder()
                        .businessDesc(getBusinessDesc(null, BusinessTypeEnum.ENJOY_PAY.name()))
                        .businessType(BusinessTypeEnum.ENJOY_PAY.name())
                        .amountStr(LoandealUtils.fenInteger2YuanBigDecimal(billDetailBo.getAmount()).toString())
                        .orderStatus(orderStatus)
                        .remindInfo(remindInfo)
                        .transDate(transDate)
                        .orderDesp("还享花账单 " + LoandealUtils.decimalFormatFromFen(billDetailBo.getAmount()) + "元")
                        .days(days)
                        .gray(isGray)
                        .repayingAmountDesc(repayingAmountDesc)
                        .buttonVo(ButtonVo.builder()
                                .buttonDesc("立即还款")
                                .build())
                        .build());
            }
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstants.GET_ENJOY_PAY_BILL_ERR_CODE, ErrorResponseConstants.GET_ENJOY_PAY_BILL_ERR_MSG, e);
        }
        return enjoyPayBillList;
    }

    private Map<String, Boolean> getRepayAnyMap(String uid) {
        Map<String, Boolean> repayAnyMap = Maps.newHashMap();
        List<TransLogBo> transLogBoList = transLogService.getLendOrderInfo(uid);
        for (TransLogBo transLogBo : transLogBoList) {
            if (BizTypeTag.hasRepayAnyTag(transLogBo.getBizTypeTag())) {
                repayAnyMap.put(transLogBo.getOrderNo(), BizTypeTag.hasRepayAnyTag(transLogBo.getBizTypeTag()));
            }
        }
        return repayAnyMap;
    }

    /**
     * get借款卡信息栏
     *
     * @param cardId 卡ID
     * @return LendInfoBo
     */
    private LendInfoBo getBankCardInfo(String cardId) {
        LendInfoBo lendInfoBo = LendInfoBo.builder().build();
        // 客户中心sdk迁移
        CardWrapper cardWrapper = customerSdk.getCard(ParameterThreadLocal.getUid(), cardId);
        if (cardWrapper == null || cardWrapper.getCard() == null) {
            return null;
        }
        lendInfoBo.setBankImageUrl(getBankPicUrl(cardWrapper.getCard().getBankName(), cardWrapper.getCard().getCardType().name()));
        lendInfoBo.setCardNoDesc(cardWrapper.getCard().getBankName() + "(" + LoandealUtils.getCardTailNumber(cardWrapper.getCard().getCardNo(), 4) + ")");
        lendInfoBo.setCardTypeTitle(CardType.DEBIT == cardWrapper.getCard().getCardType() ? "借款储蓄卡" : "借款信用卡");
        return lendInfoBo;
    }

    /**
     * get银行图片url
     *
     * @param bankName
     * @param cardType
     * @return
     */
    public String getBankPicUrl(String bankName, String cardType) {
        Map<String, Map<String, String>> bankPicUrlMap = configs.getBankPictureUrls();
        Map<String, String> bankPic = Maps.newHashMap();
        if (bankPicUrlMap != null) {
            bankPic = bankPicUrlMap.get(bankName);
            if (bankPic == null) {
                return null;
            }
        }
        return bankPic.get(cardType);
    }

    /**
     * 组装订单详情
     *
     * @param principle
     * @param interest
     * @param lateFee
     * @param fee
     * @param repayAmount
     * @param amount
     * @param warrantyFee
     * @param prepaymentFee
     */
    public List<RepayDetailResp.PlanDetailInfo> packageStagePlanDetail(Integer principle, Integer interest, Integer lateFee, Integer fee, Integer repayAmount, Integer amount, Integer warrantyFee, Integer prepaymentFee) {
        List<RepayDetailResp.PlanDetailInfo> planDetailInfoList = com.google.common.collect.Lists.newArrayList();
        planDetailInfoList.add(RepayDetailResp.PlanDetailInfo.builder()
                .key("本金")
                .value(df.format((principle) / 100.0))
                .build());

        //利息
        if (0 != fee) {
            planDetailInfoList.add(RepayDetailResp.PlanDetailInfo.builder()
                    .key("利息")
                    .value(df.format((fee) / 100.0))
                    .build());
        }

        //罚息
        if (0 != interest) {
            planDetailInfoList.add(RepayDetailResp.PlanDetailInfo.builder()
                    .key("罚息")
                    .value(df.format((interest) / 100.0))
                    .build());
        }

        //担保费
        if (0 != warrantyFee) {
            planDetailInfoList.add(RepayDetailResp.PlanDetailInfo.builder()
                    .key("担保费")
                    .value(df.format((warrantyFee) / 100.0))
                    .build());
        }

        //违约金
        if (0 != lateFee) {
            planDetailInfoList.add(RepayDetailResp.PlanDetailInfo.builder()
                    .key("违约金")
                    .value(df.format((lateFee) / 100.0))
                    .build());
        }

        // 提前结清违约金
        if (0 != prepaymentFee) {
            planDetailInfoList.add(RepayDetailResp.PlanDetailInfo.builder()
                    .key("提前结清违约金")
                    .value(df.format((prepaymentFee) / 100.0))
                    .build());
        }
        return planDetailInfoList;
    }

    private RepayDetailResp.PlanDetail buildPlanDetail(OrderInfo.PlanInfo planInfo, String bank) {
        if (!commonService.isSeamless(bank)) {
            RepayDetailResp.PlanDetail planDetail = RepayDetailResp.PlanDetail.builder().build();
            int repayAmount = planInfo.getAmount() - planInfo.getLeftAmount();
            int fee = planInfo.getFee();
            Integer warrantyFee = LPUtils.nvl(planInfo.getWarrantyFee(),0);
            Integer prepaymentFee = LPUtils.nvl(planInfo.getPrepaymentFee(),0);

            planDetail.setPlanDetailInfoList(packageStagePlanDetail(planInfo.getPrincipal(), planInfo.getInterest(), planInfo.getLateFee(), fee, repayAmount, planInfo.getAmount(),warrantyFee,prepaymentFee));
            return planDetail;
        }
        return null;
    }

    private RepayDetailResp.Status buildStatusExtContent(OrderInfo.PlanInfo planInfo) {
        RepayDetailResp.Status status = new RepayDetailResp.Status();
        if (StagePlanStatus.PAY_OFF.name().equals(planInfo.getLendStatus())) {
            status.setStatusExtContent("已还");
            status.setStagesStatus("PAY_OFF");
        } else if (StagePlanStatus.THIRD_PAYING.name().equals(planInfo.getLendStatus())) {
            status.setStatusExtContent("还款中");
            status.setStagesStatus("THIRD_PAYING");
        } else {
            status.setStatusExtContent("待还");
            status.setStagesStatus("LENDING");
            if (OrderInfo.isStatusExceed(planInfo.getExceedStatus()) && (StagePlanStatus.LENDING.name().equals(planInfo.getLendStatus())
                    || StagePlanStatus.THIRD_PAYING.name().equals(planInfo.getLendStatus()))) {
                status.setStatusExtContent("已逾期");
                status.setStagesStatus("EXCEED");
            }
        }

        return status;
    }

    /**
     * 获取放款机构
     *
     * @param bank
     * @return
     */
    private String etLendingInstitute(String bank) {
        if (!LoanProductConstants.SELF.equals(bank) && bank != null) {
            for (BankConfigBo.BankBo bankBo : configs.getBankConfig().getBankList()) {
                if (bankBo.toString().equals(bank)) {
                    return bankBo.getBankName();
                }
            }
        }
        return null;
    }

    /**
     * 获取白条订单
     *
     * @param orderInfo
     * @return
     */
    private PendingRepayResp.PendingRepayOrder getC_TOrderInfo(OrderInfo orderInfo) {
        Map<String, Object> orders = getOrders(orderInfo.getUid(), Lists.newArrayList(BusinessTypeEnum.CREDIT_TRANSACTION.toString()), orderInfo.getOrderNo(), "false");
        Map<String, Object> orderInfos = (Map<String, Object>) ((List) orders.get("orderInfoList")).get(0);
        String goodsOrderId = (String) orderInfos.get("goodsOrderId");
        String orderDespDesc ;
        if(configs.getClearStagestoreSwitch()==1){
            orderDespDesc = HbloandealConstants.DEFAULT_BT_ORDER_DESC;
        }else {
            GoodsOrderReq goodsOrderDto = new GoodsOrderReq();
            goodsOrderDto.setStageOrderNo(orderInfo.getOrderNo());
            goodsOrderDto.setGoodsOrderId(goodsOrderId);
            List<GoodsResp> goodsResps = stagestoreDelegator.goodInfo(goodsOrderDto);
            StringBuilder sb = new StringBuilder();
            if (CollectionUtils.isNotEmpty(goodsResps)) {
                for (GoodsResp dto : goodsResps) {
                    sb.append(dto.getName());
                }
            }
            orderDespDesc = sb.toString();
        }

        List<TransLogBo> transLogBOList = transLogService.getLendOrderInfo(orderInfo.getUid());
        for (TransLogBo transLogBos : transLogBOList) {
            if (orderInfo.getOrderNo().equals(transLogBos.getOrderNo())) {
                orderInfo.setLendTime(transLogBos.getTransTime());
                break;
            }
        }
        String transDate = LoandealUtils.convert2Str(orderInfo.getLendTime(), LoandealUtils.YYMMDD) + " " + LoandealUtils.dateToWeek(orderInfo.getLendTime()) + " " + LoandealUtils.getTimeShort(orderInfo.getLendTime());
        PendingRepayResp.PendingRepayOrder pendingRepayOrder = PendingRepayResp.PendingRepayOrder.builder()
                .orderNo(orderInfo.getOrderNo())
                .orderDesp(orderDespDesc + " " + LoandealUtils.decimalFormatFromFen(orderInfo.getPrincipal()) + "元")
                .transDate(transDate)
                .businessDesc(getBusinessDesc(orderInfo.getBank(), orderInfo.getBusinessType()))
                .businessType(orderInfo.getBusinessType())
                .buttonVo(ButtonVo.builder()
                        .buttonDesc("立即还款")
                        .build())
                .build();


        return pendingRepayOrder;
    }

    public Map<String, Object> getOrders(String uid, List<String> businessType, String orderNo, String includePlan) {
        String businessTypes = null;
        if (CollectionUtils.isEmpty(businessType)) {
            businessTypes = Joiner.on(",").join(Lists.newArrayList(BusinessTypeEnum.BALANCE_TRANSFER.toString(), BusinessTypeEnum.CASH.toString(), BusinessTypeEnum.CREDIT_TRANSACTION.toString(), BusinessTypeEnum.TT_CASH.toString()));
        } else {
            businessTypes = Joiner.on(",").join(businessType);
        }
        Map<String, String> param = new HashMap<>();
        param.put("uid", uid);
        param.put("businessTypes", businessTypes);
        param.put("orderNo", orderNo);
        param.put("includePlan", includePlan);
        return loanRepayDelegator.getStageOrders(
                param.get("uid"),
                param.get("orderNo"),
                com.google.common.collect.Lists.newArrayList(String.valueOf(param.get("businessTypes")).split(",")),
                null,
                Boolean.valueOf(param.get("includePlan")),
                null,
                null,
                null,
                null
        );
    }


    /**
     * 还款校验
     *
     * @param repayList                待还分期或订单
     * @param pendingRepaymentTypeEnum 还款类型
     */
    public void checkRepay(List<String> repayList, PendingRepaymentTypeEnum pendingRepaymentTypeEnum) {
        RepayTypeEnum repayTypeEnum = RepayTypeEnum.REPAY_STAGE;
        if (PendingRepaymentTypeEnum.TOTAL.equals(pendingRepaymentTypeEnum)) {
            repayTypeEnum = RepayTypeEnum.REPAY_ORDER;
        }
        Map<String, RepayOrderBo> map = pendingRepaymentService.setGray(repayList, repayTypeEnum);
        if (map != null) {
            Iterator<Map.Entry<String, RepayOrderBo>> entries = map.entrySet().iterator();
            while (entries.hasNext()) {
                Map.Entry<String, RepayOrderBo> entry = entries.next();
                RepayOrderBo repayOrderBo = entry.getValue();
                if (repayOrderBo.getGrayPlanList() != null && !repayOrderBo.getGrayPlanList().isEmpty()) {
                    RepayOrderBo.RepayStagePlanBo repayStagePlanBo = repayOrderBo.getGrayPlanList().get(0);
                    throw new CjjClientException(repayStagePlanBo.getCode(), repayStagePlanBo.getMsg());
                }
            }
        }

    }


    private void checkAvailableRepayment() {
        repaymentHelperService.isAvailableRepay();
    }

    private Integer getRepayAmount(List<String> stagePlanNoList, String uid) {
        Integer repayAmount = 0;
        List<StagePlanResp> stagePlanDtoList = getStagePlan(stagePlanNoList, uid);
        for (StagePlanResp stagePlanDto : stagePlanDtoList) {
            repayAmount += stagePlanDto.getLeftAmount();
        }
        return repayAmount;
    }

    private List<StagePlanResp> getStagePlan(List<String> stagePlanNoList, String uid) {
        QueryPlanListReq queryPlanListDto = new QueryPlanListReq();
        queryPlanListDto.setPlanNoList(stagePlanNoList);
        queryPlanListDto.setUid(uid);
        return loanOrderFeignClient.getPlanInfo(queryPlanListDto);
    }

    private String getOrderNo(List<String> stagePlanNoList, String uid) {
        String orderNo = null;
        List<StagePlanResp> stagePlanDtoList = getStagePlan(stagePlanNoList, uid);
        if (!CollectionUtils.isEmpty(stagePlanDtoList)) {
            orderNo = stagePlanDtoList.get(0).getOrderNo();
        }
        return orderNo;
    }

    private void checkStagePlanNo(RepayBo repayBo, StageOrderInfoResp order, List<StagePlanResp> stagePlanList) {
        if (CollectionUtils.isEmpty(repayBo.getStagePlanNoList())) {
            throw new CjjClientException(ErrorResponseConstants.STAGE_PLAN_NOT_EXIST_CODE, ErrorResponseConstants.STAGE_ORDER_NOT_EXIST_MSG);
        }
        DateTime now = new DateTime(new Date()).withTimeAtStartOfDay();

        if (CollectionUtils.isEmpty(stagePlanList)) {
            throw new CjjClientException(ErrorResponseConstants.STAGE_PLAN_NOT_EXIST_CODE, ErrorResponseConstants.STAGE_ORDER_NOT_EXIST_MSG);
        }
        //检查是否按期还款
        int minNo = 12;
        int preStageNo = 0;
        for (StagePlanResp plan : stagePlanList) {
            if (!StagePlanStatus.LENDING.toString().equals(plan.getStatus())) {
                log.info("repay status error, stage plan no id is {}, status is {}", plan.getStagePlanNo(), plan.getStatus());
                throw new CjjClientException(ErrorResponseConstants.REPAY_STATUS_ERROR_CODE, ErrorResponseConstants.REPAY_STATUS_ERROR_MSG);
            }
            if (plan.getStageNo() < minNo) {
                minNo = plan.getStageNo();
            }
            if (preStageNo != 0 && plan.getStageNo() - preStageNo != 1) {
                throw new CjjClientException(ErrorResponseConstants.REPAY_NOT_IN_TERM_CODE, ErrorResponseConstants.REPAY_NOT_IN_TERM_MSG);
            }
            preStageNo = plan.getStageNo();
        }
        if ((Integer) loanOrderFeignClient.getAheadNotRepayPlanCount(order.getOrderNo(), minNo) > 0) {
            log.warn("未按顺序还款,orderNo:" + order.getOrderNo() + ",planNo:" + JSONObject.toJSONString(repayBo.getStagePlanNoList()));
            throw new CjjClientException(ErrorResponseConstants.REPAY_NOT_IN_TERM_CODE, ErrorResponseConstants.REPAY_NOT_IN_TERM_MSG);
        }
        if (BankConstants.HFB.equals(order.getBank()) && hfNewOrderDate.toDate().compareTo(order.getCreatedAt()) < 0) {
            StagePlanResp firstPlan = stagePlanList.get(0);
            StagePlanResp lastPlan = stagePlanList.get(stagePlanList.size() - 1);
            Integer firstDays = Days.daysBetween(new DateTime(firstPlan.getRepaymentDate()), now).getDays();
            if (firstDays == 0) {
                //到期
                throw new CjjClientException(ErrorResponseConstants.REPAY_NOT_IN_TERM_CODE, "恒丰银行会在到期日进行自动扣款，请保持银行卡资金充足");
            } else if (firstDays < 0 && !lastPlan.getStageNo().equals(order.getStage())) {
                //未到期
                throw new CjjClientException(ErrorResponseConstants.REPAY_NOT_IN_TERM_CODE, "恒丰银行会在到期日进行自动扣款，请保持银行卡资金充足");
            } else if (firstDays > 0 & firstDays <= 3) {
                //宽限期内
                throw new CjjClientException(ErrorResponseConstants.REPAY_NOT_IN_TERM_CODE, "恒丰银行会在每日进行自动扣款，请保持银行卡资金充足");
            } else if (firstDays > 3 && Days.daysBetween(new DateTime(lastPlan.getRepaymentDate()), now).getDays() <= 3) {
                //逾期了
                throw new CjjClientException(ErrorResponseConstants.REPAY_NOT_IN_TERM_CODE, "请先还清逾期款项");
            }
        }

        //是否可以提前结清
        canEarlyRepay(order, stagePlanList);

        if (stagePlanList.size() == 1 || !isEarlyRepay(order, stagePlanList)) {
            //当期是否可以还款
            for (StagePlanResp stagePlanDto : stagePlanList) {
                if (!commonRepayService.canRepay(order.getBank(), order.getOrderNo(), stagePlanDto.getStageNo())) {
                    throw new CjjClientException(ErrorResponseConstants.CANNOT_REPAY_ERROR_CODE, ErrorResponseConstants.CANNOT_REPAY_ERROR_MSG);
                }
            }
        }

    }


    private void setAmount(RepaymentCheckResp resp, RepayBo repayBo) {
        if (commonService.isSeamless(repayBo.getStageOrder().getBank())) {
            BankStageOrderBo bankStageOrderBo = pendingRepaymentService.getStageOrderFromBankGateway(repayBo.getStageOrder().getBank(), repayBo.getStageOrder().getOrderNo());

            //计算还款金额
            Integer actualRepayAmount = 0;
            Integer earlySettleFee = 0;
            Boolean isAllClear = false;
            for (String planNo : repayBo.getStagePlanNoList()) {
                StagePlanResp stagePlanResp = loanOrderFeignClient.getRepayInfoStagePlan(planNo);
                BankStagePlanBo stagePlan = pendingRepaymentService.getSamePlanByStageNo(stagePlanResp.getStageNo(), bankStageOrderBo.getStagePlans());
                actualRepayAmount += stagePlan.getTotalAmount();
                if (bankStageOrderBo.getTotalStage().equals(stagePlan.getStageNo())) {
                    isAllClear = true;
                    earlySettleFee = bankStageOrderBo.getEarlySettleFee();
                    actualRepayAmount = bankStageOrderBo.getAmount();
                    break;
                }
            }

            Integer repayAmount = actualRepayAmount - earlySettleFee;
            resp.setRepayAmount(repayAmount);
            resp.setRepayAmountStr(TradeUtils.decimalFormatFromFen(repayAmount));
            resp.setActualRepayAmountStr(TradeUtils.decimalFormatFromFen(actualRepayAmount));
            resp.setActualRepayAmount(actualRepayAmount);

            if (isAllClear) {
                Map<String, List<OrderInfoResp>> earlyRepayOrderMap = Maps.newHashMap();
                List<OrderInfoResp> orderInfoRespList = com.google.common.collect.Lists.newArrayList();
                OrderInfoResp orderInfoResp = new OrderInfoResp();
                orderInfoResp.setPrincipal(bankStageOrderBo.getPrincipal());
                orderInfoResp.setLendTime(bankStageOrderBo.getCreatedAt());
                orderInfoRespList.add(orderInfoResp);
                earlyRepayOrderMap.put(SEAMLESS_ORDER_KEY, orderInfoRespList);
                PoundageInfo poundageInfo = PoundageInfo.builder().prepayTipMessage(packagePrepayTipMessage(earlyRepayOrderMap)).build();
                if (earlySettleFee > 0) {
                    poundageInfo.setDiscountAmount(earlySettleFee);
                    poundageInfo.setDiscountAmountStr(TradeUtils.decimalFormatFromFen(earlySettleFee));
                }
                resp.setPoundageInfo(poundageInfo);
            }
        } else {
            resp.setActualRepayAmount(repayBo.getTotalRepayAmount());
            resp.setActualRepayAmountStr(TradeUtils.decimalFormatFromFen(repayBo.getTotalRepayAmount()));
            resp.setRepayAmount(repayBo.getTotalRepayAmount());
            resp.setRepayAmountStr(TradeUtils.decimalFormatFromFen(repayBo.getTotalRepayAmount()));
        }
    }


    private void canEarlyRepay(StageOrderInfoResp order, List<StagePlanResp> stagePlanList) {
        //
        if (configs.getEarlyRepayBankNameList() != null && configs.getEarlyRepayBankNameList().contains(order.getBank())) {
            if (isEarlyRepay(order, stagePlanList)) {
                if (!commonRepayService.canEarlySettle(order.getBank(), order.getOrderNo())) {
                    String earlyRepayMsg = ErrorResponseConstants.CANNOT_EARLY_REPAY_ERROR_MSG;
                    String assetId = transLogService.getAssetIdByOrderNo(order.getOrderNo());
                    earlyRepayMsg = configs.getAssetLiteEarlyRepayMsg().get(assetId) != null ? configs.getAssetLiteEarlyRepayMsg().get(assetId).getEarlyClear() : earlyRepayMsg;
                    throw new CjjClientException(ErrorResponseConstants.CANNOT_EARLY_REPAY_ERROR_CODE, earlyRepayMsg);
                }
            }
        }

    }

    public boolean isEarlyRepay(StageOrderInfoResp order, List<StagePlanResp> stagePlanList) {
        boolean earlyRepay = false;
        for (StagePlanResp stagePlanDto : stagePlanList) {
            if (order.getStage().equals(stagePlanDto.getStageNo())) {
                earlyRepay = true;
            }
        }
        return earlyRepay;
    }

    private void setPopInfo(RepaymentCheckResp resp, StageOrderInfoResp stageOrderDto) {
        if (repayCheckService.isOut(stageOrderDto.getBank())) {
            resp.setNeedPop(true);
            resp.setPopMsg(LoanProductConstants.POP_MSG);
            resp.setSwitchMsg(LoanProductConstants.SWITCH_MSG);
        }
    }


    /**
     * 组装随借随还费用明细
     */
    public RepayAnyAmountDetailBo getRepayAnyAmountDetailBo(List<String> repayList, String repaymentType) {
        RepayAnyAmountDetailBo repayAnyAmountDetailBo = null;

        if (PendingRepaymentTypeEnum.TOTAL.name().equals(repaymentType)) {
            List<String> repayAnyOrderList = com.google.common.collect.Lists.newArrayList();
            List<String> exceedPlanList = com.google.common.collect.Lists.newArrayList();
            List<String> notExceedPlanList = com.google.common.collect.Lists.newArrayList();
            for (String orderNo : repayList) {
                Map<String, Object> ordersResp = loanDelegator.getOrders(ParameterThreadLocal.getUid(), null, orderNo, "true");
                List<OrdersInfo> orders = JSON.parseArray(JSONObject.toJSONString(ordersResp.get("orderInfoList")), OrdersInfo.class);
                OrderInfo orderInfo = JSON.parseObject(JSON.toJSONString(orders.get(0)), OrderInfo.class);
                if (BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(orderNo))) {
                    repayAnyOrderList.add(orderNo);
                    //遍历订单的分期
                    for (OrderInfo.PlanInfo planResp : orderInfo.getPlanInfoList()) {
                        if (StagePlanStatus.LENDING.name().equals(planResp.getLendStatus())) {
                            Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(planResp.getRepaymentDate())).getDays();
                            if (days < 0) {
                                exceedPlanList.add(planResp.getStagePlanNo());
                            } else {
                                notExceedPlanList.add(planResp.getStagePlanNo());
                            }
                        }
                    }
                }
            }
            if (CollectionUtils.isNotEmpty(repayAnyOrderList)) {
                if (repayAnyOrderList.size() != repayList.size() || repayAnyOrderList.size() > 1) {
                    throw new CjjClientException(ErrorResponseConstants.MULTIPLE_LOAN_BANK_ERROR_CODE, ErrorResponseConstants.MULTIPLE_LOAN_BANK_ERROR_MSG);
                } else {
                    repayAnyAmountDetailBo = buildTotalRepayAnyAmountDetailBo(exceedPlanList, notExceedPlanList);
                }
            }
        } else if (PendingRepaymentTypeEnum.THIRTY_DAY.name().equals(repaymentType)) {
            List<String> repayAnyList = com.google.common.collect.Lists.newArrayList();
            String orderNo = "";
            Integer principal = 0;
            Integer fee = 0;
            Integer lateFee = 0;
            Integer interest = 0;
            Integer earlySettleFee = 0;
            Integer amount = 0;
            Integer reduceInterestAmount = 0;
            List<RepayTrialResp.PlanRepayTrial> planRepayTrialList = com.google.common.collect.Lists.newArrayList();
            for (String planNo : repayList) {
                StagePlanResp stagePlanResp = loanOrderFeignClient.getRepayInfoStagePlan(planNo);
                if (BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(stagePlanResp.getOrderNo()))) {
                    if (!"".equals(orderNo) && !orderNo.equals(stagePlanResp.getOrderNo())) {
                        throw new CjjClientException(ErrorResponseConstants.MULTIPLE_LOAN_BANK_ERROR_CODE, ErrorResponseConstants.MULTIPLE_LOAN_BANK_ERROR_MSG);
                    }
                    repayAnyList.add(planNo);
                    orderNo = stagePlanResp.getOrderNo();

                    List<String> planNoList = com.google.common.collect.Lists.newArrayList();
                    planNoList.add(planNo);
                    repayAnyAmountDetailBo = buildRepayAnyAmountDetailBo(planNoList);
                    principal += repayAnyAmountDetailBo.getPrincipal();
                    fee += repayAnyAmountDetailBo.getFee();
                    lateFee += repayAnyAmountDetailBo.getLateFee();
                    interest += repayAnyAmountDetailBo.getInterest();
                    earlySettleFee += repayAnyAmountDetailBo.getEarlySettleFee();
                    amount += repayAnyAmountDetailBo.getAmount();
                    reduceInterestAmount += repayAnyAmountDetailBo.getReduceInterestAmount();
                    planRepayTrialList.addAll(repayAnyAmountDetailBo.getPlanRepayTrialList());
                }
            }
            repayAnyAmountDetailBo = RepayAnyAmountDetailBo.builder()
                    .amount(amount)
                    .earlySettleFee(earlySettleFee)
                    .fee(fee)
                    .interest(interest)
                    .lateFee(lateFee)
                    .principal(principal)
                    .reduceInterestAmount(reduceInterestAmount)
                    .planRepayTrialList(planRepayTrialList)
                    .build();
            if (CollectionUtils.isNotEmpty(repayAnyList) && repayAnyList.size() != repayList.size()) {
                throw new CjjClientException(ErrorResponseConstants.MULTIPLE_LOAN_BANK_ERROR_CODE, ErrorResponseConstants.MULTIPLE_LOAN_BANK_ERROR_MSG);
            }
        } else {
            List<String> exceedPlanList = com.google.common.collect.Lists.newArrayList();
            List<String> notExceedPlanList = com.google.common.collect.Lists.newArrayList();
            for (String planNo : repayList) {
                StagePlanResp stagePlanResp = loanOrderFeignClient.getRepayInfoStagePlan(planNo);
                if (BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(stagePlanResp.getOrderNo()))) {
                    Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanResp.getRepaymentDate())).getDays();
                    if (days < 0) {
                        exceedPlanList.add(planNo);
                    } else {
                        notExceedPlanList.add(planNo);
                    }
                }
            }
            repayAnyAmountDetailBo = buildTotalRepayAnyAmountDetailBo(exceedPlanList, notExceedPlanList);
        }
        return repayAnyAmountDetailBo;
    }

    /**
     * 组装总待还随借随还费用明细
     */
    public RepayAnyAmountDetailBo buildTotalRepayAnyAmountDetailBo(List<String> exceedPlanList, List<String> notExceedPlanList) {
        RepayAnyAmountDetailBo exceedRepayAnyAmountDetailBo = buildRepayAnyAmountDetailBo(exceedPlanList);
        RepayAnyAmountDetailBo notExceedRepayAnyAmountDetailBo = buildRepayAnyAmountDetailBo(notExceedPlanList);
        Integer principal = 0;
        Integer fee = 0;
        Integer lateFee = 0;
        Integer interest = 0;
        Integer earlySettleFee = 0;
        Integer amount = 0;
        Integer reduceInterestAmount = 0;
        List<RepayTrialResp.PlanRepayTrial> planRepayTrialList = com.google.common.collect.Lists.newArrayList();
        if (exceedRepayAnyAmountDetailBo != null) {
            principal += exceedRepayAnyAmountDetailBo.getPrincipal();
            fee += exceedRepayAnyAmountDetailBo.getFee();
            lateFee += exceedRepayAnyAmountDetailBo.getLateFee();
            interest += exceedRepayAnyAmountDetailBo.getInterest();
            earlySettleFee += exceedRepayAnyAmountDetailBo.getEarlySettleFee();
            amount += exceedRepayAnyAmountDetailBo.getAmount();
            reduceInterestAmount += exceedRepayAnyAmountDetailBo.getReduceInterestAmount();
            planRepayTrialList.addAll(exceedRepayAnyAmountDetailBo.getPlanRepayTrialList());
        }
        if (notExceedRepayAnyAmountDetailBo != null) {
            principal += notExceedRepayAnyAmountDetailBo.getPrincipal();
            fee += notExceedRepayAnyAmountDetailBo.getFee();
            lateFee += notExceedRepayAnyAmountDetailBo.getLateFee();
            interest += notExceedRepayAnyAmountDetailBo.getInterest();
            earlySettleFee += notExceedRepayAnyAmountDetailBo.getEarlySettleFee();
            amount += notExceedRepayAnyAmountDetailBo.getAmount();
            reduceInterestAmount += notExceedRepayAnyAmountDetailBo.getReduceInterestAmount();
            planRepayTrialList.addAll(notExceedRepayAnyAmountDetailBo.getPlanRepayTrialList());
        }

        if (exceedRepayAnyAmountDetailBo == null && notExceedRepayAnyAmountDetailBo == null) {
            return null;
        } else {
            return RepayAnyAmountDetailBo.builder()
                    .amount(amount)
                    .earlySettleFee(earlySettleFee)
                    .fee(fee)
                    .interest(interest)
                    .lateFee(lateFee)
                    .principal(principal)
                    .reduceInterestAmount(reduceInterestAmount)
                    .planRepayTrialList(planRepayTrialList)
                    .build();
        }

    }


    /**
     * 按分期组装还随借随还费用明细
     */
    public RepayAnyAmountDetailBo buildRepayAnyAmountDetailBo(List<String> planNoList) {
        if (CollectionUtils.isNotEmpty(planNoList)) {
            Integer principal = 0;
            Integer fee = 0;
            Integer lateFee = 0;
            Integer interest = 0;
            Integer earlySettleFee = 0;
            Integer amount = 0;
            Integer reduceInterestAmount = 0;

            RepayTrialReq repayTrialReq = RepayTrialReq.builder()
                    .uid(ParameterThreadLocal.getUid())
                    .stagePlanNoList(planNoList)
                    .build();
            RepayTrialResp repayTrialResp = null;
            List<RepayTrialResp.PlanRepayTrial> planRepayTrialList = null;
            try {
                repayTrialResp = loanRepayDelegator.repayInfoTrial(repayTrialReq);
                if (repayTrialResp != null && CollectionUtils.isNotEmpty(repayTrialResp.getPlanRepayTrialList())) {
                    reduceInterestAmount += repayTrialResp.getTotalAmount() - repayTrialResp.getRepayAmount() + LPUtils.nvl(repayTrialResp.getPlanRepayTrialList().get(0).getEarlySettleFee(), 0);
                    earlySettleFee += LPUtils.nvl(repayTrialResp.getPlanRepayTrialList().get(0).getEarlySettleFee(), 0);
                    amount += repayTrialResp.getRepayAmount();
                    planRepayTrialList = repayTrialResp.getPlanRepayTrialList();
                }
            } catch (Exception e) {
                log.warn("获取还款试算接口异常");
            }

            List<StagePlanResp> stagePlanDtoList = loanOrderFeignClient.getPlanInfo(
                    QueryPlanListReq.builder().
                            planNoList(planNoList)
                            .uid(ParameterThreadLocal.getUid())
                            .build()
            );
            for (StagePlanResp stagePlanDto : stagePlanDtoList) {
                principal += stagePlanDto.getLeftPrincipal();
                fee += stagePlanDto.getLeftFee();
                lateFee += LPUtils.nvl(stagePlanDto.getLeftLateFee(), 0);
                interest += LPUtils.nvl(stagePlanDto.getLeftInterest(), 0);
            }
            return RepayAnyAmountDetailBo.builder()
                    .amount(amount)
                    .earlySettleFee(earlySettleFee)
                    .fee(fee)
                    .interest(interest)
                    .lateFee(lateFee)
                    .principal(principal)
                    .reduceInterestAmount(reduceInterestAmount)
                    .planRepayTrialList(planRepayTrialList)
                    .build();
        }
        return null;
    }


    /**
     * 随借随还费用明细
     */
    public RepayAmountComponent getRepayAmountComponent(RepayAnyAmountDetailBo repayAnyAmountDetailBo) {
        List<RepayAmountComponent.Item> itemList = com.google.common.collect.Lists.newArrayList();
        if (repayAnyAmountDetailBo.getPrincipal() > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("本金")
                    .value(TradeUtils.decimalFormatFromFen(repayAnyAmountDetailBo.getPrincipal()))
                    .build());
        }
        if (repayAnyAmountDetailBo.getFee() > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("利息")
                    .value(TradeUtils.decimalFormatFromFen(repayAnyAmountDetailBo.getFee()))
                    .build());
        }
        if (repayAnyAmountDetailBo.getInterest() > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("罚息")
                    .value(TradeUtils.decimalFormatFromFen(repayAnyAmountDetailBo.getInterest()))
                    .build());
        }
        if (repayAnyAmountDetailBo.getReduceInterestAmount() > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("已减免利息")
                    .value("-" + TradeUtils.decimalFormatFromFen(repayAnyAmountDetailBo.getReduceInterestAmount()))
                    .build());
        }
        if (repayAnyAmountDetailBo.getLateFee() > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("滞纳金")
                    .value(TradeUtils.decimalFormatFromFen(repayAnyAmountDetailBo.getLateFee()))
                    .build());
        }

        if (repayAnyAmountDetailBo.getEarlySettleFee() > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("提前结清手续费")
                    .value(TradeUtils.decimalFormatFromFen(repayAnyAmountDetailBo.getEarlySettleFee()))
                    .build());
        }

        if (repayAnyAmountDetailBo.getAmount() > 0) {
            return RepayAmountComponent.builder()
                    .amount(TradeUtils.decimalFormatFromFen(repayAnyAmountDetailBo.getAmount()))
                    .amountCaption("总费用")
                    .items(itemList)
                    .build();
        } else {
            return null;
        }

    }


    private List<String> canPaymentAllPlans(String orderNo, List<StagePlanResp> stagePlanList) {
        List<String> canPaymentPlans = com.google.common.collect.Lists.newArrayList();
        List<StagePlanResp> allPlans = loanOrderFeignClient.getStagePlans(orderNo);
        for (StagePlanResp plan : allPlans) {
            Integer min = stagePlanList.get(0).getStageNo();
            if (!(plan.getStageNo() < min)) {
                canPaymentPlans.add(plan.getStagePlanNo());
            }
        }
        return canPaymentPlans;
    }

    /**
     * 组装提前还款信息
     *
     * @param earlyRepayOrderMap
     */
    public String packagePrepayTipMessage(Map<String, List<OrderInfoResp>> earlyRepayOrderMap) {
        EarlyRepayConfig earlyRepayConfig = configs.getEarlyRepayConfig();
        if (MapUtils.isEmpty(earlyRepayOrderMap) || earlyRepayConfig == null || !earlyRepayConfig.getUsed()) {
            return null;
        }

        Map<String, EarlyRepayConfig.EarlyRepayMessage> messageEntity = earlyRepayConfig.getEarlyRepayMessage();

        String btMessage = getEarlyRepayMessage(earlyRepayOrderMap.get(BizTypeCode.BALANCE_TRANSFER.name()), messageEntity.get(BizTypeCode.BALANCE_TRANSFER.name()), "");

        String ctMessage = getEarlyRepayMessage(earlyRepayOrderMap.get(BizTypeCode.CREDIT_TRANSACTION.name()), messageEntity.get(BizTypeCode.CREDIT_TRANSACTION.name()), btMessage);

        String cashMessage = getEarlyRepayMessage(earlyRepayOrderMap.get(BizTypeCode.CASH.name()), messageEntity.get(BizTypeCode.CASH.name()), ctMessage);

        String hugeLoanMessage = getEarlyRepayMessage(earlyRepayOrderMap.get(BizTypeCode.HUGE_LOAN.name()), messageEntity.get(BizTypeCode.HUGE_LOAN.name()), cashMessage);

        String seamlessMessage = getEarlyRepayMessage(earlyRepayOrderMap.get(SEAMLESS_ORDER_KEY), messageEntity.get(SEAMLESS_ORDER_KEY), hugeLoanMessage);

        if (StringUtils.isNotBlank(seamlessMessage)) {
            return earlyRepayConfig.getMessageHead() + seamlessMessage + earlyRepayConfig.getMessageTail();
        }

        return null;
    }


    /**
     * 获取分类订单提前还款信息
     *
     * @param orders
     * @param messageConf
     * @param initMessage
     * @return
     */
    private String getEarlyRepayMessage(List<OrderInfoResp> orders, EarlyRepayConfig.EarlyRepayMessage messageConf, String initMessage) {
        String message = initMessage;
        if (messageConf != null && messageConf.getHasEarlyRepayFee() && !CollectionUtils.isEmpty(orders)) {
            message = messageConf.getMessageHead();
            for (int i = 0; i < orders.size(); i++) {
                String orderInfo = messageConf.getOrder();
                orderInfo = orderInfo.replace("${date}", DateFormatUtils.format(orders.get(i).getLendTime(), DateUtil.DATE_FORMAT_WITH_HYPHEN));
                orderInfo = orderInfo.replace("${principal}", df.format(orders.get(i).getPrincipal() / 100.0) + "");
                message = message.concat(orderInfo);
                if (i != orders.size() - 1) {
                    message += "、";
                }
            }

            message += messageConf.getMessageTail();
        }
        return message;
    }


    /**
     * 还款提交
     */
    @Override
    public RepaySubmitResp submitRepay(RepaySubmitReq repaySubmitReq) {
        RepaySubmitResp resp = RepaySubmitResp.builder().build();

        //检查是否在停机维护
        checkAvailableRepayment();

        //封装和校验参数
        RepayBo repayBo = setAndCheckRepayBo(repaySubmitReq);

        if (configs.getCantRepayBanklist().contains(repayBo.getStageOrder().getBank())) {
            throw new CjjClientException(ErrorResponseConstants.REPAY_NOT_IN_TERM_CODE, ZabExceptionLevelEnum.CANT_REPAY.getDesp(), new JSONObject().toJSONString(), ZabExceptionLevelEnum.CANT_REPAY.getErrorLevel());
        }

        StageOrderInfoResp order = loanOrderFeignClient.getStageOrder(repayBo.getStageOrder().getOrderNo(), repayBo.getUser().getUid());
        List<StagePlanResp> stagePlanList = loanOrderFeignClient.getPlanInfo(QueryPlanListReq.builder().
                planNoList(repayBo.getStagePlanNoList()).
                uid(repayBo.getUser().getUid()).build());
        //检查还款是否按照顺序
        checkStagePlanNo(repayBo, order, stagePlanList);

        checkRepay(repayBo.getStagePlanNoList(), PendingRepaymentTypeEnum.THIRTY_DAY);

        //初始化transLog
        String transLogId = UUID.randomUUID().toString();
        repayBo.setLockSerial(transLogId);

        //还款
        TransResult result = repayByRepayengine(repayBo, stagePlanList);

        //设置其他信息
        setOtherInfo(resp, result);

        return resp;
    }


    private RepayBo setAndCheckRepayBo(RepaySubmitReq repaySubmitReq) {
        String uid = ParameterThreadLocal.getUid();
        String seqNo = repaySubmitReq.getSeqNo();
        String vCode = repaySubmitReq.getVcode();
        String bank = repaySubmitReq.getBank();
        String assetId = repaySubmitReq.getAssetId();
        String debitCardId = repaySubmitReq.getDebitCardId();
        List<String> stagePlanNoList = repaySubmitReq.getStagePlanNoList();
        UserApplyInfo user = userApplyInfoDelegator.getUserApplyInfo(uid);
        Integer repayAmount = getRepayAmount(stagePlanNoList, uid);
        String orderNo = getOrderNo(stagePlanNoList, uid);
        GetStageOrderDto getStageOrderDto = GetStageOrderDto.builder().orderNo(orderNo).uid(uid).build();
        StageOrderInfoResp stageOrderDto = loanOrderFeignClient.getStageOrder(getStageOrderDto.getOrderNo(), getStageOrderDto.getUid());
        RepaymentSubmit repaymentSubmit = RepaymentSubmit.builder()
                .bank(bank)
                .assetId(assetId)
                .debitCardId(debitCardId)
                .seqNo(seqNo)
                .vcode(vCode)
                .build();
        verifyVCode(repaymentSubmit, user, stageOrderDto.getBusinessType());
        if (BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(stageOrderDto.getOrderNo()))) {
            RepayTrialReq repayTrialReq = RepayTrialReq.builder()
                    .uid(ParameterThreadLocal.getUid())
                    .stagePlanNoList(stagePlanNoList)
                    .build();
            RepayTrialResp repayTrialResp = null;
            try {
                repayTrialResp = loanRepayDelegator.repayInfoTrial(repayTrialReq);
            } catch (Exception e) {
                log.warn("获取还款试算接口异常");
            }
            repayAmount = repayTrialResp.getRepayAmount();
        }

        CardBo deductDebitCard = cardDelegator.getCardsByCardId(debitCardId);
        Preconditions.checkNotNull(deductDebitCard);
        Preconditions.checkNotNull(stagePlanNoList);
        Preconditions.checkNotNull(user);
        Preconditions.checkNotNull(stageOrderDto);
        RepayBo repayBo = RepayBo.builder().user(user)
                .deductDebitCard(deductDebitCard)
                .stagePlanNoList(stagePlanNoList)
                .operator("system")
                .deductTypeEnum(DeductTypeEnum.MANUAL_REPAY)
                .totalRepayAmount(repayAmount)
                .repayDate(new Date())
                .stageOrder(stageOrderDto).build();
        //查看是否是无缝模式，更改金额
        seamleassModel(repayBo);
        log.info("还款请求bo：" + repayBo.toString());
        return repayBo;
    }

    private void seamleassModel(RepayBo repayBo) {
        StageOrderInfoResp stageOrderDto = repayBo.getStageOrder();
        Integer amount = 0;
        if (commonService.isSeamless(stageOrderDto.getBank())) {
            BankStageOrderBo bankStageOrderBo = pendingRepaymentService.getStageOrderFromBankGateway(stageOrderDto.getBank(), stageOrderDto.getOrderNo());
            for (String planNo : repayBo.getStagePlanNoList()) {
                StagePlanResp stagePlanResp = loanOrderFeignClient.getRepayInfoStagePlan(planNo);
                BankStagePlanBo stagePlan = pendingRepaymentService.getSamePlanByStageNo(stagePlanResp.getStageNo(), bankStageOrderBo.getStagePlans());
                amount = amount + stagePlan.getTotalAmount();
                if (bankStageOrderBo.getTotalStage().equals(stagePlan.getStageNo())) {
                    amount = bankStageOrderBo.getAmount();
                    break;
                }
            }
            repayBo.setTotalRepayAmount(amount);
        }
    }


    private void verifyVCode(RepaymentSubmit repaymentSubmit, UserApplyInfo user, String bizType) {
        boolean creditFlag = StringUtils.isNotEmpty(bizType) && BusinessTypeEnum.CREDIT_TRANSACTION.name().equals(bizType);
        // 新版协议支付还款走新验动码接口
        if (!creditFlag) {
            VCodeVerifyInput input = new VCodeVerifyInput();
            input.setSeqNo(repaymentSubmit.getSeqNo());
            input.setVcode(repaymentSubmit.getVcode());
            signCardService.signCardVCodeVerify(input);
            return;
        }
        UserRealInfo userRealInfo = vCodeService.getVerifyUserInfo(ParameterThreadLocal.getUid());
        CardBo card = cardDelegator.getCardsByCardId(repaymentSubmit.getDebitCardId());
        // 客户中心sdk迁移
        CardBinVo cardBinVo = customerSdk.getCardBin(card.getCardNo(), cn.caijiajia.card.common.constant.CardType.DEBIT, null);
        ValidVCodeReq validVCodeReq = ValidVCodeReq.builder()
                .vCode(repaymentSubmit.getVcode())
                .vCodeMobile(user.getMobile())
                .assetId(repaymentSubmit.getAssetId())
                .bank(repaymentSubmit.getBank())
                .cardBank(cardBinVo.getBankName())
                .cardId(card.getCardId())
                .cardMobile(card.getMobile())
                .cardNo(card.getCardNo())
                .cardType(CardType.DEBIT.name())
                .idNo(userRealInfo.getCertificateNo())
                .uName(userRealInfo.getUname())
                .token(repaymentSubmit.getSeqNo())
                .uid(ParameterThreadLocal.getUid())
                .scene(SignCardSceneEnum.REPAY)
                .build();
        vCodeService.verifyVCode(validVCodeReq);
    }

    private void setOtherInfo(RepaySubmitResp resp, TransResult result) {
        Preconditions.checkNotNull(result);
        if (TransResultStatus.FAILED.equals(result.getResult())) {
            resp.setStatus(RepaymentResultType.REPAY_FAILED);
            if (StringUtils.isBlank(result.getMessage())) {
                resp.setMessage("还款失败");
            } else {
                resp.setMessage(result.getMessage());
            }
        }
        if (TransResultStatus.UNKNOWN.equals(result.getResult()) || TransResultStatus.PROCESSING.equals(result.getResult())) {
            resp.setStatus(RepaymentResultType.REPAY_PAYING);
            resp.setMessage(result.getMessage());
        }
        if (TransResultStatus.SUCCESS.equals(result.getResult())) {
            resp.setStatus(RepaymentResultType.REPAY_SUCCESS);
            resp.setTransSerial(result.getTransSerial());
        }
    }


    /**
     * 还款走repayengine
     *
     * @param repayBo
     */
    private TransResult repayByRepayengine(RepayBo repayBo, List<StagePlanResp> stagePlanList) {
        TransResult result = new TransResult();
        result.setResult(TransResultStatus.UNKNOWN);
        List<RepayApplySubmitReq.PayItem> payItemList = Lists.newArrayList();
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = Lists.newArrayList();
        List<String> planNoList = Lists.newArrayList();
        RepayApplySubmitReq.StagePlanItem stagePlanItem = null;
        List<String> exceedPlanList = Lists.newArrayList();
        boolean isContainLastPlan = false;
        try {
            Integer stage = pendingRepaymentService.getTotalStage(repayBo.getBank(), repayBo.getStageOrder().getOrderNo());

            for (StagePlanResp stagePlanDto : stagePlanList) {
                //无缝模式
                if (commonService.isSeamless(repayBo.getStageOrder().getBank())) {
                    BankStageOrderBo orderBo = pendingRepaymentService.getStageOrderFromBankGateway(repayBo.getStageOrder().getBank(), stagePlanDto.getOrderNo());
                    BankStagePlanBo stagePlanBo = pendingRepaymentService.getSamePlanByStageNo(stagePlanDto.getStageNo(), orderBo.getStagePlans());
                    stagePlanItem = RepayApplySubmitReq.StagePlanItem.builder()
                            .amount(stagePlanBo.getTotalAmount())
                            .orderNo(stagePlanBo.getStageOrderNo())
                            .stagePlanNo(stagePlanBo.getStagePlanNo())
                            .build();
                } else {
                    stagePlanItem = RepayApplySubmitReq.StagePlanItem.builder()
                            .amount(stagePlanDto.getLeftAmount())
                            .orderNo(stagePlanDto.getOrderNo())
                            .stagePlanNo(stagePlanDto.getStagePlanNo())
                            .build();
                }

                planNoList.add(stagePlanDto.getStagePlanNo());
                stagePlanItemList.add(stagePlanItem);
                Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanDto.getRepaymentDate())).getDays();
                //包含最后一期且无逾期数据
                if (stage.equals(stagePlanDto.getStageNo())) {
                    isContainLastPlan = true;
                }
                if (days < 0 && !isContainLastPlan) {
                    exceedPlanList.add(stagePlanDto.getStagePlanNo());
                }
            }

            commonRepayService.initStageRepaymentInfoTransLogExtend(planNoList);

            RepayApplySubmitReq.PayItem payItem = RepayApplySubmitReq.PayItem.builder()
                    .payAmount(repayBo.getTotalRepayAmount())
                    .payInstrumentNo(repayBo.getDeductDebitCard().getCardId())
                    .payType(PayType.DEBIT_CARD)
                    .build();
            payItemList.add(payItem);

            RepayApplySubmitReq repayApplySubmitReq = RepayApplySubmitReq.builder()
                    .bizSerial(repayBo.getLockSerial())
                    .payItemList(payItemList)
                    .repayAmount(repayBo.getTotalRepayAmount())
                    .repayType(RepayType.BY_STAGE_PLAN)
                    .repayWay(RepayWay.MANUAL_REPAY)
                    .stagePlanItemList(stagePlanItemList)
                    .build();
            repayApplySubmitReq.setUid(repayBo.getUser().getUid());
            repayApplySubmitReq.setRequestSource(SYSTEM);

            if (BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(repayBo.getStageOrder().getOrderNo()))) {
                if (CollectionUtils.isNotEmpty(exceedPlanList) && exceedPlanList.size() < stagePlanList.size() && !isContainLastPlan) {
                    throw new CjjClientException(ErrorResponseConstants.EXCEED_REPAY_FIRST_CODE, ErrorResponseConstants.EXCEED_REPAY_FIRST_MSG);
                }
                if (CollectionUtils.isEmpty(exceedPlanList) && isContainLastPlan) {
                    RepayTrialReq repayTrialReq = RepayTrialReq.builder()
                            .uid(ParameterThreadLocal.getUid())
                            .stagePlanNoList(planNoList)
                            .build();
                    RepayTrialResp repayTrialResp = null;
                    try {
                        repayTrialResp = loanRepayDelegator.repayInfoTrial(repayTrialReq);
                        stagePlanItemList.clear();
                        for (RepayTrialResp.PlanRepayTrial planRepayTrial : repayTrialResp.getPlanRepayTrialList()) {
                            stagePlanItem = RepayApplySubmitReq.StagePlanItem.builder()
                                    .amount(planRepayTrial.getAmount())
                                    .orderNo(repayBo.getStageOrder().getOrderNo())
                                    .stagePlanNo(planRepayTrial.getStagePlanNo())
                                    .build();
                            stagePlanItemList.add(stagePlanItem);
                        }
                    } catch (Exception e) {
                        log.warn("获取还款试算接口异常");
                    }
                    repayApplySubmitReq.setRepayAmount(repayTrialResp.getRepayAmount());
                    Map<String, String> extInfo = Maps.newHashMap();
                    extInfo.put("tag", transLogService.getBizTypeTag(repayBo.getStageOrder().getOrderNo()));
                    repayApplySubmitReq.setExtInfoMap(extInfo);
                }
            }
            // 增加场景码
            repayApplySubmitReq.setSceneCode(RepaymentSceneCode.pickSeneCode(ParameterThreadLocal.getRequestChannel()));
            RepayApplySubmitResp repayApplySubmitResp = repayengineDelegator.repaySubmit(repayApplySubmitReq);
            if (repayApplySubmitResp != null) {
                if (RepayStatus.FAILURE.equals(repayApplySubmitResp.getStatus()) || RepayStatus.INIT_ABORT.equals(repayApplySubmitResp.getStatus())) {
                    result.setResult(TransResultStatus.FAILED);
                    result.setMessage(repayApplySubmitResp.getDesc());
                    transLogService.updateTransLogStatus(repayBo.getLockSerial(), TransStatusType.PAY_FAILED, 0);
                    throw new CjjClientException(ErrorResponseConstants.REPAY_PIPELINE_INSERT_ERROR_CODE, repayApplySubmitResp.getDesc());
                } else {
                    result.setResult(TransResultStatus.PROCESSING);
                    result.setMessage("还款处理中");
                }
            } else {
                transLogService.updateTransLogStatus(repayBo.getLockSerial(), TransStatusType.PAY_FAILED, 0);
                throw new CjjClientException(ErrorResponseConstants.REPAY_PIPELINE_INSERT_ERROR_CODE, ErrorResponseConstants.REPAY_PIPELINE_INSERT_ERROR_MSG);
            }
        } catch (Exception e) {
            if (e.getCause() instanceof SocketTimeoutException) {
                result.setResult(TransResultStatus.PROCESSING);
                result.setMessage("还款处理中");
            } else {
                result.setResult(TransResultStatus.FAILED);
                result.setMessage("还款失败");
                transLogService.updateTransLogStatus(repayBo.getLockSerial(), TransStatusType.PAY_FAILED, 0);
                throw new CjjClientException(ErrorResponseConstants.REPAY_PIPELINE_INSERT_ERROR_CODE, ErrorResponseConstants.REPAY_PIPELINE_INSERT_ERROR_MSG);
            }
        }
        return result;

    }
}
