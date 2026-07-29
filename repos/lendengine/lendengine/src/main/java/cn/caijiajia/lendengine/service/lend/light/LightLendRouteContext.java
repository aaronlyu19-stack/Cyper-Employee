package cn.caijiajia.lendengine.service.lend.light;


import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.lendengine.bo.AssetSupportStageBo;
import cn.caijiajia.lendengine.bo.BankParamBo;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import cn.caijiajia.lendengine.service.lend.bo.LightSortSparklingContext;
import cn.caijiajia.lendengine.service.lend.bo.LightSortSparklingResult;
import cn.caijiajia.lendengine.service.lend.bo.LightSparklingResult;
import cn.caijiajia.lendengine.service.lend.bo.LightWhiteListSparklingResult;
import com.google.common.collect.Maps;
import lombok.*;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LightLendRouteContext {

    /**
     * 入参请求
     */
    @FlowNodeBizData(type = ContextBizDataType.PROXY)
    private LightLendRouteReq lendRouteReq;

    /**
     * 过滤所有可用的轻资产资方【借款状态可用、属性是轻资产】
     * assetId 和 bank的映射map
     */
    private Map<String, FundsPartner> originAvailableAssetIdAndBankMapping = new HashMap<>();

    /**
     * 资金配置中心和资方期数的交集（新版本统一只使用接口返回的分期）
     */
    private Map<String, Map<Integer, PeriodAmountMapping>> lendRuleAndBgwPeriodList = new HashMap<>();

    /**
     * 资金包对应的默认分期
     */
    private Map<String, Integer> defaultStage = Maps.newHashMap();

    /**
     * 分期上下限来源于策略
     */
    private boolean periodAmountMappingFromHengine = false;

    /**
     * 过滤后的每个资方assetId可用的期数配置, key:assetId value:资方可用期数信息
     */
    private Map<String, List<PeriodAmountMapping>> mixAfterAssetIdPeriodMapping = new HashMap<>();

    /**
     * 资方可用额度
     */
    private Map<String, Integer> assetIdAvailableLimitMapping = new HashMap<>();

    /**
     * 配置头寸值
     */
    private Map<String, String> originTcLightAssetMap;

    /**
     * 从数据库取当天实时放款额
     */
    private Map<String, Integer> todayLendTotalAmountByAssetId;

    /**
     * 过滤后可用资方的放款规则
     */
    private Map<String, String> fundsAssetBankMap;

    /**
     * 撮合后的返回
     */
    private LendRouteV3Resp lendRouteResp = new LendRouteV3Resp();

    /**
     * 策略返回
     */
    private LightSparklingResult lightSparklingResult;

    /**
     * 执行耗时
     */
    private Map<String, String> nodeExecuteCostTime = new HashMap<>();

    //预借款不可用原因
    private String preLoanRefuseReason = "策略未输出预借款标记";

    private LightFundInfo lightFundInfo;

    /**
     * 资方信息
     */
    @Data
    public static class LightFundInfo {

        /**
         * 白名单策略返回
         */
        private LightWhiteListSparklingResult whiteListSparklingResult;

        /**
         * 排序策略上下文
         */
        private LightSortSparklingContext lightSortSparklingContext;

        /**
         * 轻资产基础资金池(可借款，用信、准入策略不为空)
         */
        private List<String> baseAssertIds;

        /**
         * 轻资产基础资金池(同上)
         */
        private List<BankParamBo> baseBanks;

        /**
         * 前筛后的资方列表
         */
        private List<String> processAfterPreFilter;

        /**
         * 准入后资金池
         */
        private List<String> processAfterAdmission;

        /**
         * 预借款准入后资金池
         */
        private List<String> processAfterPreLoanAdmission;

        /**
         * 排序策略后资金池
         */
        private List<String> processAfterSort;

        /**
         * 资方支持分期信息（策略吐出）
         */
        private List<AssetSupportStageBo> supportStages;

        /**
         * 同一流程前面策略透传结果
         */
        private List<String> rejectReasonList;

        /**
         * 同一流程前面策略透传结果
         */
        private List<String> rejectNoList;

        /**
         * 经过排序策略后的资方列表信息
         */
        private List<LightSortSparklingResult.BanksInfo> bankList;

        /**
         * 过滤日志
         * key:过滤原因，value:assertId
         */
        private Map<LightFundRouteStepEnum, Map<String, List<String>>> filterLog = new HashMap<>();

        /**
         * 资金包是否需要执行资金撞库
         */
        private Map<String, Boolean> assetNeedCreditAccessMap;

        /**
         * 添加过滤日志
         *
         * @param reason   过滤原因
         * @param assertId assertId
         */
        public void addFilterLog(LightFundRouteStepEnum stepEnum, String reason, String assertId) {
            if (StringUtils.isBlank(reason) || StringUtils.isBlank(assertId)) {
                return;
            }
            filterLog.compute(stepEnum, (key, map) -> {
                if (map == null) {
                    map = new HashMap<>();
                }
                map.compute(reason, (rs, list) -> {
                    if (list == null) {
                        list = new ArrayList<>();
                    }
                    list.add(assertId);
                    return list;
                });
                return map;
            });
        }
    }

}
