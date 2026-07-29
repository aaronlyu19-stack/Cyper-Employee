package cn.caijiajia.accountingoperation.service.impl;

import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductSubmitV2Config;
import cn.caijiajia.accountingoperation.common.bo.kuaiyu.KuaiyuFeeRepayBo;
import cn.caijiajia.accountingoperation.common.bo.kuaiyu.ManualFeeInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.*;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.common.constants.KuaiyuFeePayStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.KuaiyuFeeTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.TuominEnum;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.RepayApplySubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.TradeSubmitReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.CheckTrialResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.RepaymentTrialResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.AccountingoperationConstants;
import cn.caijiajia.accountingoperation.constant.StagePlanStatusEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.SceneCodeEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlow;
import cn.caijiajia.accountingoperation.domain.TManualFeeInfo;
import cn.caijiajia.accountingoperation.integration.RepayFeignClientProxy;
import cn.caijiajia.accountingoperation.repository.impl.ManualDeductionFlowRepository;
import cn.caijiajia.accountingoperation.service.*;
import cn.caijiajia.accountingoperation.service.impl.resolver.deduction.StagePlanResolver;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.service.resolver.deduction.IManualDeductionResolver;
import cn.caijiajia.accountingoperation.service.resolver.deduction.ResolverManager;
import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.cncharge.common.bo.req.KeFuLoanFeeReq;
import cn.caijiajia.cncharge.common.bo.resp.KeFuLoanFeeOrderResp;
import cn.caijiajia.cncharge.feignclient.ChargeRpc;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.tradeorder.common.constant.trade.TradeBizCode;
import cn.caijiajia.tradeorder.common.constant.trade.TradeBizType;
import cn.caijiajia.tradeorder.common.resp.trade.TradeSubmitResp;
import cn.caijiajia.tradeorder.feignclient.TradeorderFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.accountingoperation.constant.Constants.MANUAL_DEDUCTION_LOCK_PRE;

@Slf4j
@Service("manualDeductionService")
public class ManualDeductionServiceImpl implements IManualDeductionService {

    @Autowired
    private ManualDeductionRpcService manualDeductionRpcService;

    @Autowired
    private ManualDeductionFlowRepository manualDeductionFlowRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private TradeorderFeignClient tradeorderFeignClient;

    @Autowired
    private ChargeRpc chargeRpc;

    @Autowired
    private NewTrialService newTrialService;

    @Autowired
    private StagePlanResolver stagePlanResolver;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private CheckCommonService checkCommonService;

    @Autowired
    private RepayFeignClientProxy repayFeignClientProxy;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    private static final String FORMATTER_1 = "yyyy-MM-dd HH:mm:ss";
    private static final String FORMATTER_2 = "yyyy-MM-dd";
    private static final Set<Integer> NOT_SHOW_STATUS = Sets.newHashSet(2, 3, 6, 7);
    private static final Set<String> SHOW_STATUS = Sets.newHashSet(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.THIRD_PAYING.name());

    /**
     * {@inheritDoc}
     */
    @Override
    public RepaymentTrialOutput repaymentTrial(RepaymentTrialInput repaymentTrialInput) {

        //  根据 businessType 获取 resolver
        //  以客户端的 businessType 参数为准，如果没有则判断 billDate 参数是否为空 ? 不为空对账单进行试算 : 为空对分期计划进行试算
        String businessType = repaymentTrialInput.getBusinessType();
        if (StringUtils.isBlank(businessType)) {
            businessType = StringUtils.isNotBlank(repaymentTrialInput.getBillDate()) ?
                    Constants.RESOLVER_BILL : Constants.RESOLVER_STAGE_PLAN;
        }
        IManualDeductionResolver resolver = this.getResolver(businessType);

        // ~ 由对应的 resolver 处理试算逻辑
        RepaymentTrialOutput output = resolver.resolveRepaymentTrial(repaymentTrialInput);

        //快鱼分期加上试算服务费
        output = buildKuaiyuFee(repaymentTrialInput, repaymentTrialInput.getUid(), output);
        return output;
    }

    private RepaymentTrialOutput buildKuaiyuFee(RepaymentTrialInput repaymentTrialInput, String uid, RepaymentTrialOutput output) {
        if (AccountingOperationUtil.isJXDUser(uid)) {
            List<String> orderNoList = new ArrayList<>();
            if (output != null && CollectionUtils.isNotEmpty(output.getOrderInfoList())) {
                orderNoList = output.getOrderInfoList().stream().map(OrderInfoBo::getOrderNo).collect(Collectors.toList());
                //是为了兼容没有欠费订单，可以通过页面订单号去查询服务费
            } else if (StringUtils.isNotEmpty(repaymentTrialInput.getOrderNo())) {
                orderNoList = Arrays.asList(repaymentTrialInput.getOrderNo());
            }
            List<LoanFeeTrailBo> loanFeeTrailBoList = new ArrayList<>();
            if (CollectionUtils.isEmpty(orderNoList)) {
                return null;
            }
            String orderNo = orderNoList.get(0);

            List<CardBo> cardBos = manualDeductionRpcService.getLoanFeeCardList(uid, orderNo);
            List<KeFuLoanFeeOrderResp> loanFeeOrderV2 = chargeRpc.getLoanFeeOrderV2(KeFuLoanFeeReq.builder().userId(uid).orderNo(orderNo).build());
            List<ManualFeeInfo> manualFeeInfos = Lists.newArrayList();
            buildManualFeeInfos(cardBos, loanFeeOrderV2, manualFeeInfos);

            orderNoList.forEach(item -> {
                KeFuLoanFeeOrderResp loanFeeOrderResp = manualDeductionRpcService.getLoanFeeTrailList(item, uid);
                if (loanFeeOrderResp != null && Constants.Status.getLoanFeeStatusDetailMap().get(loanFeeOrderResp.getStatus()).isPageShow()) {
                    LoanFeeTrailBo loanFeeTrailBo = LoanFeeTrailBo.builder()
                            .loanFee(loanFeeOrderResp.getLoanFee())
                            .LoanFeeDefaultDebitCardNo(loanFeeOrderResp.getDefaultCardNo())
                            .loanFeePayCardList(BeanCopyUtil.listDepthCopy(cardBos, CardBo.class))
                            .orderNo(item)
                            .build();
                    loanFeeTrailBoList.add(loanFeeTrailBo);
                }
            });
            output = buildCustomerInfo(uid, output, loanFeeTrailBoList, cardBos, manualFeeInfos);
        }
        return output;
    }

    private RepaymentTrialOutput buildCustomerInfo(String uid, RepaymentTrialOutput output, List<LoanFeeTrailBo> loanFeeTrailBoList, List<CardBo> cardBos, List<ManualFeeInfo> manualFeeInfos) {
        if (output == null) {
            output = new RepaymentTrialOutput();
        }

        CustomerResp customerResp = manualDeductionRpcService.getCustomerByUid(uid);
        if (customerResp != null) {
            output.setCustomerNo(customerResp.getCustomerNo());
            output.setName(customerResp.getName());
            output.setIdentificationNo(workOrderCommonService.desensitization(customerResp.getIdentificationNo(), TuominEnum.IDCARD));
            output.setMobile(workOrderCommonService.desensitization(customerResp.getMobile(), TuominEnum.MOBILE));
            buildManualFeeInfosV2(manualFeeInfos, customerResp);
        }
        output.setLoanFeeTrailList(loanFeeTrailBoList);
        output.setManualFeeInfos(manualFeeInfos);
        output.setDebitCardList(cardBos);
        return output;
    }

    private void buildManualFeeInfosV2(List<ManualFeeInfo> manualFeeInfos, CustomerResp customerResp) {
        if (CollectionUtils.isEmpty(manualFeeInfos)) {
            return;
        }
        manualFeeInfos.forEach(v -> {
            v.setCustomerNo(customerResp.getCustomerNo());
            v.setName(customerResp.getName());
            v.setIdNo(workOrderCommonService.desensitization(customerResp.getIdentificationNo(), TuominEnum.IDCARD));
            v.setMobile(workOrderCommonService.desensitization(customerResp.getMobile(), TuominEnum.MOBILE));
        });

    }

    private void buildManualFeeInfos(List<CardBo> cardBos, List<KeFuLoanFeeOrderResp> loanFeeOrderV2, List<ManualFeeInfo> manualFeeInfos) {
        DateTimeFormatter formatter2 = DateTimeFormat.forPattern(FORMATTER_2);
        DateTimeFormatter formatter1 = DateTimeFormat.forPattern(FORMATTER_1);
        if (CollectionUtils.isNotEmpty(loanFeeOrderV2)) {
            loanFeeOrderV2.forEach(v -> {
                if (NOT_SHOW_STATUS.contains(v.getStatus())) {
                    return;
                }
                ManualFeeInfo manualFeeInfo = new ManualFeeInfo();
                manualFeeInfo.setUid(v.getUserId());
                manualFeeInfo.setAmount(v.getLoanFee());
                manualFeeInfo.setBizSerial(v.getLoanFeeNo());
                manualFeeInfo.setDeductCard(v.getDefaultCardNo());
                manualFeeInfo.setOrderNo(v.getOrderNo());
                manualFeeInfo.setStage(v.getStageNo());
                manualFeeInfo.setStatus(transToKuaiyuFeeStatus(v.getStatus()));
                manualFeeInfo.setFeeType(transToKuaiyuFeeType(v.getFeeType()));
                manualFeeInfo.setBank(v.getAssetBank());
                manualFeeInfo.setLoanFeePayCardList(BeanCopyUtil.listDepthCopy(cardBos, CardBo.class));
                DateTime dateTime = DateTime.parse(v.getLoanFeeCreatedTime(), formatter1);
                DateTime parse = DateTime.parse(dateTime.toString(FORMATTER_2), formatter2);
                manualFeeInfo.setLoanFeeCreatedTime(parse.toDate());
                manualFeeInfos.add(manualFeeInfo);

            });

        }
    }

    /**
     * 费用种类 1-服务费，2-担保费
     *
     * @param feeType
     * @return
     */
    private String transToKuaiyuFeeType(Integer feeType) {

        switch (feeType) {
            case 1:
                return KuaiyuFeeTypeEnum.SERVICE_FEE.name();
            case 2:
                return KuaiyuFeeTypeEnum.WARRANTY_FEE.name();
            default:
                return KuaiyuFeeTypeEnum.OTHER.name();
        }
    }

    /**
     * * 扣费状态
     * 1-服务费初始化，
     * 2-服务费扣费中，
     * 3-服务费扣费成功，
     * 4-服务费扣费失败，
     * 5-当天扣费失败，
     * 6-线下还款成功，
     * 7-扣费处理中
     *
     * @param status
     * @return
     */
    private String transToKuaiyuFeeStatus(int status) {
        switch (status) {
            case 1:
                return KuaiyuFeePayStatusEnum.INIT.name();
            case 2:
                return KuaiyuFeePayStatusEnum.PAYING_SERVICE.name();
            case 3:
                return KuaiyuFeePayStatusEnum.SUCCESS.name();
            case 4:
                return KuaiyuFeePayStatusEnum.FAIL.name();
            case 5:
                return KuaiyuFeePayStatusEnum.FAIL_TODAY.name();
            case 6:
                return KuaiyuFeePayStatusEnum.SUCCESS_OFFLINE.name();
            case 7:
                return KuaiyuFeePayStatusEnum.PAYING_FEE.name();
            default:
                return KuaiyuFeePayStatusEnum.OTHER.name();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void manualDeduction(ManualDeductionInput manualDeductionInput) {
        manualDeductCommonService.checkManualDeductTime(null);
        if (manualDeductionInput.getDeductAmount() == null || manualDeductionInput.getDeductAmount() <= 0) {
            throw new CjjClientException(12001, "扣款金额必须大于0");
        }
        String lockKey = MANUAL_DEDUCTION_LOCK_PRE+manualDeductionInput.getOrderNo();
        try {
            distributedLock.lock(lockKey);

            if (manualDeductionInput.getNewFlag()) {
                log.info("来自新试算的查询{}", manualDeductionInput.getStagePlanNoList());
            }
            buildInputUid(manualDeductionInput);
            checkKuaiyuFee(manualDeductionInput);
            checkNotAllowManualDeductBank(manualDeductionInput);
            //试算服务费扣款
            if (Constants.TRAIL_LOAN_FEE.equals(manualDeductionInput.getBusinessType())) {
                //处理扣款
                dealLoanFeeDeduction(manualDeductionInput);
                //保存数据
                this.saveLoanFeeDeductionRequest(manualDeductionInput);
                return;
            }

            TradeSubmitReq tradeSubmitReq;
            Map<String, Boolean> orderNoTrialMap = manualDeductionInput.getOrderNoTrialMap();
            Boolean aBoolean;
            if (Objects.isNull(orderNoTrialMap)) {
                aBoolean = false;
            } else {
                aBoolean = orderNoTrialMap.get(manualDeductionInput.getOrderNo());
            }
            if (Objects.isNull(aBoolean)) {
                aBoolean = false;
            }
            if (aBoolean) {
                log.info("人工扣款该订单号【{}】属于试算查询", manualDeductionInput.getOrderNo());
                RepayTrialResp repayTrialResp = newTrialService.buildDeductRouteNewTrial(manualDeductionInput);
                log.info("人工扣款再次试算，返回值{}", JSONObject.toJSONString(repayTrialResp));
                if (!Objects.isNull(repayTrialResp)) {
                    if (manualDeductionInput.getDeductAmount().intValue() != repayTrialResp.getRepayAmount()) {
                        throw new CjjClientException(12001, "两次试算金额不一致，请核对");
                    }
                    tradeSubmitReq = transToTradeSubmitReqWithRepayTrialResp(repayTrialResp, manualDeductionInput);
                } else {
                    RepaymentTrialInput repaymentTrialInput = new RepaymentTrialInput();
                    repaymentTrialInput.setUid(manualDeductionInput.getUid());
                    repaymentTrialInput.setOrderNo(manualDeductionInput.getOrderNo());
                    StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(StageOrdersReq.builder()
                            .orderNo(Lists.newArrayList(manualDeductionInput.getOrderNo()))
                            .includePlan(true).build());
                    if (!Objects.isNull(stageOrdersResp) && CollectionUtils.isNotEmpty(stageOrdersResp.getOrdersInfoList())) {
                        OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
                        ordersInfo.getPlanInfoList().removeIf(v -> !manualDeductionInput.getStagePlanNoList().contains(v.getStagePlanNo()));
                        RepaymentTrialOutput repaymentTrialOutput = stagePlanResolver.buildTrialOutput(repaymentTrialInput, Lists.newArrayList(ordersInfo), null);
                        log.info("该订单试算查询走新逻辑，但是实际扣款时走的是老逻辑试算，其中转化后：{}", JSONObject.toJSONString(repaymentTrialOutput));
                        manualDeductionInput.setDeductAmount(repaymentTrialOutput.getLeftAmount());
                        tradeSubmitReq = convertParameter(manualDeductionInput);
                        if (tradeSubmitReq == null) {
                            throw new CjjClientException(12001, "转化tradeOrder参数失败，请联系开发人员");
                        }

                    } else {
                        log.warn("查找不到该订单信息{}", manualDeductionInput.getOrderNo());
                        throw new CjjClientException(12001, "查找不到该订单信息，请核对");
                    }
                }
            } else {
                tradeSubmitReq = convertParameter(manualDeductionInput);
            }

            RepayApplySubmitReq repayApplySubmitReq = JSON.parseObject(tradeSubmitReq.getTradeInfo(), RepayApplySubmitReq.class);
            checkTrialAmount(manualDeductionInput, repayApplySubmitReq.getStagePlanItemList());

            //uid灰度控制逻辑切换
            if(getOpenSwitch(manualDeductionInput.getUid())) {
                cn.caijiajia.repayengine.common.req.RepayApplySubmitReq repayApplySubmitReqV2 = transToRepayEngineSubmitReq(repayApplySubmitReq);
                RepayApplySubmitResp repayApplySubmitRespV2 = repayFeignClientProxy.repayApply(repayApplySubmitReqV2);
                manualDeductionInput.setSubmitTradeNo(repayApplySubmitRespV2.getRepayApplyNo());
                if (!Objects.isNull(repayApplySubmitRespV2.getStatus())) {
                    manualDeductionInput.setHandleStatus(repayApplySubmitRespV2.getStatus().name());
                }
                manualDeductionInput.setBizSerial(repayApplySubmitRespV2.getBizSeries());
                //通过指定updateBy来区分新老逻辑
                manualDeductionInput.setCaller(Constants.OPERATOR_OLD_DEDUCT);
            } else {
                cn.caijiajia.tradeorder.common.req.trade.TradeSubmitReq submitReq = transToTradeSubmitReq(tradeSubmitReq);
                TradeSubmitResp tradeSubmitResp = tradeorderFeignClient.tradeSubmit(submitReq);
                manualDeductionInput.setSubmitTradeNo(tradeSubmitResp.getSubmitTradeNo());
                if (!Objects.isNull(tradeSubmitResp.getHandleStatus())) {
                    manualDeductionInput.setHandleStatus(tradeSubmitResp.getHandleStatus().name());
                }
                manualDeductionInput.setBizSerial(tradeSubmitReq.getBizSerial());
            }

            manualDeductionInput.setUid(tradeSubmitReq.getUid());
            manualDeductionInput.setDeductDetail(JSON.toJSONString(tradeSubmitReq));
            manualDeductionInput.setDeductAmount(tradeSubmitReq.getAmount());
            manualDeductionInput.setDeductCardId(tradeSubmitReq.getCardId());
            this.saveDeductionRequest(manualDeductionInput);
        }finally {
            distributedLock.unlock(lockKey);
        }
    }


    /**
     * 老人工扣款 - 新老逻辑开关
     * openSwitch:0-关闭，1-打开
     * 开关关闭状态下，grayUids生效
     * @return
     */
    public boolean getOpenSwitch(String uid) {
        ManualDeductSubmitV2Config manualDeductV2 = configs.getManualDeductV2();
        boolean openSwitch = false;
        if(manualDeductV2.getOpenSwitch() == 1) {
            openSwitch = true;
        }

        if(StringUtils.isNotEmpty(uid) && manualDeductV2.getOpenSwitch() != 1) {
            for(String grayUid : manualDeductV2.getGrayUids()) {
                if(uid.startsWith(grayUid)) {
                    openSwitch = true;
                    break;
                }
            }
        }
        return openSwitch;
    }

    private TradeSubmitReq transToTradeSubmitReqWithRepayTrialResp(RepayTrialResp repayTrialResp, ManualDeductionInput manualDeductionInput) {
        final String bizSerial = UUID.randomUUID().toString();
        RepayApplySubmitReq repayApplySubmitReq = buildTradeInfo(repayTrialResp, manualDeductionInput, bizSerial);
        // 构建 tradeorder 扣款提交的请求对象
        // 扩展字段增加扣款类型  全额扣款 or 部分扣款
        Map<String, String> extInfoMap = Maps.newHashMapWithExpectedSize(4);
        String value = manualDeductionInput.getAllocationTag() ? Constants.MANUAL_PARTIAL_DEDUCT : Constants.MANUAL_DEDUCT_ALL;
        extInfoMap.put(Constants.MANUAL_DEDUCT_TYPE, value);
        String payInstrumentNo = repayApplySubmitReq.getPayItemList().get(0).getPayInstrumentNo();
        return TradeSubmitReq.builder()
                .uid(repayTrialResp.getUid())
                .extend(extInfoMap)
                .bizSerial(bizSerial)
                .frontBizNo(bizSerial)
                .requestSource(Constants.REQUEST_SOURCE)
                .tradeBizType(Constants.TRADE_BIZ_TYPE_REPAY)
                .tradeBizCode(Constants.TRADE_BIZ_CODE_REPAY_MANUAL_DEDUCT)
                .amount(manualDeductionInput.getDeductAmount())
                .tradeInfo(JSONObject.toJSONString(repayApplySubmitReq))
                .cardId(payInstrumentNo)
                .build();
    }


    private RepayApplySubmitReq buildTradeInfo(RepayTrialResp repayTrialResp, ManualDeductionInput manualDeductionInput, String bizSerial) {
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = Lists.newArrayList();
        repayTrialResp.getPlanRepayTrialList().forEach(v -> {
            RepayApplySubmitReq.StagePlanItem stagePlanItem = RepayApplySubmitReq.StagePlanItem.builder()
                    .orderNo(v.getStageOrderNo())
                    .stagePlanNo(v.getStagePlanNo())
                    .amount(v.getPlanRepayAmount()).build();
            stagePlanItems.add(stagePlanItem);
        });

        //调用新试算增加参数
        String value = manualDeductionInput.getAllocationTag()
                ? Constants.MANUAL_PARTIAL_DEDUCT : Constants.MANUAL_DEDUCT_ALL;

        // 构建 repayengine 扣款的请求对象，由 tradeorder 使用此参数去调用 repayengine
        RepayApplySubmitReq repayApplySubmitReq = RepayApplySubmitReq.builder()
                .uid(repayTrialResp.getUid())
                .bizSerial(bizSerial)
                .requestSource(Constants.REQUEST_SOURCE)
                .repayType(RepayType.BY_STAGE_PLAN.toString())
                .repayWay(RepayWay.MANUAL_DEDUCT.toString())
                .repayAmount(manualDeductionInput.getDeductAmount())
                .extInfoMap(ImmutableMap.of(Constants.MANUAL_DEDUCT_TYPE, value))
                .build();

        repayApplySubmitReq.setStagePlanItemList(stagePlanItems);
        // 查询扣款卡的卡号
        String cardNo = manualDeductionInput.getDeductCardId();
        String uid = manualDeductionInput.getUid();
        Integer payAmount = manualDeductionInput.getDeductAmount();

        if (StringUtils.isBlank(cardNo)) {
            cardNo = manualDeductionRpcService.getDebitCardNo(uid, manualDeductionInput.getDeductCardId());
            if (StringUtils.isBlank(cardNo)) {
                throw new CjjClientException(422, Constants.Error.Client.INVALID_CARD_INFO);
            }
        }
        // 构建支付信息列表，将支付信息存入 repayApplySubmitReq
        List<RepayApplySubmitReq.PayItem> payItemList = Lists.newArrayListWithExpectedSize(1);
        RepayApplySubmitReq.PayItem payItem = new RepayApplySubmitReq.PayItem();
        payItem.setPayInstrumentNo(cardNo);
        payItem.setPayAmount(payAmount);
        payItemList.add(payItem);
        repayApplySubmitReq.setPayItemList(payItemList);
        return repayApplySubmitReq;
    }

    /**
     * 老人工扣-老逻辑tradeorder请求组装
     * @param tradeSubmitReq
     * @return
     */
    private cn.caijiajia.tradeorder.common.req.trade.TradeSubmitReq transToTradeSubmitReq(TradeSubmitReq tradeSubmitReq) {
        cn.caijiajia.tradeorder.common.req.trade.TradeSubmitReq submitReq = new cn.caijiajia.tradeorder.common.req.trade.TradeSubmitReq();
        BeanUtils.copyProperties(tradeSubmitReq, submitReq);
        submitReq.setTradeBizType(EnumUtils.getEnum(TradeBizType.class, tradeSubmitReq.getTradeBizType()));
        submitReq.setTradeBizCode(EnumUtils.getEnum(TradeBizCode.class, tradeSubmitReq.getTradeBizCode()));
        return submitReq;
    }

    /**
     * 老人工扣-新逻辑repayengine请求组装
     * @param repayengineSubmitReq
     * @return
     */
    private cn.caijiajia.repayengine.common.req.RepayApplySubmitReq transToRepayEngineSubmitReq(RepayApplySubmitReq repayengineSubmitReq) {
        cn.caijiajia.repayengine.common.req.RepayApplySubmitReq submitReq = new cn.caijiajia.repayengine.common.req.RepayApplySubmitReq();
        BeanUtils.copyProperties(repayengineSubmitReq, submitReq);
        submitReq.setRepayType(RepayType.valueOf(repayengineSubmitReq.getRepayType()));
        submitReq.setRepayWay(RepayWay.valueOf(repayengineSubmitReq.getRepayWay()));
        submitReq.setSceneCode(SceneCodeEnum.not_usr_mdt_old.name());
        return submitReq;
    }

    private void buildInputUid(ManualDeductionInput manualDeductionInput) {
        String uid = getUidByInput(manualDeductionInput);
        manualDeductionInput.setUid(uid);
    }

    private void checkKuaiyuFee(ManualDeductionInput manualDeductionInput) {
        if (CollectionUtils.isNotEmpty(manualDeductionInput.getManualFeeInfos())) {
            return;
        }
        KuaiyuFeeRepayBo kuaiyuFeeRepayBo = transToKuaiyuFeeRepayBo(manualDeductionInput);
        workOrderCommonService.checkKuaiyuFee(kuaiyuFeeRepayBo);
    }

    private KuaiyuFeeRepayBo transToKuaiyuFeeRepayBo(ManualDeductionInput manualDeductionInput) {
        return KuaiyuFeeRepayBo.builder()
                .orderNo(manualDeductionInput.getOrderNo())
                .stageNos(manualDeductionInput.getStageNos())
                .uid(manualDeductionInput.getUid())
                .build();
    }

    private void checkNotAllowManualDeductBank(ManualDeductionInput manualDeductionInput) {
        StageOrdersReq stageOrdersReq = StageOrdersReq.builder()
                .orderNo(Lists.newArrayList(manualDeductionInput.getOrderNo()))
                .build();
        StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(stageOrdersReq);
        if (Objects.isNull(stageOrdersResp)) {
            throw new CjjClientException(12001, "根据订单号找不到对应订单信息");
        }
        OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
        if (configs.getNotAllowManualDeductBank().contains(ordersInfo.getBank())) {
            throw new CjjClientException(12001, String.format("该资方[%s]不允许人工还款，请核对", ordersInfo.getBank()));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ManualDeductionQueryOutput manualDeductionQuery(ManualDeductionQueryInput manualDeductionQueryInput) {

        if (manualDeductionQueryInput == null) {
            log.warn("Accept the manual deduction query request, but the request parameter is empty");
            return null;
        }

        // ~ Obtain the UID field
        final String uid = this.manualDeductionRpcService.getUidByTrialInputItems(
                this.modelMapper.map(manualDeductionQueryInput, RepaymentTrialInput.class));
        manualDeductionQueryInput.setUid(uid);
        if (StringUtils.isBlank(uid)) {
            return null;
        }

        // ~ 为账单类型的查询生成特殊格式的订单号
        String billDate = manualDeductionQueryInput.getBillDate();
        if (StringUtils.isNotBlank(billDate)) {
            manualDeductionQueryInput.setOrderNo(Constants.RESOLVER_BILL + Constants.Mark.DOLLAR + billDate);
        }

        // ~ 转换 cardNo => cardId
        String cardNo = manualDeductionQueryInput.getCardNo();
        String cardId = null;
        if (StringUtils.isNotBlank(cardNo)) {
            CardVo cardVo = this.manualDeductionRpcService.getCardVoByCardNo(cardNo);
            if (cardVo != null) {
                cardId = cardVo.getCardId();
            }
        }
        manualDeductionQueryInput.setCardId(cardId);
        if (StringUtils.isBlank(cardId)) {
            manualDeductionQueryInput.setCardNo(StringUtils.EMPTY);
        }

        // ~ 查询扣款记录
        PageInfo<ManualDeductionFlow> pageInfo =
                this.manualDeductionFlowRepository.listByQueryItems(manualDeductionQueryInput);
        if (pageInfo == null) {
            return null;
        }

        // ~ 转换数据格式
        List<ManualDeductionQueryBo> manualDeductionQueryBoList = this.convertResponse(manualDeductionQueryInput, pageInfo.getList());
        return new ManualDeductionQueryOutput(pageInfo.getPageNum(), pageInfo.getPageSize(),
                pageInfo.getTotal(), manualDeductionQueryBoList);
    }

    @Override
    public void buildTuominResp(RepaymentTrialResp repaymentTrialResp) {
        repaymentTrialResp.setIdentificationNo(workOrderCommonService.desensitization(repaymentTrialResp.getIdentificationNo(), TuominEnum.IDCARD));
        repaymentTrialResp.setMobile(workOrderCommonService.desensitization(repaymentTrialResp.getMobile(), TuominEnum.MOBILE));
        repaymentTrialResp.setDefaultDebitCardNo(workOrderCommonService.desensitization(repaymentTrialResp.getDefaultDebitCardNo(), TuominEnum.CARD_NO));
        List<LoanFeeTrailBo> loanFeeTrailList = repaymentTrialResp.getLoanFeeTrailList();
        if (CollectionUtils.isNotEmpty(loanFeeTrailList)) {
            loanFeeTrailList.forEach(v -> {
                v.setLoanFeeDefaultDebitCardNo(workOrderCommonService.desensitization(v.getLoanFeeDefaultDebitCardNo(), TuominEnum.CARD_NO));
                List<CardBo> loanFeePayCardList = v.getLoanFeePayCardList();
                buildCardNoTuomin(loanFeePayCardList);
            });

        }
        List<ManualFeeInfo> manualFeeInfos = repaymentTrialResp.getManualFeeInfos();
        if (CollectionUtils.isNotEmpty(manualFeeInfos)) {
            manualFeeInfos.forEach(v -> {
                v.setMobile(workOrderCommonService.desensitization(v.getMobile(), TuominEnum.MOBILE));
                v.setIdNo(workOrderCommonService.desensitization(v.getIdNo(), TuominEnum.IDCARD));
                List<CardBo> loanFeePayCardList = v.getLoanFeePayCardList();
                buildCardNoTuomin(loanFeePayCardList);
            });

        }
        List<CardBo> debitCardList = repaymentTrialResp.getDebitCardList();
        buildCardNoTuomin(debitCardList);

    }

    @Override
    public void filterStatusResp(RepaymentTrialResp repaymentTrialResp, String calType) {
        List<OrderInfoBo> orderInfoList = repaymentTrialResp.getOrderInfoList();
        if (CollectionUtils.isNotEmpty(orderInfoList)) {
            orderInfoList.forEach(v -> {
                List<OrderInfo.PlanInfo> planInfoList = v.getPlanInfoList();
                if (CollectionUtils.isNotEmpty(planInfoList)) {
                    for (OrderInfo.PlanInfo k : planInfoList) {
                        if (StringUtils.equals(StagePlanStatusEnum.THIRD_PAYING.name(), k.getLendStatus())) {
                            v.setGrayFlag(true);
                            break;
                        } else if (StringUtils.equals(StagePlanStatusEnum.LENDING.name(), k.getLendStatus())) {
                            v.setGrayFlag(false);
                        }
                    }
                }
            });
            orderInfoList.forEach(v -> v.getPlanInfoList().removeIf(k -> !SHOW_STATUS.contains(k.getLendStatus())));
            orderInfoList.removeIf(v -> CollectionUtils.isEmpty(v.getPlanInfoList()));
            if (CollectionUtils.isEmpty(orderInfoList)) {
                return;
            }

        }
    }

    @Override
    public CheckTrialResp checkTrialResp(ManualDeductionInput manualDeductionInput) {
        OrdersInfo ordersInfo = getOrdersInfo(manualDeductionInput);
        //甜橙渠道订单过滤
        if (configs.getManualDeductConfigBo().getUnSupportChannel().contains(ordersInfo.getChannel())) {
            throw new CjjClientException(12001, String.format("该渠道[%s]订单请去新人工扣款界面操作!", ordersInfo.getChannel()));
        }
        ordersInfo.getPlanInfoList().removeIf(v -> !manualDeductionInput.getStagePlanNoList().contains(v.getStagePlanNo()));
        Map<String, OrdersInfo> orderMap = new HashMap<>();
        orderMap.put(ordersInfo.getOrderNo(), ordersInfo);
        List<String> checkBanks = configs.getManualDeductionCheckBanks();
        checkBanks = checkBanks == null ? Collections.emptyList() : checkBanks;
        checkCommonService.partialRepaymentCheck(orderMap, manualDeductionInput.getDeductAmount(), checkBanks, RepayWay.MANUAL_DEDUCT);

        CheckTrialResp checkTrialResp = CheckTrialResp.builder().isShowTrialFlag(false).build();
        Boolean aBoolean = manualDeductionInput.getOrderNoTrialMap().get(manualDeductionInput.getOrderNo());
        if (Objects.isNull(aBoolean) || !aBoolean) {
            return checkTrialResp;
        }
        if (!newTrialService.isEarlySettlementFlag(ordersInfo)&&!BankEnum.CCICBANK.name().equals(ordersInfo.getBank())) {
            RepaymentTrialInput repaymentTrialInput = new RepaymentTrialInput();
            repaymentTrialInput.setUid(manualDeductionInput.getUid());
            repaymentTrialInput.setOrderNo(manualDeductionInput.getOrderNo());
            RepaymentTrialOutput repaymentTrialOutput = stagePlanResolver.buildTrialOutput(repaymentTrialInput, Lists.newArrayList(ordersInfo), null);
            log.info("该订单试算查询走新逻辑，但是实际扣款时走的是老逻辑试算，其中转化后：{}", JSONObject.toJSONString(repaymentTrialOutput));
            checkTrialResp.setIsShowTrialFlag(true);
            checkTrialResp.setDeductAmount(repaymentTrialOutput.getLeftAmount());
            checkTrialResp.setLeftFee(repaymentTrialOutput.getLeftFee());
            checkTrialResp.setDeductAmt(repaymentTrialOutput.getLeftAmount());
            checkTrialResp.setLeftPrincipal(repaymentTrialOutput.getLeftPrincipal());
            checkTrialResp.setLeftWarrantyFee(repaymentTrialOutput.getLeftWarranty());
            return checkTrialResp;
        }
        return checkTrialResp;
    }

    private OrdersInfo getOrdersInfo(ManualDeductionInput manualDeductionInput) {
        StageOrdersReq stageOrdersReq = StageOrdersReq.builder()
                .orderNo(Lists.newArrayList(manualDeductionInput.getOrderNo()))
                .includePlan(true)
                .build();
        StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(stageOrdersReq);
        if (Objects.isNull(stageOrdersResp) || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
            throw new CjjClientException(12001, "根据订单号找不到对应订单信息");
        }
        List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
        return ordersInfoList.get(0);
    }

    private void buildCardNoTuomin(List<CardBo> debitCardList) {
        if (CollectionUtils.isEmpty(debitCardList)) {
            return;
        }
        debitCardList.forEach(v -> {
            v.setCardNo(workOrderCommonService.desensitization(v.getCardNo(), TuominEnum.CARD_NO));
            v.setMobile(workOrderCommonService.desensitization(v.getMobile(), TuominEnum.MOBILE));
        });
    }

    private IManualDeductionResolver getResolver(String businessType) {

        if (StringUtils.isBlank(businessType)) {
            businessType = Constants.RESOLVER_STAGE_PLAN;
        }

        IManualDeductionResolver resolver = ResolverManager.getResolver(businessType);
        if (resolver == null) {
            log.info("Cannot find the matched manual deduction resolver for business type: {}", businessType);
            throw new CjjClientException(422, Constants.Error.Client.INVALID_BUSINESS_TYPE);
        }

        return resolver;
    }

    /**
     * submit接口传入的金额（实际是trial接口的的）与该次试算金额的校验
     *
     * @param manualDeductionInput
     * @param allocateStagePlanList
     */
    private void checkTrialAmount(ManualDeductionInput manualDeductionInput, List<RepayApplySubmitReq.StagePlanItem> allocateStagePlanList) {
        long targetAmount = allocateStagePlanList.stream().mapToLong(RepayApplySubmitReq.StagePlanItem::getAmount).sum();
        if (targetAmount != manualDeductionInput.getDeductAmount()) {
            throw new CjjClientException(12001, String.format("页面传入金额[%d]与试算金额[%d]不一致，请核对", manualDeductionInput.getDeductAmount(), targetAmount));
        }
    }

    /**
     * <p>Convert the parameters of the "AO" system "Manual Deduction"
     * to the parameters required for the "tradeorder" system "Manual
     * Deduction".</p>
     *
     * @param manualDeductionInput Parameters that the "Manual Deduction" of the
     *                             "tradeorder" system needed.
     * @return {@linkplain TradeSubmitReq} instance.
     */
    private TradeSubmitReq convertParameter(ManualDeductionInput manualDeductionInput) {
//        String uid = getUidByInput(manualDeductionInput);
//        manualDeductionInput.setUid(uid);

// ~ 构建 tradeorder 扣款提交的请求对象
        final String bizSerial = UUID.randomUUID().toString();
        TradeSubmitReq.TradeSubmitReqBuilder tradeSubmitReqBuilder = TradeSubmitReq.builder()
                .uid(manualDeductionInput.getUid())
                .bizSerial(bizSerial).frontBizNo(bizSerial)
                .requestSource(Constants.REQUEST_SOURCE)
                .tradeBizType(Constants.TRADE_BIZ_TYPE_REPAY)
                .tradeBizCode(Constants.TRADE_BIZ_CODE_REPAY_MANUAL_DEDUCT)
                .amount(manualDeductionInput.getDeductAmount());
        manualDeductionInput.setBizSerial(bizSerial);

        // ~ 构建 tradeorder 下游扣款系统的请求对象
        IManualDeductionResolver resolver = this.getResolver(manualDeductionInput.getBusinessType());
        tradeSubmitReqBuilder = resolver.resolveManualDeduction(tradeSubmitReqBuilder, manualDeductionInput);

        return tradeSubmitReqBuilder.build();
    }

    /**
     * <p>Save the current "Manual Deduction" request,
     * as a deduction flow record.</p>
     *
     * @param manualDeductionInput Current "Manual Deduction" service input parameters
     */
    private void saveDeductionRequest(ManualDeductionInput manualDeductionInput) {

        // ~ Init a new deduction flow record
        ManualDeductionFlow manualDeductionFlow = this.manualDeductionRpcService.newManualDeductionFlow();
        buidAndSaveManualDeductionFlow(manualDeductionInput, manualDeductionFlow);
    }

    /**
     * 将数据库中的扣款记录列表转换为扣款查询页面所需要的数据格式
     */
    private List<ManualDeductionQueryBo> convertResponse(
            ManualDeductionQueryInput manualDeductionQueryInput, List<ManualDeductionFlow> manualDeductionFlows) {

        if (CollectionUtils.isEmpty(manualDeductionFlows)) {
            return Collections.emptyList();
        }

        List<ManualDeductionQueryBo> manualDeductionQueryBoList =
                Lists.newArrayListWithExpectedSize(manualDeductionFlows.size());
        final String cardNo = manualDeductionQueryInput.getCardNo();

        manualDeductionFlows.forEach(manualDeductionFlow -> {

            ManualDeductionQueryBo manualDeductionQueryBo = new ManualDeductionQueryBo();

            // ~ 被扣款用户
            String uid = manualDeductionFlow.getUid();
            UserApplyInfoResp userInfo = this.manualDeductionRpcService.getUserInfo(uid);

            if (userInfo != null) {
                manualDeductionQueryBo.setUid(userInfo.getUid());
                manualDeductionQueryBo.setName(userInfo.getName());
                manualDeductionQueryBo.setMobile(workOrderCommonService.desensitization(userInfo.getMobile(), TuominEnum.MOBILE));
                manualDeductionQueryBo.setIdentificationNo(workOrderCommonService.desensitization(userInfo.getIdentificationNo(), TuominEnum.IDCARD));
            } else {
                log.warn("[Data Exception] Cannot get the user info by given uid: {}", uid);
            }

            // ~ 常规信息
            manualDeductionQueryBo.setOrderNo(manualDeductionFlow.getOrderNo());
            manualDeductionQueryBo.setOperator(manualDeductionFlow.getCreatedBy());
            manualDeductionQueryBo.setDeductionAmount(manualDeductionFlow.getDeductAmount());
            manualDeductionQueryBo.setMessage(manualDeductionFlow.getStatusDesc());

            // ~ 扣款卡卡号
            if (StringUtils.isNotBlank(cardNo)) {
                manualDeductionQueryBo.setCardNo(workOrderCommonService.desensitization(cardNo, TuominEnum.CARD_NO));
            } else {
                CardVo cardVo = this.manualDeductionRpcService.getCardVoByCardId(manualDeductionFlow.getDeductCard());
                if (cardVo != null) {
                    manualDeductionQueryBo.setCardNo(workOrderCommonService.desensitization(cardVo.getCardNo(), TuominEnum.CARD_NO));
                    manualDeductionQueryBo.setBankName(cardVo.getBankName());
                }
            }

            // ~ 扣款发起的日期 & 时间
            Date deductionDate = manualDeductionFlow.getCreatedAt();
            manualDeductionQueryBo.setDeductionDate(DateUtil.convert2Str(deductionDate, Constants.DATE_FORMAT_SHORT));
            manualDeductionQueryBo.setDeductionTime(DateUtil.convert2Str(deductionDate, Constants.TIME_FORMAT));

            // ~ 扣款状态
            Constants.Status.StatusDetail statusDetail =
                    Constants.Status.getStatusDetailMap().get(manualDeductionFlow.getStatus());
            if (statusDetail != null) {
                manualDeductionQueryBo.setDeductionStatus(statusDetail.getDesc());
            } else {
                log.warn("[Data Exception] Invalid deduction status: {}", manualDeductionFlow.getStatus());
            }

            manualDeductionQueryBoList.add(manualDeductionQueryBo);
        });

        return manualDeductionQueryBoList;
    }

    private void dealLoanFeeDeduction(ManualDeductionInput manualDeductionInput) {

        checkKuaiyuFeeStatus(manualDeductionInput.getManualFeeInfos());

        //幂等判断
        List<ManualDeductionFlow> manualDeductionFlows = manualDeductionFlowRepository.listByUidAndOrderNo(manualDeductionInput.getUid(), manualDeductionInput.getBusinessType() + "$" + manualDeductionInput.getOrderNo());
        if (CollectionUtils.isNotEmpty(manualDeductionFlows)) {
            if (manualDeductionFlows.stream().anyMatch(
                    item -> Constants.Status.PROCESSING.equals(item.getStatus())
                            && Constants.CHARGE_LANSHAN.equals(item.getDeductItemType()))) {
                throw new CjjClientException(424, Constants.Error.Client.REPAYMENT_TRIAL_ALREADY_PROCESSING);
            }
        }

        String bizSerial = manualDeductionRpcService.loanFeeManualDeduction(manualDeductionInput);

        // 新的快鱼服务费存储方式
        manualDeductionFlowRepository.saveManualFeeInfo(manualDeductionInput.getManualFeeInfos(), bizSerial, Constants.Status.PROCESSING);
        manualDeductionInput.setBizSerial(bizSerial);
        String deductDetail = JSONObject.toJSONString(manualDeductionInput);
        manualDeductionInput.setDeductDetail(deductDetail.length() > 2000 ? deductDetail.substring(0, 1998) : deductDetail);
    }

    private void checkKuaiyuFeeStatus(List<ManualFeeInfo> manualFeeInfos) {
        manualFeeInfos.forEach(v -> {
            List<TManualFeeInfo> tManualFeeInfos = manualDeductionFlowRepository.queryManualFeeInfo(v.getOrderNo(), v.getStage());
            if (CollectionUtils.isEmpty(tManualFeeInfos)) {
                return;
            }
            tManualFeeInfos.forEach(k -> {
                if (StringUtils.equals(k.getStatus(), Constants.Status.PROCESSING)) {
                    throw new CjjClientException(12001, Constants.Error.Client.REPAYMENT_TRIAL_ALREADY_PROCESSING);
                }
            });
        });
    }

    private void saveLoanFeeDeductionRequest(ManualDeductionInput manualDeductionInput) {
        ManualDeductionFlow manualDeductionFlow = new ManualDeductionFlow();
        manualDeductionFlow.setStatusDesc("当前服务费人工扣款请求已提交");
        manualDeductionInput.setHandleStatus(Constants.Status.PROCESSING);
        manualDeductionFlow.setDeductItemType(Constants.CHARGE_LANSHAN);
        buidAndSaveManualDeductionFlow(manualDeductionInput, manualDeductionFlow);
    }

    private void buidAndSaveManualDeductionFlow(ManualDeductionInput manualDeductionInput, ManualDeductionFlow manualDeductionFlow) {
        manualDeductionFlow.setBizSerial(manualDeductionInput.getBizSerial());
        manualDeductionFlow.setUid(manualDeductionInput.getUid());
        manualDeductionFlow.setOrderNo(manualDeductionInput.getOrderNo());
        manualDeductionFlow.setDeductAmount(manualDeductionInput.getDeductAmount());
        manualDeductionFlow.setDeductCard(manualDeductionInput.getDeductCardId());
        manualDeductionFlow.setCreatedBy(manualDeductionInput.getOperator());
        manualDeductionFlow.setDeductDetail(StringUtils.left(manualDeductionInput.getDeductDetail(), AccountingoperationConstants.MANUAL_DEDUCT_DETAIL_MAX_SIZE));
        manualDeductionFlow.setUpdatedBy(StringUtils.isEmpty(manualDeductionInput.getCaller())?manualDeductionInput.getOperator() : manualDeductionInput.getCaller());
        manualDeductionFlow.setStatus(manualDeductionInput.getHandleStatus());

        this.manualDeductionFlowRepository.save(manualDeductionFlow);
    }

    private String getUidByInput(ManualDeductionInput manualDeductionInput) {
        if (manualDeductionInput == null) {
            return null;
        }
// ~ Convert the (customerNo || orderNo) to the uid
        final String customerNo = manualDeductionInput.getCustomerNo();
        final String orderNo = manualDeductionInput.getOrderNo();
        String uid = StringUtils.EMPTY;

        if (StringUtils.isNotBlank(customerNo)) {
            CustomerResp customerResp = this.manualDeductionRpcService.getCustomerByCustomerNo(customerNo);
            if (customerResp != null) {
                uid = customerResp.getUid();
            }
        }
        if (StringUtils.isEmpty(uid) && StringUtils.isNotBlank(orderNo) && !orderNo.startsWith(Constants.RESOLVER_BILL)) {
            OrderInfo orderInfo = this.manualDeductionRpcService.getStageOrder(orderNo);
            if (orderInfo != null) {
                uid = orderInfo.getUid();
            }
        }

        if (StringUtils.isBlank(uid)) {
            log.warn("Cannot get the uid by given customerNo: {}", customerNo);
            throw new CjjClientException(422, Constants.Error.Client.REPAYMENT_TRIAL_INVALID_USER_INFO);
        }

        return uid;
    }

    /**
     * 摩卡人工扣款下线开关检查
     */
    public void checkSwitch(){
        ManualDeductSubmitV2Config manualDeductV2 = configs.getManualDeductV2();
        String manualSwitch = manualDeductV2.getManualSwitch();
        log.info("manualSwitch = {}", manualSwitch);
        if(cn.caijiajia.accountingoperation.constant.Constants.CLOSE.equals(manualSwitch)){
            throw new CjjClientException(9999, "请到O系统发起人工扣款");
        }
    }
}
