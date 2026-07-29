package cn.caijiajia.hbloandeal.service.lendv2.component;

import cn.caijiajia.cardengine.common.constant.SignCardChannelCode;
import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.echo.common.resp.crm.spreadsheet.SpreadsheetLogsResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.*;
import cn.caijiajia.hbloandeal.bo.lendv2.LendCacheInfo;
import cn.caijiajia.hbloandeal.bo.route.BankAssetBo;
import cn.caijiajia.hbloandeal.bo.supplement.SpecialBlockBo;
import cn.caijiajia.lendengine.common.bo.RoutableFundBo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.common.LogMonitorUtil;
import cn.caijiajia.hbloandeal.common.bo.CardFilterCacheInfoBo;
import cn.caijiajia.hbloandeal.common.bo.LightAssetTrialHistoryBo;
import cn.caijiajia.hbloandeal.common.bo.PreciseRecoveryBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponent;
import cn.caijiajia.hbloandeal.lend.v2.common.LendLocationStrategyResp;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementCommonBo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.BankLightBorrowInfo;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.lend.v4.LendLimitCacheBo;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.lendv3.bo.LendMatchBo;
import cn.caijiajia.hbloandeal.service.lendv3.trialScheme.LightTrialSchemeService;
import cn.caijiajia.hbloandeal.service.lendv4.OnlineLendService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.Md5Utils;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.LendTrailBo;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.mq.LendResultMsg;
import cn.caijiajia.lendengine.common.req.LendSchemeTrailReq;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.lendengine.common.resp.LendStrategyResp;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import cn.caijiajia.lendfacade.common.resp.LendRouteResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.LAND_BANK_RATE_CASH_LENDRATEIRR;
import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.LAND_BANK_RATE_CASH_ORIGINFEERATE;

/**
 * LendV2CacheService - 借款2.0-缓存服务类；
 *
 * @author: huang_jiangling
 * @date: 2019/11/18
 **/
@Slf4j
@Service
public class LendV2CacheService {

    @Autowired
    private CacheService cacheService;

    @Autowired
    private Configs configs;

    @Autowired
    private OnlineLendService onlineLendService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private LightTrialSchemeService lightTrialSchemeService;

    private static String LAND_AGR_SIGN_TIME = "agrSignTime";

    private static String LAND_BANK_RATE = "landBankRate";

    private static String TRY_LEND = "tryLend";

    private static String TRY_LEND_V2 = "tryLendV2";

    private static String TRY_LEND_FIRST = "tryLendFirst";

    private static String UID_MAP_TO_LOAN_LIFE_TOKEN = "uidMapToLoanLifeToken";

    private static String PRE_LEND = "preLend";

    private static String POST_LEND = "postLendItems";

    private static String SPECIAL_BLOCK = "specialBlock";

    private static String MOBILE_CHANGE_VCODE = "mobileChangeVcode";

    private static String ASSET_BANK_KEY = "cacheBank_";

    private static String ASSET_ID_KEY = "assetId";

    private static String BANK_KEY = "bank";

    private static String PRODUCT_CD_KEY = "productCd";

    private static String LIGHT_ASSET_BANK = "lightAssetAndBank";

    private static String LIGHT_BANK_CMS = "lightBankCms";

    private static String LIGHT_ASSET_TRIAL_HISTORY = "lightAssetTrialHistory";

    private static String CONFIRM_LEND_CACHE_ACCOUNT_TYPE = "confirmLendCacheAccountType";

    private static String TRY_LEND_CACHE_ACCOUNT_TYPE = "tryLendCacheAccountType";

    private static String LEND_VERSION_ALL_REQUEST_ID = "lendVersionAllRequestId";

    private static String ACCOUNT_TYPE_LINK_ALL_REQUEST_ID = "accountTypeLinkRequestId";

    private static String ACCOUNT_TYPE_API_ALL_REQUEST_ID = "accountTypeApiRequestId";

    private static String LEND_VERSION_ALL_TOKEN = "lendVersionAllToken";

    private static String ACCOUNT_TYPE_LINK_ALL_TOKEN = "accountTypeLinkAllToken";

    private static String ACCOUNT_TYPE_API_ALL_TOKEN = "accountTypeApiAllToken";

    private static String LEND_MATCH_TIME = "lendMatchTime";

    private static String LEND_CONTACT_SUPPLEMENT = "lendContactSupplement";

    private static String LEND_POST_CONTACT_SUPPLEMENT = "lendPostContactSupplement";

    private static String SIGN_AGREEMENT_RESULT = "signAgreementResult";

    private static String TRADE_SAFE_RESULT = "tradeSafeResult";

    public static String YES_VALUE = "是";

    public static String NO_VALUE = "否";

    private static String AFTER_LEND_FAST_PAY_COUNT = "afterLendFastPayCount";

    private Integer afterLendFastPayCountTime = 86400;//24h

    private static String POST_RISK_H5_SIGN = "postRiskH5Sign";

    private static String LEND_FEATURE_HUB_TIME = "lendFeatureHubTime";

    private static String LEND_ZONE_PROXY = "lendZoneProxy";

    private static String LEND_SCHEME_COUPON_TIME = "lendSchemeCouponTime";

    private static String LEND_SCHEME_ROUTE_TIME = "lendSchemeRouteTime";

    private static String LEND_SCHEME_SCHEME_TIME = "lendSchemeSchemeTime";

    private static String COMPLETION_LEND_ORDER_TIME = "completionLendOrderTime";

    private static String CONVENIENT_RESULT = "convenientResult";

    private static String LEND_SCHEME_INSURE_TIME = "lendSchemeInsureTime";

    private static String CONVENIENT_RESULT_BANK = "convenientResultBank";

    private static String PRE_LEND_CJJ_ID = "preLendCjjId";

    private static String LIGHT_LEND_H5_LOCATION = "lightLendH5Location";

    private static String HEAVY_TO_LIGHT_TOKEN = "heavyToLightToken";

    private static String HEAVY_TO_LIGHT_TRIAL_TIME = "heavyToLightTrialTime";

    private static String LEND_T0_ACCOUNT_TYPE = "lendT0AccountType";

    private static String AUDIT_ADJUST = "auditAdjust";

    private static String CONVENIENT_V2_ACCOUNT_TYPE = "convenientV2AccountType";

    private static String CONVENIENT_V2_LIMIT = "convenientV2Limit";

    private static String CONVENIENT_V2_VERSION = "convenientV2Version";


    private static String FREE_REPAY_TOKEN = "freeRepayToken";

    private static String LEND_MATCH_PRODUCT_CD = "lendMatchProductCd";

    private static String COUPON_RATE = "couponRate";

    private static String LEND_ROUTE_PRODUCT_CD = "lendRouteProductCd";

    private static final String CARD_FILTER = "CARDFILTER";

    private static String PRE_LOAN_LEND_TYPE = "preLoanLendType";

    private static String LEND_MATCH_BO = "lendMatchBo";

    private static String LAYOUT_TIME_TYPE = "layoutTimeType";

    private static String ONLINE_LEND_PLAN = "onlineLendPlan";

    private static String ONLINE_LEND_FLAG = "onlineLendFlag";

    private static String LEND_USE_CHANNEL = "lendUseChannel";

    private static String CONVENIENT_LEND_FAIL_REFUSE = "convenientLendFailRefuse";

    private static String CONVENIENT_BIZ_SCENE = "convenientBizScene";

    private static String HBLOANDEAL_BUSINESS_MODEL = "hbloandeal_businessModel";

    private static String HBLOANDEAL_FUND_MODE = "hbloandeal_fundMode";

    private static String HBLOANDEAL_LOAN_FUND_MODE = "hbloandeal_loanFundMode";

    private static String HBLOANDEAL_FUND_GUARANTEE_MODE = "hbloandeal_fundGuaranteeMode";

    private static String STRATEGY_LOCATION = "strategyLocation";

    private static String LEND_LIMIT_LE = "lendLimitLe";

    private static String SCHEME_STAGE_WARRANTY_FEE = "hbloandealSchemeStageWarrantyFee";

    private static String PRECISE_RECOVERY = "hbloandealPreciseRecovery";

    private static String CONVENIENT_MESSAGE_TYPE = "hbloandealConvenientMessageType";

    private static String HB_VERIFY_V_CODE = "hbloandealHbVerifyVCode";

    private static String PAYMENT_ENGINE_ERROR_MSG = "hbloandealErrorMsgByPaymentEngine";

    private static String HBLOANDEAL_REDUCE_LIMIT_MSG = "hbloandealReduceLimitMsg";

    private static String HBLOANDEAL_LIGHT_PRE_LOAN_HAS_OPEN = "hbloandealLightPreHasOpen";

    private static String LEND_ZONE_PROXY_V2 = "lendZoneProxyV2";

    private static String HBLOANDEAL_ROUTE_ENABLE_STAGE_LIST = "hbloandealRouteEnableStageList";

    private static String SCHEME_NEED_PEOPLE_CREDIT = "hbloandealSchemeNeedPeopleCredit";

    private static String PRE_LOAN_LEND_BIZ_TYPE = "preLoanLendBizType";

    private static String REPAY_OVERDUE_ORDER_TAG = "repayOverdueOrderTag";

    private static final String LEND_V5_FLAG = "hbloandealLendV5Flag";

    private static final String LEND_MATCH_FINISH_TIME = "loanDealLendMatchFinish";

    private static final String LEND_ROUTE_FINISH_TIME = "loanDealLendRouteFinish";

    private static final String LEND_LAYOUT_INFO = "loanDealLendLayout";

    private static final String LEND_PURPOSE_CHOOSE_INFO = "loanDealLendPurpose";

    private static final String LEND_SCHEME_CAPITAL_IRR = "loanDealCapitalIrr";

    private static final String CONVENIENT_LEND_VERSION = "convenientLendVersion";

    private static final String REPAYMENT_LIST = "repaymentList";

    private static final String LICENSE_AGREEMENT = "licenseAgreement";

    private static final String SUPPORT_EQUITY = "supportEquity";

    private static final String CAN_USE_EQUITY = "canUseEquity";

    public static final String LIGHT_EQUITY_SCHEME_RESULT = "lightEquitySchemeResult:";

    public static final String LIGHT_NORMAL_SCHEME_RESULT = "lightNormalSchemeResult:";

    public static final String EQUITY_RELIEF_FEE = "equityReliefFee";

    public static final String LE_TRIAL_RESP = "leTrialResp:";

    /**
     * REQ-35008 功能二：缓存借款本次真实试算的 le 请求参数（{@link LendSchemeTrailReq}）。
     * 息费明示权益口径同步试算时复用该参数、仅改勾选权益属性，避免重新组装导致与试算口径不一致。
     */
    public static final String LE_TRIAL_REQ = "leTrialReq:";

    public static final String CONTINUE_LEND_TRYLEND_REQ = "continueLendTryLendReq:";

    public static final String CONTINUE_LEND_LENDMATCH_RESP = "continueLendLendMatchResp:";

    public static final String CONTINUE_LEND_HAD_SUBMIT_BANKS = "continueLendHadSubmitBanks:";

    private static final String COST_DETAIL_ROUTE_ASSET_LIST = "costDetailRouteAssetList:";

    //---------------------------------------------------------------------
    // 以下是获取缓存数据的方法；
    //---------------------------------------------------------------------

    public String getAssetBank(String loanLifeToken) {
        //先从新流程里获取，获取不到兜底从老流程里获取
        Map<String, String> map = queryAssetIdAndBank(loanLifeToken);
        if (MapUtils.isNotEmpty(map)) {
            return map.get(BANK_KEY);
        }
        return obtainCacheData(loanLifeToken).getAssetBank();
    }

    public String getAssetProductId(String loanLifeToken) {
        //先从新流程里获取，获取不到兜底从老流程里获取
        Map<String, String> map = queryAssetIdAndBank(loanLifeToken);
        if (MapUtils.isNotEmpty(map)) {
            return map.get(ASSET_ID_KEY);
        }
        return obtainCacheData(loanLifeToken).getAssetProductId();
    }

    public boolean isLightAssetBankLend(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).isLightAssetBankLend();
    }

    public String getBizType(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getBizType();
    }

    public TryLendV2Info getTryLendV2Info(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getTryLendV2Info();
    }

    public Integer getLendAmount(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getLendAmount();
    }

    public String getCouponId(String loanLifeToken) {
        String couponId = obtainCacheData(loanLifeToken).getCouponId();
        log.debug("开始获取couponId:{}", couponId);
        return couponId;
    }

    public Integer getStage(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getStage();
    }

    public String getRepaymentMethod(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getRepaymentMethod();
    }

    public String getLendType(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getTryLendV2Info().getLendType();
    }

    public String getLendTypeNotErr(String loanLifeToken) {
        try {
            TryLendV2Info tryLendV2Info = obtainCacheData(loanLifeToken).getTryLendV2Info();
            if (Objects.nonNull(tryLendV2Info)) {
                return tryLendV2Info.getLendType();
            } else {
                return "";
            }
        } catch (Exception e) {
            log.warn("lendType is null:{}", loanLifeToken, e);
            return "";
        }
    }

    public String getAccountType(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getAccountType();
    }

    public TryLendV2Req getTryLendV2Req(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getTryLendV2Req();
    }

    public String getAgreePbcAgreementBank(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getAgreePbcAgreementBank();
    }

    public String getConfirmLendCacheAccountType(String uid) {
        return cacheService.get(CONFIRM_LEND_CACHE_ACCOUNT_TYPE + uid);
    }

    public String getTryLendCacheAccountType(String uid) {
        return cacheService.get(TRY_LEND_CACHE_ACCOUNT_TYPE + uid);
    }

    /**
     * 网络代理标记
     *
     * @param uid
     * @return
     */
    public String getCacheZoneProxyTag(String uid) {
        return cacheService.get(LEND_ZONE_PROXY + uid);
    }

    /**
     * 清除-网络代理标记
     *
     * @param uid
     */
    public void deleteCacheZoneProxyTag(String uid) {
        ArrayList<String> list = Lists.newArrayList();
        list.add(LEND_ZONE_PROXY + uid);
        cacheService.delete(list.toArray(new String[0]));
    }

    /**
     * 清除-协议缓存信息
     *
     * @param agreementParamsKey 协议缓存key
     */
    public void deleteAgreementParams(String agreementParamsKey) {
        if (StringUtils.isBlank(agreementParamsKey)) {
            return;
        }
        ArrayList<String> list = Lists.newArrayList();
        list.add(agreementParamsKey);
        cacheService.delete(list.toArray(new String[0]));
    }

    /**
     * 缓存网络代理标记-随机域名
     *
     * @param uid
     * @return
     */
    public void cacheZoneProxyTagV2(String uid, String proxyCode) {
        log.info("缓存网络代理标记-随机域名:uid-{}", uid);
        cacheService.set(LEND_ZONE_PROXY_V2 + uid, proxyCode, configs.getZoneProxyTagCacheTimeout(), TimeUnit.MINUTES);
    }

    /**
     * 网络代理标记-随机域名
     *
     * @param uid
     * @return
     */
    public String getCacheZoneProxyTagV2(String uid) {
        return cacheService.get(LEND_ZONE_PROXY_V2 + uid);
    }

    /**
     * 清除-网络代理标记-随机域名
     *
     * @param uid
     */
    public void deleteCacheZoneProxyTagV2(String uid) {
        ArrayList<String> list = Lists.newArrayList();
        list.add(LEND_ZONE_PROXY_V2 + uid);
        cacheService.delete(list.toArray(new String[0]));
    }

    //---------------------------------------------------------------------
    // 以下是将数据放入缓存的一些方法；
    //---------------------------------------------------------------------


    public void cacheTryLendV2Info(String loanLifeToken, TryLendV2Info tryLendV2Info) {
        updateCache(loanLifeToken, LendCacheInfo.TRY_LEND_V2_INFO, tryLendV2Info);
    }

    public void cacheAssetBank(String loanLifeToken, String assetBank) {
        updateCache(loanLifeToken, LendCacheInfo.ASSET_BANK, assetBank);
    }

    public void cacheAssetProductId(String loanLifeToken, String assetProductId) {
        updateCache(loanLifeToken, LendCacheInfo.ASSET_PRODUCT_ID, assetProductId);
    }

    public void cacheAccountType(String loanLifeToken, String accountType) {
        updateCache(loanLifeToken, LendCacheInfo.ACCOUNT_TYPE, accountType);
    }

    public void cacheBizType(String loanLifeToken, String bizType) {
        updateCache(loanLifeToken, LendCacheInfo.BIZ_TYPE, bizType);
    }

    public void cacheLightAssetBankLend(String loanLifeToken, boolean lightAssetBankLend) {
        updateCache(loanLifeToken, LendCacheInfo.LIGHT_ASSET_BANK_LEND, lightAssetBankLend);
    }

    public void cacheLendAmount(String loanLifeToken, Integer lendAmount) {
        updateCache(loanLifeToken, LendCacheInfo.LEND_AMOUNT, lendAmount);
    }

    public void cacheStage(String loanLifeToken, Integer stage) {
        updateCache(loanLifeToken, LendCacheInfo.STAGE, stage);
    }

    public void cacheRepaymentMethod(String loanLifeToken, String repaymentMethod) {
        updateCache(loanLifeToken, LendCacheInfo.REPAYMENT_METHOD, repaymentMethod);
    }

    public void cacheCouponId(String loanLifeToken, String couponId) {
        log.debug("开始缓存couponId:{}", couponId);
        updateCache(loanLifeToken, LendCacheInfo.COUPON_ID, couponId);
    }

    /**
     * 已废弃
     *
     * @param loanLifeToken 借款流水号
     * @param tryLendV2Req  借款trylend请求参数
     */
    public void cacheTryLendV2Req(String loanLifeToken, TryLendV2Req tryLendV2Req) {
        updateCache(loanLifeToken, LendCacheInfo.TRY_LEND_V2_REQ, tryLendV2Req);
    }

    public void cacheAgreePbcAgreementBank(String loanLifeToken, String agreePbcAgreementBank) {
        updateCache(loanLifeToken, LendCacheInfo.AGREE_PBC_AGREEMENT_BANK, agreePbcAgreementBank);
    }

    public void confirmLendCacheAccountType(String uid, String accountType) {
        cacheService.set(CONFIRM_LEND_CACHE_ACCOUNT_TYPE + uid, accountType, 2, TimeUnit.MINUTES);
    }

    public void tryLendCacheAccountType(String uid, String accountType) {
        cacheService.set(TRY_LEND_CACHE_ACCOUNT_TYPE + uid, accountType, 2, TimeUnit.MINUTES);
    }

    public void cacheZoneProxyTag(String uid, String zoneProxyTag) {
        cacheService.set(LEND_ZONE_PROXY + uid, zoneProxyTag, configs.getZoneProxyTagCacheTimeout(), TimeUnit.MINUTES);
    }

    //---------------------------------------------------------------------
    // 以下是操作缓存的一些方法；
    //---------------------------------------------------------------------

    /**
     * 将给定的缓存对象存入redis中；
     *
     * @param loanLifeToken loanLifeToken；
     * @param lendCacheInfo 缓存对象；
     */
    public void cacheData(String loanLifeToken, LendCacheInfo lendCacheInfo) {
        cacheService.set(needLoanLifeToken(loanLifeToken), JSON.toJSONString(lendCacheInfo), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 缓存资金包
     */
    public void cacheAssetIdAndBank(String loanLifeToken, String assetId, String bank) {
        String key = ASSET_BANK_KEY + loanLifeToken;
        String value = assetId + ":" + bank;
        cacheService.set(needLoanLifeToken(key), value, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        log.info(String.format("原子化开始缓存资金包-loanLifeToken-cacheAssetIdAndBank:{%s},{%s}", loanLifeToken, value));
    }

    /**
     * 获取资金包
     */
    public Map<String, String> queryAssetIdAndBank(String loanLifeToken) {
        String key = ASSET_BANK_KEY + loanLifeToken;
        String result = cacheService.get(key);
        Map<String, String> map = Maps.newHashMap();
        if (StringUtil.isNotEmpty(result)) {
            List<String> resultList = Arrays.asList(result.split(":"));
            map.put(ASSET_ID_KEY, resultList.get(0));
            map.put(BANK_KEY, resultList.get(1));
        }
        return map;
    }

    /**
     * 更新缓存中 指定属性名 的值为 指定值；
     *
     * @param loanLifeToken loanLifeToken；
     * @param propName      需要更新的属性名；
     * @param value         需要替换的新值；
     */
    public void updateCache(String loanLifeToken, String propName, Object value) {

        // 从缓存中获取数据；
        Preconditions.checkArgument(StringUtils.isNotBlank(propName), "更新缓存数据，属性名不能为空；");
        LendCacheInfo lendCacheInfo = JSON.parseObject(cacheService.get(needLoanLifeToken(loanLifeToken)), LendCacheInfo.class);
        lendCacheInfo = Optional.ofNullable(lendCacheInfo).orElse(new LendCacheInfo());

        // 给指定属性设置值；
        try {
            PropertyDescriptor propertyDescriptor = new PropertyDescriptor(propName, LendCacheInfo.class);
            Method writeMethod = propertyDescriptor.getWriteMethod();
            writeMethod.invoke(lendCacheInfo, value);
        } catch (Exception e) {
            log.error("给借款缓存对象设置值出错，loanLifeToken:{},propNmae:{},value:{}", loanLifeToken, propName, value, e);
            throw new CjjClientException(ErrorResponseConstants.LEND_AVAILABLE_CACHE_ERROR_CODE, ErrorResponseConstants.LEND_AVAILABLE_CACHE_ERROR_MSG);
        }

        // 将数据重新放回缓存；
        cacheData(loanLifeToken, lendCacheInfo);
    }

    /**
     * 根据loanLifeToken获取缓存中的对应对象；
     * 没有对应值时，返回一个新建的空对象；
     *
     * @param loanLifeToken loanLifeToken;
     * @return 返回缓存中的数据；
     */
    private LendCacheInfo obtainCacheData(String loanLifeToken) {
        LendCacheInfo lendCacheInfo = JSON.parseObject(cacheService.get(needLoanLifeToken(loanLifeToken)), LendCacheInfo.class);
        if (Objects.isNull(lendCacheInfo)) {
            throw new CjjClientException(ErrorResponseConstants.LEND_AVAILABLE_CACHE_ERROR_CODE, ErrorResponseConstants.LEND_AVAILABLE_CACHE_ERROR_MSG);
        }
        return lendCacheInfo;
    }

    public LendCacheInfo obtainCacheDataNullable(String loanLifeToken) {
        LendCacheInfo lendCacheInfo = JSON.parseObject(cacheService.get(needLoanLifeToken(loanLifeToken)), LendCacheInfo.class);
        return Optional.ofNullable(lendCacheInfo).orElse(new LendCacheInfo());
    }

    private String needLoanLifeToken(String loanLifeToken) {
        Preconditions.checkArgument(StringUtils.isNotBlank(loanLifeToken), "操作缓存，loanLifeToken不能为空");
        return loanLifeToken;
    }

    /**
     * 清除缓存；
     */
    public void clearAllCache(String... loanLifeToken) {
        cacheService.delete(loanLifeToken);
    }

    /**
     * 大地保险需要将当前时间放入缓存中
     * ：如果存在则更新
     */
    public void landBankCacheDate() {
        String nowTimeStr = DateUtil.convert2Str(new Date(), DateUtil.ALL_3);
        if (StringUtil.isNullOrEmpty(cacheService.get(LAND_AGR_SIGN_TIME))) {
            cacheService.set(LAND_AGR_SIGN_TIME, nowTimeStr, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        }
        cacheService.set(LAND_AGR_SIGN_TIME, nowTimeStr, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取大地保险协议时间
     */
    public String queryLandBankCacheDate() {
        return cacheService.get(LAND_AGR_SIGN_TIME);
    }

    /**
     * 大地保险需要将试算的利率相关放入缓存中
     * ：如果存在则更新
     */
    public void landBankCacheRate(String uid, BigDecimal originFeeRate, BigDecimal lendRateIRR) {
        Map<String, BigDecimal> landBankRateMap = Maps.newHashMap();
        landBankRateMap.put(LAND_BANK_RATE_CASH_ORIGINFEERATE, originFeeRate);
        landBankRateMap.put(LAND_BANK_RATE_CASH_LENDRATEIRR, lendRateIRR);
        String landBankRateStr = JSONObject.toJSONString(landBankRateMap);
        cacheService.set(LAND_BANK_RATE + uid, landBankRateStr, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取大地保险试算利率
     */
    public Map<String, BigDecimal> queryLandBankCacheRate(String uid) {
        String result = cacheService.get(LAND_BANK_RATE + uid);
        if (StringUtil.isNotEmpty(result)) {
            return JSONObject.parseObject(result, Map.class);
        }
        return null;
    }

    /**
     * 借款第一步缓存借款前置流程记录
     */
    public void cacheTryLendPreposition(String reqId, LendPrepositionRecord record) {
        cacheService.set(TRY_LEND + reqId, JSONObject.toJSONString(record), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 借款第一步获取借款前置流程记录
     */
    public LendPrepositionRecord queryCacheTryLendPreposition(String reqId) {
        String result = cacheService.get(TRY_LEND + reqId);
        if (StringUtil.isNotEmpty(result)) {
            return JSONObject.parseObject(result, LendPrepositionRecord.class);
        }
        return new LendPrepositionRecord();
    }


    /**
     * 借款第一步获取借款是否首次进入
     */
    public Boolean getLoanLifeTokenFirstEntry(String loanLifeToken) {
        String result = cacheService.get(loanLifeToken + UID_MAP_TO_LOAN_LIFE_TOKEN);
        if (StringUtil.isNotEmpty(result)) {
            return Boolean.parseBoolean(result);
        }
        return false;
    }

    /**
     * 借款第三步缓存业务补件流程记录
     */
    public void cacheBusinessSupplementRecord(String reqId, BusinessSupplementRecord record) {
        cacheService.set(PRE_LEND + reqId, JSONObject.toJSONString(record), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 借款第三步获取业务补件流程记录
     */
    public BusinessSupplementRecord queryCacheBusinessSupplementRecord(String reqId) {
        String result = cacheService.get(PRE_LEND + reqId);
        if (StringUtil.isNotEmpty(result)) {
            return JSONObject.parseObject(result, BusinessSupplementRecord.class);
        }
        return new BusinessSupplementRecord();
    }

    /**
     * 轻资产重构-缓存CMS提供的数据
     */
    public void cacheLightLendMatch(String uid, LendMatchV2Resp resp) {
        cacheService.set(LIGHT_BANK_CMS + uid, JSONObject.toJSONString(resp), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 轻资产重构-获取CMS提供的数据
     */
    public LendMatchV2Resp queryLightLendMatch(String uid) {
        String result = cacheService.get(LIGHT_BANK_CMS + uid);
        if (StringUtil.isNotEmpty(result)) {
            return JSONObject.parseObject(result, LendMatchV2Resp.class);
        }
        return null;
    }

    /**
     * 缓存轻资产试算历史
     *
     * @param loanLifeToken 借款生命周期token
     * @param trialHistory  试算历史
     */
    public void cacheLightAssetTrialHistory(String loanLifeToken, LightAssetTrialHistoryBo trialHistory) {
        if (trialHistory == null) {
            log.warn("缓存轻资产试算历史失败，trialHistory为空-loanLifeToken:{}", loanLifeToken);
            return;
        }
        String key = LIGHT_ASSET_TRIAL_HISTORY + loanLifeToken;
        cacheService.set(key, JSONObject.toJSONString(trialHistory),
                configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        log.info("缓存轻资产试算历史-loanLifeToken:{}, uid:{}, recordCount:{}",
                loanLifeToken, trialHistory.getUid(),
                trialHistory.getTrialHistoryList() != null ? trialHistory.getTrialHistoryList().size() : 0);
    }

    /**
     * 获取轻资产试算历史
     *
     * @param loanLifeToken 借款生命周期token
     * @return 试算历史
     */
    public LightAssetTrialHistoryBo queryLightAssetTrialHistory(String loanLifeToken) {
        String key = LIGHT_ASSET_TRIAL_HISTORY + loanLifeToken;
        String result = cacheService.get(key);
        if (StringUtils.isBlank(result)) {
            return null;
        }
        return JSONObject.parseObject(result, LightAssetTrialHistoryBo.class);
    }

    /**
     * 初始化轻资产试算历史（借款第一步创建）
     *
     * @param loanLifeToken       借款生命周期token
     * @param uid                 用户ID
     * @param bankLightBorrowInfo 资方卡片列表信息
     */
    public void initLightAssetTrialHistory(String loanLifeToken, String uid,
                                           BankLightBorrowInfo bankLightBorrowInfo) {
        if (bankLightBorrowInfo == null || CollectionUtils.isEmpty(bankLightBorrowInfo.getBanksInfo())) {
            log.info("资方列表为空，跳过初始化试算历史-loanLifeToken:{}", loanLifeToken);
            return;
        }

        // 构建试算历史列表（初始化时所有资方都未试算）
        List<LightAssetTrialHistoryBo.TrialRecord> trialHistoryList = Lists.newArrayList();
        for (BankLightBorrowInfo.BankInfo bankInfo : bankLightBorrowInfo.getBanksInfo()) {
            if (bankInfo.isEnable()) {
                LightAssetTrialHistoryBo.TrialRecord record = LightAssetTrialHistoryBo.TrialRecord.builder()
                        .calculated(false)  // 初始化时都未试算
                        .assetBank(bankInfo.getBank())
                        .bankAndAssetId(bankInfo.getLightOfBankAndAssetId())
                        .build();
                trialHistoryList.add(record);
            }
        }

        // 构建试算历史对象
        LightAssetTrialHistoryBo trialHistory = LightAssetTrialHistoryBo.builder()
                .uid(uid)
                .loanLifeToken(loanLifeToken)
                .trialHistoryList(trialHistoryList)
                .build();

        // 缓存
        cacheLightAssetTrialHistory(loanLifeToken, trialHistory);
    }

    /**
     * 更新试算记录
     *
     * @param req 试算请求
     */
    public void updateTrialRecord(TrialSchemeV2Req req, boolean success, String errorCode) {
        String loanLifeToken = req.getLoanLifeToken();
        String bankAndAssetId = req.getLightOfBankAndAssetId();
        // 获取现有试算历史
        LightAssetTrialHistoryBo trialHistory = queryLightAssetTrialHistory(loanLifeToken);
        if (trialHistory == null) {
            log.warn("试算历史不存在，无法更新-loanLifeToken:{}, assetBank:{}", loanLifeToken, bankAndAssetId);
            return;
        }

        // 更新试算历史列表
        if (CollectionUtils.isNotEmpty(trialHistory.getTrialHistoryList())) {
            for (LightAssetTrialHistoryBo.TrialRecord record : trialHistory.getTrialHistoryList()) {
                if (bankAndAssetId.equals(record.getBankAndAssetId())) {
                    record.setCalculated(true);
                    record.setErrorCode(success ? null : errorCode);
                    record.setTrialAmount(req.getLendAmount());
                    record.setTrialStage(req.getStage());
                    break;
                }
            }
        }
        if (success) {
            trialHistory.setLastSuccessBankAndAssetId(bankAndAssetId);
        }

        // 重新缓存
        cacheLightAssetTrialHistory(loanLifeToken, trialHistory);
        log.info("更新试算记录-loanLifeToken:{}, assetBank:{}, success:{}, errorCode:{}",
                loanLifeToken, bankAndAssetId, success, errorCode);
    }

    /**
     * 获取下一个未试算的资方
     *
     * @param loanLifeToken 借款生命周期token
     * @return 未试算的资方信息，如果都试算过则返回null
     */
    public LightAssetTrialHistoryBo.TrialRecord getNextUntriedAsset(String loanLifeToken) {
        LightAssetTrialHistoryBo trialHistory = queryLightAssetTrialHistory(loanLifeToken);
        if (Objects.isNull(trialHistory) || CollectionUtils.isEmpty(trialHistory.getTrialHistoryList())) {
            log.info("试算历史为空-loanLifeToken:{}", loanLifeToken);
            return null;
        }

        // 使用Stream找到第一个未试算的资方
        return trialHistory.getTrialHistoryList().stream()
                .filter(record -> BooleanUtils.isFalse(record.getCalculated()))
                .findFirst()
                .map(record -> {
                    log.info("找到未试算资方-loanLifeToken:{}, assetBank:{}", loanLifeToken, record.getAssetBank());
                    return record;
                })
                .orElseGet(() -> {
                    log.info("所有资方都已试算-loanLifeToken:{}", loanLifeToken);
                    return null;
                });
    }

    public LendMatchResponse queryLendMatch(String loanLifeToken) {
        String result = cacheService.get(TRY_LEND + loanLifeToken);
        return JSON.parseObject(result, LendMatchResponse.class);
    }

    public void cacheFirstEntry(String loanLifeToken, boolean firstEntry) {
        cacheService.set(TRY_LEND_FIRST + loanLifeToken, JSONObject.toJSONString(firstEntry), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    public Boolean queryFirstEntry(String loanLifeToken) {
        String result = cacheService.get(TRY_LEND_FIRST + loanLifeToken);
        return Boolean.valueOf(result);

    }

    public void cacheLendBlockPostItem(String loanLifeToken, SupplementBlockInfo postItems) {
        cacheService.set(POST_LEND + loanLifeToken, JSONObject.toJSONString(postItems), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    public SupplementBlockInfo getLendBlockPostItem(String loanLifeToken) {
        String result = cacheService.get(POST_LEND + loanLifeToken);
        return JSON.parseObject(result, SupplementBlockInfo.class);
    }

    public void cacheLendBlockSpecialInfo(String loanLifeToken, SpecialBlockBo specialBlockBo) {
        cacheService.set(SPECIAL_BLOCK + loanLifeToken, JSONObject.toJSONString(specialBlockBo), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    public SpecialBlockBo getLendBlockSpecialInfo(String loanLifeToken) {
        String result = cacheService.get(SPECIAL_BLOCK + loanLifeToken);
        return JSON.parseObject(result, SpecialBlockBo.class);
    }

    public void cacheMobileChangeVcodeInfo(String seqNo, String loanLifeToken) {
        cacheService.set(MOBILE_CHANGE_VCODE + seqNo, loanLifeToken, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    public String getMobileChangeVcodeInfo(String seqNo) {
        return cacheService.get(MOBILE_CHANGE_VCODE + seqNo);
    }

    /**
     * 缓存借款前置流程记录 - by loanLifeToken
     */
    public void cacheLendRecordByLoanLifeToken(String lendStep, String loanLifeToken, LendPrepositionRecord record) {
        cacheService.set(lendStep + loanLifeToken, JSONObject.toJSONString(record), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取借款前置流程记录 - by loanLifeToken
     */
    public LendPrepositionRecord queryLendRecordByLoanLifeToken(String lendStep, String loanLifeToken) {
        String result = cacheService.get(lendStep + loanLifeToken);
        if (StringUtil.isNotEmpty(result)) {
            return JSONObject.parseObject(result, LendPrepositionRecord.class);

        }
        return new LendPrepositionRecord();
    }

    /**
     * 借款第一步先根据r_i 缓存 借款步骤（1，2，3）
     */
    public void cacheLendVersionByRequestId(String requestId, String lendVersion) {
        cacheService.set(LEND_VERSION_ALL_REQUEST_ID + requestId, lendVersion, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 借款第一步先根据r_i 获取 借款步骤（1，2，3）
     */
    public String queryLendVersionByRequestId(String requestId) {
        return cacheService.get(LEND_VERSION_ALL_REQUEST_ID + requestId);
    }

    /**
     * 借款第一步先根据loanLifeToken 缓存 借款步骤（1，2，3）
     */
    public void cacheLendVersionByLoanLifeToken(String loanLifeToken, String lendVersion) {
        cacheService.set(LEND_VERSION_ALL_TOKEN + loanLifeToken, lendVersion, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 借款后续步骤根据loanLifeToken 获取 借款步骤（1，2，3）
     */
    public String queryLendVersionByLoanLifeToken(String loanLifeToken) {
        return cacheService.get(LEND_VERSION_ALL_TOKEN + loanLifeToken);
    }

    /**
     * 记录借款撮合调用耗时
     */
    public void cacheLendMatchTimeConsuming(String reqId, long time) {
        cacheService.set(LEND_MATCH_TIME + reqId, String.valueOf(time), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取借款撮合调用耗时
     */
    public String queryLendMatchTimeConsuming(String reqId) {
        return cacheService.get(LEND_MATCH_TIME + reqId);
    }

    /**
     * 前置：针对通讯录优化-缓存通讯录信息
     */
    public void cacheContactSupplement(String loanLifeToken, SupplementCommonBo supplementCommonBo) {
        cacheService.set(LEND_CONTACT_SUPPLEMENT + loanLifeToken, JSONObject.toJSONString(supplementCommonBo), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 前置：针对通讯录优化-获取通讯录信息
     */
    public SupplementCommonBo queryContactSupplement(String loanLifeToken) {
        try {
            String result = cacheService.get(LEND_CONTACT_SUPPLEMENT + loanLifeToken);
            if (StringUtil.isNotEmpty(result)) {
                return JSONObject.parseObject(result, SupplementCommonBo.class);
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    /**
     * 后置：针对通讯录优化-缓存通讯录信息
     */
    public void cachePostContactSupplement(String loanLifeToken, SupplementCommonBo supplementCommonBo) {
        cacheService.set(LEND_POST_CONTACT_SUPPLEMENT + loanLifeToken, JSONObject.toJSONString(supplementCommonBo), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }


    /**
     * 缓存交易安全策略结果(by 借款提交维度)
     */
    public void cacheTradeSafeResult(String tradeSafeToken, LendStrategyResp resp) {
        if (StringUtils.isBlank(tradeSafeToken)) {
            return;
        }
        cacheService.set(TRADE_SAFE_RESULT + tradeSafeToken, JSON.toJSONString(resp), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }


    /**
     * 获取交易安全策略结果(by 借款提交维度)
     */
    public LendStrategyResp queryTradeSafeResult(String tradeSafeToken) {
        if (StringUtils.isBlank(tradeSafeToken)) {
            return null;
        }
        String result = cacheService.get(TRADE_SAFE_RESULT + tradeSafeToken);
        if (StringUtil.isNotEmpty(result)) {
            return JSONObject.parseObject(result, LendStrategyResp.class);
        }
        return null;
    }

    /**
     * 缓存协议支付结果
     */
    public void cacheSignAgreementResult(SignCardChannelCode vCodeChannel, String loanLifeToken, SignCardResultCode status) {
        String result = HbLoandealConstants.NO_VALUE;
        if ((SignCardChannelCode.isDocking(vCodeChannel) || SignCardChannelCode.isPayment(vCodeChannel)) && SignCardResultCode.isSuccess(status)) {
            result = HbLoandealConstants.YES_VALUE;
        }
        cacheService.set(SIGN_AGREEMENT_RESULT + loanLifeToken, result, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 缓存协议支付结果
     */
    public void cacheSignAgreementResultNew(String result, String loanLifeToken) {
        cacheService.set(SIGN_AGREEMENT_RESULT + loanLifeToken, result, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * paymentEngine缓存协议支付结果
     */
    public void cachePaymentEngineSignAgreementResult(String loanLifeToken, String status) {
        String result = HbLoandealConstants.NO_VALUE;
        if (SignCardResultCode.isSuccess(status)) {
            result = HbLoandealConstants.YES_VALUE;
        }
        cacheService.set(SIGN_AGREEMENT_RESULT + loanLifeToken, result, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取协议支付结果
     */
    public String querySignAgreementResult(String loanLifeToken) {
        String result = cacheService.get(SIGN_AGREEMENT_RESULT + loanLifeToken);
        if (StringUtil.isNullOrEmpty(result)) {
            result = HbLoandealConstants.NO_VALUE;
        }
        return result;
    }

    //========================= 轻重标识 Link 开始 =========================

    /**
     * 借款第一步先根据r_i 缓存 轻重类型by首页链接（1，2，3）
     */
    public void cacheAccountTypeLinkByRequestId(String requestId, String accountType) {
        if (StringUtil.isNullOrEmpty(accountType)) {
            return;
        }
        cacheService.set(ACCOUNT_TYPE_LINK_ALL_REQUEST_ID + requestId, accountType, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 借款第一步先根据r_i 获取 轻重类型by首页链接（1，2，3）
     */
    public String queryAccountTypeLinkByRequestId(String requestId) {
        return cacheService.get(ACCOUNT_TYPE_LINK_ALL_REQUEST_ID + requestId);
    }

    /**
     * 借款第一步先根据loanLifeToken 缓存 轻重类型by首页链接（1，2，3）
     */
    public void cacheAccountTypeLinkByLoanLifeToken(String loanLifeToken, String accountType) {
        if (StringUtil.isNullOrEmpty(accountType)) {
            return;
        }
        cacheService.set(ACCOUNT_TYPE_LINK_ALL_TOKEN + loanLifeToken, accountType, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 借款后续步骤根据loanLifeToken 获取 轻重类型by首页链接（1，2，3）
     */
    public String queryAccountTypeLinkByLoanLifeToken(String loanLifeToken) {
        return cacheService.get(ACCOUNT_TYPE_LINK_ALL_TOKEN + loanLifeToken);
    }

    //========================= 轻重标识 Link 结束 =========================

    //========================= 轻重标识 API 开始 =========================

    /**
     * 借款第一步先根据r_i 缓存 轻重类型by风险策略（1，2，3）
     */
    public void cacheAccountTypeApiByRequestId(String requestId, String accountType) {
        if (StringUtil.isNullOrEmpty(accountType)) {
            return;
        }
        cacheService.set(ACCOUNT_TYPE_API_ALL_REQUEST_ID + requestId, accountType, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 借款第一步先根据r_i 获取 轻重类型by风险策略（1，2，3）
     */
    public String queryAccountTypeApiByRequestId(String requestId) {
        String result = cacheService.get(ACCOUNT_TYPE_API_ALL_REQUEST_ID + requestId);
        log.debug("开始获取轻重类型Api-byRequestId:result:{}", result);
        return result;
    }

    /**
     * 借款第一步先根据loanLifeToken 缓存 轻重类型by风险策略（1，2，3）
     */
    public void cacheAccountTypeApiByLoanLifeToken(String loanLifeToken, String accountType) {
        if (StringUtil.isNullOrEmpty(accountType)) {
            return;
        }
        cacheService.set(ACCOUNT_TYPE_API_ALL_TOKEN + loanLifeToken, accountType, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        log.debug("开始缓存轻重类型by风险策略-byLoanLifeToken:loanLifeToken:{}，accountType:{}", loanLifeToken, accountType);
    }

    /**
     * 借款后续步骤根据loanLifeToken 获取 轻重类型by风险策略（1，2，3）
     */
    public String queryAccountTypeApiByLoanLifeToken(String loanLifeToken) {
        String result = cacheService.get(ACCOUNT_TYPE_API_ALL_TOKEN + loanLifeToken);
        log.debug("开始获取轻重类型by风险策略-byLoanLifeToken:result:{}", result);
        return result;
    }
    //========================= 轻重标识 API 结束 =========================

    /**
     * 反欺诈安全策略-获取引导策略次数
     * 缓存中初始次数为0，引导过用户一次 +1
     */
    public boolean afterLendSubmitFastPayCount(String uid, Integer guideCount) {
        //更新之前，先从缓存中取出数据
        String result = cacheService.get(AFTER_LEND_FAST_PAY_COUNT + uid);
        if (StringUtil.isNotEmpty(result)) {
            JSONObject jsonObject = JSON.parseObject(result);
            String count = String.valueOf(jsonObject.get("count"));
            String cacheDateStr = String.valueOf(jsonObject.get("nowDateStr"));
            String nowDateStr = DateUtil.convert2Str(new Date(), DateUtil.NYR);
            //属于当天时间
            if (cacheDateStr.equals(nowDateStr)) {
                if (Integer.valueOf(count) < guideCount) {
                    //更新缓存
                    jsonObject.put("count", String.valueOf(Integer.valueOf(count) + 1));
                    cacheService.set(AFTER_LEND_FAST_PAY_COUNT + uid, JSON.toJSONString(jsonObject), afterLendFastPayCountTime, TimeUnit.SECONDS);
                    return true;
                } else {
                    return false;
                }
            } else {
                //更新成当天缓存，并且初始化
                Map<String, String> resultMap = Maps.newHashMap();
                resultMap.put("nowDateStr", DateUtil.convert2Str(new Date(), DateUtil.NYR));
                resultMap.put("count", "1");
                cacheService.set(AFTER_LEND_FAST_PAY_COUNT + uid, JSON.toJSONString(resultMap), afterLendFastPayCountTime, TimeUnit.SECONDS);
                return true;
            }
        }
        //初始化缓存次数
        Map<String, String> resultMap = Maps.newHashMap();
        resultMap.put("nowDateStr", DateUtil.convert2Str(new Date(), DateUtil.NYR));
        resultMap.put("count", "1");
        cacheService.set(AFTER_LEND_FAST_PAY_COUNT + uid, JSON.toJSONString(resultMap), afterLendFastPayCountTime, TimeUnit.SECONDS);
        return true;
    }

    public void cacheProductCd(String loanLifeToken, String productCd) {
        cacheService.set(PRODUCT_CD_KEY + loanLifeToken, productCd, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    public String queryProductCd(String loanLifeToken) {
        return cacheService.get(PRODUCT_CD_KEY + loanLifeToken);
    }


    /**
     * 当H5借款需要后置补件时，放入标识
     */
    public void cacheH5LendBlockPostSign(String loanLifeToken) {
        if (1 == configs.getH5LendPostRiskBlockGray()) {
            cacheService.set(POST_RISK_H5_SIGN + loanLifeToken, "sign", configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
            log.info("H5借款需要后置补件-替换url:{}", loanLifeToken);
        }
    }

    /**
     * 判断是否是H5借款后置补件
     */
    public boolean getH5LendBlockPostSign(String loanLifeToken) {
        String result = cacheService.get(POST_RISK_H5_SIGN + loanLifeToken);
        log.info("H5借款获取后置补件-替换url:{}", loanLifeToken);
        return !StringUtil.isNullOrEmpty(result);
    }

    /**
     * 记录借款第一步调用标签耗时
     */
    public void cacheLendFeatureHubTimeConsuming(String reqId, long time) {
        cacheService.set(LEND_FEATURE_HUB_TIME + reqId, String.valueOf(time), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        log.info("开始记录借款第一步调用标签耗时:reqId:{}，time:{}", reqId, time);
    }

    /**
     * 获取借款第一步调用标签耗时
     */
    public String queryLendFeatureHubTimeConsuming(String reqId) {
        String result = cacheService.get(LEND_FEATURE_HUB_TIME + reqId);
        log.info("开始获取借款第一步调用标签耗时:result:{}", result);
        return result;
    }

    /**
     * 记录借款第二步调用优惠券耗时
     */
    public void cacheLendSchemeCouponTimeConsuming(String reqId, long time) {
        cacheService.set(LEND_SCHEME_COUPON_TIME + reqId, String.valueOf(time), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取借款第二步调用优惠券耗时
     */
    public String queryLendSchemeCouponTimeConsuming(String reqId) {
        return cacheService.get(LEND_SCHEME_COUPON_TIME + reqId);
    }

    /**
     * 记录借款第二步调用路由耗时
     */
    public void cacheLendSchemeRouteTimeConsuming(String reqId, long time) {
        cacheService.set(LEND_SCHEME_ROUTE_TIME + reqId, String.valueOf(time), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取借款第二步调用路由耗时
     */
    public String queryLendSchemeRouteTimeConsuming(String reqId) {
        return cacheService.get(LEND_SCHEME_ROUTE_TIME + reqId);
    }

    /**
     * 记录借款第二步调用试算耗时
     */
    public void cacheLendSchemeSchemeTimeConsuming(String reqId, long time) {
        cacheService.set(LEND_SCHEME_SCHEME_TIME + reqId, String.valueOf(time), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取借款第二步调用试算耗时
     */
    public String queryLendSchemeSchemeTimeConsuming(String reqId) {
        return cacheService.get(LEND_SCHEME_SCHEME_TIME + reqId);
    }

    /**
     * 记录借款生成订单的当前时间（by uid维度，用户新生成一笔订单需要覆盖）
     * 因为极速三期逻辑，缓存时间上调到720分钟
     */
    public void cacheCompletionLendOrderTime(String uid) {
        ConvenientLendV2Config convenientLendV2Config = configs.getConvenientLendV2LendResultAdjustInfoConfig();
        int timeOut = convenientLendV2Config.getCompletionLendOrderTime() + 10;
        cacheService.set(COMPLETION_LEND_ORDER_TIME + uid, DateUtil.convert2Str(new Date(), DateUtil.ALL), timeOut, TimeUnit.MINUTES);
    }

    /**
     * 获取借款生成订单的当前时间
     */
    public String queryCompletionLendOrderTime(String uid) {
        return cacheService.get(COMPLETION_LEND_ORDER_TIME + uid);
    }

    /**
     * 记录极速借款-弹框生成（by uid维度，用户新生成一笔订单需要覆盖）
     */
    public void cacheConvenientResult(String uid, String scene) {
        Integer count = 1;
        String countStr = queryConvenientResult(uid, scene);
        if (StringUtil.isNotEmpty(countStr)) {
            count = Integer.parseInt(countStr) + 1;
        }
        cacheService.set(CONVENIENT_RESULT + scene + uid, String.valueOf(count), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取极速借款-弹框生成
     */
    public String queryConvenientResult(String uid, String scene) {
        return cacheService.get(CONVENIENT_RESULT + scene + uid);
    }


    /**
     * 清除 极速借款-弹框生成
     */
    public void deleteConvenientResult(String uid) {
        ArrayList<String> list = Lists.newArrayList();
        addListDeleteConvenient(uid, LendSchemeSceneEnum.HOME_PAGE.name(), list);
        addListDeleteConvenient(uid, LendSchemeSceneEnum.LEND_RESULT_PAGE.name(), list);
        addListDeleteConvenient(uid, LendSchemeSceneEnum.REPAY_RESULT_PAGE.name(), list);
        addListDeleteConvenient(uid, LendSchemeSceneEnum.CREDIT_LIMIT_PAGE.name(), list);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        cacheService.delete(list.toArray(new String[0]));
    }

    /**
     * 构建极速借款清除缓存列表
     *
     * @param uid   用户uid
     * @param scene 极速借款场景
     * @param list  缓存集合
     */
    private void addListDeleteConvenient(String uid, String scene, ArrayList<String> list) {
        if (StringUtil.isNotEmpty(queryConvenientResult(uid, scene))) {
            list.add(CONVENIENT_RESULT + scene + uid);
        }
    }

    /**
     * 记录借款第二步调用保险搭售耗时
     */
    public void cacheLendSchemeInsureTimeConsuming(String reqId, long time) {
        cacheService.set(LEND_SCHEME_INSURE_TIME + reqId, String.valueOf(time), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取借款第二步调用保险搭售耗时
     */
    public String queryLendSchemeInsureTimeConsuming(String reqId) {
        return cacheService.get(LEND_SCHEME_INSURE_TIME + reqId);
    }

    /**
     * 缓存倒计时借款埋点数据
     *
     * @param uid
     * @param countDownRecordBo
     */
    public void cacheCountDownRecordBo(String uid, CountDownRecordBo countDownRecordBo) {
        int i = configs.getLendCountdownConfig().getCountDownTimeConfig() + 10;
        cacheService.set(uid + LogMonitorUtil.COUNT_DOWN_EXPOSURE_TAG, JSON.toJSONString(countDownRecordBo), i, TimeUnit.MINUTES);
    }


    /**
     * 获取倒计时埋点数据
     *
     * @param uid
     * @return
     */
    public CountDownRecordBo getCacheCountDownRecordBo(String uid) {
        String result = cacheService.get(uid + LogMonitorUtil.COUNT_DOWN_EXPOSURE_TAG);
        if (StringUtil.isNotEmpty(result)) {
            return JSONObject.parseObject(result, CountDownRecordBo.class);
        }
        return null;
    }

    /**
     * 清除倒计时埋点数据
     *
     * @param uid
     * @return
     */
    public void deleteCacheCountDownRecordBo(String uid) {
        ArrayList<String> list = Lists.newArrayList();
        if (getCacheCountDownRecordBo(uid) != null) {
            list.add(uid + LogMonitorUtil.COUNT_DOWN_EXPOSURE_TAG);
        }
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        cacheService.delete(list.toArray(new String[0]));
    }

    /**
     * 极速借款-借款订单生成后缓存当前订单的资方（by uid）
     */
    public void cacheConvenientResultBank(String uid, String bank) {
        cacheService.set(CONVENIENT_RESULT_BANK + uid, bank, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 极速借款-获取上笔已经完成订单的资方（by uid）
     */
    public String queryConvenientResultBank(String uid) {
        return cacheService.get(CONVENIENT_RESULT_BANK + uid);
    }

    /**
     * 预借款流程-缓存cjjId
     */
    public void cachePreLendCjjId(String uid, String cjjId) {
        cacheService.set(PRE_LEND_CJJ_ID + uid, cjjId, 3, TimeUnit.DAYS);
    }

    /**
     * 获取预借款流程-缓存cjjId
     */
    public String queryPreLendCjjId(String uid) {
        return cacheService.get(PRE_LEND_CJJ_ID + uid);
    }

    public void cacheLendMatchV2(String loanLifeToken, LendMatchV2Resp resp) {
        cacheService.set(TRY_LEND_V2 + loanLifeToken, JSONObject.toJSONString(resp), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    public LendMatchV2Resp queryLendMatchV2(String loanLifeToken) {
        String result = cacheService.get(TRY_LEND_V2 + loanLifeToken);
        if (StringUtil.isNullOrEmpty(result)) {
            return null;
        }
        return JSONObject.parseObject(result, LendMatchV2Resp.class);
    }

    /**
     * 轻资产支持H5-缓存居住地
     */
    public void cacheLightLocationH5(String loanLifeToken, String bank, String location) {
        cacheService.set(LIGHT_LEND_H5_LOCATION + loanLifeToken + bank, location, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 轻资产支持H5-查找居住地
     */
    public String queryLightLocationH5(String loanLifeToken, String bank) {
        try {
            return cacheService.get(LIGHT_LEND_H5_LOCATION + loanLifeToken + bank);
        } catch (Exception e) {
            log.info("轻资产支持H5-查找居住地缓存异常");
        }
        return null;
    }


    /**
     * 根据loanLifeToken缓存重转轻唯一Token
     */
    public void cacheHeavyToLightToken(String loanLifeToken, String token) {
        cacheService.set(HEAVY_TO_LIGHT_TOKEN + loanLifeToken, token, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 根据loanLifeToken获取重转轻唯一Token
     */
    public String queryHeavyToLightToken(String loanLifeToken) {
        try {
            return cacheService.get(HEAVY_TO_LIGHT_TOKEN + loanLifeToken);
        } catch (Exception e) {
            log.info("根据loanLifeToken获取重转轻唯一Token异常");
        }
        return null;
    }

    /**
     * 借款T0-缓存轻重类型
     */
    public void cacheLendToAccountType(String uid, String accountType) {
        cacheService.set(LEND_T0_ACCOUNT_TYPE + uid, accountType, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 借款T0-获取轻重类型
     */
    public String queryLendToAccountType(String uid) {
        try {
            return cacheService.get(LEND_T0_ACCOUNT_TYPE + uid);
        } catch (Exception e) {
            log.info("借款T0-获取轻重类型异常");
        }
        return null;
    }


    /**
     * 根据重转轻唯一Token缓存重转轻试算耗时
     */
    public void cacheHeavyToLightTrialTime(String token, long time) {
        cacheService.set(HEAVY_TO_LIGHT_TRIAL_TIME + token, String.valueOf(time), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 根据重转轻唯一Token获取重转轻试算耗时
     */
    public String queryHeavyToLightTrialTime(String token) {
        try {
            return cacheService.get(HEAVY_TO_LIGHT_TRIAL_TIME + token);
        } catch (Exception e) {
            log.info("根据重转轻唯一Token获取重转轻试算耗时异常");
        }
        return null;
    }

    /**
     * 灵活还款需求-缓存productCd
     */
    public void cacheFreeRepayProductCd(String loanLifeToken, String productCd) {
        cacheService.set(FREE_REPAY_TOKEN + loanLifeToken, productCd, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 灵活还款需求-获取productCd
     */
    public String queryFreeRepayProductCd(String loanLifeToken) {
        return cacheService.get(FREE_REPAY_TOKEN + loanLifeToken);
    }

    /**
     * 灵活还款需求-借款第一步缓存撮合返回的productCd
     */
    public void cacheLendMatchProductCd(String loanLifeToken, List<RepayTypeBoV3> repayTypeList) {
        if (CollectionUtils.isEmpty(repayTypeList)) {
            return;
        }
        Map<String, String> result = Maps.newHashMap();
        repayTypeList.forEach(x ->
                result.put(x.getRepayTypCode(), x.getProductCd())
        );
        cacheService.set(LEND_MATCH_PRODUCT_CD + loanLifeToken, JSON.toJSONString(result), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }


    /**
     * 灵活还款需求-查询借款第一步缓存撮合返回的productCd
     */
    public Map<String, String> queryLendMatchProductCd(String loanLifeToken) {
        String result = cacheService.get(LEND_MATCH_PRODUCT_CD + loanLifeToken);
        if (StringUtil.isNotEmpty(result)) {
            return JSON.parseObject(result, Map.class);
        }
        return null;
    }

    /**
     * 极速借款二期：根据reqId缓存用户的轻重类型
     */
    public void cacheConvenientLendV2AccountType(String reqId, String accountType) {
        cacheService.set(CONVENIENT_V2_ACCOUNT_TYPE + reqId, accountType, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 极速借款二期：根据reqId获取用户的的轻重类型
     */
    public String queryConvenientLendV2AccountType(String reqId) {
        try {
            return cacheService.get(CONVENIENT_V2_ACCOUNT_TYPE + reqId);
        } catch (Exception e) {
            log.info("极速借款二期,获取用户的的轻重类型异常");
        }
        return null;
    }

    /**
     * 极速借款二期：根据reqId缓存用户的额度信息
     */
    public void cacheConvenientLendV2LimitInfo(String reqId, String result) {
        cacheService.set(CONVENIENT_V2_LIMIT + reqId, result, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 极速借款二期：根据reqId获取用户的额度信息
     */
    public String queryConvenientLendV2LimitInfo(String reqId) {
        try {
            return cacheService.get(CONVENIENT_V2_LIMIT + reqId);
        } catch (Exception e) {
            log.info("极速借款二期,获取用户的的额度信息异常");
        }
        return null;
    }

    /**
     * 极速借款二期：根据loanLifeToken缓存当前版本信息
     */
    public void cacheConvenientLendV2Version(String loanLifeToken, String result) {
        cacheService.set(CONVENIENT_V2_VERSION + loanLifeToken, result, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 极速借款二期：根据loanLifeToken获取当前版本信息
     */
    public String queryConvenientLendV2Version(String loanLifeToken) {
        try {
            return cacheService.get(CONVENIENT_V2_VERSION + loanLifeToken);
        } catch (Exception e) {
            log.info("极速借款二期,获取当前版本信息异常");
        }
        return null;
    }

    /**
     * 居住地策略化-根据loanLifeToken获取券后定价
     */
    public BigDecimal queryCouponRate(String loanLifeToken) {
        try {
            String result = cacheService.get(COUPON_RATE + loanLifeToken);
            if (StringUtil.isNotEmpty(result)) {
                return new BigDecimal(result);
            }
        } catch (Exception e) {
            log.info("居住地策略化-根据loanLifeToken获取券后定价异常");
        }
        return null;
    }

    /**
     * 居住地策略化-根据loanLifeToken缓存券后定价
     */
    public void cacheCouponRate(String loanLifeToken, BigDecimal couponRate) {
        try {
            if (null == couponRate) {
                return;
            }
            cacheService.set(COUPON_RATE + loanLifeToken, couponRate.toString(), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.info("居住地策略化-根据loanLifeToken缓存券后定价异常");
        }
    }

    /**
     * 灵活还款二期需求-缓存productMap
     */
    public void cacheFreeRepayRouteProductCdMap(String loanLifeToken, String productCdMap) {
        cacheService.set(LEND_ROUTE_PRODUCT_CD + loanLifeToken, productCdMap, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 灵活还款二期需求-获取productMap
     */
    public Map<String, String> queryFreeRepayRouteProductCdMap(String loanLifeToken) {
        String result = cacheService.get(LEND_ROUTE_PRODUCT_CD + loanLifeToken);
        if (StringUtil.isNotEmpty(result)) {
            return JSON.parseObject(result, Map.class);
        }
        return null;
    }

    /**
     * 预借款重构-缓存借款类型
     */
    public void cachePreLoanType(String loanLifeToken, String lendType) {
        cacheService.set(PRE_LOAN_LEND_TYPE + loanLifeToken, lendType, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 预借款重构-获取借款类型
     */
    public String queryPreLoanType(String loanLifeToken) {
        return cacheService.get(PRE_LOAN_LEND_TYPE + loanLifeToken);
    }

    /**
     * 缓存卡过滤信息
     *
     * @param cardFilterCacheInfoBo
     */
    public void cacheFilterCardInfo(CardFilterCacheInfoBo cardFilterCacheInfoBo, String cardId, Integer lendAmt, String loanLifeToken) {
        try {
            String redisKey = Md5Utils.getMD5Str(cardId + loanLifeToken + lendAmt);
            cacheService.set(CARD_FILTER + redisKey, JSON.toJSONString(cardFilterCacheInfoBo), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("缓存卡过滤信息异常:{}，cardId:{}", JSON.toJSONString(cardFilterCacheInfoBo), cardId, e);
        }
    }

    /**
     * 缓存获取卡过滤信息
     *
     * @param cardId
     * @return
     */
    public String getFilterCardInfo(String cardId, Integer lendAmt, String loanLifeToken) {
        try {
            String redisKey = Md5Utils.getMD5Str(cardId + loanLifeToken + lendAmt);
            return cacheService.get(CARD_FILTER + redisKey);
        } catch (Exception e) {
            log.warn("获取卡过滤信息异常，cardId:{}", cardId, e);
            return "";
        }
    }

    public void cacheLendMatchBo(String loanLifeToken, LendMatchBo resp) {
        cacheService.set(LEND_MATCH_BO + loanLifeToken, JSON.toJSONString(resp), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    public LendMatchBo queryLendMatchBo(String loanLifeToken) {
        String result = cacheService.get(LEND_MATCH_BO + loanLifeToken);
        if (StringUtil.isNullOrEmpty(result)) {
            return null;
        }
        return JSON.parseObject(result, LendMatchBo.class);
    }

    /**
     * 缓存是否走组件化试算-监控耗时使用
     *
     * @param isLayout 是否走组件化
     */
    public void cacheLayoutType(boolean isLayout) {
        try {
            cacheService.set(LAYOUT_TIME_TYPE + ParameterThreadLocal.getRequestId(), String.valueOf(isLayout), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.info("缓存-是否走组件化试算异常");
        }
    }

    /**
     * 获取是否走组件化试算-监控耗时使用
     *
     * @param requestId 请求id
     * @return
     */
    public boolean queryLayoutType(String requestId) {
        try {
            String result = cacheService.get(LAYOUT_TIME_TYPE + requestId);
            if (StringUtil.isNullOrEmpty(result)) {
                return false;
            }
            return Boolean.parseBoolean(result);
        } catch (Exception e) {
            log.info("获取-是否走组件化试算异常");
        }
        return false;
    }

    /**
     * 缓存电销借款方案（基于uid）
     *
     * @param uid 用户编码
     */
    public void cacheOnLineLendPlan(String uid, SpreadsheetLogsResp resp) {
        cacheService.set(ONLINE_LEND_PLAN + uid, JSON.toJSONString(resp), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取电销借款方案（基于uid）
     *
     * @param uid 用户编码
     * @return 电销借款方案
     */
    public SpreadsheetLogsResp queryOnLineLendPlan(String uid) {
        try {
            String result = cacheService.get(ONLINE_LEND_PLAN + uid);
            if (StringUtil.isNotEmpty(result)) {
                return JSON.parseObject(result, SpreadsheetLogsResp.class);
            }
        } catch (Exception e) {
            log.info("获取电销借款方案异常");
        }
        return null;
    }

    /**
     * 缓存电销标识（基于loanLifeToken）
     *
     * @param loanLifeToken 借款生命周期
     */
    public void cacheOnLineLendFlag(String loanLifeToken, LendSchemeSceneEnum scene) {
        try {
            boolean isCallBox = onlineLendService.onlineLendAutoTrial(scene);
            if (BooleanUtils.isNotTrue(isCallBox)) {
                return;
            }
            cacheService.set(ONLINE_LEND_FLAG + loanLifeToken, JSON.toJSONString(isCallBox), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.info("缓存电销借款标识异常");
        }
    }

    /**
     * 获取电销标识（基于loanLifeToken）
     *
     * @param loanLifeToken 用户编码
     * @return 电销标识
     */
    public boolean queryOnLineLendFlag(String loanLifeToken) {
        try {
            String result = cacheService.get(ONLINE_LEND_FLAG + loanLifeToken);
            if (StringUtil.isNotEmpty(result)) {
                return Boolean.parseBoolean(result);
            }
        } catch (Exception e) {
            log.info("获取电销借款标识异常");
        }
        return false;
    }

    /**
     * 借款用途优化需求-缓存是否是还呗标识
     */
    public void cacheLendUseChannel(String loanLifeToken, boolean isHb) {
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            return;
        }
        cacheService.set(LEND_USE_CHANNEL + loanLifeToken, String.valueOf(isHb), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 借款用途优化需求-获取是否是还呗标识
     */
    public Boolean queryLendUseChannel(String loanLifeToken) {
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            return true;
        }
        String result = cacheService.get(LEND_USE_CHANNEL + loanLifeToken);
        if (StringUtil.isNotEmpty(result)) {
            return JSON.parseObject(result, Boolean.class);
        }
        return false;
    }

    /**
     * 极速借款三期：根据uid缓存用户的借款失败结果
     */
    public void cacheLendFailResultForConvenient(String uid, String result) {
        ConvenientLendV2Config convenientLendV2Config = configs.getConvenientLendV2LendResultAdjustInfoConfig();
        int timeOut = convenientLendV2Config.getCompletionLendOrderTime() + 10;
        cacheService.set(CONVENIENT_LEND_FAIL_REFUSE + uid, result, timeOut, TimeUnit.MINUTES);
    }

    /**
     * 极速借款三期：根据uid获取用户的借款失败结果
     */
    public LendResultMsg queryLendFailResultForConvenient(String uid) {
        try {
            String result = cacheService.get(CONVENIENT_LEND_FAIL_REFUSE + uid);
            if (StringUtil.isNotEmpty(result)) {
                return JSON.parseObject(result, LendResultMsg.class);
            }
            return null;
        } catch (Exception e) {
            log.info("极速借款二期,获取用户的缓存借款失败结果异常");
        }
        return null;
    }

    /**
     * 极速借款三期：删除借款失败资方拒绝缓存
     */
    public void deleteLendFailResultForConvenient(String uid) {
        if (null != queryLendFailResultForConvenient(uid)) {
            List<String> list = Lists.newArrayList();
            list.add(CONVENIENT_LEND_FAIL_REFUSE + uid);
            cacheService.delete(list.toArray(new String[0]));
            log.info("已删除借款失败资方拒绝缓存:{}", uid);
        }
    }

    /**
     * 极速借款三期：根据loanLifeToken缓存当极速借款业务场景
     */
    public void cacheConvenientLendBizScene(String loanLifeToken, String result) {
        cacheService.set(CONVENIENT_BIZ_SCENE + loanLifeToken, result, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 极速借款三期：根据loanLifeToken缓存当极速借款业务场景
     */
    public String queryConvenientLendBizScene(String loanLifeToken) {
        try {
            return cacheService.get(CONVENIENT_BIZ_SCENE + loanLifeToken);
        } catch (Exception e) {
            log.info("极速借款三期,获取业务场景异常");
        }
        return null;
    }

    /**
     * 根据loanLifeToken缓存断直连模式
     *
     * @param loanLifeToken
     * @param lendRouteResp     v4
     * @param lendRouteResponse v3
     */
    public void cacheBusinessModel(String loanLifeToken, LendRouteV3Resp lendRouteResp, LendRouteResponse lendRouteResponse) {
        String businessModel = "";
        String fundLendMode = "";
        String fundGuaranteeMode = "";
        if (Objects.nonNull(lendRouteResp)) {
            businessModel = lendRouteResp.getBusinessModel();
            fundLendMode = lendRouteResp.getFundLendMode();
            fundGuaranteeMode = lendRouteResp.getFundGuaranteeMode();
        } else if (Objects.nonNull(lendRouteResponse)) {
            businessModel = lendRouteResponse.getBusinessModel();
            fundLendMode = lendRouteResponse.getFundLendMode();
        }

        // 客户断直连信息
        if (StringUtils.isNotBlank(businessModel)) {
            cacheService.set(HBLOANDEAL_BUSINESS_MODEL + loanLifeToken, businessModel, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        }
        // 资金断直连信息
        if (StringUtils.isNotBlank(fundLendMode)) {
            cacheService.set(HBLOANDEAL_FUND_MODE + loanLifeToken, fundLendMode, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        }
        // 资金担保模式
        if (StringUtils.isNotBlank(fundGuaranteeMode)) {
            cacheService.set(HBLOANDEAL_FUND_GUARANTEE_MODE + loanLifeToken, fundGuaranteeMode, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        }
    }

    /**
     * 根据loanLifeToken获取资金担保模式
     */
    public String queryFundGuaranteeMode(String loanLifeToken) {
        try {
            return cacheService.get(HBLOANDEAL_FUND_GUARANTEE_MODE + loanLifeToken);
        } catch (Exception e) {
            log.info("获取断直连资金担保模式异常");
        }
        return null;
    }

    /**
     * 根据loanLifeToken获取资金断直连模式
     */
    public String queryFundLendMode(String loanLifeToken) {
        try {
            return cacheService.get(HBLOANDEAL_FUND_MODE + loanLifeToken);
        } catch (Exception e) {
            log.info("获取断直连模式异常");
        }
        return null;
    }

    /**
     * 根据loanLifeToken获取资金断直连模式
     */
    public String queryLoanFundMode(String loanLifeToken) {
        try {
            return cacheService.get(HBLOANDEAL_LOAN_FUND_MODE + loanLifeToken);
        } catch (Exception e) {
            log.info("获取放款模式异常");
        }
        return null;
    }


    /**
     * 根据loanLifeToken获取业务模式
     */
    public String queryBusinessModel(String loanLifeToken) {
        try {
            return cacheService.get(HBLOANDEAL_BUSINESS_MODEL + loanLifeToken);
        } catch (Exception e) {
            log.info("获取业务模式异常");
        }
        return null;
    }

    /**
     * 缓存策略返回的居住地信息
     */
    public void cacheStrategyLocation(String loanLifeToken, LendLocationStrategyResp strategyResp) {
        if (null == strategyResp) {
            return;
        }
        cacheService.set(STRATEGY_LOCATION + loanLifeToken, JSON.toJSONString(strategyResp), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 查询策略返回的居住地信息
     */
    public LendLocationStrategyResp queryStrategyLocation(String loanLifeToken) {
        try {
            String location = cacheService.get(STRATEGY_LOCATION + loanLifeToken);
            if (StringUtil.isNotEmpty(location)) {
                return JSON.parseObject(location, LendLocationStrategyResp.class);
            }
            return null;
        } catch (Exception e) {
            log.info("查询策略返回的居住地信息异常");
        }
        return null;
    }

    /**
     * 查询借款额度
     */
    public LendLimitCacheBo queryLendLimitCache(String loanLifeToken) {
        try {
            String lendLimitStr = cacheService.get(LEND_LIMIT_LE + loanLifeToken);
            if (StringUtil.isNotEmpty(lendLimitStr)) {
                return JSON.parseObject(lendLimitStr, LendLimitCacheBo.class);
            }
            return null;
        } catch (Exception e) {
            log.info("查询借款额度信息异常");
        }
        return null;
    }

    /**
     * 缓存借款额度
     */
    public void cacheLendLimitCache(String loanLifeToken, Integer availableLimit, Integer customerAvailableLimit, Integer minLend) {
        if (null == availableLimit || null == customerAvailableLimit) {
            return;
        }
        LendLimitCacheBo lendLimitCacheBo = LendLimitCacheBo.builder().availableLimit(availableLimit).customerAvailableLimit(customerAvailableLimit).build();
        cacheService.set(LEND_LIMIT_LE + loanLifeToken, JSON.toJSONString(lendLimitCacheBo), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }


    /**
     * 极速借款-精准捞回：根据uid缓存用户的结果
     */
    public void cachePreciseRecoveryResult(String uid, String result) {
        ConvenientLendV2Config convenientLendV2Config = configs.getConvenientLendV2LendResultAdjustInfoConfig();
        Integer timeOut = convenientLendV2Config.getCompletionLendOrderTime() + 10;
        cacheService.set(PRECISE_RECOVERY + uid, result, timeOut, TimeUnit.MINUTES);
    }

    /**
     * 极速借款-精准捞回：根据uid获取用户的结果
     */
    public PreciseRecoveryBo queryPreciseRecoveryResult(String uid) {
        try {
            String result = cacheService.get(PRECISE_RECOVERY + uid);
            if (StringUtil.isNotEmpty(result)) {
                return JSON.parseObject(result, PreciseRecoveryBo.class);
            }
            return null;
        } catch (Exception e) {
            log.info("极速借款-精准捞回,获取用户的结果异常");
        }
        return null;
    }

    /**
     * 极速借款-精准捞回：删除极速借款-精准捞回缓存
     */
    public void deletePreciseRecoveryResult(String uid) {
        if (null != queryPreciseRecoveryResult(uid)) {
            List<String> list = Lists.newArrayList();
            list.add(PRECISE_RECOVERY + uid);
            cacheService.delete(list.toArray(new String[0]));
            log.info("已删除极速借款-精准捞回缓存:{}", uid);
        }
    }


    /**
     * 在极速借款-精准捞回后废弃
     * 极速借款二期：根据uid缓存用户的交易调价成功结果
     */
    public void cacheAdjustAuditResult(String uid, String result) {
        cacheService.set(AUDIT_ADJUST + uid, result);
    }


    /**
     * 极速借款：根据loanLifeToken 缓存极速借款二期消息类型
     */
    public void cacheConvenientLendMessageType(String loanLifeToken, String result) {
        cacheService.set(CONVENIENT_MESSAGE_TYPE + loanLifeToken, result, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 极速借款二期：根据loanLifeToken获取极速借款二期消息类型
     */
    public String queryConvenientLendMessageType(String loanLifeToken) {
        try {
            return cacheService.get(CONVENIENT_MESSAGE_TYPE + loanLifeToken);
        } catch (Exception e) {
            log.info("极速借款二期,获取当前版本信息异常");
        }
        return null;
    }


    /**
     * 缓存走还呗兜底验证动码
     */
    public void cacheHBVerifyCode(String result, String loanLifeToken) {
        cacheService.set(HB_VERIFY_V_CODE + loanLifeToken, result, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取走还呗兜底验证动码结果
     */
    public String queryHBVerifyCode(String loanLifeToken) {
        return Optional.ofNullable(cacheService.get(HB_VERIFY_V_CODE + loanLifeToken)).orElse("0");
    }

    /**
     * 缓存paymentengine原始报错信息
     */
    public void cachePaymentEngineErrorMessage(String result, String loanLifeToken) {
        if (StringUtil.isNullOrEmpty(loanLifeToken) || StringUtil.isNullOrEmpty(result)) {
            return;
        }
        cacheService.set(PAYMENT_ENGINE_ERROR_MSG + loanLifeToken, result, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取paymentengine原始报错信息
     */
    public String queryPaymentEngineErrorMessage(String loanLifeToken) {
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            return null;
        }
        String result = cacheService.get(PAYMENT_ENGINE_ERROR_MSG + loanLifeToken);
        log.info("获取paymentengine原始报错信息result:{}", result);
        if (StringUtil.isNotEmpty(result) && result.endsWith(":")) {
            result = "paymentengine报错:" + result.substring(0, result.indexOf(":"));
        }
        return Optional.ofNullable(result).orElse(null);
    }

    /**
     * 缓存借款降额信息
     */
    public void cacheLendReduceLimitMessage(String result, String loanLifeToken) {
        if (StringUtil.isNullOrEmpty(loanLifeToken) || StringUtil.isNullOrEmpty(result)) {
            return;
        }
        cacheService.set(HBLOANDEAL_REDUCE_LIMIT_MSG + loanLifeToken, result, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取借款降额信息
     */
    public Boolean queryLendReduceLimitMessage(String loanLifeToken) {
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            return false;
        }
        String result = cacheService.get(HBLOANDEAL_REDUCE_LIMIT_MSG + loanLifeToken);
        if (StringUtil.isNotEmpty(result)) {
            return Boolean.parseBoolean(result);
        }
        return false;
    }

    /**
     * 缓存轻资产预借款是否开户
     */
    public void cacheLightPreLoanHasOpen(LendMatchV2Resp lendMatchV2Resp, String loanLifeToken) {
        try {
            if (StringUtil.isNullOrEmpty(loanLifeToken)) {
                return;
            }
            if (null == lendMatchV2Resp || null == lendMatchV2Resp.getLightLendInfo()) {
                return;
            }
            cacheService.set(HBLOANDEAL_LIGHT_PRE_LOAN_HAS_OPEN + loanLifeToken, String.valueOf(lendMatchV2Resp.getLightLendInfo().isHasLightAccount()), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("缓存轻资产预借款是否开户异常");
        }
    }

    /**
     * 获取轻资产预借款是否开户
     */
    public Boolean queryLightPreLoanHasOpen(String loanLifeToken) {
        try {
            if (StringUtil.isNullOrEmpty(loanLifeToken)) {
                return null;
            }
            String result = cacheService.get(HBLOANDEAL_LIGHT_PRE_LOAN_HAS_OPEN + loanLifeToken);
            if (StringUtil.isNotEmpty(result)) {
                return Boolean.parseBoolean(result);
            }
        } catch (Exception e) {
            log.error("获取轻资产预借款是否开户异常");
        }
        return null;
    }

    /**
     * 缓存可用期数
     */
    public void cacheEnableStages(String loanLifeToken, LendRouteV3Resp lendRouteV3Resp) {
        try {
            if (StringUtil.isNullOrEmpty(loanLifeToken)) {
                return;
            }
            if (null == lendRouteV3Resp || CollectionUtils.isEmpty(lendRouteV3Resp.getEnableStages())) {
                return;
            }
            cacheService.set(HBLOANDEAL_ROUTE_ENABLE_STAGE_LIST + loanLifeToken, JSON.toJSONString(lendRouteV3Resp.getEnableStages()), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("缓存可用期数异常");
        }
    }

    /**
     * 获取可用期数
     */
    public List<Integer> queryEnableStages(String loanLifeToken) {
        try {
            if (StringUtil.isNullOrEmpty(loanLifeToken)) {
                return null;
            }
            String result = cacheService.get(HBLOANDEAL_ROUTE_ENABLE_STAGE_LIST + loanLifeToken);
            if (StringUtil.isNotEmpty(result)) {
                return JSON.parseArray(result, Integer.class);
            }
        } catch (Exception e) {
            log.error("获取可用期数异常");
        }
        return null;
    }


    /**
     * 借款第二步缓存重庆人行强弹标识 是:需要 否:不需要
     */
    public void cacheNeedPeopleCreditByTrialScheme(String loanLifeToken, boolean needSignPeopleCredit) {
        cacheService.set(SCHEME_NEED_PEOPLE_CREDIT + loanLifeToken, needSignPeopleCredit ? YES_VALUE : NO_VALUE, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }


    /**
     * 根据loanLifeToken取重庆人行标识 是:true 否:false
     */
    public Boolean getNeedPeopleCreditByCache(String loanLifeToken) {
        String needPeopleCredit = cacheService.get(SCHEME_NEED_PEOPLE_CREDIT + loanLifeToken);
        if (StringUtil.isNullOrEmpty(needPeopleCredit)) {
            return null;
        }
        return YES_VALUE.equals(needPeopleCredit);
    }

    /**
     * 预借款重构-缓存业务类型
     */
    public void cachePreBizType(String loanLifeToken, String bizType) {
        cacheService.set(PRE_LOAN_LEND_BIZ_TYPE + loanLifeToken, bizType, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 预借款重构-获取业务类型
     */
    public String queryPreBizType(String bizType) {
        return cacheService.get(PRE_LOAN_LEND_BIZ_TYPE + bizType);
    }

    /**
     * 根据repayToken缓存是否存在逾期订单
     */
    public void cacheOverdueOrder(String repayToken, String isOverdue) {
        cacheService.set(REPAY_OVERDUE_ORDER_TAG + repayToken, isOverdue, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 根据repayToken获取是否存在逾期订单
     */
    public String queryOverdueOrder(String repayToken) {
        return cacheService.get(REPAY_OVERDUE_ORDER_TAG + repayToken);
    }

    /**
     * 缓存借款5.0标识
     *
     * @param loanLifeToken 借款生命周期
     */
    public void cacheLendV5Flag(String loanLifeToken, Boolean lendV5Flag) {
        if (BooleanUtils.isNotTrue(lendV5Flag)) {
            return;
        }
        cacheService.set(LEND_V5_FLAG + loanLifeToken, YES_VALUE, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取借款5.0标识
     *
     * @param loanLifeToken 借款生命周期
     * @return 结果
     */
    public boolean queryLendV5Flag(String loanLifeToken) {
        String result = cacheService.get(LEND_V5_FLAG + loanLifeToken);
        if (StringUtil.isNullOrEmpty(result)) {
            return false;
        }
        return YES_VALUE.equals(result);
    }

    /**
     * 缓存借款5.0耗时上下文
     * 调用LE借款路由时需要拿到父流水
     *
     * @param loanLifeToken 借款生命周期
     */
    public void cacheLendCostParentBizId(String loanLifeToken, String nodeName, String parentBizId) {
        if (StringUtil.isNullOrEmpty(loanLifeToken) || Objects.isNull(parentBizId)) {
            return;
        }
        cacheService.set(nodeName + loanLifeToken, parentBizId, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取借款5.0耗时上下文
     *
     * @param loanLifeToken 借款生命周期
     * @return 结果
     */
    public String queryLendCostParentBizId(String loanLifeToken, String nodeName) {
        return cacheService.get(nodeName + loanLifeToken);
    }

    /**
     * 缓存借款5.0撮合完成时间
     *
     * @param loanLifeToken 借款生命周期
     */
    public void cacheLendMatchFinishTime(String loanLifeToken, long time) {
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            return;
        }
        cacheService.set(LEND_MATCH_FINISH_TIME + loanLifeToken, String.valueOf(time), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取借款5.0撮合完成时间
     *
     * @param loanLifeToken 借款生命周期
     */
    public Long queryLendMatchFinishTime(String loanLifeToken) {
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            return null;
        }
        String result = cacheService.get(LEND_MATCH_FINISH_TIME + loanLifeToken);
        if (StringUtil.isNullOrEmpty(result)) {
            return null;
        }
        return Long.valueOf(result);
    }

    /**
     * 缓存借款5.0路由完成时间
     *
     * @param loanLifeToken 借款生命周期
     */
    public void cacheLendRouteFinishTime(String loanLifeToken, long time) {
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            return;
        }
        cacheService.set(LEND_ROUTE_FINISH_TIME + loanLifeToken, String.valueOf(time), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取借款5.0路由完成时间
     *
     * @param loanLifeToken 借款生命周期
     */
    public Long queryLendRouteFinishTime(String loanLifeToken) {
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            return null;
        }
        String result = cacheService.get(LEND_ROUTE_FINISH_TIME + loanLifeToken);
        if (StringUtil.isNullOrEmpty(result)) {
            return null;
        }
        return Long.valueOf(result);
    }

    /**
     * 缓存借款5.0页面布局信息
     *
     * @param loanLifeToken 借款生命周期
     */
    public void cacheLendLayoutInfo(String loanLifeToken, List<LendLayoutComponent> components) {
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            return;
        }
        if (CollectionUtils.isEmpty(components)) {
            return;
        }
        cacheService.set(LEND_LAYOUT_INFO + loanLifeToken, JSON.toJSONString(components),
                configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 获取借款5.0页面布局信息
     *
     * @param loanLifeToken 借款生命周期
     */
    public List<LendLayoutComponent> queryLendLayoutInfo(String loanLifeToken) {
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            return Collections.emptyList();
        }
        String result = cacheService.get(LEND_LAYOUT_INFO + loanLifeToken);
        if (StringUtil.isNullOrEmpty(result)) {
            return Collections.emptyList();
        }
        return JSON.parseArray(result, LendLayoutComponent.class);
    }

    /**
     * 缓存试算页面-用户选择的借款用途
     *
     * @param loanLifeToken 借款生命周期
     */
    public void cacheChoosePurpose(String loanLifeToken, String result) {
        try {
            if (StringUtil.isNullOrEmpty(loanLifeToken)) {
                return;
            }
            if (StringUtil.isNullOrEmpty(result)) {
                return;
            }
            cacheService.set(LEND_PURPOSE_CHOOSE_INFO + loanLifeToken, result,
                    configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("缓存试算页面-用户选择的借款用途异常");
        }
    }

    /**
     * 获取试算页面-用户选择的借款用途
     *
     * @param loanLifeToken 借款生命周期
     */
    public String queryChoosePurpose(String loanLifeToken) {
        try {
            if (StringUtil.isNullOrEmpty(loanLifeToken)) {
                return null;
            }
            String result = cacheService.get(LEND_PURPOSE_CHOOSE_INFO + loanLifeToken);
            if (StringUtil.isNullOrEmpty(result)) {
                return null;
            }
            return result;
        } catch (Exception e) {
            log.warn("获取试算页面-用户选择的借款用途异常");
        }
        return null;
    }

    /**
     * 缓存试算结果-保费切线
     *
     * @param loanLifeToken 借款生命周期
     */
    public void cacheCapitalIRRPreposition(String loanLifeToken, BigDecimal result) {
        try {
            if (StringUtil.isNullOrEmpty(loanLifeToken)) {
                return;
            }
            if (null == result) {
                return;
            }
            cacheService.set(LEND_SCHEME_CAPITAL_IRR + loanLifeToken, result.toString(),
                    configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("缓存试算结果-保费切线异常");
        }
    }

    /**
     * 获取试算结果-保费切线
     *
     * @param loanLifeToken 借款生命周期
     */
    public String queryCapitalIRRPreposition(String loanLifeToken) {
        try {
            if (StringUtil.isNullOrEmpty(loanLifeToken)) {
                return null;
            }
            String result = cacheService.get(LEND_SCHEME_CAPITAL_IRR + loanLifeToken);
            if (StringUtil.isNullOrEmpty(result)) {
                return null;
            }
            return new BigDecimal(result).multiply(new BigDecimal("100")).stripTrailingZeros().toPlainString();
        } catch (Exception e) {
            log.error("获取试算结果-保费切线异常");
            return null;
        }
    }

    /**
     * 缓存极速借款版本，用于极速结块V1.0发送动码优化
     *
     * @param loanLifeToken 交易标识
     */
    public void cacheConvenientLendV1SubScene(String loanLifeToken, String subScene) {
        cacheService.set(CONVENIENT_LEND_VERSION + loanLifeToken, subScene, configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 查询极速借款版本，用于极速结块V1.0发送动码优化
     *
     * @param loanLifeToken 交易标识
     */
    public String queryConvenientLendV1SubScene(String loanLifeToken) {
        if (StringUtils.isBlank(loanLifeToken)) {
            return null;
        }
        return cacheService.get(CONVENIENT_LEND_VERSION + loanLifeToken);
    }

    /**
     * 缓存还款订单号或分期号
     *
     * @param loanLifeToken,orderNo 交易标识,订单号
     */
    public void cacheRepaymentList(String loanLifeToken, List<String> orderNo) {
        try {
            if (StringUtils.isBlank(loanLifeToken) || CollectionUtils.isEmpty(orderNo)) {
                return;
            }
            cacheService.set(REPAYMENT_LIST + loanLifeToken, JSON.toJSONString(orderNo), configs.getRepayOrderListTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("缓存还款订单号或分期号信息异常", e);
        }
    }

    /**
     * 获取还款订单号或分期号
     *
     * @param loanLifeToken 交易标识
     */
    public List<String> queryRepaymentList(String loanLifeToken) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return new ArrayList<>();
            }
            return JSON.parseArray(cacheService.get(REPAYMENT_LIST + loanLifeToken), String.class);
        } catch (Exception e) {
            log.warn("获取还款订单号或分期号信息异常", e);
            return new ArrayList<>();
        }
    }

    /**
     * 从缓存获取assetBank
     * 需注意，如果代码中有必须有参数要求必须要assetBank请使用getAssetBank方法
     * 此方法适用于没有获取到assetBank对业务主流程无影响，可继续走下去的场景
     *
     * @param loanLifeToken 借款流水号
     * @return assetBank
     */
    public String getAssetBankWithoutException(String loanLifeToken) {
        try {
            // 此方法中获取不到assetBank会抛出重新登陆的异常
            return getAssetBank(loanLifeToken);
        } catch (Exception e) {
            log.error("当前场景获取资方为空：{}", loanLifeToken);
            return "";
        }
    }

    /**
     * 缓存试算环节获取到的协议信息
     *
     * @param loanLifeToken    借款流水号
     * @param licenseAgreement 协议内容
     */
    public void cacheAgreementData(String loanLifeToken, PbcAgreementPopBo licenseAgreement) {
        try {
            if (StringUtils.isBlank(loanLifeToken) || Objects.isNull(licenseAgreement)) {
                return;
            }
            cacheService.set(LICENSE_AGREEMENT + loanLifeToken, JSON.toJSONString(licenseAgreement), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("缓存试算环节获取到的协议信息异常", e);
        }
    }

    /**
     * 从缓存获取试算环节获取到的协议信息
     *
     * @param loanLifeToken 借款流水号
     * @return 试算环节获取到的协议信息
     */
    public PbcAgreementPopBo getLicenseAgreement(String loanLifeToken) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return null;
            }
            String value = cacheService.get(LICENSE_AGREEMENT + loanLifeToken);
            if (StringUtils.isBlank(value)) {
                return null;
            }
            return JSON.parseObject(value, PbcAgreementPopBo.class);
        } catch (Exception e) {
            log.warn("缓存试算环节获取到的协议信息异常", e);
            return null;
        }
    }

    /**
     * 缓存是否支持P24权益
     *
     * @param loanLifeToken 借款流水号
     * @param supportP24    是否支持24+权益
     */
    public void cacheSupportEquity(String loanLifeToken, boolean supportP24) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return;
            }
            cacheService.set(SUPPORT_EQUITY + loanLifeToken, String.valueOf(supportP24),
                    configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("缓存是否支持P24权益异常");
        }
    }

    /**
     * 缓存获取是否支持权益
     *
     * @param loanLifeToken 借款流水好
     * @return 是否支持p24+权益
     */
    public boolean querySupportEquity(String loanLifeToken) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return false;
            }
            String value = cacheService.get(SUPPORT_EQUITY + loanLifeToken);
            if (StringUtils.isBlank(value)) {
                return false;
            }
            return Boolean.parseBoolean(value);
        } catch (Exception e) {
            log.error("缓存是否支持P24权益异常");
            return false;
        }
    }

    /**
     * 缓存用户是否可用24权益
     *
     * @param loanLifeToken 借款流水号
     * @param canUseEquity  是否可用24+权益
     * @return
     */
    public void cacheLightCanUseEquity(String loanLifeToken, String assetBank, boolean canUseEquity) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return;
            }
            cacheService.set(CAN_USE_EQUITY + loanLifeToken + assetBank, String.valueOf(canUseEquity),
                    configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("缓存是否可用P24权益异常");
        }
    }

    /**
     * 重资产缓存用户是否可用24权益
     *
     * @param loanLifeToken 借款流水号
     * @param canUseEquity  是否可用24+权益
     * @return 是否可以使用权益
     */
    public void cacheHeavyCanUseEquity(String loanLifeToken, boolean canUseEquity) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return;
            }
            cacheService.set(CAN_USE_EQUITY + loanLifeToken, String.valueOf(canUseEquity),
                    configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("缓存是否可用P24权益异常");
        }
    }


    /**
     * 缓存获取用户是否可用24权益
     *
     * @param loanLifeToken 借款流水号
     * @return 用户是否可用24权益
     */
    public boolean queryCanUseEquity(String loanLifeToken) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return false;
            }
            String assetBank = getAssetBank(loanLifeToken);
            String value;
            if (assetBankConfigService.isLightAssetBank(assetBank)) {
                value = cacheService.get(CAN_USE_EQUITY + loanLifeToken + assetBank);
            } else {
                value = cacheService.get(CAN_USE_EQUITY + loanLifeToken);
            }
            if (StringUtils.isBlank(value)) {
                return false;
            }
            return Boolean.parseBoolean(value);
        } catch (Exception e) {
            log.warn("缓存查询是否可用P24权益异常");
            return false;
        }
    }


    /**
     * 缓存轻资产权益试算结果
     *
     * @param cacheParamKey  缓存参数key
     * @param lendTrailBo    试算结果信息
     * @param cacheKeyPrefix 缓存key前缀
     */
    public void cacheLightSchemeResult(String cacheParamKey, LendTrailBo lendTrailBo, String cacheKeyPrefix) {
        try {
            if (Objects.isNull(lendTrailBo) || StringUtils.isBlank(cacheParamKey)) {
                return;
            }
            cacheService.set(cacheKeyPrefix + cacheParamKey, JSON.toJSONString(lendTrailBo),
                    configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("缓存轻资产权益试算结果异常,{},{}", cacheKeyPrefix, JSON.toJSONString(lendTrailBo), e);
        }
    }

    /**
     * 获取缓存的权益试算结果信息
     *
     * @param cacheParamKey  缓存参数key
     * @param cacheKeyPrefix 缓存key前缀
     * @return 权益试算结果信息
     */
    public LendTrailBo getLightSchemeResult(String cacheParamKey, String cacheKeyPrefix) {
        try {
            if (StringUtils.isBlank(cacheParamKey)) {
                return null;
            }
            String value = cacheService.get(cacheKeyPrefix + cacheParamKey);
            if (StringUtils.isBlank(value)) {
                return null;
            }
            return JSON.parseObject(value, LendTrailBo.class);
        } catch (Exception e) {
            log.error("获取缓存的试算结果信息异常,{}", cacheKeyPrefix, e);
            return null;
        }
    }

    /**
     * 缓存权益减免金额
     *
     * @param loanLifeToken        借款流水号
     * @param totalEquityReliefFee 权益减免息费金额
     */
    public void cacheTotalEquityReliefFee(String loanLifeToken, Integer totalEquityReliefFee) {
        try {
            if (StringUtils.isBlank(loanLifeToken) || Objects.isNull(totalEquityReliefFee)) {
                return;
            }
            int cacheTimeout = Objects.nonNull(configs.getCacheOrderTime().get(EQUITY_RELIEF_FEE)) ? configs.getCacheOrderTime().get(EQUITY_RELIEF_FEE) : 1;
            cacheService.set(EQUITY_RELIEF_FEE + loanLifeToken, String.valueOf(totalEquityReliefFee),
                    cacheTimeout, TimeUnit.HOURS);
        } catch (Exception e) {
            log.error("缓存权益减免金额异常:{}", loanLifeToken, e);
        }
    }

    /**
     * 获取缓存权益减免金额
     *
     * @param loanLifeToken 借款流水号
     */
    public Integer getTotalEquityReliefFee(String loanLifeToken) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return null;
            }
            String value = cacheService.get(EQUITY_RELIEF_FEE + loanLifeToken);
            if (StringUtils.isBlank(value)) {
                return null;
            }
            return Integer.parseInt(value);
        } catch (Exception e) {
            log.error("获取缓存权益减免金额异常:{}", loanLifeToken, e);
            return null;
        }
    }


    /**
     * 缓存最新的试算结果
     *
     * @param loanLifeToken 借款流水号
     * @param resp          最近一次试算le返回结果
     */
    public void cacheLatestSchemeResp(String loanLifeToken, LendSchemeTrailResp resp) {
        try {
            if (StringUtils.isBlank(loanLifeToken) || Objects.isNull(resp)) {
                return;
            }
            cacheService.set(LE_TRIAL_RESP + loanLifeToken, JSON.toJSONString(resp),
                    configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
            if (StringUtils.isNotBlank(resp.getLoanFundMode())) {
                cacheService.set(HBLOANDEAL_LOAN_FUND_MODE + loanLifeToken, resp.getLoanFundMode(),
                        configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            log.error("缓存最新的试算结果异常:{}", loanLifeToken, e);
        }
    }

    /**
     * 缓存获取最近一次的试算结果信息
     *
     * @param loanLifeToken 借款流水号
     * @return 试算结果
     */
    public LendSchemeTrailResp getLatestSchemeResp(String loanLifeToken) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return null;
            }
            String result = cacheService.get(LE_TRIAL_RESP + loanLifeToken);
            if (StringUtils.isBlank(result)) {
                return null;

            }
            return JSON.parseObject(result, LendSchemeTrailResp.class);
        } catch (Exception e) {
            log.error("缓存最新的试算结果异常:{}", loanLifeToken, e);
            return null;
        }
    }

    /**
     * REQ-35008 功能二：缓存借款本次真实试算的 le 请求参数。
     * 息费明示权益口径同步试算时复用该参数、仅改勾选权益属性，保证除权益开关外其余参数与本次试算完全一致。
     *
     * @param loanLifeToken 借款流水号
     * @param req           本次试算实际下发给 le 的请求参数
     */
    public void cacheLatestSchemeReq(String loanLifeToken, LendSchemeTrailReq req) {
        try {
            if (StringUtils.isBlank(loanLifeToken) || Objects.isNull(req)) {
                return;
            }
            cacheService.set(LE_TRIAL_REQ + loanLifeToken, JSON.toJSONString(req),
                    configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("缓存最新的试算请求参数异常:{}", loanLifeToken, e);
        }
    }

    /**
     * REQ-35008 功能二：获取借款本次真实试算的 le 请求参数（返回反序列化副本，可安全改写）。
     *
     * @param loanLifeToken 借款流水号
     * @return 试算请求参数；无缓存返回 {@code null}
     */
    public LendSchemeTrailReq getLatestSchemeReq(String loanLifeToken) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return null;
            }
            String result = cacheService.get(LE_TRIAL_REQ + loanLifeToken);
            if (StringUtils.isBlank(result)) {
                return null;
            }
            return JSON.parseObject(result, LendSchemeTrailReq.class);
        } catch (Exception e) {
            log.error("获取最新的试算请求参数异常:{}", loanLifeToken, e);
            return null;
        }
    }

    /**
     * 删除最新的试算结果缓存信息
     *
     * @param loanLifeToken 借款流水号
     */
    public void deleteLatestSchemeResp(String loanLifeToken) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return;
            }
            cacheService.deleteKey(LE_TRIAL_RESP + loanLifeToken);
        } catch (Exception e) {
            log.error("删除最新试算结果异常:{}", loanLifeToken, e);
        }
    }

    /**
     * 连续借款缓存trylend请求参数
     *
     * @param req trylend请求参数
     */
    public void cacheContinueLendTryLendReq(TryLendV2Req req) {
        try {
            boolean notCache = Objects.isNull(req) || StringUtils.isBlank(req.getLoanLifeToken()) || BooleanUtils.isTrue(req.isContinueLend());
            if (notCache) {
                return;
            }
            cacheService.set(CONTINUE_LEND_TRYLEND_REQ + req.getLoanLifeToken(), JSON.toJSONString(req),
                    configs.getContinueLendConf().getContinueLendCacheTime(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("cacheContinueLendTryLendReq:{}", req, e);
        }
    }


    /**
     * 连续借款缓存trylend请求参数
     *
     * @param loanLifeToken 借款流水号
     */
    public TryLendV2Req queryContinueLendTryLendReq(String loanLifeToken) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return null;
            }
            String result = cacheService.get(CONTINUE_LEND_TRYLEND_REQ + loanLifeToken);
            if (StringUtils.isBlank(result)) {
                return null;
            }
            return JSON.parseObject(result, TryLendV2Req.class);
        } catch (Exception e) {
            log.error("queryContinueLendTryLendReq:{}", loanLifeToken, e);
            return null;
        }
    }

    /**
     * 获取缓存信息
     *
     * @param prefix 前缀
     * @param key    缓存key
     * @param clazz  缓存对象类
     * @param <T>    缓存对象类
     * @return 缓存对象
     */
    public <T> T queryFromCache(String prefix, String key, Class<T> clazz) {

        try {
            if (StringUtils.isBlank(key)) {
                return null;
            }

            if (StringUtils.isNotBlank(prefix)) {
                key = prefix + key;
            }

            String result = cacheService.get(key);
            if (StringUtils.isBlank(result)) {
                return null;
            }
            return JSON.parseObject(result, clazz);
        } catch (Exception e) {
            log.error(prefix + "queryFromCache:{}", key, e);
            return null;
        }
    }

    /**
     * 缓存lendMatch返回结果信息
     *
     * @param loanLifeToken   借款流水号
     * @param lendMatchV2Resp lendMatch返回结果
     */
    public void cacheContinueLendLendMatch(String loanLifeToken, LendMatchV2Resp lendMatchV2Resp) {
        try {
            if (Objects.isNull(lendMatchV2Resp) || StringUtils.isBlank(loanLifeToken)) {
                return;
            }
            cacheService.set(CONTINUE_LEND_LENDMATCH_RESP + loanLifeToken, JSON.toJSONString(lendMatchV2Resp),
                    configs.getContinueLendConf().getContinueLendCacheTime(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("cacheContinueLendLendMatch:{}", lendMatchV2Resp, e);
        }
    }

    /**
     * 获取连续借款关联的lendMatch缓存结果信息
     *
     * @param relatedLoanLifeToken 关联的借款流水号
     * @return lendMatch缓存结果
     */
    public LendMatchV2Resp queryContinueLendMatchResult(String relatedLoanLifeToken) {
        try {
            if (StringUtils.isBlank(relatedLoanLifeToken)) {
                return null;
            }
            String result = cacheService.get(CONTINUE_LEND_LENDMATCH_RESP + relatedLoanLifeToken);
            if (StringUtils.isBlank(result)) {
                return null;
            }
            return JSON.parseObject(result, LendMatchV2Resp.class);
        } catch (Exception e) {
            log.error("queryContinueLendMatchResult:{}", relatedLoanLifeToken, e);
            return null;
        }
    }

    /**
     * 缓存已提交银行列表
     *
     * @param parentLoanLifeToken 父流程借款流水号
     * @param bank                当前借款提交的资方
     */
    public void cacheContinueLendHadSubmitBanks(String parentLoanLifeToken, String bank) {
        try {

            if (StringUtils.isBlank(parentLoanLifeToken) || StringUtils.isBlank(bank)) {
                return;
            }
            String accountType = getAccountType(parentLoanLifeToken);
            if (!AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                return;
            }

            // 缓存获取已存储的提交银行列表
            List<String> hadSubmitBanks = queryContinueLendHadSubmitBanks(parentLoanLifeToken);
            hadSubmitBanks.add(bank);
            cacheService.set(CONTINUE_LEND_HAD_SUBMIT_BANKS + parentLoanLifeToken, JSON.toJSONString(hadSubmitBanks),
                    configs.getContinueLendConf().getContinueLendCacheTime(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("cacheContinueLendHadSubmitBanks:{}", parentLoanLifeToken, e);
        }
    }

    /**
     * 获取连续借款关联的已提交银行列表
     *
     * @param parentLoanLifeToken 关联提交的主流程借款流水号
     * @return 连续借款关联的已提交银行列表
     */
    public List<String> queryContinueLendHadSubmitBanks(String parentLoanLifeToken) {
        try {
            if (StringUtils.isBlank(parentLoanLifeToken)) {
                return new ArrayList<>();
            }
            String result = cacheService.get(CONTINUE_LEND_HAD_SUBMIT_BANKS + parentLoanLifeToken);
            if (StringUtils.isBlank(result)) {
                return new ArrayList<>();
            }
            return JSON.parseArray(result, String.class);
        } catch (Exception e) {
            log.error("queryContinueLendMatchResult:{}", parentLoanLifeToken, e);
            return new ArrayList<>();
        }
    }

    /**
     * 缓存息费明细路由资方列表（REQ-34839）
     * <p>
     * 缓存 lendengine 路由返回的多资方列表（含 assetId + assetBank），供 preLend 阶段解析外露资方使用。
     *
     * @param loanLifeToken 借款流水号
     * @param assetList     路由资方列表（含 assetId + assetBank）
     */
    public void cacheCostDetailRouteAssetList(String loanLifeToken, List<RoutableFundBo> assetList) {
        try {
            if (StringUtils.isBlank(loanLifeToken) || CollectionUtils.isEmpty(assetList)) {
                return;
            }
            cacheService.set(COST_DETAIL_ROUTE_ASSET_LIST + loanLifeToken, JSON.toJSONString(assetList),
                    configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
            log.info("REQ-34839 cacheCostDetailRouteAssetList loanLifeToken={}, count={}", loanLifeToken, assetList.size());
        } catch (Exception e) {
            log.error("REQ-34839 cacheCostDetailRouteAssetList error, loanLifeToken={}", loanLifeToken, e);
        }
    }

    /**
     * 获取息费明细路由资方列表（REQ-34839）
     *
     * @param loanLifeToken 借款流水号
     * @return 路由资方列表（含 assetId + assetBank），缓存未命中返回空列表
     */
    public List<RoutableFundBo> getCostDetailRouteAssetList(String loanLifeToken) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return new ArrayList<>();
            }
            String value = cacheService.get(COST_DETAIL_ROUTE_ASSET_LIST + loanLifeToken);
            if (StringUtils.isBlank(value)) {
                return new ArrayList<>();
            }
            return JSON.parseArray(value, RoutableFundBo.class);
        } catch (Exception e) {
            log.error("REQ-34839 getCostDetailRouteAssetList error, loanLifeToken={}", loanLifeToken, e);
            return new ArrayList<>();
        }
    }
}
