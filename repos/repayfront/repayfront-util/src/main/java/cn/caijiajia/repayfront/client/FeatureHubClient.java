package cn.caijiajia.repayfront.client;

import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.featurehub.common.resp.FeatureValueResp;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.service.FeatureIdTypeService;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import cn.caijiajia.repayfront.common.constant.SmartFunSwitchCode;
import cn.caijiajia.repayfront.configuration.ConfigSmartFunctions;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.ConfigsFunction;
import cn.caijiajia.repayfront.configuration.dto.ClaimPayoffKeyResultMapping;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 特征平台客户端
 * <p>
 * 该类封装了与特征平台（FeatureHub）交互的各种方法，主要功能包括：
 * <ul>
 *   <li>查询分期结清状态标签</li>
 *   <li>计算债转结清状态</li>
 *   <li>通过UID获取用户特征标签</li>
 *   <li>支持新老特征平台灰度切换</li>
 * </ul>
 * 具备熔断降级机制，当特征平台异常时自动降级保护。
 * </p>
 *
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/5/24
 */
@Component
@Slf4j
public class FeatureHubClient {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    @Autowired
    private ConfigSmartFunctions configSmartFunctions;

    @Autowired
    private Configs configs;
    @Autowired
    private ConfigsFunction configsFunction;

    @Autowired
    private FeatureQueryApiService featureQueryApiService;


    @Autowired
    private FeatureIdTypeService featureIdTypeService;

    // 对资分期结清即时标签key
    private static final String FEATURE_KEY = "clc_stg_pln_pay_off_flg";
    // 分期主题类型
    private static final String ID_TYPE = "STG_PLN_NO";
    // 对资分期结清的结果值
    private static final String PAY_OFF_RESULT = "1";
    // uid主题类型
    private static final String UID_TYPE = "UID";

    /**
     * 熔断降级时调用标签返回固定内容 {"message":"fallBack"}
     * 当前熔断请求阈值是 5，保护时间为 60 秒，策略为：
     * 1.平均响应时间大于 5000 毫秒
     * 2.滑动窗口异常比例大于 1%（包含5xx、其他异常）
     * 3.最近1分钟异常次数大于 5 次（包含5xx、其他异常）
     */
    private static final String FallBack = "fallBack";


    /**
     * 通过标签判断当前分期是否结清
     * <p>
     * 根据灰度配置选择新老特征平台查询分期结清标签。
     * 支持灰度切换，当新特征平台灰度开启时使用新逻辑，否则使用老逻辑。
     * </p>
     *
     * @param uid    用户ID，用于灰度判断
     * @param planNo 分期号
     * @return Boolean 分期结清状态：true-已结清，false-未结清，null-标签值为空或触发降级
     */
    public Boolean getCurrentStagePayOffFlag(String uid,String planNo) {
        //新逻辑
        if(configsFunction.checkFeatureQueryGray(uid)){
            Map<String, String> featureValueMap = getFeatureValue(planNo, ID_TYPE, Lists.newArrayList(FEATURE_KEY));
            String featureValue = featureValueMap.get(FEATURE_KEY);
            if(StringUtils.isBlank(featureValue)){
                return null;
            }
            if(PAY_OFF_RESULT.equals(featureValue)){
                return true;
            }
            return false;
        }
        //老逻辑
        String featureResult = getValue(planNo, ID_TYPE, FEATURE_KEY);
        if (StringUtils.isBlank(featureResult) || FallBack.equals(featureResult)) {
            return null;
        } else if (PAY_OFF_RESULT.equals(featureResult)) {
            return true;
        } else {
            return false;
        }
    }


    /**
     * 获取特征标签值（新特征平台）
     * <p>
     * 调用新版特征查询服务获取指定特征标签的值。
     * 支持批量查询多个特征标签。
     * </p>
     *
     * @param identifier     特征维度值（如分期号、UID等）
     * @param idType         特征主题类型（如STG_PLN_NO、UID等）
     * @param featureKeyList 特征标签key列表
     * @return Map<featureKey, featureValue> 特征标签键值对，查询失败返回空Map
     */
    public Map<String, String> getFeatureValue(String identifier, String idType, List<String> featureKeyList) {
        Map<String, String> fetureValueMap = Maps.newHashMap();
        try {
            Map<String, Object> param = Maps.newHashMap();
            param.put(featureIdTypeService.valueOf(idType).getObtainField(),identifier);
            FetchFeatureReq req = FetchFeatureReq.builder()
                    .callerInfo(CallerInfoReq.builder()
                            .callerType(CallerTypeEnum.SYSTEM)
                            .callerStatus(CallerStatusEnum.NORMAL_RUN)
                            .build())
                    .featureKeyList(featureKeyList)
                    .bizSerial(UUID.randomUUID().toString())
                    .param(param)
                    .build();
            Map<String, FetchFeatureResultResp> respMap = featureQueryApiService.fetchFeatureValues(req);


            featureKeyList.forEach(featureKey -> {
                FetchFeatureResultResp resp = respMap.get(featureKey);
                if(resp.isSuccessInclude21000() && resp.getResult() != null){
                    fetureValueMap.put(featureKey,resp.getResult().toString());
                }
            });
            log.debug("查询新特征平台,返回结果:{}", JSON.toJSONString(fetureValueMap));
        } catch (Exception e){
            log.warn("查询新特征平台,返回异常,featureKey:{},错误信息:{}", JSON.toJSONString(featureKeyList), e.getMessage());
        }
        return fetureValueMap;
    }

    /**
     * 计算分期列表的债转结清状态
     * <p>
     * 根据灰度配置和业务规则判断分期列表是否已债转或结清。
     * 支持两种计算模式：
     * <ul>
     *   <li>结清模式（calcPayoff=true）：所有分期都结清时返回true</li>
     *   <li>债转模式（calcPayoff=false）：任一分期债转即返回true</li>
     * </ul>
     * </p>
     *
     * @param bank               资方编码
     * @param assetsAttribute    资产属性
     * @param stagePlanList      分期列表
     * @param smartFunSwitchCode 智能功能开关编码
     * @param calcPayoff         是否计算结清状态：true-计算结清，false-计算债转
     * @return Boolean true-已结清/已债转，false-未结清/未债转，null-标签降级返回null
     */
    public Boolean calcClaimPayoff(String bank, String assetsAttribute, List<BankStagePlanBo> stagePlanList, SmartFunSwitchCode smartFunSwitchCode, boolean calcPayoff) {
        if (calcPayoff) {
            Optional<BankStagePlanBo> planBo = stagePlanList.stream().filter(plan -> BooleanUtils.isNotTrue(calcClaimPayoff(bank, assetsAttribute, plan, smartFunSwitchCode, true))).findAny();
            if (planBo.isPresent()) {
                LOGGER.warn(null, LogPayLoad.of("前序还款资方暂未入账成功", planBo.get()));
                return false;
            }
            return true;
        }
        Set<Boolean> claimResultSet = stagePlanList.stream().map(plan -> calcClaimPayoff(bank, assetsAttribute, plan, smartFunSwitchCode, false)).collect(Collectors.toSet());
        if (claimResultSet.stream().allMatch(Objects::isNull)) {
            //如果标签获取触发降级保护，且保护时返回值为null，已和业务约定在债转前、后相应规则打开时予以正常拦截，向调用处返回null，方便具体判断时随机就变
            return null;
        }
        return claimResultSet.stream().anyMatch(claimResult -> BooleanUtils.isTrue(claimResult));
    }

    /**
     * 计算单个分期的债转结清状态
     * <p>
     * 根据灰度配置和资产属性判断单个分期是否已债转或结清。
     * 优先使用特征标签判断，未开启标签时降级使用资方返回的状态字段。
     * </p>
     *
     * @param bank               资方编码
     * @param assetsAttribute    资产属性
     * @param stagePlanBo        分期计划业务对象
     * @param smartFunSwitchCode 智能功能开关编码
     * @param calcPayoff         是否计算结清状态：true-计算结清，false-计算债转
     * @return Boolean true-已结清/已债转，false-未结清/未债转，null-标签降级返回null
     */
    public Boolean calcClaimPayoff(String bank, String assetsAttribute, BankStagePlanBo stagePlanBo, SmartFunSwitchCode smartFunSwitchCode, boolean calcPayoff) {
        ClaimPayoffKeyResultMapping keyConfig = configs.getFeatureHubKeyMap().get(String.join("-", smartFunSwitchCode.getFunSwitch().getFunName(), assetsAttribute));
        if (keyConfig != null && keyConfig.isEnable() && (CollectionUtils.isEmpty(keyConfig.getBankList()) || keyConfig.getBankList().contains(bank)) && configSmartFunctions.isSwitchOn(smartFunSwitchCode, stagePlanBo.getStagePlanNo())) {
            //------走标签逻辑-------
            String claimFlag = getValue(stagePlanBo.getStagePlanNo(), keyConfig.getIdType(), keyConfig.getFeatureKey());
            if (FallBack.equals(claimFlag)) {
                log.warn("已触发熔断降级策略。分期号：{}，标签主题：{}，标签：{}", stagePlanBo.getStagePlanNo(), keyConfig.getIdType(), keyConfig.getFeatureKey());
            }
            //根据结果映射找到相应的结果
            return keyConfig.getResultMapping().get(String.valueOf(claimFlag));
        } else {
            //-------不走标签逻辑--------
            if (calcPayoff) {
                //资方没有返回结清状态，当前规则的还款检查放行
                return "PAY_OFF".equals(StringUtils.defaultIfBlank(stagePlanBo.getFundStatus(), "PAY_OFF"));
            } else {
                //资方没有返回债转标记，过渡标签阶段判断保持不变，视为债转前
                return BooleanUtils.isTrue(stagePlanBo.getIsClaim());
            }
        }
    }

    /**
     * 获取单个特征标签值（老特征平台）
     * <p>
     * 调用老版特征平台接口获取指定特征标签的值。
     * 支持熔断降级机制，当触发降级时返回"fallBack"标识。
     * </p>
     *
     * @param identifier 特征维度值（如分期号、UID等）
     * @param idType     特征主题类型（如STG_PLN_NO、UID等）
     * @param featureKey 特征标签key
     * @return String 特征标签值，查询失败返回null，触发降级返回"fallBack"
     */
    public String getValue(String identifier, String idType, String featureKey) {
        try {
            FeatureValueReq featureValueReq = new FeatureValueReq();
            featureValueReq.setFeatureList(featureKey);
            featureValueReq.setIdentifier(identifier);
            featureValueReq.setIdType(idType);
            String result = httpClientServiceTemplate.doPostJson("featurehub", "/featurehub/feature-values", JSON.toJSONString(featureValueReq), null, null);
            if (StringUtils.isBlank(result)) {
                log.warn("获取标签平台输入项未返回：req：{}, resp：{}", JSON.toJSONString(featureValueReq), result);
                return null;
            }
            FeatureValueResp featureValueResp = JSON.parseObject(result, FeatureValueResp.class);

            if (featureValueResp == null || (featureValueResp.getCode() != null && featureValueResp.getCode() != 0)) {
                log.warn("获取标签平台输入项异常：req：{}, resp：{}", JSON.toJSONString(featureValueReq), result);
                return null;
            }
            if (FallBack.equals(featureValueResp.getMessage())) {
                return FallBack;
            }

            if (featureValueResp.getData() != null && featureValueResp.getData().size() > 0) {
                List<Map<String, String>> dataMapList = featureValueResp.getData();
                Map<String, Object> featureDataMap = Maps.newHashMap();
                for (Map map : dataMapList) {
                    featureDataMap.putAll(map);
                }
                Object value = featureDataMap.get(featureKey);
                if (value != null && StringUtils.isNotBlank(value.toString())) {
                    return value.toString();
                }
            }
        } catch (HttpClientException e) {
            ErrorResponse errorResponse = e.getErrorResponse();
            if (errorResponse != null && FallBack.equals(errorResponse.getMessage())) {
                return FallBack;
            }
        } catch (Exception e) {
            log.warn("获取标签平台输入项异常：identifier：{}, featureKey：{}", identifier, featureKey, e);
        }
        return null;
    }



    /**
     * 根据UID获取特征标签
     * <p>
     * 根据灰度配置选择新老特征平台查询用户特征标签。
     * 支持批量查询多个特征标签。
     * </p>
     *
     * @param uid            用户ID
     * @param featureKeyList 特征标签key列表
     * @return Map<featureKey, featureValue> 特征标签键值对，查询失败返回空Map
     */
    public Map<String,String> getFeatureLableByUid(String uid,List<String> featureKeyList) {
        //新逻辑
        if(configsFunction.checkFeatureQueryGray(uid)){
            return getFeatureValue(uid, UID_TYPE, featureKeyList);
        }
        //老逻辑
        return getValueList(uid, UID_TYPE, featureKeyList);
    }

    /**
     * 批量获取特征标签值（老特征平台）
     * <p>
     * 调用老版特征平台接口批量获取多个特征标签的值。
     * 支持熔断降级机制，当触发降级时返回空Map。
     * </p>
     *
     * @param identifier     特征维度值（如分期号、UID等）
     * @param idType         特征主题类型（如STG_PLN_NO、UID等）
     * @param featureKeyList 特征标签key列表
     * @return Map<featureKey, featureValue> 特征标签键值对，查询失败返回空Map
     */
    public Map<String,String> getValueList(String identifier, String idType, List<String> featureKeyList) {
        try {
            FeatureValueReq featureValueReq = new FeatureValueReq();
            featureValueReq.setFeatureList(String.join(",", featureKeyList));
            featureValueReq.setIdentifier(identifier);
            featureValueReq.setIdType(idType);
            String result = httpClientServiceTemplate.doPostJson("featurehub", "/featurehub/feature-values", JSON.toJSONString(featureValueReq), null, null);
            if (StringUtils.isBlank(result)) {
                log.warn("获取标签平台输入项未返回：req：{}, resp：{}", JSON.toJSONString(featureValueReq), result);
                return Maps.newHashMap();
            }
            FeatureValueResp featureValueResp = JSON.parseObject(result, FeatureValueResp.class);

            if (featureValueResp == null || (featureValueResp.getCode() != null && featureValueResp.getCode() != 0)) {
                log.warn("获取标签平台输入项异常：req：{}, resp：{}", JSON.toJSONString(featureValueReq), result);
                return Maps.newHashMap();
            }
            if (FallBack.equals(featureValueResp.getMessage())) {
                return Maps.newHashMap();
            }

            if (featureValueResp.getData() != null && featureValueResp.getData().size() > 0) {
                List<Map<String, String>> dataMapList = featureValueResp.getData();
                Map<String, Object> featureDataMap = Maps.newHashMap();
                for (Map<String, String> map : dataMapList) {
                    featureDataMap.putAll(map);
                }
                HashMap<String, String> resultMap = Maps.newHashMap();
                featureKeyList.forEach(featureKey -> {
                    Object value = featureDataMap.get(featureKey);
                    if (value != null && StringUtils.isNotBlank(value.toString())) {
                        resultMap.put(featureKey,value.toString());
                    }
                });
                return resultMap;
            }
        } catch (HttpClientException e) {
            ErrorResponse errorResponse = e.getErrorResponse();
            if (errorResponse != null && FallBack.equals(errorResponse.getMessage())) {
                return Maps.newHashMap();
            }
        } catch (Exception e) {
            log.warn("获取标签平台输入项异常：identifier：{}, featureKey：{}", identifier, featureKeyList.get(0), e);
        }
        return Maps.newHashMap();
    }
}
