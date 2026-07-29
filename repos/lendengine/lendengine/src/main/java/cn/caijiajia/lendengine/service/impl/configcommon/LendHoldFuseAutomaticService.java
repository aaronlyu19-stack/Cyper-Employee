package cn.caijiajia.lendengine.service.impl.configcommon;

import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendHoldTypeEnum;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.middleware.metric.dto.MetricQueryDto;
import cn.caijiajia.lendengine.lendapply.service.middleware.metric.service.MetricQueryService;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionGeneralPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.constants.BizDecisionGeneralEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyResp;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.constants.BizDecisionHoldFuseAutomicElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.dto.BizDecisionHoldFuseAutomaticParamReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.dto.BizDecisionHoldFuseAutomaticParamResp;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.resolver.output.BizDecisionHoldFuseAutomaticOutputBankInfoRespResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.resolver.output.BizDecisionHoldFuseAutomaticOutputFlagResolver;
import cn.caijiajia.lendengine.lendcommonservice.bo.StrategyBankInfoBo;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LogMonitorUtil;
import cn.caijiajia.lendengine.lendcommonservice.service.configcommon.ILendConfigCommonService;
import cn.caijiajia.lendengine.lendcommonservice.service.configcommon.constants.HoldActionTypeEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoadInvoke;
import cn.caijiajia.lendengine.util.IDUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author handian
 * @Date 2022/8/15 18:30
 * @Description:
 */
@Service
@Slf4j
public class LendHoldFuseAutomaticService {

    public final static String SUCCESS = "放款成功";
    public final static String PROCESSING = "放款中";
    //指标前缀
    public final static String M10_ = "10_";
    public final static String M30_ = "30_";
    public final static String DAY_ = "day_";
    public final static List<String> M = Lists.newArrayList(M10_, M30_, DAY_);
    //指标后缀
    //cnt作为基础
    public final static String COUNT = "cnt";
    public final static String RATE = "rate";
    public final static String AMOUNT = "amt";
    public final static String ORDER_CNT = "order_cnt";
    //便于拉平
    public final static String UID_CNT = "uid_cntt";
    //标签
    public final static String BANK = "asset_bank";
    public final static String ASSET_ID = "asset_product_id";
    public final static String DESC = "status_desc";
    private final static String BASE_TRD_LE = "trd_le_";
    //指标1
    public static final String TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_PRE_BASE = BASE_TRD_LE + "byBank_failed_status_minute_";
    public static final String TRD_LE_BY_BANK_FAILED_STATUS_MINUTE10_PRE = TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_PRE_BASE + M10_;
    public static final String TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_COUNT10 = TRD_LE_BY_BANK_FAILED_STATUS_MINUTE10_PRE + COUNT;
    public static final String TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_RATE10 = TRD_LE_BY_BANK_FAILED_STATUS_MINUTE10_PRE + RATE;
    public static final String TRD_LE_BY_BANK_FAILED_STATUS_MINUTE30_PRE = TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_PRE_BASE + M30_;
    public static final String TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_COUNT30 = TRD_LE_BY_BANK_FAILED_STATUS_MINUTE30_PRE + COUNT;
    public static final String TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_RATE30 = TRD_LE_BY_BANK_FAILED_STATUS_MINUTE30_PRE + RATE;
    //指标2
    public static final String TRD_LE_BY_BANK_ALL_STATUS_MINUTE_PRE_BASE = BASE_TRD_LE + "byBank_all_status_minute_";
    public static final String TRD_LE_BY_BANK_ALL_STATUS_MINUTE10_PRE = TRD_LE_BY_BANK_ALL_STATUS_MINUTE_PRE_BASE + M10_;
    public static final String TRD_LE_BY_BANK_ALL_STATUS_MINUTE_COUNT10 = TRD_LE_BY_BANK_ALL_STATUS_MINUTE10_PRE + COUNT;
    public static final String TRD_LE_BY_BANK_ALL_STATUS_MINUTE_AMOUNT10 = TRD_LE_BY_BANK_ALL_STATUS_MINUTE10_PRE + AMOUNT;
    public static final String TRD_LE_BY_BANK_ALL_STATUS_MINUTE_RATE10 = TRD_LE_BY_BANK_ALL_STATUS_MINUTE10_PRE + RATE;
    public static final String TRD_LE_BY_BANK_ALL_STATUS_MINUTE30_PRE = TRD_LE_BY_BANK_ALL_STATUS_MINUTE_PRE_BASE + M30_;
    public static final String TRD_LE_BY_BANK_ALL_STATUS_MINUTE_COUNT30 = TRD_LE_BY_BANK_ALL_STATUS_MINUTE30_PRE + COUNT;
    public static final String TRD_LE_BY_BANK_ALL_STATUS_MINUTE_AMOUNT30 = TRD_LE_BY_BANK_ALL_STATUS_MINUTE30_PRE + AMOUNT;
    public static final String TRD_LE_BY_BANK_ALL_STATUS_MINUTE_RATE30 = TRD_LE_BY_BANK_ALL_STATUS_MINUTE30_PRE + RATE;
    //指标3
    public static final String TRD_LE_APPLY_FAILED_MINUTE_PRE_BASE = BASE_TRD_LE + "apply_failed_status_minute_";
    public static final String TRD_LE_APPLY_FAILED_MINUTE_PRE_10 = TRD_LE_APPLY_FAILED_MINUTE_PRE_BASE + M10_;
    public static final String TRD_LE_APPLY_FAILED_MINUTE_COUNT10 = TRD_LE_APPLY_FAILED_MINUTE_PRE_10 + COUNT;
    public static final String TRD_LE_APPLY_FAILED_MINUTE_RATE10 = TRD_LE_APPLY_FAILED_MINUTE_PRE_10 + RATE;
    public static final String TRD_LE_APPLY_FAILED_MINUTE_PRE_30 = TRD_LE_APPLY_FAILED_MINUTE_PRE_BASE + M30_;
    public static final String TRD_LE_APPLY_FAILED_MINUTE_COUNT30 = TRD_LE_APPLY_FAILED_MINUTE_PRE_30 + COUNT;
    public static final String TRD_LE_APPLY_FAILED_MINUTE_RATE30 = TRD_LE_APPLY_FAILED_MINUTE_PRE_30 + RATE;
    //指标4
    public static final String TRD_LE_APPLY_ALL_MINUTE_PRE_BASE = BASE_TRD_LE + "apply_all_status_minute_";
    public static final String TRD_LE_APPLY_ALL_MINUTE_PRE_10 = TRD_LE_APPLY_ALL_MINUTE_PRE_BASE + M10_;
    public static final String TRD_LE_APPLY_ALL_MINUTE_COUNT10 = TRD_LE_APPLY_ALL_MINUTE_PRE_10 + COUNT;
    public static final String TRD_LE_APPLY_ALL_MINUTE_AMOUNT10 = TRD_LE_APPLY_ALL_MINUTE_PRE_10 + AMOUNT;
    public static final String TRD_LE_APPLY_ALL_MINUTE_RATE10 = TRD_LE_APPLY_ALL_MINUTE_PRE_10 + RATE;
    public static final String TRD_LE_APPLY_ALL_MINUTE_PRE_30 = TRD_LE_APPLY_ALL_MINUTE_PRE_BASE + M30_;
    public static final String TRD_LE_APPLY_ALL_MINUTE_COUNT30 = TRD_LE_APPLY_ALL_MINUTE_PRE_30 + COUNT;
    public static final String TRD_LE_APPLY_ALL_MINUTE_AMOUNT30 = TRD_LE_APPLY_ALL_MINUTE_PRE_30 + AMOUNT;
    public static final String TRD_LE_APPLY_ALL_MINUTE_RATE30 = TRD_LE_APPLY_ALL_MINUTE_PRE_30 + RATE;
    //指标5
    public static final String TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_BASE = BASE_TRD_LE + "apply_dcp_failed_status_minute_";
    public static final String TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_10 = TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_BASE + M10_;
    public static final String TRD_LE_APPLY_DCP_FAILED_MINUTE_COUNT10 = TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_10 + COUNT;
    public static final String TRD_LE_APPLY_DCP_FAILED_MINUTE_RATE10 = TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_10 + RATE;
    public static final String TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_30 = TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_BASE + M30_;
    public static final String TRD_LE_APPLY_DCP_FAILED_MINUTE_COUNT30 = TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_30 + COUNT;
    public static final String TRD_LE_APPLY_DCP_FAILED_MINUTE_RATE30 = TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_30 + RATE;
    //指标6
    public static final String TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_BASE = BASE_TRD_LE + "apply_dcp_all_status_minute_";
    public static final String TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_10 = TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_BASE + M10_;
    public static final String TRD_LE_APPLY_DCP_ALL_MINUTE_COUNT10 = TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_10 + COUNT;
    public static final String TRD_LE_APPLY_DCP_ALL_MINUTE_AMOUNT10 = TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_10 + AMOUNT;
    public static final String TRD_LE_APPLY_DCP_ALL_MINUTE_RATE10 = TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_10 + RATE;
    public static final String TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_30 = TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_BASE + M30_;
    public static final String TRD_LE_APPLY_DCP_ALL_MINUTE_COUNT30 = TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_30 + COUNT;
    public static final String TRD_LE_APPLY_DCP_ALL_MINUTE_AMOUNT30 = TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_30 + AMOUNT;
    public static final String TRD_LE_APPLY_DCP_ALL_MINUTE_RATE30 = TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_30 + RATE;
    //指标7
    public static final String TRD_LE_APPLY_CYCLE_NO_BANK_PRE_BASE = BASE_TRD_LE + "apply_cycle_no_bank_minute_";
    public static final String TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_PRE10 = TRD_LE_APPLY_CYCLE_NO_BANK_PRE_BASE + M10_;
    public static final String TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_ORDER_COUNT10 = TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_PRE10 + ORDER_CNT;
    public static final String TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_UID_COUNT10 = TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_PRE10 + UID_CNT;
    public static final String TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_PRE30 = TRD_LE_APPLY_CYCLE_NO_BANK_PRE_BASE + M30_;
    public static final String TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_ORDER_COUNT30 = TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_PRE30 + ORDER_CNT;
    public static final String TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_UID_COUNT30 = TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_PRE30 + UID_CNT;
    //指标8
    public static final String TRD_LE_ROUTE_NO_BANK_PRE_BASE = BASE_TRD_LE + "heavy_route_no_bank_minute_";
    public static final String TRD_LE_ROUTE_NO_BANK_PRE10 = TRD_LE_ROUTE_NO_BANK_PRE_BASE + M10_;
    public static final String TRD_LE_ROUTE_NO_BANK_COUNT10 = TRD_LE_ROUTE_NO_BANK_PRE10 + COUNT;
    public static final String TRD_LE_ROUTE_NO_BANK_PRE30 = TRD_LE_ROUTE_NO_BANK_PRE_BASE + M30_;
    public static final String TRD_LE_ROUTE_NO_BANK_COUNT30 = TRD_LE_ROUTE_NO_BANK_PRE30 + COUNT;
    public static final String TRD_LE_APPLY_HOLD_BASE = BASE_TRD_LE + "apply_hold_minute_";
    public static final String TRD_LE_APPLY_HOLD_DAT_PRE = TRD_LE_APPLY_HOLD_BASE + DAY_;
    public static final String TRD_LE_APPLY_HOLD_DAT_COUNT_DAY = TRD_LE_APPLY_HOLD_DAT_PRE + COUNT;
    public static final String TRD_LE_APPLY_HOLD_DAT_AMOUNT_DAY = TRD_LE_APPLY_HOLD_DAT_PRE + AMOUNT;
    /**
     * 所有指标
     */
    public static List<String> METRIC_NAME_LIST = Lists.newArrayList(
            TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_COUNT10,
            TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_RATE10,
            TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_COUNT30,
            TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_RATE30,

            TRD_LE_BY_BANK_ALL_STATUS_MINUTE_COUNT10,
            TRD_LE_BY_BANK_ALL_STATUS_MINUTE_AMOUNT10,
            TRD_LE_BY_BANK_ALL_STATUS_MINUTE_RATE10,
            TRD_LE_BY_BANK_ALL_STATUS_MINUTE_COUNT30,
            TRD_LE_BY_BANK_ALL_STATUS_MINUTE_AMOUNT30,
            TRD_LE_BY_BANK_ALL_STATUS_MINUTE_RATE30,

            TRD_LE_APPLY_FAILED_MINUTE_COUNT10,
            TRD_LE_APPLY_FAILED_MINUTE_RATE10,
            TRD_LE_APPLY_FAILED_MINUTE_COUNT30,
            TRD_LE_APPLY_FAILED_MINUTE_RATE30,

            TRD_LE_APPLY_ALL_MINUTE_COUNT10,
            TRD_LE_APPLY_ALL_MINUTE_RATE10,
            TRD_LE_APPLY_ALL_MINUTE_AMOUNT10,
            TRD_LE_APPLY_ALL_MINUTE_COUNT30,
            TRD_LE_APPLY_ALL_MINUTE_RATE30,
            TRD_LE_APPLY_ALL_MINUTE_AMOUNT30,

            TRD_LE_APPLY_DCP_FAILED_MINUTE_COUNT10,
            TRD_LE_APPLY_DCP_FAILED_MINUTE_RATE10,
            TRD_LE_APPLY_DCP_FAILED_MINUTE_COUNT30,
            TRD_LE_APPLY_DCP_FAILED_MINUTE_RATE30,

            TRD_LE_APPLY_DCP_ALL_MINUTE_COUNT10,
            TRD_LE_APPLY_DCP_ALL_MINUTE_RATE10,
            TRD_LE_APPLY_DCP_ALL_MINUTE_AMOUNT10,
            TRD_LE_APPLY_DCP_ALL_MINUTE_COUNT30,
            TRD_LE_APPLY_DCP_ALL_MINUTE_RATE30,
            TRD_LE_APPLY_DCP_ALL_MINUTE_AMOUNT30,

            TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_ORDER_COUNT10,
            TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_UID_COUNT10,
            TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_ORDER_COUNT30,
            TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_UID_COUNT30,

            TRD_LE_ROUTE_NO_BANK_COUNT10,
            TRD_LE_ROUTE_NO_BANK_COUNT30,

            TRD_LE_APPLY_HOLD_DAT_COUNT_DAY,
            TRD_LE_APPLY_HOLD_DAT_AMOUNT_DAY

    );
    /**
     * key 输入项的key
     * value:指标前缀
     */
    public static Map<String, String> PRE_KEY_MAP = Maps.newLinkedHashMap();

    static {
        PRE_KEY_MAP.put("failedStatus10MinuteList", TRD_LE_BY_BANK_FAILED_STATUS_MINUTE10_PRE);
        PRE_KEY_MAP.put("failedStatus30MinuteList", TRD_LE_BY_BANK_FAILED_STATUS_MINUTE30_PRE);
        PRE_KEY_MAP.put("allStatus10MinuteList", TRD_LE_BY_BANK_ALL_STATUS_MINUTE10_PRE);
        PRE_KEY_MAP.put("allStatus30MinuteList", TRD_LE_BY_BANK_ALL_STATUS_MINUTE30_PRE);
        PRE_KEY_MAP.put("applyFailedStatus10MinuteList", TRD_LE_APPLY_FAILED_MINUTE_PRE_10);
        PRE_KEY_MAP.put("applyFailedStatus30MinuteList", TRD_LE_APPLY_FAILED_MINUTE_PRE_30);
        PRE_KEY_MAP.put("applystatus10MinuteList", TRD_LE_APPLY_ALL_MINUTE_PRE_10);
        PRE_KEY_MAP.put("applystatus30MinuteList", TRD_LE_APPLY_ALL_MINUTE_PRE_30);
        PRE_KEY_MAP.put("dcpApplyFailedStatus10MinuteList", TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_10);
        PRE_KEY_MAP.put("dcpApplyFailedStatus30MinuteList", TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_30);
        PRE_KEY_MAP.put("dcpApplystatus10MinuteList", TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_10);
        PRE_KEY_MAP.put("dcpApplystatus30MinuteList", TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_30);
        PRE_KEY_MAP.put("applyRouteCycleNoBankMinute10List", TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_PRE10);
        PRE_KEY_MAP.put("applyRouteCycleNoBankMinute30List", TRD_LE_APPLY_CYCLE_NO_BANK_MINUTE_PRE30);
        PRE_KEY_MAP.put("routeNoBankMinute10List", TRD_LE_ROUTE_NO_BANK_PRE10);
        PRE_KEY_MAP.put("routeNoBankMinute30List", TRD_LE_ROUTE_NO_BANK_PRE30);
        PRE_KEY_MAP.put("applyHoldDayList", TRD_LE_APPLY_HOLD_DAT_PRE);
    }

    @Autowired
    public MetricQueryService metricQueryService;
    @Autowired
    private BizDecisionGeneralPerformer bizDecisionGeneralPerformer;
    @Autowired
    private BizDecisionHoldFuseAutomaticOutputBankInfoRespResolver bizDecisionHoldFuseAutomaticOutputBankInfoRespResolver;

//
    @Autowired
    private BizDecisionHoldFuseAutomaticOutputFlagResolver bizDecisionHoldFuseAutomaticOutputFlagResolver;
    @Autowired
    private Configs configs;
    @Autowired
    private ILendConfigCommonService lendConfigCommonService;

    private Map<String, Object> buildInputFacts() {
        Map<String, Object> map = Maps.newLinkedHashMap();
        List<MetricQueryDto> metricQueryDtos = metricQueryService.queryMetricRecords(METRIC_NAME_LIST);
        List<MetricInfoBo> metricInfoBos = getMetricInfoBo(metricQueryDtos);
        LELog.info(log, () -> LogPayLoad.of("指标数据为", metricInfoBos));
        PRE_KEY_MAP.forEach((k, v) -> {
            List<MetricInfoBo> tempList = filterBo(metricInfoBos, v);
            LELog.info(log, () -> LogPayLoadInvoke.of("输入项指标", k, tempList));
            MetricUtils.clearNoNeed(tempList);
            map.put(k, JSONObject.toJSONString(tempList));
        });
        // 策略调用标签需要，因为在job中执行无uid，随机生成一个uuid
        map.put("uid", UUID.randomUUID().toString());
        return map;
    }


    public void handleStrategyResult(BizDecisionHoldFuseAutomaticParamResp resp) {
        if (Objects.isNull(resp)) {
            return;
        }
        if (BooleanUtils.isNotTrue(resp.getIsHanding())) {
            return;
        }
        if (!LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.DO_STRATEGY_RESULT, StringUtils.EMPTY, configs.getFunGraySwitchNew())) {
            LELog.info(log, () -> "忽略处理策略结果");
            return;
        }
        List<StrategyBankInfoBo> bankInfoBos = resp.getBankInfoBos();
        bankInfoBos = beforeHandle(bankInfoBos);
        logMonitor(bankInfoBos);
        for (StrategyBankInfoBo bankInfoBo : bankInfoBos) {
            try {
                lendConfigCommonService.handleAction(bankInfoBo);
            } catch (Exception e) {
                LELog.warn(log, e, () -> LogPayLoad.of("单条动作处理失败", bankInfoBo));
            }
        }

    }

    private void logMonitor(List<StrategyBankInfoBo> list) {
        LogMonitorUtil.log(LogMonitorUtil.LOG_MONITOR_HOLD_FUSE_TIME, () -> {
            HashMap<Object, Object> map = Maps.newHashMap();
            map.put("times", 1);
            map.put("list", JSONObject.toJSONString(list));
            return map;
        });
    }


    private List<StrategyBankInfoBo> beforeHandle(List<StrategyBankInfoBo> bankInfoBos) {
        if (CollectionUtils.isEmpty(bankInfoBos)) {
            return Collections.emptyList();
        }
        List<StrategyBankInfoBo> bankInfoBosNew = Lists.newArrayList();
        int heavyPollingCount = 0;
        for (StrategyBankInfoBo bankInfoBoOld : bankInfoBos) {
            if (!HoldActionTypeEnum.isThisEnum(bankInfoBoOld.getHoldAction())) {
                LELog.warn(log, null, () -> LogPayLoad.of("不支持的动作,忽略处理", bankInfoBoOld.getHoldAction()));
                continue;
            }
            StrategyBankInfoBo bankInfoBoNew = new StrategyBankInfoBo();
            bankInfoBoNew.setAssetid(bankInfoBoOld.getAssetid());
            bankInfoBoNew.setBank(bankInfoBoOld.getBank());
            bankInfoBoNew.setHoldAction(bankInfoBoOld.getHoldAction());
            if (HoldActionTypeEnum.POLLING.name().equals(bankInfoBoNew.getHoldAction())) {
                //重
                if (StringUtils.isEmpty(bankInfoBoNew.getAssetid())) {
                    //重资产POLLING只有一个资方维度：POLLING
                    if (heavyPollingCount == 0) {
                        bankInfoBoNew.setAssetid(LendHoldTypeEnum.POLLING.name());
                        heavyPollingCount = 1;
                    } else {
                        bankInfoBoNew = null;
                    }
                } else {
                    //轻资产
                    bankInfoBoNew.setAssetid(new StringBuffer().append(bankInfoBoNew.getAssetid()).append(LendHoldTypeEnum.POLLING.name()).toString());
                }
            }
            if (Objects.isNull(bankInfoBoNew)) {
                continue;
            }
            bankInfoBosNew.add(bankInfoBoNew);
        }
        return bankInfoBosNew;
    }


    public BizDecisionHoldFuseAutomaticParamResp doStrategy() {
        Map<String, Object> facts = buildInputFacts();
        if (MapUtils.isEmpty(facts)) {
            return null;
        }
        GeneralStrategyReq<BizDecisionHoldFuseAutomaticParamReq> bizReq = getBizDecisionMgrConfigParamReqGeneralStrategyReq(facts);
        GeneralStrategyResp generalStrategyResp = bizDecisionGeneralPerformer.launch(bizReq);
        Boolean resolve = bizDecisionHoldFuseAutomaticOutputFlagResolver.resolve(generalStrategyResp.getParamRespMap());
        BizDecisionHoldFuseAutomaticParamResp resp = bizDecisionHoldFuseAutomaticOutputBankInfoRespResolver.resolve(generalStrategyResp.getParamRespMap());
        resp.setIsHanding(resolve);
        return resp;
    }

    private GeneralStrategyReq<BizDecisionHoldFuseAutomaticParamReq> getBizDecisionMgrConfigParamReqGeneralStrategyReq(Map<String, Object> map) {
        BizDecisionHoldFuseAutomaticParamReq req = new BizDecisionHoldFuseAutomaticParamReq();
        req.setFacts(map);
        GeneralStrategyReq<BizDecisionHoldFuseAutomaticParamReq> bizReq = new GeneralStrategyReq<>();
        bizReq.setBizSerial(IDUtils.genId());
        bizReq.setBizFlowBizSerial(bizReq.getBizSerial());
        bizReq.setBizDecisionGeneralEnum(BizDecisionGeneralEnum.HOLD_FUSE_AUTOMATIC);
        bizReq.setBizContext(req);
        bizReq.setElementReqList(Lists.newArrayList(BizDecisionHoldFuseAutomicElementEnum.METRIC_LABEL));
        bizReq.setElementRespList(Lists.newArrayList(
                BizDecisionHoldFuseAutomicElementEnum.BANK_INFO_LIST,
                BizDecisionHoldFuseAutomicElementEnum.DECISION_RESULT
        ));
        return bizReq;
    }

    /**
     * @param list
     * @param name
     * @return
     */
    private List<MetricInfoBo> filterBo(List<MetricInfoBo> list, String name) {
        List<MetricInfoBo> tempList = list.stream().filter(bo -> name.equals(bo.getMerNamePre())).collect(Collectors.toList());
        String baseName = name;
        for (String m_ : M) {
            baseName = baseName.replace(m_, StringUtils.EMPTY);
        }
        switch (baseName) {
            case TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_PRE_BASE:
                return MetricUtils.sort1(tempList);
            case TRD_LE_BY_BANK_ALL_STATUS_MINUTE_PRE_BASE:
                return MetricUtils.sort2(tempList);
            case TRD_LE_APPLY_FAILED_MINUTE_PRE_BASE:
            case TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_BASE:
                return MetricUtils.sort3_5(tempList);
            case TRD_LE_APPLY_ALL_MINUTE_PRE_BASE:
            case TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_BASE:
                return MetricUtils.sort4_6(tempList);
            default:
                return tempList;
        }
    }

    /**
     * 多个指标拍平
     *
     * @param metricQueryDtos
     * @return
     */
    private List<MetricInfoBo> getMetricInfoBo(List<MetricQueryDto> metricQueryDtos) {
        List<MetricInfoBo> metricInfoBos = metricQueryDtos.stream().filter(metricQueryDto -> metricQueryDto.getName().endsWith(COUNT)).map(dto -> {
            MetricInfoBo bo = initMetricInfoBo(dto);
            if (StringUtils.isNotBlank(dto.getValue())) {
                if (dto.getName().endsWith(ORDER_CNT)) {
                    bo.setCountByOrder(Double.valueOf(dto.getValue()).intValue());
                } else {
                    bo.setRspCnt(Double.valueOf(dto.getValue()).intValue());
                }
            }
            return bo;
        }).collect(Collectors.toList());

        List<MetricInfoBo> otherMetricInfoBos = metricQueryDtos.stream().filter(metricQueryDto -> !metricQueryDto.getName().endsWith(COUNT)).map(dto -> {
            MetricInfoBo bo = initMetricInfoBo(dto);
            if (StringUtils.isNotBlank(dto.getValue())) {
                if (dto.getName().endsWith(RATE)) {
                    bo.setRspRate(Double.valueOf(dto.getValue()));
                }
                if (dto.getName().endsWith(AMOUNT)) {
                    bo.setRspAmt(Double.valueOf(dto.getValue()).intValue());
                }
                if (dto.getName().endsWith(UID_CNT)) {
                    bo.setCountByUid(Double.valueOf(dto.getValue()).intValue());
                }
            }
            return bo;
        }).collect(Collectors.toList());
        for (MetricInfoBo metricInfoBo : metricInfoBos) {
            for (MetricInfoBo otherMetricInfoBo : otherMetricInfoBos) {
                if (MetricUtils.isSameLabel(metricInfoBo, otherMetricInfoBo)) {
                    if (!Objects.isNull(otherMetricInfoBo.getRspAmt())) {
                        metricInfoBo.setRspAmt(otherMetricInfoBo.getRspAmt());
                    }
                    if (!Objects.isNull(otherMetricInfoBo.getRspRate())) {
                        metricInfoBo.setRspRate(otherMetricInfoBo.getRspRate());
                    }
                    if (otherMetricInfoBo.getMerNamePre().startsWith(TRD_LE_APPLY_CYCLE_NO_BANK_PRE_BASE)) {
                        metricInfoBo.setCountByUid(otherMetricInfoBo.getCountByUid());
                        break;
                    }
                }
            }

        }
        return metricInfoBos;
    }

    /**
     * 初始化bo
     *
     * @param dto
     * @return
     */
    private MetricInfoBo initMetricInfoBo(MetricQueryDto dto) {
        MetricInfoBo bo = new MetricInfoBo();
        bo.setMerNamePre(PRE_KEY_MAP.values().stream().filter(s -> dto.getName().startsWith(s)).findFirst().orElse(null));
        if (Objects.isNull(bo.getMerNamePre())) {
            LELog.warn(log, null, () -> LogPayLoad.of("未识别的指标", dto));
        }
        analysisLabel(dto, bo);
        return bo;
    }


    /**
     * 标签数据
     *
     * @param dto
     * @param bo
     */
    private void analysisLabel(MetricQueryDto dto, MetricInfoBo bo) {
        if (MapUtils.isEmpty(dto.getLabels())) {
            return;
        }
        dto.getLabels().forEach((k, v) -> {
            if (BANK.equals(k)) {
                bo.setBank(v);
            }
            if (DESC.equals(k)) {
                bo.setRspMsg(v);
            }
            if (ASSET_ID.equals(k)) {
                bo.setAssetid(v);
            }
        });


    }


    static class MetricUtils {

        /***
         * 清空辅助字段
         * @param list
         */
        public static void clearNoNeed(List<MetricInfoBo> list) {
            for (MetricInfoBo bo : list) {
                bo.setMerNamePre(null);
            }
        }

        /**
         * 自定义比较器
         *
         * @return
         */
        public static Comparator<String> getComparable() {
            return (s1, s2) -> {
                if (PROCESSING.equals(s2)) {
                    return 1;
                }
                if (PROCESSING.equals(s1)) {
                    return -1;
                }
                if (SUCCESS.equals(s2)) {
                    return 1;
                }
                if (SUCCESS.equals(s1)) {
                    return -1;
                }
                return 0;
            };
        }

        /**
         * 是否同一标签，目前标签维度bank,asset_id,msg
         *
         * @param bo
         * @return
         */
        public static boolean isSameLabel(MetricInfoBo bo, MetricInfoBo bo2) {
            if (bo == bo2) {
                return true;
            }

            if (StringUtils.isAnyBlank(bo.getMerNamePre(), bo2.getMerNamePre())) {
                return false;
            }

            if (!bo.getMerNamePre().equals(bo2.getMerNamePre())) {
                return false;
            }
            //无标签场景
            if (StringUtils.isAllBlank(bo.getBank(), bo.getRspMsg(), bo.getAssetid())) {
                return true;
            }
            return StringUtils.equals(bo.getBank(), bo2.getBank())
                    && StringUtils.equals(bo.getRspMsg(), bo2.getRspMsg())
                    && StringUtils.equals(bo.getAssetid(), bo2.getAssetid());
        }

        /**
         * bank升序
         * cnt降序
         * limit 3
         *
         * @param list
         */
        public static List<MetricInfoBo> sort1(List<MetricInfoBo> list) {
            //按bank分组cnt降序取前3条
            Map<String, List<MetricInfoBo>> listMap = list.stream().collect(Collectors.groupingBy(MetricInfoBo::getBank));
            List<MetricInfoBo> tempListAll = Lists.newArrayList();
            listMap.forEach((bank, streamList) -> {
                List<MetricInfoBo> tempList = streamList.stream().sorted(Comparator.comparing(MetricInfoBo::getRspCnt,
                        Comparator.nullsLast(Comparator.reverseOrder()))).limit(3).collect(Collectors.toList());
                tempListAll.addAll(tempList);
            });

            //bank升序，cnt
            return tempListAll.stream().sorted(Comparator.comparing(MetricInfoBo::getBank)
                    .thenComparing(MetricInfoBo::getRspCnt,
                            Comparator.nullsLast(Comparator.reverseOrder()))).collect(Collectors.toList());
        }

        /**
         * bank 升序
         * assetId升序
         * msg 自定义排序
         *
         * @param
         */
        public static List<MetricInfoBo> sort2(List<MetricInfoBo> list) {
            return list.stream().sorted(Comparator.comparing(MetricInfoBo::getBank)
                    .thenComparing(MetricInfoBo::getAssetid)
                    .thenComparing(MetricInfoBo::getRspMsg, getComparable())).collect(Collectors.toList());
        }

        /**
         * cnt降序
         * limit20
         *
         * @param list
         */
        public static List<MetricInfoBo> sort3_5(List<MetricInfoBo> list) {
            return list.stream().sorted(Comparator.comparing(MetricInfoBo::getRspCnt,
                    Comparator.reverseOrder())).limit(20).collect(Collectors.toList());
        }

        /**
         * msg 自定义排序
         *
         * @param list
         */
        public static List<MetricInfoBo> sort4_6(List<MetricInfoBo> list) {
            return list.stream().sorted(Comparator.comparing(MetricInfoBo::getRspMsg,
                    getComparable())).collect(Collectors.toList());
        }

    }

    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MetricInfoBo {

        /**
         * 辅助字段
         */
        public String merNamePre;

        //标签
        /**
         * 资方
         */
        public String bank;
        /**
         * 资方id
         */
        public String assetid;
        /**
         * 描述
         */
        public String rspMsg;

        //指标
        /**
         * 描述出现次数
         */
        public Integer rspCnt;
        /**
         * 金额
         */
        public Integer rspAmt;
        /**
         * 同一指标rspCnt占比
         */
        public Double rspRate;

        /**
         * 订单维度次数
         */
        public Integer countByOrder;
        /**
         * uid维度次数
         */
        public Integer countByUid;


    }

}


