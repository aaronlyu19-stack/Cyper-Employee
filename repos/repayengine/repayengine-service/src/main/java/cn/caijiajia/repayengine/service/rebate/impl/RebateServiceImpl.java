package cn.caijiajia.repayengine.service.rebate.impl;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.resp.BalanceResp;
import cn.caijiajia.accountbalance.common.resp.TransLogResp;
import cn.caijiajia.accountbalance.feignclient.DebitAccountFeignClient;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.feignclient.CardFeignClient;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.req.MerchPayFormReq;
import cn.caijiajia.payment.common.req.MerchPayReq;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.resp.MerchPayResultResp;
import cn.caijiajia.paymentcore.common.constant.PayBizTypeCode;
import cn.caijiajia.paymentcore.common.constant.PayTradeHandleStatus;
import cn.caijiajia.paymentcore.common.req.PayReq;
import cn.caijiajia.paymentcore.common.req.PayResultReq;
import cn.caijiajia.paymentcore.common.resp.PayTradeResp;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.repayengine.client.feign.*;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateType;
import cn.caijiajia.repayengine.domain.bill.rebate.RebateBill;
import cn.caijiajia.repayengine.domain.bo.UserRealInfo;
import cn.caijiajia.repayengine.domain.bo.rebate.req.MergeRebateBillReq;
import cn.caijiajia.repayengine.domain.bo.rebate.req.QueryRebateBillResultReq;
import cn.caijiajia.repayengine.domain.bo.rebate.resp.RebateInvokerResponse;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.repository.dto.*;
import cn.caijiajia.repayengine.repository.mapper.TRebateBillMapper;
import cn.caijiajia.repayengine.service.bill.IRebateBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.RebateBillConfig;
import cn.caijiajia.repayengine.service.constants.rebatebill.RebateBillStepEnum;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.rebate.IRebateService;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.tradecommon.tradebase.enums.BizTypeCode;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RebateServiceImpl implements IRebateService {

    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private DebitAccountFeignClient debitAccountFeignClient;
    @Autowired
    private PaymentCoreClient paymentCoreClient;
    @Autowired
    private PaymentClient paymentClient;
    @Autowired
    private AccountClient accountClient;
    @Autowired
    private PersonasClient personasClient;
    @Autowired
    private CardClient cardClient;
    @Autowired
    private LoanCoreRepayService loanCoreRepayService;
    @Autowired
    private LoanCoreQueryService loanCoreQueryService;
    @Autowired
    private IRebateBillService rebateBillService;
    @Autowired
    private Configs configs;
    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;
    @Autowired
    private IRepaymentBillService repaymentBillService;
    @Autowired(required = false)
    private TRebateBillMapper rebateBillMapper;
    @Autowired
    private ConfigFunctions configFunctions;


    private static String REFUND_BIZ_CODE = "coupon_refund";

    private static final String REBATE_DESC = "还呗优惠券返现";
    private static final String TRANS_CHANNEL_FINAL_TIME = "transChannelFinalTime";

    @Override
    public List<RebateBill> getByRepayApplyNo(String repayApplyNo) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        TRebateBillExample example = new TRebateBillExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        List<TRebateBill> tRebateBillList = rebateBillMapper.selectByExample(example);
        return buildFromDb(tRebateBillList);
    }

    private List<RebateBill> buildFromDb(List<TRebateBill> tRebateBillList) {
        return tRebateBillList.stream().map(tRebateBill -> {
            RebateBill rebateBill = new RebateBill();
            modelMapper.map(tRebateBill, rebateBill);
            return rebateBill;
        }).collect(Collectors.toList());
    }

    /**
     * 当前event打款状态（整个打款批次的打款状态） {@link cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus}
     */
    public static final String REBATE_EVENT_DATA_KEY_REBATE_STATUS = "eventRebateStatus";

    @Override
    public RebateInvokerResponse repayRebate(MergeRebateBillReq mergeRebateBillReq) {
        RebateInvokerResponse rebateInvokerResponse = RebateInvokerResponse.builder()
                .rebateStatus(RebateStatus.PRE_REBATE).build();
        try {
            if (PayType.DEBIT_CARD.name().equals(mergeRebateBillReq.getPayType())) {
                //灰度调用payment代付
                MerchPayResultResp merchPayResultResp = paymentClient.merchPayV2(buildMerchPayReq(mergeRebateBillReq));
                JSONObject extendJsonObject = ObjectUtils.isNotEmpty(merchPayResultResp.getExtend()) ? merchPayResultResp.getExtend() : new JSONObject();
                rebateInvokerResponse.setRebateStatus(convertRebateStatus4DebitCardRebate(merchPayResultResp.getSpecialStatus()));
                rebateInvokerResponse.setRebateTime(ObjectUtils.defaultIfNull(extendJsonObject.getDate(TRANS_CHANNEL_FINAL_TIME), DateUtil.toDate(LocalDateTime.now())));
                rebateInvokerResponse.setRebateDesc(merchPayResultResp.getMessage());
                return rebateInvokerResponse;
            }
            if (AccountTypeEnum.DEBIT.name().equals(mergeRebateBillReq.getPayType())) {
                BalanceResp balanceResp = accountClient.userRecharge(mergeRebateBillReq.getPayNo(), mergeRebateBillReq.getPayType(), mergeRebateBillReq.getRebateMergeAmount(), mergeRebateBillReq.getBizSerial());
                rebateInvokerResponse.setRebateTime(balanceResp.getTransDate());
                rebateInvokerResponse.setRebateStatus(RebateStatus.REBATE_SUCCESS);
                rebateInvokerResponse.setRebateDesc(balanceResp.getAvailableBalance() + "/" + balanceResp.getAvailableLimit());
            }
        } catch (HttpClientException | CjjClientException e) {
            rebateInvokerResponse.setRebateStatus(RebateStatus.REBATING);
            rebateInvokerResponse.setRebateDesc(e.getMessage());
        }
        return rebateInvokerResponse;
    }

    private MerchPayFormReq buildMerchPayReq(MergeRebateBillReq mergeRebateBill) {

        UserRealInfo userRealInfo = fetchUserInfo(mergeRebateBill.getUid());

        MerchPayFormReq merchPayFormReq = new MerchPayFormReq();
        merchPayFormReq.setUid(mergeRebateBill.getUid());
        merchPayFormReq.setIdCardNo(userRealInfo.getIdNo());
        merchPayFormReq.setName(userRealInfo.getName());
        merchPayFormReq.setAccountType(cn.caijiajia.payment.common.constant.AccountTypeEnum.TO_P);
        merchPayFormReq.setRemark(REBATE_DESC);
        merchPayFormReq.setBizCode(REFUND_BIZ_CODE);
        merchPayFormReq.setAmount(mergeRebateBill.getRebateMergeAmount());
        merchPayFormReq.setBizSerial(mergeRebateBill.getBizSerial());
        merchPayFormReq.setCardNo(mergeRebateBill.getPayNo());
        merchPayFormReq.setCardType(CardTypeEnum.DEBIT);
        merchPayFormReq.setCollaborativeEntity(mergeRebateBill.getLoanSubject());
        return merchPayFormReq;
    }

    @Override
    public RebateInvokerResponse queryRebateStatus(QueryRebateBillResultReq queryRebateBillResultReq) {
        RebateInvokerResponse rebateInvokerResponse = RebateInvokerResponse.builder().build();
        try {
            if (PayType.DEBIT_CARD.name().equals(queryRebateBillResultReq.getPayType())) {
                SearchLogForm searchLogForm = new SearchLogForm();
                searchLogForm.setBizSerial(queryRebateBillResultReq.getIncomeSerialNo());
                cn.caijiajia.payment.common.resp.TransLogResp transLogResp = paymentClient.searchLogV2(searchLogForm);
                rebateInvokerResponse.setRebateStatus(convertRebateStatus4DebitCardRebate(transLogResp.getResult()));
                JSONObject extendJsonObject = ObjectUtils.isNotEmpty(transLogResp.getExtend()) ? transLogResp.getExtend() : new JSONObject();
                rebateInvokerResponse.setRebateTime(extendJsonObject.getDate(TRANS_CHANNEL_FINAL_TIME));
                rebateInvokerResponse.setRebateDesc(transLogResp.getMessage());
                return rebateInvokerResponse;
            }
            if (AccountTypeEnum.DEBIT.name().equals(queryRebateBillResultReq.getPayType())) {
                TransLogResp transLogResp = debitAccountFeignClient.searchTransLog(queryRebateBillResultReq.getIncomeSerialNo());
                if (transLogResp == null) {
                    rebateInvokerResponse.setRebateStatus(RebateStatus.REBATE_FAILED);
                    rebateInvokerResponse.setRebateDesc(ErrorCode.NO_TRANSACTION_FOUND_IN_ACCOUNT_BALANCE.getMsg());
                    return rebateInvokerResponse;
                }
                rebateInvokerResponse.setRebateStatus(RebateStatus.REBATE_SUCCESS);
                rebateInvokerResponse.setRebateTime(transLogResp.getTransDate());
                rebateInvokerResponse.setRebateDesc(RebateStatus.REBATE_SUCCESS.getCaption());
                return rebateInvokerResponse;
            }
        } catch (Exception e) {
            log.warn("[queryResultService]调用paymentCoreClient.queryPayResult异常, req:" + JSON.toJSONString(queryRebateBillResultReq), e);
            rebateInvokerResponse.setRebateStatus(RebateStatus.REBATE_FAILED);
            rebateInvokerResponse.setRebateDesc(e.getMessage());
        }
        return rebateInvokerResponse;
    }

    @Override
    public void notifyRebateInfo2Loan(List<RebateBill> rebateBills, RefundIncomeReq.RequestEnum requestType) {
        rebateBills.stream()
                .collect(Collectors.groupingBy(RebateBill::getStageOrderNo))
                .entrySet()
                .stream()
                .forEach(entry -> {
                    // 订单维度通知 loan 应返现
                    List<RebateBill> stageOrderRebateBillList = entry.getValue();

                    RefundIncomeReq refundIncomeReq = new RefundIncomeReq();
                    if (RefundIncomeReq.RequestEnum.REFUNDED_REBATE.equals(requestType)) {
                        stageOrderRebateBillList.stream().findFirst().ifPresent(rebateBill -> {
                            RebateBill sourRebateBill = rebateBillService.getByRebateBillNo(rebateBill.getRebateBillNo());
                            refundIncomeReq.setTransDate(sourRebateBill.getRebateResultDatetime());
                        });
                    }

                    refundIncomeReq.setOrderNo(entry.getKey());

                    // 返现请求流水
                    if (RefundIncomeReq.RequestEnum.APPLY_REBATE.equals(requestType)) {
                        // 申请
                        refundIncomeReq.setRequestSerial(UUID.randomUUID().toString());
                    } else {
                        refundIncomeReq.setRequestSerial(stageOrderRebateBillList.get(0).getRebateBillNo());
                    }

                    // 支付类型相同
                    refundIncomeReq.setRefundChannel(stageOrderRebateBillList.get(0).getPayType());
                    // 返现类型
                    refundIncomeReq.setRequestType(requestType);
                    // 返现分期明细
                    List<RefundIncomeReq.RebateTerm> rebateTermList = stageOrderRebateBillList.stream()
                            .map(rebateBillItem -> {
                                RefundIncomeReq.RebateTerm rebateTerm = new RefundIncomeReq.RebateTerm();
                                rebateTerm.setTermId(rebateBillItem.getStagePlanNo());
                                rebateTerm.setRebateAmt(rebateBillItem.getRebateAmount());
                                return rebateTerm;
                            })
                            .collect(Collectors.toList());
                    refundIncomeReq.setRebateTerms(rebateTermList);
                    // 退款金额
                    int refundAmt = rebateTermList.stream().mapToInt(RefundIncomeReq.RebateTerm::getRebateAmt).sum();
                    refundIncomeReq.setRefundAmount(refundAmt);

                    loanCoreRepayService.orderRebateIncome(refundIncomeReq);
                });

    }

    /**
     * 以所有订单为处理入口构建优惠返现单
     *
     * @param uid
     * @param repayApplyNo
     * @param stageOrderWrapperList
     */
    @Override
    public List<RebateBill> buildRebateBillList4StageOrders(String uid, String repayApplyNo, List<StageOrderWrapper> stageOrderWrapperList,String repayCardNo) {
        Args.notBlack(uid, "uid");
        Args.notBlack(repayApplyNo, "repayApplyNo");
        Args.notEmpty(stageOrderWrapperList, "stageOrderWrapperList");
        // 2.by 分期构建rebate_bill
        return stageOrderWrapperList.stream()
                .map(stageOrderWrapperItem -> buildRebateBillList4StageOrder(uid, repayApplyNo, stageOrderWrapperItem,repayCardNo))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    /**
     * 以单个订单为处理入口构建优惠返现单
     *
     * @param uid
     * @param repayApplyNo
     * @param stageOrderWrapper
     */
    public List<RebateBill> buildRebateBillList4StageOrder(String uid, String repayApplyNo, StageOrderWrapper stageOrderWrapper,String repayCardNo) {
        return stageOrderWrapper.getStagePlanList()
                .stream()
                //本次仅处理剩余应返现金额大于0并且没有返现记录的订单
                .filter(stagePlanItem -> {
                    // 订单分期号优惠返现幂等处理 && 未返现金额 >0
                    return ObjectUtils.isEmpty(rebateBillService.getByStagePlan(stagePlanItem.getStagePlanNo())) && stagePlanItem.getSchdLeftRebateAmt() > 0;
                })
                .map(stagePlanItem -> {
                    try {
                        // 构造优惠返现单信息
                        RebateBill rebateBill = buildRebateBill4StagePlan(uid, repayApplyNo, stageOrderWrapper, stagePlanItem);

                        // 更新还款单编号
                        refreshRBRepaymentBillNo(repayApplyNo, stageOrderWrapper.getStageOrderNo(), rebateBill);

                        // 优惠返现金额
                        rebateBill.setRebateAmount(stagePlanItem.getSchdLeftRebateAmt());
                        // 更新触发优惠券提现时间
                        //rebateBill.setRebateSubmitTriggerDatetime(DateUtil.toDate(nextRebateBillExecuteTime));

                        // 更新退款卡信息
                        refreshRebateCardOrAccount(stageOrderWrapper, rebateBill,repayCardNo);

                        // 更新优惠券提现实时退款开关，若实时提现开关打开则不采用延迟策略处理
                        refreshRebateBillSwitch(rebateBill);

                        // TODO-lujie 先校验规则后生产优惠返现单：返现限制规则检查
                        checkRebateBillRules(rebateBill, stageOrderWrapper, stagePlanItem, RebateBillStepEnum.APPLY);

                        return rebateBill;
                    } catch (Exception e) {
                        log.warn("优惠券提现参数构建异常:repayApplyNo={}, stagePlanNo={}", repayApplyNo, stagePlanItem.getStagePlanNo(), e);
                        return null;
                    }
                })
                .filter(rebateBill -> rebateBill != null)
                .collect(Collectors.toList());
    }

    /**
     * 以单个分期为处理入口构建优惠返现单
     *
     * @param uid
     * @param repayApplyNo
     * @param stageOrderWrapper
     * @param stagePlan
     */
    @Override
    public RebateBill buildRebateBill4StagePlan(String uid, String repayApplyNo, StageOrderWrapper stageOrderWrapper, StageOrderWrapper.StagePlan stagePlan) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(CommonConst.LOAN_SUBJECT,StringUtils.isBlank(stageOrderWrapper.getLoanSubject()) ? CommonConst.LOAN_SUBJECT_DEFAULT : stageOrderWrapper.getLoanSubject());

        return RebateBill.builder()
                .repayApplyNo(repayApplyNo)
                .rebateBillNo(UUID.randomUUID().toString())
                .uid(uid)
                .stageOrderNo(stagePlan.getStageOrderNo())
                .stagePlanNo(stagePlan.getStagePlanNo())
                .rebateType(RebateType.REPAY_REBATE.name())
                // 实时退款开关-来自资金配置中心
                .rebateStatus(RebateStatus.INIT.name())
                .rebateDesc(REBATE_DESC)
                .assetBank(stageOrderWrapper.getBank().name())
                .assetId(stageOrderWrapper.getAssetId())
                .extInfo(jsonObject.toJSONString())
                .createdBy(CommonConst.REPAY_ENGINE)
                .updatedBy(CommonConst.REPAY_ENGINE)
                .build();
    }


    // todo-gzz: error code review 事务是否生效
    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public List<RebateBill> doInitRebateEvent(String uid, List<RebateBill> rebateBillList) {
        Args.notBlack(uid, "uid");
        Args.notEmpty(rebateBillList, "rebateBillList");

        if (CollectionUtils.isEmpty(rebateBillList)) {
            // 无需要返现的rebate_bill
            return null;
        }

        // 1.batch insert rebate_bill
        rebateBillService.batchInsertRebateBills(rebateBillList);

        List<RebateBill> initRebateBillList = rebateBillList.stream()
                .filter(rebateBill -> RebateStatus.INIT.name().equals(rebateBill.getRebateStatus()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(initRebateBillList)) {
            // 无需要返现的rebate_bill
            return null;
        }

        rebateBillService.createRebateBillEvent(uid, initRebateBillList);
//        rebateBillService.initRebateBillEvent(uid, rebateBillList.get(0).getPayNo(), rebateBillList.get(0).getPayType());

        return rebateBillList;
    }

    @Override
    public void checkRebateBillRules(RebateBill rebateBill, StageOrderWrapper orderWrapper, StageOrderWrapper.StagePlan stagePlan, RebateBillStepEnum rebateBillStepEnum) {

        if (RebateBillStepEnum.APPLY.equals(rebateBillStepEnum)
                && !configs.getRebateBillConfig().getRebateBillSwitch()) {
            // 返现申请开关关闭 只针对申请阶段生效
            rebateBill.setRebateSwitch(String.valueOf(configs.getRebateBillConfig().getRebateBillSwitch()));
            rebateBill.setRebateStatus(RebateStatus.ABORTED.name());
            rebateBill.setRebateDesc("优惠返现开关关闭");
            return;
        }

        // 单分期最小返现金额限制
        Integer rebateBillMinAmt = configs.getRebateBillConfig().getRebateBillMinAmt();
        if (rebateBill.getRebateAmount() < rebateBillMinAmt) {
            rebateBill.setRebateStatus(RebateStatus.ABORTED.name());
            rebateBill.setRebateDesc("小于单分期最小返现金额:" + rebateBillMinAmt);
            return;
        }

        // 分期累计返现金额校验
        if (checkStagePlanRebateBillAmount(stagePlan)) {
            // 未返现金额 + 已返现金额 > 应返现金额
            rebateBill.setRebateStatus(RebateStatus.ABORTED.name());
            rebateBill.setRebateDesc("分期累计返现金额超过应返现金额");
            return;
        }

        // 订单累计返现金额校验
        if (checkStageOrderRebateBillAmount(orderWrapper, stagePlan)) {
            // 当前分期未返现金额 + 订单累计已返现金额 > 订单累计应返现金额
            rebateBill.setRebateStatus(RebateStatus.ABORTED.name());
            rebateBill.setRebateDesc("订单累计返现金额超过应返现金额");
            return;
        }
    }

    /**
     * 返现单锁定，防止重复返现
     * 1.锁rebate_bill 更新为锁定状态
     * 2.锁event 更新为锁定状态
     *
     * @param stagePlanNoList
     * @param initRebateEvent
     * @return
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public boolean updateRebateInit2PreRebateByStagePlanNo(List<String> stagePlanNoList, Event initRebateEvent) {
        try {

            // rebate_bill init 更新为 优惠返现锁定状态
            rebateBillService.updateRebateStatusInit2PreRebate(stagePlanNoList);
            // 锁event中状态
            rebateBillService.updateRebateEventStatusInit2PreRebate(initRebateEvent);

        } catch (Exception e) {
            log.info("锁返现单失败, eventNo:" + initRebateEvent.getEventNo(), e);
            return false;
        }
        return true;
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateRebateBillByInvokerResponse(List<String> stagePlanList, RebateInvokerResponse rebateInvokerResponse, Event event) {
        RebateBill rebateBill = new RebateBill();
        rebateBill.setRebateStatus(rebateInvokerResponse.getRebateStatus().name());
        rebateBill.setRebateDesc(rebateInvokerResponse.getRebateDesc());
        // 结束时间
        rebateBill.setRebateResultDatetime(rebateInvokerResponse.getRebateTime());
        rebateBillService.updateStatusBizInfoByStagePlanNo(stagePlanList, rebateInvokerResponse.getRebateStatus(), rebateBill);

        // 更新event中返现状态
        event.getEventData().put(REBATE_EVENT_DATA_KEY_REBATE_STATUS, rebateInvokerResponse.getRebateStatus().name());
        rebateBillService.updateRebateEventDataByEventNoType(event.getEventNo(), event.getEventType(), event.getEventData());
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateRebateBillStatusWithDesc(List<String> stagePlanList, Event event, RebateStatus rebateStatus, String desc) {
        RebateBill rebateBill = new RebateBill();
        rebateBill.setRebateStatus(rebateStatus.name());
        rebateBill.setRebateDesc(desc);
        rebateBillService.updateStatusBizInfoByStagePlanNo(stagePlanList, rebateStatus, rebateBill);

        // 更新event中返现状态
        event.getEventData().put(REBATE_EVENT_DATA_KEY_REBATE_STATUS, rebateStatus.name());
        rebateBillService.updateRebateEventDataByEventNoType(event.getEventNo(), event.getEventType(), event.getEventData());
    }

    /**
     * 更新返现表状态
     *
     * @param stagePlanNoList
     * @param rebateStatus
     * @param event
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateStatus2Rebating(List<String> stagePlanNoList, RebateStatus rebateStatus, Event event) {
        RebateBill rebateBill = new RebateBill();
        // 入账流水号
        rebateBill.setIncomeSerialNo(event.getEventNo());
        // 返现发起时间
        rebateBill.setRebateSubmitDatetime(new Date());
        rebateBillService.updateStatusBizInfoByStagePlanNo(stagePlanNoList, rebateStatus, rebateBill);

        // 更新event中返现状态
        event.getEventData().put(REBATE_EVENT_DATA_KEY_REBATE_STATUS, RebateStatus.REBATING.name());
        rebateBillService.updateRebateEventDataByEventNoType(event.getEventNo(), event.getEventType(), event.getEventData());
    }

    /**
     * 根据 uid 和本次还款的分期获取分期所属订单完整的分期信息,以及本次还款的分期的完整信息
     *
     * @param uid
     * @param stageOrderNoList
     * @param stagePlanNoList
     * @return
     */
    @Override
    public List<StageOrderWrapper> refreshStageOrderWrapperIfPayOff(String uid, List<String> stageOrderNoList, List<String> stagePlanNoList) {
        //从核心获取还款订单明细以及完整的分期信息
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(uid, stageOrderNoList, null, ContractQueryRangeEnum.BNP.getRange(), null, null, null);

        // loan中本次还款订单及结清分期信息
        List<StageOrderWrapper> stageOrderWrapper4PayOffStagePlanList = stageOrderWrapperList.stream()
                .map(stageOrderWrapperItem -> {
                    List<StageOrderWrapper.StagePlan> payOffStagePlanList = stageOrderWrapperItem.getStagePlanList()
                            .stream()
                            .filter(stagePlanItem -> StagePlanStatus.PAY_OFF.name().equals(stagePlanItem.getLendStatus()))
                            .filter(stagePlanItem -> stagePlanNoList.contains(stagePlanItem.getStagePlanNo()))
                            .collect(Collectors.toList());
                    stageOrderWrapperItem.setStagePlanList(payOffStagePlanList);
                    return stageOrderWrapperItem;
                })
                .filter(stageOrderWrapperItem -> !CollectionUtils.isEmpty(stageOrderWrapperItem.getStagePlanList()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(stageOrderWrapper4PayOffStagePlanList)) {
            return Lists.newArrayList();
        }
        return stageOrderWrapper4PayOffStagePlanList;
    }

    /**
     * 状态转换
     *
     * @param respStatus 返现结果
     * @return RefundStatus 返现结果
     */
    private RebateStatus convertRebateStatus4DebitCardRebate(PayTradeHandleStatus respStatus) {
        if (PayTradeHandleStatus.SUCCESS.equals(respStatus)) {
            return RebateStatus.REBATE_SUCCESS;
        }
        if (PayTradeHandleStatus.FAILURE.equals(respStatus) || PayTradeHandleStatus.INIT_ABORT.equals(respStatus)) {
            return RebateStatus.REBATE_FAILED;
        }
        return RebateStatus.REBATING;
    }
    /**
     * 状态转换
     *
     * @param respStatus 返现结果
     * @return RefundStatus 返现结果
     */
    private RebateStatus convertRebateStatus4DebitCardRebate(String respStatus) {
        if ("SUCCESS".equals(respStatus)) {
            return RebateStatus.REBATE_SUCCESS;
        }
        if ("FAILED".equals(respStatus)) {
            return RebateStatus.REBATE_FAILED;
        }
        return RebateStatus.REBATING;
    }

    /**
     * 构造银行卡退款请求参数
     *
     * @param mergeRebateBill 返现单
     * @return PayReq 构造代付请求对象
     */
    private PayReq buildDebitCardRefundReq(MergeRebateBillReq mergeRebateBill) {
        UserRealInfo userRealInfo = fetchUserInfo(mergeRebateBill.getUid());
        // repay_refund 结清回馈
        MerchPayReq merchPayReq = MerchPayReq.builder()
                .uid(mergeRebateBill.getUid())
                .idCardNo(userRealInfo.getIdNo())
                .name(userRealInfo.getName())
                .accountType(cn.caijiajia.payment.common.constant.AccountTypeEnum.TO_P)
                .remark(REBATE_DESC)
                .bizCode(REFUND_BIZ_CODE)
                .amount(mergeRebateBill.getRebateMergeAmount())
                .bizSerial(mergeRebateBill.getBizSerial())
                .cardNo(mergeRebateBill.getPayNo())
                .cardType(CardType.DEBIT.toString())
                .build();

        return PayReq.builder()
                .uid(mergeRebateBill.getUid())
                .bizSerial(mergeRebateBill.getBizSerial())
                .frontBizNo(mergeRebateBill.getBizSerial())
                .payBizType(PayBizTypeCode.MERCH_PAY)
                .requestSource(TradeUtils.nvl(merchPayReq.getTransactionChannelSource(), CommonConst.REPAY_ENGINE))
                .largeAmount(Long.valueOf(mergeRebateBill.getRebateMergeAmount()))
                .payInfo(JSONObject.parseObject(JSONObject.toJSONString(merchPayReq)))
                .build();
    }


    /**
     * 根据系统已有的记录，获取用户身份证号，真实姓名，手机号
     */
    private UserRealInfo fetchUserInfo(String uid) {
        UserRealInfo info = new UserRealInfo();
        info.setUid(uid);
        cn.caijiajia.card.common.resp.UserRealInfo userRealInfo = cardClient.getUserRealInfo(uid);
        if (userRealInfo != null) {
            info.setIdNo(userRealInfo.getCertificateNo());
            info.setName(userRealInfo.getUname());
        } else {
            UserApplyInfoResp userApplyInfoByUid = personasClient.getUserApplyInfoByUid(uid);
            info.setIdNo(userApplyInfoByUid.getIdentificationNo());
            info.setName(userApplyInfoByUid.getName());
        }
        return info;
    }


    /**
     * 分期未返现金额 + 已返现金额 > 应返现金额
     *
     * @return
     */
    private boolean checkStagePlanRebateBillAmount(StageOrderWrapper.StagePlan stagePlan) {
        // 未返现金额
        Integer leftRebateAmt = stagePlan.getSchdLeftRebateAmt();
        // 已返现金额
        Integer rebatedAmt = stagePlan.getRebatedAmt();
        // 应返现金额
        Integer totalRebateAmt = stagePlan.getSchdRebateAmt();

        // 未返现金额 + 已返现金额 > 应返现金额
        return leftRebateAmt + rebatedAmt > totalRebateAmt;
    }

    /**
     * 当前分期未返现金额 + 订单累计已返现金额 > 订单累计应返现金额
     *
     * @return
     */
    private boolean checkStageOrderRebateBillAmount(StageOrderWrapper orderWrapper, StageOrderWrapper.StagePlan stagePlan) {
        // 未返现金额
        Integer leftRebateAmt = stagePlan.getSchdLeftRebateAmt();
        // 订单累计已返现金额
        Integer rebatedAmt = orderWrapper.getRebatedAmt();
        // 订单累计应返现金额
        Integer totalRebateAmt = orderWrapper.getSchdRebateAmt();

        // 未返现金额 + 已返现金额 > 应返现金额
        return leftRebateAmt + rebatedAmt > totalRebateAmt;
    }


    private void refreshRBRepaymentBillNo(String repayApplyNo, String stageOrderNo, RebateBill rebateBill) {
        TRepaymentStagePlanItem repaymentStagePlanItem = repaymentBillService.getRepaymentStagePlanItemByRepayApplyNoAndStageOrderNo(repayApplyNo, stageOrderNo);
        if (repaymentStagePlanItem == null || repaymentStagePlanItem.getRepaymentBillNo() == null) {
            rebateBill.setRebateStatus(RebateStatus.ABORTED.name());
            rebateBill.setRebateDesc("未找到 repaymentBillNo");
            return;
        }
        rebateBill.setRepaymentBillNo(repaymentStagePlanItem.getRepaymentBillNo());
    }

    private void refreshRebateCardOrAccount(StageOrderWrapper stageOrder, RebateBill rebateBill,String repayCardNo) {
        switch (stageOrder.getBusinessType()) {
            case FUN_PAY:
            case ENJOY_PAY:
                fetchRebateBillOverAcctInfo(rebateBill);
                break;
            default:
                fetchRebateBillCardInfo(stageOrder, rebateBill,repayCardNo);
                break;
        }
    }

    private void fetchRebateBillOverAcctInfo(RebateBill rebateBill) {
        rebateBill.setPayType(AccountTypeEnum.DEBIT.name());
        List<AccountWrapper> accountList =
                accountClient.getAccount(rebateBill.getUid(),
                        AccountTypeEnum.DEBIT, null);
        if (accountList == null || accountList.isEmpty()) {
            rebateBill.setPayNo("");
            return;
        }
        AccountWrapper accountWrapper = accountList.stream()
                .filter(account -> BusinessTypeEnum.ENJOY_PAY.name().equals(account.getBusinessType()) || BusinessTypeEnum.FUN_PAY.name().equals(account.getBusinessType()))
                .collect(Collectors.toList()).get(0);

        if (!ObjectUtils.allNotNull(accountWrapper)) {
            rebateBill.setPayNo("");
            return;
        }
        //退款方向：溢缴款账户作为退款账户
        rebateBill.setPayType(accountWrapper.getAccountType().name());
        rebateBill.setPayNo(StringUtils.isEmpty(accountWrapper.getAccountNo()) ? "" : accountWrapper.getAccountNo());
        if (StringUtils.isEmpty(rebateBill.getPayNo())) {
            rebateBill.setPayNo("");
        }

    }

    private void fetchRebateBillCardInfo(StageOrderWrapper stageOrder, RebateBill rebateBill,String repayCardNo) {
        //退款方向：暂时作为采用默认还款卡作为退款卡
        rebateBill.setPayType(PayType.DEBIT_CARD.name());
        String defaultRebateCardNo = getDefaultRefundCard(stageOrder,repayCardNo);
        rebateBill.setPayNo(StringUtils.isEmpty(defaultRebateCardNo) ? "" : defaultRebateCardNo);
        if (StringUtils.isEmpty(rebateBill.getPayNo())) {
            rebateBill.setPayNo("");
        }
    }

    /**
     * 更新优惠券提现实时退款开关
     *
     * @param rebateBill
     */
    private void refreshRebateBillSwitch(RebateBill rebateBill) {
        RebateBillConfig rebateBillConfig = configs.getRebateBillConfig();
        rebateBill.setRebateSwitch(String.valueOf(rebateBillConfig.getRebateBillSwitch()));
    }

    /**
     * 获取默认退款卡
     * 1、API订单直接获取API渠道绑定卡
     * 2、优先使用还款卡作为返现卡
     * 3、其次取默认卡
     * 4、最后随机取一张已绑卡
     */
    private String getDefaultRefundCard(StageOrderWrapper stageOrder,String repayCardNo) {
        if (BusinessTypeEnum.API_ASSET.name().equals(stageOrder.getBusinessType().name())) {
            return getRefundCardNo(stageOrder.getUid(),stageOrder.getChannel());
        }
        if(StringUtils.isNotBlank(repayCardNo)){
            return repayCardNo;
        }
        DefaultDebitCardResp defaultDebitCardResp = getDefaultCardFromCardEngine(stageOrder.getUid(), stageOrder.getBusinessType().name(), stageOrder.getBank());
        if(defaultDebitCardResp != null && StringUtils.isNotBlank(defaultDebitCardResp.getCardNo())){
            return defaultDebitCardResp.getCardNo();
        }
        if(configFunctions.checkRepayCardRefundGaryConf(null,stageOrder.getUid())){
            return getRefundCardNo(stageOrder.getUid(), cn.caijiajia.card.common.constant.Function.BALANCE_TRANSFER.name());
        }
        return null;

    }

    private String getRefundCardNo(String uid,String channel) {
        List<CardVo> cardVoList = cardClient.getCardListByUid(uid, channel);
        if(CollectionUtils.isNotEmpty(cardVoList)){
            return cardVoList.get(0).getCardNo();
        }
        return null;
    }

    private DefaultDebitCardResp getDefaultCardFromCardEngine(String uid, String accountType, BankEnum bankEnum) {
        DefaultDebitCardQueryReq req = new DefaultDebitCardQueryReq();
        if (BizTypeCode.isJxd(accountType)) {
            req.setSystemNo(SystemNoCode.LANSHAN);
        } else {
            req.setSystemNo(SystemNoCode.HB);
        }
        req.setBizType(cn.caijiajia.cardengine.common.constant.BizTypeCode.valueOf(accountType));
        req.setRequestSource(CommonConst.REPAY_ENGINE);
        req.setUid(uid);
        req.setAssetBank(bankEnum);
        return signDebitCardFeignClient.fetchDefaultDebitCard(TradeUtils.toMap(JSON.toJSONString(req)));
    }
}
