package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayAppHomePageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.cardtemplate.MainPageCardListHandler;
import cn.caijiajia.hbloandeal.service.mainpage.UserLimitHandler;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountShiftService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.RateUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.loan.common.constants.bill.AmountTypeEnum;
import cn.caijiajia.loan.common.req.GetAccountReq;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.req.bill.BillSummaryReq;
import cn.caijiajia.loan.common.req.loan.PendingRepaymentReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.common.resp.bill.BillSummaryResp;
import cn.caijiajia.loan.common.resp.pendingrepayment.PendingRepaymentResp;
import cn.caijiajia.loan.proxy.LoanAccountFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.BusinessTypeEnum;
import cn.caijiajia.tradecommon.tradebase.enums.BizTypeCode;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;


/**
 * 获取还享花独立APP主页-过审用户卡片信息
 *
 * @author gyk
 */
@Slf4j
@Service
public class EnjoyPayAppHomePageAcceptHandler {

    private static final String BILL_URL = "huanbei://enjoyPayBill";

    private static final String REPAY_URL = "huanbei://enjoyPayRepay?productType=ENJOY_PAY";

    private static final String REPAY_LIST_URL = "huanbei://lc/repaymentList";

    private static final String ENJOY_PAY = "ENJOY_PAY";

    @Autowired
    private Configs configs;

    @Autowired
    private LoanBillFeignClientProxy loanBillDelegator;

    @Autowired
    private UserLimitHandler userLimitHandler;

    @Autowired
    private LoanAccountFeignClientProxy loanAccountDelegator;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private MainPageCardListHandler mainPageCardListHandler;

    @Autowired
    private AccountBalanceFeignClient accountBalanceFeignClient;

    @Autowired
    private AccountShiftService accountShiftService;

    public  EnjoyPayAppHomePageInfo.MainCardInfo buildHaveEnjoyPayLimitCard(String uid,Map<String,String> homePageConfigs,AccountResp account){
        EnjoyPayAppHomePageInfo.MainCardInfo mainCardInfo = EnjoyPayAppHomePageInfo.MainCardInfo.builder().build();
        BillSummaryReq billSummaryReq = new BillSummaryReq(uid);
        BillSummaryResp billSummaryResp = loanBillDelegator.summary(billSummaryReq);
        mainCardInfo = buildMyBillAndFastRepay(mainCardInfo,billSummaryResp);
        mainCardInfo = buildCreditLimitInfo(mainCardInfo,account);
        mainCardInfo = buildExtraDescInfo(mainCardInfo,uid,billSummaryResp);
        mainCardInfo.setCardLogoUrl(homePageConfigs.get("cardLogoUrl"));

        //还享花开户页面
        String tipImgUrl = "";
        String os = ParameterThreadLocal.getOs();
        if ("i".equals(os)){
            tipImgUrl = homePageConfigs.get("iosTipImgUrl");
        }else if("a".equals(os)){
            tipImgUrl= homePageConfigs.get("androidTipImgUrl");
        }
        mainCardInfo.setTipImgUrl(tipImgUrl);
        mainCardInfo.setTipActionUrl(homePageConfigs.get("tipActionUrl"));

        //头部卡片提示
        mainCardInfo = buildTopTips(mainCardInfo,billSummaryResp,account,uid);

        return mainCardInfo;
    }

    /** 我的账单 && 快速还款 */
    public EnjoyPayAppHomePageInfo.MainCardInfo buildMyBillAndFastRepay(EnjoyPayAppHomePageInfo.MainCardInfo mainCardInfo,
                                                            BillSummaryResp billSummaryResp){
        EnjoyPayAppHomePageInfo.MainCardInfo.BillInfo billInfo = EnjoyPayAppHomePageInfo.MainCardInfo.BillInfo.builder().build();
        EnjoyPayAppHomePageInfo.MainCardInfo.RepayInfo enjoyPayRepayInfo = EnjoyPayAppHomePageInfo.MainCardInfo.RepayInfo.builder().build();
        String billText = "您当前无账单";;
        String billUrl = BILL_URL;
        String repayDesc = "快速还款";
        String repayTag = "";
        String repayMoney = "0.00";
        String repayUrl = REPAY_URL;
        boolean disabled = false;
        boolean canDisplay = true;

        BillSummaryResp.RepayInfo repayInfo = billSummaryResp.getRepayInfo();
        if(null != repayInfo){
            Integer repayAmount = repayInfo.getAmount();
            if(null != billSummaryResp.getPayingAmount() && null != repayInfo.getAmount()){
                repayAmount = (repayInfo.getAmount() - billSummaryResp.getPayingAmount()) > 0 ? (repayInfo.getAmount() - billSummaryResp.getPayingAmount()) : 0;
            }
            repayMoney = TradeUtils.fenInteger2YuanBigDecimal(repayAmount).toString();
            if(AmountTypeEnum.EXCEED.equals(repayInfo.getAmountType())){
                billText = "账单已逾期";
                repayTag = "已逾期"+repayInfo.getExceedDays()+"天";
            }else if(AmountTypeEnum.LEFT_AMOUNT.equals(repayInfo.getAmountType())){
                billText = "本期已出账";
            }else if(AmountTypeEnum.NOT_OUT_ACCOUNT.equals(repayInfo.getAmountType())){
                if(null==billSummaryResp.getLastBillStatus()){
                    billText = "上期账单已结清";
                }
            }
        }else {
            disabled = true;
        }

        if(billSummaryResp.getPayingAmount() > 0){
            disabled = true;
            repayMoney = "还款处理中";
        }

        if (repayMoney.equals("还款处理中") || repayMoney.equals("0.00")){
            canDisplay = false;
        }
        billInfo.setText(billText);
        billInfo.setUrl(billUrl);
        enjoyPayRepayInfo.setDesc(repayDesc);
        enjoyPayRepayInfo.setDisabled(disabled);
        enjoyPayRepayInfo.setRepayAmount(repayMoney);
        enjoyPayRepayInfo.setTag(repayTag);
        enjoyPayRepayInfo.setUrl(repayUrl);
        enjoyPayRepayInfo.setCanDisplay(canDisplay);

        mainCardInfo.setBillInfo(billInfo);
        mainCardInfo.setRepayInfo(enjoyPayRepayInfo);

        return mainCardInfo;
    }

    /** 信用额度 */
    public EnjoyPayAppHomePageInfo.MainCardInfo buildCreditLimitInfo(EnjoyPayAppHomePageInfo.MainCardInfo mainCardInfo,AccountResp account){
        EnjoyPayAppHomePageInfo.MainCardInfo.CreditLimitInfo creditLimitInfo = EnjoyPayAppHomePageInfo.MainCardInfo.CreditLimitInfo.builder().build();
        creditLimitInfo.setDesc("消费可用额度(元)");
        creditLimitInfo.setAmountMarkup(TradeUtils.fenInteger2YuanBigDecimal(account.getAvailableLimit() > 0 ? account.getAvailableLimit() : 0 ).toString());//TODO 富文本
        mainCardInfo.setCreditLimitInfo(creditLimitInfo);
        return mainCardInfo;
    }

    /** 溢缴款 */
    public EnjoyPayAppHomePageInfo.MainCardInfo buildExtraDescInfo(EnjoyPayAppHomePageInfo.MainCardInfo mainCardInfo,String uid, BillSummaryResp billSummaryResp){
        EnjoyPayAppHomePageInfo.MainCardInfo.ExtraDescInfo extraDescInfo = EnjoyPayAppHomePageInfo.MainCardInfo.ExtraDescInfo.builder().build();

        Integer overPaymentAmount = 0;
        try {
            //溢缴款账户
            //List<GetBalanceResp> list = accountBalanceRpc.listBalances(getBalanceReq);
            List<GetBalanceResp> list = accountBalanceFeignClient.listBalances(uid,AccountTypeEnum.DEBIT,Lists.newArrayList(BizTypeCode.ENJOY_PAY.name()));
            if(CollectionUtils.isNotEmpty(list)){
                overPaymentAmount = list.get(0).getAvailableBalance();
                if (overPaymentAmount > 0){
                    extraDescInfo.setDesc("溢缴款"+TradeUtils.fenInteger2YuanBigDecimal(overPaymentAmount)+"，可用于还款时抵扣");
                }
            }
        }catch (Exception e){
            log.warn("accountBalanceRpc.listBalances fail uid:"+uid);
        }
        mainCardInfo.setExtraDescInfo(buildCashBottomInfo(billSummaryResp,overPaymentAmount,extraDescInfo));
        return mainCardInfo;
    }


    /** 溢缴款 立即提现按钮*/
    public EnjoyPayAppHomePageInfo.MainCardInfo.ExtraDescInfo buildCashBottomInfo (BillSummaryResp billSummaryResp, Integer overPaymentAmount,EnjoyPayAppHomePageInfo.MainCardInfo.ExtraDescInfo extraDescInfo ){
        EnjoyPayAppHomePageInfo.MainCardInfo.ExtraDescInfo.Action action = EnjoyPayAppHomePageInfo.MainCardInfo.ExtraDescInfo.Action.builder().build();

        BillSummaryResp.RepayInfo repayInfo = billSummaryResp.getRepayInfo();
        Map<String,String> withdrawConfig = configs.getOverPaymentWithdrawConfigByApp();
        String overPaymentWithdraw = (withdrawConfig == null || withdrawConfig.get("overPaymentWithdraw") == null)? "5000" : withdrawConfig.get("overPaymentWithdraw");
        String withDrawButtonDesc = withdrawConfig.get("withDrawButtonDesc");
        String withDrawButtonUrl = withdrawConfig.get("withDrawButtonUrl");
        String rePayButtonDesc = withdrawConfig.get("rePayButtonDesc");
        String rePayButtonUrl = withdrawConfig.get("rePayButtonUrl");
        if(null != repayInfo){
            if(AmountTypeEnum.EXCEED.equals(repayInfo.getAmountType())
                    || AmountTypeEnum.LEFT_AMOUNT.equals(repayInfo.getAmountType())
                    ||AmountTypeEnum.NOT_OUT_ACCOUNT.equals(repayInfo.getAmountType())){
                extraDescInfo.setAction(null);
            }else {
                if(overPaymentAmount >= Integer.valueOf(overPaymentWithdraw)){
                    action.setText(withDrawButtonDesc);
                    action.setUrl(withDrawButtonUrl);
                    extraDescInfo.setDesc("溢缴款账户余额"+TradeUtils.fenInteger2YuanBigDecimal(overPaymentAmount));
                    extraDescInfo.setAction(action);
                }else {
                    extraDescInfo.setAction(null);

                }
            }
        }else {
            if(overPaymentAmount >= Integer.valueOf(overPaymentWithdraw)){
                action.setText(withDrawButtonDesc);
                action.setUrl(withDrawButtonUrl);
                extraDescInfo.setDesc("溢缴款账户余额"+TradeUtils.fenInteger2YuanBigDecimal(overPaymentAmount));
                extraDescInfo.setAction(action);
            }else {
                extraDescInfo.setAction(null);
            }
        }
        return extraDescInfo;
    }

    /** 头部卡片提示 */
    public EnjoyPayAppHomePageInfo.MainCardInfo buildTopTips(EnjoyPayAppHomePageInfo.MainCardInfo mainCardInfo,BillSummaryResp billSummaryResp,AccountResp account,String uid){
        Date outAccountDate = billSummaryResp.getOutAccountDate();
        Date repayDate = billSummaryResp.getRepayDate();
        String totalAmount = TradeUtils.fenInteger2YuanBigDecimal(account.getLimit() > 0 ? account.getLimit() : 0 ).toString();
        GetAccountReq getAccountReq = GetAccountReq.builder().uid(uid).businessTypes(Lists.newArrayList(BizTypeCode.ENJOY_PAY.name())).productId(100).groupId(101).build();
        String interestRateStr = "";
        List<JSONObject> jsonObjects;
        if (configs.getAccountShiftSwitch() != null && configs.getAccountShiftSwitch() == 1) {
            List<AccountQueryResp> accountQueryRespList = accountShiftService.feeRateInfo(AccountQueryReq.builder()
                    .uid(getAccountReq.getUid())
                    .businessTypes(getAccountReq.getBusinessTypes())
                    .productId(Optional.ofNullable(getAccountReq.getProductId()).orElse(null))
                    .groupId(Optional.ofNullable(getAccountReq.getGroupId()).orElse(null))
                    .product(Optional.ofNullable(getAccountReq.getProduct()).orElse(null))
                    .build());
            if (!CollectionUtils.isNotEmpty(accountQueryRespList)){
                interestRateStr = "·日利率 万分之6.7";
            }
            jsonObjects = accountQueryRespList.get(0).getFeeRateInfoList();
        } else {
            List<AccountResp> accounts = loanAccountDelegator.getAccounts(
                    getAccountReq.getUid(),
                    Optional.ofNullable(getAccountReq.getProduct()).orElse(null),
                    getAccountReq.getBusinessTypes(),
                    Optional.ofNullable(getAccountReq.getProductId()).orElse(null),
                    Optional.ofNullable(getAccountReq.getAddUpLimit()).orElse(null),
                    Optional.ofNullable(getAccountReq.getGroupId()).orElse(null)
            );

            if (!CollectionUtils.isNotEmpty(accounts)){
                interestRateStr = "·日利率 万分之6.7";
            }
            jsonObjects = accounts.get(0).getFeeRateInfoList();
        }

        if (jsonObjects != null && jsonObjects.get(0).get("annualFeeRate") != null) {
            double annualFeeRate = Double.valueOf(String.valueOf(jsonObjects.get(0).get("annualFeeRate")));
            annualFeeRate = annualFeeRate / 36000;
            interestRateStr = "·日利率 万分之" + RateUtil.formatDailyRate(BigDecimal.valueOf(annualFeeRate));
        }

        List<String> tips = Lists.newArrayList();
        tips.add("·出账日 每月"+ DateUtil.getDayOfDate(outAccountDate)+"日");
        tips.add(interestRateStr);
        tips.add("·还款日 每月"+ DateUtil.getDayOfDate(repayDate)+"日");
        tips.add("·总额度 "+ totalAmount);
        mainCardInfo.setTipList(tips);
        return mainCardInfo;
    }

    public EnjoyPayAppHomePageInfo.SecondaryCardsInfo buildSecondaryCardsInfo(String uid,Map<String,String> homePageConfigs,AccountResp account){
        EnjoyPayAppHomePageInfo.SecondaryCardsInfo secondaryCardsInfo = EnjoyPayAppHomePageInfo.SecondaryCardsInfo.builder().build();
        LimitDetailResp limitDetailResp = userLimitHandler.getUserLimit(uid);
        secondaryCardsInfo.setCardLogoUrl(homePageConfigs.get("secondaryCardLogoUrl"));
        secondaryCardsInfo.setRepayInfo(getUserRepayInfo(uid,limitDetailResp,account));
        secondaryCardsInfo.setCardList(mainPageCardListHandler.cardFillHandler(limitDetailResp.getBizTypeLimitMap()));

        return secondaryCardsInfo;
    }

    public EnjoyPayAppHomePageInfo.SecondaryCardsInfo buildNoApplySecondaryCardsInfo(String uid,Map<String,String> homePageConfigs,AccountResp account){
        EnjoyPayAppHomePageInfo.SecondaryCardsInfo secondaryCardsInfo = EnjoyPayAppHomePageInfo.SecondaryCardsInfo.builder().build();
        LimitDetailResp limitDetailResp = null;
        if (StringUtil.isNullOrEmpty(uid)){
            limitDetailResp = new LimitDetailResp();
            limitDetailResp.setBizTypeLimitMap(null);
        }else {
            limitDetailResp = userLimitHandler.getUserLimit(uid);
        }
        secondaryCardsInfo.setCardLogoUrl(homePageConfigs.get("secondaryCardLogoUrl"));
        secondaryCardsInfo.setCardList(mainPageCardListHandler.cardFillHandler(limitDetailResp.getBizTypeLimitMap()));

        return secondaryCardsInfo;
    }

    public EnjoyPayAppHomePageInfo.SecondaryCardsInfo.RepayInfo getUserRepayInfo(String uid,LimitDetailResp limitDetailResp,AccountResp account) {
        Integer availableLimit = calcTotalAvailableLimit(limitDetailResp);
        String availableLimitStr = TradeUtils.decimalFormatFromFen(availableLimit);
        if (null != account){
            availableLimitStr = null;
        }
        PendingRepaymentReq req = new PendingRepaymentReq();
        req.setUid(uid);
        req.setDayInterval(6);
        List<PendingRepaymentResp> pendingRepayment = (List<PendingRepaymentResp>) loanFeignClient.getPendingRepaymentInfo(req);

        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(pendingRepayment)) {
            Integer repayAmount = 0;
            Integer exceedAmount = 0;
            for (PendingRepaymentResp pendingRepaymentResp : pendingRepayment) {
                /** 还享花app 小额贷卡片过滤还享花数据源 */
                if (ENJOY_PAY.equals(pendingRepaymentResp.getBusinessType())){
                    continue;
                }
                Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(pendingRepaymentResp.getRepayDate())).getDays();
                if (days < 0) {
                    exceedAmount += pendingRepaymentResp.getLeftAmount();
                }
                repayAmount += pendingRepaymentResp.getLeftAmount();
            }
            if (exceedAmount > 0) {

                return EnjoyPayAppHomePageInfo.SecondaryCardsInfo.RepayInfo.builder()
                        .repayAmount(availableLimitStr)
                        .tag("逾期待还" + TradeUtils.fenInteger2YuanBigDecimal(exceedAmount))
                        .url(REPAY_LIST_URL)
                        .build();
            } else {
                return EnjoyPayAppHomePageInfo.SecondaryCardsInfo.RepayInfo.builder()
                        .repayAmount(availableLimitStr)
                        .desc("7日内待还" + TradeUtils.fenInteger2YuanBigDecimal(repayAmount))
                        .url(REPAY_LIST_URL)
                        .build();
            }
        }
        return EnjoyPayAppHomePageInfo.SecondaryCardsInfo.RepayInfo.builder()
                .repayAmount(availableLimitStr)
                .desc("7日内无待还")
                .url(REPAY_LIST_URL)
                .build();
    }

    /**
     * 计算总可用额度
     *
     * @param limitDetailResp
     */
    private Integer calcTotalAvailableLimit(LimitDetailResp limitDetailResp) {
        if(MapUtils.isEmpty(limitDetailResp.getBizTypeLimitMap())){
            return 0;
        }
        BizTypeLimit btLimit = limitDetailResp.getBizTypeLimitMap().get(BusinessTypeEnum.BALANCE_TRANSFER.name());
        BizTypeLimit cashLimit = limitDetailResp.getBizTypeLimitMap().get(BusinessTypeEnum.CASH.name());
        Integer btHeavyAvailableLimit = 0;
        Integer btLightAvailableLimit = 0;
        Integer cashHeavyAvailableLimit = 0;
        Integer cashLightAvailableLimit = 0;

        if (btLimit != null) {
            btHeavyAvailableLimit = btLimit.getHeavyLimit() == null ? 0 : Math.max(btLimit.getHeavyLimit().getAvailableLimit(), 0);
            btLightAvailableLimit = btLimit.getLightLimit() == null ? 0 : Math.max(btLimit.getLightLimit().getAvailableLimit(), 0);
        }
        if (cashLimit != null) {
            cashHeavyAvailableLimit = cashLimit.getHeavyLimit() == null ? 0 : Math.max(cashLimit.getHeavyLimit().getAvailableLimit(), 0);
            cashLightAvailableLimit = cashLimit.getLightLimit() == null ? 0 : Math.max(cashLimit.getLightLimit().getAvailableLimit(), 0);
        }

        Integer availableLimit = Math.max(btHeavyAvailableLimit, cashHeavyAvailableLimit)  + btLightAvailableLimit + cashLightAvailableLimit;
        return availableLimit;
    }

    public EnjoyPayAppHomePageInfo.UnOpenCardInfo buildUnOpenCardInfo(Map<String,String> homePageConfigs){
        return EnjoyPayAppHomePageInfo.UnOpenCardInfo.builder().cardLogoUrl(homePageConfigs.get("cardLogoUrl")).topInfo(homePageConfigs.get("unOpenCardTopInfo")).build();
    }



}
