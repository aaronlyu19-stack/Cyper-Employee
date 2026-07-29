package cn.caijiajia.hbloandeal.service.lend.trialscheme;

import cn.caijiajia.bankgateway.common.resp.SupportAddressResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.CostTimeAopSlice;
import cn.caijiajia.hbloandeal.bo.LendLocationStrategyDefault;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.common.bo.LendLocationBo;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.v2.common.LendLocationDto;
import cn.caijiajia.hbloandeal.lend.v2.common.LendLocationStrategyResp;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.service.DecisionInvokeService;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.helper.LendLocationHelper;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.henginesdk.api.HEngineInvokeClient;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static cn.caijiajia.hbloandeal.service.helper.LendLocationHelper.DEFAULT_LOCATION_CONTENT;
import static cn.caijiajia.hbloandeal.service.helper.LendLocationHelper.LEND_LOCATION_DESC;


/**
 * /**
 *
 * @author zhuoLing2298
 * @description 借款所在地服务
 * @date 2021/8/31 3:24 下午
 */
@Slf4j
@Service
public class LendLocationService {

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private Configs configs;

    @Autowired
    private LendLocationHelper lendLocationHelper;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private PlanBizSystemTriggerService bizSystemTriggerService;

    @Autowired
    private HbloandealLoanMapService hbloandealLoanMapService;

    @Autowired
    private HEngineInvokeClient hEngineInvokeClient;

    @Autowired
    private DecisionInvokeService decisionInvokeService;


    /**
     * 获取借款居住地
     * 此方法作为代理方法，用于统计执行耗时等切面信息
     *
     * @param req           贷款方案V2请求对象，包含贷款相关信息
     * @param loanLifeToken 贷款生活周期令牌，用于标识贷款周期
     * @param lendAmount    贷款金额，单位为元
     * @param stage         贷款期数，表示贷款分期的期数
     * @param repayWay      还款方式，标识还款的具体方式
     * @param bizType       业务类型，标识贷款的业务场景
     * @param assetBank     资产方银行，标识提供贷款资金的银行
     * @param lendType      贷款类型，如个人贷款、企业贷款等
     * @param assetId       资产ID，用于标识具体的贷款资产
     * @return 返回LendLocationDto对象，包含放款地点等信息
     */
    @CostTimeAopSlice
    public LendLocationDto proxyCostLendLocation(TrialSchemeV2Req req, String loanLifeToken, Integer lendAmount, Integer stage,
                                                 String repayWay, String bizType, String assetBank, String lendType, String assetId) {
        return obtainLendLocation(loanLifeToken, lendAmount, stage, repayWay, bizType, assetBank, lendType, assetId);
    }


    /**
     * 查询借款所在地（by 用户/资方）
     *
     * @param bizType
     * @param assetBank
     * @return
     */
    public LendLocationDto obtainLendLocation(String loanLifeToken, Integer lendAmount, Integer stage, String repayWay, String bizType, String assetBank, String lendType, String assetId) {
        // 主营执行居住地策略动态埋点
        if (BooleanUtils.isNotTrue(LendTypeEnum.isHeavyPreLoan(lendType))) {
            hbloandealLoanMapService.doLendLocationStrategy(ParameterThreadLocal.getUid(), loanLifeToken);
        }
        //居住地策略化
        if (lendLocationGrayManage(loanLifeToken, lendType)) {
            //构建参数
            Map<String, Object> params = buildLendLocationSparklingParam(loanLifeToken, lendAmount, stage, repayWay, assetBank, assetId, lendType, bizType);
            //执行策略
            return lendLocationStrategy(params, bizType, assetBank, lendType, loanLifeToken);
        }
        return null;
    }

    /**
     * 检查借款确认请求的所在地是否保存
     *
     * @param location
     * @param loanLifeToken
     * @return
     */
    public boolean checkSaveLocationInfo(String location, String loanLifeToken, String lendType) {
        if (StringUtil.isNullOrEmpty(location)) {
            return false;
        }
        LendLocationStrategyResp strategyResp = lendV2CacheService.queryStrategyLocation(loanLifeToken);
        if (null == strategyResp) {
            return true;
        }
        if (BooleanUtils.isFalse(strategyResp.isShow())) {
            return false;
        }
        if (CollectionUtils.isNotEmpty(strategyResp.getLendLocationBoList())) {
            //缓存的实时策略是是否包含
            boolean isContains = strategyResp.getLendLocationBoList().contains(location);
            if (BooleanUtils.isTrue(isContains)) {
                return true;
            }
            //兜底判断
            List<String> defaultLocationList = lendLocationDefaultList(loanLifeToken, lendType);
            return defaultLocationList.contains(location);
        }
        return true;
    }

    /**
     * 居住地策略化入口
     *
     * @param bizType       业务类型
     * @param assetBank     资方
     * @param lendType      借款类型
     * @param loanLifeToken 借款生命周期（可以为空）
     * @return LendLocationDto
     */
    public LendLocationDto lendLocationStrategy(Map<String, Object> params, String bizType, String assetBank, String lendType, String loanLifeToken) {
        LendLocationStrategyResp strategyResp;
        if (switchConfigService.timeBetterSwitch(SwitchConfigService.TB_LEND_LOCATION_STRATEGY)) {
            strategyResp = lendLocationByHengine(params);
        } else {
            //通过bizflow调用策略
            strategyResp = lendLocationRunBizFlow(params, ParameterThreadLocal.getUid(), loanLifeToken);
        }

        log.info("居住地策略返回:{}", JSON.toJSONString(strategyResp));
        //缓存策略
        lendV2CacheService.cacheStrategyLocation(loanLifeToken, strategyResp);
        LendLocationDto lendLocationDto = null;
        try {
            //处理返回
            lendLocationDto = conversionLendLocationDto(strategyResp, lendType, assetBank, bizType, loanLifeToken);
        } catch (Exception e) {
            log.info("借款居住地策略化-转化对客格式异常");
        }
        return lendLocationDto;
    }

    /**
     * 获取借款居住地by Hengine调用
     *
     * @param params 借款居住地策略调用参数
     * @return 借款居住地
     */
    private LendLocationStrategyResp lendLocationByHengine(Map<String, Object> params) {

        try {
            // 策略调用
            return decisionInvokeService.handleDecisionInvoke(params, LendLocationStrategyResp.class, HbLoandealConstants.LEND_LOCATION_STRATEGY);
        } catch (Exception e) {
            log.info("居住地heinge调用异常", e);
            return LendLocationStrategyResp.builder().isShow(true).build();
        }
    }


    /**
     * 居住地转化对客
     *
     * @param strategyResp 策略返回
     * @param lendType     借款类型（可以不传）
     * @param assetBank    资方code
     * @param bizType      业务类型
     * @return LendLocationDto
     */
    private LendLocationDto conversionLendLocationDto(LendLocationStrategyResp strategyResp, String lendType, String assetBank, String bizType, String loanLifeToken) {
        //策略正常返回空，走兜底
        if (null == strategyResp) {
            strategyResp = LendLocationStrategyResp.builder()
                    .isShow(true)
                    .lendLocationBoList(lendLocationDefaultList(loanLifeToken, lendType))
                    .build();
        }
        if (BooleanUtils.isFalse(strategyResp.isShow())) {
            return null;
        }
        List<String> lendLocationRespList = strategyResp.getLendLocationBoList();
        //策略返回需要展示，但是居住地列表为空，走兜底
        if (CollectionUtils.isEmpty(lendLocationRespList)) {
            strategyResp.setLendLocationBoList(lendLocationDefaultList(loanLifeToken, lendType));
        } else if (lendLocationRespList.stream().allMatch(x -> "".equals(x))) {
            strategyResp.setLendLocationBoList(lendLocationDefaultList(loanLifeToken, lendType));
        } else {
            //do nothing
        }
        Map<String, String> scriptConfig = configs.getLendLocationScriptConfig();
        String ruleKey = assetBank;
        if (StringUtils.isNotEmpty(lendType) && BooleanUtils.isFalse(LendTypeEnum.LOAN.name().equals(lendType))) {
            ruleKey = LendTypeEnum.PRELOAN.name();
        }
        List<LendLocationBo> lendLocationBoList = Lists.newArrayList();
        int index = 1;
        for (String location : strategyResp.getLendLocationBoList()) {
            LendLocationBo bo = new LendLocationBo();
            //构建selected
            if (location.equals(strategyResp.getSelectedLabel())) {
                bo.setSelected(true);
            } else {
                bo.setSelected(false);
            }
            //构建key
            Map<String, String> locationMap = Maps.newHashMap();
            locationMap.put(ruleKey, String.valueOf(index));
            bo.setKey(locationMap);
            //构建label
            bo.setLabel(location);
            //构建selectedContentDesc
            bo.setSelectedContentDesc(lendLocationHelper.convertLabelContent(location, scriptConfig));
            lendLocationBoList.add(bo);
            index++;
        }
        LendV2PageBo lendV2PageBo = lendLocationHelper.getLendPageConfigBo(bizType);

        //默认选中没有，兜底处理
        if (lendLocationBoList.stream().allMatch(x -> BooleanUtils.isFalse(x.isSelected()))) {
            lendLocationBoList.get(0).setSelected(true);
        }
        return LendLocationDto.builder()
                .lendLocationBoList(lendLocationBoList)
                .lendLocationDesc(scriptConfig.get(LEND_LOCATION_DESC))
                .defaultLocationContent(scriptConfig.get(DEFAULT_LOCATION_CONTENT))
                .lendLocationKey(lendV2PageBo.getLendLocationKey())
                .lendLocationNotice(lendV2PageBo.getLendLocationNotice())
                .build();
    }

    /**
     * 居住地bizFlow调用
     *
     * @param params sparkling 参数
     * @return LendLocationStrategyResp
     */
    public LendLocationStrategyResp lendLocationRunBizFlow(Map<String, Object> params, String uid, String loanLifeToken) {
        LendLocationStrategyResp strategyResp;
        try {
            BizFlowReq executeReq = new BizFlowReq<>();
            String bizSerial = UUID.randomUUID().toString();
            // 动态流程埋点
            hbloandealLoanMapService.commonTrackStrategy(uid, loanLifeToken, bizSerial);
            // 构建业务流初始化数据
            String bizKey = configs.getLendProcessBizFlow().get("lendLocationStrategyBizFlowKey");
            executeReq.setBizKey(bizKey);
            executeReq.setBizSerial(bizSerial);
            executeReq.setFacts(params);
            SystemPlanExecBo systemPlanExecBo = new SystemPlanExecBo();
            systemPlanExecBo.setBizSerial(executeReq.getBizSerial());
            systemPlanExecBo.setBizKey(configs.getLendProcessBizFlowV2().get(SwitchConfigService.LEND_LOCATION));
            systemPlanExecBo.setFacts(executeReq.getFacts());
            BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo);
            BizflowResp resp = bizSystemBo.getBizflowResp();
            if (null == resp) {
                return null;
            }
            strategyResp = JSON.parseObject(JSON.toJSONString(resp.getFacts().get("OUTPUT"), SerializerFeature.DisableCircularReferenceDetect), LendLocationStrategyResp.class);
        } catch (Exception e) {
            log.info("居住地bizFlow调用异常");
            strategyResp = LendLocationStrategyResp.builder().isShow(true).build();
        }
        return strategyResp;
    }

    /**
     * 构建策略参数（借款流程）
     *
     * @param loanLifeToken 主营借款生命周期
     * @param lendAmount    借款金额
     * @param stage         分期
     * @param repayWay      还款方式
     * @param assetBank     资方
     * @param assetId       资产
     * @param lendType      借款类型
     * @param bizType       业务类型
     * @return Map
     */
    public Map<String, Object> buildLendLocationSparklingParam(String loanLifeToken, Integer lendAmount, Integer stage, String repayWay, String assetBank, String assetId, String lendType, String bizType) {
        Map<String, Object> params = Maps.newHashMap();
        try {
            params.put("uid", ParameterThreadLocal.getUid());
            params.put("decision_req_bank", assetBank);
            params.put("decision_req_assetId", assetId);
            params.put("principle", lendAmount);
            params.put("stage", stage);
            // 极速三期逻辑
            if (HbloandealConstants.CONVENIENT_VERSION_V4.equals(lendV2CacheService.queryConvenientLendV2Version(loanLifeToken))) {
                params.put("scene", BizTypeTagCode.QUICK_LEND_V4.name());
            } else if (LendTypeEnum.PRELOAN.name().equals(lendType)) {
                params.put("scene", "preLoan");
            } else if (StringUtils.isNotEmpty(loanLifeToken)) {
                params.put("annualFeeRate", lendV2CacheService.queryCouponRate(loanLifeToken));
                String accountType = lendV2CacheService.getAccountType(loanLifeToken);
                params.put("scene", accountType);
            }
            params.put("repayWay", repayWay);
            params.put("borrowVersion", ParameterThreadLocal.getBorrowVersion());
            params.put("appVersion", ParameterThreadLocal.getIv());
            params.put("os", ParameterThreadLocal.getOs());
            params.put("channel", ParameterThreadLocal.getRequestChannel());
            params.put("bizType", bizType);
            //查询资方是否有指定省份
            if (specifiedAssetBank(assetBank)) {
                Map<String, List<String>> bankProvinceMap = Maps.newHashMap();
                List<String> specifiedAssetBank = configs.getSpecifiedAssetBank();
                if (CollectionUtils.isNotEmpty(specifiedAssetBank)) {
                    specifiedAssetBank.forEach(x ->
                            bankProvinceMap.put(x, assetBankLocationSparkling(ParameterThreadLocal.getUid(), assetBank, bizType))
                    );
                }
                params.put("hbloandeal_bank_province", bankProvinceMap);
            }
        } catch (Exception e) {
            log.info("构建策略参数-借款流程异常");
        }
        log.info("构建策略参数-借款流程:{}", JSON.toJSONString(params));
        return params;
    }

    private List<String> assetBankLocationSparkling(String uid, String assetBank, String bizType) {
        try {
            SupportAddressResp fundSupportAddress = bankGatewayProxyService.getFundSupportAddress(uid, assetBank);
            log.info("获取指定资方所在地,uid{},fundSupportAddress{},assetBank{}", uid, JSON.toJSONString(fundSupportAddress), assetBank);
            if (fundSupportAddress == null || CollectionUtils.isEmpty(fundSupportAddress.getSupplyAddressList())) {
                return new ArrayList<>();
            }
            return fundSupportAddress.getSupplyAddressList();
        } catch (Exception e) {
            log.error("获取指定资方所在地异常,uid{},bizType{},assetBank{}", uid, bizType, assetBank, e);
        }
        return new ArrayList<>();
    }

    /**
     * 居住地策略灰度统一管理（借款流程）
     *
     * @param loanLifeToken 主营借款生命周期
     * @param lendType      借款类型
     * @return boolean 返回true 则走策略
     */
    public boolean lendLocationGrayManage(String loanLifeToken, String lendType) {
        if (LendTypeEnum.PRELOAN.name().equals(lendType)) {
            return 1 == configs.getLendLocationStrategyPreLoanGray();
        }
        String accountType = "";
        try {
            accountType = lendV2CacheService.getAccountType(loanLifeToken);
        } catch (Exception e) {
            log.info("居住地策略灰度统一管理-获取轻重异常");
        }
        if (AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            return 1 == configs.getLendLocationStrategyLightGray();
        }
        if (AccountType.ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            return 1 == configs.getLendLocationStrategyHeavyGray();
        }
        return false;
    }

    /**
     * 居住地策略默认兜底列表
     *
     * @param loanLifeToken 主营借款生命周期(可以为空)
     * @param lendType      借款类型(可以为空)
     * @return boolean 返回true 则走策略
     */
    public List<String> lendLocationDefaultList(String loanLifeToken, String lendType) {
        List<String> result = Lists.newArrayList();
        LendLocationStrategyDefault strategyDefault = configs.getLendLocationStrategyDefaultList();
        if (null == strategyDefault) {
            return result;
        }
        if (LendTypeEnum.PRELOAN.name().equals(lendType)) {
            return strategyDefault.getHeavyPreLoanHomePageList();
        }
        String accountType = "";
        try {
            if (StringUtils.isNotEmpty(loanLifeToken)) {
                accountType = lendV2CacheService.getAccountType(loanLifeToken);
            }
        } catch (Exception e) {
            log.info("居住地策略灰度统一管理-获取轻重异常");
        }
        if (AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            return strategyDefault.getLightList();
        }
        if (AccountType.ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            return strategyDefault.getHeavyPreLoanHomePageList();
        }
        return strategyDefault.getDefaultList();
    }

    public boolean specifiedAssetBank(String assetBank) {
        List<String> specifiedAssetBank = configs.getSpecifiedAssetBank();
        return specifiedAssetBank.contains(assetBank);
    }
}
