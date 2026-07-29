package cn.caijiajia.lendengine.service.impl.stage;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.decisionflow.common.req.DecisionRouteReq;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.base.LELogger;
import cn.caijiajia.lendengine.base.LeThreadLocal;
import cn.caijiajia.lendengine.bo.DirectSaleUserDefaultStageBo;
import cn.caijiajia.lendengine.bo.SplitResultBo;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.StageConfig;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.DecisionRouteKey;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.stage.IStageService;
import cn.caijiajia.lendengine.service.stage.StageDom;
import cn.caijiajia.lendengine.service.stage.StageInput;
import cn.caijiajia.lendengine.service.stage.StageOutput;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.productconfig.common.resp.ProductConfigResp;
import cn.caijiajia.productconfig.feignclient.ProductConfigFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Auther: houjun
 * @Date: 2018/6/1 12:42
 * @Description:
 */
@Service
@Slf4j
public class StageServiceImpl implements IStageService {

    private final static String LONG_DIRECT_SALES_USER_INPUT = "r_directmarketing_r_moneyRoute_API";
    private final static String DIRECT_SALES_USER_INPUT = "r_directmarketing_r_isDirectMarketingUser";
    @Autowired
    private Configs configs;
    @Autowired
    private ProductConfigFeignClient productConfigRpc;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private LendengineFunctions functions;
    @Autowired
    private DecisionClientService decisionClientService;
    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public StageOutput calcStageList(StageInput stageInput) {
        Args.notNull(stageInput.getUid(), "uid");
        Args.notNull(stageInput.getLendType(), "lendType");
        Args.notNull(stageInput.getLendAmount(), "lendAmount");

        StageOutput output = new StageOutput();

        SplitResultBo splitResultBo;
        if ((splitResultBo = stageInput.getSplitResultBo()) != null
                && splitResultBo.isSplitFlag()
                && splitResultBo.getStageOutput() != null) {
            output.setStageList(splitResultBo.getStageOutput().getStageList());
        } else {
            if (LendTypeCode.isPreLoan(stageInput.getLendType())) {
                output.setStageList(getStageListByConfigs(stageInput.getLendAmount(), stageInput.getBizType() == null ? null : stageInput.getBizType().name()));
            } else if (stageInput.getAssetBank() != null && LendUtils.isLightAsset(stageInput.getAssetBank(), configs)) {
                output.setStageList(getStageListByBG(stageInput.getLendAmount(), stageInput.getAssetBank(), stageInput.getAssetProductId(), stageInput.getUid()));
            } else {
                newCalcHeavyAssetStageList(stageInput, output);
            }
        }
        Collections.sort(output.getStageList(), new StageComparator());
        return output;
    }

    private void newCalcHeavyAssetStageList(StageInput stageInput, StageOutput output) {
        try {
            //todo 灰度开关加上 校验需求判断
            boolean flag = false;
            if (LeThreadLocal.isStageValidate() && StringUtils.isNotEmpty(stageInput.getAssetBank()) &&
                    StringUtils.isNotEmpty(stageInput.getAssetProductId())) {
                //new method
                List<StageDom> list = getListStageDomForValidate(stageInput);
                if (CollectionUtils.isNotEmpty(list)) {
                    output.setStageList(list);
                    flag = true;
                }

            }
            //走老逻辑
            if (!flag) {
                output.setStageList(calcHeavyAssetStageList(stageInput));
            }
        } finally {
            LeThreadLocal.removeStageValidate();
        }
    }

    private List<StageDom> getListStageDomForValidate(StageInput stageInput) {
        try {
            FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(stageInput.getAssetBank(), stageInput.getAssetProductId());
            return Optional.ofNullable(lendConfig)
                    .map(m -> m.getFundBasicConfigModule().getPeriodAmountMapping())
                    .orElse(new ArrayList<>()).stream().map(p -> {
                        StageDom stageDom = new StageDom();
                        int max = p.getMaxAmt().multiply(new BigDecimal(100)).intValue();
                        int min = p.getMinAmt().multiply(new BigDecimal(100)).intValue();
                        stageDom.setEnable(stageInput.getLendAmount() <= max && stageInput.getLendAmount() >= min);
                        stageDom.setStage(p.getPeriod());
                        stageDom.setMax(max);
                        stageDom.setMin(min);
                        return stageDom;
                    }).collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("getListStageDomForValidate accounts error,stageInput is {}", stageInput, e);
            return null;
        }
    }

    private List<StageDom> calcHeavyAssetStageList(StageInput stageInput) {
        Integer productId = null;
        if (stageInput.getAssetBank() != null && BizTypeCode.isBalanceTransfer(stageInput.getBizType()))
            productId = functions.getProductId(stageInput.getBizType().name(), null, stageInput.getAssetProductId(), stageInput.getAssetBank());
        List<StageDom> stageDoms;
        try {
            if (configs.getStageListUseRoute() != null && configs.getStageListUseRoute() == 1) {
                stageDoms = getStageListByRoute(stageInput.getUid(), stageInput.getLendAmount(), stageInput.getAssetBank(), stageInput.getAssetProductId(), stageInput.getBizType() == null ? null : stageInput.getBizType().name(), stageInput.isFocusFlow());
            } else {
                stageDoms = getStageList(productId, stageInput.getLendAmount(), stageInput.getBizType());
            }
        } catch (Exception e) {
            log.warn("根据决策流决定分期异常:uid" + stageInput.getUid(), e);
            stageDoms = getStageList(productId, stageInput.getLendAmount(), stageInput.getBizType());
        }
        return stageDoms;
    }


    private List<StageDom> getStageList(Integer productId, Integer amount, BizTypeCode bizTypeCode) {
        if (productId != null)
            return getStageListByProductConfig(productId, amount);
        else
            return getStageListByConfigs(amount, bizTypeCode == null ? null : bizTypeCode.name());
    }

    protected List<StageDom> getStageListByConfigs(Integer amount, String bizType) {
        StageConfig stageConfig = configs.getStageConfig();
        List<StageDom> stageList = Lists.newLinkedList();
        StageDom stageDom;
        for (StageConfig.StageUnit stageUnit : stageConfig.getStageList(bizType)) {
            stageDom = new StageDom();
            stageDom.setText(stageUnit.getText());
            stageDom.setStage(stageUnit.getStage());
            if (3 == stageUnit.getStage() && amount > stageUnit.getMax()) {
                stageDom.setEnable(false);
            } else {
                stageDom.setEnable(true);
            }
            stageDom.setDefaultStage(stageUnit.isDefaultStage());
            stageDom.setMin(stageUnit.getMin());
            stageDom.setMax(stageUnit.getMax());
            stageList.add(stageDom);
        }
        return stageList;

    }


    /**
     * 获取3、6、12期配置走决策流
     *
     * @param uid
     * @param amount
     * @return 不可选 GRAYED、可选 ELIGIBLY、默认选中 DEFAULT
     */
    public List<StageDom> getStageListByRoute(String uid, Integer amount, String assetBank, String assetProductId, String businessType, boolean isFocusFlow) {
        List<StageDom> stageList = Lists.newLinkedList();
        StageConfig stageConfig = configs.getStageConfigNew();
        List<Integer> specialStages = Lists.newArrayList(1, 9, 18, 24);

        for (StageConfig.StageUnit stageUnit : stageConfig.getStageList(businessType)) {
            Map<String, Object> map = Maps.newHashMap();
            map.put("uid", uid);
            map.put("amount", amount);
            map.put("stage", stageUnit.getStage());
            map.put("businessType", businessType);
            if (StringUtils.isNotBlank(assetBank))
                map.put("bank", assetBank);
            if (StringUtils.isNotBlank(assetProductId))
                map.put("assetId", assetProductId);

            if (isFocusFlow) {
                //特殊逻辑:小贷特殊逻辑覆盖原来的bank
                map.put("bank", "SPE_FOCUS_LOAN");
            }

            StageDom stageDom = new StageDom();
            stageDom.setText(stageUnit.getText());
            stageDom.setStage(stageUnit.getStage());
            if (specialStages.contains(stageUnit.getStage()) && !isFocusFlow) {
                FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(assetBank, assetProductId);
                if (lendConfig != null) {
                    PeriodAmountMapping periodAmountMapping = lendConfig.getFundBasicConfigModule().getPeriodAmountMapping().stream().filter(m -> checkStageEnable(m, stageUnit.getStage(), amount)).findFirst().orElse(null);
                    if (periodAmountMapping == null) {
                        continue;
                    }
                    stageDom.setEnable(true);
                    stageDom.setMin(periodAmountMapping.getMinAmt().multiply(new BigDecimal(100)).intValue());
                    stageDom.setMax(periodAmountMapping.getMaxAmt().multiply(new BigDecimal(100)).intValue());
                } else {
                    stageDom.setEnable(false);
                    stageDom.setMin(stageUnit.getMin());
                    stageDom.setMax(stageUnit.getMax());
                }

            } else {
                DecisionRouteResp decisionRouteResp = decisionClientService.doRouteWithPathInfo(DecisionRouteReq.builder()
                        .routeKey(DecisionRouteKey.STAGE_LIST_ROUTER_KEY)
                        .facts(map)
                        .notMatchList(new ArrayList<String>())
                        .build());
                String result = decisionRouteResp.getRouteResult();
                if (LEConstants.GRAYED.equals(result)) {
                    stageDom.setEnable(false);
                } else if (LEConstants.ELIGIBLY.equals(result)) {
                    stageDom.setEnable(true);
                } else if (LEConstants.DEFAULT.equals(result)) {
                    stageDom.setEnable(true);
                    stageDom.setDefaultStage(true);
                } else {
                    throw new CjjClientException(ErrorRspCode.ROUTER_RESULT_ERROR.getCode(), DecisionRouteKey.STAGE_LIST_ROUTER_KEY + ErrorRspCode.ROUTER_RESULT_ERROR.getMsg());
                }
                stageDom.setMin(stageUnit.getMin());
                stageDom.setMax(stageUnit.getMax());
            }
            stageList.add(stageDom);
        }
        //借款环节，针对直销长周期（指可选18期）客户，默认展示推荐18期；直销非长周期客户，默认展示推荐12期
        if (isDirectSales(uid, DIRECT_SALES_USER_INPUT)) {
            DirectSaleUserDefaultStageBo defaultStageBo = configs.getDirectSaleDefaultStage();
            if (isLongDirectSales(uid, LONG_DIRECT_SALES_USER_INPUT)) {
                stageList = getLongDirectSaleDefaultStage(stageList, defaultStageBo);
            }
        }
        return getDefaultStage(stageList);
    }

    private List<StageDom> getLongDirectSaleDefaultStage(List<StageDom> stageList, DirectSaleUserDefaultStageBo defaultStageBo) {
        //直销用户，若有18期则18为默认期数，没有18有12，则12期为默认期数，其他情况以分期路由结果为准
        if (stageList.stream().anyMatch(stageDom -> defaultStageBo.getLongDirectSaleDefaultStage().equals(stageDom.getStage()))
                && defaultStageBo.getLongDirectSaleDefaultStage() != 0) {
            stageList.stream().filter(StageDom::isEnable).forEach(stageDom -> {
                stageDom.setDefaultStage(defaultStageBo.getLongDirectSaleDefaultStage().equals(stageDom.getStage()));
            });
        }
        return stageList;
    }

    private Boolean isLongDirectSales(String uid, String key) {
        try {
            // 特征获取切换 SDK
            Boolean val = featureQueryServiceDelegator.getFeatureValue(uid, key, LEUtils.asMap("uid", uid));
            return val != null ? val : false;
        } catch (Exception e) {
            LELogger.getInstance().logWarn(e, "获取assetBankTodayValidLendAmount数据。");
            return false;
        }
    }

    private Boolean isDirectSales(String uid, String key) {
        try {
            // 特征获取
            return "1".equals(featureQueryServiceDelegator.getFeatureValue(uid, key, LEUtils.asMap("uid", uid)));
        } catch (Exception e) {
            LELogger.getInstance().logWarn(e, "获取assetBankTodayValidLendAmount数据。");
            return false;
        }
    }

    private List<StageDom> getDefaultStage(List<StageDom> stageList) {
        //如果没有符合默认期数的，把最大的期数作为默认的期数
        if (stageList.stream().noneMatch(StageDom::isDefaultStage)) {
            StageDom dom = stageList.stream().filter(StageDom::isEnable).max(Comparator.comparing(StageDom::getStage)).get();
            stageList.forEach(stageDom -> {
                if (stageDom.getStage().equals(dom.getStage())) {
                    stageDom.setDefaultStage(true);
                }
            });
        }
        return stageList;
    }

    private boolean checkStageEnable(PeriodAmountMapping periodAmountMapping, Integer stage, Integer amount) {
        if (periodAmountMapping.getPeriod().equals(stage)) {
            return amount <= periodAmountMapping.getMaxAmt().multiply(new BigDecimal(100)).intValue() &&
                    amount >= periodAmountMapping.getMinAmt().multiply(new BigDecimal(100)).intValue();
        }
        return false;
    }

    /**
     * @param productId
     * @param principal 本金
     * @return
     */
    public List<StageDom> getStageListByProductConfig(Integer productId, Integer principal) {
        List<StageDom> stageList = new ArrayList<>();
        List<StageDom> stageDomList = getStageLimitList(productId);
        for (StageDom stageDom : stageDomList) {
            stageDom.setEnable(true);

            if (stageDom.getMin() != null && principal < stageDom.getMin()) {
                stageDom.setEnable(false);
            }
            if (stageDom.getMax() != null && principal > stageDom.getMax()) {
                stageDom.setEnable(false);
            }
            stageList.add(stageDom);
        }
        stageList.get(stageList.size() - 1).setDefaultStage(true);
        return stageList;
    }

    /**
     * 通过productId获取改产品相关信息
     * 包含 groupId
     *
     * @param productId
     * @return
     */
    private List<StageDom> getStageLimitList(Integer productId) {
        List<StageDom> stageLimitList = new ArrayList<>();
        ProductConfigResp productConfigResp = productConfigRpc.getProductConfig(productId);
        List<ProductConfigResp.TypeResp> dimensionResps = productConfigResp.getTypeResps();
        List<ProductConfigResp.PathResp> pathResps = productConfigResp.getPathResps();
        for (ProductConfigResp.TypeResp dimensionResp : dimensionResps) {
            if (dimensionResp.getType().equals(LEConstants.STAGE)) {
                List<ProductConfigResp.OptionResp> optionResps = dimensionResp.getOptionResps();
                for (ProductConfigResp.OptionResp optionResp : optionResps) {
                    String selectCondition = optionResp.getSelectCondition();
                    StageDom stageDom;
                    if (StringUtils.isNotEmpty(selectCondition)) {
                        stageDom = JSON.parseObject(selectCondition, StageDom.class);
                    } else {
                        stageDom = StageDom.builder().build();
                    }
                    stageDom.setStage(Integer.parseInt(optionResp.getValueName()));
                    stageDom.setText(optionResp.getValueDesc());
                    for (ProductConfigResp.PathResp pathResp : pathResps) {
                        for (ProductConfigResp.DimensionValue dimensionValue : pathResp.getTypeValue()) {
                            //只有期数一个维度
                            if (dimensionValue.getValue().equals(optionResp.getValueName())) {
                                stageDom.setGroupId(pathResp.getGroupId());
                            }
                        }
                    }
                    stageLimitList.add(stageDom);
                }
            }
        }
        return stageLimitList;
    }


    public List<StageDom> getStageListByBG(Integer amount, String assetBank, String assetProductId, String uid) {
        List<StageDom> stageInfoBos = Lists.newArrayList();
        GetAvailableStagesReq getAvailableStagesReq = GetAvailableStagesReq.builder()
                .assetId(assetProductId)
                .bank(assetBank)
                .uid(uid)
                .build();
        List<GetAvailableStagesResp> list = bankGatewayProxyService.getAvailableStages(getAvailableStagesReq);
        if (CollectionUtils.isNotEmpty(list)) {
            for (GetAvailableStagesResp availableStagesResp : list) {
                StageDom stageDom = new StageDom();
                stageDom.setDefaultStage(availableStagesResp.getIsDefault());
                stageDom.setEnable(amount <= availableStagesResp.getMax());
                stageDom.setGroupId(null);
                stageDom.setStage(Integer.valueOf(availableStagesResp.getKey()));
                stageDom.setText(availableStagesResp.getText());
                stageDom.setMin(availableStagesResp.getMin());
                stageDom.setMax(availableStagesResp.getMax());
                stageInfoBos.add(stageDom);
            }
        }
        return stageInfoBos;
    }
}
