package cn.sunline.cls.own.service.tfc.repay.account.v2;

import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.loan.common.bo.TradeMsgDto;
import cn.caijiajia.loan.common.bo.TransType;
import cn.caijiajia.loan.common.constants.RepayStatusEnum;
import cn.caijiajia.loan.common.msg.dataanalysis.RepaymentMsg;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.cls.base.facility.context.IncomeInfo;
import cn.sunline.cls.base.facility.context.RepayClsLoanInfo;
import cn.sunline.cls.base.facility.converter.LendStatusConverter;
import cn.sunline.cls.base.facility.message.CutMessageItem;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.MessageExcnangeConstant;
import cn.sunline.cls.base.facility.message.manager.LoanSettleMsgManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.base.service.context.repay.ClsRepayContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.*;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Req;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Resp;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 账单制还款入账发送短信
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/10
 */
public class RepayIncomeMessageFilter extends AbstractProcessFilter<ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp>> {

    @Autowired
    private MessageCommonUtil messageCommonUtil;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private LoanCutMsgManager loanCutMsgManager;
    @Autowired
    private AccountService accountService;
    @Autowired
    private LoanSettleMsgManager loanSettleMsgManager;

    @Override
    public ExecuteStatus process(ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp> context) {

        // 调台账和核心消息处理
        RepayIncomeV2Req reqInfo = context.getReqInfo();
        String uid = reqInfo.getUid();

        // 获取还款之后订单信息
        List<RepayClsLoanInfo> postClsLoanInfos = context.getIncomeLoanInfos();
        Map<String, ClsLoan> loanMap = postClsLoanInfos.stream().map(RepayClsLoanInfo::getRepayClsLoan).distinct().collect(Collectors.toMap(ClsLoan::getBillNo, clsLoan -> clsLoan));
        Map<String, ClsTerm> termMap = postClsLoanInfos.stream().map(RepayClsLoanInfo::getRepayClsTerms).flatMap(Collection::stream).distinct().collect(Collectors.toMap(ClsTerm::getTermId, clsTerm -> clsTerm));

        // 获取未结清的最大逾期天数
        Integer unClearedMaxExceedDay = getUnClearedMaxExceedDay(reqInfo.getUid());

        // 消息体
        List<TradeMsgDto> tradeMsgs = Lists.newArrayList();
        Map<String, TradeMsgDto> repayDetailMap = Maps.newHashMap();
        Map<String, List<CutMessageItem>> cutMessageItemMap = Maps.newHashMap();
        HashSet<String> bizTypeSet = new HashSet<>();
        List<RepaymentMsg> repaymentMsgs = Lists.newArrayList();

        List<IncomeInfo> incomeInfos = context.getIncomeInfos();
        for (IncomeInfo incomeInfo : incomeInfos) {
            List<IncomeOrderTrial> incomeOrderTrialList = incomeInfo.getIncomeOrderTrials();

            for (IncomeOrderTrial orderTrial : incomeOrderTrialList) {

                // 构建tradeMsg消息体
                TradeMsgDto tradeMsg = buildTradeMsgDto(reqInfo.getUid(), reqInfo.getOrigExtBizOrderId(), incomeInfo, orderTrial, loanMap, termMap, unClearedMaxExceedDay);
                tradeMsgs.add(tradeMsg);
                // 构建tradeMsgNew消息体
                repayDetailMerge(repayDetailMap, tradeMsg);

                // 构建userExceed消息体
                ClsLoan clsLoan = loanMap.get(orderTrial.getBillNo());
                bizTypeSet.add(clsLoan.getBusinessType());

                Date repayTime = new Date();
                List<IncomePlanTrial> incomePlanTrialList = orderTrial.getIncomePlanTrialList();
                for (IncomePlanTrial planTrial : incomePlanTrialList) {
                    // 构建repaySuccessInfoNew消息体
                    ClsTerm postTerm = termMap.get(planTrial.getTermId());
                    if (postTerm.getTermStatus() == TermStatus.S) {
                        CutMessageItem messageJson = buildCutMessageItem(clsLoan, repayTime);
                        messageJson.setStageList(Lists.newArrayList(postTerm.getTermNo()));
                        List<CutMessageItem> cutMessageItems = cutMessageItemMap.get(clsLoan.getBank());
                        if (CollectionUtils.isEmpty(cutMessageItems)) {
                            cutMessageItems = Lists.newArrayList();
                        }
                        cutMessageItems.add(messageJson);
                        cutMessageItemMap.put(clsLoan.getBank(), cutMessageItems);
                    }

                    // 构建repaymentSuccess消息体
                    RepaymentMsg repaymentMsg = toRepaymentMsg(tradeMsg, clsLoan, postTerm);
                    if (repaymentMsg != null) {
                        repaymentMsgs.add(repaymentMsg);
                    }
                }

            }
        }

        // 发送loan.exchange.repaySuccessInfoNew
        if (CollectionUtils.isNotEmpty(cutMessageItemMap.entrySet())) {
            for (Map.Entry<String, List<CutMessageItem>> entry : cutMessageItemMap.entrySet()) {
                String bank = entry.getKey();
                List<CutMessageItem> cutMessageItems = entry.getValue();
                if (CollectionUtils.isNotEmpty(cutMessageItems)) {
                    for (CutMessageItem cutMessageItem : cutMessageItems) {
                        messageCommonUtil.generateMessageRec(uid,JSONObject.toJSONString(cutMessageItem), MessageExcnangeConstant.LOAN_EXCHANGE_REPAYSUCCESSINFONEW, bank);
                    }
                }
            }
        }

        // 发送loan.exchange.userExceed
        List<ClsLoan> clsLoans = loanInquirer.findLoanByUid(uid);
        loanCutMsgManager.sendCutMsg(uid, Lists.newArrayList(bizTypeSet), clsLoans);
        //资产接入消息
        loanCutMsgManager.sendApiAssetMsg(uid, clsLoans);
        // ~ 更新账户逾期状态，并发送消息
        accountService.updateAccountOverDueStatusAndSendMessage(uid,Lists.newArrayList(bizTypeSet),clsLoans);
        accountService.updateApiAccountOverDueStatusAndSendMessage(uid, clsLoans);

        // 发送loan.exchange.tradeMsgNew
        if (CollectionUtils.isNotEmpty(repayDetailMap.entrySet())) {
            for (Map.Entry<String, TradeMsgDto> entry : repayDetailMap.entrySet()) {
                String bank = entry.getKey();
                TradeMsgDto tradeMsgDto = entry.getValue();
                messageCommonUtil.generateMessageRec(uid,JSON.toJSONString(tradeMsgDto), MessageExcnangeConstant.EXCHANGE_TRADE_MSG_NEW, bank);
            }
        }

        // 发送loan.exchange.tradeMsg
        if (CollectionUtils.isNotEmpty(tradeMsgs)) {
            for (TradeMsgDto tradeMsg : tradeMsgs) {
                messageCommonUtil.generateMessageRec(uid,JSON.toJSONString(tradeMsg), MessageExcnangeConstant.EXCHANGE_TRADE_MSG, null);
            }
        }

        // 发送dataanalysis.exchange.repaymentSuccess
        if (CollectionUtils.isNotEmpty(repaymentMsgs)) {
            for (RepaymentMsg msg : repaymentMsgs) {
                messageCommonUtil.generateMessageRec(uid,JSON.toJSONString(msg), MessageExcnangeConstant.EXCHANGE_DATAANALYSIS_REPAYMENT_SUCCESS, null);
            }
        }

        // 发送订单结清通知
        for (Map.Entry<String, ClsLoan> entry : loanMap.entrySet()) {
            if (entry.getValue().getLoanStatus().isEnd()) {
                loanSettleMsgManager.sendLoanSettleNotice(entry.getKey(), entry.getValue(), null, null);
            }
        }

        return ExecuteStatus.CONTINUE;
    }

    private Integer getUnClearedMaxExceedDay(String uid) {
        List<ClsLoan> clsLoans = loanInquirer.findLoanByUid(uid);
        if (CollectionUtils.isNotEmpty(clsLoans)) {
            return clsLoans.stream()
                    .filter(clsLoan -> clsLoan.getOverdueDays() != null)
                    .max(Comparator.comparing(ClsLoan::getOverdueDays))
                    .map(ClsLoan::getOverdueDays).orElse(0);
        }
        return 0;
    }

    public RepaymentMsg toRepaymentMsg(TradeMsgDto tradeMsgDto, ClsLoan clsLoan, ClsTerm clsTerm) {
        RepaymentMsg repaymentMsg = new RepaymentMsg();
        repaymentMsg.setUid(tradeMsgDto.getUid());
        if (tradeMsgDto.getDeductType() != null) {
            repaymentMsg.setDeductType(tradeMsgDto.getDeductType().name());
        }
        repaymentMsg.setBank(clsLoan.getBank());
        repaymentMsg.setOrderNo(clsLoan.getBillNo());
        repaymentMsg.setOrderStatus(LendStatusConverter.loanCoreLoanStatus2orderStatus(clsLoan.getLoanStatus().name(), clsLoan.getBusinessType(), null, null));
        repaymentMsg.setAssetId(clsLoan.getAssetId());
        repaymentMsg.setPrincipal(Optional.ofNullable(clsTerm.getSchdTotalPrin()).map(BigDecimal::intValue).orElse(0));
        repaymentMsg.setAnnualFeeRate(clsLoan.getIntRate());
        repaymentMsg.setStagePlanNo(clsTerm.getTermId());
        repaymentMsg.setStage(clsTerm.getTermNo());
        repaymentMsg.setFee(Optional.ofNullable(clsTerm.getSchdTotalInt()).map(BigDecimal::intValue).orElse(0));
        int result = 0;
        for (TradeMsgDto.RepayDetail repayDetail : tradeMsgDto.getRepayDetailList()) {
            if (isSameStagePlan(clsLoan, clsTerm, repayDetail)) {
                result += repayDetail.getAmount();
            }
        }
        repaymentMsg.setRepaymentAmount(result);
        repaymentMsg.setLeftPrincipal(Optional.ofNullable(clsTerm.getUnpaidPrin()).map(BigDecimal::intValue).orElse(0));
        repaymentMsg.setLeftFee(Optional.ofNullable(clsTerm.getUnpaidInt()).map(BigDecimal::intValue).orElse(0));
        repaymentMsg.setBusinessType(clsLoan.getBusinessType());
        return repaymentMsg;
    }

    private static boolean isSameStagePlan(ClsLoan clsLoan, ClsTerm clsTerm, TradeMsgDto.RepayDetail repayDetail) {
        return clsLoan.getBillNo().equals(repayDetail.getStageOrderNo()) && clsTerm.getTermNo().equals(repayDetail.getStage());
    }

    /**
     * 构建交易消息体
     *
     * @param uid
     * @param lockSerial
     * @param repayIncomeBo
     * @param unClearedMaxExceedDay
     * @return
     */
    private TradeMsgDto buildTradeMsgDto(String uid, String lockSerial, IncomeInfo repayIncomeBo, IncomeOrderTrial incomeOrderTrial, Map<String, ClsLoan> loanMap, Map<String, ClsTerm> termMap, Integer unClearedMaxExceedDay) {
        List<TradeMsgDto.RepayDetail> repayDetailList = Lists.newArrayList();
        if (incomeOrderTrial == null || StringUtils.isBlank(incomeOrderTrial.getBillNo()) || CollectionUtils.isEmpty(incomeOrderTrial.getIncomePlanTrialList())) {
            return new TradeMsgDto();
        }

        List<IncomePlanTrial> incomePlanTrialList = incomeOrderTrial.getIncomePlanTrialList();
        int totalAmount = incomePlanTrialList.stream().map(IncomePlanTrial::getAdjustAmountInfoMap).mapToInt(value -> getRepayAmount(ComponentsEnum.AMOUNT.name(), value)).sum();
        TradeMsgDto tradeMsg = new TradeMsgDto();
        tradeMsg.setUid(uid);
        tradeMsg.setSuccessAmount(totalAmount);
        tradeMsg.setTotalAmount(totalAmount);
        tradeMsg.setTransType(TransType.USER_PAY);
        tradeMsg.setTransLogId(lockSerial);
        tradeMsg.setIncomeSerial(repayIncomeBo.getExtBizOrderId());
        tradeMsg.setDeductType(Optional.ofNullable(repayIncomeBo.getDeductType()).map(DeductTypeEnum::valueOf).orElse(null));

        String orderNo = incomeOrderTrial.getBillNo();
        ClsLoan clsLoan = loanMap.get(orderNo);
        incomePlanTrialList.forEach(incomePlanTrial -> {
            ClsTerm clsTerm = termMap.get(incomePlanTrial.getTermId());
            AdjustAmountInfoBo adjustAmountInfoBo = Optional.ofNullable(incomePlanTrial.getAdjustAmountInfoMap()).map(it -> it.get(ComponentsEnum.AMOUNT.name())).orElse(null);
            Map<String, AdjustAmountInfoBo> adjustAmountInfoMap = incomePlanTrial.getAdjustAmountInfoMap();
            TradeMsgDto.RepayDetail repayDetail = new TradeMsgDto.RepayDetail();
            repayDetail.setUid(uid);
            repayDetail.setStagePlanNo(clsTerm.getTermId());
            repayDetail.setLeftAmount(Optional.ofNullable(clsTerm.getUnpaidAmt()).map(BigDecimal::intValue).orElse(0));
            if (adjustAmountInfoMap != null) {
                repayDetail.setRepayComponents(adjustAmountInfoMap.keySet().stream().map(ComponentsEnum::valueOf).collect(Collectors.toList()));
                repayDetail.setPrinciple(getRepayAmount(ComponentsEnum.PRINCIPAL.name(), adjustAmountInfoMap));
                repayDetail.setFee(getRepayAmount(ComponentsEnum.FEE.name(), adjustAmountInfoMap));
                repayDetail.setWarrantyFee(getRepayAmount(ComponentsEnum.WARRANTY_FEE.name(), adjustAmountInfoMap));
                repayDetail.setLateFee(getRepayAmount(ComponentsEnum.LATE_FEE.name(), adjustAmountInfoMap));
                repayDetail.setInterest(getRepayAmount(ComponentsEnum.INTEREST.name(), adjustAmountInfoMap));
                repayDetail.setMerchantFee(getRepayAmount(ComponentsEnum.MERCHANT_FEE.name(), adjustAmountInfoMap));
                repayDetail.setPrepaymentFee(getRepayAmount(ComponentsEnum.EARLY_SETTLE_FEE.name(), adjustAmountInfoMap));
                repayDetail.setCompoundInterest(getRepayAmount(ComponentsEnum.COMPOUND_INTEREST.name(), adjustAmountInfoMap));
                repayDetail.setAmcFee(getRepayAmount(ComponentsEnum.AMC_FEE.name(), adjustAmountInfoMap));
            }
            Integer repayAmt = Optional.ofNullable(adjustAmountInfoBo).map(AdjustAmountInfoBo::getRepayValue).map(BigDecimal::intValue).orElse(null);
            repayDetail.setRepayAmount(repayAmt);
            repayDetail.setRealRepayAmount(repayAmt);
            repayDetail.setStageOrderNo(orderNo);
            repayDetail.setStage(clsTerm.getTermNo());
            repayDetail.setTotalStage(clsLoan.getLoanTerm());
            repayDetail.setAmount(repayAmt);
            repayDetail.setOrderBusinessType(Optional.ofNullable(clsLoan.getBusinessType()).map(PayBusinessTypeEnum::valueOf).orElse(null));
            repayDetail.setRepaymentDate(clsTerm.getPmtDueDate());
            repayDetail.setBank(clsLoan.getBank());
            repayDetail.setIncomeSerial(repayIncomeBo.getExtBizOrderId());
            repayDetail.setRepayStatus(RepayStatusEnum.SUCCESS);
            repayDetailList.add(repayDetail);
        });
        tradeMsg.setRepayDetailList(repayDetailList);
        tradeMsg.setExceedDay(unClearedMaxExceedDay);
        tradeMsg.setRepayDetailList(repayDetailList);
        tradeMsg.setRealTotalRepayAmount(totalAmount);
        return tradeMsg;
    }

    /**
     * 获取成分的还款金额
     *
     * @param component
     * @param adjustAmountInfoMap
     * @return
     */
    private Integer getRepayAmount(String component, Map<String, AdjustAmountInfoBo> adjustAmountInfoMap) {
        if (adjustAmountInfoMap != null && adjustAmountInfoMap.containsKey(component)) {
            BigDecimal repayValue = adjustAmountInfoMap.get(component).getRepayValue();
            return Optional.ofNullable(repayValue).map(BigDecimal::intValue).orElse(0);
        }
        return 0;
    }

    /**
     * 根据bank聚合
     *
     * @param repayDetailMap
     * @param tradeMsg
     * @return
     */
    private static Map<String, TradeMsgDto> repayDetailMerge(Map<String, TradeMsgDto> repayDetailMap, TradeMsgDto tradeMsg) {

        tradeMsg.getRepayDetailList().forEach(repayDetail -> {
            String bank = repayDetail.getBank();

            if (repayDetailMap.containsKey(bank)) {
                TradeMsgDto tradeMsgDto = repayDetailMap.get(bank);
                List<TradeMsgDto.RepayDetail> repayDetailList = tradeMsgDto.getRepayDetailList();
                if (repayDetailList == null) {
                    repayDetailList = Lists.newArrayList();
                }
                repayDetailList.add(repayDetail);
                tradeMsgDto.setRepayDetailList(repayDetailList);
                repayDetailMap.put(bank, tradeMsgDto);
            } else {
                List<TradeMsgDto.RepayDetail> repayDetailList = Lists.newArrayList();
                repayDetailList.add(repayDetail);
                TradeMsgDto tradeMsgDto = new TradeMsgDto();
                BeanCopyUtil.copy(tradeMsg, tradeMsgDto);
                tradeMsgDto.setBank(bank);
                tradeMsgDto.setRepayDetailList(repayDetailList);
                repayDetailMap.put(bank, tradeMsgDto);
            }
        });
        return repayDetailMap;
    }

    private CutMessageItem buildCutMessageItem(ClsLoan clsLoan, Date repayTime) {
        CutMessageItem messageJson = new CutMessageItem();
        // 用户uid
        messageJson.setUid(clsLoan.getUid());
        // 资方
        messageJson.setBank(clsLoan.getBank());
        // 产品代码
        messageJson.setProduct(clsLoan.getProductCd());
        //还款日期
        messageJson.setRepayTime(repayTime);
        //借据号
        messageJson.setOrderNo(clsLoan.getBillNo());
        messageJson.setBusinessType(clsLoan.getBusinessType());
        return messageJson;
    }

}
