package cn.caijiajia.hbloandeal.service.mainpage;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.bo.configs.HomeInfoConf;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.common.enums.UserStatusEnum;
import cn.caijiajia.hbloandeal.common.resp.mainpage.HomeInfoResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author shehong
 * @date 2019/1/16
 */
@Service
public class AppMainPageInfoService {

    @Autowired
    private Configs configs;

    @Autowired
    private UserStatusHandler userStatusHandler;

    @Autowired
    private MainPageUnacceptCardHandler mainPageUnacceptCardHandler;

    @Autowired
    private AppMainPageCardListHandler appMainPageCardListHandler;

    @Autowired
    private UserLimitHandler userLimitHandler;

    @Autowired
    private UserRepayInfoHandler userRepayInfoHandler;

    @Autowired
    private TopTipInfoHandler topTipInfoHandler;

    @Autowired
    private AccountService accountService;

    /**
     * 获取首页信息V6版本
     *
     * @return
     */
    public AppMainPageInfo getMainPageV6() {
        AppMainPageInfo appMainPageInfo = new AppMainPageInfo();
        String uid = ParameterThreadLocal.getUid();
        UserStatusBo userStatusBo = userStatusHandler.getUserStatus(uid,false);
        UserStatusEnum userStatus = userStatusBo.getUserStatus();
        AppMainPageInfo.CardInfo topTipInfo;
        //根据用户状态决定调用接口
        if (!UserStatusEnum.AUDIT_ACCEPTED.equals(userStatus)) {
            AppMainPageInfo.CardInfo cardInfo = mainPageUnacceptCardHandler.auditCardFillHandler(userStatusBo);
            appMainPageInfo.setApplyInfo(cardInfo);
            //设置顶部信息
            topTipInfo = topTipInfoHandler.getUnAcceptedTopTipInfo(userStatusBo);
        } else {
            LimitDetailResp limitDetailResp = userLimitHandler.getUserLimit(uid);
            Integer availableLimit = calcTotalAvailableLimit(limitDetailResp);
            appMainPageInfo.setLimitInfo(AppMainPageInfo.LimitInfo.builder()
                    .primaryInfo("可用额度")
                    .secondaryInfo(TradeUtils.decimalFormatFromFen(availableLimit))
                    .build());
            appMainPageInfo.setRepayInfo(userRepayInfoHandler.getUserRepayInfo(uid));
            //获取账户卡片信息和顶部信息
            List<AppMainPageInfo.Card> cards = appMainPageCardListHandler.cardFillHandler(limitDetailResp.getBizTypeLimitMap());
            appMainPageInfo.setAssetCards(cards);

            topTipInfo = topTipInfoHandler.getAcceptedTopTipInfo(limitDetailResp);
        }
        //设置顶部信息
        appMainPageInfo.setTopTipInfo(topTipInfo);
        //封装货架Banner信息
        setMainPageShelfInfo(appMainPageInfo, userStatus);
        return appMainPageInfo;
    }

    /**
     * 设置首页货架相关信息
     *
     * @param mainPageInfo
     * @param userStatus
     */
    private void setMainPageShelfInfo(AppMainPageInfo mainPageInfo, UserStatusEnum userStatus) {
        String uid = ParameterThreadLocal.getUid();
        if (StringUtils.isEmpty(uid)) {
            HomeInfoConf homeInfoConf = configs.getHomeInfoConf();
            HomeInfoConf.ConfKey homeInfo = homeInfoConf.getHbUnKnow();
            mainPageInfo.setShelfKey(homeInfo.getShelfKey());
            mainPageInfo.setBannerKey(homeInfo.getBannerKey());
            mainPageInfo.setHomeType(HomeInfoResp.ShortcutEntranceEnum.NORMAL_HOME.name());
            mainPageInfo.setHomeTypeDesc(HomeInfoResp.ShortcutEntranceEnum.NORMAL_HOME.getDesc());
        } else {
            HomeInfoResp homeInfo = getHomeInfo(userStatus, uid);
            mainPageInfo.setBannerKey(homeInfo.getBannerKey());
            mainPageInfo.setShelfKey(homeInfo.getShelfKey());
            mainPageInfo.setHomeType(homeInfo.getHomeType().name());
            mainPageInfo.setHomeTypeDesc(homeInfo.getHomeType().getDesc());
        }
    }

    /**
     * 获取首页信息
     * @param userStatus
     *  @param uid
     * @return
     */
    private HomeInfoResp getHomeInfo(UserStatusEnum userStatus, String uid) {
        HomeInfoConf.ConfKey homeConfKey;
        HomeInfoResp.ShortcutEntranceEnum homeType;
        HomeInfoConf homeInfoConf = configs.getHomeInfoConf();
        ArrayList<String> businessType = Lists.newArrayList(BusinessTypeEnum.BALANCE_TRANSFER.name(), BusinessTypeEnum.TRAFFIC_TRANSFER.name());
        Map<String, AccountResp> userAccount = Maps.newHashMap();
        userAccount = getUserAccount(uid, businessType);
        switch (userStatus) {
            case AUDIT_DENIED:
                homeConfKey = homeInfoConf.getHbDeniedNoTT();
                homeType = HomeInfoResp.ShortcutEntranceEnum.DL_HOME;
                break;
            case AUDIT_ACCEPTED:
                if (userAccount.get(BusinessTypeEnum.BALANCE_TRANSFER.name()) != null && userAccount.get(BusinessTypeEnum.BALANCE_TRANSFER.name()).getLimit() > 0) {
                    homeConfKey = homeInfoConf.getHbAccepted();
                    homeType = HomeInfoResp.ShortcutEntranceEnum.NORMAL_HOME;
                } else {
                    homeConfKey = homeInfoConf.getHbDeniedHaveTT();
                    homeType = HomeInfoResp.ShortcutEntranceEnum.NO_CT_HOME;
                }
                break;
            case NOT_APPLY:
            case CONTRACT:
            case PHOTO:
            case IDENTIFICATION_NO:
            case CREDIT_CARD:
            case COMMON_INFO:
                homeConfKey = homeInfoConf.getHbNotFinishAudit();
                homeType = HomeInfoResp.ShortcutEntranceEnum.NOT_REVIEW_HOME;
                break;
            default:
                homeConfKey = homeInfoConf.getHbUnKnow();
                homeType = HomeInfoResp.ShortcutEntranceEnum.NORMAL_HOME;
        }

        HomeInfoResp homeInfo = new HomeInfoResp();
        homeInfo.setBannerKey(homeConfKey.getBannerKey());
        homeInfo.setShelfKey(homeConfKey.getShelfKey());
        homeInfo.setStatus(userStatus);
        homeInfo.setHomeType(homeType);

        return homeInfo;
    }

    /**
     * 获取用户的不同额度
     *
     * @param uid
     * @param businessType
     * @return
     */
    public Map<String, AccountResp> getUserAccount(String uid, List<String> businessType) {
        AccountResp btAccount = null;
        AccountResp ttAccount = null;
        AccountResp cashAccount = null;
        AccountResp ctAccount = null;
        AccountResp ttCashAccount = null;

        List<AccountResp> accounts = accountService.listAccountLimits(uid, businessType);
        if (!CollectionUtils.isEmpty(accounts)) {
            for (AccountResp account : accounts) {
                BusinessTypeEnum businessTypeEnum = BusinessTypeEnum.valueOf(account.getBusinessType());
                switch (businessTypeEnum) {
                    case TRAFFIC_TRANSFER:
                        ttAccount = account;
                        break;
                    case BALANCE_TRANSFER:
                        btAccount = account;
                        break;
                    case CASH:
                        cashAccount = account;
                        break;
                    case CREDIT_TRANSACTION:
                        ctAccount = account;
                        break;
                    case TT_CASH:
                        ttCashAccount = account;
                        break;
                    default:
                        // Do nothing
                        break;
                }
            }
        }

        Map<String, AccountResp> accountMap = Maps.newHashMap();
        accountMap.put(BusinessTypeEnum.CASH.name(), cashAccount);
        accountMap.put(BusinessTypeEnum.TRAFFIC_TRANSFER.name(), ttAccount);
        accountMap.put(BusinessTypeEnum.BALANCE_TRANSFER.name(), btAccount);
        accountMap.put(BusinessTypeEnum.CREDIT_TRANSACTION.name(), ctAccount);
        accountMap.put(BusinessTypeEnum.TT_CASH.name(), ttCashAccount);
        return accountMap;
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
        BizTypeLimit btLimit = limitDetailResp.getBizTypeLimitMap().get(BizTypeCode.BALANCE_TRANSFER.name());
        BizTypeLimit cashLimit = limitDetailResp.getBizTypeLimitMap().get(BizTypeCode.CASH.name());
        BizTypeLimit jydLimit = limitDetailResp.getBizTypeLimitMap().get(BizTypeCode.BUSINESS_LOAN.name());//小微贷额度与首页额度共享
        Integer btHeavyAvailableLimit = 0;
        Integer btLightAvailableLimit = 0;
        Integer cashHeavyAvailableLimit = 0;
        Integer cashLightAvailableLimit = 0;
        Integer jydAvailableLimit = 0;

        if (btLimit != null) {
            btHeavyAvailableLimit = btLimit.getHeavyLimit() == null ? 0 : Math.max(btLimit.getHeavyLimit().getAvailableLimit(), 0);
            btLightAvailableLimit = btLimit.getLightLimit() == null ? 0 : Math.max(btLimit.getLightLimit().getAvailableLimit(), 0);
        }
        if (cashLimit != null) {
            cashHeavyAvailableLimit = cashLimit.getHeavyLimit() == null ? 0 : Math.max(cashLimit.getHeavyLimit().getAvailableLimit(), 0);
            cashLightAvailableLimit = cashLimit.getLightLimit() == null ? 0 : Math.max(cashLimit.getLightLimit().getAvailableLimit(), 0);
        }
        if (jydLimit != null) {
            jydAvailableLimit = jydLimit.getTotalLimit() == null ? 0 : Math.max(jydLimit.getTotalLimit().getAvailableLimit(), 0);
        }
        return Math.max(Math.max(btHeavyAvailableLimit, cashHeavyAvailableLimit),jydAvailableLimit)  + btLightAvailableLimit + cashLightAvailableLimit;
    }
}
