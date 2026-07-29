
package cn.caijiajia.fundcore.service.fundcore.obtaindata.impl;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainDateExpressionBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.bo.obtaindata.TemplateAndParamKey;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.BankSupportEnum;
import cn.caijiajia.fundcore.enums.FetchEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.GrayReleaseService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SpringHelper;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.FundStandardObtainDataService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.ObtaionNullDataException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimaps;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.BeansException;
import org.springframework.beans.InvalidPropertyException;
import org.springframework.beans.PropertyAccessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.spel.SpelEvaluationException;
import org.springframework.expression.spel.SpelMessage;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 体系取数Service
 *
 * @Author wangjingyuan
 * @Date 2019-05-13 16:31
 * @Version 1.0
 **/
@Slf4j
@Service
public class ObtainDataFlowService implements IObtainDataService {
    private static final String AGGREGATE_PREFIX = "data";

    private ConcurrentMap<String, ObtainDateVerifier> verifierConcurrentMap = new ConcurrentHashMap<>();

    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private SpringHelper springHelper;

    @Autowired
    private GrayReleaseService grayReleaseService;

    @Autowired
    private FundStandardObtainDataService fundStandardObtainDataService;

    /**
     * 体系化取数（支持灰度）
     *
     * @param bank 银行/资金方标识
     * @param obtainType 取数类型
     * @param initParams 初始化参数
     * @return 取数结果
     */
    @Override
    public JSONObject obtainData(String bank, ObtainTypeEnum obtainType, Map<String, Object> initParams) {
        // 从initParams中提取uid和assetId（如果存在）
        String uid = extractParam(initParams, "uid");
        String assetId = extractParam(initParams, "assetId");

        // 使用灰度发布服务控制新老取数逻辑切换
        return grayReleaseService.execute(uid, bank, assetId,
                () -> obtainDataOldFlow(bank, obtainType, initParams),
                () -> obtainDataNewFlow(bank, obtainType, initParams),
                "老流程特征取数-" + obtainType.name());
    }

    /**
     * 旧版取数逻辑 - 基于业务流
     *
     * @param bank 银行编码
     * @param obtainType 取数类型
     * @param initParams 初始化参数
     * @return 取数结果
     */
    @Deprecated
    public JSONObject obtainDataOldFlow(String bank, ObtainTypeEnum obtainType, Map<String, Object> initParams) {
        BizFlowReq<ObtainDataBo> executeReq = new BizFlowReq<>();
        // fundcore_obtain_data
        String bsKey = configs.getObtainDataBizFlow();
        executeReq.setBizKey(bsKey);
        executeReq.setBizSerial(UUID.randomUUID().toString());
        // 数据输入项，与远程决策有关
        Map<String, Object> facts = Maps.newHashMap();
        executeReq.setFacts(facts);

        // 请求参数及处理过程中获取的参数
        List<TemplateAndParamKey> tmpls = configs.getObtainDataConfig().get(bank + "/" + obtainType);
        if (CollectionUtils.isEmpty(tmpls)) {
            tmpls = configs.getObtainDataConfig().get(BankSupportEnum.DEFAULT + "/" + obtainType);
        }
        if (CollectionUtils.isEmpty(tmpls)) {
            log.warn("未找到取数配置, bank={}, obtainType={}", bank, obtainType);
            return new JSONObject();
        }

        ObtainDataBo obtainData = ObtainDataBo.builder()
                .bank(bank)
                .obtainType(obtainType)
                .tmplAndParamKey(tmpls)
                .params(initParams)
                .build();
        executeReq.setRequestParam(obtainData);

        // 执行业务流取数
        BizflowResp<ObtainDataBo> resp = bizFlowFactory.syncRunBizFlow(
                executeReq.getBizKey(),
                executeReq.getBizSerial(),
                executeReq.getFacts(),
                executeReq.getRequestParam());

        BizFlowStatus respStatus = resp.getResult();
        if (respStatus == BizFlowStatus.SUCCESS) {
            return resp.getRequestParam().getData();
        }
        throw new CjjClientException(ErrorResponse.OBTAIN_DATA_ERROR_CODE, ErrorResponse.OBTAIN_DATA_ERROR_MSG);
    }

    /**
     * 新版取数逻辑 - 基于标准化配置
     *
     * @param bank 银行编码
     * @param obtainType 取数类型
     * @param initParams 初始化参数
     * @return 取数结果
     */
    private JSONObject obtainDataNewFlow(String bank, ObtainTypeEnum obtainType, Map<String, Object> initParams) {
        // 获取新版标准化取数配置
        JSONObject obtainConfigRelate = configs.getObtainConfigRelate().get(obtainType.name());

        // 配置不存在时的容错处理
        if (obtainConfigRelate == null) {
            // 请求参数及处理过程中获取的参数
            List<TemplateAndParamKey> tmpls = configs.getObtainDataConfig().get(bank + "/" + obtainType);
            if (CollectionUtils.isEmpty(tmpls)) {
                tmpls = configs.getObtainDataConfig().get(BankSupportEnum.DEFAULT + "/" + obtainType);
            }
            if (CollectionUtils.isEmpty(tmpls)) {
                return new JSONObject();
            }
            log.error("体系化取数未找到新版取数配置, bank={}, obtainType={}, 旧版逻辑为:{}", bank, obtainType, JSONObject.toJSONString(tmpls));
            return null;
        }

        // 使用标准取数服务
        return fundStandardObtainDataService.standardObtainData(obtainConfigRelate,
                cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo.builder()
                        .uid(extractParam(initParams, "uid"))
                        .cardNo(extractParam(initParams, "cardNo"))
                        .bank(bank)
                        .assetId(extractParam(initParams, "assetId"))
                        .lendAmount(extractIntParam(initParams, "amount"))
                        .shareGroup(extractParam(initParams, "shareGroup"))
                        .bizSerial(extractParam(initParams, "bizSerial"))
                        .orderNo(extractParam(initParams, "orderNo"))
                        .stageNos(extractListParam(initParams, "stageNos"))
                        .stageNoList(extractListParam(initParams, "stageNos"))
                        .build());
    }

    /**
     * 从Map中提取字符串参数
     *
     * @param params 参数Map
     * @param key 参数key
     * @return 参数值，不存在返回null
     */
    private String extractParam(Map<String, Object> params, String key) {
        if (params == null || !params.containsKey(key)) {
            return null;
        }
        Object value = params.get(key);
        return value != null ? value.toString() : null;
    }

    /**
     * 从Map中提取整数参数
     *
     * @param params 参数Map
     * @param key 参数key
     * @return 参数值，不存在返回null
     */
    private Integer extractIntParam(Map<String, Object> params, String key) {
        if (params == null || !params.containsKey(key)) {
            return null;
        }
        Object value = params.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            log.warn("无法将参数{}的值{}转换为Integer", key, value);
            return null;
        }
    }

    /**
     * 从Map中提取List参数
     *
     * @param params 参数Map
     * @param key 参数key
     * @return 参数值，不存在返回null
     */
    private List<Integer> extractListParam(Map<String, Object> params, String key) {
        if (params == null || !params.containsKey(key)) {
            return null;
        }
        Object value = params.get(key);
        if (value instanceof List) {
            return (List<Integer>) value;
        }
        return null;
    }

    private BizFlowReq<ObtainDataBo> buildExecuteReq(String bank, ObtainTypeEnum obtainType, List<TemplateAndParamKey> templateAndParamKeys, Map<String, Object> initParams) {
        BizFlowReq<ObtainDataBo> executeReq = new BizFlowReq<>();
        // fundcore_obtain_data
        String bsKey = configs.getObtainDataBizFlow();
        executeReq.setBizKey(bsKey);
        executeReq.setBizSerial(UUID.randomUUID().toString());
        // 数据输入项，与远程决策有关
        Map<String, Object> facts = Maps.newHashMap();
        executeReq.setFacts(facts);

        // fundcore_obtain_data， 涉及三个process.obtainDataStartProcess、obtainDataDecisionProcess、obtainDataProcess
        ObtainDataBo obtainData = ObtainDataBo.builder().bank(bank).obtainType(obtainType).tmplAndParamKey(templateAndParamKeys).params(initParams).build();
        executeReq.setRequestParam(obtainData);

        return executeReq;
    }

    @Override
    public JSONObject obtainData(String bank, List<TemplateAndParamKey> templateAndParamKeys, ObtainTypeEnum obtainType, Map<String, Object> initParams) {
        if (CollectionUtils.isEmpty(templateAndParamKeys)) {
            return new JSONObject();
        }

        return obtainDataOld(bank, templateAndParamKeys, obtainType, initParams);
    }

    /**
     * 旧的取数逻辑，使用业务流串联取数，后续可删除
     *
     * @param bank 银行编码
     * @param templateAndParamKeys
     * @param obtainType
     * @param initParams
     * @return
     */
    @Deprecated
    public JSONObject obtainDataOld(String bank, List<TemplateAndParamKey> templateAndParamKeys, ObtainTypeEnum obtainType, Map<String, Object> initParams) {
        List<TemplateAndParamKey> tempKey = new ArrayList<>();
        tempKey.addAll(templateAndParamKeys);
        BizFlowReq<ObtainDataBo> executeReq = buildExecuteReq(bank, obtainType, tempKey, initParams);
        // todo 这边是无状态业务流
        BizflowResp<ObtainDataBo> resp = bizFlowFactory.syncRunBizFlow(executeReq.getBizKey(), executeReq.getBizSerial(), executeReq.getFacts(), executeReq.getRequestParam());
        BizFlowStatus respStatus = resp.getResult();
        if (respStatus == BizFlowStatus.SUCCESS) {
            return resp.getRequestParam().getData();
        }
        throw new CjjClientException(ErrorResponse.OBTAIN_DATA_ERROR_CODE, ErrorResponse.OBTAIN_DATA_ERROR_MSG);
    }

    @Override
    public JSONObject obtainDate(String bank, ObtainTypeEnum obtainTypeEnum, Object processObject) {
        ObtainParamBo obtainParamBo = convertToObtainParamBo(processObject, bank);
        return grayReleaseService.execute(obtainParamBo == null ? "无" : obtainParamBo.getUid(), bank,
                () -> obtainDataBySpelOld(bank, obtainTypeEnum, processObject),
                () -> obtainDataBySpelNew(bank, obtainTypeEnum, obtainParamBo),
                "根据SPEL表达式获取数据-" + obtainTypeEnum.name());
    }

    /**
     * 新版取数逻辑，使用标准取数服务
     * @param bank 银行编码
     * @param obtainTypeEnum 取数类型枚举
     * @param obtainParamBo 处理对象
     * @return 取数结果（JSONObject格式）
     */
    private JSONObject obtainDataBySpelNew(String bank, ObtainTypeEnum obtainTypeEnum, ObtainParamBo obtainParamBo) {
        // 获取新版标准化取数配置
        JSONObject obtainConfigRelate = configs.getObtainConfigRelate().get(obtainTypeEnum.name());
        // 配置不存在时的容错处理
        if (obtainConfigRelate == null) {
            String key = bank + "/" + obtainTypeEnum;
            List<ObtainDateExpressionBo> obtainDateExpressionBos = configs.getObtainDataBySelfConfig().get(key);
            if (CollectionUtils.isEmpty(obtainDateExpressionBos)) {
                return null;
            }
            log.error("SPEL 未找到新版取数配置, 旧版取数配置存在:{}，bank={}, obtainType={}", JSONObject.toJSONString(obtainDateExpressionBos), bank, obtainTypeEnum);
            return null;
        }

        // 使用标准取数服务
        return fundStandardObtainDataService.standardObtainData(obtainConfigRelate, obtainParamBo);
    }

    /**
     * 将processObject转换为ObtainParamBo（使用JSONObject方式）
     *
     * @param processObject 处理对象（如LendTransBo、RepayTransBo等）
     * @param bank 资方标识
     * @return ObtainParamBo对象
     */
    private ObtainParamBo convertToObtainParamBo(Object processObject, String bank) {
        if (processObject == null) {
            return ObtainParamBo.builder()
                    .bank(bank)
                    .build();
        }

        try {
            // 将processObject转换为JSONObject
            JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(processObject));

            // 提取参数，支持多层级结构
            String uid = extractFromJson(jsonObject, "uid", "lendForm.uid", "repayReq.uid");
            String cardNo = extractFromJson(jsonObject, "cardNo", "lendCardNo", "lendForm.cardNo", "repayReq.cardNo");
            String assetId = extractFromJson(jsonObject, "assetId", "lendForm.assetId", "repayReq.assetId");
            String shareGroup = extractFromJson(jsonObject, "shareGroup");
            String orderNo = extractFromJson(jsonObject, "orderNo", "stageOrderNo");
            String bizSerial = extractFromJson(jsonObject, "bizSerial");
            List<Integer> stageNoList = null;
            if (jsonObject.containsKey("stageNoList")) {
                stageNoList = jsonObject.getJSONArray("stageNoList").toJavaList(Integer.class);
            }

            return ObtainParamBo.builder()
                    .uid(uid)
                    .cardNo(cardNo)
                    .bank(bank)
                    .assetId(assetId)
                    .orderNo(orderNo)
                    .shareGroup(shareGroup)
                    .stageNoList(stageNoList)
                    .bizSerial(bizSerial)
                    .build();
        } catch (Exception e) {
            log.warn("从processObject转换为ObtainParamBo失败, processObjectType={}, 使用默认值",
                    processObject.getClass().getSimpleName(), e);
            return ObtainParamBo.builder()
                    .bank(bank)
                    .build();
        }
    }

    /**
     * 从JSONObject中提取字符串参数（支持嵌套路径）
     *
     * @param jsonObject JSON对象
     * @param paths 可能的属性路径（如 "uid", "lendForm.uid"）
     * @return 参数值，提取失败返回null
     */
    private String extractFromJson(JSONObject jsonObject, String... paths) {
        for (String path : paths) {
            try {
                if (path.contains(".")) {
                    // 处理嵌套路径，如 "lendForm.uid"
                    String[] parts = path.split("\\.");
                    JSONObject current = jsonObject;
                    for (int i = 0; i < parts.length - 1; i++) {
                        current = current.getJSONObject(parts[i]);
                        if (current == null) break;
                    }
                    if (current != null) {
                        String value = current.getString(parts[parts.length - 1]);
                        if (value != null) {
                            return value;
                        }
                    }
                } else {
                    // 直接获取
                    String value = jsonObject.getString(path);
                    if (value != null) {
                        return value;
                    }
                }
            } catch (Exception e) {
                // 继续尝试下一个路径
            }
        }
        return null;
    }

    /**
     * 旧版取数逻辑，使用Spel表达式
     * @param bank 银行编码
     * @param obtainTypeEnum 取数类型枚举
     * @param processObject 处理对象（如LendTransBo、RepayTransBo等）
     * @return 取数结果（JSONObject格式）
     */
    @Deprecated
    private JSONObject obtainDataBySpelOld(String bank, ObtainTypeEnum obtainTypeEnum, Object processObject) {
        String key = bank + "/" + obtainTypeEnum;
        List<ObtainDateExpressionBo> obtainDateExpressionBos = configs.getObtainDataBySelfConfig().get(key);
        if (CollectionUtils.isEmpty(obtainDateExpressionBos)) {
            return null;
        }
        return obtainData(key, obtainDateExpressionBos, obtainTypeEnum, processObject);
    }

    @Override
    public JSONObject obtainData(List<ObtainDateExpressionBo> obtainDateExpressionBos, Object processObject) {
        // 这边使用的只有两个地方，在源头已经做了新逻辑取数的优化，这边无需改动
        return obtainData(null, obtainDateExpressionBos, null, processObject);
    }

    @Deprecated
    public JSONObject obtainData(String key, List<ObtainDateExpressionBo> obtainDateExpressionBos, ObtainTypeEnum obtainTypeEnum, Object processObject) {
        ImmutableListMultimap<FetchEnum, ObtainDateExpressionBo> index = Multimaps.index(obtainDateExpressionBos, ObtainDateExpressionBo::getFetchEnum);
        JSONObject data = new JSONObject();
        data.put("checkList", new JSONObject());
        BeanWrapperImpl beanWrapper = new BeanWrapperImpl();
        AggregateObject aggregate = getAggregate(processObject);
        String prefix = "";
        if (aggregate != null) {
            beanWrapper.setBeanInstance(aggregate);
            prefix = AGGREGATE_PREFIX;
        } else {
            beanWrapper.setBeanInstance(processObject);
        }
        String finalPrefix = prefix;
        index.keySet().forEach(fetchEnum -> {
            switch (fetchEnum) {
                case SELF:
                    obtainSelf(beanWrapper, index.get(fetchEnum), data, finalPrefix);
                    break;
                case SPEL:
                    obtainEl(index.get(fetchEnum), data, processObject);
                    break;
                case OBTAIN:
                    obtain(DbKeyThreadlocalStore.getBankThreadLocal(), obtainTypeEnum, data, finalPrefix, beanWrapper, index.get(fetchEnum));
                    break;
                case CONSTANT:
                    obtainConstant(index.get(fetchEnum), data);
                    break;
                default:
            }
        });
        JSONObject checkList = (JSONObject) data.remove("checkList");
        //进行校验
        if (CollectionUtils.isNotEmpty(checkList.values())) {
            if (verifierConcurrentMap.containsKey(key)) {
                verifierConcurrentMap.get(key).exchangeVerifier(checkList).verify(data);

            } else {
                JavaBeanObtainVerifier javaBeanObtainVerifier = new JavaBeanObtainVerifier(checkList);
                verifierConcurrentMap.putIfAbsent(key, javaBeanObtainVerifier);
                javaBeanObtainVerifier.verify(data);
            }
        }
        return data;
    }

    private void obtainConstant(ImmutableList<ObtainDateExpressionBo> obtainDateExpressionBos, JSONObject data) {
        obtainDateExpressionBos.forEach(bo -> {
            data.put(bo.getOutputKey(), bo.getInputKey());
        });
    }


    private void obtainSelf(BeanWrapperImpl beanWrapper, List<ObtainDateExpressionBo> obtainDateExpressionBos, JSONObject data, String prefix) {
        obtainDateExpressionBos.forEach(source -> {
            try {
                data.put(source.getOutputKey(), beanWrapper.getPropertyValue(prefix + source.getInputKey()));
                if (CollectionUtils.isNotEmpty(source.getCheckList())) {
                    data.getJSONObject("checkList").put(source.getOutputKey(), source.getCheckList());
                }
            } catch (BeansException e) {
                if (Boolean.TRUE.equals(source.getExist()) && e instanceof InvalidPropertyException || e instanceof PropertyAccessException) {
                    throw new ObtaionNullDataException("无法获取对应属性 可能某个参数为null 参数=" + source.getInputKey() + "实例对象的类型为=" + beanWrapper.getWrappedInstance().getClass().getSimpleName(), e, source.getInputKey());
                } else {
                    throw new IllegalStateException("无法获取对应属性 可能某个参数为null 参数=" + source.getInputKey() + "实例对象的类型为=" + beanWrapper.getWrappedInstance().getClass().getSimpleName(), e);
                }
            }
        });
    }

    private void obtainEl(List<ObtainDateExpressionBo> obtainDateExpressionBos, JSONObject data, Object processObject) {
        obtainDateExpressionBos.forEach(source -> {
            try {
                data.put(source.getOutputKey(), springHelper.request(source.getInputKey(), processObject));
                if (CollectionUtils.isNotEmpty(source.getCheckList())) {
                    data.getJSONObject("checkList").put(source.getOutputKey(), source.getCheckList());
                }
            } catch (SpelEvaluationException e) {
                if (Boolean.TRUE.equals(source.getExist()) && SpelMessage.METHOD_CALL_ON_NULL_OBJECT_NOT_ALLOWED.equals(e.getMessageCode())) {
                    throw new ObtaionNullDataException("无法获取对应属性 可能某个参数为null 参数=" + source.getInputKey(), e, source.getOutputKey());
                }
            }

        });
    }

    private void obtain(String bank, ObtainTypeEnum obtainType, JSONObject data, String prefix, BeanWrapperImpl beanWrapper, List<ObtainDateExpressionBo> obtainDateExpressionBos) {
        Map<String, Object> stringObjectMap = obtainParams(beanWrapper, obtainDateExpressionBos, prefix);
        JSONObject jsonObject = obtainData(bank, obtainType, stringObjectMap);
        obtainDateExpressionBos.forEach(source -> {
            if (CollectionUtils.isNotEmpty(source.getCheckList())) {
                data.getJSONObject("checkList").put(source.getOutputKey(), source.getCheckList());
            }
        });
        jsonObject.entrySet().forEach(enrty -> data.put(enrty.getKey(), enrty.getValue()));
    }


    private Map<String, Object> obtainParams(BeanWrapperImpl beanWrapper, List<ObtainDateExpressionBo> list, String prefix) {
        Map<String, Object> initParams = Maps.newHashMap();
        list.forEach(source -> {
            if (source.isEl()) {
                initParams.put(source.getOutputKey(), springHelper.request(source.getInputKey(), beanWrapper.getWrappedInstance()));
            } else {
                try {
                    initParams.put(source.getOutputKey(), beanWrapper.getPropertyValue(prefix + source.getInputKey()));
                } catch (InvalidPropertyException e) {
                    throw new IllegalArgumentException("参数错误 类=" + actualClass(beanWrapper).getSimpleName() + "非法参数=" + source.getInputKey(), e);
                }

            }
        });
        return initParams;
    }

    private AggregateObject getAggregate(Object processObject) {
        Class<?> resolvedType = processObject.getClass();
        if (Collection.class.isAssignableFrom(resolvedType) || resolvedType.isArray()) {
            return AggregateObject.builder().data(processObject).build();
        }
        return null;
    }

    private Class<?> actualClass(BeanWrapperImpl beanWrapper) {
        Object wrappedInstance = beanWrapper.getWrappedInstance();
        if (wrappedInstance instanceof AggregateObject) {
            return ((AggregateObject) wrappedInstance).getData().getClass();
        } else {
            return wrappedInstance.getClass();
        }
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AggregateObject {
        private Object data;
    }
}
