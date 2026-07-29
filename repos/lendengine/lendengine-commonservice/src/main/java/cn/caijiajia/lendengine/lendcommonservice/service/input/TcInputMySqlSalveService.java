package cn.caijiajia.lendengine.lendcommonservice.service.input;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.util.DateUtil;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.NewCacheService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LogMonitorUtil;
import cn.caijiajia.lendengine.lendcommonservice.service.function.LcConfigFunctions;
import cn.caijiajia.lendengine.lendcommonservice.service.input.constants.SqlConstants;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.lendcommonservice.service.common.LogMonitorUtil.LOG_MONITOR_GET_TC_VALUE;

@Service
@Slf4j
public class TcInputMySqlSalveService {
    @Autowired
    private InputKeysMysqlSalveService inputKeysMysqlSalveService;
    @Autowired
    private NewCacheService newCacheService;
    @Autowired
    private LcConfigs lcConfigs;
    @Autowired
    protected DistributedLock distributedLock;

    @Autowired
    private LcConfigFunctions lcConfigFunctions;

    final List<String> accountTypeList = Lists.newArrayList("CASH", "BALANCE_TRANSFER", "HUGE_LOAN", "HB_IMPREST", "BUSINESS_LOAN");

    final List<String> assetIdSpecial = ImmutableList.of("YILLION", "SRCBANK");


    public static final String CACHE_KEY = "LENDENGINE:INPUTKEYS:TC:";
    public static final String TC_ASSET_ID_CACHE_KEY_NEW = "LENDENGINE:INPUTKEYS:TC:ASSET_ID:INFO:NEW";
    public static final String TOTAL_SUFFIX = "LendTotalAmount";
    public static final String INPUT_TOTAL_SUFFIX = "InputLendTotalAmount";
    public static final String SUCCESS_SUFFIX = "LendSuccessTotalAmount";
    public static final String INPUT_SUCCESS_SUFFIX = "inputLendSuccessTotalAmount";
    public static final String CNT_SUFFIX = "OnWayCnt";
    public static final String BANK = "BANK:";
    public static final String ASSET_ID_TOTAL = "ASSET_ID:TOTAL:";
    public static final String ASSET_ID_INFO = "ASSET_ID:INFO:";
    public static final String TOTAL_INFO = "TOTAL:INFO:";
    public static final String LAST_1H_TOTAL_SUFFIX = "Last1hLendTotalAmount";
    public static final String INPUT_LAST_1H_TOTAL_SUFFIX = "inputLast1hLendTotalAmount";
    public static final String DOCKING_TOTAL_SUFFIX = "DockingTotalAmount";
    public static final String INPUT_DOCKING_TOTAL_SUFFIX = "InputDockingTotalAmount";
    public static final String SUCCESS_RATE_SUFFIX = "SuccessRate";
    public static final String INPUT_SUCCESS_RATE_SUFFIX = "inputSuccessRate";
    public static final String _10M_SUCCESS_RATE_SUFFIX = "_10mSuccessRate";
    public static final String INPUT_10M_SUCCESS_RATE_SUFFIX = "SuccessRate10m";
    public static final String _30M_SUCCESS_RATE_SUFFIX = "_30mSuccessRate";
    public static final String INPUT_30M_SUCCESS_RATE_SUFFIX = "SuccessRate30m";
    public static final String _60M_SUCCESS_RATE_SUFFIX = "_60mSuccessRate";
    public static final String INPUT_60M_SUCCESS_RATE_SUFFIX = "SuccessRate60m";
    public static final String ALL_SUCCESS_RATE_SUFFIX = "allSuccessRate";
    public static final String ALL_BANK_SUCCESS_AMOUNT_SUFFIX = "allBankSuccessAmount";
    public static final String WENA_FUND_SCHEDULE_LIMIT = "ScheduleLimit";
    public static final String HEAVY_LEND_INFO = "HEAVY_LEND:INFO:";


    /**
     * 获取资金包放款信息
     *
     * @return  资金包放款信息
     */
    public Map<String, Object> getTcInputUseSqlSalveByAssetId() {
        String cacheKey = CACHE_KEY.concat(DateUtil.convert2Str(new Date()));
        String v;
        if (StringUtils.isEmpty(v = newCacheService.get(cacheKey))) {
            return getTcValueWithLock(cacheKey, Boolean.TRUE, () -> {
                Map<String, Object> facts = new HashMap<>(512);
                setAllDefaultValueToFactsMap(facts);
                List<TcInputMySqlSalveInfo> tcInputMySqlSalveInfos = inputKeysMysqlSalveService.queryInputFormMysqlSave(SqlConstants.TC_SQL2, null, TcInputMySqlSalveInfo.class);
                if (CollectionUtils.isNotEmpty(tcInputMySqlSalveInfos)) {
                    Map<String, Integer> mapAssetSuccess = new HashMap<>(128);
                    Map<String, Integer> mapAssetTotal = new HashMap<>(128);
                    Map<String, Integer> mapBankSuccess = Maps.newHashMapWithExpectedSize(128);
                    Map<String, Integer> mapBankTotal = Maps.newHashMapWithExpectedSize(128);
                    Map<String, Integer> mapAssetOnWayCnt = Maps.newHashMapWithExpectedSize(128);
                    Map<String, Integer> mapBankOnWayCnt = Maps.newHashMapWithExpectedSize(128);
                    Map<String, Integer> mapBizTypeAssetIdSuccess = Maps.newHashMapWithExpectedSize(128);
                    Map<String, Integer> mapBizTypeAssetIdTotal = Maps.newHashMapWithExpectedSize(128);
                    Map<String, Integer> mapBizTypeAssetIdCnt = Maps.newHashMapWithExpectedSize(128);
                    Map<String, Integer> mapDockingTotalMap = Maps.newHashMapWithExpectedSize(128);

                    for (TcInputMySqlSalveInfo info : tcInputMySqlSalveInfos) {
                        mapAssetSuccess.merge(assetIdConcat(info.getAssetId(), SUCCESS_SUFFIX), Integer.parseInt(info.getSuccessAmount()), Integer::sum);
                        mapAssetTotal.merge(assetIdConcat(info.getAssetId(), TOTAL_SUFFIX), Integer.parseInt(info.getTotalAmount()), Integer::sum);
                        mapBankSuccess.merge(concat(info.getBank(), SUCCESS_SUFFIX), Integer.parseInt(info.getSuccessAmount()), Integer::sum);
                        mapBankTotal.merge(concat(info.getBank(), TOTAL_SUFFIX), Integer.parseInt(info.getTotalAmount()), Integer::sum);
                        mapAssetOnWayCnt.merge(assetIdConcat(info.getAssetId(), CNT_SUFFIX), Integer.parseInt(info.getLendOnWayCnt()), Integer::sum);
                        mapBankOnWayCnt.merge(concat(info.getBank(), CNT_SUFFIX), Integer.parseInt(info.getLendOnWayCnt()), Integer::sum);
                        mapDockingTotalMap.merge(assetIdConcat(info.getAssetId(), DOCKING_TOTAL_SUFFIX), Integer.parseInt(info.getDockingTotalAmount()), Integer::sum);
                        if (accountTypeList.contains(info.getAccountType())) {
                            mapBizTypeAssetIdTotal.merge(concat(info.getAssetId(), transBizTypeShort(info.getAccountType()), TOTAL_SUFFIX), Integer.parseInt(info.getTotalAmount()), Integer::sum);
                            mapBizTypeAssetIdSuccess.merge(concat(info.getAssetId(), transBizTypeShort(info.getAccountType()), SUCCESS_SUFFIX), Integer.parseInt(info.getSuccessAmount()), Integer::sum);
                            mapBizTypeAssetIdCnt.merge(concat(info.getAssetId(), transBizTypeShort(info.getAccountType()), CNT_SUFFIX), Integer.parseInt(info.getLendOnWayCnt()), Integer::sum);
                        }
                    }
                    addFactsMap(facts, mapAssetSuccess, mapAssetTotal, mapBankSuccess, mapBankTotal, mapAssetOnWayCnt, mapBankOnWayCnt, mapBizTypeAssetIdTotal, mapBizTypeAssetIdSuccess, mapBizTypeAssetIdCnt, mapDockingTotalMap);
                }
                newCacheService.set(cacheKey, JSON.toJSONString(facts), 60, TimeUnit.SECONDS);
                return facts;
            });

        }
        return JSON.parseObject(v, Map.class);
    }

    /**
     * 资金包id拼接
     *
     * @param assetId 资金包id
     * @param suffix  拼接后缀
     * @return  拼接结果
     */
    public String assetIdConcat(String assetId, String suffix) {
        if (assetIdSpecial.contains(assetId)) {
            return concat(assetId, "_", suffix);
        }
        return concat(assetId, suffix);
    }

    /**
     * 初始化维纳资方当天排期金额
     *
     * @return  维纳资方当天排期金额
     */
    private Map<String, Integer> initWeiNaFundData() {
        Map<String, String> tcWeNaAssetMap = lcConfigFunctions.getWeNaScheduleFundsLimitWithLogMonitor();
        return tcWeNaAssetMap.entrySet().stream()
                .map(Map.Entry::getKey)
                .collect(Collectors.toMap(Function.identity(), k -> 0, (v1, v2) -> v2));
    }

    /**
     * getTcAssetInfoValue 可以被此方法替换
     * 预计替换和下限次方法
     *
     * @param fetchCache        是否从缓存中获取
     * @return  By资金包头寸总和信息
     */
    public Map<String, Integer> getTcAssetTotalValue(boolean fetchCache) {

        String cacheKey = CACHE_KEY.concat(ASSET_ID_TOTAL).concat(DateUtil.convert2Str(new Date()));
        String v = fetchCache ? newCacheService.get(cacheKey) : null;

        if (StringUtils.isEmpty(v)) {
            // 初始化维纳资方当天放款总额
            return getTcValueWithLock(cacheKey, fetchCache, () -> {
                Map<String, Integer> mapBankTotal = initWeiNaFundData();
                Map<String, Integer> facts = new HashMap<>(512);
                List<TcInputMySqlSalveInfo> tcInputMySqlSalveInfos = inputKeysMysqlSalveService.queryInputFormMysqlSave(SqlConstants.TC_SQL3, null, TcInputMySqlSalveInfo.class);
                if (CollectionUtils.isNotEmpty(tcInputMySqlSalveInfos)) {
                    Map<String, Integer> map1thTotalMap = Maps.newHashMapWithExpectedSize(128);
                    Map<String, Integer> mapDockingTotalMap = Maps.newHashMapWithExpectedSize(128);
                    Map<String, Integer> mapSuccessTotalMap = new HashMap<>(128);
                    for (TcInputMySqlSalveInfo info : tcInputMySqlSalveInfos) {
                        mapBankTotal.merge(info.getAssetId(), Integer.parseInt(info.getTotalAmount()), Integer::sum);
                        map1thTotalMap.merge(assetIdConcat(info.getAssetId(), LAST_1H_TOTAL_SUFFIX), Integer.parseInt(info.getLast1hLendTotalAmount()), Integer::sum);
                        mapDockingTotalMap.merge(assetIdConcat(info.getAssetId(), DOCKING_TOTAL_SUFFIX), Integer.parseInt(info.getDockingTotalAmount()), Integer::sum);
                        mapBankTotal.merge(assetIdConcat(info.getAssetId(), TOTAL_SUFFIX), Integer.parseInt(info.getTotalAmount()), Integer::sum);
                        mapSuccessTotalMap.merge(assetIdConcat(info.getAssetId(), SUCCESS_SUFFIX), Integer.parseInt(info.getSuccessAmount()), Integer::sum);
                    }
                    facts.putAll(mapBankTotal);
                    facts.putAll(map1thTotalMap);
                    facts.putAll(mapDockingTotalMap);
                    facts.putAll(mapSuccessTotalMap);
                }
                newCacheService.set(cacheKey, JSON.toJSONString(facts), 60, TimeUnit.SECONDS);
                return facts;
            });

        }
        return JSON.<Map<String, Integer>>parseObject(v, Map.class);
    }

    /**
     * 获取资金方放款头寸信息
     *
     * @param fetchCache  是否从缓存中获取
     * @return  资金方放款头寸信息
     */
    public Map<String, Map<String, String>> getTcAssetInfoValue(boolean fetchCache) {
        String cacheKey = CACHE_KEY.concat(ASSET_ID_INFO).concat(DateUtil.convert2Str(new Date()));
        String v = fetchCache ? newCacheService.get(cacheKey) : null;
        if (StringUtils.isEmpty(v)) {
            return getTcValueWithLock(cacheKey, fetchCache, () -> {
                Map<String, Map<String, String>> facts = new HashMap<>(16);
                List<TcInputMySqlSalveInfo> tcInputMySqlSalveInfos = inputKeysMysqlSalveService.queryInputFormMysqlSave(SqlConstants.TC_SQL_5, null, TcInputMySqlSalveInfo.class);
                if (CollectionUtils.isNotEmpty(tcInputMySqlSalveInfos)) {
                    Map<String, String> mapBankTotal = new HashMap<>(128);
                    Map<String, String> map1thTotalMap = new HashMap<>(128);
                    Map<String, String> mapDockingTotalMap = Maps.newHashMapWithExpectedSize(128);
                    Map<String, String> mapSuccessRateMap = Maps.newHashMapWithExpectedSize(128);


                    Map<String, String> mapBankTotalInput = Maps.newHashMapWithExpectedSize(128);
                    Map<String, String> map1thTotalMapInput = Maps.newHashMapWithExpectedSize(128);
                    Map<String, String> mapDockingTotalMapInput = Maps.newHashMapWithExpectedSize(128);
                    Map<String, String> mapSuccessRateMapInput = Maps.newHashMapWithExpectedSize(128);
                    Map<String, String> mapSuccessAmountInput = Maps.newHashMapWithExpectedSize(128);


                    for (TcInputMySqlSalveInfo info : tcInputMySqlSalveInfos) {
                        mapBankTotal.put(info.getAssetId(), info.getTotalAmount());
                        map1thTotalMap.put(info.getAssetId(), info.getLast1hLendTotalAmount());
                        mapDockingTotalMap.put(info.getAssetId(), info.getDockingTotalAmount());
                        mapSuccessRateMap.put(info.getAssetId(), info.getSuccessRate());

                        mapBankTotalInput.put(assetIdConcat(info.getAssetId(), TOTAL_SUFFIX), info.getTotalAmount());
                        map1thTotalMapInput.put(assetIdConcat(info.getAssetId(), LAST_1H_TOTAL_SUFFIX), info.getLast1hLendTotalAmount());
                        mapDockingTotalMapInput.put(assetIdConcat(info.getAssetId(), DOCKING_TOTAL_SUFFIX), info.getDockingTotalAmount());
                        mapSuccessRateMapInput.put(assetIdConcat(info.getAssetId(), SUCCESS_RATE_SUFFIX), info.getSuccessRate());
                        mapSuccessAmountInput.put(assetIdConcat(info.getAssetId(), SUCCESS_SUFFIX), info.getSuccessAmount());

                    }
                    //assetIdKeyMap
                    facts.put(TOTAL_SUFFIX, mapBankTotal);
                    facts.put(LAST_1H_TOTAL_SUFFIX, map1thTotalMap);
                    facts.put(DOCKING_TOTAL_SUFFIX, mapDockingTotalMap);
                    facts.put(SUCCESS_RATE_SUFFIX, mapSuccessRateMap);
                    //inputKeyMap
                    facts.put(INPUT_TOTAL_SUFFIX, mapBankTotalInput);
                    facts.put(INPUT_LAST_1H_TOTAL_SUFFIX, map1thTotalMapInput);
                    facts.put(INPUT_DOCKING_TOTAL_SUFFIX, mapDockingTotalMapInput);
                    facts.put(INPUT_SUCCESS_RATE_SUFFIX, mapSuccessRateMapInput);
                    facts.put(INPUT_SUCCESS_SUFFIX, mapSuccessAmountInput);

                }
                newCacheService.set(cacheKey, JSON.toJSONString(facts), 60, TimeUnit.SECONDS);
                return facts;
            });

        }
        return JSON.<Map<String, Map<String, String>>>parseObject(v, Map.class);
    }

    /**
     * 根据获取获取头寸数据
     * @return
     */
    public Map<String, Map<String, String>> getTcAssetInfoValueByCache() {
        String v = newCacheService.get(TC_ASSET_ID_CACHE_KEY_NEW);
        if (v == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("头寸获取为空，请检查job是否正常", null));
            return Maps.newHashMap();
        }
        return JSON.<Map<String, Map<String, String>>>parseObject(v, Map.class);
    }


    public Map<String, String> getTcInfoNotByBank(boolean flag) {
        String cacheKey = CACHE_KEY.concat(TOTAL_INFO).concat(DateUtil.convert2Str(new Date()));
        String v = flag ? newCacheService.get(cacheKey) : null;
        if (StringUtils.isEmpty(v)) {
            return getTcValueWithLock(cacheKey, flag, () -> {
                Map<String, String> facts = new HashMap<>(16);
                List<TcInputMySqlSalveInfo> tcInputMySqlSalveInfos = inputKeysMysqlSalveService.queryInputFormMysqlSave(SqlConstants.SQL_TOTAL_1, null, TcInputMySqlSalveInfo.class);
                if (CollectionUtils.isNotEmpty(tcInputMySqlSalveInfos)) {
                    for (TcInputMySqlSalveInfo info : tcInputMySqlSalveInfos) {
                        facts.put(_10M_SUCCESS_RATE_SUFFIX, info.get_10mSuccessRate());
                        facts.put(INPUT_10M_SUCCESS_RATE_SUFFIX, info.get_10mSuccessRate());
                        facts.put(_30M_SUCCESS_RATE_SUFFIX, info.get_30mSuccessRate());
                        facts.put(INPUT_30M_SUCCESS_RATE_SUFFIX, info.get_30mSuccessRate());
                        facts.put(_60M_SUCCESS_RATE_SUFFIX, info.get_60mSuccessRate());
                        facts.put(INPUT_60M_SUCCESS_RATE_SUFFIX, info.get_60mSuccessRate());
                        facts.put(ALL_SUCCESS_RATE_SUFFIX, info.get_60mSuccessRate());
                        facts.put(ALL_BANK_SUCCESS_AMOUNT_SUFFIX, info.getAllBankSuccessAmount());
                    }
                }
                newCacheService.set(cacheKey, JSON.toJSONString(facts), 60, TimeUnit.SECONDS);
                return facts;
            });
        }
        return JSON.<Map<String, String>>parseObject(v, Map.class);
    }

    /**
     * 获取重资产借款信息
     * @param flag  是否使用缓存
     * @return push_amount_today 当天推资金额
     * lend_amount_today 当天放款金额
     * lend_orders_today 当天放款订单数
     * push_amount_30m 最近30分钟推资金额
     * push_orders_30m 最近30分钟推资订单数
     * success_rate_30m 最近30分钟放款成功率
     */
    public Map<String, Object> getHeavyLendInfo(boolean flag) {
        String cacheKey = CACHE_KEY.concat(HEAVY_LEND_INFO).concat(DateUtil.convert2Str(new Date()));
        String v = flag ? newCacheService.get(cacheKey) : null;
        if (StringUtils.isEmpty(v)) {
            return getTcValueWithLock(cacheKey, flag, () -> {
                Map<String, Object> map = inputKeysMysqlSalveService.queryInputFormMysqlSave(SqlConstants.SQL_HEAVY_LEND_INFO, null);
                newCacheService.set(cacheKey, JSON.toJSONString(map), 60, TimeUnit.SECONDS);
                return map;
            });
        }
        return JSON.<Map<String, Object>>parseObject(v, Map.class);
    }


    @SafeVarargs
    private final <T> void addFactsMap(Map<String, Object> facts, Map<String, T>... maps) {
        for (Map<String, T> map : maps) {
            facts.putAll(map);
        }
    }

    private String transBizTypeShort(String accountType) {
        return PayBusinessTypeEnum.valueOf(accountType).getPrefix();
    }


    public String concat(String... str) {
        StringBuilder sb = new StringBuilder();
        for (String s : str) {
            sb.append(s);
        }
        return sb.toString();
    }


    private void setAllDefaultValueToFactsMap(Map<String, Object> facts) {
        lcConfigs.getFundsPartnerConfig().forEach((bankAsset, fundsPartner) -> {
                    facts.put(assetIdConcat(fundsPartner.getAssetId(), TOTAL_SUFFIX), 0);
                    facts.put(fundsPartner.getBankCode().concat(TOTAL_SUFFIX), 0);
                    facts.put(assetIdConcat(fundsPartner.getAssetId(), SUCCESS_SUFFIX), 0);
                    facts.put(fundsPartner.getBankCode().concat(SUCCESS_SUFFIX), 0);
                    facts.put(fundsPartner.getBankCode().concat(CNT_SUFFIX), 0);
                    facts.put(assetIdConcat(fundsPartner.getAssetId(), CNT_SUFFIX), 0);
                    facts.put(assetIdConcat(fundsPartner.getAssetId(), LAST_1H_TOTAL_SUFFIX), 0);
                    accountTypeList.forEach(s -> {
                        facts.put(fundsPartner.getAssetId().concat(transBizTypeShort(s).concat(TOTAL_SUFFIX)), "0");
                        facts.put(fundsPartner.getAssetId().concat(transBizTypeShort(s).concat(SUCCESS_SUFFIX)), "0");
                        facts.put(fundsPartner.getAssetId().concat(transBizTypeShort(s).concat(CNT_SUFFIX)), "0");
                    });
                }
        );
    }


    @Data
    static class TcInputMySqlSalveInfo {
        private String bank;
        private String assetId;
        private String accountType;
        private String totalAmount = "0";
        private String successAmount = "0";
        private String lendOnWayCnt = "0";
        private String last1hLendTotalAmount = "0";
        private String dockingTotalAmount = "0";
        private String successRate = "0.00";
        private String _10mSuccessRate = "0.00";
        private String _30mSuccessRate = "0.00";
        private String _60mSuccessRate = "0.00";
        private String allSuccessRate = "0.00";
        private String allBankSuccessAmount = "0.00";
    }

    /**
     * 加锁逻辑
     *
     * @param lockKey
     * @param flag     false定时任务逻辑，用于刷新缓存，直接走sql
     * @param supplier
     * @return
     */
    private Map getTcValueWithLock(String lockKey, boolean flag, Supplier<Map> supplier) {
        boolean lockSuccess;
        try {
            if (!flag) {
                if (!EnvUtil.isProd()) {
                    LELog.warn(log, null, () -> "头寸分布式锁开关关闭");
                }
                return supplier.get();
            }
            lockSuccess = distributedLock.tryLock(lockKey);
            if (lockSuccess) {
                String v = newCacheService.get(lockKey);
                if (StringUtils.isEmpty(v)) {
                    return supplier.get();
                }
                return JSON.parseObject(v, Map.class);
            }
            LELog.warn(log, null, () -> LogPayLoad.of("头寸输入项分布式锁获取失败", lockKey));
            LogMonitorUtil.log(LOG_MONITOR_GET_TC_VALUE, () -> {
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("lockKey", lockKey);
                jsonMap.put("times", 1);
                return jsonMap;
            });
            throw new CjjClientException(ErrorRspCode.GET_TC_VALUE_ERROR.getCode(), ErrorRspCode.GET_TC_VALUE_ERROR.getMsg());
        } catch (Exception e) {
            if (e instanceof CjjClientException) {
                throw e;
            }
            LELog.warn(log, e, () -> "头寸输入项获取异常");
            throw new CjjClientException(ErrorRspCode.GET_TC_VALUE_ERROR.getCode(), ErrorRspCode.GET_TC_VALUE_ERROR.getMsg());
        } finally {
            distributedLock.unlock(lockKey);
        }

    }

}
