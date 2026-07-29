package cn.caijiajia.hbloandeal.service.legacy;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.bo.enjoylend.*;
import cn.caijiajia.hbloandeal.bo.legacy.HomeAccountConf;
import cn.caijiajia.hbloandeal.borrow.v1.LendDecisionRouteService;
import cn.caijiajia.hbloandeal.common.enums.UserStatusEnum;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.HomePageService;
import cn.caijiajia.hbloandeal.service.limit.LightLimitSyncService;
import cn.caijiajia.hbloandeal.service.mainpage.AppMainPageInfoService;
import cn.caijiajia.hbloandeal.service.mainpage.UserStatusHandler;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountLimitsService;
import cn.caijiajia.hbloandeal.service.raisecredit.RaiseCreditService;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.loan.common.req.loan.PendingRepaymentReq;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.common.resp.pendingrepayment.PendingRepaymentResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.AccountStatusEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.tradecommon.tradebase.bo.ButtonInfo;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.CharEncoding;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.hbloandeal.common.constant.LoanProductConstants.EXCEED_REMIND;
import static cn.caijiajia.hbloandeal.common.constant.LoanProductConstants.THIRTY_DAYS_LEND_LOAN;
import static cn.caijiajia.hbloandeal.constants.JumpUrl.URL_REPAYMENT;

/**
 * Created by Terry on 2019/11/27.
 */
@Service
@Slf4j
public class EnjoyLendHomeService {

    @Autowired
    private UserStatusHandler userStatusHandler;

    @Autowired
    private Configs configs;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private RaiseCreditService raiseCreditService;

    @Autowired
    private AppMainPageInfoService appMainPageInfoService;

    @Autowired
    private AccountLimitsService accountLimitsService;

    @Autowired
    private HomePageService homePageService;

    @Autowired
    private LightLimitSyncService lightLimitSyncService;

    @Resource
    private LendDecisionRouteService lendDecisionRouteService;

    private static final String SAFE_WORDS = "<font size='14'>点击 去还款 查看</font>";

    public EnjoyLendHome getEnjoyLendHome() {
        EnjoyLendHome enjoyLendHome = new EnjoyLendHome();
        String uid = ParameterThreadLocal.getUid();
        UserStatusBo userStatusBo = userStatusHandler.getUserStatus(uid, true);
        UserStatusEnum userStatus = UserStatusEnum.valueOf(userStatusBo.getUserStatus().toString());
        EnjoyLendCard mainLendCard = getMainEnjoyLendCard(userStatus, uid, userStatusBo.getApplyStep());
        enjoyLendHome.addCard(mainLendCard);

        //30日内代还
        if (mainLendCard.getBizTypeLimit() != null) {
            EnjoyLendCard repayCard;
            try {
                repayCard = getNeedRepayInfoFromTradeOrder(uid);
            } catch (Exception e) {
                log.debug("还享借主页调用异常,uid:{}",uid,e);
                EnjoyLendCard safeRepayCard = new EnjoyLendCard();
                safeRepayCard.setTitle("30日内待还");
                safeRepayCard.setMainInfo(SAFE_WORDS);
                safeRepayCard.setTips(null);
                safeRepayCard.setButtonInfo(ButtonInfo.builder().buttonDesc("去还款").url("huanbei://lc/repaymentList").build());
                safeRepayCard.setBizType(null);
                safeRepayCard.setMainCard(false);
                enjoyLendHome.addCard(safeRepayCard);
                return enjoyLendHome;
            }
            enjoyLendHome.addCard(repayCard);
        }
        //清理内存数据
        mainLendCard.setBizTypeLimit(null);
        return enjoyLendHome;
    }

    private EnjoyLendCard getMainEnjoyLendCard(UserStatusEnum userStatus, String uid, Integer applyStep) {
        EnjoyLendCard enjoyLendCard = null;
        //未审核通过
        if (!UserStatusEnum.AUDIT_ACCEPTED.equals(userStatus)) {
            String param = applyStep != null ? applyStep.toString() : "";
            enjoyLendCard = toEnjoyLendCard(packageAccountCard(CardType.PRIMARY.name(), null, userStatus, param), userStatus, 0);
            return enjoyLendCard;
        }
        lightLimitSyncService.notifySyncLightAssetsLimits(uid);

        // 使用新接口获取分业务类型额度细节信息
        LimitDetailResp limitDetailResp = accountLimitsService.calcLimitDetail(uid, false);
        BizTypeLimit cashBizTypeLimit = null;

        if (limitDetailResp != null && MapUtils.isNotEmpty(limitDetailResp.getBizTypeLimitMap())) {
            for (BizTypeLimit item : limitDetailResp.getBizTypeLimitMap().values()) {
                if (BizTypeCode.CASH.name().equals(item.getBizType())) {
                    cashBizTypeLimit = item;
                }
            }
        }
        //判断用户轻重资产
        AccountStatusEnum accountStatusEnum = lendDecisionRouteService.judgeHeavyOrLight(uid);

        //已经开通的账户
        if (cashBizTypeLimit != null) {
            int totalLimit = 0;
            if (Objects.nonNull(cashBizTypeLimit.getTotalLimit())) {
                totalLimit = cashBizTypeLimit.getTotalLimit().getAvailableLimit();
            }
            Integer availableLimit = Math.max(totalLimit, 0);
            Integer judgeAccountStatusSwitch = configs.getJudgeAccountStatusSwitch();
            if (judgeAccountStatusSwitch == 1 && Objects.nonNull(accountStatusEnum) && accountStatusEnum == AccountStatusEnum.LIGHT_ASSET) {
                int lightLimit = 0;
                //如果没有轻资产账户，则额度为0
                if (Objects.nonNull(cashBizTypeLimit.getLightLimit())) {
                    lightLimit = cashBizTypeLimit.getLightLimit().getAvailableLimit();
                }
                availableLimit = Math.max(lightLimit, 0);
            }
            BizTypeCode bizType = BizTypeCode.valueOf(cashBizTypeLimit.getBizType());
            Card card = packageAccountCard(CardType.PRIMARY.name(), bizType.name(), userStatus, String.valueOf(availableLimit));
            enjoyLendCard = toEnjoyLendCard(card, userStatus, availableLimit);
        } else {
            enjoyLendCard = toEnjoyLendCard(packageAccountCard(CardType.NO_OPEN.name(), BizTypeCode.CASH.name(), userStatus, ""), userStatus, 0);
        }
        enjoyLendCard.setBizTypeLimit(cashBizTypeLimit);
        return enjoyLendCard;
    }

    private EnjoyLendCard toEnjoyLendCard(Card card, UserStatusEnum userStatus, Integer availableLimit) {
        EnjoyLendCard enjoyLendCard = new EnjoyLendCard();
        enjoyLendCard.setMainCard(true);
        enjoyLendCard.setBizType(BizTypeCode.CASH.name());
        if (UserStatusEnum.GUEST.equals(userStatus) || UserStatusEnum.NOT_APPLY.equals(userStatus)) {
            enjoyLendCard.setTitle("借现金·最高可借（元）");
            enjoyLendCard.setMainInfo(card.getPrimaryInfo().replace("最高可借", ""));
            enjoyLendCard.setTips(card.getSecondaryInfo());
            if (StringUtils.isNotBlank(card.getButtonUrl())) {
                enjoyLendCard.setButtonInfo(ButtonInfo.builder().buttonDesc(card.getButtonName()).url(card.getButtonUrl()).build());
            }
        } else if (!UserStatusEnum.AUDIT_ACCEPTED.equals(userStatus)) {
            enjoyLendCard.setMainInfo(card.getPrimaryInfo());
            enjoyLendCard.setTips(card.getSecondaryInfo());
            if (StringUtils.isNotBlank(card.getButtonUrl())) {
                enjoyLendCard.setButtonInfo(ButtonInfo.builder().buttonDesc(card.getButtonName()).url(card.getButtonUrl()).build());
            }
        } else {
            if (card.isNoOpened()) {
                enjoyLendCard.setTitle("借现金·可用额度（元）");
                enjoyLendCard.setMainInfo(MoneyUtil.decimalFormatForYuan(availableLimit));
                enjoyLendCard.setButtonInfo(ButtonInfo.builder().buttonDesc("立即借款").url("huanbei://downloadHBSafe").build());
            } else {
                enjoyLendCard.setTitle("借现金·可用额度（元）");
                enjoyLendCard.setMainInfo(MoneyUtil.decimalFormatForYuan(availableLimit));
                enjoyLendCard.setButtonInfo(ButtonInfo.builder().buttonDesc(card.getButtonName()).url(card.getButtonUrl()).build());
                if (card.getTag() != null && StringUtils.isNotBlank(card.getTag().getContent())) {
                    enjoyLendCard.setTag(card.getTag());
                }

                EnjoyLendCard.ProgressBar progressBar = EnjoyLendCard.ProgressBar.builder().title("已抢").progress(ProgressBarConfig.randomProgress(configs.getProgressBarConfig())).build();
                progressBar.refreshOverTips(configs.getProgressBarConfig() == null ? null : configs.getProgressBarConfig().getOverTips());
                enjoyLendCard.setProgressBar(progressBar);
            }

        }
        return enjoyLendCard;
    }

    private EnjoyLendCard getNeedRepayCard(String uid) {
        EnjoyLendCard enjoyLendCard;
        if (StringUtils.isBlank(uid)) {
            return null;
        }
        PendingRepaymentReq req = new PendingRepaymentReq();
        req.setDayInterval(30);
        req.setUid(uid);
        List<PendingRepaymentResp> pendingRepaymentList = (List<PendingRepaymentResp>) loanFeignClient.getPendingRepaymentInfo(req);
        if (CollectionUtils.isEmpty(pendingRepaymentList)) {
            pendingRepaymentList = Lists.newArrayList();
        }

        boolean hasExceed = false;
        int repayAmount = 0;
        for (PendingRepaymentResp resp : pendingRepaymentList) {
            if (AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY, configs) == false) {
                if (BusinessTypeEnum.ENJOY_PAY.name().equals(resp.getBusinessType())) {
                    continue;
                }
            }

            if (TradeUtils.today().after(resp.getRepayDate())) {
                hasExceed = true;
            }
            repayAmount += LPUtils.nvl(resp.getLeftAmount(), 0);
        }

        enjoyLendCard = new EnjoyLendCard();
        enjoyLendCard.setTitle("30日内待还");
        enjoyLendCard.setMainInfo(TradeUtils.toStr(MoneyUtil.fenInteger2YuanBigDecimal(repayAmount)));
        enjoyLendCard.setTips(null);
        enjoyLendCard.setButtonInfo(ButtonInfo.builder().buttonDesc("去还款").url("huanbei://lc/repaymentList").build());
        if (hasExceed) {
            Tag tag = new Tag();
            tag.setContent("已逾期");
            enjoyLendCard.setTag(tag);
        }
        enjoyLendCard.setBizType(null);
        enjoyLendCard.setMainCard(false);

        return enjoyLendCard;
    }

    private EnjoyLendCard getNeedRepayInfoFromTradeOrder(String uid){
        EnjoyLendCard enjoyLendCard;
        if (StringUtils.isBlank(uid)) {
            return null;
        }

        //获取30日待还订单
        List<StagePlanDom> thirtyDayPendingRepayment = homePageService.getRepayStatsInfoFromTradeOrder(uid, 30);

        boolean hasExceed = false;
        int repayAmount = 0;

        //版本不支持还享花的去除
        for (StagePlanDom resp : thirtyDayPendingRepayment) {
            if (!AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY, configs)) {
                if (BizTypeCode.ENJOY_PAY.name().equals(resp.getAccountType())) {
                    continue;
                }
            }

            if (TradeUtils.today().after(resp.getRepayDate())) {
                hasExceed = true;
            }
            repayAmount += LPUtils.nvl(resp.getLeftAmount(), 0);
        }

        enjoyLendCard = new EnjoyLendCard();

        enjoyLendCard.setTitle(THIRTY_DAYS_LEND_LOAN);
        enjoyLendCard.setMainInfo(TradeUtils.toStr(MoneyUtil.fenInteger2YuanBigDecimal(repayAmount)));
        enjoyLendCard.setTips(null);
        enjoyLendCard.setButtonInfo(ButtonInfo.builder().buttonDesc("去还款").url(URL_REPAYMENT).build());
        if (hasExceed) {
            Tag tag = new Tag();
            tag.setContent(EXCEED_REMIND);
            enjoyLendCard.setTag(tag);
        }
        enjoyLendCard.setBizType(null);
        enjoyLendCard.setMainCard(false);
        return enjoyLendCard;
    }

    private DecimalFormat df = new DecimalFormat(",##0.00");
    private static final String CARD_CONFIG_PREFIX = "${}";

    /**
     * 封装卡片信息
     *
     * @param cardType
     * @param bizType
     * @param userStatus
     * @param params
     * @return
     */
    private Card packageAccountCard(String cardType, String bizType, UserStatusEnum userStatus, String params) {
        Card card = new Card();
        card.setRealBizType(bizType);
        HomeAccountConf.AccountCard accountCard;
        HomeAccountConf homeAccountConf = configs.getHomeAccountConf();

        if (UserStatusEnum.AUDIT_ACCEPTED.equals(userStatus)) {
            Map<String, HomeAccountConf.AccountCard> accountCardMap = homeAccountConf.getAccountCard().get(bizType);
            accountCard = accountCardMap.get(cardType);
            BeanUtils.copyProperties(accountCard, card);
            params = StringUtils.isEmpty(params) ? "" : MoneyUtil.decimalFormatForYuan(Integer.parseInt(params));
            card.setSecondaryInfo(card.getSecondaryInfo().replace(CARD_CONFIG_PREFIX, params));
            CardType cardTypeEnum = CardType.valueOf(cardType);
            card.setBusinessType(BizTypeCode.valueOf(bizType));
            card.setType(CardType.NO_OPEN == cardTypeEnum ? CardType.SECONDARY : CardType.valueOf(cardType));
            card.setNoOpened(CardType.NO_OPEN == cardTypeEnum);

            //卡片跳转链接
            String targetUrl = getAccountSafePage(cardTypeEnum, homeAccountConf, bizType, card.getButtonUrl());
            card.setButtonUrl(targetUrl);

            //卡片标签
            Tag accountCardTag = getAccountCardTag(ParameterThreadLocal.getUid(), bizType, cardTypeEnum, homeAccountConf);
            card.setTag(accountCardTag);
        } else {
            Map<UserStatusEnum, HomeAccountConf.AccountCard> accountCardConf = homeAccountConf.getUnknownAccountCard();
            accountCard = accountCardConf.get(userStatus);
            BeanUtils.copyProperties(accountCard, card);
            card.setType(CardType.valueOf(cardType));
            card.setPrimaryInfo(accountCard.getPrimaryInfo().replace(CARD_CONFIG_PREFIX, params));
        }

        card.setContent(accountCard.getContent().replace(CARD_CONFIG_PREFIX, params));
        return card;
    }

    private String getAccountSafePage(CardType cardTypeEnum, HomeAccountConf homeAccountConf, String bizType, String sourceUrl) {
        String buttonUrl = sourceUrl;
        if (CardType.NO_OPEN == cardTypeEnum) {
            HomeAccountConf.UpLimitPage upLimitPage = homeAccountConf.getUpLimitPage().get(bizType);
            String url = "";
            String tip = upLimitPage.getNoUpLimitTip();
            Boolean upLimit = raiseCreditService.canAddLimit(ParameterThreadLocal.getUid());
            try {
                if (upLimit != null && upLimit && (upLimitPage.getCanUpLimit())) {
                    url = "&url=" + URLEncoder.encode(upLimitPage.getUrl(), CharEncoding.UTF_8);
                    tip = upLimitPage.getCanUpLimitTip();
                }
                buttonUrl = String.format(sourceUrl, URLEncoder.encode(upLimitPage.getTitle(), CharEncoding.UTF_8),
                        URLEncoder.encode(upLimitPage.getImageUrl(), CharEncoding.UTF_8),
                        URLEncoder.encode(tip, CharEncoding.UTF_8), url);
            } catch (UnsupportedEncodingException e) {
                log.error("不支持的Encode charset" + e);
            }
        }

        return buttonUrl;
    }

    private Tag getAccountCardTag(String uid, String bizType, CardType cardTypeEnum, HomeAccountConf homeAccountConf) {
        if (homeAccountConf.getTagInfo() == null
                || homeAccountConf.getTagInfo().get(bizType) == null
                || homeAccountConf.getTagInfo().get(bizType).get(CardType.NO_OPEN == cardTypeEnum ? CardType.SECONDARY : cardTypeEnum) == null) {
            return null;
        }
        HomeAccountConf.AccountTag accountTag = homeAccountConf.getTagInfo().get(bizType).get(CardType.NO_OPEN == cardTypeEnum ? CardType.SECONDARY : cardTypeEnum);

        HomeAccountConf.TagInfo tagInfo;
        BizTypeCode bizTypeCode = BizTypeCode.valueOf(bizType);
        if (CardType.NO_OPEN == cardTypeEnum) {
            tagInfo = accountTag.getNoAccount();
        } else {
            switch (bizTypeCode) {
                case BALANCE_TRANSFER:
                    ArrayList<String> btAccountType = Lists.newArrayList(BusinessTypeEnum.BALANCE_TRANSFER.name(), BusinessTypeEnum.TRAFFIC_TRANSFER.name());
                    tagInfo = haveAccountH(uid, btAccountType, BizTypeCode.BALANCE_TRANSFER) ? accountTag.getAccountH() : accountTag.getAccountL();
                    break;
                case CASH:
                    ArrayList<String> cashAccountType = Lists.newArrayList(BusinessTypeEnum.CASH.name(), BusinessTypeEnum.TT_CASH.name());
                    tagInfo = haveAccountH(uid, cashAccountType, BizTypeCode.CASH) ? accountTag.getAccountH() : accountTag.getAccountL();
                    break;
                default:
                    tagInfo = accountTag.getAccountH();
                    break;
            }
        }

        Tag tag = new Tag();
        BeanUtils.copyProperties(tagInfo, tag);
        return tag;
    }

    private Boolean haveAccountH(String uid, List<String> accountTypeList, BizTypeCode bizType) {
        Map<String, AccountResp> userAccount = appMainPageInfoService.getUserAccount(uid, accountTypeList);
        AccountResp accountH = userAccount.get(bizType.name());
        return accountH != null && accountH.getLimit() != 0;
    }
}
