package cn.caijiajia.hbloandeal.service.mainpage.enjoypayapp;

import cn.caijiajia.debitaccount.common.constant.DebitAccountChannel;
import cn.caijiajia.debitaccountengine.common.req.AccountQueryReq;
import cn.caijiajia.debitaccountengine.common.resp.AccountQueryResp;
import cn.caijiajia.debitaccountengine.feignclient.DebitAccountEngineFeignClient;
import cn.caijiajia.hbloandeal.bo.EnjoyPayAppCardConfig;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.common.bo.*;
import cn.caijiajia.hbloandeal.common.constant.AnimationTypeEnum;
import cn.caijiajia.hbloandeal.common.enums.StageOrderStatus;
import cn.caijiajia.hbloandeal.common.enums.StagePlanStatus;
import cn.caijiajia.hbloandeal.common.enums.UserStatusHomePageEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CommonService;
import cn.caijiajia.hbloandeal.service.EnjoyPayAppHomePageService;
import cn.caijiajia.hbloandeal.service.HomePageService;
import cn.caijiajia.hbloandeal.service.mainpage.AppMainPageCardListHandler;
import cn.caijiajia.hbloandeal.service.mainpage.UserLimitHandler;
import cn.caijiajia.hbloandeal.service.mainpage.UserStatusInfoService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.PendingRepaymentReq;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.common.resp.pendingrepayment.PendingRepaymentResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.hbloandeal.common.constant.LoanProductConstants.SEVEN_DAYS_LEND_LOAN;
import static cn.caijiajia.hbloandeal.constants.JumpUrl.URL_REPAYMENT;
import static cn.caijiajia.loanproduct.common.constant.LoanProductConstants.EXCEED_REMIND;

@Slf4j
@Service
public class EnjoyPayMainPageSupportService {

    private static String BIZ_TYPE_LEND = "LEND";

    private static String BIZ_TYPE_ENJOY_PAY = "ENJOY_PAY";

    private static String BIZ_TYPE_LEND_SELECTED = "LEND_SELECTED";

    private static String TRANSLOG_STATUS = "REPAYMENT_UNKNOWN";

    @Autowired
    private Configs configs;

    @Autowired
    private AppMainPageCardListHandler appMainPageCardListHandler;

    @Autowired
    private UserLimitHandler userLimitHandler;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private CommonService commonService;

    @Autowired
    private UserStatusInfoService userStatusInfoService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private EnjoyPayAppHomePageService enjoyPayAppHomePageService;

    @Autowired
    private DebitAccountEngineFeignClient debitAccountEngineFeignClient;

    @Autowired
    private HomePageService homePageService;

    public List<String> getUserStatusForAnnouncement(String uid){
        List<String> result = Lists.newArrayList();
        //获取审核状态
        UserStatusHomePageBo lendCard = userStatusInfoService.getUserStatusCardInfo(uid,null,false);
        //游客状态下返回空
        if(UserStatusHomePageEnum.GUEST.equals(lendCard.getUserStatusHomePageEnum())){
            return result;
        }
        if (null != lendCard.getUserStatusHomePageEnum()){
            result.add(lendCard.getUserStatusHomePageEnum().name());
        }
        //改造成调用loan/ordersInfo
//        StageOrdersResp stageOrdersResp = loanFeignClient.getOrdersInfo(StageOrdersReq.builder().uid(uid).includePlan(true).build());
        StageOrdersResp stageOrdersResp = loanFeignClient.getOrdersInfo(uid,null,null,null,true,null);
        if (null == stageOrdersResp){
            return result;
        }
        List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
        for (OrdersInfo ordersInfo : ordersInfoList){
            if (null == ordersInfo){
                continue;
            }
            List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
            if (CollectionUtils.isEmpty(planInfoList)){
                continue;
            }
            for (OrdersInfo.PlanInfo planInfo : planInfoList){
                if (StagePlanStatus.THIRD_PAYING.name().equals(planInfo.getLendStatus())){
                    result.add(TRANSLOG_STATUS);
                    break;
                }
            }
        }
        return result;
    }

    public EnjoyPayAppNewHomePageInfo buildLendCard(String uid, EnjoyPayAppNewHomePageInfo homePageInfo, EnjoyPayAppCardConfig config){

        //获取审核状态以及业务类型为 LEND 的相关信息
        UserStatusHomePageBo lendCard = userStatusInfoService.getUserStatusCardInfo(uid,BIZ_TYPE_LEND,true);

        //从配置项获取页面布局相关信息
        EnjoyPayAppCardConfig.Lend lend = config.getLend();

        if (UserStatusHomePageEnum.AUDIT_ACCEPTED.equals(lendCard.getUserStatusHomePageEnum())){
            PastTrialInfo pastTrialInfo = lendCard.getPastTrialInfo();
            homePageInfo.setLendInfo(EnjoyPayAppNewHomePageInfo.LendInfo.builder()
                    .title(lend.getTitle())
                    .shadowPictureUrl(lend.getShadowPictureUrl())
                    .shadowColor(config.getShadowColor())
                    .backgroundColor(lend.getBackgroundColor())
                    .borderColor(lend.getBorderColor())
                    .subtitle(lend.getSubtitle())
                    .lendStatusDesc(null)
                    .creditLimitInfo(EnjoyPayAppNewHomePageInfo.LendInfo.CreditLimitInfo.builder()
                            .amountStr(pastTrialInfo.getSecondaryText())
                            .title(pastTrialInfo.getPrimaryText()).build())
                    .buttonList(pastTrialInfo.getButtonList())
                    .repayInfo(buildRepayInfo(uid,lendCard.getUserStatusHomePageEnum())).build());

        }else {
            NoTrialInfo noTrialInfo = lendCard.getNoTrialInfo();
            List<ButtonInfo> buttonInfoList = Lists.newArrayList();
            buttonInfoList.add(ButtonInfo.builder()
                    .animationType(AnimationTypeEnum.valueOf(noTrialInfo.getAnimationType()))
                    .backgroundColor(noTrialInfo.getBackgroundColor())
                    .buttonTitle(noTrialInfo.getButtonText())
                    .jumpUrl(noTrialInfo.getJumpUrl()).build());

            homePageInfo.setLendInfo(EnjoyPayAppNewHomePageInfo.LendInfo.builder()
                    .title(lend.getTitle())
                    .shadowPictureUrl(lend.getShadowPictureUrl())
                    .shadowColor(config.getShadowColor())
                    .backgroundColor(lend.getBackgroundColor())
                    .borderColor(lend.getBorderColor())
                    .subtitle(lend.getSubtitle())
                    .lendStatusDesc(null)
                    .creditLimitInfo(EnjoyPayAppNewHomePageInfo.LendInfo.CreditLimitInfo.builder()
                            .amountStr(dealAmountStrForNoAudit(lendCard.getUserStatusHomePageEnum(),noTrialInfo.getSecondaryText(),"LEND"))
                            .title(noTrialInfo.getPrimaryText()).build())
                    .buttonList(buttonInfoList)
                    .repayInfo(buildRepayInfo(uid,lendCard.getUserStatusHomePageEnum())).build());
        }

        return homePageInfo;
    }

    public EnjoyPayAppNewHomePageInfo.LendInfo.RepayInfo buildRepayInfo(String uid,UserStatusHomePageEnum homePageEnum){

        EnjoyPayAppCardConfig config = configs.getEnjoyPayAppCardConfig();
        String preAmountRichText = config.getPrePositionAmountRichText();
        String postAmountRichText = config.getPostPositionAmountRichText();

        //游客直接返回
        if (UserStatusHomePageEnum.GUEST.equals(homePageEnum)){
            return null;
        }
        try {
            return getPendingRepaymentFromTradeOrder(uid,preAmountRichText,postAmountRichText);
        } catch (Exception e) {
            log.debug("还享花调用TradeOrder接口异常，uid:{}",uid,e);
            return null;
        }
    }

    public EnjoyPayAppNewHomePageInfo buildEnjoyPayCard(String uid,EnjoyPayAppNewHomePageInfo homePageInfo,EnjoyPayAppCardConfig config){

        //获取审核状态以及业务类型为 ENJOY_PAY 的相关信息
        UserStatusHomePageBo lendCard = userStatusInfoService.getUserStatusCardInfo(uid,BIZ_TYPE_ENJOY_PAY,true);

        //从配置项获取页面布局相关信息
        EnjoyPayAppCardConfig.EnjoyPay enjoyPay = config.getEnjoyPay();

        if (UserStatusHomePageEnum.AUDIT_ACCEPTED.equals(lendCard.getUserStatusHomePageEnum())){
            PastTrialInfo pastTrialInfo = lendCard.getPastTrialInfo();
            homePageInfo.setEnjoyPayInfo(EnjoyPayAppNewHomePageInfo.EnjoyPayInfo.builder()
                    .title(enjoyPay.getTitle())
                    .titleColor(enjoyPay.getTitleColor())
                    .cardColor(enjoyPay.getCardColor())
                    .borderColor(enjoyPay.getBorderColor())
                    .subtitle(enjoyPay.getSubTitle())
                    .enjoyPayLimitInfo(EnjoyPayAppNewHomePageInfo.EnjoyPayInfo.EnjoyPayLimitInfo.builder()
                            .title(pastTrialInfo.getPrimaryText())
                            .amountStr(pastTrialInfo.getSecondaryText())
                            .build())
                    .buttonList(pastTrialInfo.getButtonList()).build());

        }else {
            NoTrialInfo noTrialInfo = lendCard.getNoTrialInfo();

            List<ButtonInfo> buttonInfoList = Lists.newArrayList();
            buttonInfoList.add(ButtonInfo.builder()
                    .animationType(AnimationTypeEnum.valueOf(noTrialInfo.getAnimationType()))
                    .backgroundColor(noTrialInfo.getBackgroundColor())
                    .buttonTitle(noTrialInfo.getButtonText())
                    .jumpUrl(noTrialInfo.getJumpUrl()).build());

            homePageInfo.setEnjoyPayInfo(EnjoyPayAppNewHomePageInfo.EnjoyPayInfo.builder()
                    .title(enjoyPay.getTitle())
                    .titleColor(enjoyPay.getTitleColor())
                    .cardColor(enjoyPay.getCardColor())
                    .borderColor(enjoyPay.getBorderColor())
                    .subtitle(enjoyPay.getSubTitle())
                    .enjoyPayLimitInfo(EnjoyPayAppNewHomePageInfo.EnjoyPayInfo.EnjoyPayLimitInfo.builder()
                            .title(noTrialInfo.getPrimaryText())
                            .amountStr(dealAmountStrForNoAudit(lendCard.getUserStatusHomePageEnum(),noTrialInfo.getSecondaryText(),"ENJOY_PAY"))
                            .build())
                    .buttonList(buttonInfoList).build());

        }
        return homePageInfo;
    }

    public EnjoyPayAppNewHomePageInfo buildInnovateLendInfo(String uid,EnjoyPayAppNewHomePageInfo homePageInfo,EnjoyPayAppCardConfig config){
        //未登录游客&& 未过审的直接返回
        UserStatusHomePageBo userStatus = userStatusInfoService.getUserStatusCardInfo(uid,null,false);
        if (!UserStatusHomePageEnum.AUDIT_ACCEPTED.equals(userStatus.getUserStatusHomePageEnum())){
            return homePageInfo;
        }

        LimitDetailResp limitDetailResp = userLimitHandler.getUserLimit(uid);
        Map<String, BizTypeLimit> bizTypeLimitMap = limitDetailResp.getBizTypeLimitMap();

        List<AppMainPageInfo.Card> resultCards = Lists.newArrayList();
        List<AppMainPageInfo.Card> cards = appMainPageCardListHandler.cardFillHandler(bizTypeLimitMap);
        for (AppMainPageInfo.Card card : cards){
            if (config.getBusinessLoanTitle().equals(card.getPrimaryInfo())
                    ||config.getLargeLoanTitle().equals(card.getPrimaryInfo())
                    ||config.getImpRestTitle().equals(card.getPrimaryInfo())){
                resultCards.add(card);
            }
        }
        List<EnjoyPayAppNewHomePageInfo.InnovateLendInfo.Card> cardList = Lists.newArrayList();
        for (AppMainPageInfo.Card appCard : resultCards){
            EnjoyPayAppNewHomePageInfo.InnovateLendInfo.Card card =
                    EnjoyPayAppNewHomePageInfo.InnovateLendInfo.Card.builder()
                            .title(appCard.getPrimaryInfo())
                            .jumpUrl(appCard.getUrl())
                            .desc(appCard.getSecondaryInfo())
                            .logoUrl(appCard.getImageUrl()).build();
            cardList.add(card);
        }
        homePageInfo.setInnovateLendInfo(EnjoyPayAppNewHomePageInfo.InnovateLendInfo.builder()
                .title(config.getInnovateLend().getTitle())
                .titleColor(config.getInnovateLend().getTitleColor())
                .backgroundColor(config.getInnovateLend().getBackgroundColor())
                .cardList(cardList).build());
        return homePageInfo;
    }

    public EnjoyPayAppNewHomePageInfo buildMyBillInfo(String uid,EnjoyPayAppNewHomePageInfo homePageInfo){
        EnjoyPayAppCardConfig config = configs.getEnjoyPayAppCardConfig();
        String myBillAmountRichText = config.getMyBillAmountRichText();
        //我的页面我的订单是否展示
        EnjoyPayAppCardConfig appCardConfig = configs.getEnjoyPayAppCardConfig();
        if (!appCardConfig.isCanShowMyBill()){
            return homePageInfo;
        }
        //未登录游客直接返回
        UserStatusHomePageBo userStatus = userStatusInfoService.getUserStatusCardInfo(uid,null,false);
        if (UserStatusHomePageEnum.GUEST.equals(userStatus.getUserStatusHomePageEnum())){
            homePageInfo.setMyBillInfo(EnjoyPayAppNewHomePageInfo.MyBillInfo.builder()
                    .title("我的账单")
                    .desc("7日内无待还")
                    .jumpUrl("huanbei://lc/repaymentList")
                    .status("NORMAL")
                    .build());
            return homePageInfo;
        }
        try {
            return buildMyBillInfoByTradeOrder(uid, homePageInfo, myBillAmountRichText);
        } catch (Exception e) {
            log.debug("还享花调用TradeOrder接口异常，uid:{}", uid, e);
            homePageInfo.setMyBillInfo(EnjoyPayAppNewHomePageInfo.MyBillInfo.builder()
                    .title("我的账单")
                    .desc("7日内无待还")
                    .jumpUrl(URL_REPAYMENT)
                    .status("NORMAL")
                    .build());
            return homePageInfo;
        }
    }

    public EnjoyPayAppNewHomePageInfo buildShoppingMallInfo(String uid,EnjoyPayAppNewHomePageInfo homePageInfo,EnjoyPayAppCardConfig config){
        EnjoyPayAppCardConfig.ShoppingMallInfo shoppingMallInfo = config.getShoppingMallInfo();
        homePageInfo.setShoppingMallInfo(EnjoyPayAppNewHomePageInfo.ShoppingMallInfo.builder()
                .buttonName(shoppingMallInfo.getButtonName())
                .jumpUrl(shoppingMallInfo.getJumpUrl())
                .title(shoppingMallInfo.getTitle())
                .build());
        return homePageInfo;
    }

    public String dealAmountStrForNoAudit(UserStatusHomePageEnum userStatusHomePageEnum,String amountStr,String businessType){
        if (UserStatusHomePageEnum.AUDIT_DENIED.equals(userStatusHomePageEnum)){
            EnjoyPayAppCardConfig enjoyPayAppCardConfig = configs.getEnjoyPayAppCardConfig();
            String secondaryInfo = "";
            String thirdInfo = "";
            if ("LEND".equals(businessType)){
                secondaryInfo = enjoyPayAppCardConfig.getLendSecondaryInfo();
                thirdInfo = enjoyPayAppCardConfig.getLendThirdInfo();
            }else if("ENJOY_PAY".equals(businessType)){
                secondaryInfo = enjoyPayAppCardConfig.getEnjoySecondaryInfo();
                thirdInfo = enjoyPayAppCardConfig.getEnjoyThirdInfo();
            }
            if (amountStr.contains(".")){
                List<String> amountList = Arrays.asList(amountStr.split("\\."));
                amountStr =  secondaryInfo.replace("{$}",amountList.get(0))
                        + "." + thirdInfo.replace("{$}",amountList.get(1));
            }else {
                amountStr = secondaryInfo.replace("{$}",amountStr);
            }
            return amountStr;
        }else {
            return amountStr;
        }
    }

    public String buildTrackName(String uid){
        UserStatusHomePageBo userStatus = userStatusInfoService.getUserStatusCardInfo(uid,null,false);
        //游客状态返回
        if (null != userStatus && UserStatusHomePageEnum.GUEST.equals(userStatus.getUserStatusHomePageEnum())){
            return null;
        }
        //判断有无还享花额度
        AccountResp account = accountService.getAccountLimit(uid, cn.caijiajia.loanutil.enums.BusinessTypeEnum.ENJOY_PAY.name());
        if(null != account){
            AccountQueryReq queryReq = new AccountQueryReq();
            queryReq.setUid(uid);
            queryReq.setDebitAccountBank(DebitAccountChannel.BXBANK);
            AccountQueryResp accountResp = debitAccountEngineFeignClient.query(queryReq);
            return enjoyPayAppHomePageService.buildTrackName(uid,accountResp,true);
        }
        return null;
    }


    private EnjoyPayAppNewHomePageInfo.LendInfo.RepayInfo getPendingRepaymentFromTradeOrder(String uid, String preAmountRichText, String postAmountRichText) {
        //获取7日待还订单
        List<StagePlanDom> sevenDayPendingRepayment = homePageService.getRepayStatsInfoFromTradeOrder(uid, 7);

        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(sevenDayPendingRepayment)) {
            Integer repayAmount = 0;
            Integer exceedAmount = 0;
            List<Integer> exceedDayList = Lists.newArrayList();
            for (StagePlanDom pendingRepaymentResp : sevenDayPendingRepayment) {
                Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(pendingRepaymentResp.getRepayDate())).getDays();
                if (days < 0) {
                    days = Days.daysBetween(new DateTime(pendingRepaymentResp.getRepayDate()), new DateTime()).getDays();
                    exceedDayList.add(days);
                    exceedAmount += pendingRepaymentResp.getLeftAmount();
                }
                repayAmount += pendingRepaymentResp.getLeftAmount();
            }

            if (exceedAmount > 0) {
                String exceedAmountStr = MoneyUtil.decimalFormatForYuan(exceedAmount);
                if (exceedAmountStr.contains(".")) {
                    List<String> exceedAmountList = Arrays.asList(exceedAmountStr.split("\\."));
                    exceedAmountStr = preAmountRichText.replace("{$}", exceedAmountList.get(0))
                            + "." + postAmountRichText.replace("{$}", exceedAmountList.get(1));
                } else {
                    exceedAmountStr = preAmountRichText.replace("{$}", exceedAmountStr);
                }

                return EnjoyPayAppNewHomePageInfo.LendInfo.RepayInfo.builder()
                        .title("逾期待还")
                        .amountStr(exceedAmountStr)
                        .desc(CollectionUtils.isNotEmpty(exceedDayList) ? EXCEED_REMIND + Collections.max(exceedDayList) + "天" : null)
                        .buttonTitle("去还款")
                        .jumpUrl(URL_REPAYMENT)
                        .backgroundColor("#F7F9FF")
                        .build();
            } else {
                String repayAmountStr = MoneyUtil.decimalFormatForYuan(repayAmount);
                if (repayAmountStr.contains(".")) {
                    List<String> exceedAmountList = Arrays.asList(repayAmountStr.split("\\."));
                    repayAmountStr = preAmountRichText.replace("{$}", exceedAmountList.get(0))
                            + "." + postAmountRichText.replace("{$}", exceedAmountList.get(1));
                } else {
                    repayAmountStr = preAmountRichText.replace("{$}", repayAmountStr);
                }
                return EnjoyPayAppNewHomePageInfo.LendInfo.RepayInfo.builder()
                        .title(SEVEN_DAYS_LEND_LOAN)
                        .amountStr(repayAmountStr)
                        .desc(null)
                        .buttonTitle("去还款")
                        .jumpUrl(URL_REPAYMENT)
                        .backgroundColor("#F7F9FF")
                        .build();
            }
        }
        return null;
    }


    private EnjoyPayAppNewHomePageInfo buildMyBillInfoByTradeOrder(String uid, EnjoyPayAppNewHomePageInfo homePageInfo, String myBillAmountRichText) {
        //获取7日待还订单
        List<StagePlanDom> sevenDayPendingRepayment = homePageService.getRepayStatsInfoFromTradeOrder(uid, 7);

        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(sevenDayPendingRepayment)) {
            Integer repayAmount = 0;
            Integer exceedAmount = 0;
            for (StagePlanDom pendingRepayment : sevenDayPendingRepayment) {
                Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(pendingRepayment.getRepayDate())).getDays();
                if (days < 0) {
                    exceedAmount += pendingRepayment.getLeftAmount();
                }
                repayAmount += pendingRepayment.getLeftAmount();
            }
            if (exceedAmount > 0) {
                String exceedAmountStr = MoneyUtil.decimalFormatForYuan(exceedAmount);
                exceedAmountStr = myBillAmountRichText.replace("{$}",exceedAmountStr);
                EnjoyPayAppNewHomePageInfo.MyBillInfo myBillInfo = EnjoyPayAppNewHomePageInfo.MyBillInfo.builder()
                        .title("我的账单")
                        .desc("逾期待还 ¥"+ exceedAmountStr)
                        .jumpUrl(URL_REPAYMENT)
                        .status(StageOrderStatus.EXCEED.name())
                        .build();
                homePageInfo.setMyBillInfo(myBillInfo);
                return homePageInfo;
            } else {
                String repayAmountStr = MoneyUtil.decimalFormatForYuan(repayAmount);
                repayAmountStr = myBillAmountRichText.replace("{$}",repayAmountStr);
                EnjoyPayAppNewHomePageInfo.MyBillInfo myBillInfo = EnjoyPayAppNewHomePageInfo.MyBillInfo.builder()
                        .title("我的账单")
                        .desc(SEVEN_DAYS_LEND_LOAN+" ¥"+ repayAmountStr)
                        .jumpUrl(URL_REPAYMENT)
                        .status("NORMAL")
                        .build();
                homePageInfo.setMyBillInfo(myBillInfo);
                return homePageInfo;
            }
        }
        homePageInfo.setMyBillInfo(EnjoyPayAppNewHomePageInfo.MyBillInfo.builder()
                .title("我的账单")
                .desc("7日内无待还")
                .jumpUrl(URL_REPAYMENT)
                .status("NORMAL")
                .build());
        return homePageInfo;
    }

}
