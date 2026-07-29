package cn.caijiajia.lendengine.lendapply.bizflow.process.resume;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.lendengine.common.mq.LendResultMsg;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.ProductContractSceneEnum;
import cn.caijiajia.lendengine.constant.TransStatusType;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendResultDataByLoanCoreBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.adapter.TransLogMsgAdapter;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.dto.StageOrderBfAdaptInfo;
import cn.caijiajia.lendengine.lendapply.service.loancore.utils.LoanCoreProxyUtils;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.StageOrderAdaptInfoGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.esign.IEsignService;
import cn.caijiajia.lendengine.service.impl.esign.bo.EsignEventInput;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.loan.common.req.OrderCountReq;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.bo.CardBinBo;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_SUCCESS_COMPLETE)
public class BfLendApplySuccessCompleteModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    protected LendengineProducer lendengineProducer;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private LoanCoreService loanCoreService;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private SafetyRpc safetyRpc;

    @Autowired
    private TransLogMsgAdapter transLogMsgAdapter;

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private LendengineFunctions functions;

    @Autowired
    private Configs configs;

    @Autowired
    private IEsignService esignService;

    @Autowired
    private ILendApplyService lendApplyService;

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private PendingLendRequestService pendingLendRequestService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        Map<String, Object> facts = processContext.getFacts();
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        lendApplyBo.setLendResultReason("放款成功");
        StageOrderBfAdaptInfo orderInfo = lendBizCacheProxyService.safetyStageOrderAdaptInfo(input.getBizSerial(), StageOrderAdaptInfoGatherReq.builder()
                .uid(input.getUid())
                .stageOrderNo(lendApplyBo.getStageOrderNo())
                .userAccType(lendRecordDataBo.getUserAccType())
                .bank(lendRecordDataBo.getBank())
                .build(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE);
        LELog.debug(log, () -> LogPayLoad.of("测试用老核心分期订单相关信息 「new」", orderInfo));
        updateFeeRate(lendApplyBo, orderInfo);
        lendApplyProxyRepository.lendSuccess(context);
        sendMsg(input, lendApplyBo, orderInfo, facts);
        loanMapService.productContract(input.getUid(), input.getBizSerial(), ProductContractSceneEnum.LEND_PRODUCT.name());
        esignService.saveEsignEvent(buildEsignEventInput(input, lendApplyBo, lendRecordDataBo));
        return createSuccessProcessResult();
    }


    public void sendMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, StageOrderBfAdaptInfo orderInfo, Map<String, Object> facts) {
        if (BizFlowFieldGetter.manualRebuildOrder(input, lendApplyBo)) {
            LELog.error(log, null, () -> LogPayLoad.of("手动重建订单, 主动跳过放款结果短信", input));
            return;
        }
        CardBo lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);
        LendResultMsg lendResultMsg = buildLendSuccessResultMsg(input, lendApplyBo, orderInfo, facts);
        LELog.debug(log, () -> LogPayLoad.of("借款结果消息「新流程」", lendResultMsg));
        lendengineProducer.sendLendResultMsg(lendResultMsg);
        transLogMsgAdapter.sendTransLogMsg(input, lendApplyBo, lendCard, TransStatusType.LEND_SUCCESS);
    }

    public void updateFeeRate(LendApplyBo lendApplyBo, StageOrderBfAdaptInfo orderInfo) {
        lendApplyBo.fetchLendRecordDataBo().setAnnualFeeRate(FeeRateAdaptorUtils.convertBigDecimalStr(orderInfo.getOriginAnnualFeeRate()));
        lendApplyBo.fetchLendRecordDataBo().setActualAnnualFeeRate(FeeRateAdaptorUtils.convertBigDecimalStr(orderInfo.getAnnualFeeRate()));
        BigDecimal customerIrr = FeeRateAdaptorUtils.convertBigDecimal(lendApplyBo.fetchLendRecordDataBo().getAnnualFeeRate());
        facadeLendApplySpecialRepository.updateFeeRate(lendApplyBo.getStageOrderNo(),
                FeeRateAdaptorUtils.convertBigDecimal(lendApplyBo.fetchLendRecordDataBo().getActualAnnualFeeRate()),
                customerIrr,
                orderInfo.getFeeRate());
    }


    public LendResultMsg buildLendSuccessResultMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, StageOrderBfAdaptInfo orderInfo, Map<String, Object> facts) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Amount amount = lendApplyBo.fetchAmount();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.Time time = lendApplyBo.fetchTime();
        LendApplyBo.ObsoleteField obsoleteField = lendApplyBo.fetchObsoleteField();

        Optional<CardBo> lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo);
        Optional<CardBo> repayCard = bizFlowBizPojoGetter.repayCard(input, lendApplyBo);
        Optional<Coupon> coupon = bizFlowBizPojoGetter.coupon(input, lendApplyBo);
        UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null);

        boolean isDlLend = configFunctions.isDlLendAssetId(lendRecordDataBo.getAssetId());

        LendResultMsg lendResultMsg = LendResultMsg.builder().build();
        lendResultMsg.setLastLendRecordBizSerial(lendRecordDataBo.getBizSerial());
        lendResultMsg.setSubmitBizSerial(lendApplyBo.getParentBizSerial());
        lendResultMsg.setLendSource(LendSourceService.transferToAlias(lendApplyBo.getLendSource()));

        lendResultMsg.setExtField(lendApplyBo.getExtField());

        lendResultMsg.setLendCardId(lendRecordDataBo.getLendCardId());
        lendResultMsg.setDlLend(isDlLend);
        lendResultMsg.setApplyTime(time.getApplyTime());
        lendResultMsg.setRepayCardId(lendRecordDataBo.getRepayCardId());
        lendResultMsg.setFundLendMode(lendApplyBo.getFundLendMode());

        lendResultMsg.setBizTypeTag(input.getBizTypeTag());

        if (isDlLend) {
            String nextRepayDate = "0000年00月00日";
            String nextAmount = "00,000";
            OrdersInfo.PlanInfo bankStagePlanBo = getBankStagePlan(input, lendApplyBo);
            if (bankStagePlanBo != null) {
                nextRepayDate = LendengineCommonUtils.getDateStr(bankStagePlanBo.getRepaymentDate(), "yyyy年MM月dd日");
                nextAmount = LEUtils.decimalFormatFromFen(bankStagePlanBo.getAmount());
            }
            lendResultMsg.setNextRepayAmount(nextAmount);
            lendResultMsg.setNextRepayDateStr(nextRepayDate);

        } else {
            OrderCountReq orderCountReq = new OrderCountReq();
            orderCountReq.setUid(input.getUid());
            lendResultMsg.setLendOrders((int) safetyRpc.queryTnqBillCount(input.getUid()));
            OrdersInfo.PlanInfo planInfo = getStagePlan(input, lendApplyBo);
            if (planInfo != null) {
                lendResultMsg.setRepayAmount(String.valueOf(planInfo.getAmount()));
                lendResultMsg.setRepayDate(LendengineCommonUtils.getDateStr(planInfo.getRepaymentDate(), "yyyy-MM-dd"));
                lendResultMsg.setRepayDay(new DateTime(planInfo.getRepaymentDate()).getDayOfMonth() + "");
            }
        }

        UserLimitAccount userLimitAccount = lendBizCacheProxyService.safetyUserLimitAccount(input.getBizSerial(), UserAccountGatherReq.builder()
                .uid(input.getUid())
                .accountType(account.getAccountType())
                .userAccType(lendRecordDataBo.getUserAccType())
                .productCd(account.getProductCd())
                .lendSource(input.getLendSource())
                .build(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE);

        //setDebitCardTailNumber  lendCard
        lendResultMsg.setLendCardTailNo(lendCard.map(item -> StringUtils.right(item.getCardNo(), 4)).orElse(null));
        lendResultMsg.setRepayCardTailNo(repayCard.map(item -> StringUtils.right(item.getCardNo(), 4)).orElse(null));
        lendResultMsg.setAssetBankName(BankEnum.valueOf(lendRecordDataBo.getBank()).getBankName());
        lendResultMsg.setUid(input.getUid());
        lendResultMsg.setLendAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        lendResultMsg.setStage(BizFlowFieldGetter.stage(input, lendApplyBo));
        lendResultMsg.setAvailableLimit(userLimitAccount.getAvailableLimit());
        lendResultMsg.setOrderNo(lendApplyBo.getStageOrderNo());
        if (StringUtils.equals(lendApplyBo.getParentBizSerial(), input.getBizSerial())) {
            lendResultMsg.setFirstOrderNo(lendApplyBo.getStageOrderNo());
        } else {
            //第一次创建的订单信息
            LendApply lendApply = lendApplyService.getByBizSerial(lendApplyBo.getParentBizSerial(), false);
            if (lendApply != null) {
                lendResultMsg.setFirstOrderNo(lendApply.getOrderNo());
            }
        }
        lendResultMsg.setLendTime(time.getApplyTime());
        lendResultMsg.setLendCardBankName(lendCard.map(CardBinBo::getBankName).orElse(null));
        lendResultMsg.setBizType(account.getBizType().name());
        lendResultMsg.setAssetBank(lendRecordDataBo.getBank());
        lendResultMsg.setAssetProductId(lendRecordDataBo.getAssetId());
        lendResultMsg.setLendStatus(LendStatusCode.lent);
        lendResultMsg.setLendTransId(lendApplyBo.getLendApplyNo());
        lendResultMsg.setCustomerIRR(FeeRateAdaptorUtils.convertBigDecimal(lendRecordDataBo.getAnnualFeeRate()));
        lendResultMsg.setLendFeeRate(FeeRateAdaptorUtils.convertBigDecimal(lendRecordDataBo.getActualAnnualFeeRate()));
        lendResultMsg.setOrderType(OrderTypeEnum.NORMAL.name());
        //营销工具
        lendResultMsg.setApplyPrincipal(amount.getApplyPrincipal());
        lendResultMsg.setReducePrincipal(amount.getReducePrincipal());

        if (lendResultMsg.getCustomerIRR() != null && lendResultMsg.getLendFeeRate() != null) {
            if (lendResultMsg.getLendFeeRate().compareTo(lendResultMsg.getCustomerIRR()) > 0) {
                List<CouponVo> lendCashRewardCoupons = functions.getUserAvailableCoupons(lendResultMsg.getUid(), CouponType.LEND_CASH_REWARD.name());
                if (CollectionUtils.isNotEmpty(lendCashRewardCoupons)) {
                    lendResultMsg.setRewardAmount(functions.calcRewardAmount(lendResultMsg.getLendFeeRate(), orderInfo.getStagePlanFeeSum(), lendResultMsg.getCustomerIRR()));
                }
            }
        }

        lendResultMsg.setLendType(BizFlowFieldGetter.lendType(input).name());
        // 新增优惠券相关消息内容（从loancore订单数据获取）
        LendResultDataByLoanCoreBo lendResultDataBo = loanCoreService.getLendResultDataByLoanCoreBo(input.getUid(), lendApplyBo.getStageOrderNo());
        lendResultMsg.setCouponEffectiveType(lendResultDataBo.getCouponEffectiveType());
        lendResultMsg.setCouponAmount(lendResultDataBo.getCouponAmount());
        lendResultMsg.setFocusLoanExceedFeeRate(lendResultDataBo.getPenRate() != null ? lendResultDataBo.getPenRate().multiply(new BigDecimal(100)).divide(new BigDecimal(1), 2, RoundingMode.HALF_UP) + "%" : null);
        lendResultMsg.setTotalWarrantyFee(obsoleteField.getTotalWarrantyFee());
        lendResultMsg.setWarrantyStage(obsoleteField.getWarrantyStage());
        if (configs.getFocusLoanZhxAssetIdList().contains(lendRecordDataBo.getAssetId())) {
            BigDecimal capitalIrr = configFunctions.safetyCapitalIrr(lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId());
            lendResultMsg.setFundCostIntRate(capitalIrr == null ? " " : capitalIrr.divide(new BigDecimal(1), 2, RoundingMode.HALF_UP) + "%");
        }

        lendResultMsg.setCouponType(coupon.map(Coupon::getCouponType).map(Enum::name).orElse(null));
        lendResultMsg.setCardAfterFour(MapUtils.getString(lendApplyBo.getExtField(), "cardAfterFour"));
        buildPersonalInfo(lendResultMsg, userInfo);
        buildFromDockingResult(lendRecordDataBo, lendResultMsg);
        LendUtils.buildFlashPayInfo(input, lendApplyBo, lendResultMsg, configs);

        // 构建重转轻标识
        buildH2LFlag(lendResultMsg, facts);

        // 构建权益信息
        if (lendApplyBo.fetchEquityInfo().isHasUsedEquity()) {
            LendApplyBo.EquityInfo equityInfo = lendApplyBo.fetchEquityInfo();
            lendResultMsg.setEquityProductCd(equityInfo.getEquityProductCd());
            lendResultMsg.setEquityToken(equityInfo.getEquityToken());
            lendResultMsg.setEquityHoldEndTime(equityInfo.getEquityHoldEndTime());
            lendResultMsg.setEquityHoldStartTime(equityInfo.getEquityHoldStartTime());
        }
        return lendResultMsg;
    }


    private void buildFromDockingResult(LendApplyBo.LendRecordDataBo lendRecordDataBo, LendResultMsg lendResultMsg) {
        LendApplyBo.LendRecordDataBo.DockingResult dockingResult = lendRecordDataBo.fetchDockingResult();
        lendResultMsg.setEachPeriodPayable(dockingResult.getEachPeriodPayable());
        lendResultMsg.setServiceCall(dockingResult.getServiceCall());
        lendResultMsg.setInterestRate(dockingResult.getInterestRate());
        lendResultMsg.setCoopName(dockingResult.getCoopName());
        lendResultMsg.setInsuFeeRate(dockingResult.getInsuFeeRate());
        lendResultMsg.setInsuName(dockingResult.getInsuName());
    }


    private void buildPersonalInfo(LendResultMsg lendResultMsg, UserInfo userInfo) {
        lendResultMsg.setUserName(userInfo.getName());
        lendResultMsg.setIdNo(userInfo.getIdentificationNo());
        lendResultMsg.setContactAddr(userInfo.getIdentAddress());
        lendResultMsg.setMobile(userInfo.getMobile());
        lendResultMsg.setUserEmail(userInfo.getEmail());
    }

    private OrdersInfo.PlanInfo getStagePlan(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        if (lendApplyBo.fetchLendRecordDataBo().getUserAccType() == UserAccTypeCode.LIGHT_ASSET) {
            return getBankStagePlan(input, lendApplyBo);
        }
        return getLoanCoreStagePlan(input, lendApplyBo);
    }

    private OrdersInfo.PlanInfo getBankStagePlan(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        OrdersInfo.PlanInfo planInfo = new OrdersInfo.PlanInfo();

        GetStageOrderReq req = GetStageOrderReq.builder()
                .uid(input.getUid())
                .bank(lendRecordDataBo.getBank())
                .orderNo(lendApplyBo.getStageOrderNo())
                .assetId(lendRecordDataBo.getAssetId())
                .build();
        BankStageOrderBo bankStageOrderBo = bankGatewayProxyService.getStageOrder(req);
        if (bankStageOrderBo != null && CollectionUtils.isNotEmpty(bankStageOrderBo.getStagePlans())) {
            BankStagePlanBo bankStagePlanBo = bankStageOrderBo.getStagePlans().get(0);
            planInfo.setAmount(bankStagePlanBo.getTotalAmount());
            planInfo.setRepaymentDate(bankStagePlanBo.getRepayDate());
            return planInfo;
        }
        return null;
    }


    private OrdersInfo.PlanInfo getLoanCoreStagePlan(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        OrdersInfo.PlanInfo planInfo = new OrdersInfo.PlanInfo();

        TNQBillRespFeign tnqBillRespFeign = loanCoreService.queryTnqBillWithPlan(input.getUid(), lendApplyBo.getStageOrderNo());
        if (CollectionUtils.isNotEmpty(tnqBillRespFeign.getLoanList())) {
            LoanInfoNewItemFeign loanInfoNewItemFeign = tnqBillRespFeign.getLoanList().get(0);
            if (CollectionUtils.isNotEmpty(loanInfoNewItemFeign.getTermList())) {
                LoanTermNewItemFeign loanTermNewItemFeign = loanInfoNewItemFeign.getTermList().get(0);
                planInfo.setAmount(LoanCoreProxyUtils.getTermAmt(loanTermNewItemFeign));
                planInfo.setRepaymentDate(loanTermNewItemFeign.getPmtDueDate());
                return planInfo;
            }
        }
        return null;
    }


    public EsignEventInput buildEsignEventInput(LendApplyCommitInput input, LendApplyBo lendApplyBo, LendApplyBo.LendRecordDataBo lendRecordDataBo) {
        return EsignEventInput.builder()
                .bizSerial(input.getBizSerial())
                .lendSource(LendSourceService.transferToAlias(input.getLendSource()))
                .userAccTypeCode(lendRecordDataBo.getUserAccType())
                .orderNo(lendApplyBo.getStageOrderNo())
                .bizType(input.getBizType().name())
                .build();
    }


    /**
     * 重转轻标识构建
     *
     * @param lendResultMsg 借贷结果消息对象，用于设置重转轻标记。
     * @param facts         业务事实数据集合，从中尝试获取重转轻原因代码。
     */
    private void buildH2LFlag(LendResultMsg lendResultMsg, Map<String, Object> facts) {
        try {
            // 尝试从业务事实数据中获取重转轻原因代码
            Object obj = facts.get(BizFlowFactEnum.HEAVY_TO_LIGHT_F_REASON.getKey());
            // 如果找到了重转轻原因代码，则设置借贷结果消息的重转轻标记为1，表示存在重转轻情况
            if (obj != null) {
                lendResultMsg.setHeavyToLight("1");
            } else {
                // 如果没有找到重转轻原因代码，则设置借贷结果消息的重转轻标记为0，表示不存在重转轻情况
                lendResultMsg.setHeavyToLight("0");
            }
        } catch (Exception e) {
            log.warn("发生借款结果消息，处理重转轻标识异常: facts-{}", JSON.toJSONString(facts));
        }
    }
}
