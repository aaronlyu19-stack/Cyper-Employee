package cn.caijiajia.lendengine.service.impl.route;

import cn.caijiajia.adlink.common.req.DspTraceReq;
import cn.caijiajia.adlink.common.resp.DspClickRecordResp;
import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.req.GetLendParamReq;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.bankgateway.common.resp.GetLendParamResp;
import cn.caijiajia.bankgateway.rpc.BankgatewayRpc;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.decisionflow.common.req.InputItemReq;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.base.LELogger;
import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.FeeRate;
import cn.caijiajia.lendengine.client.delegator.AdLinkRpc;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.client.delegator.UserDelegator;
import cn.caijiajia.lendengine.common.constant.InputKeysNameConstants;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.GrayLevelSwitchConfig;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendEngineGraySwitchFuncName;
import cn.caijiajia.lendengine.constant.StageOrderStatus;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.lendcommonservice.service.input.InputKeysService;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.safetyrpc.CommonOrderQueryInput;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.GetItemValueReq;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.realrisk.feignclient.LoanAuditFeignClient;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.user.common.resp.GetAppChannelResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Sets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;

/**
 * @author jiangweifeng
 * @date
 * @description 路由公共类
 */
@Slf4j
public abstract class AbstractRoute {

    private static final Integer SWITCH_CLOSE = 0;
    @Autowired
    protected SafetyRpc safetyRpc;
    @Autowired
    protected LendengineFunctions lendengineFunctions;
    @Autowired
    protected Configs configs;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private UserDelegator userDelegator;
    @Autowired
    private AdLinkRpc adLinkRpc;
    @Autowired
    private LendengineFunctions functions;
    @Autowired
    private LoanWrapperService loanWrapperService;
    @Autowired
    private LoanAuditFeignClient loanAuditFeignClient;
    @Autowired
    private RiskBizCoreService riskBizCoreService;
    @Autowired
    private BankgatewayRpc bankgatewayRpc;
    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;
    @Resource(name = "routerExecutor")
    private ThreadPoolTaskExecutor executor;
    @Autowired
    private DecisionClientService decisionClientService;
    @Autowired
    private InputKeysService inputKeysService;
    @Autowired
    private TcInputMySqlSalveService tcInputMySqlSalveService;

    /**
     * 获取decision route输入项请求实例
     *
     * @param itemKey
     * @param uid
     * @return
     */
    private static InputItemReq getInputItemReq(String itemKey, String uid) {
        Map<String, String> inputItemParam = Maps.newHashMap();
        inputItemParam.put("uid", uid);

        return InputItemReq.builder()
                .itemKey(itemKey)
                .relatedValueMap(inputItemParam)
                .build();
    }

    private static Map getDefaultAssetBankTodayValidLendAmount(String assetBanks, int value) {
        Map result = Maps.newHashMap();
        if (StringUtils.isBlank(assetBanks)) {
            return result;
        }
        for (String assetBank : TradeUtils.toList(assetBanks, ",")) {
            result.put(assetBank + "todayValidTotalLendAmountFromLE", value);
        }
        return result;
    }

    /**
     * 获取路由Facts
     *
     * @param uid
     * @return
     */
    protected Map<String, Object> getRouteFacts(String uid) {
        Map<String, Object> routeFacts = new HashMap(512); // decision route facts
        String[] itemKeys = {"lendInputParams", "ruleParams", "bankgatewayParams", "inputItemParams", "lightAssetInputItemParams", "cashFeeAnnualRateInfo", "weNaInputInfo"};
        CountDownLatch countDownLatch = new CountDownLatch(itemKeys.length);
        List<Future<InputItemFactsBo>> futures = new ArrayList<>();
        for (String itemKey : itemKeys) {
            InputItemFactTaskBo inputItemFactTaskBo = new InputItemFactTaskBo();
            inputItemFactTaskBo.setItemKey(itemKey);
            inputItemFactTaskBo.setUid(uid);
            futures.add(executor.submit(new InputItemFactsWorker(countDownLatch, inputItemFactTaskBo,
                    ParameterThreadLocal.getRequestId(), HttpClientThreadLocal.getTraceId())));
        }

        try {
            countDownLatch.await();
            for (Future<InputItemFactsBo> future : futures) {
                InputItemFactsBo inputItemFactsBo = future.get();
                // 从Loan获取借款路由facts
                addDecisionRouteFacts(inputItemFactsBo.getResult(),
                        routeFacts, uid, inputItemFactsBo.getItemKey());
            }
        } catch (Exception e) {
            log.warn("获取六大输入项失败...", e);
        }

        // 预借款需要uid
        routeFacts.put("uid", uid);
        return routeFacts;
    }

    protected Map<String, Object> getLendInputParamsV3(String uid) {
        InputItemFactTaskBo inputItemFactTaskBo = new InputItemFactTaskBo();
        inputItemFactTaskBo.setUid(uid);
        return getLendInputParamsV3(inputItemFactTaskBo);
    }

    /**
     * 灰度mySql版本
     *
     * @return
     */
    protected Map<String, Object> getLendInputParamsV3(InputItemFactTaskBo inputItemFactTaskBo) {
        Map<String, Object> itemResult = new HashMap<>();
        try {
            //满足灰度替换方案
            Map<String, Object> mySqlResultMap = tcInputMySqlSalveService.getTcInputUseSqlSalveByAssetId();
            if (MapUtils.isEmpty(mySqlResultMap)) {
                log.warn("AbstractRoute.tcInputMySqlSalveService.getTcInputUseMySqlSalve() is return empty!");
                return itemResult;
            }
            return mySqlResultMap;
        } catch (Exception e) {
            log.warn("getLendInputParamsV3 is error , uid is {} ", inputItemFactTaskBo.getUid(), e);
            return itemResult;

        }
    }

    private void compareAdbAndLoanLog(Map<String, Object> loanInputMap, Map<String, Object> adbMap) {
        try {
            Map<String, String> logMap = new HashMap<>();
            Set<String> retainSet = new HashSet<>(adbMap.keySet());

            retainSet.retainAll(loanInputMap.keySet());

            if (CollectionUtils.isNotEmpty(retainSet)) {
                retainSet.forEach((k) -> {
                    // todo 过渡方案 后续整个方法可以删掉 仅用于对比使用
                    Object adbValue = ObjectUtils.isEmpty(adbMap.get(k)) ? "0" : adbMap.get(k);
                    logMap.put(k, Joiner.on("").skipNulls().join("loan_",
                            String.valueOf(loanInputMap.get(k)), "-le_",
                            String.valueOf(adbValue),
                            "-result:",
                            compareResult(loanInputMap.get(k), adbValue)));
                });
            }
            log.debug("tc facts before set result is {}", JSON.toJSONString(loanInputMap));
            log.debug("loan vs le result is -> {}", JSON.toJSONString(logMap));
        } catch (Exception e) {
            log.warn("compareAdbAndLoanLog error", e);
        }
    }

    private String compareResult(Object a, Object b) {
        try {
            if ((a instanceof String || a instanceof Integer) && (b instanceof String || b instanceof Integer)) {
                return String.valueOf(Integer.parseInt(String.valueOf(a)) == Integer.parseInt(String.valueOf(b)))
                        .concat(":").concat(String.valueOf(Integer.parseInt(String.valueOf(a)) - Integer.parseInt(String.valueOf(b))));
            }
        } catch (Exception e) {
            return "false-0";
        }
        return "false-0";
    }

    /**
     * 从bankgateway获取借款路由facts
     *
     * @param uid
     * @return
     */
    private Map<String, Object> getBankGatewayFacts(String uid) {
        if (isGetInputKeys(InputKeysNameConstants.BANK_GATEWAY_FACTS)) {
            GetLendParamResp lendParams = bankgatewayRpc.getLendParams(
                    GetLendParamReq.builder().uid(uid).build());
            if ((null != lendParams) && MapUtils.isNotEmpty(lendParams.getCustomerInfo())) {
                Map<String, Object> lendParamsMap = Maps.newHashMap();
                for (Map.Entry<String, Object> stringObjectEntry : lendParams.getCustomerInfo().entrySet()) {
                    JSONObject json = (JSONObject) JSONObject.toJSON(stringObjectEntry.getValue());
                    for (Map.Entry<String, Object> objectEntry : json.entrySet()) {
                        lendParamsMap.put(
                                stringObjectEntry.getKey() + "_" + objectEntry.getKey().toUpperCase(),
                                objectEntry.getValue());
                    }
                }
                return lendParamsMap;
            }
        }
        return null;
    }

    protected boolean isCanRepaymentAny(String uid, String businessType) {
        String key;

        if (BizTypeCode.isBalanceTransfer(businessType)) {
            key = "r_obtaindata_r_BALANCE_TRANSFER_REPAY_ANYOB";
        } else if (BizTypeCode.isCash(businessType)) {
            key = "r_obtaindata_r_CASH_REPAY_ANYOB";
        } else {
            return false;
        }
        try {
            long getObtainDataStart = System.currentTimeMillis();
            return featureQueryServiceDelegator.getFeatureValue(uid, key, null);
        } catch (Exception e) {
            log.warn("获取用户是否有随借随还的借款资格失败，默认无资格", e);
        }
        return false;
    }

    /**
     * 从InputItem获取借款路由facts
     *
     * @param uid
     * @return
     */
    private Map<String, Object> getInputItemFacts(String uid) {
        // 无缝路由需要从loan获取的输入项Key
        final List<String> seamlessRouteInputItemKeys = Lists.newArrayList();
        seamlessRouteInputItemKeys.add("firstLendToNowDayInterval");
        seamlessRouteInputItemKeys.add("maxExceedDay");
        seamlessRouteInputItemKeys.add("historyExceedCount");
        seamlessRouteInputItemKeys.add("repayCount");
        seamlessRouteInputItemKeys.add("exceedDays5Count");

        // 为了避免byconfig输入项，decisionflow频繁调用，迁移部分输入项由LE直接调用loan
        if (configs.getGetConfigKeysValueSwitch() == 1 && configs.getInputKeysConfig() != null) {
            Set<String> keysSet = configs.getInputKeysConfig().keySet();
            if (CollectionUtils.isNotEmpty(keysSet)) {
                seamlessRouteInputItemKeys.addAll(keysSet);
            }
        }

        Map<String, Object> itemMap = null;
        Map<String, Object> itemValue = loanWrapperService.getLendItemValues(
                GetItemValueReq.builder().uid(uid).itemKeyList(seamlessRouteInputItemKeys).build());
        if (MapUtils.isNotEmpty(itemValue)) {
            itemMap = Maps.newHashMap();
            for (String key : seamlessRouteInputItemKeys) {
                Object inputKeyValue = itemValue.get(key);
                if (inputKeyValue == null && configs.getInputKeysConfig() != null && configs.getInputKeysConfig().containsKey(key)) {
                    inputKeyValue = LEUtils.nvl(itemValue.get(key), configs.getInputKeysConfig().get(key));
                }

                itemMap.put(key.toUpperCase(), inputKeyValue);
                itemMap.put(key, inputKeyValue);
            }
        }

        log.debug("call loan get input key is {}", JSON.toJSONString(itemMap));
        return itemMap;
    }

    /**
     * 增加临时facts
     *
     * @param paramMap
     * @param decisionRouteFacts
     * @param uid                (just for log)
     * @param flag               (just for log)
     */
    private void addDecisionRouteFacts(Map<String, Object> paramMap,
                                       Map<String, Object> decisionRouteFacts,
                                       String uid, String flag) {

        if (MapUtils.isNotEmpty(paramMap)) {
            decisionRouteFacts.putAll(paramMap);
            paramMap.clear();
        }
    }

    /**
     * 获取轻资产输入项facts
     *
     * @param uid
     * @return
     */
    public Map<String, Object> getLightAssetInputItemFacts(String uid) {
        Map<String, Object> map = Maps.newHashMap();

        if (isGetInputKeys(InputKeysNameConstants.LIGHT_ASSET_INPUT_ITEMFACTS)) {
            try {
                // 获取loanmarket中中银导流的数据
                String bocDLCreditStatus = null;
                Integer bocDLCreditLimit = null;
                // 从decision route中获取输入项数据
                String bocWFCreditStatus = null;
                Integer bocWFCreditLimit = null;
                List<InputItemReq> inputItemReqList = Lists.newArrayList();
                inputItemReqList.add(getInputItemReq("common.bocdocking.bocWfCreditStatus", uid));
                inputItemReqList.add(getInputItemReq("common.bocdocking.bocWfCreditLimit", uid));
                // loanmarket中中银导流无数据
                inputItemReqList.add(getInputItemReq("common.bocdocking.bocDlCreditStatus", uid));
                inputItemReqList.add(getInputItemReq("common.bocdocking.bocDlCreditLimit", uid));

                Map<String, Object> drMap = decisionClientService.getInputItemValues(inputItemReqList);
                if (null != drMap) {
                    bocWFCreditStatus = (String) drMap.get("bocWfCreditStatus");
                    bocWFCreditLimit = (Integer) drMap.get("bocWfCreditLimit");
                    bocDLCreditStatus = (String) drMap.get("bocDlCreditStatus");
                    bocDLCreditLimit = (Integer) drMap.get("bocDlCreditLimit");
                }

                map.put("BOCWFCREDITSTATUS", bocWFCreditStatus);
                map.put("BOCWFCREDITLIMIT", bocWFCreditLimit);
                map.put("BOCDLCREDITSTATUS", bocDLCreditStatus);
                map.put("BOCDLCREDITLIMIT", bocDLCreditLimit);


                //查询导流的可用额度
                CreditAccountResp creditAccountResp = bankGatewayProxyService.getCreditAccountInfo(
                        CreditAccountReq.builder().assetId("BOC-DL").bank("BOC").uid(uid).build());
                if (null != creditAccountResp) {
                    map.put("BOCLD_CAN_LEND_MAX_AMOUNT", creditAccountResp.getCanLendMaxAmount());
                }

                //查询用户渠道信息
                map.putAll(getUserChannelFacts(uid, ParameterThreadLocal.getCjjId()));
            } catch (Exception e) {
                log.warn("查询导流相关输入项异常，uid=" + uid, e);
            }
        }

        return map;
    }

    /**
     * 获取用户渠道facts
     *
     * @param uid
     * @param cjjId
     * @return
     */
    public Map<String, Object> getUserChannelFacts(String uid, String cjjId) {
        Map<String, Object> map = Maps.newHashMap();

        if (isGetInputKeys(InputKeysNameConstants.USER_CHANNEL_KEYS)) {
            // 查询渠道信息
            try {
                GetAppChannelResp getAppChannelResp = userDelegator.getAppChannel(uid, cjjId);
                if (null != getAppChannelResp) {
                    if (StringUtils.isNotEmpty(getAppChannelResp.getChannelPackageId())) {
                        map.put("userChannelPackageId", getAppChannelResp.getChannelPackageId());
                    }
                    if (StringUtils.isNotEmpty(getAppChannelResp.getSpreadName())) {
                        map.put("userSpreadName", getAppChannelResp.getSpreadName());
                    }
                }

                if (!GrayLevelSwitchConfig.isOn(LendEngineGraySwitchFuncName.ADLINK_NOT_USE_SWITCH, configs)) {
                    DspTraceReq dspTraceReq = new DspTraceReq();
                    dspTraceReq.setUid(uid);
                    DspClickRecordResp dspClickRecordResp = adLinkRpc.getDspTraceByUidAndAppName(dspTraceReq);
                    if (null != dspClickRecordResp) {
                        if (StringUtils.isNotEmpty(dspClickRecordResp.getSource())) {
                            map.put("adlinkSource", dspClickRecordResp.getSource());
                        }
                        if (StringUtils.isNotEmpty(dspClickRecordResp.getDspName())) {
                            map.put("adlinkDspName", dspClickRecordResp.getDspName());
                        }
                    }
                }
                log.debug("查询渠道信息,uid=" + uid + ",map=" + map.toString());
            } catch (Exception e) {
                log.warn("查询渠道信息异常,uid=" + uid, e);
            }
        }

        // 查询用户特殊订单
        try {
            // 特定状态
            final Set<String> specialStatus = Sets.newHashSet();
            specialStatus.add(StageOrderStatus.PAY_OFF.toString());
            specialStatus.add(StageOrderStatus.EXCEED.toString());
            specialStatus.add(StageOrderStatus.LENDING.toString());
            map.put("orderCount", (int) safetyRpc.queryOrderCount(CommonOrderQueryInput.builder()
                    .uid(uid)
                    .lendStatus(Lists.newArrayList(specialStatus))
                    .build()));
        } catch (Exception e) {
            log.warn("查询用户订单异常, uid is {}, requestId is {}",
                    uid, ParameterThreadLocal.getRequestId(), e);
        }

        try {
            //加入当前属于星期几
            map.put("weekDay", LEUtils.getWeekOfDate(new Date()));
        } catch (Exception e) {
            log.warn("放款路由获取星期几异常,uid=" + uid, e);
        }

        return map;
    }

    /**
     * 获取用户特定状态的订单
     *
     * @param uid
     * @param statusSet
     * @return
     */
    public List<OrdersInfo> getUserStageOrder(String uid, Set<String> statusSet) {
        // 获取用户订单（TODO: 不能直接过滤订单状态？）
        List<OrdersInfo> orders = safetyRpc.getOrdersWithStatus(uid, new ArrayList<>(statusSet), false);
        if (orders.isEmpty())
            return null;
        List<OrdersInfo> stageOrders = Lists.newArrayList();
        for (OrdersInfo orderInfo : orders) {
            // 筛选特定状态的订单
            if (statusSet.contains(orderInfo.getLendStatus())) {
                stageOrders.add(orderInfo);
            }
        }

        return stageOrders;
    }

    protected void addCustomizedParams(Map<String, Object> routeFacts, String uid, String bizType, String lendSource, Boolean firstLend) {
        if (bizType != null) {
            routeFacts.put("businessType", bizType);
        }

        // 借款渠道
        routeFacts.put("lendSource", lendSource);

        // 是否解绑凤金进件借记卡
        if (isGetInputKeys(InputKeysNameConstants.UNBIND_FENGJR_HEAVY_CARD)) {
            routeFacts.put("isUnbindFENGJR_HEAVYCard",
                    lendengineFunctions.isUnbindChannelCard(uid,
                            BankEnum.FENGJR_HEAVY,
                            BankEnum.FENGJR_HEAVY.toString(), bizType));
        }

        //用户是否有可用的优惠券
        addCouponParams(uid, routeFacts, bizType);

        //是否是首借
        if (firstLend == null) {
            firstLend = lendengineFunctions.isFirstLend(uid);
        }
        routeFacts.put("firstLend", firstLend.toString());
        addAccountIrr(routeFacts, uid);
        if (isGetInputKeys(InputKeysNameConstants.ASSET_BANK_TODAY_VALIDLENDAMOUNT)) {
            routeFacts.putAll(getAssetBankTodayValidLendAmount(uid));
        }

        // 当前账户支持的assetId列表
        List<String> assetIdList = functions.getUserAvailableAssetIdList(uid, bizType == null ? null : BizTypeCode.valueOf(bizType));
        if (CollectionUtils.isNotEmpty(assetIdList)) {
            routeFacts.put("supportLightAssetIds", StringUtils.join(assetIdList, ","));
        }
        routeFacts.put("userAccTypeCode", UserAccTypeCode.HEAVY_ASSET.toString());
    }


    /**
     * @param uid
     * @return
     */
    private void addCouponParams(String uid, Map<String, Object> routeFacts, String businessType) {
        try {
            List<CouponVo> coupons = functions.getAllUserAvailableCoupons(uid);
            if (CollectionUtils.isNotEmpty(coupons)) {
                routeFacts.put("hasLendCouponTypes", getHasLendCouponTypes(coupons, businessType));
                List<CouponVo> lendCashRewardCoupons = Lists.newArrayList();
                for (CouponVo couponVo : coupons) {
                    if (StringUtils.equals(couponVo.getType(), CouponType.LEND_CASH_REWARD.name())) {
                        lendCashRewardCoupons.add(couponVo);
                    }
                }
                routeFacts.put("hasUnactivatedRewardCoupon", isSupportLend(lendCashRewardCoupons));
            } else {
                routeFacts.put("hasUnactivatedRewardCoupon", false);
                routeFacts.put("hasLendCouponTypes", LEConstants.INPUT_EMPTY);

            }
        } catch (Throwable throwable) {
            log.warn("seamless获取优惠券输入项发生错误:", throwable);
            //凤金 异常情况用户优惠券未知 认为用户有优惠券
            routeFacts.put("hasUnactivatedRewardCoupon", false);
            routeFacts.put("hasLendCouponTypes", "EX");
        }
    }

    private String getHasLendCouponTypes(List<CouponVo> couponList, String businessType) {
        Set<String> set = Sets.newHashSet();
        StringBuilder resBuild = new StringBuilder();
        businessType = LEUtils.nvl(businessType, BusinessTypeEnum.BALANCE_TRANSFER.name());

        outLoop:
        for (CouponVo coupon : couponList) {
            if (StringUtils.equals(coupon.getType(), CouponType.LEND_CASH_REWARD.name()))
                continue;
            String useConditions = coupon.getUseConditions();
            if (StringUtils.isBlank(useConditions)) {
                set.add(coupon.getType() == null ? null : coupon.getType());
                continue;
            }

            JSONArray useConditionArr = JSON.parseArray(useConditions);
            for (Object cond : useConditionArr) {
                if (resBuild.length() > 0) {
                    resBuild.append(",");
                }
                Map<String, Object> useCondition = JSON.parseObject(cond.toString());
                List<String> applyToBizTypes = (List) useCondition.get("applyToBizTypes");
                if (CollectionUtils.isEmpty(applyToBizTypes)) {
                    set.add(coupon.getType() == null ? null : coupon.getType());
                    continue outLoop;
                }
                if (applyToBizTypes.contains(businessType)) {
                    set.add(coupon.getType() == null ? null : coupon.getType());
                    continue outLoop;
                }
            }
        }

        for (String type : set) {
            if (resBuild.length() > 0) {
                resBuild.append(",");
            }
            resBuild.append(type);
        }
        String res = resBuild.toString();
        if (StringUtils.isBlank(res)) {
            res = "EMPTY";
        }
        return res;
    }


    public boolean isSupportLend(List<CouponVo> couponList) {
        if (couponList == null || couponList.isEmpty())
            return false;
        for (CouponVo coupon : couponList) {
            String useConditions = coupon.getUseConditions();
            if (StringUtils.isBlank(useConditions))
                return true;

            JSONArray useConditionArr = JSON.parseArray(useConditions);
            for (Object cond : useConditionArr) {
                Map<String, Object> useCondition = JSON.parseObject(cond.toString());
                List<String> applyToBizTypes = (List) useCondition.get("applyToBizTypes");
                if (CollectionUtils.isEmpty(applyToBizTypes))
                    return true;
                if (applyToBizTypes.contains(BizTypeCode.BALANCE_TRANSFER.name())
                        || applyToBizTypes.contains(BizTypeCode.CASH.name()))
                    return true;
            }
        }
        return false;
    }

    //设置账户年华利率
    private void addAccountIrr(Map<String, Object> map, String uid) {
        List<Account> accounts = lendengineFunctions.getActualAccounts(uid,
                Arrays.asList(BusinessTypeEnum.BALANCE_TRANSFER.name(),
                        BusinessTypeEnum.HUGE_LOAN.name(), BusinessTypeEnum.CASH.name()));
        addAccountIrr(map, accounts);
    }

    private void addAccountIrr(Map<String, Object> map, List<Account> accounts) {
        if (CollectionUtils.isEmpty(accounts)) {
            return;
        }

        for (Account account : accounts) {
            addAccountIrrParam(map, account, account.getBusinessType());
            // 兼容老版本参数
            if (account != null && BusinessTypeEnum.BALANCE_TRANSFER.name().equals(account.getBusinessType())) {
                addAccountIrrParam(map, account, null);
            }
        }
    }

    private void addAccountIrrParam(Map<String, Object> map, Account account, String businessType) {
        String irrPrefix = StringUtils.isEmpty(businessType) ? "" : businessType + "_";
        if (account != null
                && CollectionUtils.isNotEmpty(account.getFeeRateInfoList())) {
            for (FeeRate feeRate : account.getFeeRateInfoList()) {
                if (feeRate.getStage() != null) {
                    switch (feeRate.getStage()) {
                        case 3:
                            map.put(irrPrefix + "IRR3", feeRate.getAnnualFeeRate());
                            break;
                        case 6:
                            map.put(irrPrefix + "IRR6", feeRate.getAnnualFeeRate());
                            break;
                        case 12:
                            map.put(irrPrefix + "IRR12", feeRate.getAnnualFeeRate());
                            break;
                        default:
                            break;
                    }
                }
            }
        }
    }

    /**
     * 获取维纳在途输入项
     * 非常多根据所有资方assetId构建出
     *
     * @return
     */
    protected Map getWeiNaOneTheWayInputKeys() {
        try {
            //todo  返回空 adb 挂掉
            return null;
            //return metricPlusService.getWeiNaInputByAssetBankAndAssetId();
        } catch (Exception e) {
            LELogger.getInstance().logWarn(e, "获取getWeNaInputInfo数据");
            return null;
        }
    }


    /**
     * 获取自产输入项
     *
     * @param
     * @return
     */
    protected Map getSelfProducedInputInfo() {
        Map mapSelfProduce = new HashMap();
        Map weiNaInputInfoMap = getWeiNaOneTheWayInputKeys();
        Map fuseInfoMap = getWeiNaFuseKeys();
        if (MapUtils.isNotEmpty(weiNaInputInfoMap)) {
            mapSelfProduce.putAll(weiNaInputInfoMap);
        }

        if (MapUtils.isNotEmpty(fuseInfoMap)) {
            mapSelfProduce.putAll(fuseInfoMap);
        }
        return mapSelfProduce;
    }

    /**
     * by assetId获取资方熔断标识
     *
     * @return
     */
    private Map getWeiNaFuseKeys() {
        try {
            Map<String, String> fuseInfoMap = inputKeysService.getFusingKeysByAssetId();
            return Optional.ofNullable(fuseInfoMap).orElse(new HashMap<>());
        } catch (Exception e) {
            LELogger.getInstance().logWarn(e, "获取getWeiNaFuseKeys数据");
            return null;
        }
    }


    /**
     * 获取cashFeeAnnualRateInfo数据
     */
    public Map getCashFeeAnnualRateInfo(String uid) {
        String key = "r_obtaindata_r_cashFeeAnnualRateInfoOB";
        try {
            return featureQueryServiceDelegator.getFeatureValue(uid, key);
        } catch (Exception e) {
            LELogger.getInstance().logWarn(e, "获取cashFeeAnnualRateInfo数据。");
            return null;
        }
    }

    /**
     * 获取资金方的当日有效放款金额输入项
     *
     * @return
     */
    public Map getAssetBankTodayValidLendAmount(String uid) {
        String assetBanks = "SSJ";
        String key = "r_lendengine_r_assetBankTodayValidLendAmountOB_API";

        try {
            Map val = featureQueryServiceDelegator.getFeatureValue(uid, key, LEUtils.asMap("assetBanks", assetBanks));
            return val == null ? getDefaultAssetBankTodayValidLendAmount(assetBanks, 0) : val;
        } catch (Exception e) {
            LELogger.getInstance().logWarn(e, "获取assetBankTodayValidLendAmount数据。");
            return getDefaultAssetBankTodayValidLendAmount(assetBanks, 0);
        }
    }

    public LendengineFunctions getFunctions() {
        return functions;
    }

    /**
     * 是否保持原逻辑，调用接口获取输入项
     *
     * @param keyName
     * @return
     */
    private boolean isGetInputKeys(String keyName) {
        return configs.getInputKeySwitchConfig() == null || SWITCH_CLOSE.equals(configs.getInputKeySwitchConfig().get(keyName));
    }

    public final class InputItemFactsWorker implements Callable<InputItemFactsBo> {
        private final String traceId;
        private CountDownLatch latch;
        private InputItemFactTaskBo inputItemFactTaskBo;
        private String requestId;

        InputItemFactsWorker(CountDownLatch latch, InputItemFactTaskBo inputItemFactTaskBo, String requestId, String traceId) {
            this.latch = latch;
            this.inputItemFactTaskBo = inputItemFactTaskBo;
            this.requestId = requestId;
            this.traceId = traceId;
        }

        @Override
        public InputItemFactsBo call() {
            ParameterThreadLocal.setRequestId(requestId);
            HttpClientThreadLocal.setTraceId(traceId);
            InputItemFactsBo inputItemFactsBo = new InputItemFactsBo();
            try {
                String uid = inputItemFactTaskBo.getUid();
                String itemKey = inputItemFactTaskBo.getItemKey();
                Map<String, Object> itemResult = null;
                if (StringUtils.equals(itemKey, "lendInputParams")) {
                    //todo 这里做兼容逻辑 来实现adb和防腐层取数和灰度的兼容
                    //itemResult = inputItemRpc.getLendInputParams(uid);
                    itemResult = getLendInputParamsV3(inputItemFactTaskBo);
                } else if (StringUtils.equals(itemKey, "ruleParams")) {
                    if (isGetInputKeys(InputKeysNameConstants.LOAN_AUDIT_FACTS)) {
                        itemResult = riskBizCoreService.getRuleParam(uid);
                    }
                } else if (StringUtils.equals(itemKey, "bankgatewayParams")) {
                    itemResult = getBankGatewayFacts(uid);
                } else if (StringUtils.equals(itemKey, "inputItemParams")) {
                    itemResult = getInputItemFacts(uid);
                } else if (StringUtils.equals(itemKey, "lightAssetInputItemParams")) {
                    itemResult = getLightAssetInputItemFacts(uid);
                } else if (StringUtils.equals(itemKey, "cashFeeAnnualRateInfo")) {
                    itemResult = getCashFeeAnnualRateInfo(uid);   //获取cashFeeAnnualRateInfo数据
                } else if (StringUtils.equals(itemKey, "weNaInputInfo")) {
                    itemResult = getSelfProducedInputInfo();
                }
                inputItemFactsBo.setItemKey(itemKey);
                inputItemFactsBo.setResult(itemResult);
            } catch (Exception e) {
                log.warn("获取输入项失败", e);
            } finally {
                latch.countDown();
            }
            return inputItemFactsBo;
        }
    }

}
