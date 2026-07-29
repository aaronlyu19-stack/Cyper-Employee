package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.cashier.common.constant.TransType;
import cn.caijiajia.cashier.common.req.BanlanceWithDrawReq;
import cn.caijiajia.cashier.common.resp.BanlanceWithDrawResp;
import cn.caijiajia.cashier.common.resp.vo.TransResultMsgVo;
import cn.caijiajia.cashier.feignclient.BanlanceFeignclient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constants.WithdrawStatus;
import cn.caijiajia.hbloandeal.common.req.OverPaymentWithdrawReq;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.OverPaymentWithdrawResp;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.OverPaymentWithdrawTransLogResp;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.WithdrawTransLog;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.TradeOrderFeignClient;
import cn.caijiajia.hbloandeal.delegator.VcodeFeignClient;
import cn.caijiajia.hbloandeal.domain.OverpaymentTransLog;
import cn.caijiajia.hbloandeal.domain.OverpaymentTransLogExample;
import cn.caijiajia.hbloandeal.mapper.OverpaymentTransLogMapper;
import cn.caijiajia.hbloandeal.producer.WithDrawPushMessageProducer;
import cn.caijiajia.hbloandeal.service.card.DebitCardListService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.loanproduct.common.Resp.creditcardpayment.HbDebitCardForOverPayment;
import cn.caijiajia.loanproduct.common.Resp.enjoypay.DebitCardListVo;
import cn.caijiajia.loanproduct.common.Resp.enjoypay.OverPaymentCashResp;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.req.MerchPayReq;
import cn.caijiajia.paymentcore.common.bo.BalanceWithdrawPayInfo;
import cn.caijiajia.tradecommon.tradebase.enums.BizTypeCode;
import cn.caijiajia.tradeorder.common.constant.trade.TradeBizCode;
import cn.caijiajia.tradeorder.common.constant.trade.TradeBizType;
import cn.caijiajia.tradeorder.common.msg.TradeResultMsg;
import cn.caijiajia.tradeorder.common.req.trade.TradeSubmitReq;
import cn.caijiajia.tradeorder.common.resp.trade.TradeSubmitResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.text.DecimalFormat;
import java.util.*;

@Service
@Slf4j
public class EnjoyPayOverPaymentService {

    @Autowired
    private DebitCardListService debitCardListService;

    @Autowired
    private TradeOrderFeignClient tradeOrderDelegator;

    @Autowired
    private VcodeFeignClient vcodeDelegator;

    @Autowired
    private OverpaymentTransLogMapper overpaymentTransLogMapper;

    @Autowired
    private WithDrawPushMessageProducer withDrawPushMessageProducer;

    @Autowired
    private AccountBalanceFeignClient accountBalanceFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private BanlanceFeignclient banlanceFeignclient;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Resource
    private CustomerSdkSupportService customerSdk;

    private static String REQUEST_SOURCE = "hbloandeal";

    private static String VCODE_SCENE = "SEND_VCODE";

    /**
     * 获取 溢缴款提现页面
     *
     * @return
     * @Param
     */
    public OverPaymentCashResp getOverPaymentCash() {
        DecimalFormat df = new DecimalFormat("0.00");
        Map<String, String> overPayCashPageConfig = configs.getOverPayCashPageConfigs();
        DebitCardListVo debitCardListVo
                = debitCardListService.getUserCardList(null, null, null, "ENJOY_PAY");
        debitCardListVo.setAddDebitCardTip("请添加");
        List<HbDebitCardForOverPayment> debitCardList = debitCardListVo.getDebitCardList();
        for (HbDebitCardForOverPayment hbDebitCardForOverPayment : debitCardList) {
            if (!hbDebitCardForOverPayment.isAvailable()) {
                hbDebitCardForOverPayment.setTip(overPayCashPageConfig.get("failedTip"));
            } else {
                hbDebitCardForOverPayment.setTip(overPayCashPageConfig.get("successTip"));
            }
        }
        Integer overPaymentAmount = getAccountBalanceInfo() == null ? 0 : getAccountBalanceInfo().getAvailableBalance();

        Map<String, Object> overPaymentRichText = configs.getOverPaymentRichTextConfigs();
        if (null == overPayCashPageConfig || null == overPaymentRichText) {
            throw new CjjClientException(ErrorResponseConstants.CONF_PLUS_NULL_CODE, ErrorResponseConstants.CONF_PLUS_NULL_MSG);
        }
        String title = overPayCashPageConfig.get("title");
        String desc = String.valueOf(overPaymentRichText.get("desc")).replace("{amount}", df.format(overPaymentAmount / 100D));

        return OverPaymentCashResp.builder()
                .debitCardListVo(debitCardListVo)
                .desc(desc)
                .overPaymentAmount(overPaymentAmount)
                .overPaymentAmountStr(df.format(overPaymentAmount / 100D))
                .title(title)
                .build();
    }

    /**
     * 获取 溢缴款相关信息
     *
     * @return
     * @Param
     */
    public GetBalanceResp getAccountBalanceInfo() {
        String uid = ParameterThreadLocal.getUid();
        GetBalanceResp accountBalance = null;
        try {
            //溢缴款账户
            //List<GetBalanceResp> list = accountBalanceRpc.listBalances(getBalanceReq);
            List<GetBalanceResp> list = accountBalanceFeignClient.listBalances(uid, AccountTypeEnum.DEBIT, Lists.newArrayList(BizTypeCode.ENJOY_PAY.name()));
            if (CollectionUtils.isNotEmpty(list)) {
                accountBalance = list.get(0);
            }
        } catch (Exception e) {
            log.warn("accountBalanceRpc.listBalances fail uid:" + uid);
        }
        return accountBalance;
    }

    /**
     * 溢缴款提现
     *
     * @return
     * @Param
     */
    public OverPaymentWithdrawResp overPaymentWithdraw(OverPaymentWithdrawReq withdrawReq) {
        DecimalFormat df = new DecimalFormat("0.00");
        String uid = ParameterThreadLocal.getUid();
        if (VCODE_SCENE.equals(withdrawReq.getScene())) {
            Map<String, String> params = new HashMap<>(8);
            params.put("mobile", withdrawReq.getMobile());
            params.put("seqNo", withdrawReq.getSeqNo());
            params.put("vcode", withdrawReq.getVcode());
            vcodeDelegator.verifyCode(params);
        } else {
            throw new CjjClientException(ErrorResponseConstants.V_CODE_SENCE_ERRPR_CODE,
                    ErrorResponseConstants.V_CODE_SENCE_ERRPR_MSG);
        }
        Function[] functions = new Function[1];
        functions[0] = Function.BALANCE_TRANSFER;
        CardType[] cardTypes = new CardType[1];
        cardTypes[0] = CardType.DEBIT;
        // 客户中心sdk迁移
        List<CardBo> cardList = JSON.parseArray(JSONObject.toJSONString(customerSdk.getCards(uid, functions, cardTypes, null, false).getCards()), CardBo.class);
        boolean verifyDebitCard = false;
        for (CardBo cardBo : cardList) {
            if (cardBo != null && (withdrawReq.getCardId().equals(cardBo.getCardId()))) {
                verifyDebitCard = true;
            }
        }
        if (!verifyDebitCard) {
            throw new CjjClientException(ErrorResponseConstants.VERIFY_OVER_PAYMENT_DEBIT_CARD_ERROR_CODE,
                    ErrorResponseConstants.VERIFY_OVER_PAYMENT_DEBIT_CARD_ERROR_MSG);
        }
        String bizSerial = UUID.randomUUID().toString();
        String accountNo = getAccountBalanceInfo() == null ? null : getAccountBalanceInfo().getAccountNo();
        Integer availableBalance = getAccountBalanceInfo() == null ? 0 : getAccountBalanceInfo().getAvailableBalance();
        Integer overPaymentAmount = withdrawReq.getOverPaymentAmount();
        if (overPaymentAmount - availableBalance != 0) {
            throw new CjjClientException(ErrorResponseConstants.VERIFY_OVER_PAYMENT_AMOUNT_ERROR_CODE,
                    ErrorResponseConstants.VERIFY_OVER_PAYMENT_AMOUNT_ERROR_MSG);
        }
        // 客户中心sdk迁移
        CardWrapper cardWrapper = customerSdk.getCard(uid,withdrawReq.getCardId());
        String cardNo = (cardWrapper != null && cardWrapper.getCard() != null) ? cardWrapper.getCard().getCardNo() : "";
        String name = (cardWrapper != null && cardWrapper.getCard() != null) ? cardWrapper.getCard().getUname() : "";
        String bankName = (cardWrapper != null && cardWrapper.getCard() != null) ? cardWrapper.getCard().getBankName() : "";
        // 溢缴款提现message
        Map<String, Object> overPaymentRichText = configs.getOverPaymentRichTextConfigs();
        String message = String.valueOf(overPaymentRichText.get("message")).replace("{amount}", df.format(overPaymentAmount / 100D));
        OverPaymentWithdrawResp resp = new OverPaymentWithdrawResp();
        try {
            // 提现状态
            String transStatus;
            if (switchConfigService.paymentCoreOfflineSwitch()) {
                // 新链路 Cashier -> paymentcore
                transStatus = getTransStatusFromCashier(uid, bizSerial, accountNo, overPaymentAmount, cardNo, name, message, resp);
            } else {
                // 老链路 traderorder -> paymentcore
                transStatus = getTransStatusFromTradeOrder(accountNo, uid, name, bizSerial, overPaymentAmount, cardNo, message, resp);
            }
            // 插入溢缴款提现流水表
            insertOverPaymentTransLog(uid, bizSerial, overPaymentAmount, cardNo, bankName, transStatus);
        } catch (Exception e) {
            log.warn("tradeOrderRpc.tradeSubmit fail uid:" + uid + e);
        }
        return resp;
    }

    /**
     * 获取提现状态 from cashier
     *
     * @param uid
     * @param bizSerial
     * @param accountNo
     * @param overPaymentAmount
     * @param cardNo
     * @param name
     * @param message
     * @param resp
     * @return
     */
    private String getTransStatusFromCashier(String uid, String bizSerial, String accountNo, Integer overPaymentAmount, String cardNo, String name, String message, OverPaymentWithdrawResp resp) {
        BanlanceWithDrawReq banlanceWithDrawReq = BanlanceWithDrawReq.builder()
                .bizSerial(bizSerial)
                .uid(uid)
                .accountNo(accountNo)
                .amount(overPaymentAmount)
                .bizCode(TradeBizCode.BALANCE_WITHDRAW.name())
                .cardNo(cardNo)
                .cardType("DEBIT")
                .name(name)
                .remark(configs.getOverPaymentRemark())
                .requestSource(REQUEST_SOURCE)
                .transType(TransType.BALANCE_WITHDRAW).build();

        BanlanceWithDrawResp banlanceWithDrawResp = banlanceFeignclient.banlanceWithDraw(banlanceWithDrawReq);
        if (banlanceWithDrawResp != null) {
            resp.setWithdrawStatus(WithdrawStatus.valueOf(banlanceWithDrawResp.getHandleStatus())
                    .getDesc(banlanceWithDrawResp.getHandleStatus()));
            resp.setMessage(message);
            resp.setTitle(null);
            return banlanceWithDrawResp.getHandleStatus();
        }
        return "";
    }

    /**
     * 插入溢缴款流水表
     *
     * @param uid
     * @param bizSerial
     * @param overPaymentAmount
     * @param cardNo
     * @param bankName
     * @param transStatus
     */
    private void insertOverPaymentTransLog(String uid, String bizSerial, Integer overPaymentAmount, String cardNo, String bankName, String transStatus) {
        OverpaymentTransLog transLog = new OverpaymentTransLog();
        transLog.setUid(uid);
        transLog.setTransLogId(bizSerial);
        transLog.setWithdrawAmount(overPaymentAmount);
        transLog.setCardNo(cardNo);
        transLog.setCardBankName(bankName);
        transLog.setTransStatus(transStatus);
        transLog.setCreatedAt(new Date());
        transLog.setUpdatedAt(new Date());
        transLog.setReqId("");
        overpaymentTransLogMapper.insertSelective(transLog);
    }

    /**
     * 返回提现状态
     *
     * @param accountNo
     * @param uid
     * @param name
     * @param bizSerial
     * @param overPaymentAmount
     * @param cardNo
     * @param message
     * @param resp
     * @return
     */
    private String getTransStatusFromTradeOrder(String accountNo, String uid, String name, String bizSerial, Integer overPaymentAmount, String cardNo, String message, OverPaymentWithdrawResp resp) {
        BalanceWithdrawPayInfo withdrawPayInfo = new BalanceWithdrawPayInfo();
        withdrawPayInfo.setAccountNo(accountNo);
        withdrawPayInfo.setMerchPayReq(MerchPayReq.builder()
                .uid(uid)
                .amount(overPaymentAmount)
                .cardType("DEBIT")
                .bizCode("BALANCE_WITHDRAW")
                .cardNo(cardNo)
                .name(name)
                .remark(configs.getOverPaymentRemark())
                .build());

        TradeSubmitReq req = new TradeSubmitReq();
        req.setUid(ParameterThreadLocal.getUid());
        req.setAmount(overPaymentAmount);
        req.setTradeBizType(TradeBizType.BALANCE_WITHDRAW);//余额提现
        req.setBizSerial(bizSerial);
        req.setFrontBizNo(bizSerial);
        req.setRequestSource(REQUEST_SOURCE);
        req.setTradeBizCode(TradeBizCode.BALANCE_WITHDRAW);
        req.setTradeInfo(JSONObject.toJSONString(withdrawPayInfo));
        Map<String, String> extend = Maps.newHashMap();
        extend.put("cardNo", cardNo);
        req.setExtend(extend);
        TradeSubmitResp tradeSubmitResp = tradeOrderDelegator.tradeSubmit(req);
        if (null != tradeSubmitResp) {
            resp.setWithdrawStatus(WithdrawStatus.valueOf(tradeSubmitResp.getHandleStatus().name())
                    .getDesc(tradeSubmitResp.getHandleStatus().name()));
            resp.setMessage(message);
            resp.setTitle(null);
            return tradeSubmitResp.getHandleStatus().name();
        }
        return "";
    }

    /**
     * 获取 溢缴款提现交易记录
     *
     * @return
     * @Param 溢缴款提现记录
     */
    public OverPaymentWithdrawTransLogResp getOverPaymentWithdrawTransLog() {
        String uid = ParameterThreadLocal.getUid();
        OverpaymentTransLogExample logExample = new OverpaymentTransLogExample();
        logExample.createCriteria().andUidEqualTo(uid);
        List<OverpaymentTransLog> transLogs = overpaymentTransLogMapper.selectByExample(logExample);
        Map<String, Object> overPaymentRichText = configs.getOverPaymentRichTextConfigs();
        OverPaymentWithdrawTransLogResp transLogResp = new OverPaymentWithdrawTransLogResp();
        List transLogList = new ArrayList();
        for (OverpaymentTransLog transLog : transLogs) {
            WithdrawTransLog withdrawTransLog = new WithdrawTransLog();
            withdrawTransLog.setCreatedAt(transLog.getCreatedAt() == null ? DateUtil.convert2Str(new Date(), DateUtil.NYR) : DateUtil.convert2Str(transLog.getCreatedAt(), DateUtil.NYR));
            switch (transLog.getTransStatus()) {
                case "PROCESSING":
                    transLogList.add(buildWithTransLog("PROCESSING", withdrawTransLog, overPaymentRichText, transLog));
                    continue;
                case "SUCCESS":
                    transLogList.add(buildWithTransLog("SUCCESS", withdrawTransLog, overPaymentRichText, transLog));
                    continue;
                case "FAILURE":
                    transLogList.add(buildWithTransLog("FAILURE", withdrawTransLog, overPaymentRichText, transLog));
                    continue;
                default:
                    continue;
            }
        }
        transLogResp.setTranslogList(transLogList);
        return transLogResp;
    }

    public void dealTradeResult(TradeResultMsg resultMsg, TransResultMsgVo transResultMsgVo) {

        String uid = org.apache.commons.lang3.StringUtils.EMPTY;
        String bizSerial = org.apache.commons.lang3.StringUtils.EMPTY;
        String tranStatus = org.apache.commons.lang3.StringUtils.EMPTY;
        String cardNo = org.apache.commons.lang3.StringUtils.EMPTY;
        Integer actualAmount = 0;

        // 先从老逻辑取
        if (Objects.nonNull(resultMsg)) {
            uid = resultMsg.getUid();
            bizSerial = resultMsg.getBizSerial();
            tranStatus = resultMsg.getHandleStatus().name();
            Map<String, String> extend = resultMsg.getExtend();
            cardNo = extend == null ? "" : extend.get("cardNo");
            actualAmount = resultMsg.getActualAmount();
        }

        // 新逻辑取
        if (Objects.nonNull(transResultMsgVo)) {
            uid = transResultMsgVo.getUid();
            bizSerial = transResultMsgVo.getBizSerial();
            tranStatus = transResultMsgVo.getHandleStatus();
            cardNo = transResultMsgVo.getCardNo();
            actualAmount = transResultMsgVo.getAmount();
        }

        //修改交易表状态
        OverpaymentTransLogExample logExample = new OverpaymentTransLogExample();
        OverpaymentTransLog transLog = new OverpaymentTransLog();
        logExample.createCriteria().andUidEqualTo(uid).andTransLogIdEqualTo(bizSerial);
        transLog.setTransStatus(tranStatus);
        overpaymentTransLogMapper.updateByExampleSelective(transLog, logExample);
        //推送消息
        DecimalFormat df = new DecimalFormat("0.00");
        Map<String, Object> paramMap = Maps.newHashMap();
        paramMap.put("trigger", "WITHDRAW_RESULT_MESSAGE");
        paramMap.put("type", tranStatus);
        paramMap.put("overPaymentAmount", df.format(actualAmount / 100D));
        // 卡号显示后四位
        String cardNoLastFour = StringUtils.isEmpty(cardNo) ? "" : cardNo.substring(cardNo.length() - 4);
        paramMap.put("cardNo", cardNoLastFour);
        paramMap.put("uid", uid);
        withDrawPushMessageProducer.sendMessage(paramMap);
    }


    public WithdrawTransLog buildWithTransLog(String transStatus, WithdrawTransLog withdrawTransLog, Map<String, Object> overPaymentRichText, OverpaymentTransLog transLog) {
        DecimalFormat df = new DecimalFormat("0.00");
        Map<String, String> config = (Map<String, String>) overPaymentRichText.get(transStatus);
        String withdrawAmountStr = config.get("withdrawAmountStr");
        String withdrawStatus = config.get("withdrawStatus");
        String withdrawCardInfo = config.get("withdrawCardInfo");
        withdrawTransLog.setWithdrawAmountStr(withdrawAmountStr.replace("{amount}",
                df.format(transLog.getWithdrawAmount() / 100D)));
        withdrawTransLog.setWithdrawStatus(withdrawStatus.replace("{status}",
                WithdrawStatus.valueOf(transLog.getTransStatus()).getDesc(transLog.getTransStatus())));
        String cardNoLastFour = StringUtils.isEmpty(transLog.getCardNo()) ? "" : transLog.getCardNo().substring(transLog.getCardNo().length() - 4);
        withdrawTransLog.setWithdrawCardInfo(withdrawCardInfo.replace("{cardInfo}",
                String.format("提现至 %s (%s)", transLog.getCardBankName(), cardNoLastFour)));
        return withdrawTransLog;
    }

    public boolean checkIdempotent(String uid, String bizSerial) {
        OverpaymentTransLogExample logExample = new OverpaymentTransLogExample();
        logExample.createCriteria().andUidEqualTo(uid).andReqIdEqualTo(uid + bizSerial);
        if (overpaymentTransLogMapper.countByExample(logExample) > 0) {
            return false;
        } else {
            OverpaymentTransLogExample transLogExample = new OverpaymentTransLogExample();
            transLogExample.createCriteria().andUidEqualTo(uid).andTransLogIdEqualTo(bizSerial);
            OverpaymentTransLog transLog = new OverpaymentTransLog();
            transLog.setReqId(uid + bizSerial);
            overpaymentTransLogMapper.updateByExampleSelective(transLog, transLogExample);
            return true;
        }
    }


    public Boolean getOverPaymentInfo(String uid, String bizSerial) {
        OverpaymentTransLogExample logExample = new OverpaymentTransLogExample();
        logExample.createCriteria().andTransStatusEqualTo("PROCESSING");
        if (overpaymentTransLogMapper.countByExample(logExample) > 0) {
            return false;
        } else {
            OverpaymentTransLogExample transLogExample = new OverpaymentTransLogExample();
            transLogExample.createCriteria().andUidEqualTo(uid).andTransLogIdEqualTo(bizSerial);
            OverpaymentTransLog transLog = new OverpaymentTransLog();
            transLog.setReqId(uid + bizSerial);
            overpaymentTransLogMapper.updateByExampleSelective(transLog, transLogExample);
            return true;
        }
    }
}
