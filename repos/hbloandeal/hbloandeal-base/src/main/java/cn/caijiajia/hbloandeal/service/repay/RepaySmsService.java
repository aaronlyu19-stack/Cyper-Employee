package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.dict.starter.DictClient;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.hbloandeal.annotation.BizAopSlice;
import cn.caijiajia.hbloandeal.aspect.BizScenario;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.RepayMsgBo;
import cn.caijiajia.hbloandeal.common.constant.RepaymentConstant;
import cn.caijiajia.hbloandeal.common.constant.TransStatusEnum;
import cn.caijiajia.hbloandeal.common.enums.RepayChannel;
import cn.caijiajia.hbloandeal.common.msg.RepayResultWithSceneMsg;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.RepaymentSceneCode;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.delegator.LoanDelegator;
import cn.caijiajia.hbloandeal.domain.RepayLog;
import cn.caijiajia.hbloandeal.domain.RepayLogExample;
import cn.caijiajia.hbloandeal.mapper.RepayLogMapper;
import cn.caijiajia.hbloandeal.producer.HbLoanDealProducer;
import cn.caijiajia.hbloandeal.producer.RepaySmsProducer;
import cn.caijiajia.hbloandeal.service.RepayLogService;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountLimitsService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import cn.caijiajia.loan.intergration.req.TNQBillQueryReq;
import cn.caijiajia.loan.intergration.resp.TNQBillResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.common.Resp.StageOrderInfoResp;
import cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants;
import cn.caijiajia.loanproduct.common.constant.MsgTopic;
import cn.caijiajia.loanproduct.domain.TransLog;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.msg.PayResultItem;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import cn.caijiajia.tradeorder.common.constant.trade.TradeStatus;
import cn.caijiajia.tradeorder.common.req.view.QueryStageOrderDetailsReq;
import cn.caijiajia.tradeorder.common.resp.view.QueryStageOrderDetailsResp;
import cn.caijiajia.tradeorder.common.resp.view.dom.StageOrderDom;
import cn.caijiajia.tradeorder.feignclient.TradeViewFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;

import static cn.caijiajia.hbloandeal.producer.RepaySmsProducer.*;

/**
 * @author wangtingting
 */
@Slf4j
@Service
public class RepaySmsService {

    @Autowired
    private Configs configs;

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private ThirdPayService thirdPayService;

    @Autowired
    private RepayLogMapper repayLogMapper;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private RepaySmsProducer repaySmsProducer;

    @Autowired
    private HbLoanDealProducer hbLoanDealProducer;

    @Autowired
    private AccountService accountService;

    @Autowired
    private NoticeService noticeService;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private LPFunctions lpFunctions;

    @Autowired
    private RepayLogService repayLogService;

    @Autowired
    private AccountLimitsService accountLimitsService;

    @Autowired
    private LoanCoreFeignClient loanCoreFeignClient;

    @Resource
    private DictClient dictClient;

    @Resource
    private TradeViewFeignClient tradeViewFeignClient;

    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;


    @BizAopSlice(scenario = BizScenario.DETAIL_REPAY_RESULT)
    public void sendRepaySensorMsg(RepayLog repayLog) {
        log.info("发送神策消息成功，repayLog:{}", JSON.toJSONString(repayLog));
    }

    @BizAopSlice(scenario = BizScenario.PACK_REPAY_RESULT)
    public void sendPackRepaySensorMsg(RepayLog repayLog) {
        log.info("打包还款发送神策消息成功，repayLog:{}", JSON.toJSONString(repayLog));
    }

    @BizAopSlice(scenario = BizScenario.PACK_REPAY_RESULT)
    public void sendRepayMsg(RepayLog repayLog, String lockSerial) {

        List<String> actualAccountTypeList = Lists.newArrayList(StringUtils.split(repayLog.getBusinessType(), ","));

        String[] orderArr = StringUtils.split(repayLog.getOrderNo(), ",");

        if (RepayChannel.WECHAT.name().equals(repayLog.getRepayChannel())) {
            noticeService.sendWeChatResultNotice(repayLog, lockSerial);
        } else {
            sendPackMsg(repayLog, actualAccountTypeList, orderArr);
        }
    }

    private void sendPackMsg(RepayLog repayLog, List<String> actualAccountTypeList, String[] orderArr) {
        String bizTypeA;
        String bizTypeB;
        String bizTypeC;
        Integer bizTypeAAvailableLimit;
        Integer bizTypeBAvailableLimit;
        Integer bizTypeCAvailableLimit;
        int failAmount = repayLog.getRepayAmount() - repayLog.getSuccessAmount();
        failAmount = Math.max(failAmount, 0);

        LimitDetailResp limitDetailResp = accountLimitsService.calcLimitDetail(repayLog.getUid(), null);
        List<String> bizTypeList = lpFunctions.toBizTypeList(actualAccountTypeList);
        List<BizTypeLimit> limitList = Lists.newArrayList();
        if (MapUtils.isNotEmpty(limitDetailResp.getBizTypeLimitMap())) {
            Map<String, BizTypeLimit> limitMap = limitDetailResp.getBizTypeLimitMap();
            for (String bizType : bizTypeList) {
                if (limitMap.get(bizType) != null) {
                    limitList.add(limitMap.get(bizType));
                }
            }
        }
        if (CollectionUtils.isEmpty(limitList)) {
            log.error("获取用户可用额度失败,该用户UID:" + repayLog.getUid());
            throw new CjjClientException(ErrorResponseConstants.GET_AVAILABLE_LIMIT_ERROR_CODE, ErrorResponseConstants.GET_AVAILABLE_LIMIT_ERROR_MSG);
        }
        log.info("增加channel判断{}", JSON.toJSONString(limitList));
        BizTypeLimit hugeLoanLimit = sortAndRemoveHugeLoanAccounts(limitList);
        CardBo cardBo = cardDelegator.getCardsByCardId(repayLog.getRepayCardId());
        if (cardBo == null) {
            cardBo = new CardBo();
        }

        RepayMsgBo packRepaymentMsgBo = RepayMsgBo.builder()
                .uid(repayLog.getUid())
                .cardNo(StringUtils.isBlank(cardBo.getCardNo()) ? null : cardBo.getCardNo().substring(cardBo.getCardNo().length() - 4))
                .failAmount(failAmount)
                .successAmount(repayLog.getSuccessAmount())
                .bankName(StringUtils.isBlank(cardBo.getBankName()) ? null : cardBo.getBankName())
                .totalAvailableLimit(limitDetailResp.getTotalLimit().getAvailableLimit().toString())
                .transLogId(repayLog.getRepayLogId())
                .orderCount(orderArr.length)
                .build();

        int deductAmount = repayLogService.getDeductAmount(repayLog);
        packRepaymentMsgBo.setEarlySettleDeductAmount(MoneyUtil.fenInteger2YuanBigDecimal(deductAmount));

        if (failAmount > 0) {
            packRepaymentMsgBo.setGuide2PlanWords(buildGuide2PlanWords(repayLog));
            if (StringUtils.isNotEmpty(repayLog.getFailCause())) {
                packRepaymentMsgBo.setFailCause(repayLog.getFailCause());
            }
        }

        // 重资产大额贷账户无恢复额度的概念，所以短信附带恢复额度的内容时，不应包含重资产大额贷账户
        // 增加channel   http://wiki.caijj.net/pages/viewpage.action?pageId=128168809
        if (hugeLoanLimit != null && CollectionUtils.isEmpty(limitList)) {
            try {
                log.info("获取channel:{}", JSON.toJSONString(hugeLoanLimit));
                TNQBillQueryReq tnqBillQueryReq = TNQBillQueryReq.builder().uid(repayLog.getUid()).billNos(Lists.newArrayList(orderArr)).range(ContractQueryRangeEnum.LOAN.getRange()).build();
                TNQBillResp tnqBillResp = loanCoreFeignClient.tnqBill(tnqBillQueryReq);
                if (tnqBillResp != null && CollectionUtils.isNotEmpty(tnqBillResp.getLoanList())) {
                    packRepaymentMsgBo.setChannel(tnqBillResp.getLoanList().get(0).getChannel());
                }
            } catch (Exception e) {
                log.warn("{} 获取渠道信息失败", repayLog.getUid());
            }
            packRepaymentMsgBo.setTrigger(EXCHANGE_PACK_REPAYMENT_HUGE_LOAN_ALONE);
        }
        if (limitList.size() >= 1) {
            bizTypeA = conversionBizType(limitList.get(0).getBizType());
            bizTypeAAvailableLimit = limitList.get(0).getTotalLimit().getAvailableLimit();
            packRepaymentMsgBo.setBizTypeA(bizTypeA);
            packRepaymentMsgBo.setBizTypeAAvailableLimit(bizTypeAAvailableLimit);
            packRepaymentMsgBo.setTrigger(EXCHANGE_PACK_REPAYMENT_ALONE);
        }
        if (limitList.size() >= 2) {
            bizTypeB = conversionBizType(limitList.get(1).getBizType());
            bizTypeBAvailableLimit = limitList.get(1).getTotalLimit().getAvailableLimit();
            packRepaymentMsgBo.setBizTypeB(bizTypeB);
            packRepaymentMsgBo.setBizTypeBAvailableLimit(bizTypeBAvailableLimit);
            packRepaymentMsgBo.setTrigger(EXCHANGE_PACK_REPAYMENT);
        }
        if (limitList.size() >= 3) {
            bizTypeC = conversionBizType(limitList.get(2).getBizType());
            bizTypeCAvailableLimit = limitList.get(2).getTotalLimit().getAvailableLimit();
            packRepaymentMsgBo.setBizTypeC(bizTypeC);
            packRepaymentMsgBo.setBizTypeCAvailableLimit(bizTypeCAvailableLimit);
            packRepaymentMsgBo.setTrigger(EXCHANGE_PACK_REPAYMENT_THREE);
        }

        repaySmsProducer.sendRepayMsg(packRepaymentMsgBo);
    }

    public void sendEnjoyPayMsg(RepayLog repayLog, List<PayResultItem> payResultItemList, int earlySettleDeductAmount) {
        CardBo cardBo = new CardBo();
        if (!RepayChannel.WECHAT.name().equals(repayLog.getRepayChannel())) {
            cardBo = cardDelegator.getCardsByCardId(repayLog.getRepayCardId());
            if (cardBo == null) {
                cardBo = new CardBo();
            }
        }
        Map<String, Object> params = Maps.newHashMap();
        int failAmount = repayLog.getRepayAmount() - repayLog.getSuccessAmount();
        failAmount = Math.max(failAmount, 0);
        //获取账户额度信息
        AccountResp account = accountService.getAccountLimit(repayLog.getUid(), "HB_MICROCREDITBILL_LV1");

        String status = "";
        if (TransStatusEnum.PAY_FAILED.name().equals(repayLog.getStatus())) {
            status = TradeStatus.FAILURE.name();
        } else if (TransStatusEnum.PAY_PART_SUCCESS.name().equals(repayLog.getStatus())) {
            status = TradeStatus.PART_SUCCESS.name();
        } else if (TransStatusEnum.PAY_SUCCESS.name().equals(repayLog.getStatus())) {
            status = TradeStatus.SUCCESS.name();
        }

        Integer cardSuccessAmount = payResultItemList.stream().filter(payResultItem -> PayType.DEBIT_CARD.equals(payResultItem.getPayType()))
                .findFirst().orElse(new PayResultItem()).getSuccessAmount();
        Integer weChatSuccessAmount = payResultItemList.stream().filter(payResultItem -> PayType.WECHAT_PAY.equals(payResultItem.getPayType()))
                .findFirst().orElse(new PayResultItem()).getSuccessAmount();
        Integer overPaySuccessAmount = payResultItemList.stream().filter(payResultItem -> PayType.OVER_PAY.equals(payResultItem.getPayType()))
                .findFirst().orElse(new PayResultItem()).getSuccessAmount();

        params.put("uid", repayLog.getUid());
        params.put("cardNo", StringUtils.isBlank(cardBo.getCardNo()) ? null : cardBo.getCardNo().substring(cardBo.getCardNo().length() - 4));
        params.put("failAmount", failAmount);
        params.put("successAmount", repayLog.getSuccessAmount());
        params.put("totalAvailableLimit", account.getAvailableLimit());
        params.put("productType", repayLog.getBusinessType());
        params.put("repaymentAmount", repayLog.getRepayAmount());
        params.put("bankName", StringUtils.isBlank(cardBo.getBankName()) ? null : cardBo.getBankName());
        params.put("repayChannel", repayLog.getRepayChannel());
        params.put("repayStatus", status);
        params.put("cardSuccessAmount", LoandealUtils.nvl(cardSuccessAmount, 0));
        params.put("weChatSuccessAmount", LoandealUtils.nvl(weChatSuccessAmount, 0));
        params.put("overPaySuccessAmount", LoandealUtils.nvl(overPaySuccessAmount, 0));
        params.put("earlySettleDeductAmount", MoneyUtil.fenInteger2YuanBigDecimal(earlySettleDeductAmount));
        params.put("transLogId", repayLog.getRepayLogId());
        if (LoandealUtils.nvl(overPaySuccessAmount, 0) > 0) {
            params.put("useOverpayment", "1");
            params.put("overpaymentAmount", overPaySuccessAmount);
        } else {
            params.put("useOverpayment", "0");
        }
        if (LoandealUtils.nvl(failAmount, 0) > 0) {
            params.put("failCause", repayLog.getFailCause());
        }
        params.put("trigger", MsgTopic.EXCHANGE_ENJOY_PAY_REPAYMENT);

        repaySmsProducer.sendEnjoyPayMsg(params);
    }

    private String buildGuide2PlanWords(RepayLog repayLog) {
        StringBuilder rtnWordsBuilder = new StringBuilder();
        String guideWords = configs.getRepayMsgConfig().get("guideWords");
        String prefixUrl = configs.getRepayMsgConfig().get("prefixUrl");
        String prefixWords = configs.getRepayMsgConfig().get("prefixWords");
        Integer lengthLimit = Integer.valueOf(configs.getRepayMsgConfig().get("lengthLimit"));
        rtnWordsBuilder.append(prefixWords);
        RepayLogExample example = new RepayLogExample();
        example.createCriteria().andParentLogIdEqualTo(repayLog.getRepayLogId());
        List<RepayLog> childTransLogs = repayLogMapper.selectByExample(example);
        Integer count = 1;
        for (RepayLog childTransLog : childTransLogs) {
            if (childTransLog.getSuccessAmount() < childTransLog.getRepayAmount()) {
                String[] orderNos = childTransLog.getOrderNo().split(",");
                List<String> orderNoList = Lists.newArrayList(orderNos);
                for (String orderNo : orderNoList) {
                    if (BusinessTypeEnum.BALANCE_TRANSFER == getBusinessType(orderNo) &&
                            isSupportWeChatPay(childTransLog)) {
                        if (rtnWordsBuilder.toString().length() < lengthLimit) {
                            rtnWordsBuilder.append(guideWords)
                                    .append(count.toString())
                                    .append(":")
                                    .append(prefixUrl)
                                    .append(getOrderID(orderNo, childTransLog))
                                    .append("&bizType=")
                                    .append(getBusinessType(orderNo).toString());
                            count++;
                        }
                    }
                }
            }
        }
        if (rtnWordsBuilder.toString().length() == prefixWords.length()) {
            return "。";
        }
        return rtnWordsBuilder.toString();
    }

    private String conversionBizType(String bizType) {
        if (BizTypeCode.BUSINESS_LOAN.name().equals(bizType)) {
            return BizTypeCode.BUSINESS_LOAN.getCaption();
        }
        if (BizTypeCode.HB_IMPREST.name().equals(bizType)) {
            return BizTypeCode.HB_IMPREST.getCaption();
        }
        return cn.caijiajia.loanproduct.common.constant.BusinessTypeEnum.valueOf(bizType).getDesp();
    }

    private BizTypeLimit sortAndRemoveHugeLoanAccounts(List<BizTypeLimit> limitList) {
        BizTypeLimit hugeLoanLimit = null;
        Iterator<BizTypeLimit> iterator = limitList.iterator();
        while (iterator.hasNext()) {
            BizTypeLimit bizTypeLimit = iterator.next();
            if (BusinessTypeEnum.HUGE_LOAN.toString().equals(bizTypeLimit.getBizType())) {
                hugeLoanLimit = bizTypeLimit;
                iterator.remove();
            }
        }

        limitList.sort(Comparator.comparingInt(o -> getBizTypeValue(o.getBizType())));
        return hugeLoanLimit;
    }

    private int getBizTypeValue(String bizType) {
        if (BizTypeCode.BALANCE_TRANSFER.name().equals(bizType)) {
            return 10;
        } else if (BizTypeCode.CREDIT_TRANSACTION.name().equals(bizType)) {
            return 20;
        } else if (BizTypeCode.CASH.name().equals(bizType)) {
            return 30;
        } else {
            return 500;
        }
    }

    private BusinessTypeEnum getBusinessType(String orderNo) {
        BusinessTypeEnum businessType = BusinessTypeEnum.BALANCE_TRANSFER;
        if (orderNo.startsWith("BT")) {
            businessType = BusinessTypeEnum.BALANCE_TRANSFER;
        } else if (orderNo.startsWith("CT")) {
            businessType = BusinessTypeEnum.CREDIT_TRANSACTION;
        } else if (orderNo.startsWith("CH")) {
            businessType = BusinessTypeEnum.CASH;
        }
        return businessType;
    }

    private boolean isSupportWeChatPay(RepayLog repayLog) {
        List<String> orderNoList = Lists.newArrayList(StringUtils.split(repayLog.getOrderNo(), ","));
        StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(repayLog.getUid(), null, orderNoList, null, false, null);
        if (ordersInfo != null && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
            return ordersInfo.getOrdersInfoList().stream().allMatch(orderInfo -> BooleanUtils.isTrue(thirdPayService.isSupportWeChatPay(orderInfo.getBank())));
        }
        return false;
    }

    private String getOrderID(String orderNo, RepayLog repayLog) {
        String result = "";
        try {
            if (StringUtils.isBlank(repayLog.getOrderNo())) {
                return null;
            }
            StageOrderInfoResp stageOrderInfoResp = loanDelegator.getOrders(repayLog.getUid(), Lists.newArrayList(repayLog.getBusinessType()), orderNo, false);
            if (stageOrderInfoResp == null || CollectionUtils.isEmpty(stageOrderInfoResp.getOrderInfoList())) {
                return orderNo;
            }

            return stageOrderInfoResp.getOrderInfoList().get(0).getCusOrderNo() == null ? stageOrderInfoResp.getOrderInfoList().get(0).getOrderNo() : stageOrderInfoResp.getOrderInfoList().get(0).getCusOrderNo();
        } catch (Exception e) {
            log.error("获取订单失败: orderNo is " + orderNo + " result is " + result, e);
            return null;
        }
    }

    /**
     * 处理带场景码的通知
     *
     * @param repayApplyResultMsg
     */

    public void handleRepayCodeSence(RepayApplyResultMsg repayApplyResultMsg, String failedMsg, Boolean isEnjoyPay,String operationType) {
        String businessType;
        String channel = null;
        String productCds = null;
        Map<String, String> orderMap = Maps.newHashMap();
        orderMap.put("channel", channel);
        orderMap.put("productCds", productCds);

        if (Boolean.TRUE.equals(isEnjoyPay)) {
            businessType = "ENJOY_PAY";
            pickOrderChannel(repayApplyResultMsg.getStageOrderNoList(), repayApplyResultMsg.getUid(), orderMap);
            channel = "HNB";
            productCds = orderMap.get("productCds");
        } else {
            pickOrderChannel(repayApplyResultMsg.getStageOrderNoList(), repayApplyResultMsg.getUid(), orderMap);
            productCds = orderMap.get("productCds");
            channel = orderMap.get("channel");
            businessType = getBusinessTypeByOrder(repayApplyResultMsg.getUid(), repayApplyResultMsg.getStageOrderNoList());
        }
        RepayResultWithSceneMsg repayResultWithSceneMsg = RepayResultWithSceneMsg.builder()
                .uid(repayApplyResultMsg.getUid())
                .repayStatus(repayApplyResultMsg.getStatus().getCaption())
                .sceneCode(repayApplyResultMsg.getSceneCode())
                .reduceAmount(repayApplyResultMsg.getReduceAmount())
                .rebackAmount(repayApplyResultMsg.getRebackAmount())
                .rebackChannel(handleRebackChannel(repayApplyResultMsg))
                .repaySuccessAmount(repayApplyResultMsg.getSuccessAmount())
                .repayFailureAmount(repayApplyResultMsg.getFailureAmount())
                .businessType(businessType)
                .failCauseForCustomer(null != failedMsg ? failedMsg : handleFailedMsg(repayApplyResultMsg.getStatus(), repayApplyResultMsg.getStandardCodeList()))
                .repayWay(handleRepayWay(repayApplyResultMsg.getUid(), repayApplyResultMsg.getPayResultItemList()))
                .channel(channel)
                .productCds(productCds)
                .operationType(operationType)
                .build();

        hbLoanDealProducer.sendRepayMsgWithScene(repayResultWithSceneMsg);

    }

    private String handleRebackChannel(RepayApplyResultMsg repayApplyResultMsg) {
        if (StringUtils.isBlank(repayApplyResultMsg.getRebackChannel())) {
            return null;
        }
        if ("DEBIT".equalsIgnoreCase(repayApplyResultMsg.getRebackChannel())) {
            return "还享花溢缴款帐户";
        }

        if ("DEBIT_CARD".equalsIgnoreCase(repayApplyResultMsg.getRebackChannel())) {
            return "储蓄卡尾号" + repayApplyResultMsg.getRebackCardNo().substring(repayApplyResultMsg.getRebackCardNo().length() - 4);
        }

        if (RepaymentSceneCode.early_settle_rep.name().equals(repayApplyResultMsg.getSceneCode()) &&
                StringUtils.isNotBlank(repayApplyResultMsg.getRebackChannel())) {
            return "储蓄卡" + repayApplyResultMsg.getRebackChannel();
        }
        return null;

    }

    /**
     * 获取bussinessType
     *
     * @param uid
     * @param orderArrs
     * @return
     */
    public String getBusinessTypeByOrder(String uid, List<String> orderArrs) {
        try {
            if (CollectionUtils.isNotEmpty(orderArrs)) {
                QueryStageOrderDetailsResp queryStageOrderDetailsResp = tradeViewFeignClient.queryStageOrderDetails(QueryStageOrderDetailsReq.builder().uid(uid).orderNo(orderArrs.get(0)).build());
                if (null != queryStageOrderDetailsResp.getStageOrderDom()) {
                    log.info("orderNo:{}; get businessType: {}", orderArrs.get(0), queryStageOrderDetailsResp.getStageOrderDom().getBusinessType());
                    return queryStageOrderDetailsResp.getStageOrderDom().getBusinessType();
                }
                return null;
            }
        } catch (Exception e) {
            log.warn("{} getBusinessTypeByOrder {}", uid, JSON.toJSONString(orderArrs));

        }
        return null;
    }

    /**
     * 获取还款方式
     *
     * @param repayItems
     * @return
     */
    private String handleRepayWay(String uid, List<PayResultItem> repayItems) {
        String repayWay = null;
        try {
            for (PayResultItem payResultItem : repayItems) {
                if (PayType.WECHAT_PAY.equals(payResultItem.getPayType())) {
                    repayWay = "微信";
                    break;
                } else if (PayType.ALIPAY_SDK.equals(payResultItem.getPayType())) {
                    repayWay = "支付宝";
                    break;
                } else if (PayType.DEBIT_CARD.equals(payResultItem.getPayType())) {
                    repayWay = "储蓄卡" + payResultItem.getPayInstrumentNo().substring(payResultItem.getPayInstrumentNo().length() - 4);
                    break;
                } else if (PayType.AO_OFFLINE_PAY.equals(payResultItem.getPayType())) {
                    repayWay = "对公还款" + payResultItem.getPayInstrumentNo().substring(payResultItem.getPayInstrumentNo().length() - 4);
                    break;
                } else if (PayType.BALANCE_PAY.equals(payResultItem.getPayType()) || PayType.OVER_PAY.equals(payResultItem.getPayType())) {
                    repayWay = "溢缴款";
                } else {
                    log.warn("场景码发送缺少支付方式映射，{}", payResultItem.getPayType());
                }
            }
        } catch (Exception e) {
            log.warn("{} handleRepayWay {}", uid, e.getMessage());

        }
        return repayWay;
    }

    /**
     * 处理失败原因
     *
     * @param status
     * @param errorCodes
     * @return
     */
    public String handleFailedMsg(RepayStatus status, List<String> errorCodes) {
        if (RepayStatus.SUCCESS.equals(status)) {
            return null;
        }
        if (!errorCodes.isEmpty()) {
            return getErrorMsg(errorCodes.get(0));
        }

        return null;
    }

    /**
     * 从字典配置中获取失败原因
     *
     * @param errMsgCode
     * @return
     */
    public String getErrorMsg(String errMsgCode) {
        try {
            if (configs.getRepayFaildMsgFromDict() == 0 && "P999999".equals(errMsgCode)) {
                return null;
            }
            if (null != errMsgCode) {
                DictItem dictMsg = dictClient.getDictItem(RepaymentConstant.REPAY_ERROR_MSG, errMsgCode);
                if (null == dictMsg || null == dictMsg.getDictCode()) {
                    if (configs.getRepayFaildMsgFromDict() == 1) {
                        dictMsg = dictClient.getDictItem(RepaymentConstant.REPAY_ERROR_MSG, RepaymentConstant.DEFAULT);
                    } else {
                        return null;
                    }
                }
                return dictMsg.getDictItemName();
            }
        } catch (Exception e) {
            log.error("从字典配置中获取失败原因错误:{};{}", errMsgCode, e);
        }

        return null;
    }

    /**
     * 获取channel字段
     *
     * @param orderIds
     * @param uid
     * @return
     */
    private void pickOrderChannel(List<String> orderIds, String uid, Map<String, String> orderMap) {
        try {
            Set<String> channels = Sets.newHashSet();
            Set<String> productCds = Sets.newHashSet();
            List<String> channelList = Lists.newArrayList();
            List<String> productCdList = Lists.newArrayList();
            List<Future<StageOrderDom>> channelAndProductCdFuture = Lists.newArrayList();
            for (String orderId : orderIds) {
                Future<StageOrderDom> channelStr = taskExecutor.submit(() -> {
                    QueryStageOrderDetailsResp queryStageOrderDetailsResp = tradeViewFeignClient.queryStageOrderDetails(QueryStageOrderDetailsReq.builder().uid(uid).orderNo(orderId).build());
                    if (null != queryStageOrderDetailsResp.getStageOrderDom()) {
                        return queryStageOrderDetailsResp.getStageOrderDom();
                    }
                    return null;
                });
                channelAndProductCdFuture.add(channelStr);
            }


            for (Future<StageOrderDom> channelTask : channelAndProductCdFuture) {
                try {
                    if (channelTask != null) {
                        String channelString = channelTask.get().getChannel();
                        channels.add(channelString);
                        String productCdString = channelTask.get().getProductCd();
                        if (StringUtils.isNotEmpty(productCdString)) {
                            productCds.add(productCdString);
                        }
                    } else {
                        channels.add("unknown");
                        productCds.add("unknown");
                    }

                } catch (Exception e) {
                    // do nothing
                    log.warn("获取channel 出错:{}", e);
                }
            }
            log.info("channel info {}, {}", JSON.toJSONString(channels),JSON.toJSONString(productCds));
            if (channels.isEmpty()) {
                channels.add("unknown");
            }
            if (productCds.isEmpty()) {
                productCds.add("unknown");
            }
            channelList.addAll(channels);
            productCdList.addAll(productCds);
            orderMap.put("channel", Joiner.on(",").join(channelList));
            orderMap.put("productCds", Joiner.on(",").join(productCdList));

            log.info("{} orderMap is {}", uid, JSON.toJSONString(orderMap));

        } catch (Exception e) {
            // do nothing
            log.warn("获取channel pickOrderChannel出错:{}", e);

        }
    }
}
